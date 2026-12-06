package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.domain.AuthResult

class RefreshTokensUseCase(private val repository: AuthRepository){
    suspend fun invoke(): AuthResult<Unit> = repository.refresh()
}