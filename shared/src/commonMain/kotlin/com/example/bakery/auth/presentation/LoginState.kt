package com.example.bakery.auth.presentation

import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.PasswordError
import com.example.bakery.auth.domain.UsernameError

/** MVI: State */
data class LoginState(
    val username: String = "",
    val password: String = "",
    val usernameError: UsernameError? = null,
    val passwordError: PasswordError? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val rememberMe: Boolean = true,
)

/** MVI: Intent */
sealed interface LoginIntent {
    data class UsernameChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object TogglePasswordVisibility : LoginIntent
    data object SignInClicked : LoginIntent
    data class RememberMeChanged(val value: Boolean) : LoginIntent
}

/** MVI: one-shot events (navigation, snackbar) */
sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data class ShowError(val error: AuthError) : LoginEffect
}
