package com.example.portfobalance.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.portfobalance.data.model.AssetCategoryDto
import com.example.portfobalance.data.model.HoldingDto
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.data.model.TransactionDto
import com.example.portfobalance.data.model.WalletDto
import com.example.portfobalance.ui.components.CurrencyAmountVisualTransformation
import com.example.portfobalance.viewmodel.TransactionViewModel
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onNavigateBack: () -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionDto?>(null) }
    var deletingTransaction by remember { mutableStateOf<TransactionDto?>(null) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
        uiState.errorMessage?.let { err ->
            if (!showFormDialog && uiState.transactions.isNotEmpty()) {
                snackbarHostState.showSnackbar(err)
                viewModel.clearMessages()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Transaksi & Portofolio",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadAllData() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showFormDialog = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Catat Transaksi"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Riwayat (${uiState.transactions.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Kepemilikan (${uiState.holdings.size})") }
                )
            }

            if (selectedTab == 0) {
                TransactionsHistoryTab(
                    searchQuery = uiState.searchQuery,
                    selectedType = uiState.selectedType,
                    selectedWalletId = uiState.selectedWalletId,
                    wallets = uiState.wallets,
                    transactions = uiState.transactions,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onTypeFilterChange = viewModel::onTypeFilterChange,
                    onWalletFilterChange = viewModel::onWalletFilterChange,
                    onRetry = viewModel::loadAllData,
                    onTransactionClick = viewModel::selectTransaction,
                    onEditTransaction = { tx ->
                        editingTransaction = tx
                        showFormDialog = true
                    },
                    onDeleteTransaction = { tx ->
                        deletingTransaction = tx
                    }
                )
            } else {
                HoldingsTabContent(holdings = uiState.holdings)
            }
        }
    }

    // Dialog Detail Transaksi
    uiState.selectedTransaction?.let { tx ->
        TransactionDetailDialog(
            transaction = tx,
            onDismiss = { viewModel.clearSelectedTransaction() }
        )
    }

    // Dialog Tambah / Ubah Transaksi
    if (showFormDialog) {
        TransactionFormDialog(
            existingTransaction = editingTransaction,
            wallets = uiState.wallets,
            assets = uiState.assets,
            categories = uiState.categories,
            holdings = uiState.holdings,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onClearServerError = { viewModel.clearMessages() },
            onCreateCustomAsset = { categoryId, ticker, assetName, currency, currentPrice, onCreated ->
                viewModel.createCustomAsset(
                    categoryId = categoryId,
                    ticker = ticker,
                    assetName = assetName,
                    currency = currency,
                    currentPrice = currentPrice,
                    onSuccess = onCreated
                )
            },
            onDismiss = {
                viewModel.clearMessages()
                showFormDialog = false
                editingTransaction = null
            },
            onSubmit = { walletId, assetId, txType, units, pricePerUnit, fee, totalAmount, date, notes ->
                viewModel.clearMessages()
                val target = editingTransaction
                if (target == null) {
                    viewModel.createTransaction(
                        walletId = walletId,
                        assetId = assetId,
                        transactionType = txType,
                        units = units,
                        pricePerUnit = pricePerUnit,
                        fee = fee,
                        totalAmount = totalAmount,
                        transactionDate = date,
                        notes = notes,
                        onSuccess = {
                            showFormDialog = false
                        }
                    )
                } else {
                    viewModel.updateTransaction(
                        transactionId = target.transactionId,
                        walletId = walletId,
                        assetId = assetId,
                        transactionType = txType,
                        units = units,
                        pricePerUnit = pricePerUnit,
                        fee = fee,
                        totalAmount = totalAmount,
                        transactionDate = date,
                        notes = notes,
                        onSuccess = {
                            showFormDialog = false
                            editingTransaction = null
                        }
                    )
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Transaksi
    deletingTransaction?.let { tx ->
        AlertDialog(
            onDismissRequest = { deletingTransaction = null },
            title = { Text("Hapus Transaksi") },
            text = {
                Text(
                    "Yakin ingin menghapus transaksi ${tx.transactionType} ${tx.ticker} senilai ${
                        formatTxMoney(tx.totalAmount, tx.currency)
                    }? Saldo kas dompet akan otomatis disesuaikan kembali."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(tx.transactionId) {
                            deletingTransaction = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTransaction = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun TransactionsHistoryTab(
    searchQuery: String,
    selectedType: String?,
    selectedWalletId: Int?,
    wallets: List<WalletDto>,
    transactions: List<TransactionDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onWalletFilterChange: (Int?) -> Unit,
    onRetry: () -> Unit,
    onTransactionClick: (TransactionDto) -> Unit,
    onEditTransaction: (TransactionDto) -> Unit,
    onDeleteTransaction: (TransactionDto) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari ticker, aset, dompet, atau catatan...") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus Pencarian")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedType == null && selectedWalletId == null,
                    onClick = {
                        if (selectedType != null) onTypeFilterChange(null)
                        if (selectedWalletId != null) onWalletFilterChange(null)
                    },
                    label = { Text("Semua") }
                )
            }
            listOf("BUY" to "Beli", "SELL" to "Jual", "DIVIDEND" to "Dividen").forEach { (code, label) ->
                item {
                    FilterChip(
                        selected = selectedType == code,
                        onClick = { onTypeFilterChange(code) },
                        label = { Text(label) }
                    )
                }
            }
            items(wallets) { wallet ->
                FilterChip(
                    selected = selectedWalletId == wallet.walletId,
                    onClick = { onWalletFilterChange(wallet.walletId) },
                    label = { Text(wallet.walletName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading && transactions.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null && transactions.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) {
                        Text("Coba Lagi")
                    }
                }
            }

            transactions.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Belum ada riwayat transaksi.\nTekan tombol + untuk mencatat beli, jual, atau dividen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 104.dp)
                ) {
                    items(transactions, key = { it.transactionId }) { tx ->
                        TransactionItemCard(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) },
                            onEdit = { onEditTransaction(tx) },
                            onDelete = { onDeleteTransaction(tx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionItemCard(
    transaction: TransactionDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when (transaction.transactionType) {
        "BUY" -> MaterialTheme.colorScheme.primaryContainer
        "SELL" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val badgeTextColor = when (transaction.transactionType) {
        "BUY" -> MaterialTheme.colorScheme.onPrimaryContainer
        "SELL" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val typeLabel = when (transaction.transactionType) {
        "BUY" -> "BELI"
        "SELL" -> "JUAL"
        "DIVIDEND" -> "DIVIDEN"
        else -> transaction.transactionType
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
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
                        text = transaction.ticker,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor
                    ) {
                        Text(
                            text = typeLabel,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeTextColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = transaction.transactionDate.take(10),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${transaction.walletName} • ${transaction.assetName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (transaction.transactionType != "DIVIDEND") {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${formatUnits(transaction.units)} unit @ ${
                            formatTxMoney(transaction.pricePerUnit, transaction.currency)
                        }",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Total: ${formatTxMoney(transaction.totalAmount, transaction.currency)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Ubah Transaksi",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Transaksi",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingsTabContent(holdings: List<HoldingDto>) {
    if (holdings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Belum ada kepemilikan aset aktif.\nCatat transaksi BELI untuk mulai membangun portofolio.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp)
    ) {
        items(holdings, key = { it.assetId }) { item ->
            val hasTxPrice = item.hasTransactionPrice && item.valuationPrice > 0.0
            val costBasis = item.totalUnits * item.averageBuyPrice
            val displayValuation = if (hasTxPrice) {
                if (item.marketValue > 0.0) item.marketValue else item.totalUnits * item.valuationPrice
            } else {
                costBasis
            }
            val unrealizedPnl = displayValuation - costBasis

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.ticker,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = item.currency,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Text(
                            text = "${formatUnits(item.totalUnits)} unit",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.assetName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Harga Rata-Rata Beli: ${formatTxMoney(item.averageBuyPrice, item.currency)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = if (hasTxPrice) {
                            "Harga Transaksi Terakhir: ${formatTxMoney(item.valuationPrice, item.currency)}"
                        } else {
                            "Harga Transaksi: Belum ada transaksi"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasTxPrice) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (hasTxPrice) {
                                "Nilai Posisi: ${formatTxMoney(displayValuation, item.currency)}"
                            } else {
                                "Nilai Modal: ${formatTxMoney(displayValuation, item.currency)}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (hasTxPrice && unrealizedPnl != 0.0) {
                            val sign = if (unrealizedPnl >= 0) "+" else ""
                            Text(
                                text = "$sign${formatTxMoney(unrealizedPnl, item.currency)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unrealizedPnl >= 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionDetailDialog(
    transaction: TransactionDto,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Detail Transaksi ${transaction.ticker}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Jenis: ${transaction.transactionType}")
                Text("Instrumen: ${transaction.ticker} — ${transaction.assetName}")
                Text("Dompet: ${transaction.walletName}")
                Text("Tanggal: ${transaction.transactionDate.take(10)}")
                if (transaction.transactionType != "DIVIDEND") {
                    Text("Jumlah Unit: ${formatUnits(transaction.units)}")
                    Text("Harga per Unit: ${formatTxMoney(transaction.pricePerUnit, transaction.currency)}")
                }
                Text("Biaya / Fee: ${formatTxMoney(transaction.fee, transaction.currency)}")
                Text("Total Bersih: ${formatTxMoney(transaction.totalAmount, transaction.currency)}")
                if (!transaction.notes.isNullOrBlank()) {
                    Text("Catatan: ${transaction.notes}")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionFormDialog(
    existingTransaction: TransactionDto?,
    wallets: List<WalletDto>,
    assets: List<MasterAssetDto>,
    categories: List<AssetCategoryDto>,
    holdings: List<HoldingDto>,
    isSubmitting: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onCreateCustomAsset: (
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        onCreated: (MasterAssetDto) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (
        walletId: Int,
        assetId: Int,
        transactionType: String,
        units: Double,
        pricePerUnit: Double,
        fee: Double,
        totalAmount: Double?,
        transactionDate: String?,
        notes: String?
    ) -> Unit
) {
    val todayString = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    var txType by remember { mutableStateOf(existingTransaction?.transactionType ?: "BUY") }
    var selectedWalletId by remember {
        mutableStateOf(existingTransaction?.walletId ?: wallets.firstOrNull()?.walletId)
    }
    var walletMenuExpanded by remember { mutableStateOf(false) }

    val selectedWallet = wallets.find { it.walletId == selectedWalletId }
    val matchingAssets = remember(assets, selectedWallet) {
        if (selectedWallet != null) {
            assets.filter { it.currency.equals(selectedWallet.currency, ignoreCase = true) && it.isActive }
        } else {
            assets.filter { it.isActive }
        }
    }

    var selectedAssetId by remember {
        mutableStateOf(
            existingTransaction?.assetId ?: matchingAssets.firstOrNull()?.assetId
        )
    }
    var assetMenuExpanded by remember { mutableStateOf(false) }
    var showQuickAssetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedWalletId, matchingAssets) {
        if (matchingAssets.none { it.assetId == selectedAssetId }) {
            selectedAssetId = matchingAssets.firstOrNull()?.assetId
        }
    }

    val selectedAsset = matchingAssets.find { it.assetId == selectedAssetId }
        ?: assets.find { it.assetId == selectedAssetId }

    var unitsText by remember(existingTransaction) {
        mutableStateOf(formatCleanNumber(existingTransaction?.units))
    }
    var priceText by remember(existingTransaction, selectedAsset) {
        mutableStateOf(
            formatCleanNumber(existingTransaction?.pricePerUnit).ifEmpty {
                formatCleanNumber(selectedAsset?.currentPrice)
            }
        )
    }
    var dividendGrossText by remember(existingTransaction) {
        mutableStateOf(
            if (existingTransaction?.transactionType == "DIVIDEND") {
                formatCleanNumber(existingTransaction.totalAmount + existingTransaction.fee)
            } else {
                ""
            }
        )
    }
    var feeText by remember(existingTransaction) {
        mutableStateOf(
            formatCleanNumber(existingTransaction?.fee).ifEmpty { "0" }
        )
    }
    var dateText by remember {
        mutableStateOf(existingTransaction?.transactionDate?.take(10) ?: todayString)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFieldInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(dateFieldInteractionSource) {
        dateFieldInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                showDatePicker = true
            }
        }
    }

    var notesText by remember { mutableStateOf(existingTransaction?.notes ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    val activeCurrency = selectedWallet?.currency ?: selectedAsset?.currency ?: "IDR"
    val scrollState = rememberScrollState()
    val displayedError = localError ?: serverError

    LaunchedEffect(displayedError) {
        if (displayedError != null) {
            scrollState.animateScrollTo(0)
        }
    }

    AlertDialog(
        onDismissRequest = {
            onClearServerError()
            onDismiss()
        },
        title = {
            Text(
                text = if (existingTransaction == null) "Catat Transaksi Investasi" else "Ubah Transaksi",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (displayedError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = displayedError,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Pilihan Jenis Transaksi
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("BUY" to "Beli", "SELL" to "Jual", "DIVIDEND" to "Dividen").forEach { (code, label) ->
                        FilterChip(
                            selected = txType == code,
                            onClick = {
                                txType = code
                                localError = null
                            },
                            label = { Text(label) }
                        )
                    }
                }

                // Pemilih Dompet Sekuritas
                Box(modifier = Modifier.fillMaxWidth()) {
                    val walletLabel = selectedWallet?.let {
                        "${it.walletName} (${it.currency} • Saldo ${formatTxMoney(it.balance, it.currency)})"
                    } ?: "Pilih Dompet Sekuritas"

                    OutlinedTextField(
                        value = walletLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Dompet Sekuritas") },
                        trailingIcon = {
                            IconButton(onClick = { walletMenuExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Dompet")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { walletMenuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = walletMenuExpanded,
                        onDismissRequest = { walletMenuExpanded = false }
                    ) {
                        wallets.forEach { wallet ->
                            DropdownMenuItem(
                                text = {
                                    Text("${wallet.walletName} (${wallet.currency} - ${formatTxMoney(wallet.balance, wallet.currency)})")
                                },
                                onClick = {
                                    selectedWalletId = wallet.walletId
                                    walletMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Pemilih Master Aset (otomatis selaras dengan mata uang dompet)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val assetLabel = selectedAsset?.let {
                            "${it.ticker} — ${it.assetName} (${it.currency})"
                        } ?: if (matchingAssets.isEmpty()) {
                            "Belum ada aset $activeCurrency"
                        } else {
                            "Pilih Instrumen Aset"
                        }

                        OutlinedTextField(
                            value = assetLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Instrumen Aset ($activeCurrency)") },
                            trailingIcon = {
                                IconButton(onClick = { assetMenuExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Aset")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { assetMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = assetMenuExpanded,
                            onDismissRequest = { assetMenuExpanded = false }
                        ) {
                            matchingAssets.forEach { asset ->
                                DropdownMenuItem(
                                    text = { Text("${asset.ticker} — ${asset.assetName}") },
                                    onClick = {
                                        selectedAssetId = asset.assetId
                                        if (priceText.isBlank() && asset.currentPrice > 0.0) {
                                            priceText = formatCleanNumber(asset.currentPrice)
                                        }
                                        assetMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (txType == "DIVIDEND") {
                    OutlinedTextField(
                        value = dividendGrossText,
                        onValueChange = {
                            dividendGrossText = CurrencyAmountVisualTransformation.cleanInput(it)
                            localError = null
                        },
                        visualTransformation = CurrencyAmountVisualTransformation(),
                        label = { Text("Nominal Dividen Kotor ($activeCurrency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = unitsText,
                        onValueChange = {
                            unitsText = CurrencyAmountVisualTransformation.cleanInput(it)
                            localError = null
                        },
                        visualTransformation = CurrencyAmountVisualTransformation(),
                        label = { Text("Jumlah Unit / Lembar") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            priceText = CurrencyAmountVisualTransformation.cleanInput(it)
                            localError = null
                        },
                        visualTransformation = CurrencyAmountVisualTransformation(),
                        label = { Text("Harga per Unit ($activeCurrency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = feeText,
                    onValueChange = {
                        feeText = CurrencyAmountVisualTransformation.cleanInput(it)
                        localError = null
                    },
                    visualTransformation = CurrencyAmountVisualTransformation(),
                    label = { Text("Biaya Transaksi / Fee ($activeCurrency)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Pemilih Tanggal Transaksi (DatePickerDialog)
                OutlinedTextField(
                    value = dateText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Transaksi") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pilih Tanggal Transaksi"
                            )
                        }
                    },
                    interactionSource = dateFieldInteractionSource,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = {
                        notesText = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Catatan (Opsional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    onClearServerError()
                    localError = null

                    val wId = selectedWalletId
                    val aId = selectedAssetId
                    val parsedFee = feeText.replace(",", ".").toDoubleOrNull() ?: -1.0

                    if (wId == null) {
                        localError = "Dompet sekuritas wajib dipilih."
                        return@Button
                    }
                    if (aId == null) {
                        localError = "Instrumen aset wajib dipilih."
                        return@Button
                    }
                    if (parsedFee < 0.0) {
                        localError = "Biaya transaksi tidak boleh negatif."
                        return@Button
                    }

                    if (txType == "DIVIDEND") {
                        val parsedDiv = dividendGrossText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        if (parsedDiv <= parsedFee) {
                            localError = "Nominal dividen harus lebih besar dari biaya transaksi."
                            return@Button
                        }
                        onSubmit(
                            wId,
                            aId,
                            txType,
                            0.0,
                            0.0,
                            parsedFee,
                            parsedDiv,
                            dateText.trim(),
                            notesText.trim().takeIf { it.isNotEmpty() }
                        )
                    } else {
                        val parsedUnits = unitsText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val parsedPrice = priceText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        if (parsedUnits <= 0.0) {
                            localError = "Jumlah unit harus lebih besar dari 0."
                            return@Button
                        }
                        if (parsedPrice <= 0.0) {
                            localError = "Harga per unit harus lebih besar dari 0."
                            return@Button
                        }
                        onSubmit(
                            wId,
                            aId,
                            txType,
                            parsedUnits,
                            parsedPrice,
                            parsedFee,
                            null,
                            dateText.trim(),
                            notesText.trim().takeIf { it.isNotEmpty() }
                        )
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = {
                onClearServerError()
                onDismiss()
            }) {
                Text("Batal")
            }
        }
    )

    if (showQuickAssetDialog) {
        QuickCustomAssetDialog(
            defaultCurrency = activeCurrency,
            categories = categories,
            isSubmitting = isSubmitting,
            onDismiss = { showQuickAssetDialog = false },
            onSubmit = { catId, ticker, name, curr, price ->
                onCreateCustomAsset(catId, ticker, name, curr, price) { createdAsset ->
                    selectedAssetId = createdAsset.assetId
                    if (createdAsset.currentPrice > 0.0) {
                        priceText = formatCleanNumber(createdAsset.currentPrice)
                    }
                    showQuickAssetDialog = false
                }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDateToUtcMillis(dateText)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateText = formatUtcMillisToDate(millis)
                            localError = null
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun QuickCustomAssetDialog(
    defaultCurrency: String,
    categories: List<AssetCategoryDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double
    ) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.categoryId) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var ticker by remember { mutableStateOf("") }
    var assetName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val selectedCategoryName = categories.find { it.categoryId == selectedCategoryId }?.categoryName
        ?: "Pilih Kategori Aset"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tambah Instrumen Kustom ($defaultCurrency)",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Aset") },
                        trailingIcon = {
                            IconButton(onClick = { categoryExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Kategori")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { categoryExpanded = true }
                    )
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.categoryName) },
                                onClick = {
                                    selectedCategoryId = category.categoryId
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = ticker,
                    onValueChange = {
                        ticker = it.uppercase()
                        localError = null
                    },
                    label = { Text("Kode Ticker (misal: BBRI / TLKM)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = assetName,
                    onValueChange = {
                        assetName = it
                        localError = null
                    },
                    label = { Text("Nama Instrumen") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        localError = null
                    },
                    label = { Text("Harga Pasar ($defaultCurrency) — Opsional") },
                    placeholder = { Text("Kosongkan jika pakai harga beli") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (localError != null) {
                    Text(
                        text = localError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val catId = selectedCategoryId
                    val cleanPrice = priceText.trim()
                    val parsedPrice = if (cleanPrice.isEmpty()) {
                        0.0
                    } else {
                        cleanPrice.replace(",", ".").toDoubleOrNull()
                    }

                    when {
                        catId == null -> localError = "Kategori aset wajib dipilih."
                        ticker.isBlank() -> localError = "Kode ticker wajib diisi."
                        assetName.isBlank() -> localError = "Nama instrumen wajib diisi."
                        parsedPrice == null || parsedPrice < 0.0 -> localError = "Harga pasar harus >= 0."
                        else -> onSubmit(catId, ticker.trim(), assetName.trim(), defaultCurrency, parsedPrice)
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Tambah")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun parseDateToUtcMillis(dateString: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(dateString.take(10))?.time
    } catch (e: Exception) {
        null
    }
}

private fun formatUtcMillisToDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}

private fun formatTxMoney(amount: Double, currency: String): String {
    return if (currency.equals("USD", ignoreCase = true)) {
        NumberFormat.getCurrencyInstance(Locale.US).format(amount)
    } else {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(amount)
    }
}

private fun formatUnits(units: Double): String {
    val formatter = DecimalFormat("#,##0.######")
    return formatter.format(units)
}

private fun formatCleanNumber(value: Double?): String {
    if (value == null || value <= 0.0) return ""
    return if (value.toLong().toDouble() == value) {
        value.toLong().toString()
    } else {
        val str = value.toString()
        if (str.contains(".")) {
            str.dropLastWhile { it == '0' }.dropLastWhile { it == '.' }
        } else {
            str
        }
    }
}