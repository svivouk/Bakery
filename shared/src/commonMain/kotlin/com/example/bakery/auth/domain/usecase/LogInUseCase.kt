package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult


class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult<Unit> {
        if (email.isBlank() || password.isBlank()) return AuthResult.Failure(AuthError.InvalidCredentials)
        return repository.login(email.trim(), password)
    }
}