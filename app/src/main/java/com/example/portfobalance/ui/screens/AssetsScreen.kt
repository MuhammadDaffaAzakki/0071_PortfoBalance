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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Warning
import com.example.portfobalance.ui.components.CurrencyAmountVisualTransformation
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.viewmodel.AssetViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetsScreen(
    isAdmin: Boolean,
    initialTab: Int = 0,
    onNavigateBack: () -> Unit,
    viewModel: AssetViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(if (isAdmin) initialTab.coerceIn(0, 1) else 0) }

    // State dialog Master Aset (Admin & Investor untuk aset kustomnya)
    var showAssetFormDialog by remember { mutableStateOf(false) }
    var editingAsset by remember { mutableStateOf<MasterAssetDto?>(null) }
    var deletingAsset by remember { mutableStateOf<MasterAssetDto?>(null) }

    // State dialog Kategori Aset (Khusus Admin)
    var showCategoryFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<AssetCategoryDto?>(null) }
    var deletingCategory by remember { mutableStateOf<AssetCategoryDto?>(null) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
        uiState.errorMessage?.let { err ->
            if (!showAssetFormDialog && !showCategoryFormDialog && uiState.assets.isNotEmpty()) {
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
                        text = if (isAdmin) "Kelola Master Aset" else "Katalog Instrumen Aset",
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
                    IconButton(onClick = { viewModel.loadInitialData() }) {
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
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            if (uiState.categories.isEmpty()) {
                                viewModel.loadCategories()
                            }
                            editingAsset = null
                            showAssetFormDialog = true
                        } else {
                            editingCategory = null
                            showCategoryFormDialog = true
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (selectedTab == 0) "Tambah Master Aset" else "Tambah Kategori"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isAdmin) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Master Aset (${uiState.assets.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Kategori Aset (${uiState.categories.size})") }
                    )
                }
            }

            if (selectedTab == 0) {
                MasterAssetsTabContent(
                    isAdmin = isAdmin,
                    searchQuery = uiState.searchQuery,
                    selectedCurrency = uiState.selectedCurrency,
                    selectedCategoryId = uiState.selectedCategoryId,
                    categories = uiState.categories,
                    assets = uiState.assets,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onCurrencyFilterChange = viewModel::onCurrencyFilterChange,
                    onCategoryFilterChange = viewModel::onCategoryFilterChange,
                    onRetry = viewModel::loadInitialData,
                    onAssetClick = viewModel::selectAsset,
                    onEditAsset = { asset ->
                        if (uiState.categories.isEmpty()) {
                            viewModel.loadCategories()
                        }
                        editingAsset = asset
                        showAssetFormDialog = true
                    },
                    onDeleteAsset = { asset ->
                        deletingAsset = asset
                    }
                )
            } else {
                AssetCategoriesTabContent(
                    categories = uiState.categories,
                    onEditCategory = { category ->
                        editingCategory = category
                        showCategoryFormDialog = true
                    },
                    onDeleteCategory = { category ->
                        deletingCategory = category
                    }
                )
            }
        }
    }

    // Dialog Detail Master Aset
    uiState.selectedAsset?.let { asset ->
        AssetDetailDialog(
            asset = asset,
            onDismiss = { viewModel.clearSelectedAsset() }
        )
    }

    // Dialog Form Tambah / Ubah Master Aset (Admin Global & Investor Kustom)
    if (showAssetFormDialog) {
        AssetFormDialog(
            isAdmin = isAdmin,
            existingAsset = editingAsset,
            categories = uiState.categories,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onClearServerError = { viewModel.clearMessages() },
            onReloadCategories = { viewModel.loadCategories() },
            onDismiss = {
                viewModel.clearMessages()
                showAssetFormDialog = false
                editingAsset = null
            },
            onSubmit = { categoryId, ticker, assetName, currency, currentPrice, isActive ->
                viewModel.clearMessages()
                val target = editingAsset
                if (target == null) {
                    viewModel.createAsset(
                        categoryId = categoryId,
                        ticker = ticker,
                        assetName = assetName,
                        currency = currency,
                        currentPrice = currentPrice,
                        isActive = isActive,
                        onSuccess = {
                            showAssetFormDialog = false
                        }
                    )
                } else {
                    viewModel.updateAsset(
                        assetId = target.assetId,
                        categoryId = categoryId,
                        ticker = ticker,
                        assetName = assetName,
                        currency = currency,
                        currentPrice = currentPrice,
                        isActive = isActive,
                        onSuccess = {
                            showAssetFormDialog = false
                            editingAsset = null
                        }
                    )
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Master Aset
    deletingAsset?.let { asset ->
        AlertDialog(
            onDismissRequest = { deletingAsset = null },
            title = { Text(if (isAdmin) "Hapus Master Aset" else "Hapus Instrumen Kustom") },
            text = {
                Text("Yakin ingin menghapus instrumen ${asset.ticker} (${asset.assetName})? Aset yang sudah memiliki transaksi tidak dapat dihapus.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAsset(asset.assetId) {
                            deletingAsset = null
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
                TextButton(onClick = { deletingAsset = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Form Tambah / Ubah Kategori Aset (Khusus Admin)
    if (showCategoryFormDialog && isAdmin) {
        CategoryFormDialog(
            existingCategory = editingCategory,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onClearServerError = { viewModel.clearMessages() },
            onDismiss = {
                viewModel.clearMessages()
                showCategoryFormDialog = false
                editingCategory = null
            },
            onSubmit = { name, desc ->
                viewModel.clearMessages()
                val target = editingCategory
                if (target == null) {
                    viewModel.createCategory(name, desc) {
                        showCategoryFormDialog = false
                    }
                } else {
                    viewModel.updateCategory(target.categoryId, name, desc) {
                        showCategoryFormDialog = false
                        editingCategory = null
                    }
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Kategori Aset (Khusus Admin)
    deletingCategory?.let { category ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text("Hapus Kategori Aset") },
            text = {
                Text("Yakin ingin menghapus kategori \"${category.categoryName}\"? Kategori yang masih dipakai aset tidak dapat dihapus.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCategory(category.categoryId) {
                            deletingCategory = null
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
                TextButton(onClick = { deletingCategory = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun MasterAssetsTabContent(
    isAdmin: Boolean,
    searchQuery: String,
    selectedCurrency: String?,
    selectedCategoryId: Int?,
    categories: List<AssetCategoryDto>,
    assets: List<MasterAssetDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onSearchQueryChange: (String) -> Unit,
    onCurrencyFilterChange: (String?) -> Unit,
    onCategoryFilterChange: (Int?) -> Unit,
    onRetry: () -> Unit,
    onAssetClick: (MasterAssetDto) -> Unit,
    onEditAsset: (MasterAssetDto) -> Unit,
    onDeleteAsset: (MasterAssetDto) -> Unit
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
            placeholder = { Text("Cari kode ticker atau nama instrumen...") },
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
                    selected = selectedCurrency == null && selectedCategoryId == null,
                    onClick = {
                        if (selectedCurrency != null) onCurrencyFilterChange(null)
                        if (selectedCategoryId != null) onCategoryFilterChange(null)
                    },
                    label = { Text("Semua") }
                )
            }
            item {
                FilterChip(
                    selected = selectedCurrency == "IDR",
                    onClick = { onCurrencyFilterChange("IDR") },
                    label = { Text("IDR") }
                )
            }
            item {
                FilterChip(
                    selected = selectedCurrency == "USD",
                    onClick = { onCurrencyFilterChange("USD") },
                    label = { Text("USD") }
                )
            }
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategoryId == category.categoryId,
                    onClick = { onCategoryFilterChange(category.categoryId) },
                    label = { Text(category.categoryName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading && assets.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null && assets.isEmpty() -> {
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

            assets.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isAdmin) {
                            "Belum ada master aset.\nTekan tombol + untuk menambahkan instrumen."
                        } else {
                            "Belum ada instrumen aset.\nTekan tombol + untuk menambahkan ticker kustom Anda."
                        },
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
                    items(assets, key = { it.assetId }) { asset ->
                        MasterAssetCard(
                            asset = asset,
                            isAdmin = isAdmin,
                            onClick = { onAssetClick(asset) },
                            onEdit = { onEditAsset(asset) },
                            onDelete = { onDeleteAsset(asset) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MasterAssetCard(
    asset: MasterAssetDto,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isCustomAsset = asset.createdBy != null
    val canModify = isAdmin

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
                        text = asset.ticker,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = asset.currency,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (!isAdmin && isCustomAsset) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Kustom",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                    if (!asset.isActive) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = "Nonaktif",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = asset.assetName,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!asset.categoryName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = asset.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (asset.currentPrice > 0.0) {
                    Text(
                        text = "Harga Pasar: ${formatAssetPrice(asset.currentPrice, asset.currency)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "Harga Pasar: Belum diatur (Acuan harga beli)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canModify) {
                Column(horizontalAlignment = Alignment.End) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Ubah Aset",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus Aset",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetCategoriesTabContent(
    categories: List<AssetCategoryDto>,
    onEditCategory: (AssetCategoryDto) -> Unit,
    onDeleteCategory: (AssetCategoryDto) -> Unit
) {
    if (categories.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Belum ada kategori aset.\nTekan tombol + untuk menambahkan.",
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
        items(categories, key = { it.categoryId }) { category ->
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = category.categoryName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (!category.description.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = category.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = { onEditCategory(category) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Ubah Kategori",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onDeleteCategory(category) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus Kategori",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetDetailDialog(
    asset: MasterAssetDto,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${asset.ticker} — Detail Instrumen",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nama Aset: ${asset.assetName}")
                Text("Kategori: ${asset.categoryName ?: "-"}")
                Text("Sumber Katalog: ${if (asset.createdBy == null) "Global Sistem" else "Instrumen Kustom Anda"}")
                Text("Mata Uang: ${asset.currency}")
                Text(
                    text = if (asset.currentPrice > 0.0) {
                        "Harga Pasar Terkini: ${formatAssetPrice(asset.currentPrice, asset.currency)}"
                    } else {
                        "Harga Pasar Terkini: Belum diatur (Acuan harga beli)"
                    }
                )
                Text("Status: ${if (asset.isActive) "Aktif" else "Nonaktif"}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun AssetFormDialog(
    isAdmin: Boolean,
    existingAsset: MasterAssetDto?,
    categories: List<AssetCategoryDto>,
    isSubmitting: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onReloadCategories: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        isActive: Boolean
    ) -> Unit
) {
    var selectedCategoryId by remember {
        mutableStateOf(existingAsset?.categoryId ?: categories.firstOrNull()?.categoryId)
    }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    val categoryInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(categories) {
        if (selectedCategoryId == null && categories.isNotEmpty()) {
            selectedCategoryId = categories.first().categoryId
        }
    }

    LaunchedEffect(categoryInteractionSource) {
        categoryInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                if (categories.isEmpty()) {
                    onReloadCategories()
                }
                categoryDropdownExpanded = true
            }
        }
    }

    var ticker by remember { mutableStateOf(existingAsset?.ticker ?: "") }
    var assetName by remember { mutableStateOf(existingAsset?.assetName ?: "") }
    var currency by remember { mutableStateOf(existingAsset?.currency ?: "IDR") }
    val initialPrice = remember(existingAsset) {
        val p: Double? = existingAsset?.currentPrice
        if (p == null || p <= 0.0) {
            ""
        } else if (p.toLong().toDouble() == p) {
            p.toLong().toString()
        } else {
            val s = p.toString()
            if (s.contains(".")) s.dropLastWhile { it == '0' }.dropLastWhile { it == '.' } else s
        }
    }
    var priceText by remember(existingAsset) { mutableStateOf(initialPrice) }
    var isActive by remember { mutableStateOf(existingAsset?.isActive ?: true) }
    var localError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()
    val displayedError = localError ?: serverError

    LaunchedEffect(displayedError) {
        if (displayedError != null) {
            scrollState.animateScrollTo(0)
        }
    }

    val selectedCategoryName = categories.find { it.categoryId == selectedCategoryId }?.categoryName
        ?: if (categories.isEmpty()) "Memuat kategori..." else "Pilih Kategori Aset"

    val dialogTitle = when {
        existingAsset == null && isAdmin -> "Tambah Master Aset Global"
        existingAsset == null && !isAdmin -> "Tambah Instrumen Kustom"
        existingAsset != null && isAdmin -> "Ubah Master Aset Global"
        else -> "Ubah Instrumen Kustom"
    }

    AlertDialog(
        onDismissRequest = {
            onClearServerError()
            onDismiss()
        },
        title = {
            Text(
                text = dialogTitle,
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
                // Pemilih Kategori Aset
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Aset") },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (categories.isEmpty()) onReloadCategories()
                                    categoryDropdownExpanded = true
                                }
                            ) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Kategori")
                            }
                        },
                        interactionSource = categoryInteractionSource,
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = categoryDropdownExpanded && categories.isNotEmpty(),
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.categoryName) },
                                onClick = {
                                    selectedCategoryId = category.categoryId
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                if (categories.isEmpty()) {
                    TextButton(
                        onClick = onReloadCategories,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Kategori belum muncul? Ketuk untuk muat ulang",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                OutlinedTextField(
                    value = ticker,
                    onValueChange = {
                        ticker = it.uppercase()
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Kode Ticker (contoh: BBRI / NVDA)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = assetName,
                    onValueChange = {
                        assetName = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Nama Instrumen Investasi (contoh: Bank Rakyat Indonesia)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Mata Uang:", style = MaterialTheme.typography.bodyMedium)
                    FilterChip(
                        selected = currency == "IDR",
                        onClick = {
                            currency = "IDR"
                            onClearServerError()
                        },
                        label = { Text("IDR") }
                    )
                    FilterChip(
                        selected = currency == "USD",
                        onClick = {
                            currency = "USD"
                            onClearServerError()
                        },
                        label = { Text("USD") }
                    )
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        priceText = CurrencyAmountVisualTransformation.cleanInput(input)
                        localError = null
                        onClearServerError()
                    },
                    visualTransformation = CurrencyAmountVisualTransformation(),
                    label = { Text("Harga Pasar Saat Ini ($currency) — Opsional") },
                    placeholder = { Text("Kosongkan jika tidak ingin input manual") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Status Instrumen Aktif")
                        Switch(
                            checked = isActive,
                            onCheckedChange = {
                                isActive = it
                                onClearServerError()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    onClearServerError()
                    localError = null

                    val catId = selectedCategoryId
                    val cleanPriceText = priceText.trim()
                    val parsedPrice = if (cleanPriceText.isEmpty()) {
                        0.0
                    } else {
                        cleanPriceText.replace(",", ".").toDoubleOrNull()
                    }

                    when {
                        catId == null -> localError = "Kategori aset wajib dipilih terlebih dahulu."
                        ticker.isBlank() -> localError = "Kode ticker wajib diisi."
                        ticker.trim().length > 20 -> localError = "Kode ticker maksimal 20 karakter."
                        assetName.isBlank() -> localError = "Nama instrumen wajib diisi."
                        assetName.trim().length > 150 -> localError = "Nama instrumen maksimal 150 karakter."
                        parsedPrice == null || parsedPrice < 0.0 -> localError = "Harga pasar harus berupa angka valid (>= 0)."
                        else -> onSubmit(catId, ticker.trim(), assetName.trim(), currency, parsedPrice, isActive)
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
}

@Composable
private fun CategoryFormDialog(
    existingCategory: AssetCategoryDto?,
    isSubmitting: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (categoryName: String, description: String?) -> Unit
) {
    var name by remember { mutableStateOf(existingCategory?.categoryName ?: "") }
    var description by remember { mutableStateOf(existingCategory?.description ?: "") }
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
        title = {
            Text(
                text = if (existingCategory == null) "Tambah Kategori Aset" else "Ubah Kategori Aset",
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

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Nama Kategori (misal: ETF Syariah)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text("Deskripsi Kategori (Opsional)") },
                    maxLines = 3,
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

                    val trimmedName = name.trim()
                    when {
                        trimmedName.isBlank() -> {
                            localError = "Nama kategori aset wajib diisi."
                        }
                        trimmedName.length > 50 -> {
                            localError = "Nama kategori maksimal 50 karakter."
                        }
                        else -> {
                            onSubmit(trimmedName, description.trim().takeIf { it.isNotEmpty() })
                        }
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
}

private fun formatAssetPrice(amount: Double, currency: String): String {
    return if (currency.equals("USD", ignoreCase = true)) {
        NumberFormat.getCurrencyInstance(Locale.US).format(amount)
    } else {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(amount)
    }
}