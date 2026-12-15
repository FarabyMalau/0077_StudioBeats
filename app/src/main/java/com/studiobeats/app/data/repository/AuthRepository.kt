package com.studiobeats.app.data.repository

import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.LoginRequest
import com.studiobeats.app.data.model.RegisterRequest
import com.studiobeats.app.data.remote.ApiService
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun register(name: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(name, email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                val data = body.data
                tokenManager.saveSession(
                    accessToken = data.accessToken,
                    refreshToken = data.refreshToken,
                    userId = data.user.id,
                    name = data.user.name,
                    email = data.user.email,
                    role = data.user.role
                )
                Result.success(data.user.role)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            if (errorBody.isNullOrEmpty()) "Terjadi kesalahan"
            else JSONObject(errorBody).optString("message", "Terjadi kesalahan")
        } catch (_: Exception) {
            "Terjadi kesalahan pada respons server"
        }
    }
}