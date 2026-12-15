package com.studiobeats.app.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.studiobeats.app.data.model.*
import com.studiobeats.app.viewmodel.MasterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: MasterViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Kategori", "Alat Musik", "Studio")
    var searchQuery by remember { mutableStateOf("") }
    val state = viewModel.uiState

    // Dialog states
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDto?>(null) }

    var showInstrumentDialog by remember { mutableStateOf(false) }
    var editingInstrument by remember { mutableStateOf<InstrumentDto?>(null) }

    var showStudioDialog by remember { mutableStateOf(false) }
    var editingStudio by remember { mutableStateOf<StudioDto?>(null) }

    var deleteConfirmTarget by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadAllMasterData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin StudioBeats", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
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
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            searchQuery = ""
                            viewModel.clearMessages()
                            when (index) {
                                0 -> viewModel.loadCategories()
                                1 -> viewModel.loadInstruments()
                                2 -> viewModel.loadStudios()
                            }
                        },
                        text = { Text(title) }
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { q ->
                    searchQuery = q
                    when (selectedTab) {
                        0 -> viewModel.loadCategories(q)
                        1 -> viewModel.loadInstruments(q)
                        2 -> viewModel.loadStudios(q)
                    }
                },
                label = { Text("Cari ${tabs[selectedTab]}...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            state.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> items(state.categories) { cat ->
                        MasterItemCard(
                            title = cat.name,
                            subtitle = cat.description ?: "Tanpa deskripsi",
                            onEdit = { editingCategory = cat; showCategoryDialog = true },
                            onDelete = {
                                deleteConfirmTarget = "kategori '${cat.name}'" to {
                                    viewModel.deleteCategory(cat.id)
                                }
                            }
                        )
                    }
                    1 -> items(state.instruments) { inst ->
                        MasterItemCard(
                            title = inst.name,
                            subtitle = "Kategori: ${inst.category_name ?: "-"} | Rp ${inst.price_per_day}/hari | Stok: ${inst.stock}",
                            onEdit = { editingInstrument = inst; showInstrumentDialog = true },
                            onDelete = {
                                deleteConfirmTarget = "alat '${inst.name}'" to {
                                    viewModel.deleteInstrument(inst.id)
                                }
                            }
                        )
                    }
                    2 -> items(state.studios) { studio ->
                        MasterItemCard(
                            title = "${studio.name} (${studio.status})",
                            subtitle = "Rp ${studio.price_per_hour}/jam | Fasilitas: ${studio.facilities ?: "-"}",
                            onEdit = { editingStudio = studio; showStudioDialog = true },
                            onDelete = {
                                deleteConfirmTarget = "studio '${studio.name}'" to {
                                    viewModel.deleteStudio(studio.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog Konfirmasi Hapus
    deleteConfirmTarget?.let { (label, onConfirm) ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Yakin ingin menghapus $label?") },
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

    // Form Dialog Kategori
    if (showCategoryDialog) {
        CategoryFormDialog(
            initial = editingCategory,
            onDismiss = { showCategoryDialog = false },
            onSave = { name, desc ->
                viewModel.saveCategory(editingCategory?.id, name, desc)
                showCategoryDialog = false
            }
        )
    }

    // Form Dialog Alat Musik
    if (showInstrumentDialog) {
        InstrumentFormDialog(
            initial = editingInstrument,
            categories = state.categories,
            onDismiss = { showInstrumentDialog = false },
            onSave = { req ->
                viewModel.saveInstrument(editingInstrument?.id, req)
                showInstrumentDialog = false
            }
        )
    }

    // Form Dialog Studio
    if (showStudioDialog) {
        StudioFormDialog(
            initial = editingStudio,
            onDismiss = { showStudioDialog = false },
            onSave = { req ->
                viewModel.saveStudio(editingStudio?.id, req)
                showStudioDialog = false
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
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori" else "Edit Kategori") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kategori") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, description.ifBlank { null }) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstrumentFormDialog(
    initial: InstrumentDto?,
    categories: List<CategoryDto>,
    onDismiss: () -> Unit,
    onSave: (InstrumentRequest) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var selectedCatId by remember { mutableIntStateOf(initial?.category_id ?: (categories.firstOrNull()?.id ?: 1)) }
    var expanded by remember { mutableStateOf(false) }
    var price by remember { mutableStateOf(initial?.price_per_day?.toString() ?: "") }
    var stock by remember { mutableStateOf(initial?.stock?.toString() ?: "1") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    val selectedCatName = categories.find { it.id == selectedCatId }?.name ?: "Pilih Kategori"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Alat Musik" else "Edit Alat Musik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = { selectedCatId = cat.id; expanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Alat Musik") })
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Tarif / Hari (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Stok Unit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi / Kondisi") })
            }
        },
        confirmButton = {
            Button(
                enabled = categories.isNotEmpty(),
                onClick = {
                    onSave(
                        InstrumentRequest(
                            category_id = selectedCatId,
                            name = name,
                            price_per_day = price.toIntOrNull() ?: 0,
                            stock = stock.toIntOrNull() ?: 1,
                            description = description.ifBlank { null }
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioFormDialog(
    initial: StudioDto?,
    onDismiss: () -> Unit,
    onSave: (StudioRequest) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var price by remember { mutableStateOf(initial?.price_per_hour?.toString() ?: "") }
    var facilities by remember { mutableStateOf(initial?.facilities ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "Tersedia") }
    var expanded by remember { mutableStateOf(false) }
    val statusOptions = listOf("Tersedia", "Penuh", "Maintenance")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Studio Musik" else "Edit Studio Musik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Studio") })
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Tarif / Jam (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(value = facilities, onValueChange = { facilities = it }, label = { Text("Fasilitas Ruangan") })
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        statusOptions.forEach { opt ->
                            DropdownMenuItem(text = { Text(opt) }, onClick = { status = opt; expanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    StudioRequest(
                        name = name,
                        price_per_hour = price.toIntOrNull() ?: 0,
                        facilities = facilities.ifBlank { null },
                        status = status
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}