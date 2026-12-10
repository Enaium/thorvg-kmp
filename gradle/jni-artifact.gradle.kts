/*
 * Shared build logic for the per-OS/arch JNI artifacts.
 *
 * Each jni/jvm/<classifier> project sets `thorvgJniOs`, `thorvgJniArch` and
 * `thorvgJniLibFile` in its extras, then applies this script. The ThorVG
 * static archive is built by the matching :thorvg-kmp task, so no meson
 * knowledge is duplicated here.
 */

import org.gradle.api.tasks.Copy
import org.gradle.internal.os.OperatingSystem

val jniOs = project.extra["thorvgJniOs"] as String
val jniArch = project.extra["thorvgJniArch"] as String
val libFile = project.extra["thorvgJniLibFile"] as String
val classifier = "$jniOs-$jniArch"
val targetName = project.extra["thorvgTarget"] as String

val hostOs = OperatingSystem.current()
val hostArch = System.getProperty("os.arch").lowercase()

fun executableNames(name: String): List<String> =
    if (hostOs.isWindows && !name.endsWith(".exe", ignoreCase = true)) {
        listOf("$name.exe", name)
    } else {
        listOf(name)
    }

fun onPath(name: String): Boolean {
    val names = executableNames(name)
    return System.getenv("PATH")?.split(File.pathSeparator).orEmpty().any { dir ->
        names.any { candidate -> File(dir, candidate).let { it.isFile && it.canExecute() } }
    }
}

fun resolve(name: String, extra: List<String>): String {
    val names = executableNames(name)
    System.getenv("PATH")?.split(File.pathSeparator).orEmpty().forEach { dir ->
        names.forEach { candidate ->
            val f = File(dir, candidate)
            if (f.isFile && f.canExecute()) return f.absolutePath
        }
    }
    extra.forEach { dir ->
        names.forEach { candidate ->
            val f = File(dir, candidate)
            if (f.isFile && f.canExecute()) return f.absolutePath
        }
    }
    return name
}

val cmakeExecutable = resolve("cmake", listOf("/opt/homebrew/bin", "/usr/local/bin", "/usr/bin"))
val ninjaExecutable = resolve("ninja", listOf("/opt/homebrew/bin", "/usr/local/bin", "/usr/bin"))

val canBuildHere = when {
    jniOs == "linux" && jniArch == "x86_64" ->
        hostOs.isLinux && (hostArch == "amd64" || hostArch == "x86_64")
    jniOs == "linux" && jniArch == "aarch64" ->
        hostOs.isLinux && (hostArch == "aarch64" || hostArch == "arm64" || onPath("aarch64-linux-gnu-g++"))
    jniOs == "darwin" -> hostOs.isMacOsX
    // A Windows JNI DLL must be compiled against a Windows JDK's jni_md.h,
    // so only the Windows runner produces this artifact.
    jniOs == "windows" -> hostOs.isWindows && onPath("x86_64-w64-mingw32-g++")
    else -> false
}

// ---------------------------------------------------------------------------
// Native library
// ---------------------------------------------------------------------------

val nativeOutputDir = layout.buildDirectory.dir("jni-native/$classifier").get().asFile
val cmakeBuildDir = layout.buildDirectory.dir("cmake-jni/$classifier").get().asFile

