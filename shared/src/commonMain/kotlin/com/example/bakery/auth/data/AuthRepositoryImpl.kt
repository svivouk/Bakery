package com.example.bakery.auth.data

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.data.dto.toDomain
import com.example.bakery.auth.data.local.TokenStorage
import com.example.bakery.auth.data.remote.AuthApi
import com.example.bakery.auth.data.session.RefreshOutcome
import com.example.bakery.auth.data.session.SessionManager
import com.example.bakery.auth.data.session.TokenRefresher
import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult
import com.example.bakery.auth.domain.AuthState
import kotlinx.coroutines.flow.StateFlow

internal class AuthRepositoryImpl(
    private val api: AuthApi,
    private val storage: TokenStorage,
    private val session: SessionManager,
    private val refresher: TokenRefresher,
    private val invalidateHttpAuthCache: () -> Unit,
) : AuthRepository {

    override val authState: StateFlow<AuthState> get() = session.state

    override suspend fun restoreSession() {
        if (storage.getTokens() != null) session.markAuthenticated() else session.markUnauthenticated()
    }

    override suspend fun login(userNameOrEmail: String, password: String): AuthResult<Unit> =
        when (val result = api.login(userNameOrEmail, password)) {
            is AuthResult.Success -> {
                storage.saveTokens(result.value.toDomain())
                invalidateHttpAuthCache()
                session.markAuthenticated()
                AuthResult.Success(Unit)
            }
            is AuthResult.Failure -> result
        }

    override suspend fun register(username: String, email: String, password: String): AuthResult<Unit> =
        when (val result = api.register(username, email, password)) {
            is AuthResult.Success -> login(email, password)
            is AuthResult.Failure -> result
        }

    override suspend fun refresh(): AuthResult<Unit> {
        val current = storage.getTokens() ?: return AuthResult.Failure(AuthError.SessionExpired)
        return when (refresher.refresh(current.refreshToken)) {
            is RefreshOutcome.Refreshed -> {
                invalidateHttpAuthCache()
                AuthResult.Success(Unit)
            }
            RefreshOutcome.Rejected -> AuthResult.Failure(AuthError.SessionExpired)
            RefreshOutcome.Transient -> AuthResult.Failure(AuthError.Network)
        }
    }

    override suspend fun logout() {
        storage.getTokens()?.let { api.logout(it.refreshToken) }
        storage.clear()
        invalidateHttpAuthCache()
        session.markUnauthenticated()
    }
}
