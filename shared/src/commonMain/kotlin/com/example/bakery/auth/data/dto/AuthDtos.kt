package com.example.bakery.auth.data.dto

import com.example.bakery.auth.domain.AuthTokens
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequestDto(val userNameOrEmail: String, val password: String)

@Serializable
internal data class RegisterRequestDto(val username: String, val email: String, val password: String)

@Serializable
internal data class RefreshRequestDto(val refreshToken: String)

@Serializable
internal data class UserDto(
    val id: String,
    val userName: String,
    val email: String? = null,
    val roles: List<String> = emptyList(),
)

@Serializable
internal data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String? = null,
    val tokenType: String? = null,
    val expiresAt: String? = null,
    val user: UserDto? = null,
)

internal fun AuthResponseDto.toDomain() = AuthTokens(accessToken, refreshToken)
