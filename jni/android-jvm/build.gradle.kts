/*
 * Android library that bundles the per-ABI libthorvg_jni.so (ThorVG linked
 * statically) into the AAR's jniLibs.
 *
 * Consumers depend on :thorvg-kmp, whose android variant exposes this AAR, so
 * System.loadLibrary("thorvg_jni") in NativeLoader finds the matching
 * library in the APK.
 */
import org.gradle.internal.os.OperatingSystem

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
}

group = rootProject.group
version = rootProject.version

// ---------------------------------------------------------------------------
// Toolchain discovery
// ---------------------------------------------------------------------------

fun localSdkDir(): String? {
    val f = rootProject.file("local.properties")
    if (!f.isFile) return null
    return f.readLines()
        .firstOrNull { it.trimStart().startsWith("sdk.dir=") }
        ?.substringAfter('=')
        ?.trim()
}

fun androidNdkPath(): String? {
    val home = System.getenv("ANDROID_HOME")
        ?: System.getenv("ANDROID_SDK_ROOT")
        ?: localSdkDir()
        ?: System.getProperty("user.home") + "/Android/Sdk"
    val ndkDir = File(home, "ndk")
    if (!ndkDir.isDirectory) return null
    return ndkDir.listFiles()
        ?.filter { it.isDirectory && it.name.matches(Regex("\\d+\\.\\d+\\.\\d+.*")) }
        ?.sortedBy { it.name }
        ?.lastOrNull()
        ?.absolutePath
}

fun executableNames(name: String): List<String> =
    if (OperatingSystem.current().isWindows && !name.endsWith(".exe", ignoreCase = true)) {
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
val mesonExecutable = resolve("meson", listOf("/opt/homebrew/bin", "/usr/local/bin", "/usr/bin"))
val ndkPath: String? = androidNdkPath()

fun ndkPrebuiltDir(): String? {
    val ndk = ndkPath ?: return null
    val prebuilt = File(ndk, "toolchains/llvm/prebuilt")
    if (!prebuilt.isDirectory) return null
    val os = OperatingSystem.current()
    val preferred = when {
        os.isMacOsX -> listOf("darwin-arm64", "darwin-x86_64")
        os.isLinux -> listOf("linux-x86_64", "linux-aarch64")
        os.isWindows -> listOf("windows-x86_64")
        else -> emptyList()
    }
    return preferred.map { File(prebuilt, it) }.firstOrNull { it.isDirectory }?.absolutePath
        ?: prebuilt.listFiles()?.firstOrNull { it.isDirectory }?.absolutePath
}

// ThorVG's C++ archive for the Android JNI .so must be compiled with the SDK
// NDK (the toolchain CMake links with), not Kotlin/Native's bundled old NDK.
val thorvgDir = rootProject.file("thorvg")
val thorvgMesonOptions = listOf(
    "-Ddefault_library=static",
    "-Dbindings=capi",
    "-Dengines=cpu",
    "-Dloaders=svg,png,jpg,lottie,ttf,otf,webp,gif",
    "-Dsavers=gif",
    "-Dthreads=true",
    "-Dsimd=true",
    "-Dstatic=true",
    "-Dpartial=true",
    "-Dfile=true",
    "-Dextra=",
    "-Dtests=false",
    "-Dtools=",
)

val androidAbis = linkedMapOf(
    "androidNativeArm64" to "arm64-v8a",
    "androidNativeArm32" to "armeabi-v7a",
    "androidNativeX64" to "x86_64",
    "androidNativeX86" to "x86",
)

// ---------------------------------------------------------------------------
// Android library
// ---------------------------------------------------------------------------

android {
    namespace = "cn.enaium.thorvg.android"
    compileSdk = 36
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        abortOnError = false
    }
}

// ---------------------------------------------------------------------------
// Native: build libthorvg_jni.so for every ABI with the NDK.
// Outputs land in build/generated/jniLibs/<abi>/libthorvg_jni.so.
// ---------------------------------------------------------------------------

val jniSourceDir = rootProject.file("jni").absolutePath
val thorvgIncludeDir = rootProject.file("thorvg/src/bindings/capi").absolutePath
val generatedJniLibs = layout.buildDirectory.dir("generated/jniLibs")

abstract class PrepareJniLibsTask : DefaultTask() {

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Input
    abstract val abis: MapProperty<String, String>

    @TaskAction
    fun run() {
        outputDir.get().asFile.deleteRecursively()
        abis.get().forEach { (_, abi) ->
            val src = File(project.layout.buildDirectory.get().asFile, "cmake-jni/$abi/libthorvg_jni.so")
            if (!src.isFile) {
                throw GradleException("Missing native library for $abi: $src")
            }
            val dstDir = File(outputDir.get().asFile, abi)
            dstDir.mkdirs()
            src.copyTo(File(dstDir, "libthorvg_jni.so"), overwrite = true)
        }
    }
}

