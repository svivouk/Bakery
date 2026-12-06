package com.example.bakery.auth.domain

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String? = null,
)

enum class AuthError { InvalidCredentials, EmailAlreadyTaken, SessionExpired, Network, Server, Unknown }
enum class UsernameError { Empty, TooShort, InvalidChars }
enum class PasswordError { Empty, TooShort, NoDigit, NoLetter }

sealed interface AuthResult<out T> {
    data class Success<T>(val value: T) : AuthResult<T>
    data class Failure(val error: AuthError) : AuthResult<Nothing>
}

sealed interface AuthState {
    data object Unknown : AuthState
    data object Authenticated : AuthState
    data object Unauthenticated : AuthState
}
