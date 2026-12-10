/*
 * Per-OS/arch JNI artifact: linux-aarch64.
 * Ships libthorvg_jni.so as a classpath resource at
 * /cn/enaium/thorvg/native/linux-aarch64/, which NativeLoader extracts and loads.
 */
plugins {
    `java-library`
    alias(libs.plugins.maven.publish)
}

group = rootProject.group
version = rootProject.version

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

extra["thorvgJniOs"] = "linux"
extra["thorvgJniArch"] = "aarch64"
extra["thorvgJniLibFile"] = "libthorvg_jni.so"
extra["thorvgTarget"] = "linuxArm64"

apply(from = rootProject.file("gradle/jni-artifact.gradle.kts"))

// ---------------------------------------------------------------------------
// Publishing
// ---------------------------------------------------------------------------

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()
    coordinates(
        groupId = group.toString(),
        artifactId = "thorvg-kmp-jni-jvm-linux-aarch64",
        version = version.toString(),
    )
    pom {
        name.set("thorvg-kmp-jni-jvm-linux-aarch64")
        description.set(
            "Prebuilt JNI shared library for thorvg-kmp on linux/aarch64. " +
                "Loaded automatically by NativeLoader; not intended to be depended on directly.",
        )
        url.set("https://github.com/Enaium/thorvg-kmp")
        inceptionYear.set("2026")
        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/license/mit")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("Enaium")
            }
        }
        scm {
            url.set("https://github.com/Enaium/thorvg-kmp")
            connection.set("scm:git:git@github.com:Enaium/thorvg-kmp.git")
            developerConnection.set("scm:git:git@github.com:Enaium/thorvg-kmp.git")
        }
        issueManagement {
            system.set("GitHub")
            url.set("https://github.com/Enaium/thorvg-kmp/issues")
        }
    }
}
