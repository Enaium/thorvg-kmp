plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

group = rootProject.group
version = rootProject.version

kotlin {
    wasmJs {
        nodejs()
        binaries.executable()
    }

    sourceSets {
        wasmJsMain {
            dependencies {
                implementation(project(":thorvg-kmp"))
            }
        }
    }
}

val glue = rootProject.file("thorvg-kmp/build/npm/thorvg_kmp_glue.js")
val kotlinApp = layout.buildDirectory.file(
    "compileSync/wasmJs/main/developmentExecutable/kotlin/thorvg-kmp-examples-thorvg_wasm.mjs",
)

tasks.register<Exec>("runWasm") {
    group = "wasm"
    description = "Runs the Kotlin/Wasm example under Node with the ThorVG wasm module preloaded."
    dependsOn("compileDevelopmentExecutableKotlinWasmJs", ":thorvg-kmp:assembleWasmNpm")
    doFirst {
        val runner = layout.buildDirectory.file("wasm-runner/run.mjs").get().asFile
        runner.parentFile.mkdirs()
        runner.writeText(
            "import { pathToFileURL } from \"node:url\";\n" +
                "const { initThorVG } = await import(pathToFileURL(\"${glue.absolutePath}\").href);\n" +
                "await initThorVG();\n" +
                "import { readFileSync } from \"node:fs\";\n" +
                "const font = readFileSync(\"${rootProject.file("thorvg/test/resources/PublicSans-Regular.ttf").absolutePath}\");\n" +
                "globalThis.__thorvgKmp.call(\"tvg_engine_init\", [0]);\n" +
                "const data = globalThis.__thorvgKmp.alloc(font.length);\n" +
                "globalThis.__thorvgKmp.writeBytesBase64(data, font.toString(\"base64\"));\n" +
                "const name = globalThis.__thorvgKmp.writeUtf8(\"PublicSans\");\n" +
                "const mime = globalThis.__thorvgKmp.writeUtf8(\"ttf\");\n" +
                "globalThis.__thorvgKmp.call(\"tvg_font_load_data\", [name, data, font.length, mime, 1]);\n" +
                "const svg = readFileSync(\"${rootProject.file("thorvg/test/resources/test1.svg").absolutePath}\");\n" +
                "globalThis.__thorvgKmp.writeVirtualFile(\"/test.svg\", svg.toString(\"base64\"));\n" +
                "await import(pathToFileURL(\"${kotlinApp.get().asFile.absolutePath}\").href);\n" +
                "const gif = globalThis.__thorvgKmp.readVirtualFile(\"/test.gif\");\n" +
                "console.log(\"[wasm] gif bytes=\" + Buffer.from(gif, \"base64\").length);\n" +
                "globalThis.__thorvgKmp.call(\"tvg_engine_term\", []);\n",
        )
        commandLine("node", runner.absolutePath)
    }
}
