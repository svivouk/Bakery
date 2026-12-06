package com.example.bakery.common

import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import io.ktor.utils.io.CancellationException
import kotlinx.serialization.SerializationException

internal suspend fun <T> safeApiCall(
    clientError: AuthError = AuthError.Unknown,
    block: suspend () -> T,
): AuthResult<T> = try {
    AuthResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: ClientRequestException) {
    AuthResult.Failure(
        if (e.response.status == HttpStatusCode.Conflict) AuthError.EmailAlreadyTaken else clientError,
    )
} catch (e: ServerResponseException) {
    AuthResult.Failure(AuthError.Server)
} catch (e: ResponseException) {
    AuthResult.Failure(AuthError.Unknown)
} catch (e: ContentConvertException) {
    AuthResult.Failure(AuthError.Unknown)
} catch (e: SerializationException) {
    AuthResult.Failure(AuthError.Unknown)
} catch (e: Exception) {
    AuthResult.Failure(AuthError.Network)
}