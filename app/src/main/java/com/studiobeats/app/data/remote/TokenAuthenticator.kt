package com.studiobeats.app.data.remote

import com.studiobeats.app.data.local.SessionManager
import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.RefreshTokenRequest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: ApiService
) : Authenticator {
    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (AuthInterceptor.PUBLIC_AUTH_PATHS.any { path.endsWith(it) }) {
            return null
        }

        // Hindari loop tak terbatas jika request hasil retry tetap 401
        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(lock) {
            val requestToken = extractBearerToken(response.request.header("Authorization"))
            val currentAccessToken = runBlocking { tokenManager.accessToken.firstOrNull() }

            // Jika thread lain baru saja memperbarui token, langsung pakai token baru itu
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val currentRefreshToken = runBlocking { tokenManager.refreshToken.firstOrNull() }
            if (currentRefreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.clearSession() }
                SessionManager.notifySessionExpired()
                return null
            }

            return try {
                val refreshResponse = refreshApi
                    .refreshTokenSync(RefreshTokenRequest(currentRefreshToken))
                    .execute()

                if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                    val data = refreshResponse.body()?.data
                    val newAccess = data?.accessToken
                    val newRefresh = data?.refreshToken?.takeIf { it.isNotBlank() } ?: currentRefreshToken

                    if (!newAccess.isNullOrBlank()) {
                        runBlocking { tokenManager.updateTokens(newAccess, newRefresh) }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccess")
                            .build()
                    } else {
                        null
                    }
                } else if (refreshResponse.code() in listOf(400, 401, 403)) {
                    runBlocking { tokenManager.clearSession() }
                    SessionManager.notifySessionExpired(
                        NetworkErrorParser.parseHttpError(
                            refreshResponse.code(),
                            refreshResponse.errorBody()?.string()
                        )
                    )
                    null
                } else {
                    // Error 5xx sementara: jangan hapus sesi pengguna
                    null
                }
            } catch (_: IOException) {
                // Jaringan putus saat refresh: jangan hapus sesi pengguna
                null
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun extractBearerToken(headerValue: String?): String? {
        if (headerValue.isNullOrBlank()) return null
        val parts = headerValue.trim().split(Regex("\\s+"), limit = 2)
        return if (parts.size == 2 && parts[0].equals("Bearer", ignoreCase = true)) {
            parts[1].trim().ifBlank { null }
        } else {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
