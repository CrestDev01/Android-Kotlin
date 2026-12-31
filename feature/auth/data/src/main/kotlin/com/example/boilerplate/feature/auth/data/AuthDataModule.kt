package com.example.boilerplate.feature.auth.data

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.boilerplate.core.common.UserSession
import com.example.boilerplate.core.firebase.FirebaseStatus
import com.example.boilerplate.feature.auth.domain.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AuthDataModule {
    @Provides
    @Singleton
    fun sessionAuthRepository(
        @ApplicationContext context: Context,
        status: FirebaseStatus,
        firebase: Provider<FirebaseAuthRepository>,
    ): SessionAuthRepository =
        if (status.isConfigured) {
            firebase.get()
        } else {
            val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
            UnconfiguredAuthRepository(allowDemo = debuggable)
        }

    @Provides
    fun authRepository(repository: SessionAuthRepository): AuthRepository = repository

    @Provides
    fun userSession(repository: SessionAuthRepository): UserSession = repository
}
