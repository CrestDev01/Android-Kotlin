pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "AndroidBoilerplate"

include(":app")
include(":core:common", ":core:designsystem", ":core:database", ":core:firebase", ":core:testing")
listOf("auth", "grocery").forEach { feature ->
    include(":feature:$feature:domain", ":feature:$feature:data", ":feature:$feature:presentation")
}
