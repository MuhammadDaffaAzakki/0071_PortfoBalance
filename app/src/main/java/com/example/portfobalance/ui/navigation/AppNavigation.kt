package com.example.portfobalance.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.portfobalance.ui.screens.LoginScreen
import com.example.portfobalance.ui.screens.RegisterScreen
import com.example.portfobalance.ui.screens.WalletsScreen
import com.example.portfobalance.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState = authViewModel.uiState

    val initialDestination = if (authViewModel.isLoggedIn()) {
        if (authViewModel.getSavedRole() == "ADMIN") {
            Screen.AdminDashboard.route
        } else {
            Screen.InvestorDashboard.route
        }
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination
    ) {
        composable(Screen.Splash.route) { PlaceholderScreen("Splash Screen") }
        composable(Screen.Login.route) {
            LaunchedEffect(uiState.isLoginSuccess) {
                if (uiState.isLoginSuccess) {
                    val destination = if (uiState.userRole == "ADMIN") {
                        Screen.AdminDashboard.route
                    } else {
                        Screen.InvestorDashboard.route
                    }
                    authViewModel.resetFlags()
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                isLoading = uiState.isLoading,
                serverError = uiState.errorMessage,
                onClearServerError = { authViewModel.clearError() },
                onNavigateToRegister = {
                    authViewModel.resetFlags()
                    navController.navigate(Screen.Register.route)
                },
                onLoginSubmit = { email, password ->
                    authViewModel.login(email, password)
                }
            )
        }
        composable(Screen.Register.route) {
            LaunchedEffect(uiState.isRegisterSuccess) {
                if (uiState.isRegisterSuccess) {
                    authViewModel.resetFlags()
                    navController.popBackStack()
                }
            }

            RegisterScreen(
                isLoading = uiState.isLoading,
                serverError = uiState.errorMessage,
                onClearServerError = { authViewModel.clearError() },
                onNavigateBackToLogin = {
                    authViewModel.resetFlags()
                    navController.popBackStack()
                },
                onRegisterSubmit = { fullName, email, password ->
                    authViewModel.register(fullName, email, password)
                }
            )
        }
        composable(Screen.InvestorDashboard.route) {
            PlaceholderScreen(
                title = "Dashboard Investor",
                primaryActionLabel = "Kelola Dompet Sekuritas",
                onPrimaryAction = {
                    navController.navigate(Screen.Wallets.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.InvestorDashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.AdminDashboard.route) {
            PlaceholderScreen(
                title = "Dashboard Admin (Login Berhasil)",
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.AdminDashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Wallets.route) {
            WalletsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Transactions.route) { PlaceholderScreen("Transaksi Investasi") }
        composable(Screen.Rebalancing.route) { PlaceholderScreen("Target Alokasi & Rebalancing") }
        composable(Screen.Watchlist.route) { PlaceholderScreen("Watchlist") }
        composable(Screen.Reports.route) { PlaceholderScreen("Ekspor Laporan") }
        composable(Screen.ReportFiles.route) { PlaceholderScreen("File Laporan Lokal") }
        composable(Screen.MasterAssets.route) { PlaceholderScreen("Kelola Master Aset") }
        composable(Screen.AssetCategories.route) { PlaceholderScreen("Kelola Kategori Aset") }
        composable(Screen.HelpProfile.route) { PlaceholderScreen("Bantuan & Profil") }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title)
        if (primaryActionLabel != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onPrimaryAction,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = primaryActionLabel)
            }
        }
        if (onLogout != null) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Keluar (Logout)")
            }
        }
    }
}