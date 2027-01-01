package com.studiobeats.app.data.repository

import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.LoginRequest
import com.studiobeats.app.data.model.RegisterRequest
import com.studiobeats.app.data.remote.ApiService
import com.studiobeats.app.data.remote.NetworkErrorParser
import kotlinx.coroutines.CancellationException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun register(name: String, email: String, password: String): Result<String> {
        return try {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            val response = apiService.register(RegisterRequest(cleanName, cleanEmail, password))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                val errMsg = NetworkErrorParser.parseHttpError(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(errMsg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(NetworkErrorParser.parseException(e)))
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val response = apiService.login(LoginRequest(cleanEmail, password))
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
                val errMsg = NetworkErrorParser.parseHttpError(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(errMsg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(NetworkErrorParser.parseException(e)))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
