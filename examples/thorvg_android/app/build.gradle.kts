plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "cn.enaium.thorvg.example.android"
    compileSdk = 36

    defaultConfig {
        applicationId = "cn.enaium.thorvg.example.android"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = rootProject.version.toString()
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":thorvg-kmp"))
}
