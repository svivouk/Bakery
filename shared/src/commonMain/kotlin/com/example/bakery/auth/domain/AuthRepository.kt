package com.example.bakery.auth.domain

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun restoreSession()
    suspend fun login(userNameOrEmail: String, password: String): AuthResult<Unit>
    suspend fun register(username: String, email: String, password: String): AuthResult<Unit>

    suspend fun refresh(): AuthResult<Unit>
    suspend fun logout()
}