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

fun xcrun(vararg args: String): String {
    val process = ProcessBuilder("xcrun", *args).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
    val exit = process.waitFor()
    if (exit != 0 || output.isEmpty()) {
        throw GradleException("xcrun ${args.joinToString(" ")} failed (exit $exit): $output")
    }
    return output
}

fun appleSdkPath(targetName: String): String {
    val tv = targetName.startsWith("tvos")
    val watch = targetName.startsWith("watchos")
    val simulator = targetName.contains("Simulator") ||
            targetName == "iosX64" || targetName == "watchosX64"
    val sdk = when {
        watch && simulator -> "watchsimulator"
        watch -> "watchos"
        tv && simulator -> "appletvsimulator"
        tv -> "appletvos"
        simulator -> "iphonesimulator"
        else -> "iphoneos"
    }
    return xcrun("--sdk", sdk, "--show-sdk-path")
}

fun canBuildNativeTarget(targetName: String): Boolean = when {
    hostOs.contains("mac") && (
            targetName.startsWith("macos") ||
                    targetName.startsWith("ios") ||
                    targetName.startsWith("tvos") ||
                    targetName.startsWith("watchos")
            ) -> true

    hostOs.contains("linux") && targetName == "linuxX64" -> true
    hostOs.contains("linux") && targetName == "linuxArm64" &&
            (hostArch == "aarch64" || hostArch == "arm64" || hasAarch64CrossToolchain()) -> true

    // The Kotlin/Native compiler ships a matching MinGW sysroot, so the same
    // cross toolchain works on Windows, Linux and macOS.
    (hostOs.contains("linux") || hostOs.contains("mac") || hostOs.contains("win")) &&
            targetName == "mingwX64" && hasMingwCrossToolchain() -> true

    targetName.startsWith("androidNative") && (konanAndroidToolchainPath() != null || ndkPrebuiltDir() != null) -> true

    else -> false
}

// ---------------------------------------------------------------------------
// ThorVG static library (meson)
// ---------------------------------------------------------------------------

// CPU engine + all file loaders + the GIF saver. Static loader modules are
// forced so the archive has no runtime dependency on system image libraries.
// Kotlin/Native's Linux linker uses an older glibc sysroot than Ubuntu 24.04's
// C++ compiler. glibc 2.38+ redirects strtol/strtoul to __isoc23_* symbols,
// which that linker cannot resolve. Force the legacy symbols for ThorVG's
// Linux objects; the only behavioral difference is C23 binary-literal parsing.
val glibcC23CompatHeader = project.file("native/glibc_c23_compat.h")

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

fun appleMesonCrossFile(targetName: String): String {
    val tv = targetName.startsWith("tvos")
    val watch = targetName.startsWith("watchos")
    val simulator = targetName.contains("Simulator") ||
            targetName == "iosX64" || targetName == "watchosX64"
    val arch = when {
        targetName == "watchosArm64" -> "arm64_32"
        targetName.endsWith("X64") -> "x86_64"
        else -> "arm64"
    }
    val cpuFamily = when (arch) {
        "x86_64" -> "x86_64"
        "armv7k" -> "arm"
        else -> "aarch64"
    }
    val sdk = when {
        watch -> if (simulator) "watchsimulator" else "watchos"
        tv -> if (simulator) "appletvsimulator" else "appletvos"
        else -> if (simulator) "iphonesimulator" else "iphoneos"
    }
    val minFlag = when {
        watch && simulator -> "-mwatchos-simulator-version-min=9.0"
        watch -> "-mwatchos-version-min=9.0"
        tv && simulator -> "-mtvos-simulator-version-min=15.0"
        tv -> "-mtvos-version-min=15.0"
        simulator -> "-mios-simulator-version-min=15.0"
        else -> "-miphoneos-version-min=15.0"
    }
    val sdkPath = appleSdkPath(targetName)
    val flags = "['-arch', '$arch', '-isysroot', '$sdkPath', '$minFlag']"
    return """
        [binaries]
        c = 'clang'
        cpp = 'clang++'
        ar = 'ar'
        strip = 'strip'

        [built-in options]
        c_args = $flags
        cpp_args = $flags
        c_link_args = $flags
        cpp_link_args = $flags

        [host_machine]
        system = 'darwin'
        cpu_family = '$cpuFamily'
        cpu = '$cpuFamily'
        endian = 'little'
    """.trimIndent()
}

