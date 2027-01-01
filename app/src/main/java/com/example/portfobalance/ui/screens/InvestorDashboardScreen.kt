package com.example.portfobalance.ui.screens

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
                title = {
                    Column {
                        Text(
                            text = "Dashboard Investor",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "PortfoBalance • Pengelola Multi-Aset",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { loadDashboardData() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Segarkan")
                    }
                    IconButton(onClick = onNavigateHelpProfile) {
                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "Bantuan & Profil")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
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

            // Hero Card "Ringkasan Portofolio" dengan Gradien Hijau Zamrud
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF0B5D47), Color(0xFF14906C))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Text(
                                    text = "Ringkasan Portofolio",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Total Nilai Portofolio",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        val totalVal = if ((summary?.totalPortfolioIdr ?: 0.0) > 0.0) summary!!.totalPortfolioIdr else summary?.totalPortfolioValueIdr ?: 0.0
                        Text(
                            text = currencyFormat.format(totalVal),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Pill Kas & Aset
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "Kas: ${currencyFormat.format(summary?.totalCashIdr ?: 0.0)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "Aset: ${currencyFormat.format(summary?.totalAssetsIdr ?: 0.0)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Strip Kurs USD → IDR
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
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

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Kurs: 1 USD = ${currencyFormat.format(rateVal)} ($formattedDate)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (summary?.exchangeRate?.isFallback == true) {
                                        Text(
                                            text = "kurs terakhir (offline/fallback)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFFD1D1)
                                        )
                                    }
                                }

                                if (summary?.exchangeRate?.isFallback == true || errorMessage != null) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable { loadDashboardData() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Coba Lagi",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stats Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dompet: $walletCount",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "Watchlist: $watchlistCount",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )

                            val nonTahanCount = summary?.allocations?.count { it.action.uppercase() != "TAHAN" } ?: 0
                            val statusRebal = if (nonTahanCount > 0) "$nonTahanCount Kategori Aksi" else "Sesuai Toleransi"

                            Surface(
                                color = Color.White,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = statusRebal,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0B5D47),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = Color(0xFFFDECEA),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFF7A1A1A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Catatan: Gagal memuat data live ($errorMessage)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF7A1A1A),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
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

            // White Menu Cards
            DashboardMenuCard(
                title = "Kelola Dompet Sekuritas",
                subtitle = "Atur saldo & akun sekuritas",
                icon = Icons.Default.AccountBalanceWallet,
                iconBg = Color(0xFFE2F3ED),
                iconColor = Color(0xFF0F7659),
                onClick = onNavigateWallets
            )

            DashboardMenuCard(
                title = "Transaksi & Kepemilikan Aset",
                subtitle = "Catat beli, jual, & dividen",
                icon = Icons.Default.SwapHoriz,
                iconBg = Color(0xFFE2F3ED),
                iconColor = Color(0xFF0F7659),
                onClick = onNavigateTransactions
            )

            DashboardMenuCard(
                title = "Katalog Instrumen Aset",
                subtitle = "Saham, ETF, Reksadana, Kas",
                icon = Icons.Default.FormatListBulleted,
                iconBg = Color(0xFFE2F3ED),
                iconColor = Color(0xFF0F7659),
                onClick = onNavigateMasterAssets
            )

            DashboardMenuCard(
                title = "Target Alokasi & Rebalancing",
                subtitle = "Atur target & hitung gap alokasi",
                icon = Icons.Default.PieChart,
                iconBg = Color(0xFFE2F3ED),
                iconColor = Color(0xFF0F7659),
                onClick = onNavigateRebalancing
            )

            DashboardMenuCard(
                title = "Watchlist Aset",
                subtitle = "Pantau aset & target harga beli",
                icon = Icons.Default.Bookmark,
                iconBg = Color(0xFFFEF5DC),
                iconColor = Color(0xFFC99300),
                onClick = onNavigateWatchlist
            )

            DashboardMenuCard(
                title = "Laporan & File Lokal",
                subtitle = "Ekspor & baca laporan .csv / .txt",
                icon = Icons.Default.Description,
                iconBg = Color(0xFFE2F3ED),
                iconColor = Color(0xFF0F7659),
                onClick = onNavigateReports
            )

            DashboardMenuCard(
                title = "Bantuan & Profil",
                subtitle = "Panduan & pengaturan akun",
                icon = Icons.Default.Person,
                iconBg = Color(0xFFE2F3ED),
                iconColor = Color(0xFF0F7659),
                onClick = onNavigateHelpProfile
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keluar (Logout)",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DashboardMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color = Color(0xFFE2F3ED),
    iconColor: Color = Color(0xFF0F7659),
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE3ECE8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5D7069)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF9EAEA8),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardMenuScreen(
    title: String,
    menuActions: List<Pair<String, () -> Unit>>,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "PortfoBalance • Pengelola Multi-Aset",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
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

            // Admin Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF0B5D47), Color(0xFF14906C))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Panel Kontrol Administrator",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kelola instrumen master aset & kategori global sistem",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Menu Administrasi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            menuActions.forEach { (name, onClick) ->
                val (subtitle, icon) = when (name) {
                    "Kelola Master Aset" -> "Pengaturan instrumen aset global" to Icons.Default.FormatListBulleted
                    "Kelola Kategori Aset" -> "Pengaturan klasifikasi kategori aset" to Icons.Default.PieChart
                    else -> "Panduan & pengaturan akun" to Icons.Default.Person
                }

                DashboardMenuCard(
                    title = name,
                    subtitle = subtitle,
                    icon = icon,
                    iconBg = Color(0xFFE2F3ED),
                    iconColor = Color(0xFF0F7659),
                    onClick = onClick
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keluar (Logout)",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
