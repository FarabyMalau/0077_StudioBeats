package com.studiobeats.app.ui.screen.auth

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.studiobeats.app.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: suspend (String) -> Unit,
    onNavigateBackToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var nameTouched by remember { mutableStateOf(false) }
    var emailTouched by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }

    val state = viewModel.uiState

    val nameError = when {
        name.isBlank() -> "Nama lengkap wajib diisi."
        name.trim().length < AuthViewModel.MIN_NAME_LENGTH ->
            "Nama minimal ${AuthViewModel.MIN_NAME_LENGTH} karakter."
        name.trim().length > AuthViewModel.MAX_NAME_LENGTH ->
            "Nama maksimal ${AuthViewModel.MAX_NAME_LENGTH} karakter."
        else -> null
    }
    val emailError = when {
        email.isBlank() -> "Email wajib diisi."
        email.trim().length > AuthViewModel.MAX_EMAIL_LENGTH ->
            "Email maksimal ${AuthViewModel.MAX_EMAIL_LENGTH} karakter."
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid."
        else -> null
    }
    val passwordError = when {
        password.isBlank() -> "Password wajib diisi."
        password.length < AuthViewModel.MIN_PASSWORD_LENGTH ->
            "Password minimal ${AuthViewModel.MIN_PASSWORD_LENGTH} karakter."
        password.toByteArray(Charsets.UTF_8).size > AuthViewModel.MAX_PASSWORD_BYTES ->
            "Password maksimal ${AuthViewModel.MAX_PASSWORD_BYTES} byte."
        else -> null
    }

    val shownNameError = if (nameTouched) nameError else null
    val shownEmailError = if (emailTouched) emailError else null
    val shownPasswordError = if (passwordTouched) passwordError else null

    LaunchedEffect(state.successMessage) {
        val msg = state.successMessage
        if (msg != null) {
            viewModel.clearMessages()
            onRegisterSuccess(msg)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Daftar Akun Baru",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                if (it.length <= AuthViewModel.MAX_NAME_LENGTH) {
                    name = it
                    nameTouched = true
                    viewModel.clearMessages()
                }
            },
            label = { Text("Nama Lengkap") },
            isError = shownNameError != null,
            supportingText = { Text(shownNameError ?: "${name.length}/${AuthViewModel.MAX_NAME_LENGTH}") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                if (it.length <= AuthViewModel.MAX_EMAIL_LENGTH) {
                    email = it
                    emailTouched = true
                    viewModel.clearMessages()
                }
            },
            label = { Text("Email") },
            isError = shownEmailError != null,
            supportingText = shownEmailError?.let { msg -> { Text(msg) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordTouched = true
                viewModel.clearMessages()
            },
            label = { Text("Password (min. ${AuthViewModel.MIN_PASSWORD_LENGTH} karakter)") },
            isError = shownPasswordError != null,
            supportingText = shownPasswordError?.let { msg -> { Text(msg) } },
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.Default.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Sembunyikan password"
                        } else {
                            "Tampilkan password"
                        }
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                nameTouched = true
                emailTouched = true
                passwordTouched = true
                if (nameError == null && emailError == null && passwordError == null) {
                    viewModel.register(name.trim(), email.trim(), password)
                }
            },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Daftar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            enabled = !state.isLoading,
            onClick = {
                viewModel.clearMessages()
                onNavigateBackToLogin()
            }
        ) {
            Text("Sudah punya akun? Login")
        }
    }
}
