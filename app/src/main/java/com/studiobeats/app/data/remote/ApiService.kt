package com.studiobeats.app.data.remote

import com.studiobeats.app.data.model.AuthResponse
import com.studiobeats.app.data.model.LoginData
import com.studiobeats.app.data.model.LoginRequest
import com.studiobeats.app.data.model.RegisterRequest
import com.studiobeats.app.data.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse<LoginData>>
}