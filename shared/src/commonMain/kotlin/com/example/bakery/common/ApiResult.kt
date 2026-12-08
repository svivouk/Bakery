package com.example.bakery.common

enum class ApiError { Network, Unauthorized, Server, Unknown }

sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}
