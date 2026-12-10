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
    }
}

// The examples resolve the ThorVG test assets (fonts/SVG) by
// repository-relative path, so every run starts at the repository root.
val exampleOutputDir = rootProject.layout.buildDirectory.dir("thorvg-examples")

tasks.withType<JavaExec>().configureEach {
    if (name == "jvmRun") {
        workingDir = rootProject.projectDir
        doFirst { exampleOutputDir.get().asFile.mkdirs() }
        environment("THORVG_EXAMPLE_OUTPUT", exampleOutputDir.get().asFile.absolutePath)
    }
}

tasks.withType<Exec>().matching { it.name.startsWith("runDebugExecutable") }.configureEach {
    workingDir = rootProject.projectDir
    doFirst { exampleOutputDir.get().asFile.mkdirs() }
    environment("THORVG_EXAMPLE_OUTPUT", exampleOutputDir.get().asFile.absolutePath)
}
