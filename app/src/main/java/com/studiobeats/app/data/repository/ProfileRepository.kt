package com.studiobeats.app.data.repository

import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.remote.ApiService
import com.studiobeats.app.data.remote.NetworkErrorParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull

class ProfileRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private suspend fun getBearerToken(): String {
        val token = tokenManager.accessToken.firstOrNull() ?: ""
        return "Bearer $token"
    }

    suspend fun getProfile(): Result<ProfileData> = safeCall {
        val res = apiService.getProfile(getBearerToken())
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            tokenManager.updateUserInfo(body.data.user.name, body.data.user.email)
            Result.success(body.data)
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun updateProfile(name: String, email: String): Result<Pair<String, UserDto>> = safeCall {
        val res = apiService.updateProfile(
            getBearerToken(),
            UpdateProfileRequest(name = name.trim(), email = email.trim().lowercase())
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            val updated = body.data.user
            tokenManager.updateUserInfo(updated.name, updated.email)
            if (!body.data.accessToken.isNullOrBlank()) {
                tokenManager.updateTokens(body.data.accessToken, body.data.refreshToken)
            }
            Result.success((body.message ?: "Profil berhasil diperbarui.") to updated)
        } else {
            Result.failure(
                Exception(NetworkErrorParser.parseHttpError(res.code(), res.errorBody()?.string()))
            )
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<String> = safeCall {
        val res = apiService.changePassword(
            getBearerToken(),
            ChangePasswordRequest(
                currentPassword = currentPassword,
                newPassword = newPassword
            )
        )
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Password berhasil diperbarui.")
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
