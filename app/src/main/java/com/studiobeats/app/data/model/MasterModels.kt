package com.studiobeats.app.data.model

data class CategoryDto(
    val id: Int,
    val name: String,
    val description: String?
)

data class CategoryRequest(
    val name: String,
    val description: String?
)

data class InstrumentDto(
    val id: Int,
    val category_id: Int,
    val category_name: String?,
    val name: String,
    val price_per_day: Int,
    val stock: Int,
    val description: String?
)

data class InstrumentRequest(
    val category_id: Int,
    val name: String,
    val price_per_day: Int,
    val stock: Int,
    val description: String?
)

data class StudioDto(
    val id: Int,
    val name: String,
    val price_per_hour: Int,
    val facilities: String?,
    val status: String
)

data class StudioRequest(
    val name: String,
    val price_per_hour: Int,
    val facilities: String?,
    val status: String
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)