plugins {
    alias(libs.plugins.boilerplate.android.feature)
}

android {
    namespace = "com.example.boilerplate.feature.auth.presentation"
}

dependencies {
    implementation(projects.feature.auth.domain)
}
