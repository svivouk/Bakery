package com.example.bakery.auth.data.local

import com.example.bakery.auth.domain.AuthTokens


internal interface TokenStorage {
    suspend fun getTokens(): AuthTokens?
    suspend fun saveTokens(tokens: AuthTokens)
    suspend fun clear()
}
