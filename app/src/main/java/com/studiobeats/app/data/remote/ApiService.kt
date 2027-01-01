package com.studiobeats.app.data.remote

import com.studiobeats.app.data.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // --- Auth (Week 10 & Week 13) ---
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse<LoginData>>

    @POST("api/auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<AuthResponse<RefreshTokenData>>

    // --- Categories (CRUDS 1) ---
    @GET("api/categories")
    suspend fun getCategories(
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<CategoryDto>>>

    @POST("api/categories")
    suspend fun createCategory(
        @Body request: CategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: CategoryRequest
    ): Response<ApiResponse<Any?>>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(
        @Path("id") id: Int
    ): Response<ApiResponse<Any?>>

    // --- Instruments (CRUDS 2) ---
    @GET("api/instruments")
    suspend fun getInstruments(
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<InstrumentDto>>>

    @POST("api/instruments")
    suspend fun createInstrument(
        @Body request: InstrumentRequest
    ): Response<ApiResponse<Any?>>

    @PUT("api/instruments/{id}")
    suspend fun updateInstrument(
        @Path("id") id: Int,
        @Body request: InstrumentRequest
    ): Response<ApiResponse<Any?>>

    @DELETE("api/instruments/{id}")
    suspend fun deleteInstrument(
        @Path("id") id: Int
    ): Response<ApiResponse<Any?>>

    // --- Studios (CRUDS 3) ---
    @GET("api/studios")
    suspend fun getStudios(
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<StudioDto>>>

    @POST("api/studios")
    suspend fun createStudio(
        @Body request: StudioRequest
    ): Response<ApiResponse<Any?>>

    @PUT("api/studios/{id}")
    suspend fun updateStudio(
        @Path("id") id: Int,
        @Body request: StudioRequest
    ): Response<ApiResponse<Any?>>

    @DELETE("api/studios/{id}")
    suspend fun deleteStudio(
        @Path("id") id: Int
    ): Response<ApiResponse<Any?>>

    // --- Rentals (CRUDS 4) ---
    @GET("api/rentals")
    suspend fun getRentals(
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<RentalDto>>>

    @POST("api/rentals")
    suspend fun createRental(
        @Body request: CreateRentalRequest
    ): Response<ApiResponse<TransactionCreatedDto>>

    @PUT("api/rentals/{id}")
    suspend fun updateRental(
        @Path("id") id: Int,
        @Body request: UpdateRentalRequest
    ): Response<ApiResponse<Any?>>

    @DELETE("api/rentals/{id}")
    suspend fun deleteRental(
        @Path("id") id: Int
    ): Response<ApiResponse<Any?>>

    // --- Studio Bookings (CRUDS 5) ---
    @GET("api/bookings")
    suspend fun getBookings(
        @Query("search") search: String = ""
    ): Response<ApiResponse<List<BookingDto>>>

    @POST("api/bookings")
    suspend fun createBooking(
        @Body request: CreateBookingRequest
    ): Response<ApiResponse<TransactionCreatedDto>>

    @PUT("api/bookings/{id}")
    suspend fun updateBookingStatus(
        @Path("id") id: Int,
        @Body request: UpdateStatusRequest
    ): Response<ApiResponse<Any?>>

    @DELETE("api/bookings/{id}")
    suspend fun deleteBooking(
        @Path("id") id: Int
    ): Response<ApiResponse<Any?>>

    // --- Profile & Summary (Week 14) ---
    @GET("api/profile")
    suspend fun getProfile(): Response<ApiResponse<ProfileData>>

    @PUT("api/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<UpdateProfileData>>

    @PUT("api/profile/password")
    suspend fun changePassword(
        @Body request: ChangePasswordRequest
    ): Response<ApiResponse<Any?>>
}
