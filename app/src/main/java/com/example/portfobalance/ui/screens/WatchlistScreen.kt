package com.example.portfobalance.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.ui.components.CurrencyAmountVisualTransformation
import com.example.portfobalance.data.model.WatchlistDto
import com.example.portfobalance.ui.components.AppSearchBar
import com.example.portfobalance.ui.components.EmptyState
import com.example.portfobalance.ui.components.ErrorView
import com.example.portfobalance.viewmodel.WatchlistViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    onNavigateBack: () -> Unit,
    viewModel: WatchlistViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { err ->
            if (!uiState.showAddDialog && uiState.editingItem == null && uiState.watchlists.isNotEmpty()) {
                snackbarHostState.showSnackbar(err)
                viewModel.clearMessages()
            }
        }
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    var deleteTargetItem by remember { mutableStateOf<WatchlistDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Watchlist Aset") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadWatchlists() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Segarkan")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() }
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Watchlist")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                AppSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = "Cari ticker atau nama aset..."
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.isLoading && uiState.watchlists.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.errorMessage != null && uiState.watchlists.isEmpty()) {
                    ErrorView(
                        message = uiState.errorMessage ?: "Terjadi kesalahan",
                        onRetry = { viewModel.loadWatchlists() }
                    )
                } else if (uiState.watchlists.isEmpty()) {
                    EmptyState(
                        title = "Watchlist Kosong",
                        description = "Belum ada instrumen aset yang Anda pantau. Tambahkan melalui tombol (+) di bawah.",
                        actionLabel = "Tambah Aset",
                        onActionClick = { viewModel.openAddDialog() }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.watchlists) { item ->
                            WatchlistCard(
                                item = item,
                                onEdit = { viewModel.openEditDialog(item) },
                                onDelete = { deleteTargetItem = item }
                            )
                        }
                    }
                }
            }

            // Add Watchlist Dialog
            if (uiState.showAddDialog) {
                AddWatchlistDialog(
                    masterAssets = uiState.masterAssets,
                    isSubmitting = uiState.isSubmitting,
                    serverError = uiState.errorMessage,
                    onClearServerError = { viewModel.clearMessages() },
                    onDismiss = {
                        viewModel.clearMessages()
                        viewModel.closeAddDialog()
                    },
                    onAdd = { assetId: Int, targetPrice, notes ->
                        viewModel.clearMessages()
                        viewModel.addToWatchlist(assetId, targetPrice, notes)
                    }
                )
            }

            // Edit Watchlist Dialog
            if (uiState.editingItem != null) {
                EditWatchlistDialog(
                    item = uiState.editingItem!!,
                    isSubmitting = uiState.isSubmitting,
                    serverError = uiState.errorMessage,
                    onClearServerError = { viewModel.clearMessages() },
                    onDismiss = {
                        viewModel.clearMessages()
                        viewModel.closeEditDialog()
                    },
                    onUpdate = { targetPrice, notes ->
                        viewModel.clearMessages()
                        viewModel.updateWatchlistItem(uiState.editingItem!!.watchlistId, targetPrice, notes)
                    }
                )
            }

            // Delete Confirmation Dialog
            if (deleteTargetItem != null) {
                AlertDialog(
                    onDismissRequest = { deleteTargetItem = null },
                    title = { Text(text = "Hapus dari Watchlist") },
                    text = { Text(text = "Apakah Anda yakin ingin menghapus ${deleteTargetItem?.effectiveTicker} dari daftar pantauan?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                val id = deleteTargetItem!!.watchlistId
                                deleteTargetItem = null
                                viewModel.deleteWatchlistItem(id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(text = "Hapus")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deleteTargetItem = null }) {
                            Text(text = "Batal")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun WatchlistCard(
    item: WatchlistDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = item.effectiveTicker,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = item.effectiveCurrency,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (item.createdBy != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "Kustom",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Text(
                text = item.effectiveAssetName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            if (!item.categoryName.isNullOrBlank()) {
                Text(
                    text = item.categoryName.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Harga Pasar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val priceStr = if (item.effectiveCurrentPrice > 0) formatWatchlistMoney(item.effectiveCurrentPrice, item.effectiveCurrency) else "Belum diatur"
                    Text(text = priceStr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Target Harga Beli", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val targetPrice = item.effectiveTargetPrice
                    val targetStr = if (targetPrice != null && targetPrice > 0) formatWatchlistMoney(targetPrice, item.effectiveCurrency) else "-"
                    Text(text = targetStr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                }
            }

            if (!item.effectiveNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Catatan: ${item.effectiveNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddWatchlistDialog(
    masterAssets: List<MasterAssetDto>,
    isSubmitting: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onDismiss: () -> Unit,
    onAdd: (Int, Double?, String?) -> Unit
) {
    var selectedAsset by remember { mutableStateOf<MasterAssetDto?>(null) }
    var targetPriceStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()
    val displayedError = localError ?: serverError

    LaunchedEffect(displayedError) {
        if (displayedError != null) {
            scrollState.animateScrollTo(0)
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                expanded = !expanded
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            onClearServerError()
            onDismiss()
        },
        title = { Text(text = "Tambah Aset ke Watchlist") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedAsset?.let { "${it.ticker} - ${it.assetName}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Instrumen Aset *") },
                        placeholder = { Text("Ketuk untuk memilih...") },
                        trailingIcon = {
                            IconButton(onClick = { expanded = !expanded }) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Dropdown")
                            }
                        },
                        interactionSource = interactionSource,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        if (masterAssets.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Tidak ada aset tersedia") },
                                onClick = { expanded = false }
                            )
                        } else {
                            masterAssets.forEach { asset ->
                                DropdownMenuItem(
                                    text = { Text("${asset.ticker} (${asset.assetName})") },
                                    onClick = {
                                        selectedAsset = asset
                                        expanded = false
                                        localError = null
                                        onClearServerError()
                                    }
                                )
                            }
                        }
                    }
                }

                val activeCurrency = selectedAsset?.currency ?: "IDR"

                OutlinedTextField(
                    value = targetPriceStr,
                    onValueChange = {
                        targetPriceStr = CurrencyAmountVisualTransformation.cleanInput(it)
                        localError = null
                        onClearServerError()
                    },
                    visualTransformation = CurrencyAmountVisualTransformation(),
                    label = { Text("Target Harga Beli ($activeCurrency) *") },
                    placeholder = { Text("Contoh: 10000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        if (it.length <= 1000) notes = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Catatan Analisis (Opsional)") },
                    placeholder = { Text("Catatan pantauan...") },
                    supportingText = { Text("${notes.length}/1000") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onClearServerError()
                    localError = null

                    if (selectedAsset == null) {
                        localError = "Silakan pilih instrumen aset terlebih dahulu."
                        return@Button
                    }
                    val targetPrice = targetPriceStr.trim().replace(",", ".").toDoubleOrNull()
                    if (targetPrice == null || targetPrice <= 0.0) {
                        localError = "Target harga beli wajib diisi dan harus bernilai > 0."
                        return@Button
                    }
                    localError = null
                    onAdd(selectedAsset!!.assetId, targetPrice, notes.takeIf { it.isNotBlank() })
                },
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.width(20.dp).height(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(text = "Tambah")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClearServerError()
                    onDismiss()
                },
                enabled = !isSubmitting
            ) {
                Text(text = "Batal")
            }
        }
    )
}

@Composable
fun EditWatchlistDialog(
    item: WatchlistDto,
    isSubmitting: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onDismiss: () -> Unit,
    onUpdate: (Double?, String?) -> Unit
) {
    var targetPriceStr by remember {
        mutableStateOf(
            item.effectiveTargetPrice?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var notes by remember { mutableStateOf(item.effectiveNotes ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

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
        title = { Text(text = "Ubah Watchlist: ${item.effectiveTicker}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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

                val activeCurrency = item.effectiveCurrency

                OutlinedTextField(
                    value = targetPriceStr,
                    onValueChange = {
                        targetPriceStr = CurrencyAmountVisualTransformation.cleanInput(it)
                        localError = null
                        onClearServerError()
                    },
                    visualTransformation = CurrencyAmountVisualTransformation(),
                    label = { Text("Target Harga Beli ($activeCurrency) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        if (it.length <= 1000) notes = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Catatan Analisis (Opsional)") },
                    supportingText = { Text("${notes.length}/1000") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onClearServerError()
                    localError = null

                    val targetPrice = targetPriceStr.trim().replace(",", ".").toDoubleOrNull()
                    if (targetPrice == null || targetPrice <= 0.0) {
                        localError = "Target harga beli wajib diisi dan harus bernilai > 0."
                        return@Button
                    }
                    localError = null
                    onUpdate(targetPrice, notes.takeIf { it.isNotBlank() })
                },
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.width(20.dp).height(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(text = "Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClearServerError()
                    onDismiss()
                },
                enabled = !isSubmitting
            ) {
                Text(text = "Batal")
            }
        }
    )
}

private fun formatWatchlistMoney(amount: Double, currency: String): String {
    return if (currency.equals("USD", ignoreCase = true)) {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        "US$ ${formatter.format(amount)}"
    } else {
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        "Rp ${formatter.format(amount)}"
    }
}
