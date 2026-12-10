pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenLocal()
        mavenCentral()
        // Kotlin/Wasm's toolchain downloads Node and Binaryen from their
        // release servers. PREFER_SETTINGS hides the repositories the plugin
        // adds per-project, so declare the same Ivy layouts here.
        ivy("https://nodejs.org/dist") {
            patternLayout {
                artifact("v[revision]/[artifact]-v[revision]-[classifier].[ext]")
            }
            metadataSources { artifact() }
            content { includeGroup("org.nodejs") }
        }
        ivy("https://github.com/WebAssembly/binaryen/releases/download") {
            patternLayout {
                artifact("version_[revision]/binaryen-version_[revision]-[classifier].[ext]")
            }
            metadataSources { artifact() }
            content { includeGroup("com.github.webassembly") }
        }
    }
}

rootProject.name = "thorvg-kmp"

include(":thorvg-kmp")
include(":benchmarks")
include(":benchmarks:android-app")
project(":benchmarks:android-app").projectDir = file("benchmarks/android-app")

// Per-OS/arch JNI artifacts that bundle the prebuilt libthorvg_jni shared
// library as a classpath resource. NativeLoader extracts the matching one at
// runtime.
listOf(
    "linux-x86_64",
    "linux-aarch64",
    "darwin-x86_64",
    "darwin-aarch64",
    "windows-x86_64",
).forEach { classifier ->
    val name = ":jni-jvm-$classifier"
    include(name)
    project(name).projectDir = file("jni/jvm/$classifier")
}

// Android library packaging the per-ABI libthorvg_jni.so. Consumers get the
// native library by depending on :thorvg-kmp (its android variant depends on
// this AAR).
include(":android-jvm")
project(":android-jvm").projectDir = file("jni/android-jvm")

// ==================== Examples ====================
include(":examples:common")
include(":examples:thorvg_shapes")
include(":examples:thorvg_gradients")
include(":examples:thorvg_scene")
include(":examples:thorvg_picture")
include(":examples:thorvg_svg")
include(":examples:thorvg_lottie")
include(":examples:thorvg_text")
include(":examples:thorvg_android")
project(":examples:thorvg_android").projectDir = file("examples/thorvg_android/app")
