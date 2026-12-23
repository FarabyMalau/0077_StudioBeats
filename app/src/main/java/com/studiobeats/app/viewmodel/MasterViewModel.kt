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

data class InstrumentSubTypeSpec(
    val typeName: String,
    val recommendedBrands: List<String>
)

data class CategorySpec(
    val description: String,
    val subTypes: List<InstrumentSubTypeSpec>
)

data class MasterUiState(
    val isLoading: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val instruments: List<InstrumentDto> = emptyList(),
    val studios: List<StudioDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class MasterViewModel(private val repository: MasterRepository) : ViewModel() {
    companion object {
        const val MAX_NAME_LENGTH = 100

        // Saran preset cepat untuk Admin (bukan pembatas; Admin tetap bebas menambah kategori lain)
        val CATEGORY_SPECS: Map<String, CategorySpec> = linkedMapOf(
            "Drum & Perkusi" to CategorySpec(
                description = "Drum Set, Cajon, Tamborin.",
                subTypes = listOf(
                    InstrumentSubTypeSpec(
                        typeName = "Drum Set",
                        recommendedBrands = listOf("Pearl Export Series EXX725S", "Tama Imperialstar IE52KH6W", "Yamaha Stage Custom Birch")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Cajon",
                        recommendedBrands = listOf("Meinl Headliner Snare Cajon", "Schlagwerk CP404 2inOne", "Pearl Primero Box Cajon")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Tamborin",
                        recommendedBrands = listOf("LP (Latin Percussion) Cyclops Tambourine", "Meinl Headliner ABS Tambourine", "Remo Radiant Tambourine")
                    )
                )
            ),
            "Gitar" to CategorySpec(
                description = "Gitar Elektrik, Gitar Akustik, Ukulele.",
                subTypes = listOf(
                    InstrumentSubTypeSpec(
                        typeName = "Gitar Elektrik",
                        recommendedBrands = listOf("Fender Stratocaster Player", "Gibson Les Paul Studio", "Ibanez RG550")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Gitar Akustik",
                        recommendedBrands = listOf("Yamaha FG800 Acoustic", "Taylor 214ce", "Cort AD810")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Ukulele",
                        recommendedBrands = listOf("Kala KA-15S Soprano Ukulele", "Mahalo Kahiko Series", "Fender Venice Soprano")
                    )
                )
            ),
            "Bass" to CategorySpec(
                description = "Bass Elektrik.",
                subTypes = listOf(
                    InstrumentSubTypeSpec(
                        typeName = "Bass Elektrik",
                        recommendedBrands = listOf("Ibanez SR300E Electric Bass", "Fender Precision Bass Player", "Yamaha TRBX304")
                    )
                )
            ),
            "Keyboard & Piano" to CategorySpec(
                description = "Keyboard, Piano, Synthesizer.",
                subTypes = listOf(
                    InstrumentSubTypeSpec(
                        typeName = "Keyboard",
                        recommendedBrands = listOf("Yamaha PSR-SX700 Arranger", "Roland E-X50", "Korg Pa700")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Piano",
                        recommendedBrands = listOf("Roland FP-30X Digital Piano", "Yamaha P-125 Digital Piano", "Kawai ES110")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Synthesizer",
                        recommendedBrands = listOf("Roland JUNO-DS61 Synthesizer", "Korg Kross 2-61", "Yamaha MX61")
                    )
                )
            ),
            "Instrumen Gesek" to CategorySpec(
                description = "Biola.",
                subTypes = listOf(
                    InstrumentSubTypeSpec(
                        typeName = "Biola",
                        recommendedBrands = listOf("Yamaha V5SA Acoustic Violin 4/4", "Stentor Student II Violin", "Cremona SV-175")
                    )
                )
            ),
            "Instrumen Tiup" to CategorySpec(
                description = "Seruling, Saxophone, Terompet, Harmonika.",
                subTypes = listOf(
                    InstrumentSubTypeSpec(
                        typeName = "Seruling",
                        recommendedBrands = listOf("Yamaha YFL-222 Standard Flute", "Pearl Quantz PF-505E", "Gemeinhardt 2SP")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Saxophone",
                        recommendedBrands = listOf("Yamaha YAS-280 Alto Saxophone", "Selmer Paris Axos", "Jupiter JAS700Q")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Terompet",
                        recommendedBrands = listOf("Yamaha YTR-2330 Standard Trumpet", "Bach TR300H2", "Jupiter JTR700")
                    ),
                    InstrumentSubTypeSpec(
                        typeName = "Harmonika",
                        recommendedBrands = listOf("Hohner Special 20 Diatonic (Key of C)", "Suzuki Manji M-20", "Lee Oskar Major Diatonic")
                    )
                )
            )
        )
    }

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
        val cleanName = name.trim()
        val cleanDescription = description?.trim()?.ifBlank { null }

        if (cleanName.isEmpty() || cleanName.length > MAX_NAME_LENGTH) {
            uiState = uiState.copy(errorMessage = "Nama kategori wajib diisi dan maksimal $MAX_NAME_LENGTH karakter.")
            return
        }
        val isDuplicate = uiState.categories.any {
            it.name.trim().equals(cleanName, ignoreCase = true) && it.id != id
        }
        if (isDuplicate) {
            uiState = uiState.copy(errorMessage = "Kategori \"$cleanName\" sudah ditambahkan sebelumnya.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = if (id == null) repository.createCategory(cleanName, cleanDescription)
            else repository.updateCategory(id, cleanName, cleanDescription)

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
            uiState = uiState.copy(isLoading = true, errorMessage = null)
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
        val cleanName = request.name.trim()
        val cleanDesc = request.description?.trim()?.ifBlank { null }

        if (uiState.categories.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Tambahkan data kategori terlebih dahulu.")
            return
        }
        if (cleanName.isEmpty() || cleanName.length > MAX_NAME_LENGTH) {
            uiState = uiState.copy(errorMessage = "Nama atau merek alat wajib diisi dan maksimal $MAX_NAME_LENGTH karakter.")
            return
        }
        if (request.price_per_day <= 0) {
            uiState = uiState.copy(errorMessage = "Tarif sewa per hari harus lebih dari Rp 0.")
            return
        }
        if (request.stock < 0) {
            uiState = uiState.copy(errorMessage = "Stok unit tidak boleh kurang dari 0.")
            return
        }

        val cleanRequest = request.copy(name = cleanName, description = cleanDesc)

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = if (id == null) repository.createInstrument(cleanRequest)
            else repository.updateInstrument(id, cleanRequest)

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
            uiState = uiState.copy(isLoading = true, errorMessage = null)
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
        val cleanName = request.name.trim()
        val cleanFacilities = request.facilities?.trim()?.ifBlank { null }

        if (cleanName.isEmpty() || cleanName.length > MAX_NAME_LENGTH) {
            uiState = uiState.copy(errorMessage = "Nama studio musik wajib diisi dan maksimal $MAX_NAME_LENGTH karakter.")
            return
        }
        if (request.price_per_hour <= 0) {
            uiState = uiState.copy(errorMessage = "Tarif studio per jam harus lebih dari Rp 0.")
            return
        }

        val cleanRequest = request.copy(name = cleanName, facilities = cleanFacilities)

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = if (id == null) repository.createStudio(cleanRequest)
            else repository.updateStudio(id, cleanRequest)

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
            uiState = uiState.copy(isLoading = true, errorMessage = null)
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
