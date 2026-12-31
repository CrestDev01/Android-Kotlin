plugins {
    alias(libs.plugins.boilerplate.android.feature)
}

android {
    namespace = "com.example.boilerplate.feature.grocery.presentation"
    defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
}

dependencies {
    implementation(projects.feature.grocery.domain)

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
