package com.example.bakery.common

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

internal suspend fun <T> safeRequest(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: ClientRequestException) {
    ApiResult.Failure(
        if (e.response.status == HttpStatusCode.Unauthorized) ApiError.Unauthorized else ApiError.Unknown,
    )
} catch (e: ServerResponseException) {
    ApiResult.Failure(ApiError.Server)
} catch (e: ResponseException) {
    ApiResult.Failure(ApiError.Unknown)
} catch (e: ContentConvertException) {
    ApiResult.Failure(ApiError.Unknown)
} catch (e: SerializationException) {
    ApiResult.Failure(ApiError.Unknown)
} catch (e: Exception) {
    ApiResult.Failure(ApiError.Network)
}
