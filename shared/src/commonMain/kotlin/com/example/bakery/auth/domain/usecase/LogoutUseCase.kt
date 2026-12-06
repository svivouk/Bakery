package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.AuthRepository

class LogoutUseCase (private val repository: AuthRepository){
    suspend operator fun invoke() = repository.logout()
}