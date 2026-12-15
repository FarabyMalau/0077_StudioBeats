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
    var uiState by mutableStateOf(AuthUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.login(email.trim(), password)
                .onSuccess { role ->
                    uiState = uiState.copy(isLoading = false, loggedInRole = role)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Semua kolom wajib diisi.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid.")
            return
        }
        if (password.length < 6) {
            uiState = uiState.copy(errorMessage = "Password minimal 6 karakter.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.register(name.trim(), email.trim(), password)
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