fun mesonCrossFile(targetName: String): String? = when {
    targetName.startsWith("ios") ||
            targetName.startsWith("tvos") ||
            targetName.startsWith("watchos") -> appleMesonCrossFile(targetName)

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

        [built-in options]
        c_args = ['-include', '${glibcC23CompatHeader.absolutePath}']
        cpp_args = ['-include', '${glibcC23CompatHeader.absolutePath}']

        [host_machine]
        system = 'linux'
        cpu_family = 'aarch64'
        cpu = 'aarch64'
        endian = 'little'
    """.trimIndent()

    targetName == "mingwX64" -> {
        // Chocolatey's MinGW-Builds distribution ships prefixed gcc/g++, but
        // only unprefixed ar/strip; Homebrew and distro cross toolchains use
        // the prefixed names. Pick whichever is actually on PATH.
        val ar = listOf("x86_64-w64-mingw32-ar", "ar").firstOrNull(::onPath) ?: "ar"
        val strip = listOf("x86_64-w64-mingw32-strip", "strip").firstOrNull(::onPath) ?: "strip"
        """
        [binaries]
        c = 'x86_64-w64-mingw32-gcc'
        cpp = 'x86_64-w64-mingw32-g++'
        ar = '$ar'
        strip = '$strip'

        [host_machine]
        system = 'windows'
        cpu_family = 'x86_64'
        cpu = 'x86_64'
        endian = 'little'
    """.trimIndent()
    }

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

fun linuxC23NativeFile(): String = """
    [built-in options]
    c_args = ['-include', '${glibcC23CompatHeader.absolutePath}']
    cpp_args = ['-include', '${glibcC23CompatHeader.absolutePath}']
""".trimIndent()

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
    // watchOS has no pthread in the SDK; ThorVG's worker scheduler is optional.
    val targetMesonOptions = if (targetName.startsWith("watchos")) {
        thorvgMesonOptions.map { if (it == "-Dthreads=true") "-Dthreads=false" else it }
    } else {
        thorvgMesonOptions
    }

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
            val nativeFilePath = if (targetName == "linuxX64") {
                File(buildDir, "native.ini").apply { writeText(linuxC23NativeFile() + "\n") }.absolutePath
            } else {
                null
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
            if (nativeFilePath != null) args += "--native-file=$nativeFilePath"
            args += targetMesonOptions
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
        inputs.file(glibcC23CompatHeader)
        inputs.property("mesonOptions", targetMesonOptions)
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
    "iosArm64",
    "iosX64",
    "iosSimulatorArm64",
    "tvosArm64",
    "tvosSimulatorArm64",
    "watchosArm64",
    "watchosDeviceArm64",
    "watchosSimulatorArm64",
    "watchosX64",
    "linuxX64",
    "linuxArm64",
    "mingwX64",
    "androidNativeArm64",
    "androidNativeArm32",
    "androidNativeX64",
    "androidNativeX86",
).forEach { registerThorvgBuild(it) }

// ---------------------------------------------------------------------------
// WebAssembly (Emscripten)
// ---------------------------------------------------------------------------

fun emsdkPath(): String {
    System.getenv("EMSDK")?.takeIf { it.isNotBlank() }?.let { return it }
    providers.gradleProperty("wasm.emsdk").orNull?.takeIf { it.isNotBlank() }?.let { return it }
    val home = System.getProperty("user.home")
    return listOf(File(home, "emsdk"), File(home, "sdk/emsdk"))
        .firstOrNull { it.isDirectory }?.absolutePath ?: ""
}

val wasmEmsdk = emsdkPath()
val wasmEmcc = File(wasmEmsdk, "upstream/emscripten/emcc")
val wasmEmpp = File(wasmEmsdk, "upstream/emscripten/em++")
val wasmEmar = File(wasmEmsdk, "upstream/emscripten/emar")
val wasmEmstrip = File(wasmEmsdk, "upstream/emscripten/emstrip")
val wasmAvailable = wasmEmcc.isFile && wasmEmpp.isFile

fun wasmEnvironment(): Map<String, String> {
    val pythonBin = File(wasmEmsdk, "python").listFiles()
        ?.firstOrNull { it.isDirectory }
        ?.resolve("bin")
        ?.absolutePath
    return if (pythonBin != null) {
        mapOf("PATH" to "$pythonBin:${System.getenv("PATH")}")
    } else {
        emptyMap()
    }
}

val wasmMesonOptions = thorvgMesonOptions.map { option ->
    when {
        option.startsWith("-Dthreads") -> "-Dthreads=false"
        option.startsWith("-Dsimd") -> "-Dsimd=false"
        else -> option
    }
}

val wasmOutputDir = layout.buildDirectory.dir("native/wasm32").get().asFile
val wasmMesonDir = layout.buildDirectory.dir("meson-wasm32").get().asFile
val wasmArchive = File(wasmOutputDir, "libthorvg-1.a")

val wasmCrossFile = """
    [binaries]
    c = '${wasmEmcc.absolutePath}'
    cpp = '${wasmEmpp.absolutePath}'
    ar = '${wasmEmar.absolutePath}'
    strip = '${wasmEmstrip.absolutePath}'
    exe_wrapper = 'node'

    [properties]
    needs_exe_wrapper = true

    [host_machine]
    system = 'emscripten'
    cpu_family = 'wasm32'
    cpu = 'wasm32'
    endian = 'little'
""".trimIndent()

val configureThorvgWasm = tasks.register<Exec>("configureThorvgWasm") {
    group = "wasm"
    description = "Configures ThorVG for WebAssembly with Emscripten."
    onlyIf { wasmAvailable }
    workingDir = layout.projectDirectory.asFile
    environment(wasmEnvironment())
    doFirst {
        wasmOutputDir.mkdirs()
        wasmMesonDir.mkdirs()
        val cross = File(wasmMesonDir, "cross.ini").apply { writeText(wasmCrossFile + "\n") }
        val alreadyConfigured = File(wasmMesonDir, "build.ninja").isFile
        val args = mutableListOf(mesonExecutable, "setup")
        if (alreadyConfigured) args += "--reconfigure"
        args += listOf(
            wasmMesonDir.absolutePath,
            thorvgDir.absolutePath,
            "--buildtype=release",
            "--cross-file=${cross.absolutePath}",
        )
        args += wasmMesonOptions
        commandLine(args)
    }
}

val buildThorvgWasm = tasks.register<Exec>("buildThorvgWasm") {
    group = "wasm"
    description = "Builds the ThorVG WebAssembly static library."
    onlyIf { wasmAvailable }
    dependsOn(configureThorvgWasm)
    workingDir = wasmMesonDir
    environment(wasmEnvironment())
    commandLine(ninjaExecutable, "-C", wasmMesonDir.absolutePath)
    inputs.dir(thorvgDir)
    inputs.property("mesonOptions", wasmMesonOptions)
    outputs.upToDateWhen { false }
    outputs.file(wasmArchive)
    doLast {
        val built = File(wasmMesonDir, "src/libthorvg-1.a")
        if (!built.isFile) throw GradleException("ThorVG wasm archive not found: $built")
        built.copyTo(wasmArchive, overwrite = true)
    }
}

val wasmExportsFile = layout.buildDirectory.file("wasm/exports.txt").get().asFile

val generateWasmExports = tasks.register("generateWasmExports") {
    group = "wasm"
    description = "Generates the Emscripten export list from the ThorVG C API header."
    inputs.file(rootProject.file("thorvg/src/bindings/capi/thorvg_capi.h"))
    outputs.file(wasmExportsFile)
    doLast {
        val header = rootProject.file("thorvg/src/bindings/capi/thorvg_capi.h").readText()
        val declaration = Regex(
            "TVG_API\\s+(?:TVG_DEPRECATED\\s+)?(?:const\\s+)?[A-Za-z_][A-Za-z0-9_]*\\s*\\*?\\s*(tvg_[a-z0-9_]+)\\s*\\(",
        )
        val names = declaration.findAll(header)
            .map { it.groupValues[1] }
            .distinct()
            .sorted()
        wasmExportsFile.parentFile.mkdirs()
        wasmExportsFile.writeText(
            (names.map { "_$it" } + listOf("_malloc", "_free")).joinToString("\n") + "\n",
        )
    }
}

val wasmDir = layout.buildDirectory.dir("wasm").get().asFile

val linkWasmModule = tasks.register<Exec>("linkWasmModule") {
    group = "wasm"
    description = "Links the Emscripten ThorVG module and JS wrapper."
    onlyIf { wasmAvailable }
    dependsOn(buildThorvgWasm, generateWasmExports)
    workingDir = wasmDir
    environment(wasmEnvironment())
    doFirst {
        wasmDir.mkdirs()
        commandLine(
            wasmEmpp.absolutePath,
            "-O3",
            "--no-entry",
            wasmArchive.absolutePath,
            "-o", File(wasmDir, "thorvg_wasm.js").absolutePath,
            "-sMODULARIZE=1",
            "-sEXPORT_ES6=1",
            "-sEXPORT_NAME=ThorVGModule",
            "-sALLOW_MEMORY_GROWTH=1",
            "-sALLOW_TABLE_GROWTH=1",
            "-sINITIAL_MEMORY=67108864",
            "-sENVIRONMENT=web,worker,node",
            "-sFILESYSTEM=1",
            "-sNO_EXIT_RUNTIME=1",
            "-sEXPORTED_FUNCTIONS=@${wasmExportsFile.absolutePath}",
            "-sEXPORTED_RUNTIME_METHODS=ccall,cwrap,UTF8ToString,stringToUTF8,lengthBytesUTF8,HEAPU8,HEAP32,HEAPU32,HEAPF32,HEAPF64,HEAP8,HEAP16,HEAPU16,addFunction,removeFunction,FS",
        )
    }
    inputs.file(wasmArchive)
    inputs.file(wasmExportsFile)
    outputs.file(File(wasmDir, "thorvg_wasm.js"))
    outputs.file(File(wasmDir, "thorvg_wasm.wasm"))
}

// ---------------------------------------------------------------------------
// WebAssembly npm package
// ---------------------------------------------------------------------------

val wasmNpmDir = layout.buildDirectory.dir("npm").get().asFile
val npmPackageVersion: String by lazy { rootProject.version.toString() }

tasks.register("assembleWasmNpm") {
    group = "wasm"
    description = "Stages the @enaium/thorvg-kmp npm package in build/npm."
    dependsOn(linkWasmModule)
    inputs.property("npmPackageVersion", npmPackageVersion)
    inputs.file(rootProject.file("wasm/thorvg_kmp_glue.js"))
    inputs.file(rootProject.file("wasm/README.md"))
    inputs.file(File(wasmDir, "thorvg_wasm.js"))
    inputs.file(File(wasmDir, "thorvg_wasm.wasm"))
    outputs.dir(wasmNpmDir)
    doLast {
        wasmNpmDir.deleteRecursively()
        wasmNpmDir.mkdirs()
        rootProject.file("wasm/thorvg_kmp_glue.js").copyTo(wasmNpmDir.resolve("thorvg_kmp_glue.js"), overwrite = true)
        rootProject.file("wasm/README.md").copyTo(wasmNpmDir.resolve("README.md"), overwrite = true)
        File(wasmDir, "thorvg_wasm.js").copyTo(wasmNpmDir.resolve("thorvg_wasm.js"), overwrite = true)
        File(wasmDir, "thorvg_wasm.wasm").copyTo(wasmNpmDir.resolve("thorvg_wasm.wasm"), overwrite = true)
        wasmNpmDir.resolve("package.json").writeText(
            """
            {
              "name": "@enaium/thorvg-kmp",
              "version": "$npmPackageVersion",
              "description": "ThorVG WebAssembly module and JavaScript glue for the thorvg-kmp wasmJs target",
              "license": "MIT",
              "type": "module",
              "publishConfig": { "access": "public" },
              "exports": {
                ".": "./thorvg_kmp_glue.js",
                "./thorvg_wasm.js": "./thorvg_wasm.js",
                "./thorvg_wasm.wasm": "./thorvg_wasm.wasm",
                "./package.json": "./package.json"
              },
              "files": ["README.md", "thorvg_kmp_glue.js", "thorvg_wasm.js", "thorvg_wasm.wasm"],
              "homepage": "https://github.com/Enaium/thorvg-kmp",
              "repository": {
                "type": "git",
                "url": "git+https://github.com/Enaium/thorvg-kmp.git"
              }
            }
            """.trimIndent() + "\n",
        )
    }
}

tasks.register<Exec>("publishWasmNpm") {
    group = "publishing"
    description = "Publishes @enaium/thorvg-kmp to npm (token: npm.publish.key)."
    dependsOn("assembleWasmNpm")
    workingDir = wasmNpmDir
    val npmKey = providers.gradleProperty("npm.publish.key")
    val dryRun = providers.gradleProperty("npm.publish.dry-run").map { it.toBoolean() }.getOrElse(false)
    doFirst {
        val key = npmKey.orNull?.takeIf { it.isNotBlank() }
            ?: throw GradleException(
                "npm.publish.key is not set: add it to ~/.gradle/gradle.properties " +
                    "or pass -Pnpm.publish.key=<token>",
            )
        environment("NODE_AUTH_TOKEN", key)
        wasmNpmDir.resolve(".npmrc").writeText("//registry.npmjs.org/:_authToken=\${NODE_AUTH_TOKEN}\n")
    }
    commandLine(
        listOf("npm", "publish", "--access", "public", "--tag", "latest") +
            if (dryRun) listOf("--dry-run") else emptyList(),
    )
}

// Kotlin/Wasm tests cannot synchronously initialize the Emscripten module;
// the Kotlin browser distributions under examples/ are the runtime checks.
tasks.matching { it.name == "wasmJsTest" }.configureEach {
    enabled = false
}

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
    iosArm64()
    iosX64()
    iosSimulatorArm64()
    tvosArm64()
    tvosSimulatorArm64()
    watchosArm64()
    watchosDeviceArm64()
    watchosSimulatorArm64()
    watchosX64()
    linuxX64()
    linuxArm64()
    mingwX64()
    androidNativeArm64()
    androidNativeArm32()
    androidNativeX64()
    androidNativeX86()

    wasmJs {
        browser()
    }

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
