package com.example.portfobalance.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.portfobalance.ui.screens.AssetsScreen
import com.example.portfobalance.ui.screens.HelpProfileScreen
import com.example.portfobalance.ui.screens.InvestorDashboardScreen
import com.example.portfobalance.ui.screens.LoginScreen
import com.example.portfobalance.ui.screens.RebalancingScreen
import com.example.portfobalance.ui.screens.RegisterScreen
import com.example.portfobalance.ui.screens.ReportFilesScreen
import com.example.portfobalance.ui.screens.ReportsScreen
import com.example.portfobalance.ui.screens.TransactionsScreen
import com.example.portfobalance.ui.screens.WalletsScreen
import com.example.portfobalance.ui.screens.WatchlistScreen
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
        composable(Screen.Splash.route) {
            DashboardMenuScreen(title = "Splash Screen")
        }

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
            InvestorDashboardScreen(
                onNavigateWallets = { navController.navigate(Screen.Wallets.route) },
                onNavigateTransactions = { navController.navigate(Screen.Transactions.route) },
                onNavigateMasterAssets = { navController.navigate(Screen.MasterAssets.route) },
                onNavigateRebalancing = { navController.navigate(Screen.Rebalancing.route) },
                onNavigateWatchlist = { navController.navigate(Screen.Watchlist.route) },
                onNavigateReports = { navController.navigate(Screen.Reports.route) },
                onNavigateHelpProfile = { navController.navigate(Screen.HelpProfile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.InvestorDashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            DashboardMenuScreen(
                title = "Dashboard Administrator",
                menuActions = listOf(
                    "Kelola Master Aset" to { navController.navigate(Screen.MasterAssets.route) },
                    "Kelola Kategori Aset" to { navController.navigate(Screen.AssetCategories.route) },
                    "Bantuan & Profil" to { navController.navigate(Screen.HelpProfile.route) }
                ),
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

        composable(Screen.Transactions.route) {
            TransactionsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MasterAssets.route) {
            AssetsScreen(
                isAdmin = authViewModel.getSavedRole() == "ADMIN",
                initialTab = 0,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AssetCategories.route) {
            AssetsScreen(
                isAdmin = authViewModel.getSavedRole() == "ADMIN",
                initialTab = 1,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Rebalancing.route) {
            RebalancingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Watchlist.route) {
            WatchlistScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Reports.route) {
            ReportsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToReportFiles = { navController.navigate(Screen.ReportFiles.route) }
            )
        }
        composable(Screen.ReportFiles.route) {
            ReportFilesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.HelpProfile.route) {
            HelpProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogoutSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun DashboardMenuScreen(
    title: String,
    menuActions: List<Pair<String, () -> Unit>> = emptyList(),
    onLogout: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(20.dp))

        menuActions.forEach { (label, action) ->
            Button(
                onClick = action,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = label)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (onLogout != null) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Keluar (Logout)")
            }
        }
    }
}
