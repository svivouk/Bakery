package com.example.bakery.auth.domain.usecase

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.domain.AuthState
import kotlinx.coroutines.flow.StateFlow

class ObserveAuthStateUseCase (private val repository: AuthRepository){
    operator fun invoke(): StateFlow<AuthState> = repository.authState
}