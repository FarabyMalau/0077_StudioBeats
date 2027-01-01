package com.studiobeats.app.viewmodel

import android.net.Uri
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studiobeats.app.data.local.ProfilePhotoStorage
import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.model.ProfileData
import com.studiobeats.app.data.repository.ProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.File

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSavingPhoto: Boolean = false,
    val profileData: ProfileData? = null,
    val photoFile: File? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val tokenManager: TokenManager,
    private val photoStorage: ProfilePhotoStorage
) : ViewModel() {

    companion object {
        const val MIN_NAME_LENGTH = 2
        const val MAX_NAME_LENGTH = 100
        const val MAX_EMAIL_LENGTH = 100
        const val MIN_PASSWORD_LENGTH = 6
        const val MAX_PASSWORD_BYTES = 72
        private val CONTROL_CHARS_REGEX = Regex("[\\u0000-\\u001F\\u007F\\u200B-\\u200D\\uFEFF]")
    }

    var uiState by mutableStateOf(ProfileUiState())
        private set

    private var loadJob: Job? = null

    private fun sanitizeText(value: String): String {
        return value.replace(CONTROL_CHARS_REGEX, "").trim()
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun clearAll() {
        loadJob?.cancel()
        uiState = ProfileUiState()
    }

    fun loadProfile() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            // Muat foto lokal dari Internal Storage terlebih dahulu (tetap tampil meski offline)
            val savedUserId = tokenManager.userId.firstOrNull() ?: 0
            if (savedUserId > 0) {
                val localPhoto = photoStorage.getProfilePhoto(savedUserId)
                uiState = uiState.copy(photoFile = localPhoto)
            }

            repository.getProfile()
                .onSuccess { data ->
                    val resolvedPhoto = photoStorage.getProfilePhoto(data.user.id)
                    uiState = uiState.copy(
                        isLoading = false,
                        profileData = data,
                        photoFile = resolvedPhoto
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
        }
    }

    fun savePhotoFromGallery(uri: Uri) {
        viewModelScope.launch {
            val userId = uiState.profileData?.user?.id ?: tokenManager.userId.firstOrNull() ?: 0
            if (userId <= 0) {
                uiState = uiState.copy(errorMessage = "Sesi pengguna belum siap. Muat ulang profil.")
                return@launch
            }

            uiState = uiState.copy(isSavingPhoto = true, errorMessage = null)
            photoStorage.saveProfilePhoto(userId, uri)
                .onSuccess { savedFile ->
                    uiState = uiState.copy(
                        isSavingPhoto = false,
                        photoFile = savedFile,
                        successMessage = "Foto profil disimpan ke penyimpanan lokal."
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSavingPhoto = false,
                        errorMessage = err.message
                    )
                }
        }
    }

    fun removePhoto() {
        viewModelScope.launch {
            val userId = uiState.profileData?.user?.id ?: tokenManager.userId.firstOrNull() ?: 0
            if (userId <= 0) {
                uiState = uiState.copy(errorMessage = "Sesi pengguna belum siap. Muat ulang profil.")
                return@launch
            }

            uiState = uiState.copy(isSavingPhoto = true, errorMessage = null)
            photoStorage.deleteProfilePhoto(userId)
                .onSuccess {
                    uiState = uiState.copy(
                        isSavingPhoto = false,
                        photoFile = null,
                        successMessage = "Foto profil berhasil dihapus."
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSavingPhoto = false,
                        errorMessage = err.message
                    )
                }
        }
    }

    fun updateProfile(name: String, email: String, onSuccess: () -> Unit) {
        if (uiState.isSubmitting) return

        val cleanName = sanitizeText(name)
        val cleanEmail = sanitizeText(email).lowercase()

        when {
            cleanName.length < MIN_NAME_LENGTH -> {
                uiState = uiState.copy(errorMessage = "Nama minimal $MIN_NAME_LENGTH karakter.")
                return
            }
            cleanName.length > MAX_NAME_LENGTH -> {
                uiState = uiState.copy(errorMessage = "Nama maksimal $MAX_NAME_LENGTH karakter.")
                return
            }
            cleanEmail.length > MAX_EMAIL_LENGTH -> {
                uiState = uiState.copy(errorMessage = "Email maksimal $MAX_EMAIL_LENGTH karakter.")
                return
            }
            cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                uiState = uiState.copy(errorMessage = "Format email tidak valid.")
                return
            }
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null)
            repository.updateProfile(cleanName, cleanEmail)
                .onSuccess { (msg, updatedUser) ->
                    val currentData = uiState.profileData
                    uiState = uiState.copy(
                        isSubmitting = false,
                        profileData = currentData?.copy(user = updatedUser),
                        successMessage = msg
                    )
                    onSuccess()
                    loadProfile()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isSubmitting = false, errorMessage = err.message)
                }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        if (uiState.isSubmitting) return

        when {
            currentPassword.isBlank() -> {
                uiState = uiState.copy(errorMessage = "Password lama wajib diisi.")
                return
            }
            newPassword.length < MIN_PASSWORD_LENGTH -> {
                uiState = uiState.copy(errorMessage = "Password baru minimal $MIN_PASSWORD_LENGTH karakter.")
                return
            }
            newPassword.toByteArray(Charsets.UTF_8).size > MAX_PASSWORD_BYTES -> {
                uiState = uiState.copy(errorMessage = "Password baru maksimal $MAX_PASSWORD_BYTES byte.")
                return
            }
            newPassword != confirmPassword -> {
                uiState = uiState.copy(errorMessage = "Konfirmasi password baru tidak cocok.")
                return
            }
            currentPassword == newPassword -> {
                uiState = uiState.copy(errorMessage = "Password baru tidak boleh sama dengan password lama.")
                return
            }
            currentPassword.toByteArray(Charsets.UTF_8).size > MAX_PASSWORD_BYTES -> {
                uiState = uiState.copy(errorMessage = "Password lama tidak sesuai.")
                return
            }
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null)
            repository.changePassword(currentPassword, newPassword)
                .onSuccess { msg ->
                    uiState = uiState.copy(isSubmitting = false, successMessage = msg)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isSubmitting = false, errorMessage = err.message)
                }
        }
    }
}

class ProfileViewModelFactory(
    private val repository: ProfileRepository,
    private val tokenManager: TokenManager,
    private val photoStorage: ProfilePhotoStorage
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(repository, tokenManager, photoStorage) as T
    }
}
