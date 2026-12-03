import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.MavenPublishBaseExtension
import dev.detekt.gradle.extensions.DetektExtension
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.publish.PublishingExtension
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootPlugin
import org.jetbrains.kotlin.gradle.targets.js.npm.NpmExtension
import org.jetbrains.kotlin.gradle.targets.js.npm.tasks.RootPackageJsonTask

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    // Runs `ktjs-dom-kit-ksp` over a module's elements. `apply false`: only the module that
    // defines custom elements applies it, and the processor arrives as a dependency.
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dokka)
}

// A working tree is never a release. Every module derives the version of its *next* release, which
// Maven Central does not have, so the suffix marks it as unreleased: consumers can tell an artifact
// built here from one that was published, and a local publish can never shadow a real version.
// The release workflow passes `-Pktjs.release=true`, which drops the suffix for both the build and
// `printPublishedVersions`. Nothing else reads the flag.
val versionSuffix =
    if (providers.gradleProperty("ktjs.release").map(String::toBoolean).getOrElse(false)) "" else "-SNAPSHOT"
extra["versionSuffix"] = versionSuffix

// Dokka aggregates the four wrapper modules into one API reference. The demo module is not a
// published API surface, so it is not included.
dependencies {
    dokka(project(":ktjs-iconify-types"))
    dokka(project(":ktjs-iconify-utils"))
    dokka(project(":ktjs-iconify-tools"))
    dokka(project(":ktjs-iconify-icon"))
}

dokka {
    dokkaPublications.html {
        moduleName.set("ktjs-iconify")
        outputDirectory.set(layout.buildDirectory.dir("dokka/html"))
    }
}

// GitHub-backed namespace; verified once in the Central Portal. All modules share it.
// Setting the root `group` alone does not propagate to subprojects.
val publishedGroup = "io.github.shijianjs"

// `js.objects.Record` / `js.reflect.unsafeCast` come from kotlin-wrappers' kotlin-js artifact
// (pulled in transitively by kotlin-browser). Wrapper modules that do not depend on the DOM still
// need it for their public types, so add it to every JS main source set.

// npm package versions live in package.json so that Dependabot can update them.
// Subprojects read this map to declare npm(...) dependencies and derive their version.
@Suppress("UNCHECKED_CAST")
val npmVersions: Map<String, String> = run {
    val manifest = JsonSlurper().parse(file("package.json")) as Map<*, *>
    (manifest["dependencies"] as Map<String, String>).mapValues { it.value.toString() }
}
extra["npmVersions"] = npmVersions

// Wrapper revisions are per module: a release only creates new versions for the modules whose
// revision was bumped, so unchanged modules are not re-uploaded (file/size quota and version
// noise). Release Count is per Central deployment, not per module: publishing every pending
// module in one Gradle invocation makes the plugin upload a single deployment.
// See AGENTS.md.
@Suppress("UNCHECKED_CAST")
val wrapperRevisions: Map<String, Int> = run {
    val properties = java.util.Properties()
    file("wrapper-revisions.properties").inputStream().use { properties.load(it) }
    properties.stringPropertyNames().associate { name ->
        name to properties.getProperty(name).trim().toInt()
    }
}
extra["wrapperRevisions"] = wrapperRevisions

// Keep a single webpack instance across the npm workspace; npm otherwise installs
// a second copy for source-map-loader's peer dependency.
val webpackVersion = libs.versions.webpack.get()

plugins.withType<NodeJsRootPlugin> {
    extensions.getByType(NpmExtension::class.java).override("webpack", webpackVersion)
}

// Kotlin 2.5 asks every webpack compilation for `webpack-cli` as a dev dependency, but npm hoists
// `webpack` itself to the workspace root; the launcher resolves the CLI relative to its own path, so
// an executable fails with "CLI for webpack must be installed" unless the CLI sits at the root too.
// The version is the one KGP 2.5.0 generates for the compilations.
tasks.withType<RootPackageJsonTask>().configureEach {
    doLast {
        val rootPackageJson = rootPackageJsonFile.get().asFile
        @Suppress("UNCHECKED_CAST")
        val root = JsonSlurper().parse(rootPackageJson) as MutableMap<String, Any?>
        @Suppress("UNCHECKED_CAST")
        val devDependencies = root.getOrPut("devDependencies") {
            linkedMapOf<String, Any?>()
        } as MutableMap<String, Any?>
        if (devDependencies["webpack-cli"] != "7.2.3") {
            devDependencies["webpack-cli"] = "7.2.3"
            rootPackageJson.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(root)))
        }
    }
}

