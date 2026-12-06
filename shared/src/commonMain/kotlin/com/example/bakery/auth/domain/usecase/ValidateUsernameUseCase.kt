package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.UsernameError

class ValidateUsernameUseCase {
    operator fun invoke(value: String): UsernameError? = when {
        value.isBlank() -> UsernameError.Empty
        value.length < 3 -> UsernameError.TooShort
        !value.all { it.isLetterOrDigit() || it == '_' || it == '.' } -> UsernameError.InvalidChars
        else -> null
    }
}