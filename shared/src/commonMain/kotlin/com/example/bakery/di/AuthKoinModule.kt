package com.example.bakery.di
import com.example.bakery.auth.domain.AuthRepository as RemoteAuthRepository
import com.example.bakery.auth.data.AuthRepositoryImpl
import com.example.bakery.auth.data.local.KSafeTokenStorage
import com.example.bakery.auth.data.local.TokenStorage
import com.example.bakery.auth.data.remote.AuthApi
import com.example.bakery.auth.data.session.SessionManager
import com.example.bakery.auth.data.session.TokenRefresher
import com.example.bakery.auth.domain.usecase.LoginUseCase
import com.example.bakery.auth.domain.usecase.LogoutUseCase
import com.example.bakery.auth.domain.usecase.ObserveAuthStateUseCase
import com.example.bakery.auth.domain.usecase.RefreshTokensUseCase
import com.example.bakery.auth.domain.usecase.RegisterUseCase
import com.example.bakery.auth.domain.usecase.RestoreSessionUseCase
import com.example.bakery.common.DEFAULT_API_BASE_URL
import com.example.bakery.common.ApiConfig
import com.example.bakery.common.clearBearerTokens
import com.example.bakery.common.createApiClient
import com.example.bakery.common.createPlainClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.qualifier.named
import org.koin.dsl.module
val PlainClient = named("plainClient")
val ApiClient = named("apiClient")

val authKoinModule = module {
    single { ApiConfig(baseUrl = DEFAULT_API_BASE_URL) }
    single { SessionManager() }
    single<TokenStorage> { KSafeTokenStorage(get()) }

    single(PlainClient) { createPlainClient(get<HttpClientEngine>(), get()) }
    single { AuthApi(get<HttpClient>(PlainClient)) }
    single { TokenRefresher(get(), get(), get()) }
    single(ApiClient) { createApiClient(get<HttpClientEngine>(), get(), get(), get()) }

    single<RemoteAuthRepository> {
        AuthRepositoryImpl(get(), get(), get(), get()) { get<HttpClient>(ApiClient).clearBearerTokens() }
    }

    factory { LoginUseCase(get<RemoteAuthRepository>()) }
    factory { RegisterUseCase(get<RemoteAuthRepository>()) }
    factory { RefreshTokensUseCase(get<RemoteAuthRepository>()) }
    factory { LogoutUseCase(get<RemoteAuthRepository>()) }
    factory { RestoreSessionUseCase(get<RemoteAuthRepository>()) }
    factory { ObserveAuthStateUseCase(get<RemoteAuthRepository>()) }
}