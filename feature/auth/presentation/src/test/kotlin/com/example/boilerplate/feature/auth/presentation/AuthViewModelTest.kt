package com.example.boilerplate.feature.auth.presentation

import com.example.boilerplate.core.testing.MainDispatcherRule
import com.example.boilerplate.feature.auth.domain.AuthError
import com.example.boilerplate.feature.auth.domain.AuthRepository
import com.example.boilerplate.feature.auth.domain.AuthResult
import com.example.boilerplate.feature.auth.domain.SignIn
import com.example.boilerplate.feature.auth.domain.SignUp
import com.example.boilerplate.feature.auth.domain.User
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val repository =
        object : AuthRepository {
            override val currentUser = flowOf<User?>(null)

            override suspend fun signIn(
                email: String,
                password: String,
            ) = AuthResult.Failure(AuthError.InvalidCredentials)

            override suspend fun signUp(
                name: String,
                email: String,
                password: String,
            ) = AuthResult.Success

            override fun signOut() = Unit
        }

    private val viewModel = AuthViewModel(SignIn(repository), SignUp(repository))

    @Test
    fun aRejectedSignInShowsTheErrorUntilTheUserTypesAgain() {
        viewModel.onEmailChange("sam@example.com")
        viewModel.onPasswordChange("secret1")

        viewModel.onSignIn()

        assertEquals(AuthError.InvalidCredentials, viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.loading)

        viewModel.onPasswordChange("secret2")

        assertNull(viewModel.uiState.value.error)
    }
}
