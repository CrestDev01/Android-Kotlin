package com.example.boilerplate.feature.auth.domain

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthUseCasesTest {
    private val calls = mutableListOf<String>()
    private val repository =
        object : AuthRepository {
            override val currentUser = flowOf<User?>(null)

            override suspend fun signIn(
                email: String,
                password: String,
            ) = AuthResult.Success.also { calls += "in:$email" }

            override suspend fun signUp(
                name: String,
                email: String,
                password: String,
            ) = AuthResult.Success.also { calls += "up:$name:$email" }

            override fun signOut() = Unit
        }

    @Test
    fun signUpReportsEveryBadFieldAndSendsNothing() =
        runTest {
            val result = SignUp(repository)(" ", "nope", "12345")

            val expected = setOf(FieldError.NameRequired, FieldError.InvalidEmail, FieldError.PasswordTooShort)
            assertEquals(AuthResult.Invalid(expected), result)
            assertEquals(emptyList<String>(), calls)
        }

    @Test
    fun signUpTrimsNameAndEmail() =
        runTest {
            SignUp(repository)(" Sam ", " sam@example.com ", "123456")

            assertEquals(listOf("up:Sam:sam@example.com"), calls)
        }

    @Test
    fun signInNeedsAPassword() =
        runTest {
            val result = SignIn(repository)("sam@example.com", "")

            assertEquals(AuthResult.Invalid(setOf(FieldError.PasswordRequired)), result)
        }

    @Test
    fun signInDoesNotApplyTheNewPasswordLengthRule() =
        runTest {
            assertEquals(AuthResult.Success, SignIn(repository)("sam@example.com", "abc"))
        }
}