// The public API must use kotlin-browser's web.* types. Kotlin/JS's own org.w3c.dom.* and
// kotlinx.browser.* compile and run against the same objects, but the compiler treats them as
// unrelated types, which breaks callers that use kotlin-browser. detekt.yml forbids the imports.
subprojects {
    apply(plugin = "dev.detekt")

    extensions.configure<DetektExtension> {
        config.setFrom(rootProject.files("detekt.yml"))
        // The plain detekt task is wired into check; point it at the multiplatform source tree.
        source.setFrom(files("src"))
    }

    // `kotlin.js.JsAny` is used instead of `dynamic` in the public API. The marker is still
    // experimental, so every target has to opt in at the module level.
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension> {
            // ES2020 is the oldest target that emits a real class; below it Kotlin emits
            // `function X() { HTMLElement.call(this) }`, which a DOM constructor rejects with
            // "Please use the 'new' operator". Kotlin 2.5 accepts es5/es2015/es2020, and es2020 is
            // the newest. The value has to be set here, on the js target — `-target` through
            // freeCompilerArgs does nothing.
            targets
                .withType(org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinJsTargetDsl::class.java)
                .configureEach {
                    compilerOptions {
                        target = "es2020"
                    }
                }

            compilerOptions {
                optIn.add("kotlin.js.ExperimentalWasmJsInterop")

                // Kotlin/JS dead-code-eliminates a library's JS output down to the reachable
                // @JsExport roots, which leaves modules without an export surface empty. Keep the
                // whole public API: a library cannot know whether it runs as part of a bundle.
                // Bundling still shakes the unused parts. See AGENTS.md.
                freeCompilerArgs.add("-Xir-dce=false")
            }
            sourceSets.configureEach {
                if (name == "jsMain") {
                    dependencies {
                        api(libs.kotlin.js)
                    }
                }
            }
        }
    }

    // Only the wrapper modules are published and documented; `demo` is the GitHub Pages site.
    if (name.startsWith("ktjs-iconify-")) {
        apply(plugin = "org.jetbrains.dokka")
    }
}

// Publishing is configured once for every module so that coordinates, POM metadata, signing and
// the Maven Central target cannot drift apart.
//
// klibs.io discovers libraries automatically: it reads the POM (url / scm.url must point at the
// GitHub repository) and requires the kotlin-tooling-metadata.json produced by the Kotlin
// Multiplatform plugin. Keep both intact when changing this block.
subprojects {
    if (!name.startsWith("ktjs-iconify-")) return@subprojects

    check(wrapperRevisions.containsKey(name)) {
        "Missing '$name' in wrapper-revisions.properties"
    }

    val module = this

    group = publishedGroup

    apply(plugin = "com.vanniktech.maven.publish")

    // The subproject's Kotlin Multiplatform plugin is applied after this root script runs.
    // Choosing the javadoc jar earlier would hit the "no compatible plugin" branch and the
    // plugin's afterEvaluate default (Dokka HTML) would win.
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        extensions.configure<MavenPublishBaseExtension> {
            // Maven Central requires a javadoc jar, but Dokka's HTML output duplicates its static
            // assets into every module's jar (~1.1 MB each). The API reference is deployed to the
            // Pages site, so publish the required empty jar instead of the HTML copy.
            configureBasedOnAppliedPlugins(javadocJar = JavadocJar.Empty())
        }
    }

    extensions.configure<MavenPublishBaseExtension> {
        publishToMavenCentral(automaticRelease = true)
        signAllPublications()

        // Gradle writes .md5/.sha1 next to every .asc signature. Maven Central does not need
        // them and they count toward the monthly file quota (KTC-5453, gradle/gradle#20232).
        excludeSignatureChecksums()

        pom {
            name.set(module.name)
            description.set(
                module.provider {
                    module.description ?: "Kotlin/JS wrapper for the Iconify ecosystem."
                }
            )
            url.set("https://github.com/shijianjs/ktjs-iconify")
            inceptionYear.set("2026")

            licenses {
                license {
                    name.set("MIT License")
                    url.set("https://github.com/shijianjs/ktjs-iconify/blob/master/LICENSE")
                }
            }

            developers {
                developer {
                    id.set("shijianjs")
                    name.set("shijianjs")
                    url.set("https://github.com/shijianjs")
                }
            }

            scm {
                url.set("https://github.com/shijianjs/ktjs-iconify")
                connection.set("scm:git:git://github.com/shijianjs/ktjs-iconify.git")
                developerConnection.set("scm:git:ssh://git@github.com/shijianjs/ktjs-iconify.git")
            }
        }
    }

    // A plain file repository produces the Maven repository layout — POMs, artifacts, sources,
    // javadoc and the `.asc` signatures — without contacting Central. The release workflow packages
    // one archive per coordinate from it and registers them with the hub.
    // Task name: publishAllPublicationsToHubStagingRepository
    extensions.configure<PublishingExtension> {
        repositories {
            maven {
                name = "hubStaging"
                url = module.layout.buildDirectory.dir("hub-staging").get().asFile.toURI()
            }
        }
    }
}

// Prints "<module>=<version>" for every publishable module. Use it to see which versions a release
// would upload before running publishToMavenCentral, so version derivation stays in the module
// scripts rather than being duplicated in shell.
tasks.register("printPublishedVersions") {
    val publishedModules = subprojects.filter { it.name.startsWith("ktjs-iconify-") }
    doLast {
        publishedModules
            .associate { it.name to it.version.toString() }
            .toSortedMap()
            .forEach { (name, version) -> println("$name=$version") }
    }
}

// Assembles the GitHub Pages site: the documentation at the root, the demo under /demo/ and the API
// reference under /api/.
tasks.register<Sync>("pagesSite") {
    dependsOn(":demo:jsBrowserDistribution", ":docs:docusaurusBuild", "dokkaGeneratePublicationHtml")
    into(layout.buildDirectory.dir("pages"))
    from(layout.buildDirectory.dir("js/docusaurus/docs/build"))
    from(project(":demo").layout.buildDirectory.dir("dist/js/productionExecutable")) {
        into("demo")
    }
    from(layout.buildDirectory.dir("dokka/html")) {
        into("api")
    }
}
