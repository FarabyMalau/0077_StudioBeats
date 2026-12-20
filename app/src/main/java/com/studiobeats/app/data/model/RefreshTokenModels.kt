package com.studiobeats.app.data.model

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenData(
    val accessToken: String,
    val refreshToken: String? = null,
    val user: UserDto? = null
)
