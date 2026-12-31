package com.example.boilerplate.feature.auth.domain

import javax.inject.Inject

/** Firebase's own minimum, so the app and the server agree. */
const val MIN_PASSWORD_LENGTH = 6

private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

class SignIn
    @Inject
    constructor(
        private val repository: AuthRepository,
    ) {
        suspend operator fun invoke(
            email: String,
            password: String,
        ): AuthResult {
            val address = email.trim()
            // No length rule here: the server decides whether an existing password is right.
            val errors =
                buildSet {
                    if (!EMAIL.matches(address)) add(FieldError.InvalidEmail)
                    if (password.isEmpty()) add(FieldError.PasswordRequired)
                }
            return if (errors.isEmpty()) repository.signIn(address, password) else AuthResult.Invalid(errors)
        }
    }

class SignUp
    @Inject
    constructor(
        private val repository: AuthRepository,
    ) {
        suspend operator fun invoke(
            name: String,
            email: String,
            password: String,
        ): AuthResult {
            val address = email.trim()
            val errors =
                buildSet {
                    if (name.isBlank()) add(FieldError.NameRequired)
                    if (!EMAIL.matches(address)) add(FieldError.InvalidEmail)
                    if (password.length < MIN_PASSWORD_LENGTH) add(FieldError.PasswordTooShort)
                }
            if (errors.isNotEmpty()) return AuthResult.Invalid(errors)
            return repository.signUp(name.trim(), address, password)
        }
    }
