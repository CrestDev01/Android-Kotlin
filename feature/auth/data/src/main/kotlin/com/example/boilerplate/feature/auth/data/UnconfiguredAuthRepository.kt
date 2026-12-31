package com.example.boilerplate.feature.auth.data

import com.example.boilerplate.feature.auth.domain.AuthError
import com.example.boilerplate.feature.auth.domain.AuthResult
import com.example.boilerplate.feature.auth.domain.User
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Used when there is no google-services.json. In debuggable builds any valid email and password
 * signs in (nothing is stored or checked) so the app can be tried at once. Release builds refuse.
 */
internal class UnconfiguredAuthRepository(
    private val allowDemo: Boolean,
) : SessionAuthRepository {
    override val currentUser = MutableStateFlow<User?>(null)

    override val currentUserId: String? get() = currentUser.value?.id

    override suspend fun signIn(
        email: String,
        password: String,
    ): AuthResult = demo(name = "", email = email)

    override suspend fun signUp(
        name: String,
        email: String,
        password: String,
    ): AuthResult = demo(name, email)

    override fun signOut() {
        currentUser.value = null
    }

    private fun demo(
        name: String,
        email: String,
    ): AuthResult {
        if (!allowDemo) return AuthResult.Failure(AuthError.NotConfigured)
        currentUser.value = User(id = "demo:${email.lowercase()}", name = name, email = email)
        return AuthResult.Success
    }
}
