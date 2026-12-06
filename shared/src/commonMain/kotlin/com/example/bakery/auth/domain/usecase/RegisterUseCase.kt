package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, email: String, password: String): AuthResult<Unit> {
        if (!email.contains('@') || password.length < 6) return AuthResult.Failure(AuthError.InvalidCredentials)
        return repository.register(username.trim(), email.trim(), password)
    }
}