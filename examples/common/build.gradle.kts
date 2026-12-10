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

    macosArm64()
    macosX64()
    linuxX64()
    linuxArm64()
    mingwX64()
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain {
            dependencies {
                api(project(":thorvg-kmp"))
                implementation(libs.sdl.kmp)
            }
        }
    }
}

tasks.withType<JavaExec>().configureEach {
    if (name == "jvmRun") {
        workingDir = rootProject.projectDir
    }
}
