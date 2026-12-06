package com.example.bakery.auth.data.remote

import com.example.bakery.auth.data.dto.AuthResponseDto
import com.example.bakery.auth.data.dto.LoginRequestDto
import com.example.bakery.auth.data.dto.RefreshRequestDto
import com.example.bakery.auth.data.dto.RegisterRequestDto
import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult
import com.example.bakery.common.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

internal object AuthEndpoints{
    const val PREFIX = "/auth/"
    const val LOGIN = "/auth/login"
    const val REGISTER = "/auth/register"
    const val REFRESH = "/auth/refresh"
    const val LOGOUT = "/auth/logout"
}

internal class AuthApi(
    private val client: HttpClient
){
    suspend fun login(userNameOrEmail: String, password: String): AuthResult<AuthResponseDto> =
        safeApiCall(clientError = AuthError.InvalidCredentials) {
            client.post(AuthEndpoints.LOGIN) { setBody(LoginRequestDto(userNameOrEmail, password)) }.body<AuthResponseDto>()
        }
    suspend fun register(username: String, email: String, password: String): AuthResult<Unit> =
        safeApiCall(clientError = AuthError.Unknown) {
            client.post(AuthEndpoints.REGISTER) { setBody(RegisterRequestDto(username,email, password)) }
            Unit
        }
    suspend fun refresh(refreshToken: String): AuthResult<AuthResponseDto> =
        safeApiCall(clientError = AuthError.SessionExpired) {
            client.post(AuthEndpoints.REFRESH) { setBody(RefreshRequestDto(refreshToken)) }.body<AuthResponseDto>()
        }

    suspend fun logout(refreshToken: String?): AuthResult<Unit> =
        safeApiCall {
            client.post(AuthEndpoints.LOGOUT) { if (refreshToken != null) setBody(RefreshRequestDto(refreshToken)) }
            Unit
        }
}