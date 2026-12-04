import dev.detekt.gradle.extensions.DetektExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
}

val ktlintPlugin = libs.plugins.ktlint.get().pluginId
val ktlintVersion = libs.versions.ktlint.get()
val detektPlugin = libs.plugins.detekt.get().pluginId
val composeRules = libs.composeRules.detekt

// Style checks for every module: ktlint checks the layout of the code, detekt looks for
// code smells. Run both with ./gradlew ktlintCheck detekt, and let ktlint fix layout with
// ./gradlew ktlintFormat. The rules live in .editorconfig and config/detekt/detekt.yml.
subprojects {
    apply(plugin = ktlintPlugin)
    apply(plugin = detektPlugin)

    extensions.configure<KtlintExtension> {
        version = ktlintVersion
        filter {
            exclude { it.file.path.contains("${File.separator}build${File.separator}") }
        }
    }

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        // Check every source set, including the multiplatform ones like commonMain.
        source.setFrom(layout.projectDirectory.dir("src"))
    }

    dependencies {
        "detektPlugins"(composeRules)
    }
}
