import org.gradle.internal.os.OperatingSystem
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
        mainRun {
            mainClass = "cn.enaium.thorvg.benchmark.Main_jvmKt"
        }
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

gradle.projectsEvaluated {
    tasks.withType<Exec>().matching { it.name.startsWith("runDebugExecutable") }.configureEach {
        workingDir = rootProject.projectDir
    }
}
