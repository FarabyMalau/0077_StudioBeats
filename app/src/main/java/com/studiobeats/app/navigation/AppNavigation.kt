
package com.studiobeats.app.navigation

import androidx.activity.compose.BackHandler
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
import com.studiobeats.app.data.local.ProfilePhotoStorage
import com.studiobeats.app.data.local.SessionManager
import com.studiobeats.app.data.local.TokenManager
import com.studiobeats.app.data.remote.RetrofitClient
import com.studiobeats.app.data.repository.AuthRepository
import com.studiobeats.app.data.repository.MasterRepository
import com.studiobeats.app.data.repository.ProfileRepository
import com.studiobeats.app.data.repository.TransactionRepository
import com.studiobeats.app.ui.screen.admin.AdminDashboardScreen
import com.studiobeats.app.ui.screen.auth.LoginScreen
import com.studiobeats.app.ui.screen.auth.RegisterScreen
import com.studiobeats.app.ui.screen.customer.CustomerMainScreen
import com.studiobeats.app.ui.screen.profile.ProfileScreen
import com.studiobeats.app.viewmodel.*

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val navController = rememberNavController()

    val tokenManager = remember { TokenManager(appContext) }
    val photoStorage = remember { ProfilePhotoStorage(appContext) }
    val rootSnackbarHostState = remember { SnackbarHostState() }

    remember(tokenManager) {
        RetrofitClient.init(tokenManager)
    }

    val authRepository = remember {
        AuthRepository(RetrofitClient.apiService, tokenManager)
    }
    val authViewModel: AuthViewModel =
        viewModel(factory = AuthViewModelFactory(authRepository))

    val masterRepository = remember {
        MasterRepository(RetrofitClient.apiService)
    }
    val masterViewModel: MasterViewModel =
        viewModel(factory = MasterViewModelFactory(masterRepository))

    val transactionRepository = remember {
        TransactionRepository(RetrofitClient.apiService)
    }
    val transactionViewModel: TransactionViewModel =
        viewModel(
            factory = TransactionViewModelFactory(transactionRepository)
        )

    val profileRepository = remember {
        ProfileRepository(RetrofitClient.apiService, tokenManager)
    }
    val profileViewModel: ProfileViewModel =
        viewModel(
            factory = ProfileViewModelFactory(
                profileRepository,
                tokenManager,
                photoStorage
            )
        )

    val savedRole by tokenManager.userRole.collectAsState(initial = "LOADING")
    val savedName by tokenManager.userName.collectAsState(initial = "Customer")
    val savedEmail by tokenManager.userEmail.collectAsState(initial = "")

    val normalizedRole = savedRole?.trim()?.lowercase()

    val authorizedHome = when (normalizedRole) {
        "admin" -> "admin_home"
        "customer" -> "customer_home"
        else -> null
    }

    val navigateToLogin: () -> Unit = {
        navController.navigate("login") {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToAuthorizedHome: () -> Unit = {
        val destination = authorizedHome ?: "login"

        navController.navigate(destination) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(Unit) {
        SessionManager.sessionExpiredEvent.collect { reason ->
            authViewModel.clearSessionUiState()
            masterViewModel.clearAll()
            transactionViewModel.clearAll()
            profileViewModel.clearAll()

            val currentRoute = navController.currentDestination?.route

            if (currentRoute != "login" && currentRoute != "register") {
                navigateToLogin()
            }

            rootSnackbarHostState.showSnackbar(reason)
        }
    }

    if (savedRole == "LOADING") {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = authorizedHome ?: "login"

    val performLogout: () -> Unit = {
        masterViewModel.clearAll()
        transactionViewModel.clearAll()
        profileViewModel.clearAll()

        authViewModel.logout {
            navigateToLogin()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { role ->
                        authViewModel.consumeLoggedInRole()

                        val destination = when (role.trim().lowercase()) {
                            "admin" -> "admin_home"
                            "customer" -> "customer_home"
                            else -> null
                        }

                        if (destination != null) {
                            navController.navigate(destination) {
                                popUpTo("login") {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        } else {
                            navigateToLogin()
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { successMsg ->
                        navController.popBackStack()
                        rootSnackbarHostState.showSnackbar(successMsg)
                    },
                    onNavigateBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // ADMIN ROUTE
            composable("admin_home") {
                if (normalizedRole == "admin") {
                    AdminDashboardScreen(
                        viewModel = masterViewModel,
                        transactionViewModel = transactionViewModel,
                        onNavigateToProfile = {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        },
                        onLogout = performLogout
                    )
                } else {
                    LaunchedEffect(normalizedRole) {
                        navigateToAuthorizedHome()
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            // CUSTOMER ROUTE
            composable("customer_home") {
                if (normalizedRole == "customer") {
                    CustomerMainScreen(
                        viewModel = masterViewModel,
                        transactionViewModel = transactionViewModel,
                        userName = savedName ?: "Customer",
                        userEmail = savedEmail ?: "",
                        onNavigateToProfile = {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        },
                        onLogout = performLogout
                    )
                } else {
                    LaunchedEffect(normalizedRole) {
                        navigateToAuthorizedHome()
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            // PROFILE ROUTE
            composable("profile") {
                if (normalizedRole == "admin" ||
                    normalizedRole == "customer"
                ) {
                    val navigateBackFromProfile: () -> Unit = {
                        val homeRoute = authorizedHome

                        if (homeRoute != null) {
                            val popped = navController.popBackStack(
                                homeRoute,
                                inclusive = false
                            )

                            if (!popped) {
                                navController.navigate(homeRoute) {
                                    popUpTo("profile") {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            navigateToLogin()
                        }
                    }

                    BackHandler {
                        navigateBackFromProfile()
                    }

                    ProfileScreen(
                        viewModel = profileViewModel,
                        fallbackName = savedName ?: "Pengguna",
                        fallbackEmail = savedEmail ?: "",
                        onNavigateBack = navigateBackFromProfile,
                        onLogout = performLogout
                    )
                } else {
                    LaunchedEffect(normalizedRole) {
                        navigateToLogin()
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        SnackbarHost(
            hostState = rootSnackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
