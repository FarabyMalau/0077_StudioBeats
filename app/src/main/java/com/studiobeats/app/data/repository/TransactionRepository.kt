package com.studiobeats.app.data.repository

import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONObject

class TransactionRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private suspend fun getBearerToken(): String {
        val token = tokenManager.accessToken.firstOrNull() ?: ""
        return "Bearer $token"
    }

    // --- Rentals ---
    suspend fun getRentals(search: String = ""): Result<List<RentalDto>> = safeCall {
        val res = apiService.getRentals(getBearerToken(), search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun createRental(request: CreateRentalRequest): Result<String> = safeCall {
        val res = apiService.createRental(getBearerToken(), request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Penyewaan berhasil diajukan.")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun updateRentalStatus(id: Int, status: String): Result<String> = safeCall {
        val res = apiService.updateRentalStatus(getBearerToken(), id, UpdateStatusRequest(status))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Status penyewaan diperbarui.")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun deleteRental(id: Int): Result<String> = safeCall {
        val res = apiService.deleteRental(getBearerToken(), id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Transaksi penyewaan dihapus.")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    // --- Studio Bookings ---
    suspend fun getBookings(search: String = ""): Result<List<BookingDto>> = safeCall {
        val res = apiService.getBookings(getBearerToken(), search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun createBooking(request: CreateBookingRequest): Result<String> = safeCall {
        val res = apiService.createBooking(getBearerToken(), request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Booking studio berhasil dibuat.")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun updateBookingStatus(id: Int, status: String): Result<String> = safeCall {
        val res = apiService.updateBookingStatus(getBearerToken(), id, UpdateStatusRequest(status))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Status booking diperbarui.")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun deleteBooking(id: Int): Result<String> = safeCall {
        val res = apiService.deleteBooking(getBearerToken(), id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Data booking studio dihapus.")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    private fun parseError(errorBody: String?): String {
        return try {
            if (errorBody.isNullOrEmpty()) "Terjadi kesalahan"
            else JSONObject(errorBody).optString("message", "Terjadi kesalahan")
        } catch (_: Exception) {
            "Terjadi kesalahan pada respons server"
        }
    }
}
