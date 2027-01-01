package com.studiobeats.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studiobeats.app.data.model.*
import com.studiobeats.app.data.repository.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class TransactionUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val rentals: List<RentalDto> = emptyList(),
    val bookings: List<BookingDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class TransactionViewModel(private val repository: TransactionRepository) : ViewModel() {
    companion object {
        const val MAX_DURATION_DAYS = 365
        const val MAX_NOTES_LENGTH = 500
        const val OPEN_HOUR = 8
        const val LAST_START_HOUR = 22
        private val JAKARTA_TZ = TimeZone.getTimeZone("Asia/Jakarta")
        private val ID_LOCALE = Locale.Builder().setLanguage("id").setRegion("ID").build()

        fun allowedNextStatuses(currentStatus: String): List<String> = when (currentStatus) {
            "Pending" -> listOf("Dikonfirmasi", "Dibatalkan")
            "Dikonfirmasi" -> listOf("Selesai", "Dibatalkan")
            else -> emptyList()
        }

        fun formatRupiah(amount: Long): String {
            return "Rp ${NumberFormat.getNumberInstance(ID_LOCALE).format(amount)}"
        }

        fun getTodayJakarta(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = JAKARTA_TZ
            }
            return sdf.format(Calendar.getInstance(JAKARTA_TZ).time)
        }

        fun getTomorrowJakarta(): String {
            val cal = Calendar.getInstance(JAKARTA_TZ).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = JAKARTA_TZ
            }
            return sdf.format(cal.time)
        }

        fun getCurrentHourJakarta(): Int {
            return Calendar.getInstance(JAKARTA_TZ).get(Calendar.HOUR_OF_DAY)
        }
    }

    var uiState by mutableStateOf(TransactionUiState())
        private set

    private var lastRentalSearch = ""
    private var lastBookingSearch = ""
    private var rentalsJob: Job? = null
    private var bookingsJob: Job? = null

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun clearAll() {
        rentalsJob?.cancel()
        bookingsJob?.cancel()
        lastRentalSearch = ""
        lastBookingSearch = ""
        uiState = TransactionUiState()
    }

    // --- Rentals ---
    fun loadRentals(search: String = lastRentalSearch) {
        lastRentalSearch = search
        rentalsJob?.cancel()
        rentalsJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getRentals(search)
                .onSuccess { uiState = uiState.copy(isLoading = false, rentals = it) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    fun createRental(
        instrument: InstrumentDto,
        rentalDate: String,
        durationDays: Int,
        notes: String? = null,
        onSuccess: () -> Unit
    ) {
        val estimatedTotal = instrument.price_per_day.toLong() * durationDays.toLong()
        val cleanNotes = notes?.trim()?.ifBlank { null }
        when {
            instrument.stock < 1 -> {
                uiState = uiState.copy(errorMessage = "Stok alat musik sedang habis.")
                return
            }
            rentalDate < getTodayJakarta() -> {
                uiState = uiState.copy(errorMessage = "Tanggal mulai sewa tidak boleh di masa lalu.")
                return
            }
            durationDays !in 1..MAX_DURATION_DAYS -> {
                uiState = uiState.copy(errorMessage = "Durasi sewa harus antara 1 sampai $MAX_DURATION_DAYS hari.")
                return
            }
            cleanNotes != null && cleanNotes.length > MAX_NOTES_LENGTH -> {
                uiState = uiState.copy(errorMessage = "Catatan maksimal $MAX_NOTES_LENGTH karakter.")
                return
            }
            estimatedTotal > Int.MAX_VALUE.toLong() -> {
                uiState = uiState.copy(errorMessage = "Total harga melebihi batas maksimum transaksi.")
                return
            }
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isSubmitting = true, errorMessage = null)
            repository.createRental(
                CreateRentalRequest(
                    instrument_id = instrument.id,
                    rental_date = rentalDate,
                    duration_days = durationDays,
                    notes = cleanNotes
                )
            ).onSuccess { msg ->
                uiState = uiState.copy(
                    isLoading = false,
                    isSubmitting = false,
                    successMessage = msg
                )
                loadRentals("")
                onSuccess()
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, isSubmitting = false, errorMessage = err.message)
            }
        }
    }

    fun updateRentalNotes(rentalId: Int, notes: String?, onDone: () -> Unit = {}) {
        if (uiState.isSubmitting) return

        val cleanNotes = notes?.trim()?.ifBlank { null }
        if (cleanNotes != null && cleanNotes.length > MAX_NOTES_LENGTH) {
            uiState = uiState.copy(errorMessage = "Catatan maksimal $MAX_NOTES_LENGTH karakter.")
            return
        }

        val rental = uiState.rentals.firstOrNull { it.id == rentalId }
        if (rental == null) {
            uiState = uiState.copy(errorMessage = "Data penyewaan tidak ditemukan. Muat ulang riwayat.")
            return
        }
        if (rental.status != "Pending") {
            uiState = uiState.copy(errorMessage = "Catatan hanya dapat diubah selama status penyewaan Pending.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            repository.updateRentalNotes(rentalId, cleanNotes)
                .onSuccess { message ->
                    uiState = uiState.copy(isSubmitting = false, successMessage = message)
                    loadRentals(lastRentalSearch)
                    onDone()
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "Gagal memperbarui catatan penyewaan."
                    )
                }
        }
    }

    fun updateRentalStatus(id: Int, newStatus: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isSubmitting = true, errorMessage = null)
            repository.updateRentalStatus(id, newStatus)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, successMessage = msg)
                    loadRentals(lastRentalSearch)
                    onDone()
                }.onFailure { err ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, errorMessage = err.message)
                }
        }
    }

    fun deleteRental(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isSubmitting = true, errorMessage = null)
            repository.deleteRental(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, successMessage = msg)
                    loadRentals(lastRentalSearch)
                    onDone()
                }.onFailure { err ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, errorMessage = err.message)
                }
        }
    }

    // --- Studio Bookings ---
    fun loadBookings(search: String = lastBookingSearch) {
        lastBookingSearch = search
        bookingsJob?.cancel()
        bookingsJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getBookings(search)
                .onSuccess { uiState = uiState.copy(isLoading = false, bookings = it) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    fun createBooking(
        studio: StudioDto,
        bookingDate: String,
        startHour: Int,
        durationHours: Int,
        onSuccess: () -> Unit
    ) {
        val today = getTodayJakarta()
        val estimatedTotal = studio.price_per_hour.toLong() * durationHours.toLong()
        when {
            studio.status != "Tersedia" -> {
                uiState = uiState.copy(errorMessage = "Studio sedang ${studio.status} dan tidak bisa dipesan.")
                return
            }
            bookingDate < today -> {
                uiState = uiState.copy(errorMessage = "Tanggal booking tidak boleh di masa lalu.")
                return
            }
            startHour !in OPEN_HOUR..LAST_START_HOUR -> {
                uiState = uiState.copy(errorMessage = "Jam mulai booking studio hanya tersedia pukul 08:00 sampai 22:00.")
                return
            }
            bookingDate == today && startHour <= getCurrentHourJakarta() -> {
                uiState = uiState.copy(errorMessage = "Jam mulai untuk hari ini harus lebih besar dari jam sekarang.")
                return
            }
            durationHours <= 0 || startHour + durationHours > 24 -> {
                uiState = uiState.copy(errorMessage = "Durasi jam tidak valid atau melewati jam 24:00.")
                return
            }
            estimatedTotal > Int.MAX_VALUE.toLong() -> {
                uiState = uiState.copy(errorMessage = "Total harga melebihi batas maksimum transaksi.")
                return
            }
        }

        val startStr = String.format(Locale.US, "%02d:00", startHour)

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isSubmitting = true, errorMessage = null)
            repository.createBooking(
                CreateBookingRequest(
                    studio_id = studio.id,
                    booking_date = bookingDate,
                    start_time = startStr,
                    duration_hours = durationHours
                )
            ).onSuccess { msg ->
                uiState = uiState.copy(isLoading = false, isSubmitting = false, successMessage = msg)
                loadBookings("")
                onSuccess()
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, isSubmitting = false, errorMessage = err.message)
            }
        }
    }

    fun updateBookingStatus(id: Int, newStatus: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isSubmitting = true, errorMessage = null)
            repository.updateBookingStatus(id, newStatus)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, successMessage = msg)
                    loadBookings(lastBookingSearch)
                    onDone()
                }.onFailure { err ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, errorMessage = err.message)
                }
        }
    }

    fun deleteBooking(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isSubmitting = true, errorMessage = null)
            repository.deleteBooking(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, successMessage = msg)
                    loadBookings(lastBookingSearch)
                    onDone()
                }.onFailure { err ->
                    uiState = uiState.copy(isLoading = false, isSubmitting = false, errorMessage = err.message)
                }
        }
    }
}

class TransactionViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TransactionViewModel(repository) as T
    }
}
