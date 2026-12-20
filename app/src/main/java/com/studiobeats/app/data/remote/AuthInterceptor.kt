package com.studiobeats.app.data.remote

import com.studiobeats.app.data.local.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    companion object {
        val PUBLIC_AUTH_PATHS = listOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Endpoint autentikasi publik tidak memakai Bearer access token
        if (PUBLIC_AUTH_PATHS.any { path.endsWith(it) }) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking { tokenManager.accessToken.firstOrNull() }
        val finalRequest = if (!accessToken.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(finalRequest)
    }
}
