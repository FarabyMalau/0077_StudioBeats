package com.studiobeats.app.data.model

data class RentalDto(
    val id: Int,
    val user_id: Int,
    val customer_name: String? = null,
    val instrument_id: Int,
    val instrument_name: String? = null,
    val category_name: String? = null,
    val price_per_day: Int = 0,
    val rental_date: String,
    val duration_days: Int,
    val total_price: Long,
    val status: String,
    val notes: String? = null
)

data class CreateRentalRequest(
    val instrument_id: Int,
    val rental_date: String,
    val duration_days: Int,
    val notes: String? = null
)

data class UpdateRentalRequest(
    val status: String? = null,
    val notes: String? = null
)

data class BookingDto(
    val id: Int,
    val user_id: Int,
    val customer_name: String? = null,
    val studio_id: Int,
    val studio_name: String? = null,
    val price_per_hour: Int = 0,
    val booking_date: String,
    val start_time: String,
    val end_time: String,
    val duration_hours: Int,
    val total_price: Long,
    val status: String
)

data class CreateBookingRequest(
    val studio_id: Int,
    val booking_date: String,
    val start_time: String,
    val duration_hours: Int
)

data class UpdateStatusRequest(
    val status: String
)

data class TransactionCreatedDto(
    val id: Int,
    val total_price: Long? = null,
    val status: String? = null,
    val notes: String? = null
)
