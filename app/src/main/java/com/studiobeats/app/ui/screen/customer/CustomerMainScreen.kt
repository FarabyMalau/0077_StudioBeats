package com.studiobeats.app.ui.screen.customer

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.studiobeats.app.data.model.BookingDto
import com.studiobeats.app.data.model.InstrumentDto
import com.studiobeats.app.data.model.StudioDto
import com.studiobeats.app.viewmodel.MasterViewModel
import com.studiobeats.app.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerMainScreen(
    viewModel: MasterViewModel,
    transactionViewModel: TransactionViewModel,
    userName: String,
    userEmail: String,
    onNavigateToProfile: () -> Unit = {},
    onLogout: () -> Unit
) {
    var selectedNav by remember { mutableIntStateOf(0) }
    var historyTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }

    var selectedInstrument by remember { mutableStateOf<InstrumentDto?>(null) }
    var rentingInstrument by remember { mutableStateOf<InstrumentDto?>(null) }

    var selectedStudio by remember { mutableStateOf<StudioDto?>(null) }
    var bookingStudio by remember { mutableStateOf<StudioDto?>(null) }

    var cancelTarget by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val state = viewModel.uiState
    val txState = transactionViewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    val filteredInstruments = remember(state.instruments, selectedCategoryId) {
        if (selectedCategoryId == null) state.instruments
        else state.instruments.filter { it.category_id == selectedCategoryId }
    }

    LaunchedEffect(Unit) {
        viewModel.loadAllMasterData()
        transactionViewModel.loadRentals()
        transactionViewModel.loadBookings()
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(txState.successMessage) {
        txState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            transactionViewModel.clearMessages()
        }
    }

    // Error di luar dialog ditampilkan melalui Snackbar
    LaunchedEffect(txState.errorMessage, rentingInstrument, bookingStudio) {
        if (rentingInstrument == null && bookingStudio == null) {
            txState.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                transactionViewModel.clearMessages()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (selectedNav) {
                            0 -> "Katalog Alat Musik"
                            1 -> "Daftar Studio Musik"
                            2 -> "Riwayat Transaksi"
                            else -> "Profil Pengguna"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profil"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedNav == 0,
                    onClick = {
                        selectedNav = 0
                        searchQuery = ""
                        selectedCategoryId = null
                        viewModel.loadInstruments()
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Alat") }
                )
                NavigationBarItem(
                    selected = selectedNav == 1,
                    onClick = {
                        selectedNav = 1
                        searchQuery = ""
                        viewModel.loadStudios()
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    label = { Text("Studio") }
                )
                NavigationBarItem(
                    selected = selectedNav == 2,
                    onClick = {
                        selectedNav = 2
                        searchQuery = ""
                        transactionViewModel.loadRentals()
                        transactionViewModel.loadBookings()
                    },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Riwayat") }
                )
                NavigationBarItem(
                    selected = selectedNav == 3,
                    onClick = { selectedNav = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (selectedNav == 2) {
                TabRow(selectedTabIndex = historyTab) {
                    Tab(
                        selected = historyTab == 0,
                        onClick = {
                            historyTab = 0
                            searchQuery = ""
                            transactionViewModel.loadRentals()
                        },
                        text = { Text("Sewa Alat") }
                    )
                    Tab(
                        selected = historyTab == 1,
                        onClick = {
                            historyTab = 1
                            searchQuery = ""
                            transactionViewModel.loadBookings()
                        },
                        text = { Text("Booking Studio") }
                    )
                }
            }

            if (selectedNav in 0..2) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        val limited = q.take(100)
                        searchQuery = limited
                        when (selectedNav) {
                            0 -> viewModel.loadInstruments(limited)
                            1 -> viewModel.loadStudios(limited)
                            2 -> if (historyTab == 0) transactionViewModel.loadRentals(limited)
                            else transactionViewModel.loadBookings(limited)
                        }
                    },
                    label = {
                        Text(
                            when {
                                selectedNav == 0 -> "Cari nama alat, jenis (gitar, drum), atau kategori..."
                                selectedNav == 1 -> "Cari nama studio atau fasilitas..."
                                historyTab == 0 -> "Cari nama alat, tanggal (YYYY-MM-DD), atau status..."
                                else -> "Cari nama studio, tanggal (YYYY-MM-DD), atau status..."
                            }
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            if (selectedNav == 0 && state.categories.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { selectedCategoryId = null },
                            label = { Text("Semua") }
                        )
                    }
                    items(state.categories, key = { "chip_${it.id}" }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = {
                                selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                            },
                            label = { Text(cat.name) }
                        )
                    }
                }
            }

            if (state.isLoading || txState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (selectedNav) {
                0 -> {
                    if (filteredInstruments.isEmpty() && !state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Alat musik tidak ditemukan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredInstruments, key = { "c_inst_${it.id}" }) { inst ->
                                val (parsedType, _) = parseInstrumentDescription(inst.description)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedInstrument = inst }
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(inst.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = buildString {
                                                append("Kategori: ${inst.category_name ?: "-"}")
                                                if (parsedType != null) append(" • Jenis: $parsedType")
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${TransactionViewModel.formatRupiah(inst.price_per_day.toLong())} / hari",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (inst.stock > 0) "Stok: ${inst.stock}" else "Stok Habis",
                                                color = if (inst.stock > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (state.studios.isEmpty() && !state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Studio musik tidak ditemukan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.studios, key = { "c_studio_${it.id}" }) { studio ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedStudio = studio }
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(studio.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                            CustomerStatusBadge(status = studio.status)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Fasilitas: ${studio.facilities ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "${TransactionViewModel.formatRupiah(studio.price_per_hour.toLong())} / jam",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (historyTab == 0) {
                        if (txState.rentals.isEmpty() && !txState.isLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Belum ada riwayat penyewaan alat.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(txState.rentals, key = { "c_rent_${it.id}" }) { rental ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = rental.instrument_name ?: "Alat #${rental.instrument_id}",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                CustomerStatusBadge(status = rental.status)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Tanggal Mulai: ${rental.rental_date}", style = MaterialTheme.typography.bodySmall)
                                            Text("Durasi: ${rental.duration_days} hari", style = MaterialTheme.typography.bodySmall)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = TransactionViewModel.formatRupiah(rental.total_price),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                if (rental.status == "Pending") {
                                                    TextButton(onClick = {
                                                        cancelTarget = "penyewaan '${rental.instrument_name ?: "-"}'" to {
                                                            transactionViewModel.updateRentalStatus(rental.id, "Dibatalkan") {
                                                                viewModel.loadInstruments()
                                                            }
                                                        }
                                                    }) {
                                                        Text("Batalkan", color = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (txState.bookings.isEmpty() && !txState.isLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Belum ada riwayat booking studio.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(txState.bookings, key = { "c_book_${it.id}" }) { booking: BookingDto ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = booking.studio_name ?: "Studio #${booking.studio_id}",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                CustomerStatusBadge(status = booking.status)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Tanggal: ${booking.booking_date}", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                "Jam: ${booking.start_time} - ${booking.end_time} (${booking.duration_hours} jam)",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = TransactionViewModel.formatRupiah(booking.total_price),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                if (booking.status == "Pending") {
                                                    TextButton(onClick = {
                                                        cancelTarget = "booking '${booking.studio_name ?: "-"}'" to {
                                                            transactionViewModel.updateBookingStatus(booking.id, "Dibatalkan")
                                                        }
                                                    }) {
                                                        Text("Batalkan", color = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(userName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(userEmail, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onNavigateToProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kelola Profil & Foto")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    }

    // Dialog Detail Alat Musik
    selectedInstrument?.let { inst ->
        val (parsedType, cleanNote) = parseInstrumentDescription(inst.description)
        AlertDialog(
            onDismissRequest = { selectedInstrument = null },
            title = { Text(inst.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kategori: ${inst.category_name ?: "-"}")
                    if (parsedType != null) Text("Jenis Perangkat: $parsedType")
                    Text("Tarif Sewa: ${TransactionViewModel.formatRupiah(inst.price_per_day.toLong())} / hari")
                    Text("Ketersediaan Stok: ${inst.stock} unit")
                    Text("Spesifikasi: ${cleanNote ?: "Tidak ada keterangan tambahan."}")
                }
            },
            confirmButton = {
                Button(
                    enabled = inst.stock > 0,
                    onClick = {
                        transactionViewModel.clearMessages()
                        selectedInstrument = null
                        rentingInstrument = inst
                    }
                ) {
                    Text(if (inst.stock > 0) "Sewa Alat" else "Stok Habis")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedInstrument = null }) { Text("Tutup") }
            }
        )
    }

    // Dialog Form Sewa Alat Musik
    rentingInstrument?.let { inst ->
        RentalFormDialog(
            instrument = inst,
            isLoading = txState.isLoading,
            serverError = txState.errorMessage,
            onClearError = { transactionViewModel.clearMessages() },
            onDismiss = {
                transactionViewModel.clearMessages()
                rentingInstrument = null
            },
            onSubmit = { rentalDate, durationDays ->
                transactionViewModel.createRental(inst, rentalDate, durationDays) {
                    rentingInstrument = null
                    viewModel.loadInstruments()
                }
            }
        )
    }

    // Dialog Detail Studio
    selectedStudio?.let { studio ->
        AlertDialog(
            onDismissRequest = { selectedStudio = null },
            title = { Text(studio.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status Ruangan: ${studio.status}")
                    Text("Tarif Sewa: ${TransactionViewModel.formatRupiah(studio.price_per_hour.toLong())} / jam")
                    Text("Fasilitas: ${studio.facilities ?: "-"}")
                }
            },
            confirmButton = {
                Button(
                    enabled = studio.status == "Tersedia",
                    onClick = {
                        transactionViewModel.clearMessages()
                        selectedStudio = null
                        bookingStudio = studio
                    }
                ) {
                    Text(if (studio.status == "Tersedia") "Booking Studio" else "Tidak Tersedia")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedStudio = null }) { Text("Tutup") }
            }
        )
    }

    // Dialog Form Booking Studio
    bookingStudio?.let { studio ->
        BookingFormDialog(
            studio = studio,
            isLoading = txState.isLoading,
            serverError = txState.errorMessage,
            onClearError = { transactionViewModel.clearMessages() },
            onDismiss = {
                transactionViewModel.clearMessages()
                bookingStudio = null
            },
            onSubmit = { bookingDate, startHour, durationHours ->
                transactionViewModel.createBooking(studio, bookingDate, startHour, durationHours) {
                    bookingStudio = null
                }
            }
        )
    }

    // Dialog Konfirmasi Pembatalan
    cancelTarget?.let { (label, onConfirm) ->
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            title = { Text("Konfirmasi Pembatalan") },
            text = { Text("Yakin ingin membatalkan $label? Pesanan yang dibatalkan tidak dapat diaktifkan kembali.") },
            confirmButton = {
                TextButton(onClick = { onConfirm(); cancelTarget = null }) {
                    Text("Ya, Batalkan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) { Text("Kembali") }
            }
        )
    }

    // Dialog Konfirmasi Logout
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Yakin ingin keluar dari akun StudioBeats?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun RentalFormDialog(
    instrument: InstrumentDto,
    isLoading: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val today = remember { TransactionViewModel.getTodayJakarta() }
    var rentalDate by remember { mutableStateOf(today) }
    var durationText by remember { mutableStateOf("1") }
    var durationTouched by remember { mutableStateOf(false) }

    val durationDays = durationText.toIntOrNull() ?: 0
    val isPastDate = rentalDate < today
    val estimatedTotal = instrument.price_per_day.toLong() * durationDays.coerceAtLeast(0)
    val isTotalOverflow = estimatedTotal > Int.MAX_VALUE.toLong()

    val durationError = when {
        durationText.isBlank() -> "Durasi sewa wajib diisi."
        durationDays !in 1..TransactionViewModel.MAX_DURATION_DAYS ->
            "Durasi harus antara 1 sampai ${TransactionViewModel.MAX_DURATION_DAYS} hari."
        else -> null
    }
    val shownDurationError = if (durationTouched) durationError else null
    val isValid = !isPastDate && durationError == null && !isTotalOverflow && !isLoading

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Sewa ${instrument.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Tarif: ${TransactionViewModel.formatRupiah(instrument.price_per_day.toLong())} / hari | 1 transaksi = 1 unit (Stok: ${instrument.stock})",
                    style = MaterialTheme.typography.bodySmall
                )

                DateFieldPicker(
                    label = "Tanggal Mulai Sewa",
                    dateValue = rentalDate,
                    minDateStr = today,
                    onDateSelected = { picked ->
                        onClearError()
                        rentalDate = picked
                    },
                    context = context
                )

                if (isPastDate) {
                    Text(
                        text = "Tanggal mulai sewa tidak boleh di masa lalu.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { input ->
                        onClearError()
                        durationTouched = true
                        durationText = input.filter { it.isDigit() }.take(3)
                    },
                    label = { Text("Durasi Sewa (hari)") },
                    isError = shownDurationError != null,
                    supportingText = shownDurationError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isTotalOverflow) {
                    Text(
                        text = "Total harga melebihi batas maksimum transaksi.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Durasi: $durationDays hari", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Estimasi Total: ${TransactionViewModel.formatRupiah(estimatedTotal)}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = isValid, onClick = { onSubmit(rentalDate, durationDays) }) {
                Text(if (isLoading) "Memproses..." else "Konfirmasi Sewa")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingFormDialog(
    studio: StudioDto,
    isLoading: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, Int, Int) -> Unit
) {
    val context = LocalContext.current
    val today = remember { TransactionViewModel.getTodayJakarta() }
    val tomorrow = remember { TransactionViewModel.getTomorrowJakarta() }
    val currentHour = remember { TransactionViewModel.getCurrentHourJakarta() }

    val defaultDate = if (currentHour >= 22) tomorrow else today
    val defaultStart = if (currentHour in 8..21) currentHour + 1 else 9

    var bookingDate by remember { mutableStateOf(defaultDate) }
    var startHour by remember { mutableIntStateOf(defaultStart) }
    var durationHours by remember { mutableIntStateOf(1) }

    var startExpanded by remember { mutableStateOf(false) }
    var durationExpanded by remember { mutableStateOf(false) }

    val startOptions = (8..22).toList()
    val maxDuration = (24 - startHour).coerceAtLeast(1)
    val durationOptions = (1..maxDuration).toList()
    val endHour = startHour + durationHours
    val isPastDate = bookingDate < today
    val isPastTodayTime = bookingDate == today && startHour <= currentHour
    val estimatedTotal = studio.price_per_hour.toLong() * durationHours
    val isTotalOverflow = estimatedTotal > Int.MAX_VALUE.toLong()
    val isValid = !isPastDate && durationHours in 1..maxDuration && !isPastTodayTime && !isTotalOverflow && !isLoading

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Booking ${studio.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Tarif: ${TransactionViewModel.formatRupiah(studio.price_per_hour.toLong())} / jam | Jam mulai: 08:00 - 22:00",
                    style = MaterialTheme.typography.bodySmall
                )

                DateFieldPicker(
                    label = "Tanggal Booking",
                    dateValue = bookingDate,
                    minDateStr = today,
                    onDateSelected = { picked ->
                        onClearError()
                        bookingDate = picked
                    },
                    context = context
                )

                if (isPastDate) {
                    Text(
                        text = "Tanggal booking tidak boleh di masa lalu.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                ExposedDropdownMenuBox(expanded = startExpanded, onExpandedChange = { startExpanded = !startExpanded }) {
                    OutlinedTextField(
                        value = String.format(Locale.US, "%02d:00", startHour),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jam Mulai") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = startExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = startExpanded, onDismissRequest = { startExpanded = false }) {
                        startOptions.forEach { h ->
                            DropdownMenuItem(
                                text = { Text(String.format(Locale.US, "%02d:00", h)) },
                                onClick = {
                                    onClearError()
                                    startHour = h
                                    val newMax = (24 - h).coerceAtLeast(1)
                                    if (durationHours > newMax) durationHours = newMax
                                    startExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = durationExpanded, onExpandedChange = { durationExpanded = !durationExpanded }) {
                    OutlinedTextField(
                        value = "$durationHours jam",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Durasi Booking") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = durationExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = durationExpanded, onDismissRequest = { durationExpanded = false }) {
                        durationOptions.forEach { d ->
                            DropdownMenuItem(
                                text = { Text("$d jam") },
                                onClick = {
                                    onClearError()
                                    durationHours = d
                                    durationExpanded = false
                                }
                            )
                        }
                    }
                }

                if (isPastTodayTime) {
                    Text(
                        text = "Jam mulai sudah lewat untuk hari ini. Pilih jam lebih akhir atau tanggal besok.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (isTotalOverflow) {
                    Text(
                        text = "Total harga melebihi batas maksimum transaksi.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Waktu: ${String.format(Locale.US, "%02d:00", startHour)} - ${String.format(Locale.US, "%02d:00", endHour)} ($durationHours jam)",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Estimasi Total: ${TransactionViewModel.formatRupiah(estimatedTotal)}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = isValid, onClick = { onSubmit(bookingDate, startHour, durationHours) }) {
                Text(if (isLoading) "Memproses..." else "Konfirmasi Booking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) { Text("Batal") }
        }
    )
}

@Composable
private fun DateFieldPicker(
    label: String,
    dateValue: String,
    minDateStr: String,
    onDateSelected: (String) -> Unit,
    context: android.content.Context
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = dateValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    val tz = TimeZone.getTimeZone("Asia/Jakarta")
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
                    val minCal = Calendar.getInstance(tz).apply {
                        time = sdf.parse(minDateStr) ?: time
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val currentCal = Calendar.getInstance(tz).apply {
                        time = sdf.parse(dateValue) ?: minCal.time
                        if (before(minCal)) time = minCal.time
                    }
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            onDateSelected(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth))
                        },
                        currentCal.get(Calendar.YEAR),
                        currentCal.get(Calendar.MONTH),
                        currentCal.get(Calendar.DAY_OF_MONTH)
                    ).apply {
                        datePicker.minDate = minCal.timeInMillis
                    }.show()
                }
        )
    }
}

@Composable
private fun CustomerStatusBadge(status: String) {
    val bgColor = when (status) {
        "Pending", "Penuh" -> Color(0xFFD97706)
        "Dikonfirmasi" -> Color(0xFF2563EB)
        "Selesai", "Tersedia" -> Color(0xFF16A34A)
        "Dibatalkan", "Maintenance" -> Color(0xFFDC2626)
        else -> Color.Gray
    }
    Surface(color = bgColor, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = status,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun parseInstrumentDescription(raw: String?): Pair<String?, String?> {
    if (raw.isNullOrBlank()) return null to null
    return if (raw.startsWith("[Jenis: ") && raw.contains("]")) {
        val type = raw.substringAfter("[Jenis: ").substringBefore("]").trim()
        val note = raw.substringAfter("]").trim().ifBlank { null }
        type to note
    } else {
        null to raw
    }
}
