package com.example.portfobalance.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.portfobalance.data.model.AllocationTargetDto
import com.example.portfobalance.data.model.AssetCategoryDto
import com.example.portfobalance.data.model.RebalancingCategorySummaryDto
import com.example.portfobalance.data.model.TargetItemRequest
import com.example.portfobalance.ui.components.EmptyState
import com.example.portfobalance.ui.components.ErrorView
import com.example.portfobalance.viewmodel.RebalancingViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RebalancingScreen(
    onNavigateBack: () -> Unit,
    viewModel: RebalancingViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { err ->
            if (!uiState.showTargetDialog && uiState.summary != null) {
                snackbarHostState.showSnackbar(err)
                viewModel.clearMessages()
            }
        }
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Target Alokasi & Rebalancing") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadAll() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Segarkan")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openTargetDialog() }
            ) {
                Icon(imageVector = Icons.Default.Tune, contentDescription = "Atur Target")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading && uiState.summary == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.errorMessage != null && uiState.summary == null) {
                ErrorView(
                    message = uiState.errorMessage ?: "Terjadi kesalahan",
                    onRetry = { viewModel.loadAll() }
                )
            } else {
                val summary = uiState.summary
                val rate = uiState.exchangeRate

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        // Exchange Rate Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kurs Real-Time (Frankfurter)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (rate?.isFallback == true) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "Fallback",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val formattedRate = currencyFormat.format(rate?.rate ?: 15500.0)
                                val rawDate = rate?.date ?: "-"
                                val formattedDate = try {
                                    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.US)
                                    val d = parser.parse(rawDate.take(10))
                                    if (d != null) formatter.format(d) else rawDate
                                } catch (_: Exception) {
                                    rawDate
                                }
                                Text(
                                    text = "1 USD = $formattedRate ($formattedDate)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (rate?.isFallback == true) {
                                    Text(
                                        text = "kurs terakhir (offline/fallback)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    // Incomplete Target Warning Banner
                    if (summary != null && (!summary.isTargetComplete || !summary.notes.isNullOrEmpty())) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Perhatian: Target Alokasi Belum 100%",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val msg = summary.notesJoined ?: "Total target alokasi belum mencapai 100%. Harap lengkapi target alokasi hingga 100% untuk melihat rekomendasi rebalancing."
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    item {
                        // Total Portfolio Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Total Nilai Portofolio",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val totalVal = if ((summary?.totalPortfolioIdr ?: 0.0) > 0.0) summary!!.totalPortfolioIdr else summary?.totalPortfolioValueIdr ?: 0.0
                                Text(
                                    text = currencyFormat.format(totalVal),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kas: ${currencyFormat.format(summary?.totalCashIdr ?: 0.0)} • Aset: ${currencyFormat.format(summary?.totalAssetsIdr ?: 0.0)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { viewModel.openTargetDialog() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(text = "Atur Target Alokasi")
                                }
                            }
                        }
                    }

                    // Donut Chart Card (Canvas)
                    if (summary != null && summary.totalPortfolioValueIdr > 0.0 && summary.categories.isNotEmpty()) {
                        item {
                            RebalancingDonutChart(
                                categories = summary.categories,
                                totalPortfolio = summary.totalPortfolioValueIdr
                            )
                        }
                    }

                    item {
                        Text(
                            text = "Rekomendasi Rebalancing per Kategori",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    if (summary?.categories.isNullOrEmpty()) {
                        item {
                            EmptyState(
                                title = "Belum Ada Target Alokasi",
                                description = "Atur target persentase alokasi kategori aset Anda untuk melihat rekomendasi rebalancing.",
                                actionLabel = "Atur Target Sekarang",
                                onActionClick = { viewModel.openTargetDialog() }
                            )
                        }
                    } else {
                        items(summary!!.categories) { cat ->
                            RebalancingCategoryCard(cat = cat, currencyFormat = currencyFormat, isComplete = summary.isTargetComplete)
                        }
                    }

                    item {
                        Text(
                            text = "Disclaimer: Nilai dan saran rebalancing dihitung dari input manual, bersifat indikatif, dan bukan nasihat investasi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            if (uiState.showTargetDialog) {
                TargetAllocationDialog(
                    categories = uiState.categories,
                    existingTargets = uiState.targets,
                    isSubmitting = uiState.isSubmitting,
                    serverError = uiState.errorMessage,
                    onClearServerError = { viewModel.clearMessages() },
                    onDismiss = {
                        viewModel.clearMessages()
                        viewModel.closeTargetDialog()
                    },
                    onSave = { targets ->
                        viewModel.clearMessages()
                        viewModel.saveTargets(targets)
                    }
                )
            }
        }
    }
}

@Composable
fun RebalancingDonutChart(
    categories: List<RebalancingCategorySummaryDto>,
    totalPortfolio: Double
) {
    if (totalPortfolio <= 0.0 || categories.isEmpty()) return

    val colors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFF388E3C), // Green
        Color(0xFFF57C00), // Orange
        Color(0xFF7B1FA2), // Purple
        Color(0xFF0097A7), // Cyan
        Color(0xFFE64A19), // Deep Orange
        Color(0xFF5D4037)  // Brown
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Komposisi Alokasi Aktual",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    var startAngle = -90f
                    val strokeWidth = 36f

                    categories.forEachIndexed { index, cat ->
                        if (cat.actualPercentage > 0.0) {
                            val sweepAngle = ((cat.actualPercentage / 100.0) * 360.0).toFloat()
                            val color = colors[index % colors.size]
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweepAngle
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Aktual", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "Portofolio", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEachIndexed { index, cat ->
                    if (cat.actualPercentage > 0.0) {
                        val color = colors[index % colors.size]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(12.dp),
                                    shape = RoundedCornerShape(3.dp),
                                    color = color
                                ) {}
                                Text(
                                    text = cat.categoryName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f", cat.actualPercentage)}%",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RebalancingCategoryCard(
    cat: RebalancingCategorySummaryDto,
    currencyFormat: NumberFormat,
    isComplete: Boolean
) {
    val statusText = if (!isComplete || cat.action.uppercase() == "BELUM_LENGKAP") {
        cat.status ?: cat.statusSrs ?: "Target belum 100%"
    } else {
        cat.status ?: cat.statusSrs ?: when (cat.action.uppercase()) {
            "BELI" -> "Kekurangan"
            "JUAL" -> "Kelebihan"
            else -> "Seimbang"
        }
    }

    val statusColor = when (statusText.lowercase()) {
        "kekurangan" -> Color(0xFF2E7D32) // Green
        "kelebihan" -> Color(0xFFC62828) // Red
        "seimbang" -> Color(0xFF1976D2) // Blue
        else -> Color(0xFFF57C00) // Orange
    }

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
                Text(
                    text = cat.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val progress = (cat.actualPercentage / 100f).coerceIn(0.0, 1.0).toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Aktual: ${String.format(Locale.getDefault(), "%.1f", cat.actualPercentage)}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Target: ${String.format(Locale.getDefault(), "%.1f", cat.targetPercentage)}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                val driftSign = if (cat.driftPercentage >= 0) "+" else ""
                Text(
                    text = "Drift: $driftSign${String.format(Locale.getDefault(), "%.1f", cat.driftPercentage)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (kotlin.math.abs(cat.driftPercentage) > 1.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Nilai Aktual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = currencyFormat.format(cat.actualValueIdr), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Nilai Target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val targetValStr = cat.targetValueIdr?.let { currencyFormat.format(it) } ?: "-"
                    Text(text = targetValStr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val diffText = if (!isComplete || cat.action.uppercase() == "BELUM_LENGKAP") {
                "Saran penyesuaian disembunyikan sampai total target 100%."
            } else {
                val amt = cat.adjustmentAmountIdr ?: cat.differenceIdr?.let { kotlin.math.abs(it) } ?: 0.0
                when (statusText.lowercase()) {
                    "kekurangan" -> "Rekomendasi Tambah (Beli): ${currencyFormat.format(amt)}"
                    "kelebihan" -> "Rekomendasi Kurangi (Jual): ${currencyFormat.format(amt)}"
                    else -> "Portofolio sudah seimbang (Sesuai toleransi ±1%)."
                }
            }
            Text(
                text = diffText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = statusColor
            )
        }
    }
}

@Composable
fun TargetAllocationDialog(
    categories: List<AssetCategoryDto>,
    existingTargets: List<AllocationTargetDto>,
    isSubmitting: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (List<TargetItemRequest>) -> Unit
) {
    val targetMap = remember {
        mutableStateMapOf<Int, String>().apply {
            categories.forEach { cat ->
                val existing = existingTargets.find { it.categoryId == cat.categoryId }
                put(cat.categoryId, existing?.targetPercentage?.toString() ?: "0")
            }
        }
    }

    var localError by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    val totalPercentage = categories.sumOf { cat ->
        targetMap[cat.categoryId]?.toDoubleOrNull() ?: 0.0
    }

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
        title = { Text(text = "Atur Target Alokasi Portofolio") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Tentukan persentase target untuk setiap kategori aset. Toleransi drift tetap sebesar ±1 poin persentase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val isOver = totalPercentage > 100.0
                Surface(
                    color = if (isOver) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Total Target Alokasi:", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", totalPercentage)}% / 100%",
                            fontWeight = FontWeight.Bold,
                            color = if (isOver) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                        )
                    }
                }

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

                categories.forEach { cat ->
                    val tVal = targetMap[cat.categoryId] ?: "0"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = cat.categoryName, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = tVal,
                                onValueChange = { input ->
                                    targetMap[cat.categoryId] = input
                                    localError = null
                                    onClearServerError()
                                },
                                label = { Text("Target (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onClearServerError()
                    localError = null

                    val requests = mutableListOf<TargetItemRequest>()
                    var isValid = true

                    for (cat in categories) {
                        val t = targetMap[cat.categoryId]?.toDoubleOrNull()
                        if (t == null || t < 0.0 || t > 100.0) {
                            isValid = false
                            localError = "Target untuk ${cat.categoryName} harus antara 0 - 100."
                            break
                        }
                        requests.add(TargetItemRequest(categoryId = cat.categoryId, targetPercentage = t, driftTolerance = 1.0))
                    }

                    if (isValid && totalPercentage > 100.0) {
                        isValid = false
                        localError = "Total target alokasi tidak boleh melebihi 100% (saat ini ${String.format(Locale.getDefault(), "%.1f", totalPercentage)}%)."
                    }

                    if (isValid) {
                        localError = null
                        onSave(requests)
                    }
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
