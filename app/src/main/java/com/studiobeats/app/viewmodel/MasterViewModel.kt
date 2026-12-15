package com.studiobeats.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.repository.MasterRepository
import kotlinx.coroutines.launch

data class MasterUiState(
    val isLoading: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val instruments: List<InstrumentDto> = emptyList(),
    val studios: List<StudioDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class MasterViewModel(private val repository: MasterRepository) : ViewModel() {
    var uiState by mutableStateOf(MasterUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadAllMasterData() {
        loadCategories()
        loadInstruments()
        loadStudios()
    }

    // --- Categories ---
    fun loadCategories(search: String = "") {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.getCategories(search)
                .onSuccess { uiState = uiState.copy(isLoading = false, categories = it) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    fun saveCategory(id: Int?, name: String, description: String?) {
        if (name.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama kategori wajib diisi.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            val result = if (id == null) repository.createCategory(name, description)
            else repository.updateCategory(id, name, description)

            result.onSuccess { msg ->
                uiState = uiState.copy(isLoading = false, successMessage = msg)
                loadCategories()
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.message)
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.deleteCategory(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadCategories()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    // --- Instruments ---
    fun loadInstruments(search: String = "") {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.getInstruments(search)
                .onSuccess { uiState = uiState.copy(isLoading = false, instruments = it) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    fun saveInstrument(id: Int?, request: InstrumentRequest) {
        if (request.name.isBlank() || request.price_per_day <= 0) {
            uiState = uiState.copy(errorMessage = "Nama alat dan harga sewa valid wajib diisi.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            val result = if (id == null) repository.createInstrument(request)
            else repository.updateInstrument(id, request)

            result.onSuccess { msg ->
                uiState = uiState.copy(isLoading = false, successMessage = msg)
                loadInstruments()
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.message)
            }
        }
    }

    fun deleteInstrument(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.deleteInstrument(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadInstruments()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    // --- Studios ---
    fun loadStudios(search: String = "") {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.getStudios(search)
                .onSuccess { uiState = uiState.copy(isLoading = false, studios = it) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    fun saveStudio(id: Int?, request: StudioRequest) {
        if (request.name.isBlank() || request.price_per_hour <= 0) {
            uiState = uiState.copy(errorMessage = "Nama studio dan tarif per jam valid wajib diisi.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            val result = if (id == null) repository.createStudio(request)
            else repository.updateStudio(id, request)

            result.onSuccess { msg ->
                uiState = uiState.copy(isLoading = false, successMessage = msg)
                loadStudios()
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.message)
            }
        }
    }

    fun deleteStudio(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.deleteStudio(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadStudios()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }
}

class MasterViewModelFactory(private val repository: MasterRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MasterViewModel(repository) as T
    }
}