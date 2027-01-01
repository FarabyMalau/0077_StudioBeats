package com.studiobeats.app.ui.screen.profile

import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.studiobeats.app.data.model.RecentBookingDto
import com.studiobeats.app.data.model.RecentRentalDto
import com.studiobeats.app.viewmodel.ProfileViewModel
import com.studiobeats.app.viewmodel.TransactionViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    fallbackName: String,
    fallbackEmail: String,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val state = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showRemovePhotoDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.savePhotoFromGallery(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // Tahan error Snackbar saat dialog edit/password terbuka agar error tampil di dalam dialog
    LaunchedEffect(state.errorMessage, state.successMessage, showEditDialog, showPasswordDialog) {
        val msg = state.successMessage
            ?: if (!showEditDialog && !showPasswordDialog) state.errorMessage else null
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val user = state.profileData?.user
    val displayName = user?.name ?: fallbackName
    val displayEmail = user?.email ?: fallbackEmail
    val displayRole = user?.role ?: "customer"
    val isAdmin = state.profileData?.scope == "admin" || displayRole == "admin"
    val summary = state.profileData?.summary
    val initialLetter = displayName.trim().firstOrNull()?.uppercase(Locale.getDefault()) ?: "U"
    val photoFile = state.photoFile

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadProfile() },
                        enabled = !state.isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isLoading && state.profileData == null) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // --- Header & Foto Profil Lokal ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoFile != null && photoFile.exists()) {
                            val photoVersion = photoFile.lastModified()
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(photoFile)
                                    .memoryCacheKey("${photoFile.absolutePath}_$photoVersion")
                                    .diskCachePolicy(CachePolicy.DISABLED)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Foto Profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = initialLetter,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (state.isSavingPhoto) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !state.isSavingPhoto
                        ) {
                            Text("Pilih Foto Profil")
                        }
                        if (photoFile != null) {
                            TextButton(
                                onClick = { showRemovePhotoDialog = true },
                                enabled = !state.isSavingPhoto,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Hapus")
                            }
                        }
                    }

                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = displayEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(if (isAdmin) "Admin" else "Customer") }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.clearMessages()
                                showEditDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            enabled = state.profileData != null
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Ubah Profil")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.clearMessages()
                                showPasswordDialog = true
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Password")
                        }
                    }
                }
            }

            // --- Ringkasan Data & Transaksi ---
            Text(
                text = if (isAdmin) "Ringkasan Operasional" else "Ringkasan Transaksi Saya",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (summary == null) {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (state.isLoading) "Memuat ringkasan..." else "Ringkasan belum tersedia.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!state.isLoading) {
                            TextButton(onClick = { viewModel.loadProfile() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            } else {
                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard("Customer", "${summary.totalCustomers}", Modifier.weight(1f))
                        StatCard("Alat Musik", "${summary.totalInstruments}", Modifier.weight(1f))
                        StatCard("Studio", "${summary.totalStudios}", Modifier.weight(1f))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard("Total Sewa", "${summary.totalRentals}", Modifier.weight(1f))
                    StatCard("Sewa Aktif", "${summary.activeRentals}", Modifier.weight(1f))
                    StatCard("Selesai", "${summary.completedRentals}", Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard("Total Booking", "${summary.totalBookings}", Modifier.weight(1f))
                    StatCard("Booking Aktif", "${summary.activeBookings}", Modifier.weight(1f))
                    StatCard("Selesai", "${summary.completedBookings}", Modifier.weight(1f))
                }

                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAdmin) "Total Pendapatan Selesai" else "Total Transaksi Selesai",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = TransactionViewModel.formatRupiah(summary.totalCompletedAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // --- Riwayat Terbaru (Hasil Query Relasi JOIN) ---
            val recentRentals = state.profileData?.recentRentals.orEmpty()
            val recentBookings = state.profileData?.recentBookings.orEmpty()

            Text(
                text = "Sewa Alat Terbaru",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (recentRentals.isEmpty()) {
                Text(
                    text = "Belum ada riwayat penyewaan alat musik.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                recentRentals.forEach { item ->
                    RecentRentalItemCard(item = item, showCustomer = isAdmin)
                }
            }

            Text(
                text = "Booking Studio Terbaru",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (recentBookings.isEmpty()) {
                Text(
                    text = "Belum ada riwayat booking studio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                recentBookings.forEach { item ->
                    RecentBookingItemCard(item = item, showCustomer = isAdmin)
                }
            }

            Spacer(Modifier.height(4.dp))

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Keluar (Logout)")
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = displayName,
            initialEmail = displayEmail,
            isSubmitting = state.isSubmitting,
            serverError = state.errorMessage,
            onClearError = { viewModel.clearMessages() },
            onDismiss = {
                if (!state.isSubmitting) {
                    viewModel.clearMessages()
                    showEditDialog = false
                }
            },
            onSubmit = { name, email ->
                viewModel.updateProfile(name, email) { showEditDialog = false }
            }
        )
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            isSubmitting = state.isSubmitting,
            serverError = state.errorMessage,
            onClearError = { viewModel.clearMessages() },
            onDismiss = {
                if (!state.isSubmitting) {
                    viewModel.clearMessages()
                    showPasswordDialog = false
                }
            },
            onSubmit = { oldPass, newPass, confirmPass ->
                viewModel.changePassword(oldPass, newPass, confirmPass) {
                    showPasswordDialog = false
                }
            }
        )
    }

    if (showRemovePhotoDialog) {
        AlertDialog(
            onDismissRequest = { showRemovePhotoDialog = false },
            title = { Text("Hapus Foto Profil?") },
            text = { Text("Salinan foto profil akan dihapus dari penyimpanan lokal perangkat ini.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemovePhotoDialog = false
                        viewModel.removePhoto()
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemovePhotoDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun?") },
            text = { Text("Anda harus login kembali untuk mengakses StudioBeats.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentRentalItemCard(item: RecentRentalDto, showCustomer: Boolean) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.instrument_name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.status,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val meta = buildString {
                if (showCustomer && !item.customer_name.isNullOrBlank()) {
                    append("${item.customer_name} • ")
                }
                if (!item.category_name.isNullOrBlank()) {
                    append("${item.category_name} • ")
                }
                append("${item.rental_date} (${item.duration_days} hari)")
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = TransactionViewModel.formatRupiah(item.total_price),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun RecentBookingItemCard(item: RecentBookingDto, showCustomer: Boolean) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.studio_name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.status,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val meta = buildString {
                if (showCustomer && !item.customer_name.isNullOrBlank()) {
                    append("${item.customer_name} • ")
                }
                append("${item.booking_date} • ${item.start_time} - ${item.end_time}")
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = TransactionViewModel.formatRupiah(item.total_price),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var nameTouched by remember { mutableStateOf(true) }
    var emailTouched by remember { mutableStateOf(true) }

    val nameError = when {
        name.isBlank() -> "Nama lengkap wajib diisi."
        name.trim().length < 2 -> "Nama minimal 2 karakter."
        name.trim().length > 100 -> "Nama maksimal 100 karakter."
        else -> null
    }
    val emailError = when {
        email.isBlank() -> "Email wajib diisi."
        email.trim().length > 100 -> "Email maksimal 100 karakter."
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid."
        else -> null
    }
    val shownNameError = if (nameTouched) nameError else null
    val shownEmailError = if (emailTouched) emailError else null
    val isValid = nameError == null && emailError == null && !isSubmitting

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Ubah Profil") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 100) {
                            name = it
                            nameTouched = true
                            onClearError()
                        }
                    },
                    label = { Text("Nama Lengkap") },
                    isError = shownNameError != null,
                    supportingText = { Text(shownNameError ?: "${name.length}/100") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        if (it.length <= 100) {
                            email = it
                            emailTouched = true
                            onClearError()
                        }
                    },
                    label = { Text("Email") },
                    isError = shownEmailError != null,
                    supportingText = shownEmailError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!serverError.isNullOrBlank()) {
                    Text(
                        text = serverError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, email) },
                enabled = isValid
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun ChangePasswordDialog(
    isSubmitting: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var showCurrentPass by remember { mutableStateOf(false) }
    var showNewPass by remember { mutableStateOf(false) }
    var showConfirmPass by remember { mutableStateOf(false) }

    var currentTouched by remember { mutableStateOf(false) }
    var newTouched by remember { mutableStateOf(false) }
    var confirmTouched by remember { mutableStateOf(false) }

    val currentErr = if (currentPassword.isBlank()) "Password lama wajib diisi." else null
    val newErr = when {
        newPassword.isBlank() -> "Password baru wajib diisi."
        newPassword.length < 6 -> "Password baru minimal 6 karakter."
        newPassword == currentPassword -> "Password baru tidak boleh sama dengan password lama."
        else -> null
    }
    val confirmErr = when {
        confirmPassword.isBlank() -> "Konfirmasi password wajib diisi."
        confirmPassword != newPassword -> "Konfirmasi password tidak cocok."
        else -> null
    }

    val shownCurrentErr = if (currentTouched) currentErr else null
    val shownNewErr = if (newTouched) newErr else null
    val shownConfirmErr = if (confirmTouched) confirmErr else null
    val isValid = currentErr == null && newErr == null && confirmErr == null && !isSubmitting

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Ubah Password") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        currentTouched = true
                        onClearError()
                    },
                    label = { Text("Password Lama") },
                    isError = shownCurrentErr != null,
                    supportingText = shownCurrentErr?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    visualTransformation = if (showCurrentPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showCurrentPass = !showCurrentPass }) {
                            Icon(
                                imageVector = if (showCurrentPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showCurrentPass) "Sembunyikan password" else "Tampilkan password"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        newTouched = true
                        onClearError()
                    },
                    label = { Text("Password Baru (min. 6 karakter)") },
                    isError = shownNewErr != null,
                    supportingText = shownNewErr?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showNewPass = !showNewPass }) {
                            Icon(
                                imageVector = if (showNewPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showNewPass) "Sembunyikan password" else "Tampilkan password"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        confirmTouched = true
                        onClearError()
                    },
                    label = { Text("Konfirmasi Password Baru") },
                    isError = shownConfirmErr != null,
                    supportingText = shownConfirmErr?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    visualTransformation = if (showConfirmPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showConfirmPass = !showConfirmPass }) {
                            Icon(
                                imageVector = if (showConfirmPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showConfirmPass) "Sembunyikan password" else "Tampilkan password"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!serverError.isNullOrBlank()) {
                    Text(
                        text = serverError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(currentPassword, newPassword, confirmPassword) },
                enabled = isValid
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal")
            }
        }
    )
}
