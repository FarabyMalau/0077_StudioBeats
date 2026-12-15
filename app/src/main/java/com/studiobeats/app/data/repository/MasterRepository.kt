package com.studiobeats.app.data.repository

import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.remote.ApiService
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONObject

class MasterRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private suspend fun getBearerToken(): String {
        val token = tokenManager.accessToken.firstOrNull() ?: ""
        return "Bearer $token"
    }

    // --- Categories ---
    suspend fun getCategories(search: String = ""): Result<List<CategoryDto>> = safeCall {
        val res = apiService.getCategories(getBearerToken(), search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun createCategory(name: String, description: String?): Result<String> = safeCall {
        val res = apiService.createCategory(getBearerToken(), CategoryRequest(name, description))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Berhasil")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun updateCategory(id: Int, name: String, description: String?): Result<String> = safeCall {
        val res = apiService.updateCategory(getBearerToken(), id, CategoryRequest(name, description))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Diperbarui")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun deleteCategory(id: Int): Result<String> = safeCall {
        val res = apiService.deleteCategory(getBearerToken(), id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Dihapus")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    // --- Instruments ---
    suspend fun getInstruments(search: String = ""): Result<List<InstrumentDto>> = safeCall {
        val res = apiService.getInstruments(getBearerToken(), search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun createInstrument(request: InstrumentRequest): Result<String> = safeCall {
        val res = apiService.createInstrument(getBearerToken(), request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Berhasil")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun updateInstrument(id: Int, request: InstrumentRequest): Result<String> = safeCall {
        val res = apiService.updateInstrument(getBearerToken(), id, request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Diperbarui")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun deleteInstrument(id: Int): Result<String> = safeCall {
        val res = apiService.deleteInstrument(getBearerToken(), id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Dihapus")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    // --- Studios ---
    suspend fun getStudios(search: String = ""): Result<List<StudioDto>> = safeCall {
        val res = apiService.getStudios(getBearerToken(), search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun createStudio(request: StudioRequest): Result<String> = safeCall {
        val res = apiService.createStudio(getBearerToken(), request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Berhasil")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun updateStudio(id: Int, request: StudioRequest): Result<String> = safeCall {
        val res = apiService.updateStudio(getBearerToken(), id, request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Diperbarui")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    suspend fun deleteStudio(id: Int): Result<String> = safeCall {
        val res = apiService.deleteStudio(getBearerToken(), id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Dihapus")
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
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