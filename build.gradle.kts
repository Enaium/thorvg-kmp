import org.gradle.internal.os.OperatingSystem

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


// ==================== Shared wasm runtime for examples ====================
// The per-example wasmJs executables share one staged runtime directory:
// the Emscripten SDL3 and ThorVG modules, their npm packages, test assets and
// the browser/Node hosts. `:examples:<name>:stageWasmApp` copies each app in.

val wasmRuntime = layout.buildDirectory.dir("wasm-runtime")
val wasmExampleAssets = listOf(
    "test0.svg", "test1.svg", "test2.svg", "test3.svg", "test4.svg",
    "test.png", "test.jpg", "test.webp", "rawimage_200x300.raw",
    "test.lot", "PublicSans-Regular.ttf",
)

val stageWasmRuntimeFiles = tasks.register<Copy>("stageWasmRuntimeFiles") {
    from(layout.projectDirectory.dir("examples/wasm")) {
        include("*.mjs", "*.json", "*.html")
    }
    from(layout.projectDirectory.dir("thorvg/test/resources")) {
        include(wasmExampleAssets)
        into("assets/thorvg/test/resources")
    }
    into(wasmRuntime)
}

val npmInstallWasmRuntime = tasks.register<Exec>("npmInstallWasmRuntime") {
    group = "wasm"
    description = "Installs @enaium/sdl-kmp into the shared wasm runtime."
    dependsOn(stageWasmRuntimeFiles)
    workingDir = wasmRuntime.get().asFile
    commandLine("npm", "install", "--no-audit", "--no-fund")
    inputs.file(wasmRuntime.map { it.file("package.json") })
    outputs.dir(wasmRuntime.map { it.dir("node_modules") })
}

val installThorvgWasmPackage = tasks.register<Sync>("installThorvgWasmPackage") {
    group = "wasm"
    description = "Copies the staged @enaium/thorvg-kmp package into the wasm runtime."
    dependsOn(":thorvg-kmp:assembleWasmNpm", npmInstallWasmRuntime)
    from(project(":thorvg-kmp").layout.buildDirectory.dir("npm"))
    into(wasmRuntime.map { it.dir("node_modules/@enaium/thorvg-kmp") })
}

tasks.register("stageWasmRuntime") {
    group = "wasm"
    description = "Stages the shared SDL3 + ThorVG wasm runtime and npm packages."
    dependsOn(installThorvgWasmPackage)
}


// ==================== Example wasmJs targets ====================
// Each cross-platform example is also a standalone Kotlin/Wasm executable.
// The shared runtime (SDL3 + ThorVG Emscripten modules and test assets) lives
// in build/wasm-runtime; stageWasmApp copies the example under runtime/apps.
subprojects {
    if (!path.startsWith(":examples:thorvg_") || path == ":examples:thorvg_android") {
        return@subprojects
    }
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        val exampleName = name
        val appModule = "thorvg-kmp-examples-$exampleName.mjs"
        val runtimeDir = rootProject.layout.buildDirectory.dir("wasm-runtime")
        val wasmOutput = layout.buildDirectory.dir("compileSync/wasmJs/main/developmentExecutable/kotlin")

        tasks.register<Copy>("stageWasmApp") {
            group = "wasm"
            description = "Stages this example under the shared wasm runtime."
            dependsOn("compileDevelopmentExecutableKotlinWasmJs")
            dependsOn(":stageWasmRuntime")
            from(wasmOutput)
            into(runtimeDir.map { it.dir("apps/$exampleName") })
            doLast {
                val module = runtimeDir.get().dir("apps/$exampleName").file(appModule).asFile
                check(module.isFile) { "expected wasm module $module" }
            }
        }

        tasks.register<Exec>("runWasm") {
            group = "wasm"
            description = "Runs this example headlessly under Node with the SDL dummy driver."
            dependsOn("stageWasmApp")
            workingDir = rootProject.projectDir
            commandLine("node", runtimeDir.get().file("runner.mjs").asFile.absolutePath, exampleName)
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
    val wasmExamples = subprojects.filter {
        it.path.startsWith(":examples:thorvg_") && it.path != ":examples:thorvg_android"
    }
    tasks.register("stageWasmExamples") {
        group = "wasm"
        description = "Stages every example under build/wasm-runtime/apps."
        dependsOn(wasmExamples.map { "${it.path}:stageWasmApp" })
    }
    tasks.register("runAllWasmExamples") {
        group = "wasm"
        description = "Runs every example headlessly under Node."
        dependsOn(wasmExamples.map { "${it.path}:runWasm" })
    }
}
