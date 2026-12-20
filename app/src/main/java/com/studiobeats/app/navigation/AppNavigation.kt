package com.studiobeats.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.studiobeats.app.data.local.SessionManager
import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.remote.RetrofitClient
import com.studiobeats.app.data.repository.AuthRepository
import com.studiobeats.app.data.repository.MasterRepository
import com.studiobeats.app.data.repository.TransactionRepository
import com.studiobeats.app.ui.screen.admin.AdminDashboardScreen
import com.studiobeats.app.ui.screen.auth.LoginScreen
import com.studiobeats.app.ui.screen.auth.RegisterScreen
import com.studiobeats.app.ui.screen.customer.CustomerMainScreen
import com.studiobeats.app.viewmodel.*

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val navController = rememberNavController()
    val tokenManager = remember { TokenManager(appContext) }
    val rootSnackbarHostState = remember { SnackbarHostState() }

    // Wajib dipanggil sebelum RetrofitClient.apiService diakses
    remember(tokenManager) {
        RetrofitClient.init(tokenManager)
    }

    val authRepository = remember { AuthRepository(RetrofitClient.apiService, tokenManager) }
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository))

    val masterRepository = remember { MasterRepository(RetrofitClient.apiService, tokenManager) }
    val masterViewModel: MasterViewModel = viewModel(factory = MasterViewModelFactory(masterRepository))

    val transactionRepository = remember { TransactionRepository(RetrofitClient.apiService, tokenManager) }
    val transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(transactionRepository)
    )

    val savedRole by tokenManager.userRole.collectAsState(initial = "LOADING")
    val savedName by tokenManager.userName.collectAsState(initial = "Customer")
    val savedEmail by tokenManager.userEmail.collectAsState(initial = "")

    // Redirect otomatis ke Login jika Refresh Token kedaluwarsa/ditolak
    LaunchedEffect(Unit) {
        SessionManager.sessionExpiredEvent.collect { reason ->
            transactionViewModel.clearAll()
            val currentRoute = navController.currentDestination?.route
            if (currentRoute != "login" && currentRoute != "register") {
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
                rootSnackbarHostState.showSnackbar(reason)
            }
        }
    }

    if (savedRole == "LOADING") {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = when (savedRole) {
        "admin" -> "admin_home"
        "customer" -> "customer_home"
        else -> "login"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = startDestination) {
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { role ->
                        val target = if (role == "admin") "admin_home" else "customer_home"
                        navController.navigate(target) {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }
            composable("register") {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { navController.popBackStack() },
                    onNavigateBackToLogin = { navController.popBackStack() }
                )
            }
            composable("admin_home") {
                AdminDashboardScreen(
                    viewModel = masterViewModel,
                    transactionViewModel = transactionViewModel,
                    onLogout = {
                        transactionViewModel.clearAll()
                        authViewModel.logout {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable("customer_home") {
                CustomerMainScreen(
                    viewModel = masterViewModel,
                    transactionViewModel = transactionViewModel,
                    userName = savedName ?: "Customer",
                    userEmail = savedEmail ?: "",
                    onLogout = {
                        transactionViewModel.clearAll()
                        authViewModel.logout {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }

        SnackbarHost(
            hostState = rootSnackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