val cmakeFlags = mutableListOf<String>()
when {
    jniOs == "darwin" && jniArch == "x86_64" -> {
        cmakeFlags += listOf(
            "-DCMAKE_OSX_ARCHITECTURES=x86_64",
            "-DCMAKE_OSX_DEPLOYMENT_TARGET=12.0",
        )
    }
    jniOs == "darwin" && jniArch == "aarch64" -> {
        cmakeFlags += listOf(
            "-DCMAKE_OSX_ARCHITECTURES=arm64",
            "-DCMAKE_OSX_DEPLOYMENT_TARGET=12.0",
        )
    }
    jniOs == "linux" && jniArch == "aarch64" -> {
        cmakeFlags += listOf(
            "-DCMAKE_SYSTEM_NAME=Linux",
            "-DCMAKE_SYSTEM_PROCESSOR=aarch64",
            "-DCMAKE_C_COMPILER=aarch64-linux-gnu-gcc",
            "-DCMAKE_CXX_COMPILER=aarch64-linux-gnu-g++",
        )
    }
    jniOs == "windows" -> {
        cmakeFlags += listOf(
            "-DCMAKE_SYSTEM_NAME=Windows",
            "-DCMAKE_SYSTEM_PROCESSOR=x86_64",
            "-DCMAKE_C_COMPILER=x86_64-w64-mingw32-gcc",
            "-DCMAKE_CXX_COMPILER=x86_64-w64-mingw32-g++",
            // Chocolatey's MinGW-Builds distribution has unprefixed windres.
            "-DCMAKE_RC_COMPILER=${
                listOf("x86_64-w64-mingw32-windres", "windres").firstOrNull(::onPath) ?: "windres"
            }",
        )
    }
}

val javaHome = System.getProperty("java.home")
val jniIncludePlatform = when {
    jniOs == "darwin" -> "$javaHome/include/darwin"
    jniOs == "windows" -> "$javaHome/include/win32"
    else -> "$javaHome/include/linux"
}

val thorvgOutput = rootProject.layout.projectDirectory.dir("thorvg-kmp/build/native/$targetName")
val thorvgLibrary = thorvgOutput.file("libthorvg-1.a").asFile
val thorvgInclude = rootProject.file("thorvg/src/bindings/capi")
val jniSource = rootProject.file("jni")

val buildThorvg = ":thorvg-kmp:buildThorvg_$targetName"

val configureJniLibrary by tasks.registering(Exec::class) {
    group = "build"
    description = "Configures libthorvg_jni for $classifier."
    onlyIf { canBuildHere }
    dependsOn(buildThorvg)
    doFirst {
        nativeOutputDir.mkdirs()
        cmakeBuildDir.mkdirs()
        commandLine(
            listOf(
                cmakeExecutable,
                "-G", "Ninja",
                "-DCMAKE_MAKE_PROGRAM=$ninjaExecutable",
                jniSource.absolutePath,
                "-DCMAKE_BUILD_TYPE=Release",
                "-DTHORVG_INCLUDE_DIR=${thorvgInclude.absolutePath}",
                "-DTHORVG_LIBRARY=${thorvgLibrary.absolutePath}",
                "-DJNI_INCLUDE_DIR=$javaHome/include",
                "-DJNI_INCLUDE_DIR_PLATFORM=$jniIncludePlatform",
                "-DCMAKE_LIBRARY_OUTPUT_DIRECTORY=${nativeOutputDir.absolutePath}",
                // Windows treats DLLs as RUNTIME outputs, not LIBRARY outputs.
                "-DCMAKE_RUNTIME_OUTPUT_DIRECTORY=${nativeOutputDir.absolutePath}",
            ) + cmakeFlags,
        )
    }
    workingDir = cmakeBuildDir
}

val buildJniLibrary by tasks.registering(Exec::class) {
    group = "build"
    description = "Builds libthorvg_jni for $classifier."
    onlyIf { canBuildHere }
    dependsOn(configureJniLibrary)
    workingDir = cmakeBuildDir
    commandLine(cmakeExecutable, "--build", ".", "--config", "Release")
    inputs.file(jniSource.resolve("CMakeLists.txt"))
    inputs.file(jniSource.resolve("thorvg_jni.cpp"))
    inputs.file(thorvgLibrary)
    outputs.file(File(nativeOutputDir, libFile))
}

tasks.named<Copy>("processResources") {
    dependsOn(buildJniLibrary)
    from(nativeOutputDir) {
        include(libFile)
        into("cn/enaium/thorvg/native/$classifier")
    }
}

