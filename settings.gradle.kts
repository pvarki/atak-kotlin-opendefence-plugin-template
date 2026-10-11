pluginManagement {
    repositories {
        google()
        mavenCentral() // no Gradle plugin portal: one host less to trust
    }
}

dependencyResolutionManagement {
    repositories {
        // No Maven local, no JitPack, no dynamic versions: everything is hash-verifiable (fenced).
        google()
        mavenCentral()
    }
}

rootProject.name = "atak-kotlin-opendefence-plugin-template"

include(":core")
// :app needs the ATAK SDK, which may not be redistributed; -PsdkFree=true checks everything else.
if (providers.gradleProperty("sdkFree").orNull != "true") include(":app")
