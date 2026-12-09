package com.example.bakery.common

import com.example.bakery.auth.data.local.TokenStorage
import com.example.bakery.auth.data.remote.AuthEndpoints
import com.example.bakery.auth.data.session.RefreshOutcome
import com.example.bakery.auth.data.session.TokenRefresher
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProviders
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


private fun HttpClientConfig<*>.baseSetup(config: ApiConfig){
    install(ContentNegotiation){
        json(Json { ignoreUnknownKeys = true; explicitNulls = false })
    }
    install(HttpTimeout){
        connectTimeoutMillis = 10_000
        socketTimeoutMillis = 30_000
        requestTimeoutMillis = 30_000
    }
    defaultRequest {
        url(config.baseUrl)
        contentType(ContentType.Application.Json)
    }
}

internal fun createPlainClient(engine: HttpClientEngine, config: ApiConfig): HttpClient =
HttpClient(engine) {
    baseSetup(config)
    expectSuccess = true
}
internal fun createApiClient(
    engine: HttpClientEngine,
    config: ApiConfig,
    storage: TokenStorage,
    refresher: TokenRefresher,
): HttpClient = HttpClient(engine) {
    baseSetup(config)
    expectSuccess = true
    install(Auth) {
        bearer {
            loadTokens {
                storage.getTokens()?.let { BearerTokens(it.accessToken, it.refreshToken) }
            }
            refreshTokens {
                when (val outcome = refresher.refresh(oldTokens?.refreshToken)) {
                    is RefreshOutcome.Refreshed ->
                        BearerTokens(outcome.tokens.accessToken, outcome.tokens.refreshToken)
                    RefreshOutcome.Rejected, RefreshOutcome.Transient -> null
                }
            }
            sendWithoutRequest { request -> !request.url.encodedPath.startsWith(AuthEndpoints.PREFIX) }
        }
    }
}
internal fun HttpClient.clearBearerTokens() {
    authProviders.filterIsInstance<BearerAuthProvider>().forEach { it.clearToken() }
}