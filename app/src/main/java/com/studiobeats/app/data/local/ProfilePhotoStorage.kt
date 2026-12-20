package com.studiobeats.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class ProfilePhotoStorage(context: Context) {
    private val appContext = context.applicationContext
    private val photoDir = File(appContext.filesDir, "profile_photos")

    companion object {
        private const val MAX_DIMENSION = 1024
        private const val JPEG_QUALITY = 85
        private const val MAX_INPUT_BYTES = 10L * 1024 * 1024 // 10 MB
    }

    private fun prefixFor(userId: Int) = "profile_user_${userId}_"

    suspend fun getProfilePhoto(userId: Int): File? = withContext(Dispatchers.IO) {
        if (userId <= 0 || !photoDir.exists()) return@withContext null
        val prefix = prefixFor(userId)
        photoDir.listFiles()
            ?.filter { it.isFile && it.name.startsWith(prefix) && it.name.endsWith(".jpg") }
            ?.maxByOrNull { it.lastModified() }
            ?.takeIf { it.exists() && it.length() > 0L }
    }

    suspend fun saveProfilePhoto(userId: Int, sourceUri: Uri): Result<File> =
        withContext(Dispatchers.IO) {
            if (userId <= 0) {
                return@withContext Result.failure(Exception("ID pengguna tidak valid."))
            }

            try {
                // Validasi ukuran awal bila provider menyediakan panjang file (aman jika null/error)
                val declaredSize = runCatching {
                    appContext.contentResolver
                        .openAssetFileDescriptor(sourceUri, "r")
                        ?.use { it.length } ?: -1L
                }.getOrDefault(-1L)
                if (declaredSize > MAX_INPUT_BYTES) {
                    return@withContext Result.failure(
                        Exception("Ukuran foto terlalu besar. Maksimal 10 MB.")
                    )
                }

                // Baca stream sekali saja ke ByteArray dengan batas maksimal 10 MB
                val imageBytes = appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    val buffer = ByteArrayOutputStream()
                    val chunk = ByteArray(8192)
                    var totalRead = 0L
                    while (true) {
                        val read = input.read(chunk)
                        if (read == -1) break
                        totalRead += read
                        if (totalRead > MAX_INPUT_BYTES) {
                            return@withContext Result.failure(
                                Exception("Ukuran foto terlalu besar. Maksimal 10 MB.")
                            )
                        }
                        buffer.write(chunk, 0, read)
                    }
                    buffer.toByteArray()
                } ?: return@withContext Result.failure(
                    Exception("Tidak dapat membuka gambar dari galeri.")
                )

                if (imageBytes.isEmpty()) {
                    return@withContext Result.failure(
                        Exception("File gambar kosong atau tidak dapat dibaca.")
                    )
                }

                // Tahap 1: baca dimensi saja (nilai kembali memang null saat inJustDecodeBounds = true)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, bounds)

                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    return@withContext Result.failure(
                        Exception("File yang dipilih bukan gambar yang valid.")
                    )
                }

                val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION)

                // Tahap 2: decode bitmap dengan ukuran efisien
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, decodeOptions)
                    ?: return@withContext Result.failure(
                        Exception("Gagal membaca gambar dari galeri.")
                    )

                if (!photoDir.exists() && !photoDir.mkdirs()) {
                    bitmap.recycle()
                    return@withContext Result.failure(
                        Exception("Gagal membuat folder penyimpanan foto lokal.")
                    )
                }

                val targetFile = File(photoDir, "${prefixFor(userId)}${System.currentTimeMillis()}.jpg")
                val tempFile = File(photoDir, "${prefixFor(userId)}temp.tmp")

                try {
                    FileOutputStream(tempFile).use { out ->
                        val compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                        out.flush()
                        if (!compressed) {
                            throw IllegalStateException("Gagal mengompresi gambar.")
                        }
                    }
                } finally {
                    bitmap.recycle()
                }

                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                // Hapus foto lama milik user ini saja (foto akun lain tetap aman)
                val prefix = prefixFor(userId)
                photoDir.listFiles()
                    ?.filter {
                        it.isFile &&
                                it.name.startsWith(prefix) &&
                                it.name.endsWith(".jpg") &&
                                it.absolutePath != targetFile.absolutePath
                    }
                    ?.forEach { it.delete() }

                Result.success(targetFile)
            } catch (e: SecurityException) {
                Result.failure(Exception("Akses ke gambar ditolak oleh sistem."))
            } catch (e: Exception) {
                Result.failure(Exception(e.localizedMessage ?: "Gagal menyimpan foto profil."))
            }
        }

    suspend fun deleteProfilePhoto(userId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        if (userId <= 0) return@withContext Result.success(Unit)
        try {
            if (photoDir.exists()) {
                val prefix = prefixFor(userId)
                photoDir.listFiles()
                    ?.filter { it.isFile && it.name.startsWith(prefix) }
                    ?.forEach { it.delete() }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus foto profil lokal."))
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        var longest = maxOf(width, height)
        while (longest / 2 >= maxDim) {
            longest /= 2
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
