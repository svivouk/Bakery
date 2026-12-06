package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.AuthRepository

class RestoreSessionUseCase(val repository: AuthRepository){
    suspend operator fun invoke() = repository.restoreSession()
}