import org.gradle.internal.os.OperatingSystem
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kmp.library) apply false
}

// ==================== Project coordinates ====================
allprojects {
    group = "cn.enaium.thorvg"
    // <this library's version>-fixed.<pinned ThorVG release>: the wrapper is
    // versioned on its own, and the suffix records the exact upstream release
    // it wraps.
    version = "1.0.0-fixed.1.1.4"
}


// ==================== Local Apple verification ====================
// The Test workflow intentionally has no macOS runner. This aggregate mirrors
// its former Apple publication step so signing and local Maven resolution can
// be verified on a Mac before publishing.
tasks.register("publishAppleToMavenLocal") {
    group = "verification"
    description = "Publishes every Apple klib and darwin JNI artifact to Maven Local."
    dependsOn(
        ":thorvg-kmp:publishKotlinMultiplatformPublicationToMavenLocal",
        ":thorvg-kmp:publishJvmPublicationToMavenLocal",
        ":thorvg-kmp:publishMacosArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishMacosX64PublicationToMavenLocal",
        ":thorvg-kmp:publishIosArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishIosX64PublicationToMavenLocal",
        ":thorvg-kmp:publishIosSimulatorArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishTvosArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishTvosSimulatorArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishWatchosArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishWatchosDeviceArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishWatchosSimulatorArm64PublicationToMavenLocal",
        ":thorvg-kmp:publishWatchosX64PublicationToMavenLocal",
        ":jni-jvm-darwin-aarch64:publishToMavenLocal",
        ":jni-jvm-darwin-x86_64:publishToMavenLocal",
    )
}


// ==================== Browser resources for Kotlin/Wasm ====================
// The standard Kotlin/Wasm browser tasks (wasmJsBrowserDevelopmentRun /
// wasmJsBrowserDistribution) load one shared resource directory: the browser
// bootstrap, the Emscripten SDL3/ThorVG modules and the ThorVG test assets.

val wasmBrowserDir = layout.buildDirectory.dir("wasm-browser")
val wasmNpmDir = layout.buildDirectory.dir("wasm-npm")
val wasmExampleAssets = listOf(
    "test0.svg", "test1.svg", "test2.svg", "test3.svg", "test4.svg",
    "test.png", "test.jpg", "test.webp", "rawimage_200x300.raw",
    "test.lot", "PublicSans-Regular.ttf",
)

val stageWasmNpmPackageJson = tasks.register<Copy>("stageWasmNpmPackageJson") {
    from(layout.projectDirectory.dir("wasm/browser")) {
        include("package.json")
    }
    into(wasmNpmDir)
}

val npmInstallWasmBrowser = tasks.register<Exec>("npmInstallWasmBrowser") {
    group = "wasm"
    description = "Installs @enaium/sdl-kmp for the browser resource bundle."
    dependsOn(stageWasmNpmPackageJson)
    workingDir = wasmNpmDir.get().asFile
    commandLine("npm", "install", "--no-audit", "--no-fund")
    inputs.file(wasmNpmDir.map { it.file("package.json") })
    outputs.dir(wasmNpmDir.map { it.dir("node_modules") })
}

val installThorvgWasmPackage = tasks.register<Sync>("installThorvgWasmPackage") {
    group = "wasm"
    description = "Copies the staged @enaium/thorvg-kmp package next to the SDL package."
    dependsOn(":thorvg-kmp:assembleWasmNpm", npmInstallWasmBrowser)
    from(project(":thorvg-kmp").layout.buildDirectory.dir("npm"))
    into(wasmNpmDir.map { it.dir("node_modules/@enaium/thorvg-kmp") })
}

val stageWasmBrowser = tasks.register<Sync>("stageWasmBrowser") {
    group = "wasm"
    description = "Stages the browser bootstrap, SDL3/ThorVG modules and ThorVG test assets."
    dependsOn(installThorvgWasmPackage)
    into(wasmBrowserDir)
    from(layout.projectDirectory.dir("wasm/browser")) {
        include("*.mjs", "*.html")
    }
    from(wasmNpmDir.map { it.dir("node_modules/@enaium/sdl-kmp") }) {
        into("vendor/@enaium/sdl-kmp")
    }
    from(wasmNpmDir.map { it.dir("node_modules/@enaium/thorvg-kmp") }) {
        into("vendor/@enaium/thorvg-kmp")
    }
    from(layout.projectDirectory.dir("thorvg/test/resources")) {
        include(wasmExampleAssets)
        into("assets/thorvg/test/resources")
    }
}

// ==================== Example shared configuration ====================
subprojects {
    if (!path.startsWith(":examples:thorvg_") || path == ":examples:thorvg_android") {
        return@subprojects
    }
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        tasks.matching { it.name == "wasmJsProcessResources" }.configureEach {
            dependsOn(":stageWasmBrowser")
        }
        tasks.withType<JavaExec>().configureEach {
            if (name == "jvmRun") {
                workingDir = rootProject.projectDir
                if (OperatingSystem.current().isMacOsX) {
                    jvmArgs("--enable-native-access=ALL-UNNAMED", "-XstartOnFirstThread")
                }
            }
        }
        tasks.withType<Exec>().matching { it.name.startsWith("runDebugExecutable") }.configureEach {
            workingDir = rootProject.projectDir
        }
    }
}


// Kotlin/Native creates run tasks with their own default working directory
// after the example build scripts are evaluated. Reset it once everything is
// configured so the repository-relative test assets resolve.
gradle.projectsEvaluated {
    subprojects {
        tasks.withType<Exec>().matching { it.name.startsWith("runDebugExecutable") }.configureEach {
            workingDir = rootProject.projectDir
        }
    }
    val browserProjects = subprojects.filter {
        it.path.startsWith(":examples:thorvg_") && it.path != ":examples:thorvg_android"
    } + project(":benchmarks")
    tasks.register("buildWasmBrowserDistributions") {
        group = "wasm"
        description = "Builds every example and benchmark with Kotlin's wasmJsBrowserDistribution."
        dependsOn(browserProjects.map { "${it.path}:wasmJsBrowserDistribution" })
    }
}
