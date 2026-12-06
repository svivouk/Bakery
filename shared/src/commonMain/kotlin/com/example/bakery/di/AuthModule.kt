package com.example.bakery.di

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.data.AuthRepositoryImpl
import com.example.bakery.auth.data.local.KSafeTokenStorage
import com.example.bakery.auth.data.remote.AuthApi
import com.example.bakery.auth.data.session.SessionManager
import com.example.bakery.auth.data.session.TokenRefresher
import com.example.bakery.auth.domain.usecase.LoginUseCase
import com.example.bakery.auth.domain.usecase.LogoutUseCase
import com.example.bakery.auth.domain.usecase.ObserveAuthStateUseCase
import com.example.bakery.auth.domain.usecase.RefreshTokensUseCase
import com.example.bakery.auth.domain.usecase.RegisterUseCase
import com.example.bakery.auth.domain.usecase.RestoreSessionUseCase
import com.example.bakery.common.ApiConfig
import com.example.bakery.common.clearBearerTokens
import com.example.bakery.common.createApiClient
import com.example.bakery.common.createPlainClient
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine

class AuthModule(
    config: ApiConfig,
    ksafe: KSafe,
    engineProvider: () -> HttpClientEngine,
) {
    val sessionManager = SessionManager()

    private val storage = KSafeTokenStorage(ksafe)
    private val authApi = AuthApi(createPlainClient(engineProvider(), config))
    private val refresher = TokenRefresher(authApi, storage, sessionManager)

    val apiClient: HttpClient = createApiClient(engineProvider(), config, storage, refresher)

    val authRepository: AuthRepository =
        AuthRepositoryImpl(
            authApi,
            storage,
            sessionManager,
            refresher
        ) { apiClient.clearBearerTokens() }

    val loginUseCase = LoginUseCase(authRepository)
    val registerUseCase = RegisterUseCase(authRepository)
    val refreshTokensUseCase = RefreshTokensUseCase(authRepository)
    val logoutUseCase = LogoutUseCase(authRepository)
    val restoreSessionUseCase = RestoreSessionUseCase(authRepository)
    val observeAuthStateUseCase = ObserveAuthStateUseCase(authRepository)
}