import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Apply after the application or library convention plugin. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        (extensions.getByName("android") as CommonExtension).buildFeatures.compose = true
        dependencies {
            val bom = platform(catalog.lib("androidx-compose-bom"))
            add("implementation", bom)
            add("androidTestImplementation", bom)
            add("implementation", catalog.lib("androidx-compose-ui"))
            add("implementation", catalog.lib("androidx-compose-material3"))
            add("implementation", catalog.lib("androidx-compose-ui-tooling-preview"))
            add("debugImplementation", catalog.lib("androidx-compose-ui-tooling"))
        }
    }
}
