plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        fun register(id: String, implementation: String) {
            create(id) {
                this.id = id
                implementationClass = implementation
            }
        }
        register("boilerplate.android.application", "AndroidApplicationConventionPlugin")
        register("boilerplate.android.library", "AndroidLibraryConventionPlugin")
        register("boilerplate.android.compose", "AndroidComposeConventionPlugin")
        register("boilerplate.android.feature", "AndroidFeatureConventionPlugin")
        register("boilerplate.hilt", "HiltConventionPlugin")
        register("boilerplate.jvm.library", "JvmLibraryConventionPlugin")
    }
}
