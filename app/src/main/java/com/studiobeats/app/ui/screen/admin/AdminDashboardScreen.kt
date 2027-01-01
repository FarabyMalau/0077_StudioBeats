package com.studiobeats.app.ui.screen.admin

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.studiobeats.app.data.model.*
import com.studiobeats.app.viewmodel.MasterViewModel
import com.studiobeats.app.viewmodel.TransactionViewModel

private const val RENTAL_NOTES_MAX_LENGTH = 500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: MasterViewModel,
    transactionViewModel: TransactionViewModel,
    onNavigateToProfile: () -> Unit = {},
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Kategori", "Alat Musik", "Studio", "Sewa Alat", "Booking")
    var searchQuery by remember { mutableStateOf("") }

    val state = viewModel.uiState
    val txState = transactionViewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDto?>(null) }

    var showInstrumentDialog by remember { mutableStateOf(false) }
    var editingInstrument by remember { mutableStateOf<InstrumentDto?>(null) }

    var showStudioDialog by remember { mutableStateOf(false) }
    var editingStudio by remember { mutableStateOf<StudioDto?>(null) }

    var editingRentalStatus by remember { mutableStateOf<RentalDto?>(null) }
    var editingRentalNotes by remember { mutableStateOf<RentalDto?>(null) }
    var editingBookingStatus by remember { mutableStateOf<BookingDto?>(null) }
    var deleteConfirmTarget by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val anyDialogOpen = showCategoryDialog || showInstrumentDialog || showStudioDialog ||
            editingRentalStatus != null || editingRentalNotes != null || editingBookingStatus != null

    LaunchedEffect(Unit) {
        viewModel.loadAllMasterData()
        transactionViewModel.loadRentals()
        transactionViewModel.loadBookings()
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }
    LaunchedEffect(state.errorMessage, anyDialogOpen) {
        if (!anyDialogOpen) {
            state.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearMessages()
            }
        }
    }
    LaunchedEffect(txState.successMessage) {
        txState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            transactionViewModel.clearMessages()
        }
    }
    LaunchedEffect(txState.errorMessage, anyDialogOpen) {
        if (!anyDialogOpen) {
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
                title = { Text("Admin StudioBeats", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profil"
                        )
                    }
                    TextButton(onClick = { showLogoutDialog = true }) {
                        Text("Logout", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab in 0..2) {
                FloatingActionButton(onClick = {
                    viewModel.clearMessages()
                    when (selectedTab) {
                        0 -> { editingCategory = null; showCategoryDialog = true }
                        1 -> { editingInstrument = null; showInstrumentDialog = true }
                        2 -> { editingStudio = null; showStudioDialog = true }
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Data")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 8.dp) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            searchQuery = ""
                            viewModel.clearMessages()
                            transactionViewModel.clearMessages()
                            when (index) {
                                0 -> viewModel.loadCategories("")
                                1 -> viewModel.loadInstruments("")
                                2 -> viewModel.loadStudios("")
                                3 -> transactionViewModel.loadRentals("")
                                4 -> transactionViewModel.loadBookings("")
                            }
                        },
                        text = { Text(title) }
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { q ->
                    val limited = q.take(100)
                    searchQuery = limited
                    when (selectedTab) {
                        0 -> viewModel.loadCategories(limited)
                        1 -> viewModel.loadInstruments(limited)
                        2 -> viewModel.loadStudios(limited)
                        3 -> transactionViewModel.loadRentals(limited)
                        4 -> transactionViewModel.loadBookings(limited)
                    }
                },
                label = {
                    Text(
                        when (selectedTab) {
                            1 -> "Cari nama alat, jenis, atau kategori..."
                            3 -> "Cari customer, alat, tanggal (YYYY-MM-DD), atau status..."
                            4 -> "Cari customer, studio, tanggal (YYYY-MM-DD), atau status..."
                            else -> "Cari ${tabs[selectedTab]}..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            if (state.isLoading || txState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> {
                        if (state.categories.isEmpty() && !state.isLoading) {
                            item(key = "empty_categories") {
                                EmptyListMessage("Belum ada data kategori.")
                            }
                        } else {
                            items(state.categories, key = { "cat_${it.id}" }) { cat ->
                                MasterItemCard(
                                    title = cat.name,
                                    subtitle = cat.description ?: "Tanpa deskripsi",
                                    onEdit = {
                                        viewModel.clearMessages()
                                        editingCategory = cat
                                        showCategoryDialog = true
                                    },
                                    onDelete = {
                                        deleteConfirmTarget = "kategori '${cat.name}'" to {
                                            viewModel.deleteCategory(cat.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    1 -> {
                        if (state.instruments.isEmpty() && !state.isLoading) {
                            item(key = "empty_instruments") {
                                EmptyListMessage("Belum ada data alat musik.")
                            }
                        } else {
                            items(state.instruments, key = { "inst_${it.id}" }) { inst ->
                                MasterItemCard(
                                    title = inst.name,
                                    subtitle = "Kategori: ${inst.category_name ?: "-"} | ${TransactionViewModel.formatRupiah(inst.price_per_day.toLong())}/hari | Stok: ${inst.stock}",
                                    onEdit = {
                                        viewModel.clearMessages()
                                        editingInstrument = inst
                                        showInstrumentDialog = true
                                    },
                                    onDelete = {
                                        deleteConfirmTarget = "alat '${inst.name}'" to {
                                            viewModel.deleteInstrument(inst.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    2 -> {
                        if (state.studios.isEmpty() && !state.isLoading) {
                            item(key = "empty_studios") {
                                EmptyListMessage("Belum ada data studio musik.")
                            }
                        } else {
                            items(state.studios, key = { "studio_${it.id}" }) { studio ->
                                MasterItemCard(
                                    title = "${studio.name} (${studio.status})",
                                    subtitle = "${TransactionViewModel.formatRupiah(studio.price_per_hour.toLong())}/jam | Fasilitas: ${studio.facilities ?: "-"}",
                                    onEdit = {
                                        viewModel.clearMessages()
                                        editingStudio = studio
                                        showStudioDialog = true
                                    },
                                    onDelete = {
                                        deleteConfirmTarget = "studio '${studio.name}'" to {
                                            viewModel.deleteStudio(studio.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    3 -> {
                        if (txState.rentals.isEmpty() && !txState.isLoading) {
                            item(key = "empty_rentals") {
                                EmptyListMessage("Belum ada transaksi penyewaan alat.")
                            }
                        } else {
                            items(txState.rentals, key = { "rent_${it.id}" }) { rental ->
                                TransactionAdminCard(
                                    title = rental.instrument_name ?: "Alat #${rental.instrument_id}",
                                    status = rental.status,
                                    details = buildList {
                                        add("Penyewa: ${rental.customer_name ?: "User #${rental.user_id}"}")
                                        add("Tanggal Mulai: ${rental.rental_date} | Durasi: ${rental.duration_days} hari")
                                        add("Total: ${TransactionViewModel.formatRupiah(rental.total_price)}")
                                        if (!rental.notes.isNullOrBlank()) {
                                            add("Catatan: ${rental.notes}")
                                        }
                                    },
                                    onEditNotes = {
                                        transactionViewModel.clearMessages()
                                        editingRentalNotes = rental
                                    },
                                    onEditStatus = {
                                        transactionViewModel.clearMessages()
                                        editingRentalStatus = rental
                                    },
                                    onDelete = {
                                        deleteConfirmTarget = "transaksi sewa #${rental.id} (${rental.instrument_name ?: "-"})" to {
                                            transactionViewModel.deleteRental(rental.id) {
                                                viewModel.loadInstruments()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                    4 -> {
                        if (txState.bookings.isEmpty() && !txState.isLoading) {
                            item(key = "empty_bookings") {
                                EmptyListMessage("Belum ada transaksi booking studio.")
                            }
                        } else {
                            items(txState.bookings, key = { "book_${it.id}" }) { booking ->
                                TransactionAdminCard(
                                    title = booking.studio_name ?: "Studio #${booking.studio_id}",
                                    status = booking.status,
                                    details = listOf(
                                        "Pemesan: ${booking.customer_name ?: "User #${booking.user_id}"}",
                                        "Jadwal: ${booking.booking_date} | ${booking.start_time} - ${booking.end_time} (${booking.duration_hours} jam)",
                                        "Total: ${TransactionViewModel.formatRupiah(booking.total_price)}"
                                    ),
                                    onEditNotes = null,
                                    onEditStatus = {
                                        transactionViewModel.clearMessages()
                                        editingBookingStatus = booking
                                    },
                                    onDelete = {
                                        deleteConfirmTarget = "booking #${booking.id} (${booking.studio_name ?: "-"})" to {
                                            transactionViewModel.deleteBooking(booking.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    deleteConfirmTarget?.let { (label, onConfirm) ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Yakin ingin menghapus $label? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                TextButton(onClick = { onConfirm(); deleteConfirmTarget = null }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTarget = null }) { Text("Batal") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Yakin ingin keluar dari dashboard Admin StudioBeats?") },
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

    editingRentalNotes?.let { rental ->
        RentalNotesDialog(
            title = "Catatan Sewa #${rental.id}",
            initialNotes = rental.notes.orEmpty(),
            isSubmitting = txState.isSubmitting,
            serverError = txState.errorMessage,
            onClearError = { transactionViewModel.clearMessages() },
            onDismiss = {
                if (!txState.isSubmitting) {
                    transactionViewModel.clearMessages()
                    editingRentalNotes = null
                }
            },
            onSave = { notes ->
                transactionViewModel.updateRentalNotes(rental.id, notes) {
                    editingRentalNotes = null
                }
            }
        )
    }

    editingRentalStatus?.let { rental ->
        StatusUpdateDialog(
            title = "Ubah Status Sewa #${rental.id}",
            currentStatus = rental.status,
            isSubmitting = txState.isSubmitting,
            serverError = txState.errorMessage,
            onClearError = { transactionViewModel.clearMessages() },
            onDismiss = {
                if (!txState.isSubmitting) {
                    transactionViewModel.clearMessages()
                    editingRentalStatus = null
                }
            },
            onSave = { newStatus ->
                transactionViewModel.updateRentalStatus(rental.id, newStatus) {
                    editingRentalStatus = null
                    viewModel.loadInstruments()
                }
            }
        )
    }

    editingBookingStatus?.let { booking ->
        StatusUpdateDialog(
            title = "Ubah Status Booking #${booking.id}",
            currentStatus = booking.status,
            isSubmitting = txState.isSubmitting,
            serverError = txState.errorMessage,
            onClearError = { transactionViewModel.clearMessages() },
            onDismiss = {
                if (!txState.isSubmitting) {
                    transactionViewModel.clearMessages()
                    editingBookingStatus = null
                }
            },
            onSave = { newStatus ->
                transactionViewModel.updateBookingStatus(booking.id, newStatus) {
                    editingBookingStatus = null
                }
            }
        )
    }

    if (showCategoryDialog) {
        CategoryFormDialog(
            initial = editingCategory,
            existingCategories = state.categories,
            isSubmitting = state.isSubmitting,
            serverError = state.errorMessage,
            onClearError = { viewModel.clearMessages() },
            onDismiss = {
                if (!state.isSubmitting) {
                    viewModel.clearMessages()
                    showCategoryDialog = false
                }
            },
            onSave = { name, desc ->
                viewModel.saveCategory(editingCategory?.id, name, desc) {
                    showCategoryDialog = false
                }
            }
        )
    }

    if (showInstrumentDialog) {
        InstrumentFormDialog(
            initial = editingInstrument,
            categories = state.categories,
            isSubmitting = state.isSubmitting,
            serverError = state.errorMessage,
            onClearError = { viewModel.clearMessages() },
            onDismiss = {
                if (!state.isSubmitting) {
                    viewModel.clearMessages()
                    showInstrumentDialog = false
                }
            },
            onSave = { req ->
                viewModel.saveInstrument(editingInstrument?.id, req) {
                    showInstrumentDialog = false
                }
            }
        )
    }

    if (showStudioDialog) {
        StudioFormDialog(
            initial = editingStudio,
            isSubmitting = state.isSubmitting,
            serverError = state.errorMessage,
            onClearError = { viewModel.clearMessages() },
            onDismiss = {
                if (!state.isSubmitting) {
                    viewModel.clearMessages()
                    showStudioDialog = false
                }
            },
            onSave = { req ->
                viewModel.saveStudio(editingStudio?.id, req) {
                    showStudioDialog = false
                }
            }
        )
    }
}

@Composable
private fun EmptyListMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TransactionAdminCard(
    title: String,
    status: String,
    details: List<String>,
    onEditNotes: (() -> Unit)?,
    onEditStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val canEditStatus = TransactionViewModel.allowedNextStatuses(status).isNotEmpty()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AdminStatusBadge(status = status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            details.forEach { line ->
                Text(line, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onEditNotes != null) {
                    TextButton(onClick = onEditNotes) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Catatan")
                    }
                }
                if (canEditStatus) {
                    TextButton(onClick = onEditStatus) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ubah Status")
                    }
                } else {
                    Text(
                        text = "Status terkunci",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                TextButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun RentalNotesDialog(
    title: String,
    initialNotes: String,
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit
) {
    var notes by remember { mutableStateOf(initialNotes) }
    val tooLong = notes.length > RENTAL_NOTES_MAX_LENGTH

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        onClearError()
                        if (it.length <= RENTAL_NOTES_MAX_LENGTH) {
                            notes = it
                        }
                    },
                    label = { Text("Catatan Penyewaan (Opsional)") },
                    minLines = 3,
                    maxLines = 5,
                    isError = tooLong,
                    supportingText = {
                        Text(
                            if (tooLong) "Maksimal $RENTAL_NOTES_MAX_LENGTH karakter."
                            else "${notes.length}/$RENTAL_NOTES_MAX_LENGTH"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !tooLong && !isSubmitting,
                onClick = { onSave(notes.trim().ifBlank { null }) }
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}

@Composable
private fun AdminStatusBadge(status: String) {
    val bgColor = when (status) {
        "Pending" -> Color(0xFFD97706)
        "Dikonfirmasi" -> Color(0xFF2563EB)
        "Selesai" -> Color(0xFF16A34A)
        "Dibatalkan" -> Color(0xFFDC2626)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusUpdateDialog(
    title: String,
    currentStatus: String,
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val nextOptions = remember(currentStatus) {
        TransactionViewModel.allowedNextStatuses(currentStatus)
    }
    var selectedStatus by remember(currentStatus) {
        mutableStateOf(nextOptions.firstOrNull() ?: currentStatus)
    }
    var expanded by remember { mutableStateOf(false) }
    var showConfirmFinal by remember { mutableStateOf(false) }
    val isFinalStatus = selectedStatus == "Selesai" || selectedStatus == "Dibatalkan"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status saat ini: $currentStatus", style = MaterialTheme.typography.bodySmall)
                if (nextOptions.isEmpty()) {
                    Text(
                        "Transaksi sudah berstatus akhir dan tidak dapat diubah lagi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { if (!isSubmitting) expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedStatus,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status Berikutnya") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            nextOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        onClearError()
                                        selectedStatus = opt
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    if (isFinalStatus) {
                        Text(
                            text = "Perhatian: status \"$selectedStatus\" bersifat akhir dan akan terkunci permanen.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = nextOptions.isNotEmpty() && selectedStatus != currentStatus && !isSubmitting,
                onClick = {
                    if (isFinalStatus) showConfirmFinal = true else onSave(selectedStatus)
                }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan Status") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )

    if (showConfirmFinal) {
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) showConfirmFinal = false },
            title = { Text("Konfirmasi Status Akhir") },
            text = {
                Text("Ubah status transaksi menjadi \"$selectedStatus\"? Setelah disimpan, status tidak dapat diubah lagi.")
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        showConfirmFinal = false
                        onSave(selectedStatus)
                    },
                    colors = if (selectedStatus == "Dibatalkan") {
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    } else {
                        ButtonDefaults.buttonColors()
                    }
                ) { Text("Ya, Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmFinal = false }, enabled = !isSubmitting) { Text("Kembali") }
            }
        )
    }
}

@Composable
private fun MasterItemCard(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    initial: CategoryDto?,
    existingCategories: List<CategoryDto>,
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    val presetEntries = MasterViewModel.CATEGORY_SPECS.entries.toList()
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var nameTouched by remember { mutableStateOf(initial != null) }

    val cleanName = name.trim()
    val alreadyExists = cleanName.isNotEmpty() && existingCategories.any {
        it.name.trim().equals(cleanName, ignoreCase = true) && it.id != initial?.id
    }
    val nameError = when {
        cleanName.isEmpty() -> "Nama kategori wajib diisi."
        cleanName.length > MasterViewModel.MAX_NAME_LENGTH -> "Maksimal ${MasterViewModel.MAX_NAME_LENGTH} karakter."
        alreadyExists -> "Kategori \"$cleanName\" sudah terdaftar."
        else -> null
    }
    val shownNameError = if (nameTouched) nameError else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori" else "Edit Kategori") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        onClearError()
                        if (it.length <= MasterViewModel.MAX_NAME_LENGTH) {
                            name = it
                            nameTouched = true
                        }
                    },
                    label = { Text("Nama Kategori (Contoh: Amplifier)") },
                    isError = shownNameError != null,
                    supportingText = {
                        Text(shownNameError ?: "${name.length}/${MasterViewModel.MAX_NAME_LENGTH}")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Saran cepat (opsional):",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presetEntries) { (catName, spec) ->
                        SuggestionChip(
                            onClick = {
                                onClearError()
                                name = catName.take(MasterViewModel.MAX_NAME_LENGTH)
                                description = spec.description
                                nameTouched = true
                            },
                            label = { Text(catName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        onClearError()
                        description = it
                    },
                    label = { Text("Deskripsi Kategori (Opsional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = nameError == null && !isSubmitting,
                onClick = { onSave(cleanName, description.trim().ifBlank { null }) }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstrumentFormDialog(
    initial: InstrumentDto?,
    categories: List<CategoryDto>,
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (InstrumentRequest) -> Unit
) {
    var selectedCatId by remember {
        mutableIntStateOf(initial?.category_id ?: (categories.firstOrNull()?.id ?: 0))
    }
    val selectedCategory = categories.find { it.id == selectedCatId }
    val selectedCatName = selectedCategory?.name ?: "Belum ada kategori"

    val availableSubTypes = remember(selectedCatName) {
        MasterViewModel.CATEGORY_SPECS[selectedCatName]?.subTypes.orEmpty()
    }

    val initialParsedSubType = remember(initial) {
        val raw = initial?.description ?: ""
        if (raw.startsWith("[Jenis: ") && raw.contains("]")) {
            raw.substringAfter("[Jenis: ").substringBefore("]")
        } else ""
    }
    val initialCleanNote = remember(initial) {
        val raw = initial?.description ?: ""
        if (raw.startsWith("[Jenis: ") && raw.contains("]")) {
            raw.substringAfter("]").trim()
        } else raw
    }

    var selectedSubType by remember(selectedCatName) {
        val valid = availableSubTypes.find { it.typeName == initialParsedSubType }?.typeName
            ?: availableSubTypes.firstOrNull()?.typeName
            ?: ""
        mutableStateOf(valid)
    }

    val recommendedBrands = remember(selectedCatName, selectedSubType) {
        availableSubTypes.find { it.typeName == selectedSubType }?.recommendedBrands.orEmpty()
    }

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var price by remember { mutableStateOf(initial?.price_per_day?.toString() ?: "") }
    var stock by remember { mutableStateOf(initial?.stock?.toString() ?: "1") }
    var extraNote by remember { mutableStateOf(initialCleanNote) }

    var nameTouched by remember { mutableStateOf(initial != null) }
    var priceTouched by remember { mutableStateOf(initial != null) }
    var stockTouched by remember { mutableStateOf(initial != null) }

    var catExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    val priceLong = price.toLongOrNull()
    val stockLong = stock.toLongOrNull()

    val nameError = when {
        name.isBlank() -> "Nama / merek alat wajib diisi."
        name.trim().length > MasterViewModel.MAX_NAME_LENGTH ->
            "Maksimal ${MasterViewModel.MAX_NAME_LENGTH} karakter."
        else -> null
    }
    val priceError = when {
        price.isBlank() -> "Tarif sewa wajib diisi."
        priceLong == null || priceLong > Int.MAX_VALUE.toLong() -> "Nominal melebihi batas maksimum."
        priceLong <= 0L -> "Tarif harus lebih besar dari Rp 0."
        else -> null
    }
    val stockError = when {
        stock.isBlank() -> "Stok unit wajib diisi (minimal 0)."
        stockLong == null || stockLong > Int.MAX_VALUE.toLong() -> "Jumlah stok melebihi batas maksimum."
        stockLong < 0L -> "Stok tidak boleh negatif."
        else -> null
    }

    val shownNameError = if (nameTouched) nameError else null
    val shownPriceError = if (priceTouched) priceError else null
    val shownStockError = if (stockTouched) stockError else null
    val isFormValid = categories.isNotEmpty() && nameError == null && priceError == null && stockError == null && !isSubmitting

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Alat Musik" else "Edit Alat Musik") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (categories.isEmpty()) {
                    Text(
                        text = "Tambahkan minimal 1 kategori terlebih dahulu sebelum menambah alat musik.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { if (!isSubmitting) catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("1. Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    onClearError()
                                    selectedCatId = cat.id
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }

                if (availableSubTypes.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { if (!isSubmitting) typeExpanded = !typeExpanded }) {
                        OutlinedTextField(
                            value = selectedSubType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("2. Jenis Alat (Sesuai Kategori)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            availableSubTypes.forEach { sub ->
                                DropdownMenuItem(
                                    text = { Text(sub.typeName) },
                                    onClick = {
                                        onClearError()
                                        selectedSubType = sub.typeName
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (recommendedBrands.isNotEmpty()) {
                    Text(
                        text = "Pilih cepat merek sesuai jenis:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(recommendedBrands) { brand ->
                            SuggestionChip(
                                onClick = {
                                    onClearError()
                                    name = brand.take(MasterViewModel.MAX_NAME_LENGTH)
                                    nameTouched = true
                                },
                                label = { Text(brand, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        onClearError()
                        if (it.length <= MasterViewModel.MAX_NAME_LENGTH) {
                            name = it
                            nameTouched = true
                        }
                    },
                    label = { Text("3. Nama / Merek Alat") },
                    isError = shownNameError != null,
                    supportingText = {
                        Text(shownNameError ?: "${name.length}/${MasterViewModel.MAX_NAME_LENGTH}")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { input ->
                        onClearError()
                        price = input.filter { it.isDigit() }.take(10)
                        priceTouched = true
                    },
                    label = { Text("Tarif / Hari (Rp - Angka saja)") },
                    isError = shownPriceError != null,
                    supportingText = shownPriceError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { input ->
                        onClearError()
                        stock = input.filter { it.isDigit() }.take(10)
                        stockTouched = true
                    },
                    label = { Text("Stok Unit (Angka saja)") },
                    isError = shownStockError != null,
                    supportingText = shownStockError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = extraNote,
                    onValueChange = {
                        onClearError()
                        extraNote = it
                    },
                    label = { Text("Kelengkapan / Kondisi (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isFormValid,
                onClick = {
                    val combinedDesc = buildString {
                        if (selectedSubType.isNotBlank()) append("[Jenis: $selectedSubType] ")
                        append(extraNote.trim())
                    }.trim().ifBlank { null }

                    onSave(
                        InstrumentRequest(
                            category_id = selectedCatId,
                            name = name.trim(),
                            price_per_day = (priceLong ?: 0L).toInt(),
                            stock = (stockLong ?: 0L).toInt(),
                            description = combinedDesc
                        )
                    )
                }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioFormDialog(
    initial: StudioDto?,
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (StudioRequest) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var price by remember { mutableStateOf(initial?.price_per_hour?.toString() ?: "") }
    var facilities by remember { mutableStateOf(initial?.facilities ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "Tersedia") }

    var nameTouched by remember { mutableStateOf(initial != null) }
    var priceTouched by remember { mutableStateOf(initial != null) }

    var expanded by remember { mutableStateOf(false) }
    val statusOptions = listOf("Tersedia", "Penuh", "Maintenance")

    val priceLong = price.toLongOrNull()
    val nameError = when {
        name.isBlank() -> "Nama studio wajib diisi."
        name.trim().length > MasterViewModel.MAX_NAME_LENGTH ->
            "Maksimal ${MasterViewModel.MAX_NAME_LENGTH} karakter."
        else -> null
    }
    val priceError = when {
        price.isBlank() -> "Tarif studio wajib diisi."
        priceLong == null || priceLong > Int.MAX_VALUE.toLong() -> "Nominal melebihi batas maksimum."
        priceLong <= 0L -> "Tarif harus lebih besar dari Rp 0."
        else -> null
    }

    val shownNameError = if (nameTouched) nameError else null
    val shownPriceError = if (priceTouched) priceError else null
    val isFormValid = nameError == null && priceError == null && !isSubmitting

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Studio Musik" else "Edit Studio Musik") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        onClearError()
                        if (it.length <= MasterViewModel.MAX_NAME_LENGTH) {
                            name = it
                            nameTouched = true
                        }
                    },
                    label = { Text("Nama Studio") },
                    isError = shownNameError != null,
                    supportingText = {
                        Text(shownNameError ?: "${name.length}/${MasterViewModel.MAX_NAME_LENGTH}")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { input ->
                        onClearError()
                        price = input.filter { it.isDigit() }.take(10)
                        priceTouched = true
                    },
                    label = { Text("Tarif / Jam (Rp - Angka saja)") },
                    isError = shownPriceError != null,
                    supportingText = shownPriceError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = facilities,
                    onValueChange = {
                        onClearError()
                        facilities = it
                    },
                    label = { Text("Fasilitas Ruangan") },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (!isSubmitting) expanded = !expanded }) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        statusOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    onClearError()
                                    status = opt
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                serverError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isFormValid,
                onClick = {
                    onSave(
                        StudioRequest(
                            name = name.trim(),
                            price_per_hour = (priceLong ?: 0L).toInt(),
                            facilities = facilities.trim().ifBlank { null },
                            status = status
                        )
                    )
                }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}
