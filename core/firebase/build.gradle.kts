plugins {
    alias(libs.plugins.boilerplate.android.library)
    alias(libs.plugins.boilerplate.hilt)
}

android {
    namespace = "com.example.boilerplate.core.firebase"
}

dependencies {
    api(platform(libs.firebase.bom))
    api(libs.firebase.auth)
    api(libs.firebase.firestore)
    api(libs.kotlinx.coroutines.play.services)
}
