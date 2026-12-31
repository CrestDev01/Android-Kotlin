package com.example.boilerplate.feature.auth.domain

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>

    suspend fun signIn(
        email: String,
        password: String,
    ): AuthResult

    suspend fun signUp(
        name: String,
        email: String,
        password: String,
    ): AuthResult

    fun signOut()
}
