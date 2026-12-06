package com.example.portfobalance.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.portfobalance.data.model.WalletDto
import com.example.portfobalance.viewmodel.WalletViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletsScreen(
    onNavigateBack: (() -> Unit)? = null,
    walletViewModel: WalletViewModel = viewModel()
) {
    val uiState = walletViewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    // State kontrol dialog CRUD
    var showFormDialog by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletDto?>(null) }
    var detailWallet by remember { mutableStateOf<WalletDto?>(null) }
    var deletingWallet by remember { mutableStateOf<WalletDto?>(null) }

    // Tampilkan pesan sukses atau galat melalui Snackbar
    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            walletViewModel.clearMessages()
        }
        uiState.errorMessage?.let { err ->
            if (uiState.wallets.isNotEmpty()) {
                snackbarHostState.showSnackbar(err)
                walletViewModel.clearMessages()
            }
        }
    }

    val totalIdr = uiState.wallets.filter { it.currency == "IDR" }.sumOf { it.balance }
    val totalUsd = uiState.wallets.filter { it.currency == "USD" }.sumOf { it.balance }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dompet Sekuritas", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { walletViewModel.loadWallets() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingWallet = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Dompet")
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Kartu Ringkasan Total Saldo Kas Dompet
            WalletSummaryCard(totalIdr = totalIdr, totalUsd = totalUsd, walletCount = uiState.wallets.size)

            Spacer(modifier = Modifier.height(12.dp))

            // Kolom Pencarian (Search - REQ-22)
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { walletViewModel.onSearchQueryChange(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari nama dompet atau platform...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { walletViewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus Pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Mata Uang (Semua, IDR, USD)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = uiState.selectedCurrency == null,
                    onClick = { walletViewModel.onCurrencyFilterChange(null) },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = uiState.selectedCurrency == "IDR",
                    onClick = { walletViewModel.onCurrencyFilterChange("IDR") },
                    label = { Text("IDR") }
                )
                FilterChip(
                    selected = uiState.selectedCurrency == "USD",
                    onClick = { walletViewModel.onCurrencyFilterChange("USD") },
                    label = { Text("USD") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Kondisi Layar: Loading, Error, Kosong, atau Daftar Data (REQ-23)
            when {
                uiState.isLoading && uiState.wallets.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Memuat daftar dompet...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                uiState.errorMessage != null && uiState.wallets.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { walletViewModel.loadWallets() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                uiState.wallets.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (uiState.searchQuery.isNotBlank() || uiState.selectedCurrency != null) {
                                    "Tidak ada dompet yang sesuai filter."
                                } else {
                                    "Belum ada dompet sekuritas.\nTekan tombol + untuk menambahkan."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.wallets, key = { it.walletId }) { wallet ->
                            WalletItemCard(
                                wallet = wallet,
                                onClickDetail = { detailWallet = wallet },
                                onClickEdit = {
                                    editingWallet = wallet
                                    showFormDialog = true
                                },
                                onClickDelete = { deletingWallet = wallet }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Detail Dompet (REQ-19)
    detailWallet?.let { wallet ->
        WalletDetailDialog(
            wallet = wallet,
            onDismiss = { detailWallet = null },
            onEdit = {
                detailWallet = null
                editingWallet = wallet
                showFormDialog = true
            },
            onDelete = {
                detailWallet = null
                deletingWallet = wallet
            }
        )
    }

    // Dialog Form Tambah / Ubah Dompet (REQ-16, REQ-17, REQ-20)
    if (showFormDialog) {
        WalletFormDialog(
            existingWallet = editingWallet,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFormDialog = false },
            onSubmit = { name, platform, currency, balance, notes ->
                if (editingWallet == null) {
                    walletViewModel.createWallet(
                        walletName = name,
                        platformName = platform,
                        currency = currency,
                        balance = balance,
                        notes = notes,
                        onSuccess = { showFormDialog = false }
                    )
                } else {
                    walletViewModel.updateWallet(
                        walletId = editingWallet!!.walletId,
                        walletName = name,
                        platformName = platform,
                        currency = currency,
                        balance = balance,
                        notes = notes,
                        onSuccess = { showFormDialog = false }
                    )
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Dompet (REQ-21)
    deletingWallet?.let { wallet ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isSubmitting) deletingWallet = null },
            title = { Text("Hapus Dompet Sekuritas?") },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus \"${wallet.walletName}\" (${wallet.platformName})? " +
                            "Dompet yang masih memiliki riwayat transaksi tidak dapat dihapus."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        walletViewModel.deleteWallet(wallet.walletId) {
                            deletingWallet = null
                        }
                    },
                    enabled = !uiState.isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(if (uiState.isSubmitting) "Menghapus..." else "Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingWallet = null },
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun WalletSummaryCard(
    totalIdr: Double,
    totalUsd: Double,
    walletCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Saldo Kas Tersedia",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "$walletCount Dompet",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatCurrency(totalIdr, "IDR"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            if (totalUsd > 0.0) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatCurrency(totalUsd, "USD"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun WalletItemCard(
    wallet: WalletDto,
    onClickDetail: () -> Unit,
    onClickEdit: () -> Unit,
    onClickDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickDetail() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = wallet.walletName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = wallet.currency,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = wallet.platformName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatCurrency(wallet.balance, wallet.currency),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!wallet.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = wallet.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onClickEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Ubah Dompet",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onClickDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus Dompet",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletDetailDialog(
    wallet: WalletDto,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(wallet.walletName, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow(label = "Platform Sekuritas", value = wallet.platformName)
                DetailRow(label = "Mata Uang", value = wallet.currency)
                DetailRow(label = "Saldo Kas", value = formatCurrency(wallet.balance, wallet.currency))
                DetailRow(
                    label = "Catatan",
                    value = wallet.notes?.takeIf { it.isNotBlank() } ?: "-"
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Koreksi saldo manual dapat dilakukan melalui tombol Ubah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onEdit) {
                Text("Ubah")
            }
        },
        dismissButton = {
            Row {
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Tutup")
                }
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun WalletFormDialog(
    existingWallet: WalletDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (name: String, platform: String, currency: String, balance: Double, notes: String?) -> Unit
) {
    var walletName by remember { mutableStateOf(existingWallet?.walletName ?: "") }
    var platformName by remember { mutableStateOf(existingWallet?.platformName ?: "") }
    var currency by remember { mutableStateOf(existingWallet?.currency ?: "IDR") }
    var balanceText by remember {
        mutableStateOf(
            existingWallet?.balance?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: "0"
        )
    }
    var notes by remember { mutableStateOf(existingWallet?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = if (existingWallet == null) "Tambah Dompet Sekuritas" else "Ubah Dompet Sekuritas",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = walletName,
                    onValueChange = {
                        walletName = it
                        validationError = null
                    },
                    label = { Text("Nama Dompet *") },
                    placeholder = { Text("Contoh: Dompet ETF Utama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = platformName,
                    onValueChange = {
                        platformName = it
                        validationError = null
                    },
                    label = { Text("Platform Sekuritas *") },
                    placeholder = { Text("Contoh: Ajaib, Bibit, Stockbit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text(
                        text = "Mata Uang *",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = currency == "IDR",
                            onClick = { currency = "IDR" },
                            label = { Text("IDR (Rupiah)") }
                        )
                        FilterChip(
                            selected = currency == "USD",
                            onClick = { currency = "USD" },
                            label = { Text("USD (Dolar AS)") }
                        )
                    }
                }

                OutlinedTextField(
                    value = balanceText,
                    onValueChange = {
                        balanceText = it
                        validationError = null
                    },
                    label = {
                        Text(if (existingWallet == null) "Saldo Kas Awal *" else "Saldo Kas *")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan (Opsional)") },
                    placeholder = { Text("Contoh: Dana rutin DCA tanggal 25") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                validationError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = walletName.trim()
                    val trimmedPlatform = platformName.trim()
                    val parsedBalance = balanceText.trim().replace(",", ".").toDoubleOrNull()

                    when {
                        trimmedName.isEmpty() -> {
                            validationError = "Nama dompet wajib diisi."
                        }
                        trimmedName.length > 100 -> {
                            validationError = "Nama dompet maksimal 100 karakter."
                        }
                        trimmedPlatform.isEmpty() -> {
                            validationError = "Nama platform sekuritas wajib diisi."
                        }
                        parsedBalance == null || parsedBalance < 0.0 -> {
                            validationError = "Saldo kas harus berupa angka tidak negatif."
                        }
                        else -> {
                            onSubmit(trimmedName, trimmedPlatform, currency, parsedBalance, notes)
                        }
                    }
                },
                enabled = !isSubmitting
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Batal")
            }
        }
    )
}

private fun formatCurrency(amount: Double, currency: String): String {
    val indonesiaLocale = Locale("id", "ID")
    val formatter = NumberFormat.getNumberInstance(indonesiaLocale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return if (currency.equals("USD", ignoreCase = true)) {
        "US$ ${formatter.format(amount)}"
    } else {
        "Rp ${formatter.format(amount)}"
    }
}