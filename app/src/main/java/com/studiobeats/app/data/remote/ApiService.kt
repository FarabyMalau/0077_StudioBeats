package com.studiobeats.app.data.remote

import com.studiobeats.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // --- Auth (Week 10) ---
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse<LoginData>>

    // --- Categories (CRUDS 1) ---
    @GET("api/categories")
    suspend fun getCategories(
        @Header("Authorization") token: String,
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<CategoryDto>>>

    @POST("api/categories")
    suspend fun createCategory(
        @Header("Authorization") token: String,
        @Body request: CategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: CategoryRequest
    ): Response<ApiResponse<Unit>>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<Unit>>

    // --- Instruments (CRUDS 2) ---
    @GET("api/instruments")
    suspend fun getInstruments(
        @Header("Authorization") token: String,
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<InstrumentDto>>>

    @POST("api/instruments")
    suspend fun createInstrument(
        @Header("Authorization") token: String,
        @Body request: InstrumentRequest
    ): Response<ApiResponse<Unit>>

    @PUT("api/instruments/{id}")
    suspend fun updateInstrument(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: InstrumentRequest
    ): Response<ApiResponse<Unit>>

    @DELETE("api/instruments/{id}")
    suspend fun deleteInstrument(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<Unit>>

    // --- Studios (CRUDS 3) ---
    @GET("api/studios")
    suspend fun getStudios(
        @Header("Authorization") token: String,
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<StudioDto>>>

    @POST("api/studios")
    suspend fun createStudio(
        @Header("Authorization") token: String,
        @Body request: StudioRequest
    ): Response<ApiResponse<Unit>>

    @PUT("api/studios/{id}")
    suspend fun updateStudio(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: StudioRequest
    ): Response<ApiResponse<Unit>>

    @DELETE("api/studios/{id}")
    suspend fun deleteStudio(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<Unit>>
}