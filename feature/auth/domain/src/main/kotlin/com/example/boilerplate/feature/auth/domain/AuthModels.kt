package com.example.boilerplate.feature.auth.domain

data class User(
    val id: String,
    val name: String,
    val email: String,
)

enum class AuthError { InvalidCredentials, EmailInUse, Network, NotConfigured, Unknown }

enum class FieldError { NameRequired, InvalidEmail, PasswordRequired, PasswordTooShort }

sealed interface AuthResult {
    data object Success : AuthResult

    data class Invalid(
        val errors: Set<FieldError>,
    ) : AuthResult

    data class Failure(
        val error: AuthError,
    ) : AuthResult
}
