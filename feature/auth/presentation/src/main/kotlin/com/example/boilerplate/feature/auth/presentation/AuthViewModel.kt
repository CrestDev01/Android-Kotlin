package com.example.boilerplate.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boilerplate.feature.auth.domain.AuthError
import com.example.boilerplate.feature.auth.domain.AuthResult
import com.example.boilerplate.feature.auth.domain.FieldError
import com.example.boilerplate.feature.auth.domain.SignIn
import com.example.boilerplate.feature.auth.domain.SignUp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val fieldErrors: Set<FieldError> = emptySet(),
    val error: AuthError? = null,
    val loading: Boolean = false,
)

/** Shared by sign in and sign up; each screen gets its own instance. */
@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val signIn: SignIn,
        private val signUp: SignUp,
    ) : ViewModel() {
        private val state = MutableStateFlow(AuthUiState())
        val uiState = state.asStateFlow()

        fun onNameChange(value: String) = edit { copy(name = value) }

        fun onEmailChange(value: String) = edit { copy(email = value) }

        fun onPasswordChange(value: String) = edit { copy(password = value) }

        fun onSignIn() = submit { signIn(it.email, it.password) }

        fun onSignUp() = submit { signUp(it.name, it.email, it.password) }

        private fun edit(change: AuthUiState.() -> AuthUiState) =
            state.update { it.change().copy(fieldErrors = emptySet(), error = null) }

        private fun submit(action: suspend (AuthUiState) -> AuthResult) {
            if (state.value.loading) return
            state.update { it.copy(loading = true, error = null) }
            viewModelScope.launch {
                val result = action(state.value)
                state.update {
                    it.copy(
                        loading = false,
                        fieldErrors = (result as? AuthResult.Invalid)?.errors.orEmpty(),
                        error = (result as? AuthResult.Failure)?.error,
                    )
                }
            }
        }
    }
