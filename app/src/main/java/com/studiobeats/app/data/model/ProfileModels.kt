package com.studiobeats.app.data.model

data class ProfileData(
    val user: UserDto,
    val scope: String = "customer",
    val summary: ProfileSummaryDto = ProfileSummaryDto(),
    val recentRentals: List<RecentRentalDto> = emptyList(),
    val recentBookings: List<RecentBookingDto> = emptyList()
)

data class ProfileSummaryDto(
    val totalRentals: Int = 0,
    val pendingRentals: Int = 0,
    val activeRentals: Int = 0,
    val completedRentals: Int = 0,
    val cancelledRentals: Int = 0,
    val totalRentalAmount: Long = 0,
    val totalBookings: Int = 0,
    val pendingBookings: Int = 0,
    val activeBookings: Int = 0,
    val completedBookings: Int = 0,
    val cancelledBookings: Int = 0,
    val totalBookingAmount: Long = 0,
    val totalCompletedAmount: Long = 0,
    val totalCustomers: Int = 0,
    val totalInstruments: Int = 0,
    val totalStudios: Int = 0
)

data class RecentRentalDto(
    val id: Int,
    val instrument_id: Int,
    val instrument_name: String,
    val category_name: String? = null,
    val customer_name: String? = null,
    val rental_date: String,
    val duration_days: Int = 0,
    val total_price: Long = 0,
    val status: String,
    val notes: String? = null
)

data class RecentBookingDto(
    val id: Int,
    val studio_id: Int,
    val studio_name: String,
    val customer_name: String? = null,
    val booking_date: String,
    val start_time: String,
    val end_time: String,
    val total_price: Long = 0,
    val status: String
)

data class UpdateProfileRequest(
    val name: String,
    val email: String
)

data class UpdateProfileData(
    val user: UserDto,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)
