import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** A feature's presentation module: Android library with Compose and Hilt. */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("boilerplate.android.library")
        pluginManager.apply("boilerplate.android.compose")
        pluginManager.apply("boilerplate.hilt")
        dependencies {
            add("implementation", project(":core:designsystem"))
            add("implementation", catalog.lib("androidx-hilt-viewmodel-compose"))
            add("implementation", catalog.lib("androidx-lifecycle-runtime-compose"))
            add("implementation", catalog.lib("androidx-lifecycle-viewmodel"))
            add("testImplementation", project(":core:testing"))
        }
    }
}
