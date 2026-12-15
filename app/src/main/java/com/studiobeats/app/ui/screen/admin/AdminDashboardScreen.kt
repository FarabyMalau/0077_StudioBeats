package com.studiobeats.app.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
                label = {
                    Text(
                        if (selectedTab == 1) "Cari nama alat, jenis, atau kategori..."
                        else "Cari ${tabs[selectedTab]}..."
                    )
                },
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
                    style = MaterialTheme.typography.bodySmall,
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

    if (showCategoryDialog) {
        CategoryFormDialog(
            initial = editingCategory,
            existingCategories = state.categories,
            onDismiss = { showCategoryDialog = false },
            onSave = { name, desc ->
                viewModel.saveCategory(editingCategory?.id, name, desc)
                showCategoryDialog = false
            }
        )
    }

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryFormDialog(
    initial: CategoryDto?,
    existingCategories: List<CategoryDto>,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    val specEntries = MasterViewModel.CATEGORY_SPECS.entries.toList()
    val defaultEntry = specEntries.firstOrNull { (catName, _) ->
        initial?.name == catName || existingCategories.none { it.name == catName }
    } ?: specEntries.first()

    var selectedName by remember { mutableStateOf(initial?.name ?: defaultEntry.key) }
    var description by remember { mutableStateOf(initial?.description ?: defaultEntry.value.description) }
    var expanded by remember { mutableStateOf(false) }

    val alreadyExists = existingCategories.any { it.name == selectedName && it.id != initial?.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori Standar" else "Edit Kategori") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Kategori (6 Standar)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        specEntries.forEach { (catName, spec) ->
                            val isUsed = existingCategories.any { it.name == catName && it.id != initial?.id }
                            DropdownMenuItem(
                                text = { Text(if (isUsed) "$catName (Sudah ada)" else catName) },
                                onClick = {
                                    selectedName = catName
                                    description = spec.description
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Cakupan / Deskripsi") },
                    minLines = 3
                )
                if (alreadyExists) {
                    Text(
                        text = "Kategori ini sudah terdaftar di daftar.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !alreadyExists,
                onClick = { onSave(selectedName, description.trim().ifBlank { null }) }
            ) { Text("Simpan") }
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

    var catExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    val priceInt = price.toIntOrNull() ?: 0
    val stockInt = stock.toIntOrNull() ?: -1
    val isFormValid = categories.isNotEmpty() && name.isNotBlank() && priceInt > 0 && stockInt >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Alat / Perangkat" else "Edit Alat / Perangkat") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Pilih Kategori
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("1. Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = { selectedCatId = cat.id; catExpanded = false }
                            )
                        }
                    }
                }

                // 2. Pilih Jenis Perangkat sesuai Kategori
                if (availableSubTypes.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
                        OutlinedTextField(
                            value = selectedSubType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("2. Jenis Perangkat (Sesuai Kategori)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            availableSubTypes.forEach { sub ->
                                DropdownMenuItem(
                                    text = { Text(sub.typeName) },
                                    onClick = { selectedSubType = sub.typeName; typeExpanded = false }
                                )
                            }
                        }
                    }
                }

                // 3. Rekomendasi Merek sesuai Jenis Perangkat
                if (recommendedBrands.isNotEmpty()) {
                    Text(
                        text = "Pilih cepat merek sesuai jenis:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(recommendedBrands) { brand ->
                            SuggestionChip(
                                onClick = { name = brand },
                                label = { Text(brand, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("3. Nama / Merek Alat") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { input -> price = input.filter { it.isDigit() } },
                    label = { Text("Tarif / Hari (Rp - Angka saja)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { input -> stock = input.filter { it.isDigit() } },
                    label = { Text("Stok Unit (Angka saja)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = extraNote,
                    onValueChange = { extraNote = it },
                    label = { Text("Kelengkapan / Kondisi (Opsional)") }
                )

                if (price.isNotEmpty() && priceInt <= 0) {
                    Text(
                        text = "Tarif harus lebih besar dari Rp 0.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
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
                            price_per_day = priceInt,
                            stock = stockInt,
                            description = combinedDesc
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

    val priceInt = price.toIntOrNull() ?: 0
    val isFormValid = name.isNotBlank() && priceInt > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Studio Musik" else "Edit Studio Musik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Studio") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { input -> price = input.filter { it.isDigit() } },
                    label = { Text("Tarif / Jam (Rp - Angka saja)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = facilities,
                    onValueChange = { facilities = it },
                    label = { Text("Fasilitas Ruangan") }
                )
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
                if (price.isNotEmpty() && priceInt <= 0) {
                    Text(
                        text = "Tarif harus lebih besar dari Rp 0.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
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
                            price_per_hour = priceInt,
                            facilities = facilities.trim().ifBlank { null },
                            status = status
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}