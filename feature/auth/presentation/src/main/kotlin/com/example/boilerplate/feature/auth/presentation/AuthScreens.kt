package com.example.boilerplate.feature.auth.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boilerplate.core.designsystem.AppButton
import com.example.boilerplate.core.designsystem.AppTextField
import com.example.boilerplate.core.designsystem.FormScreen
import com.example.boilerplate.feature.auth.domain.AuthError
import com.example.boilerplate.feature.auth.domain.FieldError

@Composable
fun WelcomeScreen(
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
) {
    FormScreen(title = stringResource(R.string.welcome_title)) {
        Text(stringResource(R.string.welcome_text), style = MaterialTheme.typography.bodyLarge)
        AppButton(stringResource(R.string.sign_in), onSignIn)
        OutlinedButton(onClick = onSignUp, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.sign_up))
        }
    }
}

@Composable
fun SignInScreen(
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FormScreen(title = stringResource(R.string.sign_in), onBack = onBack) {
        CredentialFields(state, viewModel)
        ErrorText(state.error)
        AppButton(stringResource(R.string.sign_in), viewModel::onSignIn, state.loading)
    }
}

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FormScreen(title = stringResource(R.string.sign_up), onBack = onBack) {
        AppTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.name),
            error = state.errorText(FieldError.NameRequired, R.string.error_name),
        )
        CredentialFields(state, viewModel)
        ErrorText(state.error)
        AppButton(stringResource(R.string.sign_up), viewModel::onSignUp, state.loading)
    }
}

@Composable
private fun CredentialFields(
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    AppTextField(
        value = state.email,
        onValueChange = viewModel::onEmailChange,
        label = stringResource(R.string.email),
        error = state.errorText(FieldError.InvalidEmail, R.string.error_email),
        keyboardType = KeyboardType.Email,
    )
    AppTextField(
        value = state.password,
        onValueChange = viewModel::onPasswordChange,
        label = stringResource(R.string.password),
        error =
            state.errorText(FieldError.PasswordRequired, R.string.error_password_required)
                ?: state.errorText(FieldError.PasswordTooShort, R.string.error_password),
        keyboardType = KeyboardType.Password,
    )
}

@Composable
private fun AuthUiState.errorText(
    error: FieldError,
    message: Int,
): String? = if (error in fieldErrors) stringResource(message) else null

@Composable
private fun ErrorText(error: AuthError?) {
    if (error == null) return
    val message =
        when (error) {
            AuthError.InvalidCredentials -> R.string.error_credentials
            AuthError.EmailInUse -> R.string.error_email_in_use
            AuthError.Network -> R.string.error_network
            AuthError.NotConfigured -> R.string.error_not_configured
            AuthError.Unknown -> R.string.error_unknown
        }
    Text(stringResource(message), color = MaterialTheme.colorScheme.error)
}
