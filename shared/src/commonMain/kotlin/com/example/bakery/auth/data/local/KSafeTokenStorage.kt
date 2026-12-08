package com.example.bakery.auth.data.local

import com.example.bakery.auth.domain.AuthTokens
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class KSafeTokenStorage(private val ksafe: KSafe) : TokenStorage {

    private val mutex = Mutex() //дозволяє лише одному потоку одночасно отримувати доступ до спільного ресурсу
    private var cache: AuthTokens? = null
    private var loaded = false

    override suspend fun getTokens(): AuthTokens? = mutex.withLock {
        if (!loaded) {
            cache = readFromStore()
            loaded = true
        }
        cache
    }

    override suspend fun saveTokens(tokens: AuthTokens) = mutex.withLock {
        ksafe.put(KEY_ACCESS, tokens.accessToken)
        val refresh = tokens.refreshToken
        if (refresh != null) ksafe.put(KEY_REFRESH, refresh) else ksafe.delete(KEY_REFRESH)
        cache = tokens
        loaded = true
    }

    override suspend fun clear() = mutex.withLock {
        ksafe.delete(KEY_ACCESS)
        ksafe.delete(KEY_REFRESH)
        cache = null
        loaded = true
    }

    private suspend fun readFromStore(): AuthTokens? {
        val access = ksafe.get<String?>(KEY_ACCESS, null)
        if (access.isNullOrEmpty()) return null
        val refresh = ksafe.get<String?>(KEY_REFRESH, null)?.takeIf { it.isNotEmpty() }
        return AuthTokens(access, refresh)
    }

    private companion object {
        const val KEY_ACCESS = "auth_access_token"
        const val KEY_REFRESH = "auth_refresh_token"
    }
}
