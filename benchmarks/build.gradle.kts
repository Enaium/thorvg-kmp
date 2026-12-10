import org.gradle.internal.os.OperatingSystem
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

group = rootProject.group
version = rootProject.version

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
        mainRun {
            mainClass = "cn.enaium.thorvg.benchmark.Main_jvmKt"
        }
    }

    android {
        namespace = "cn.enaium.thorvg.benchmark"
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

    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "app.js"
            }
        }
        binaries.executable()
    }

    macosArm64 { binaries.executable() }
    macosX64 { binaries.executable() }
    linuxX64 { binaries.executable() }
    linuxArm64 { binaries.executable() }
    mingwX64 { binaries.executable() }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":thorvg-kmp"))
                implementation(libs.sdl.kmp)
                implementation(libs.kotlinx.io.core)
            }
        }

        getByName("wasmJsMain") {
            resources.srcDir(rootProject.layout.buildDirectory.dir("wasm-browser"))
        }
    }
}

tasks.withType<JavaExec>().configureEach {
    if (name == "jvmRun") {
        workingDir = rootProject.projectDir
        if (OperatingSystem.current().isMacOsX) {
            jvmArgs("--enable-native-access=ALL-UNNAMED", "-XstartOnFirstThread")
        }
    }
}

tasks.matching { it.name == "wasmJsProcessResources" }.configureEach {
    dependsOn(":stageWasmBrowser")
}

gradle.projectsEvaluated {
    tasks.withType<Exec>().matching { it.name.startsWith("runDebugExecutable") }.configureEach {
        workingDir = rootProject.projectDir
    }
}
