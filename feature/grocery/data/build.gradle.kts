plugins {
    alias(libs.plugins.boilerplate.android.library)
    alias(libs.plugins.boilerplate.hilt)
}

android {
    namespace = "com.example.boilerplate.feature.grocery.data"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.feature.grocery.domain)
    testImplementation(projects.core.testing)
}
