package com.studiobeats.app.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studiobeats.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loggedInRole: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    companion object {
        const val MIN_NAME_LENGTH = 2
        const val MAX_NAME_LENGTH = 100
        const val MAX_EMAIL_LENGTH = 100
        const val MIN_PASSWORD_LENGTH = 6
        const val MAX_PASSWORD_BYTES = 72
        private val CONTROL_CHARS_REGEX = Regex("[\\u0000-\\u001F\\u007F\\u200B-\\u200D\\uFEFF]")
    }

    var uiState by mutableStateOf(AuthUiState())
        private set

    private fun sanitizeText(value: String): String {
        return value.replace(CONTROL_CHARS_REGEX, "").trim()
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun clearSessionUiState() {
        uiState = AuthUiState()
    }

    fun consumeLoggedInRole() {
        uiState = uiState.copy(loggedInRole = null)
    }

    fun login(email: String, password: String) {
        if (uiState.isLoading) return

        val cleanEmail = sanitizeText(email).lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi.")
            return
        }
        if (cleanEmail.length > MAX_EMAIL_LENGTH || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.login(cleanEmail, password)
                .onSuccess { role ->
                    uiState = uiState.copy(isLoading = false, loggedInRole = role)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (uiState.isLoading) return

        val cleanName = sanitizeText(name)
        val cleanEmail = sanitizeText(email).lowercase()

        if (cleanName.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Semua kolom wajib diisi.")
            return
        }
        if (cleanName.length < MIN_NAME_LENGTH || cleanName.length > MAX_NAME_LENGTH) {
            uiState = uiState.copy(
                errorMessage = "Nama harus antara $MIN_NAME_LENGTH sampai $MAX_NAME_LENGTH karakter."
            )
            return
        }
        if (cleanEmail.length > MAX_EMAIL_LENGTH || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid.")
            return
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            uiState = uiState.copy(errorMessage = "Password minimal $MIN_PASSWORD_LENGTH karakter.")
            return
        }
        if (password.toByteArray(Charsets.UTF_8).size > MAX_PASSWORD_BYTES) {
            uiState = uiState.copy(errorMessage = "Password maksimal $MAX_PASSWORD_BYTES byte.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.register(cleanName, cleanEmail, password)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            uiState = AuthUiState()
            onLoggedOut()
        }
    }
}

class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(repository) as T
    }
}