ndkPath?.let { ndk ->
    val toolchain = "$ndk/build/cmake/android.toolchain.cmake"
    val ndkPrebuilt = ndkPrebuiltDir()
        ?: throw GradleException("Android NDK prebuilt toolchain not found under $ndk")

    androidAbis.forEach { (_, abi) ->
        val buildDir = layout.buildDirectory.dir("cmake-jni/$abi")
        val thorvgNativeDir = layout.buildDirectory.dir("thorvg-native/$abi").get().asFile
        val thorvgMesonDir = layout.buildDirectory.dir("meson-thorvg/$abi").get().asFile
        val thorvgLibrary = File(thorvgNativeDir, "libthorvg-1.a")

        val (triple, cpuFamily) = when (abi) {
            "arm64-v8a" -> "aarch64-linux-android" to "aarch64"
            "armeabi-v7a" -> "armv7a-linux-androideabi" to "arm"
            "x86_64" -> "x86_64-linux-android" to "x86_64"
            "x86" -> "i686-linux-android" to "x86"
            else -> error("Unknown Android ABI $abi")
        }

        val crossFile = """
            [binaries]
            c = '$ndkPrebuilt/bin/${triple}24-clang'
            cpp = '$ndkPrebuilt/bin/${triple}24-clang++'
            ar = '$ndkPrebuilt/bin/llvm-ar'
            strip = '$ndkPrebuilt/bin/llvm-strip'
            ranlib = '$ndkPrebuilt/bin/llvm-ranlib'

            [properties]
            sys_root = '$ndkPrebuilt/sysroot'

            [host_machine]
            system = 'android'
            cpu_family = '$cpuFamily'
            cpu = '$cpuFamily'
            endian = 'little'
        """.trimIndent()

        val configureThorvgTask = tasks.register<Exec>("configureThorvgJni_$abi") {
            group = "build"
            description = "Configures ThorVG for the Android JNI library ($abi)."
            workingDir = project.projectDir
            doFirst {
                thorvgNativeDir.mkdirs()
                thorvgMesonDir.mkdirs()
                val cross = File(thorvgMesonDir, "cross.ini").apply { writeText(crossFile + "\n") }
                val alreadyConfigured = File(thorvgMesonDir, "build.ninja").isFile
                val args = mutableListOf<String>()
                args += mesonExecutable
                args += "setup"
                if (alreadyConfigured) args += "--reconfigure"
                args += listOf(
                    thorvgMesonDir.absolutePath,
                    thorvgDir.absolutePath,
                    "--buildtype=release",
                    "--cross-file=${cross.absolutePath}",
                )
                args += thorvgMesonOptions
                commandLine(args)
            }
        }

        val buildThorvgTask = tasks.register<Exec>("buildThorvgJni_$abi") {
            group = "build"
            description = "Builds the ThorVG static archive for the Android JNI library ($abi)."
            dependsOn(configureThorvgTask)
            workingDir = thorvgMesonDir
            commandLine(ninjaExecutable, "-C", thorvgMesonDir.absolutePath)
            inputs.dir(thorvgDir)
            inputs.property("mesonOptions", thorvgMesonOptions)
            outputs.file(thorvgLibrary)
            doLast {
                val built = File(thorvgMesonDir, "src/libthorvg-1.a")
                if (!built.isFile) throw GradleException("ThorVG archive not found: $built")
                built.copyTo(thorvgLibrary, overwrite = true)
            }
        }

        val configureTask = tasks.register<Exec>("configureJniLib_$abi") {
            dependsOn(buildThorvgTask)
            doFirst {
                buildDir.get().asFile.mkdirs()
                commandLine(
                    cmakeExecutable,
                    "-G", "Ninja",
                    "-DCMAKE_MAKE_PROGRAM=$ninjaExecutable",
                    jniSourceDir,
                    "-DCMAKE_BUILD_TYPE=Release",
                    "-DCMAKE_TOOLCHAIN_FILE=$toolchain",
                    "-DANDROID_ABI=$abi",
                    "-DANDROID_PLATFORM=android-24",
                    "-DANDROID_STL=c++_static",
                    "-DANDROID_JNI=ON",
                    "-DTHORVG_INCLUDE_DIR=$thorvgIncludeDir",
                    "-DTHORVG_LIBRARY=${thorvgLibrary.absolutePath}",
                    "-DCMAKE_LIBRARY_OUTPUT_DIRECTORY=${buildDir.get().asFile.absolutePath}",
                )
            }
            workingDir = buildDir.get().asFile
        }

        tasks.register<Exec>("buildJniLib_$abi") {
            dependsOn(configureTask)
            workingDir = buildDir.get().asFile
            commandLine(cmakeExecutable, "--build", ".", "--config", "Release")
            inputs.files(
                rootProject.file("jni/CMakeLists.txt"),
                rootProject.file("jni/thorvg_jni.cpp"),
                thorvgLibrary,
            )
            outputs.file(buildDir.map { it.file("libthorvg_jni.so") })
        }
    }
}

if (ndkPath != null) {
    val prepareJniLibs = tasks.register<PrepareJniLibsTask>("prepareJniLibs") {
        outputDir.set(generatedJniLibs)
        abis.set(androidAbis.values.associateBy { it })
        androidAbis.forEach { (_, abi) ->
            dependsOn("buildJniLib_$abi")
        }
    }

    androidComponents {
        onVariants { variant ->
            variant.sources.jniLibs?.addGeneratedSourceDirectory(prepareJniLibs) { it.outputDir }
        }
    }
}

// ---------------------------------------------------------------------------
// Publishing
// ---------------------------------------------------------------------------

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()
    coordinates(
        groupId = group.toString(),
        artifactId = "thorvg-kmp-android-jvm",
        version = version.toString(),
    )
    pom {
        name.set("thorvg-kmp-android-jvm")
        description.set(
            "Android AAR bundling the per-ABI libthorvg_jni.so (ThorVG + JNI bridge) " +
                "for thorvg-kmp. Not intended to be depended on directly.",
        )
        url.set("https://github.com/Enaium/thorvg-kmp")
        inceptionYear.set("2026")
        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/license/mit")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("Enaium")
            }
        }
        scm {
            url.set("https://github.com/Enaium/thorvg-kmp")
            connection.set("scm:git:git@github.com:Enaium/thorvg-kmp.git")
            developerConnection.set("scm:git:git@github.com:Enaium/thorvg-kmp.git")
        }
        issueManagement {
            system.set("GitHub")
            url.set("https://github.com/Enaium/thorvg-kmp/issues")
        }
    }
}
