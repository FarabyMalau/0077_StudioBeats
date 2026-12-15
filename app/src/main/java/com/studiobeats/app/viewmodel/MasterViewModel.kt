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
        val CATEGORY_SPECS: Map<String, CategorySpec> = linkedMapOf(
            "Instrumen Musik" to CategorySpec(
                description = "Drum Set & Perkusi, Gitar Elektrik, Gitar Akustik, Bass Elektrik, Keyboard & Synthesizer, Piano.",
                subTypes = listOf(
                    InstrumentSubTypeSpec("Drum Set & Perkusi", listOf("Pearl Export Series", "Tama Imperialstar", "Yamaha Stage Custom")),
                    InstrumentSubTypeSpec("Gitar Elektrik", listOf("Fender Stratocaster Player", "Gibson Les Paul Studio", "Ibanez RG550")),
                    InstrumentSubTypeSpec("Gitar Akustik", listOf("Yamaha FG800", "Taylor 214ce", "Cort AD810")),
                    InstrumentSubTypeSpec("Bass Elektrik", listOf("Fender Precision Bass", "Ibanez SR300E", "Yamaha TRBX304")),
                    InstrumentSubTypeSpec("Keyboard & Synthesizer", listOf("Roland JUNO-DS61", "Korg Kross 2", "Yamaha MX61")),
                    InstrumentSubTypeSpec("Piano", listOf("Yamaha P-125 Digital Piano", "Roland FP-30X", "Kawai ES110"))
                )
            ),
            "Amplifier & Efek" to CategorySpec(
                description = "Guitar Amplifier, Bass Amplifier, Effect Pedal, Multi-Effects Processor, DI Box (Direct Injection Box).",
                subTypes = listOf(
                    InstrumentSubTypeSpec("Guitar Amplifier", listOf("Marshall JCM900", "Fender Twin Reverb", "Boss Katana-100")),
                    InstrumentSubTypeSpec("Bass Amplifier", listOf("Ampeg BA-115", "Fender Rumble 100", "Hartke HD75")),
                    InstrumentSubTypeSpec("Effect Pedal", listOf("Boss DS-1 Distortion", "Ibanez TS9 Tube Screamer", "Dunlop Cry Baby Wah")),
                    InstrumentSubTypeSpec("Multi-Effects Processor", listOf("Line 6 Helix LT", "Boss GT-1000", "Zoom G5n")),
                    InstrumentSubTypeSpec("DI Box (Direct Injection Box)", listOf("Radial J48 Active DI", "Behringer Ultra-DI DI100", "Countryman Type 85"))
                )
            ),
            "Mikrofon & Aksesori" to CategorySpec(
                description = "Mikrofon Vokal, Mikrofon Instrumen, Microphone Stand, Pop Filter, Kabel Mikrofon.",
                subTypes = listOf(
                    InstrumentSubTypeSpec("Mikrofon Vokal", listOf("Shure SM58", "Sennheiser e835", "Neumann KMS 105")),
                    InstrumentSubTypeSpec("Mikrofon Instrumen", listOf("Shure SM57", "Sennheiser MD 421-II", "AKG D112")),
                    InstrumentSubTypeSpec("Microphone Stand", listOf("Konig & Meyer 210/9 Boom Stand", "Hercules MS533B Stand")),
                    InstrumentSubTypeSpec("Pop Filter", listOf("Stedman Proscreen XL", "Samson PS01 Pop Filter")),
                    InstrumentSubTypeSpec("Kabel Mikrofon", listOf("Mogami Gold Studio XLR", "Canare L-4E6S XLR"))
                )
            ),
            "Audio & Mixing" to CategorySpec(
                description = "Audio Mixer, Audio Interface, Digital Mixer, Signal Processor.",
                subTypes = listOf(
                    InstrumentSubTypeSpec("Audio Mixer", listOf("Mackie ProFX12v3", "Yamaha MG10XU", "Allen & Heath ZED-10")),
                    InstrumentSubTypeSpec("Audio Interface", listOf("Focusrite Scarlett 2i2", "Universal Audio Volt 2", "Steinberg UR22C")),
                    InstrumentSubTypeSpec("Digital Mixer", listOf("Behringer X32 Compact", "Allen & Heath SQ-5", "Yamaha TF1")),
                    InstrumentSubTypeSpec("Signal Processor", listOf("dbx 266xs Compressor/Gate", "Lexicon MX200 Reverb"))
                )
            ),
            "Monitoring Audio" to CategorySpec(
                description = "Studio Monitor Speaker, Headphone Monitoring, Headphone Amplifier.",
                subTypes = listOf(
                    InstrumentSubTypeSpec("Studio Monitor Speaker", listOf("Yamaha HS8", "KRK Rokit 5 G4", "ADAM Audio T7V")),
                    InstrumentSubTypeSpec("Headphone Monitoring", listOf("Audio-Technica ATH-M50x", "Beyerdynamic DT 770 Pro", "Sony MDR-7506")),
                    InstrumentSubTypeSpec("Headphone Amplifier", listOf("Behringer Powerplay HA400", "PreSonus HP4"))
                )
            ),
            "Perangkat Rekaman & Produksi" to CategorySpec(
                description = "Komputer / Laptop, DAW (Digital Audio Workstation), MIDI Controller, MIDI Keyboard, Perangkat Rekaman Digital.",
                subTypes = listOf(
                    InstrumentSubTypeSpec("Komputer / Laptop", listOf("Apple MacBook Pro M3 Studio", "Studio PC Workstation i9")),
                    InstrumentSubTypeSpec("DAW (Digital Audio Workstation)", listOf("Logic Pro / Ableton Live Suite", "Steinberg Cubase Pro")),
                    InstrumentSubTypeSpec("MIDI Controller", listOf("Akai MPK Mini Mk3", "Novation Launchpad X", "NI Maschine Mk3")),
                    InstrumentSubTypeSpec("MIDI Keyboard", listOf("Arturia KeyLab Essential 61", "M-Audio Oxygen Pro 49")),
                    InstrumentSubTypeSpec("Perangkat Rekaman Digital", listOf("Zoom H6 Handy Recorder", "Tascam Portacapture X8"))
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
        if (!CATEGORY_SPECS.containsKey(name)) {
            uiState = uiState.copy(errorMessage = "Pilih salah satu dari 6 kategori standar.")
            return
        }
        val isDuplicate = uiState.categories.any { it.name.equals(name, ignoreCase = true) && it.id != id }
        if (isDuplicate) {
            uiState = uiState.copy(errorMessage = "Kategori \"$name\" sudah ditambahkan sebelumnya.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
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
        if (uiState.categories.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Tambahkan data kategori terlebih dahulu.")
            return
        }
        if (request.name.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama atau merek alat wajib diisi.")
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

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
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
        if (request.name.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama studio musik wajib diisi.")
            return
        }
        if (request.price_per_hour <= 0) {
            uiState = uiState.copy(errorMessage = "Tarif studio per jam harus lebih dari Rp 0.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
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