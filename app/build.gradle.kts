import com.android.build.api.artifact.SingleArtifact
import org.w3c.dom.Element
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory

buildscript {
    // This block compiles on its own, without the imports or the script's other declarations.
    // Settings come from any Gradle property source, as the SDK's own template reads them, else the gitignored
    // local.properties. TPP's build host writes its own into gradle.properties; the commit hook keeps them out of the
    // committed one (gradle-properties-build-host).
    val local =
        java.util.Properties().apply {
            rootDir
                .resolve("local.properties")
                .takeIf { it.isFile }
                ?.reader()
                ?.use(::load)
        }
    project.extensions.extraProperties["localProperties"] = local

    fun prop(key: String): String? = project.findProperty(key)?.toString() ?: local.getProperty(key)
    // Which build-host settings gradle.properties carries, by name only: their values may hold the TAK credential.
    listOf(rootDir, projectDir)
        .map { it.resolve("gradle.properties") }
        .filter { it.isFile }
        .flatMap { file ->
            java.util
                .Properties()
                .apply { file.reader().use(::load) }
                .stringPropertyNames()
                .filter { it.startsWith("takrepo.") || it.startsWith("sdk.path") || it == "takdev.plugin" || "org.gradle.project." in it }
        }.takeIf { it.isNotEmpty() }
        ?.let { project.logger.lifecycle("gradle.properties sets ${it.sorted().joinToString()}") }
    // takdev would otherwise add the Maven local repository, whose artifacts nobody can verify.
    // It reads both keys, from any property source.
    check(listOf("takrepo.requireMavenLocal", "requireMavenLocal").all { prop(it) == null }) {
        "takrepo.requireMavenLocal and requireMavenLocal must not be set"
    }
    val takrepo = prop("takrepo.url") // devkit mode: set only where the TAK repo is reachable
    repositories {
        if (takrepo != null) {
            // The TAK credential goes to one repo, for one group, and Central never serves that group. Filters on these
            // repositories only, never exclusiveContent: that edits every repository added later, and TPP's init script
            // adds back its own after the build has used it, which Gradle refuses.
            maven(takrepo) {
                credentials {
                    username = prop("takrepo.user")
                    password = prop("takrepo.password")
                }
                content { includeGroup("com.atakmap.gradle") }
            }
            mavenCentral { content { excludeGroupByRegex("""com\.atakmap(\..+)?""") } } // whatever takdev depends on
        }
    }
    dependencies {
        if (takrepo != null) {
            project.logger.lifecycle("ATAK SDK: devkit mode, from ${java.net.URI(takrepo).host}")
            classpath("com.atakmap.gradle:atak-gradle-takdev:3.5.3") // exact pin, never a dynamic version
        } else {
            // Local mode: takdev.plugin, else sdk.path, else the SDK samples layout (two folders below the SDK).
            val jar =
                prop("takdev.plugin")?.let(::File)
                    ?: prop("sdk.path")?.let { File(it, "atak-gradle-takdev.jar") }
                    ?: rootDir.resolve("../../atak-gradle-takdev.jar").takeIf { it.isFile }
                    ?: error("Set sdk.path in local.properties, or build with -PsdkFree=true")
            val sha256 =
                java.security.MessageDigest
                    .getInstance("SHA-256")
                    .digest(jar.readBytes())
                    .joinToString("") { "%02x".format(it) }
            // This jar runs inside the build with full access: accept only takdev 3.5.3.
            val takdev353 = "50b05fd4fe7600042ab6e63a05bf688c955a300beb682bfeca973ec93cad0436" // pragma: allowlist secret
            check(sha256 == takdev353) { "$jar is not takdev 3.5.3" }
            project.logger.lifecycle("ATAK SDK: local, ${jar.parentFile}")
            classpath(files(jar))
        }
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Read once, in the buildscript block above.
val local = extra["localProperties"] as Properties

fun prop(key: String): String? = findProperty(key)?.toString() ?: local.getProperty(key)

val atakVersion = providers.gradleProperty("atakVersion").get()
val pluginVersion = providers.gradleProperty("pluginVersion").get()
val devKit = prop("takrepo.url") != null

// The build settings takdev reads while it applies (the SDK's documented build interface).
extra["ATAK_VERSION"] = atakVersion
extra["isDevKitEnabled"] =
    object : groovy.lang.Closure<Boolean>(this) {
        fun doCall() = devKit
    }
extra["takrepoUrl"] = prop("takrepo.url").orEmpty()
extra["takrepoUser"] = prop("takrepo.user").orEmpty()
extra["takrepoPassword"] = prop("takrepo.password").orEmpty()
// Devkit mode: no takrepo.devkit.version, as in the SDK's samples. takdev takes the newest patch release of atakVersion
// on the TAK repo: that repo has not had the local SDK's exact release (TPP, 2026-10-26).
// Every com.atakmap artifact comes from the TAK repo, never Google or Central (their filters below). Declared before
// takdev applies, because takdev uses its own repositories while it applies. Filters, not exclusiveContent (buildscript
// block above).
if (devKit) {
    repositories {
        maven(prop("takrepo.url")!!) {
            name = "takrepoAtak"
            credentials {
                username = prop("takrepo.user")
                password = prop("takrepo.password")
            }
            content { includeGroupByRegex("""com\.atakmap(\..+)?""") }
        }
    }
}
apply(plugin = "atak-takdev-plugin")
// Devkit mode: takdev logs only "Failed to resolve remote" when the SDK does not resolve, and not which version it took.
// Resolve atakVersion's patch releases as takdev does and name the version found or each failure's causes; Gradle's
// messages carry no credentials.
if (devKit) {
    val sdk = "[$atakVersion,${atakVersion.substringBeforeLast('.')}.${atakVersion.substringAfterLast('.').toInt() + 1})"

    fun causes(t: Throwable) = generateSequence(t) { it.cause }.joinToString(" <- ") { it.message?.lineSequence()?.first() ?: "$it" }
    for (module in listOf("api", "javadoc")) {
        val probe = configurations.detachedConfiguration(dependencies.create("com.atakmap.app.civ.common:$module:$sdk"))
        probe.incoming.resolutionResult.root.dependencies.forEach {
            when (it) {
                is org.gradle.api.artifacts.result.ResolvedDependencyResult -> logger.lifecycle("ATAK SDK $module: ${it.selected.id}")
                is org.gradle.api.artifacts.result.UnresolvedDependencyResult -> logger.lifecycle("ATAK SDK $module: ${causes(it.failure)}")
            }
        }
        probe.incoming
            .artifactView {
                lenient(
                    true,
                )
            }.artifacts.failures
            .forEach { logger.lifecycle("ATAK SDK $module artifact: ${causes(it)}") }
    }
}

repositories {
    // takdev adds a project repository, which hides the settings repositories here.
    google { content { excludeGroupByRegex("""com\.atakmap(\..+)?""") } }
    mavenCentral { content { excludeGroupByRegex("""com\.atakmap(\..+)?""") } }
}

// Layout AAaaMMmmpp: ATAK major and minor, then the plugin's major, minor and patch, two digits each (a leading
// zero drops). ATAK 5.6 with 1.2.3 gives 506_010_203. The ATAK baseline leads, so moving to a newer ATAK always
// upgrades. The maximum stays below Android's 2_100_000_000.
fun versionCodeOf(
    plugin: String,
    atak: String,
): Int {
    val (major, minor, patch) = plugin.substringBefore('+').split('.').map(String::toInt)
    val (atakMajor, atakMinor) = atak.split('.').map(String::toInt)
    require(atakMajor in 1..20 && listOf(atakMinor, major, minor, patch).all { it in 0..99 }) {
        "$plugin for ATAK $atak does not fit the versionCode layout"
    }
    return (atakMajor * 100 + atakMinor) * 1_000_000 + major * 10_000 + minor * 100 + patch
}

android {
    namespace = "fi.opendefence.atak.plugintemplate"
    compileSdk = 36
    defaultConfig {
        minSdk = 21
        targetSdk = 36
        // From gradle.properties: TPP builds have no .git, so never takdev's git-based versions.
        versionName = pluginVersion
        versionCode = versionCodeOf(pluginVersion, atakVersion)
    }
    // Code that only one ATAK line needs: src/atak<major.minor>/kotlin, built only when atakVersion names that line.
    sourceSets["main"].kotlin.srcDir("src/atak${atakVersion.substringBeforeLast('.')}/kotlin")
    flavorDimensions += "application"
    productFlavors {
        create("civ") {
            dimension = "application"
            manifestPlaceholders["atakApiVersion"] = "com.atakmap.app@$atakVersion.CIV"
        }
    }
    // The SDK development key, trusted only by developer ATAK; nothing secret in the repo.
    // Set only when all four settings exist, so a missing one never nulls AGP's debug config.
    val (keyFile, storePass, alias, keyPass) =
        listOf("takDebugKeyFile", "takDebugKeyFilePassword", "takDebugKeyAlias", "takDebugKeyPassword").map(::prop)
    if (keyFile != null && storePass != null && alias != null && keyPass != null) {
        signingConfigs.getByName("debug") {
            storeFile = rootProject.file(keyFile) // absolute stays absolute; relative means the repo root
            storePassword = storePass
            keyAlias = alias
            keyPassword = keyPass
        }
    } else {
        logger.warn("No takDebugKey* settings in local.properties: debug APKs get the Android debug key, which developer ATAK refuses")
    }
    buildTypes {
        debug { matchingFallbacks += "sdk" } // takdev's devkit variants, which TPP builds with
        release {
            // Unsigned: TAK.gov's TPP signs it.
            isMinifyEnabled = true
            proguardFiles("proguard-rules.pro") // never proguard-android-optimize.txt
            matchingFallbacks += "odk"
            vcsInfo.include = false // TPP builds have no .git: the same bytes from a checkout or an archive
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { jniLibs { useLegacyPackaging = true } } // takdev's lint fails release builds without it
    bundle { storeArchive { enable = false } } // TAK's inner signing check needs it off
    lint {
        warningsAsErrors = true
    }
}

// The merged manifest exports exactly the discovery stub and requests no permission. Anything but an absent
// attribute or a literal false counts as exported, so a resource reference cannot hide one.
androidComponents.onVariants { variant ->
    val manifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
    val checkSurface =
        tasks.register("check${variant.name.replaceFirstChar { it.uppercase() }}ManifestSurface") {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            inputs.file(manifest)
            doLast {
                val ns = "http://schemas.android.com/apk/res/android"
                val doc =
                    DocumentBuilderFactory
                        .newInstance()
                        .apply {
                            isNamespaceAware = true
                            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                        }.newDocumentBuilder()
                        .parse(manifest.get().asFile)

                fun names(
                    vararg tags: String,
                    keep: (Element) -> Boolean = { true },
                ) = tags
                    .flatMap { tag -> doc.getElementsByTagName(tag).let { l -> List(l.length) { l.item(it) as Element } } }
                    .filter(keep)
                    .map { it.getAttributeNS(ns, "name") }
                    .toSet()
                val exported =
                    names("activity", "activity-alias", "service", "receiver", "provider") {
                        it.getAttributeNS(ns, "exported") !in setOf("", "false")
                    }
                val permissions = names("uses-permission", "uses-permission-sdk-23")
                check(exported == setOf("com.atakmap.app.component")) { "Exported components: $exported" }
                check(permissions.isEmpty()) { "Requested permissions: $permissions" }
            }
        }
    tasks.named("check") { dependsOn(checkSurface) }
}

dependencies {
    implementation(project(":core"))
    compileOnly(libs.kotlin.stdlib) // ATAK provides it; takdev adds ATAK's main.jar compileOnly
}
