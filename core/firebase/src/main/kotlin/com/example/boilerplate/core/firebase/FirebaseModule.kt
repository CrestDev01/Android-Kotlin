package com.example.boilerplate.core.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** False until app/google-services.json is added. */
class FirebaseStatus
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        val isConfigured: Boolean get() = FirebaseApp.getApps(context).isNotEmpty()
    }

/** Inject these through Provider<> so they are only created when Firebase is configured. */
@Module
@InstallIn(SingletonComponent::class)
internal object FirebaseModule {
    @Provides
    fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
