package com.studiobeats.app.ui.screen.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studiobeats.app.data.model.InstrumentDto
import com.studiobeats.app.data.model.StudioDto
import com.studiobeats.app.viewmodel.MasterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerMainScreen(
    viewModel: MasterViewModel,
    userName: String,
    userEmail: String,
    onLogout: () -> Unit
) {
    var selectedNav by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var selectedInstrument by remember { mutableStateOf<InstrumentDto?>(null) }
    var selectedStudio by remember { mutableStateOf<StudioDto?>(null) }

    val state = viewModel.uiState

    val filteredInstruments = remember(state.instruments, selectedCategoryId) {
        if (selectedCategoryId == null) state.instruments
        else state.instruments.filter { it.category_id == selectedCategoryId }
    }

    LaunchedEffect(Unit) {
        viewModel.loadAllMasterData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (selectedNav) {
                            0 -> "Katalog Alat Musik"
                            1 -> "Daftar Studio Musik"
                            else -> "Profil Pengguna"
                        },
                        fontWeight = FontWeight.Bold
                    )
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
                    label = { Text("Alat Musik") }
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
                    onClick = { selectedNav = 2 },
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
            if (selectedNav == 0 || selectedNav == 1) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        searchQuery = q
                        if (selectedNav == 0) viewModel.loadInstruments(q) else viewModel.loadStudios(q)
                    },
                    label = {
                        Text(
                            if (selectedNav == 0) "Cari nama alat, jenis (gitar, drum), atau kategori..."
                            else "Cari nama studio atau fasilitas..."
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
                    items(state.categories) { cat ->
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

            if (state.isLoading) {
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
                            items(filteredInstruments) { inst ->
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
                                                text = "Rp ${inst.price_per_day} / hari",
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
                            items(state.studios) { studio ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedStudio = studio }
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(studio.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                            Badge { Text(studio.status) }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Fasilitas: ${studio.facilities ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Rp ${studio.price_per_hour} / jam", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> Column(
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
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    }

    selectedInstrument?.let { inst ->
        val (parsedType, cleanNote) = parseInstrumentDescription(inst.description)
        AlertDialog(
            onDismissRequest = { selectedInstrument = null },
            title = { Text(inst.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kategori: ${inst.category_name ?: "-"}")
                    if (parsedType != null) {
                        Text("Jenis Perangkat: $parsedType")
                    }
                    Text("Tarif Sewa: Rp ${inst.price_per_day} / hari")
                    Text("Ketersediaan Stok: ${inst.stock} unit")
                    Text("Spesifikasi: ${cleanNote ?: "Tidak ada keterangan tambahan."}")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedInstrument = null }) { Text("Tutup") }
            }
        )
    }

    selectedStudio?.let { studio ->
        AlertDialog(
            onDismissRequest = { selectedStudio = null },
            title = { Text(studio.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status Ruangan: ${studio.status}")
                    Text("Tarif Sewa: Rp ${studio.price_per_hour} / jam")
                    Text("Fasilitas: ${studio.facilities ?: "-"}")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedStudio = null }) { Text("Tutup") }
            }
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