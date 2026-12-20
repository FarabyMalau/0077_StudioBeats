package com.studiobeats.app.data.remote

import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object NetworkErrorParser {
    fun parseHttpError(statusCode: Int, errorBody: String?): String {
        val serverMessage = try {
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message").takeIf { it.isNotBlank() }
            } else null
        } catch (_: Exception) {
            null
        }

        if (serverMessage != null) return serverMessage

        return when (statusCode) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang diisi."
            401 -> "Sesi autentikasi tidak valid atau telah berakhir. Silakan login ulang."
            403 -> "Anda tidak memiliki izin untuk melakukan tindakan ini."
            404 -> "Data atau endpoint tidak ditemukan."
            409 -> "Data bertabrakan atau sedang digunakan transaksi lain."
            413 -> "Ukuran data terlalu besar."
            in 500..599 -> "Server sedang bermasalah (kode $statusCode). Coba beberapa saat lagi."
            else -> "Terjadi kesalahan pada server (kode $statusCode)."
        }
    }

    fun parseException(error: Throwable): String {
        return when (error) {
            is SocketTimeoutException -> "Koneksi ke server melebihi batas waktu. Coba lagi."
            is UnknownHostException, is ConnectException ->
                "Tidak dapat terhubung ke server. Pastikan API aktif dan jaringan terhubung."
            is IOException -> "Gangguan jaringan terjadi. Periksa koneksi Anda."
            else -> error.localizedMessage ?: "Terjadi kesalahan yang tidak diketahui."
        }
    }
}
