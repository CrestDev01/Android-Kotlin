plugins {
    alias(libs.plugins.boilerplate.android.library)
    alias(libs.plugins.boilerplate.hilt)
}

android {
    namespace = "com.example.boilerplate.feature.auth.data"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.firebase)
    implementation(projects.feature.auth.domain)
}
