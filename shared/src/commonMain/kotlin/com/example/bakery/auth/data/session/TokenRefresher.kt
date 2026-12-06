package com.example.bakery.auth.data.session

import com.example.bakery.auth.data.dto.toDomain
import com.example.bakery.auth.data.local.TokenStorage
import com.example.bakery.auth.data.remote.AuthApi
import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult
import com.example.bakery.auth.domain.AuthTokens
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal sealed interface RefreshOutcome {
    data class Refreshed(val tokens: AuthTokens) : RefreshOutcome
    data object Rejected : RefreshOutcome
    data object Transient : RefreshOutcome
}

internal class TokenRefresher(
    private val api: AuthApi,
    private val storage: TokenStorage,
    private val session: SessionManager,
) {
    private val mutex = Mutex()

    suspend fun refresh(usedRefreshToken: String?): RefreshOutcome = mutex.withLock {
        val current = storage.getTokens() ?: return RefreshOutcome.Rejected
        if (current.refreshToken != usedRefreshToken) return RefreshOutcome.Refreshed(current)

        if (usedRefreshToken == null) return expire()

        when (val result = api.refresh(usedRefreshToken)) {
            is AuthResult.Success -> {
                val fresh = result.value.toDomain()
                val tokens = fresh.copy(refreshToken = fresh.refreshToken ?: usedRefreshToken)
                storage.saveTokens(tokens)
                session.markAuthenticated()
                RefreshOutcome.Refreshed(tokens)
            }
            is AuthResult.Failure ->
                if (result.error == AuthError.SessionExpired) expire() else RefreshOutcome.Transient
        }
    }

    private suspend fun expire(): RefreshOutcome {
        storage.clear()
        session.markUnauthenticated()
        return RefreshOutcome.Rejected
    }
}
