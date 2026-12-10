import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

group = rootProject.group
version = rootProject.version

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    macosArm64 { binaries.executable() }
    macosX64 { binaries.executable() }
    linuxX64 { binaries.executable() }
    linuxArm64 { binaries.executable() }
    mingwX64 { binaries.executable() }

    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "app.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        jvm {
            mainRun {
                mainClass = "cn.enaium.thorvg.example.gradients.Main_jvmKt"
            }
        }

        commonMain {
            dependencies {
                implementation(project(":examples:common"))
            }
        }

        getByName("wasmJsMain") {
            resources.srcDir(rootProject.layout.buildDirectory.dir("wasm-browser"))
        }
    }
}
