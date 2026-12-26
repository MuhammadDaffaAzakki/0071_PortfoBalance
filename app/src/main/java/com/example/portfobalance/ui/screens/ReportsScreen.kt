package com.example.portfobalance.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.portfobalance.viewmodel.ReportsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToReportFiles: () -> Unit,
    viewModel: ReportsViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            showSuccessDialog = true
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Ekspor Laporan Keuangan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToReportFiles) {
                        Icon(imageVector = Icons.Default.FolderOpen, contentDescription = "Buka File Laporan")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Pilih Jenis Laporan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = uiState.reportType == "mutasi_transaksi",
                    onClick = { viewModel.onReportTypeChange("mutasi_transaksi") },
                    label = { Text("Mutasi Transaksi") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = uiState.reportType == "rekap_portofolio",
                    onClick = { viewModel.onReportTypeChange("rekap_portofolio") },
                    label = { Text("Rekap Portofolio") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (uiState.reportType == "mutasi_transaksi") {
                Text(
                    text = "Rentang Tanggal Mutasi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = formatDateForUi(uiState.startDate),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal Mulai") },
                        trailingIcon = {
                            IconButton(onClick = { showStartPicker = true }) {
                                Icon(imageVector = Icons.Default.DateRange, contentDescription = null)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = formatDateForUi(uiState.endDate),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal Selesai") },
                        trailingIcon = {
                            IconButton(onClick = { showEndPicker = true }) {
                                Icon(imageVector = Icons.Default.DateRange, contentDescription = null)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }

            Text(
                text = "Format File Ekspor",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = uiState.fileFormat == "csv",
                    onClick = { viewModel.onFileFormatChange("csv") },
                    label = { Text("Format .CSV (Tabel)") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = uiState.fileFormat == "txt",
                    onClick = { viewModel.onFileFormatChange("txt") },
                    label = { Text("Format .TXT (Teks)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.exportReport() },
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.padding(4.dp), strokeWidth = 2.dp)
                } else {
                    Icon(imageVector = Icons.Default.SaveAlt, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(text = "Ekspor Laporan Sekarang", fontWeight = FontWeight.SemiBold)
                }
            }

            OutlinedButton(
                onClick = onNavigateToReportFiles,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.FolderOpen, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(text = "Lihat Daftar File Laporan Lokal")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text(text = "Ekspor Berhasil") },
            text = {
                Column {
                    Text(text = "File laporan Anda berhasil disimpan di penyimpanan lokal aplikasi.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = uiState.exportedFilePath ?: "", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onNavigateToReportFiles()
                    }
                ) {
                    Text(text = "Buka Daftar File")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text(text = "Tutup")
                }
            }
        )
    }

    if (showStartPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = parseDateToUtcMillis(uiState.startDate))
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val newStart = formatUtcMillisToDate(millis)
                            if (newStart <= uiState.endDate) {
                                viewModel.onDateRangeChange(newStart, uiState.endDate)
                            }
                        }
                        showStartPicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Batal") } }
        ) {
            DatePicker(state = state)
        }
    }

    if (showEndPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = parseDateToUtcMillis(uiState.endDate))
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val newEnd = formatUtcMillisToDate(millis)
                            if (newEnd >= uiState.startDate) {
                                viewModel.onDateRangeChange(uiState.startDate, newEnd)
                            }
                        }
                        showEndPicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Batal") } }
        ) {
            DatePicker(state = state)
        }
    }
}

private fun formatDateForUi(yyyyMMdd: String): String {
    return try {
        val p = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val f = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        val d = p.parse(yyyyMMdd)
        if (d != null) f.format(d) else yyyyMMdd
    } catch (_: Exception) {
     yyyyMMdd
    }
}

private fun parseDateToUtcMillis(dateString: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(dateString.take(10))?.time
    } catch (_: Exception) {
        null
    }
}

private fun formatUtcMillisToDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}
