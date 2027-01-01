package com.studiobeats.app.data.repository

import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.remote.ApiService
import com.studiobeats.app.data.remote.NetworkErrorParser
import kotlinx.coroutines.CancellationException

class MasterRepository(
    private val apiService: ApiService
) {
    // --- Categories ---
    suspend fun getCategories(search: String = ""): Result<List<CategoryDto>> = safeCall {
        val res = apiService.getCategories(search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun createCategory(name: String, description: String?): Result<String> = safeCall {
        val res = apiService.createCategory(CategoryRequest(name, description))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Berhasil")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateCategory(id: Int, name: String, description: String?): Result<String> = safeCall {
        val res = apiService.updateCategory(id, CategoryRequest(name, description))
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Diperbarui")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun deleteCategory(id: Int): Result<String> = safeCall {
        val res = apiService.deleteCategory(id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Dihapus")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    // --- Instruments ---
    suspend fun getInstruments(search: String = ""): Result<List<InstrumentDto>> = safeCall {
        val res = apiService.getInstruments(search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun createInstrument(request: InstrumentRequest): Result<String> = safeCall {
        val res = apiService.createInstrument(request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Berhasil")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateInstrument(id: Int, request: InstrumentRequest): Result<String> = safeCall {
        val res = apiService.updateInstrument(id, request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Diperbarui")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun deleteInstrument(id: Int): Result<String> = safeCall {
        val res = apiService.deleteInstrument(id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Dihapus")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    // --- Studios ---
    suspend fun getStudios(search: String = ""): Result<List<StudioDto>> = safeCall {
        val res = apiService.getStudios(search)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.data ?: emptyList())
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun createStudio(request: StudioRequest): Result<String> = safeCall {
        val res = apiService.createStudio(request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Berhasil")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateStudio(id: Int, request: StudioRequest): Result<String> = safeCall {
        val res = apiService.updateStudio(id, request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Diperbarui")
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun deleteStudio(id: Int): Result<String> = safeCall {
        val res = apiService.deleteStudio(id)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Dihapus")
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
