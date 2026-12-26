package com.example.portfobalance.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.portfobalance.data.model.RebalancingSummaryDto
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.RebalancingRepository
import com.example.portfobalance.data.repository.WalletRepository
import com.example.portfobalance.data.repository.WatchlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestorDashboardScreen(
    onNavigateWallets: () -> Unit,
    onNavigateTransactions: () -> Unit,
    onNavigateMasterAssets: () -> Unit,
    onNavigateRebalancing: () -> Unit,
    onNavigateWatchlist: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateHelpProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val rebalancingRepo = remember { RebalancingRepository(RetrofitClient.getApiService(application)) }
    val walletRepo = remember { WalletRepository(RetrofitClient.getApiService(application)) }
    val watchlistRepo = remember { WatchlistRepository(RetrofitClient.getApiService(application)) }
    val scope = rememberCoroutineScope()

    var summary by remember { mutableStateOf<RebalancingSummaryDto?>(null) }
    var walletCount by remember { mutableStateOf(0) }
    var watchlistCount by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    val loadDashboardData: () -> Unit = {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val sumResult = withContext(Dispatchers.IO) { rebalancingRepo.getRebalancingSummary() }
                val walResult = withContext(Dispatchers.IO) { walletRepo.getWallets() }
                val watchResult = withContext(Dispatchers.IO) { watchlistRepo.getWatchlists() }

                if (sumResult.isSuccess) summary = sumResult.getOrNull()
                if (walResult.isSuccess) walletCount = walResult.getOrNull()?.size ?: 0
                if (watchResult.isSuccess) watchlistCount = watchResult.getOrNull()?.size ?: 0

                if (sumResult.isFailure && walResult.isFailure) {
                    errorMessage = sumResult.exceptionOrNull()?.message ?: "Gagal memuat ringkasan real-time."
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Terjadi kesalahan."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadDashboardData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Dashboard Investor — PortfoBalance") },
                actions = {
                    IconButton(onClick = { loadDashboardData() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Segarkan")
                    }
                    IconButton(onClick = onNavigateHelpProfile) {
                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "Bantuan & Profil")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Real-time Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ringkasan Portofolio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(4.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Total Nilai Portofolio",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = currencyFormat.format(if ((summary?.totalPortfolioIdr ?: 0.0) > 0.0) summary!!.totalPortfolioIdr else summary?.totalPortfolioValueIdr ?: 0.0),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kas: ${currencyFormat.format(summary?.totalCashIdr ?: 0.0)} • Aset: ${currencyFormat.format(summary?.totalAssetsIdr ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val rateVal = summary?.exchangeRate?.rate ?: 15500.0
                        val rawDate = summary?.exchangeRate?.date ?: "-"
                        val formattedDate = try {
                            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.US)
                            val d = parser.parse(rawDate.take(10))
                            if (d != null) formatter.format(d) else rawDate
                        } catch (_: Exception) {
                            rawDate
                        }

                        Column {
                            Text(
                                text = "Kurs: 1 USD = ${currencyFormat.format(rateVal)} ($formattedDate)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (summary?.exchangeRate?.isFallback == true) {
                                Text(
                                    text = "kurs terakhir (offline/fallback)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (summary?.exchangeRate?.isFallback == true || errorMessage != null) {
                            TextButton(onClick = loadDashboardData) {
                                Text("Coba Lagi", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Dompet: $walletCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(text = "Watchlist: $watchlistCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        
                        val nonTahanCount = summary?.allocations?.count { it.action.uppercase() != "TAHAN" } ?: 0
                        val statusRebal = if (nonTahanCount > 0) "$nonTahanCount Kategori Aksi" else "Sesuai Toleransi"
                        Text(text = statusRebal, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Catatan: Gagal memuat data live ($errorMessage)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Menu Utama",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Button(onClick = onNavigateWallets, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Kelola Dompet Sekuritas")
            }
            Button(onClick = onNavigateTransactions, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Transaksi & Kepemilikan Aset")
            }
            Button(onClick = onNavigateMasterAssets, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Katalog Instrumen Aset")
            }
            Button(onClick = onNavigateRebalancing, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Target Alokasi & Rebalancing")
            }
            Button(onClick = onNavigateWatchlist, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Watchlist Aset")
            }
            Button(onClick = onNavigateReports, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Laporan & File Lokal")
            }
            Button(onClick = onNavigateHelpProfile, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Bantuan & Profil")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Keluar (Logout)")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
