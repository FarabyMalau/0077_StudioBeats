package com.studiobeats.app.data.repository

import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.remote.ApiService
import com.studiobeats.app.data.remote.NetworkErrorParser
import kotlinx.coroutines.CancellationException

class TransactionRepository(
    private val apiService: ApiService
) {
    // --- Rentals ---
    suspend fun getRentals(search: String = ""): Result<List<RentalDto>> = safeCall {
        val res = apiService.getRentals(search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun createRental(request: CreateRentalRequest): Result<String> = safeCall {
        val res = apiService.createRental(request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Penyewaan berhasil diajukan.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateRentalStatus(id: Int, status: String): Result<String> = safeCall {
        val res = apiService.updateRental(id, UpdateRentalRequest(status = status))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Status penyewaan diperbarui.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateRentalNotes(id: Int, notes: String?): Result<String> = safeCall {
        val res = apiService.updateRental(id, UpdateRentalRequest(notes = notes))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Catatan penyewaan diperbarui.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun deleteRental(id: Int): Result<String> = safeCall {
        val res = apiService.deleteRental(id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Transaksi penyewaan dihapus.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    // --- Studio Bookings ---
    suspend fun getBookings(search: String = ""): Result<List<BookingDto>> = safeCall {
        val res = apiService.getBookings(search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun createBooking(request: CreateBookingRequest): Result<String> = safeCall {
        val res = apiService.createBooking(request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Booking studio berhasil dibuat.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateBookingStatus(id: Int, status: String): Result<String> = safeCall {
        val res = apiService.updateBookingStatus(id, UpdateStatusRequest(status))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Status booking diperbarui.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun deleteBooking(id: Int): Result<String> = safeCall {
        val res = apiService.deleteBooking(id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Data booking studio dihapus.")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(NetworkErrorParser.parseException(e)))
        }
    }
}
