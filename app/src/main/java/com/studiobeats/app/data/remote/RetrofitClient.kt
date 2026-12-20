package com.studiobeats.app.data.remote

import android.util.Log
import com.studiobeats.app.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Sesuaikan jika menguji di HP fisik (misal http://192.168.1.10:3000/)
    private const val BASE_URL = "http://10.0.2.2:3000/"
    private const val ENABLE_HTTP_LOG = true

    @Volatile
    private var protectedService: ApiService? = null

    fun init(tokenManager: TokenManager) {
        if (protectedService != null) return
        synchronized(this) {
            if (protectedService != null) return

            // Client khusus refresh token (tanpa AuthInterceptor & TokenAuthenticator)
            val refreshClient = buildBaseClient().build()
            val refreshRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(refreshClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val refreshApi = refreshRetrofit.create(ApiService::class.java)

            // Client utama untuk seluruh request API
            val mainClient = buildBaseClient()
                .addInterceptor(AuthInterceptor(tokenManager))
                .authenticator(TokenAuthenticator(tokenManager, refreshApi))
                .build()
            val mainRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(mainClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            protectedService = mainRetrofit.create(ApiService::class.java)
        }
    }

    val apiService: ApiService
        get() = protectedService
            ?: error("RetrofitClient.init(tokenManager) belum dipanggil.")

    private fun buildBaseClient(): OkHttpClient.Builder {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .apply {
                if (ENABLE_HTTP_LOG) {
                    addInterceptor(safeLoggerInterceptor())
                }
            }
    }

    private fun safeLoggerInterceptor() = Interceptor { chain ->
        val req = chain.request()
        val startMs = System.currentTimeMillis()
        val res = chain.proceed(req)
        val tookMs = System.currentTimeMillis() - startMs
        Log.d("StudioBeatsHTTP", "${req.method} ${req.url.encodedPath} -> ${res.code} (${tookMs}ms)")
        res
    }
}
