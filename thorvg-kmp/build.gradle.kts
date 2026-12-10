import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.maven.publish)
}

group = rootProject.group
version = rootProject.version

val thorvgDir = rootProject.projectDir.resolve("thorvg")
val kotlinPluginVersion: String = libs.versions.kotlin.get()
val hostOs = System.getProperty("os.name").lowercase()
val hostArch = System.getProperty("os.arch").lowercase()

// ---------------------------------------------------------------------------
// Host toolchain discovery
// ---------------------------------------------------------------------------

fun executableNames(name: String): List<String> =
    if (hostOs.contains("win") && !name.endsWith(".exe", ignoreCase = true)) {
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

fun firstOnPathOrWellKnown(name: String, extra: List<String>): String {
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

val mesonExecutable: String by lazy {
    firstOnPathOrWellKnown("meson", listOf("/opt/homebrew/bin", "/usr/local/bin", "/usr/bin"))
}
val ninjaExecutable: String by lazy {
    firstOnPathOrWellKnown("ninja", listOf("/opt/homebrew/bin", "/usr/local/bin", "/usr/bin"))
}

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

val ndkPath: String? = androidNdkPath()

fun konanDataDir(): File =
    File(
        System.getenv("KONAN_DATA_DIR")
            ?: providers.gradleProperty("konan.data.dir").getOrElse("${System.getProperty("user.home")}/.konan"),
    )

/** The Kotlin/Native compiler distribution used by this project. */
fun kotlinNativeHome(): File? {
    val version = kotlinPluginVersion
    return konanDataDir().listFiles()
        ?.filter { it.isDirectory && it.name.startsWith("kotlin-native-prebuilt-") && it.name.endsWith("-$version") }
        ?.maxByOrNull { it.lastModified() }
}

/**
 * Kotlin/Native's Android target links against its own bundled NDK toolchain
 * (clang 8 / NDK r21), not the SDK NDK. ThorVG must be compiled with that same
 * toolchain or the klib's libc++/compiler-rt symbols do not match.
 */
fun konanAndroidToolchainPath(): String? {
    val dir = File(konanDataDir(), "dependencies")
    val toolchain = dir.listFiles()
        ?.filter { it.isDirectory && it.name.matches(Regex("target-toolchain-.*-android_ndk")) }
        ?.maxByOrNull { it.lastModified() }
        ?: return null
    val bin = File(toolchain, "bin")
    return if (bin.isDirectory) toolchain.absolutePath else null
}

fun ndkPrebuiltDir(): String? {
    val ndk = ndkPath ?: return null
    val prebuilt = File(ndk, "toolchains/llvm/prebuilt")
    if (!prebuilt.isDirectory) return null
    // NDK r27 still ships only darwin-x86_64 for macOS (usable on arm64 via
    // Rosetta); newer NDKs add darwin-arm64, so prefer an exact host match.
    val preferred = when {
        hostOs.contains("mac") -> listOf("darwin-arm64", "darwin-x86_64")
        hostOs.contains("linux") -> listOf("linux-x86_64")
        hostOs.contains("win") -> listOf("windows-x86_64")
        else -> emptyList()
    }
    return preferred.map { File(prebuilt, it) }.firstOrNull { it.isDirectory }?.absolutePath
        ?: prebuilt.listFiles()?.firstOrNull { it.isDirectory }?.absolutePath
}

fun hasMingwCrossToolchain(): Boolean = onPath("x86_64-w64-mingw32-g++")

fun hasAarch64CrossToolchain(): Boolean = onPath("aarch64-linux-gnu-g++")

fun canBuildNativeTarget(targetName: String): Boolean = when {
    hostOs.contains("mac") && (
            targetName.startsWith("macos")
            ) -> true

    hostOs.contains("linux") && targetName == "linuxX64" -> true
    hostOs.contains("linux") && targetName == "linuxArm64" &&
            (hostArch == "aarch64" || hostArch == "arm64" || hasAarch64CrossToolchain()) -> true

    // The Kotlin/Native compiler ships a matching MinGW sysroot, so the same
    // cross toolchain works on Linux and macOS.
    (hostOs.contains("linux") || hostOs.contains("mac")) &&
            targetName == "mingwX64" && hasMingwCrossToolchain() -> true

    targetName.startsWith("androidNative") && (konanAndroidToolchainPath() != null || ndkPrebuiltDir() != null) -> true

    else -> false
}

// ---------------------------------------------------------------------------
// ThorVG static library (meson)
// ---------------------------------------------------------------------------

// CPU engine + all file loaders + the GIF saver. Static loader modules are
// forced so the archive has no runtime dependency on system image libraries.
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

fun mesonCrossFile(targetName: String): String? = when {
    targetName == "macosX64" -> """
        [binaries]
        c = ['clang', '-arch', 'x86_64']
        cpp = ['clang++', '-arch', 'x86_64']
        ar = 'ar'
        strip = 'strip'

        [built-in options]
        c_args = ['-mmacosx-version-min=12.0']
        cpp_args = ['-mmacosx-version-min=12.0']
        c_link_args = ['-mmacosx-version-min=12.0']
        cpp_link_args = ['-mmacosx-version-min=12.0']

        [host_machine]
        system = 'darwin'
        cpu_family = 'x86_64'
        cpu = 'x86_64'
        endian = 'little'
    """.trimIndent()

    targetName == "macosArm64" -> """
        [binaries]
        c = ['clang', '-arch', 'arm64']
        cpp = ['clang++', '-arch', 'arm64']
        ar = 'ar'
        strip = 'strip'

        [built-in options]
        c_args = ['-mmacosx-version-min=12.0']
        cpp_args = ['-mmacosx-version-min=12.0']
        c_link_args = ['-mmacosx-version-min=12.0']
        cpp_link_args = ['-mmacosx-version-min=12.0']

        [host_machine]
        system = 'darwin'
        cpu_family = 'aarch64'
        cpu = 'aarch64'
        endian = 'little'
    """.trimIndent()

    targetName == "linuxArm64" -> """
        [binaries]
        c = 'aarch64-linux-gnu-gcc'
        cpp = 'aarch64-linux-gnu-g++'
        ar = 'aarch64-linux-gnu-ar'
        strip = 'aarch64-linux-gnu-strip'

        [host_machine]
        system = 'linux'
        cpu_family = 'aarch64'
        cpu = 'aarch64'
        endian = 'little'
    """.trimIndent()

    targetName == "mingwX64" -> """
        [binaries]
        c = 'x86_64-w64-mingw32-gcc'
        cpp = 'x86_64-w64-mingw32-g++'
        ar = 'x86_64-w64-mingw32-ar'
        strip = 'x86_64-w64-mingw32-strip'

        [host_machine]
        system = 'windows'
        cpu_family = 'x86_64'
        cpu = 'x86_64'
        endian = 'little'
    """.trimIndent()

    targetName.startsWith("androidNative") -> {
        val toolchain = konanAndroidToolchainPath()
            ?: throw GradleException(
                "Kotlin/Native Android toolchain not found under ${konanDataDir()}/dependencies. " +
                    "It is downloaded automatically by the ensureKonanAndroidToolchain task.",
            )
        val (triple, cpuFamily) = when (targetName) {
            "androidNativeArm64" -> "aarch64-linux-android" to "aarch64"
            "androidNativeArm32" -> "armv7a-linux-androideabi" to "arm"
            "androidNativeX64" -> "x86_64-linux-android" to "x86_64"
            "androidNativeX86" -> "i686-linux-android" to "x86"
            else -> error("Unknown Android target $targetName")
        }
        val bin = "$toolchain/bin"
        val sysroot = "$toolchain/sysroot"
        val api = 24
        """
            [binaries]
            c = '$bin/${triple}${api}-clang'
            cpp = '$bin/${triple}${api}-clang++'
            ar = '$bin/llvm-ar'
            strip = '$bin/llvm-strip'
            ranlib = '$bin/llvm-ranlib'

            [properties]
            sys_root = '$sysroot'

            [host_machine]
            system = 'android'
            cpu_family = '$cpuFamily'
            cpu = '$cpuFamily'
            endian = 'little'
        """.trimIndent()
    }

    else -> null
}

// Kotlin/Native's Android target toolchain is downloaded lazily by konanc
// (a ~450 MB archive). Trigger that download before Meson needs the compiler.
val ensureKonanAndroidToolchain = tasks.register<Exec>("ensureKonanAndroidToolchain") {
    group = "native"
    description = "Downloads the Kotlin/Native Android toolchain if it is missing."
    dependsOn("downloadKotlinNativeDistribution")
    onlyIf { konanAndroidToolchainPath() == null }
    doFirst {
        val home = kotlinNativeHome() ?: throw GradleException(
            "Kotlin/Native distribution for $kotlinPluginVersion not found in ${konanDataDir()}",
        )
        val isWindows = hostOs.contains("win")
        val compiler = File(home, if (isWindows) "bin/konanc.bat" else "bin/konanc")
        if (!compiler.isFile) throw GradleException("Kotlin/Native compiler not found: $compiler")
        val tiny = layout.buildDirectory.file("konan-warm/Tiny.kt").get().asFile
        tiny.parentFile.mkdirs()
        tiny.writeText("fun main() {}\n")
        val output = layout.buildDirectory.file("konan-warm/tiny").get().asFile
        output.parentFile.mkdirs()
        val args = listOf(
            "-target", "android_arm64",
            "-p", "program",
            tiny.absolutePath,
            "-o", output.absolutePath,
        )
        // A link is required for konanc to fetch the target toolchain.
        commandLine(
            if (isWindows) listOf("cmd", "/c", compiler.absolutePath) + args
            else listOf(compiler.absolutePath) + args,
        )
    }
}

fun registerThorvgBuild(targetName: String) {
    val outputDir = layout.buildDirectory.dir("native/$targetName").get().asFile
    val buildDir = layout.buildDirectory.dir("meson-$targetName").get().asFile
    val libraryFile = File(outputDir, "libthorvg-1.a")

    val configure = tasks.register<Exec>("configureThorvg_$targetName") {
        group = "native"
        description = "Configures the ThorVG static library for $targetName."
        onlyIf { canBuildNativeTarget(targetName) }
        if (targetName.startsWith("androidNative")) {
            dependsOn(ensureKonanAndroidToolchain)
        }
        workingDir = layout.projectDirectory.asFile
        doFirst {
            buildDir.mkdirs()
            outputDir.mkdirs()
            // Resolve the cross file at execution time: the Android toolchain
            // is downloaded by ensureKonanAndroidToolchain first.
            val crossFile = mesonCrossFile(targetName)
            // A Meson build directory cannot switch between native and cross
            // (or between different host machines) via --reconfigure, so wipe
            // it whenever the cross configuration changes.
            val stamp = File(buildDir, "gradle-cross.stamp")
            val crossStamp = crossFile?.hashCode()?.toString() ?: "native"
            val previousStamp = if (stamp.isFile) stamp.readText() else null
            if (previousStamp != crossStamp) {
                buildDir.deleteRecursively()
                buildDir.mkdirs()
            }
            val crossFilePath = crossFile?.let {
                File(buildDir, "cross.ini").apply { writeText(it + "\n") }.absolutePath
            }
            stamp.writeText(crossStamp)
            val alreadyConfigured = File(buildDir, "build.ninja").isFile
            val args = mutableListOf(
                mesonExecutable, "setup",
            )
            if (alreadyConfigured) args += "--reconfigure"
            args += listOf(
                buildDir.absolutePath,
                thorvgDir.absolutePath,
                "--buildtype=release",
                "--prefix=${outputDir.absolutePath}",
                "--libdir=.",
            )
            if (crossFilePath != null) args += "--cross-file=$crossFilePath"
            args += thorvgMesonOptions
            commandLine(args)
        }
    }

    tasks.register<Exec>("buildThorvg_$targetName") {
        group = "native"
        description = "Builds the ThorVG static library for $targetName."
        onlyIf { canBuildNativeTarget(targetName) }
        dependsOn(configure)
        workingDir = buildDir
        commandLine(ninjaExecutable, "-C", buildDir.absolutePath)
        inputs.dir(thorvgDir)
        inputs.property("mesonOptions", thorvgMesonOptions)
        // The cross file is resolved at execution time (Android's toolchain is
        // downloaded on demand), so always run ninja; ninja itself is
        // incremental.
        outputs.upToDateWhen { false }
        outputs.file(libraryFile)
        doLast {
            val built = listOf(
                File(buildDir, "src/libthorvg-1.a"),
            ).firstOrNull { it.isFile }
                ?: throw GradleException("ThorVG archive not found under $buildDir/src")
            built.copyTo(libraryFile, overwrite = true)
        }
    }
}

listOf(
    "macosArm64",
    "macosX64",
    "linuxX64",
    "linuxArm64",
    "mingwX64",
    "androidNativeArm64",
    "androidNativeArm32",
    "androidNativeX64",
    "androidNativeX86",
).forEach { registerThorvgBuild(it) }

// ---------------------------------------------------------------------------
// Kotlin Multiplatform
// ---------------------------------------------------------------------------

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
        testRuns["test"].executionTask.configure {
            useJUnitPlatform()
        }
    }

    android {
        namespace = "cn.enaium.thorvg"
        compileSdk = 36
        minSdk = 24

        compilations.configureEach {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_21)
                }
            }
        }
    }

    macosArm64()
    macosX64()
    linuxX64()
    linuxArm64()
    mingwX64()
    androidNativeArm64()
    androidNativeArm32()
    androidNativeX64()
    androidNativeX86()

    targets.withType<KotlinNativeTarget> {
        val targetName = name
        val canBuild = canBuildNativeTarget(targetName)

        compilations.getByName("main") {
            cinterops {
                create("thorvg") {
                    defFile(project.file("src/nativeInterop/cinterop/thorvg.def"))
                    includeDirs(
                        rootProject.file("thorvg/src/bindings/capi"),
                        rootProject.file("thorvg/inc"),
                    )
                    if (canBuild) {
                        val outputDir = layout.buildDirectory.dir("native/$targetName").get().asFile
                        extraOpts(
                            "-libraryPath", outputDir.absolutePath,
                            "-staticLibrary", "libthorvg-1.a",
                        )
                    }
                }
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(kotlin("stdlib-common"))
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }

        jvmMain {
            dependencies {
                runtimeOnly(project(":jni-jvm-linux-x86_64"))
                runtimeOnly(project(":jni-jvm-linux-aarch64"))
                runtimeOnly(project(":jni-jvm-darwin-x86_64"))
                runtimeOnly(project(":jni-jvm-darwin-aarch64"))
                runtimeOnly(project(":jni-jvm-windows-x86_64"))
            }
        }

        jvmTest {
            dependencies {
                implementation(libs.junit.jupiter)
                runtimeOnly(libs.junit.platform.launcher)
            }
        }

        getByName("androidMain") {
            // The Android target reuses the JVM JNI bridge. On Android the
            // native library arrives from the :android-jvm AAR's jniLibs, so
            // NativeLoader falls back to System.loadLibrary.
            kotlin.srcDir("src/jvmMain/kotlin")
            dependencies {
                api(project(":android-jvm"))
            }
        }
    }
}

// cinterop embeds the static archive; make it an explicit input so a rebuilt
// ThorVG archive is never masked by the cinterop task's header-only up-to-date
// check.
kotlin.targets.withType<KotlinNativeTarget> {
    val targetName = name
    if (canBuildNativeTarget(targetName)) {
        tasks.matching {
            it.name.startsWith("cinteropThorvg") &&
                    it.name.endsWith(targetName.replaceFirstChar { it.uppercase() })
        }.configureEach {
            dependsOn("buildThorvg_$targetName")
            inputs.file(layout.buildDirectory.file("native/$targetName/libthorvg-1.a"))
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
        artifactId = "thorvg-kmp",
        version = null,
    )

    pom {
        name.set("thorvg-kmp")
        description.set(
            "Kotlin Multiplatform bindings for ThorVG, the vector graphics engine behind Tizen. " +
                "JVM uses a self-contained JNI shared library built from the ThorVG source; " +
                "native targets embed the statically compiled ThorVG C API library into the published klib.",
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
