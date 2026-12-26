package com.example.portfobalance.viewmodel

import android.app.Application
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.model.HoldingDto
import com.example.portfobalance.data.model.RebalancingSummaryDto
import com.example.portfobalance.data.model.TransactionDto
import com.example.portfobalance.data.model.WalletDto
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.RebalancingRepository
import com.example.portfobalance.data.repository.TransactionRepository
import com.example.portfobalance.data.repository.WalletRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReportsUiState(
    val reportType: String = "mutasi_transaksi", // mutasi_transaksi or rekap_portofolio
    val fileFormat: String = "csv", // csv or txt
    val startDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000)),
    val endDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
    val isSubmitting: Boolean = false,
    val successMessage: String? = null,
    val exportedFilePath: String? = null,
    val errorMessage: String? = null
)

class ReportsViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.getApiService(application)
    private val transactionRepository = TransactionRepository(apiService)
    private val walletRepository = WalletRepository(apiService)
    private val rebalancingRepository = RebalancingRepository(apiService)

    var uiState by mutableStateOf(ReportsUiState())
        private set

    fun onReportTypeChange(type: String) {
        uiState = uiState.copy(reportType = type, errorMessage = null, successMessage = null)
    }

    fun onFileFormatChange(format: String) {
        uiState = uiState.copy(fileFormat = format, errorMessage = null, successMessage = null)
    }

    fun onDateRangeChange(start: String, end: String) {
        uiState = uiState.copy(startDate = start, endDate = end, errorMessage = null, successMessage = null)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun exportReport(onSuccess: (String) -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)

            val result = withContext(Dispatchers.IO) {
                try {
                    val app = getApplication<Application>()
                    val reportsDir = File(app.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "reports")
                        .takeIf { it.exists() || it.mkdirs() }
                        ?: File(app.filesDir, "reports").apply { if (!exists()) mkdirs() }

                    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                    val fileName = "portfobalance_${uiState.reportType}_$timeStamp.${uiState.fileFormat}"
                    val targetFile = File(reportsDir, fileName)
                    val tempFile = File(reportsDir, "$fileName.tmp")

                    if (uiState.reportType == "mutasi_transaksi") {
                        generateMutasiReport(tempFile, uiState.fileFormat, uiState.startDate, uiState.endDate)
                    } else {
                        generateRekapReport(tempFile, uiState.fileFormat)
                    }

                    if (tempFile.exists() && tempFile.length() > 0) {
                        if (targetFile.exists()) targetFile.delete()
                        tempFile.renameTo(targetFile)
                        Result.success(targetFile.absolutePath)
                    } else {
                        if (tempFile.exists()) tempFile.delete()
                        Result.failure(Exception("Gagal menulis file laporan (kosong)."))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            result.onSuccess { path ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    exportedFilePath = path,
                    successMessage = "Laporan berhasil diekspor ke:\n$path"
                )
                onSuccess(path)
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.localizedMessage ?: "Gagal mengekspor laporan."
                )
            }
        }
    }

    private suspend fun generateMutasiReport(file: File, format: String, start: String, end: String) {
        val txResult = transactionRepository.getTransactions()
        val transactions: List<TransactionDto> = txResult.getOrNull()?.filter { tx ->
            val date = tx.transactionDate.take(10)
            date >= start && date <= end
        }?.sortedByDescending { it.transactionDate } ?: emptyList()

        FileOutputStream(file).use { fos ->
            if (format.equals("csv", ignoreCase = true)) {
                val header = "tanggal,jenis,dompet,aset,unit,harga,biaya,total,catatan\n"
                fos.write(header.toByteArray(StandardCharsets.UTF_8))

                for (tx in transactions) {
                    val row = listOf(
                        escapeCsv(tx.transactionDate.take(10)),
                        escapeCsv(tx.transactionType),
                        escapeCsv(tx.walletName),
                        escapeCsv(tx.ticker),
                        escapeCsv(tx.units.toString()),
                        escapeCsv(tx.pricePerUnit.toString()),
                        escapeCsv(tx.fee.toString()),
                        escapeCsv(tx.totalAmount.toString()),
                        escapeCsv(tx.notes ?: "")
                    ).joinToString(",") + "\n"
                    fos.write(row.toByteArray(StandardCharsets.UTF_8))
                }
            } else {
                val sb = StringBuilder()
                sb.append("========================================\n")
                sb.append("      LAPORAN MUTASI TRANSAKSI\n")
                sb.append("      Periode: $start s.d. $end\n")
                sb.append("========================================\n\n")

                if (transactions.isEmpty()) {
                    sb.append("Tidak ada transaksi dalam rentang tanggal tersebut.\n")
                } else {
                    transactions.forEachIndexed { index, tx ->
                        sb.append("Transaksi #${index + 1}\n")
                        sb.append(" - Tanggal : ${tx.transactionDate.take(10)}\n")
                        sb.append(" - Jenis   : ${tx.transactionType}\n")
                        sb.append(" - Dompet  : ${tx.walletName}\n")
                        sb.append(" - Aset    : ${tx.ticker} (${tx.assetName})\n")
                        if (tx.transactionType != "DIVIDEND") {
                            sb.append(" - Unit    : ${tx.units}\n")
                            sb.append(" - Harga   : ${tx.pricePerUnit} ${tx.currency}\n")
                        }
                        sb.append(" - Biaya   : ${tx.fee} ${tx.currency}\n")
                        sb.append(" - Total   : ${tx.totalAmount} ${tx.currency}\n")
                        if (!tx.notes.isNullOrBlank()) {
                            sb.append(" - Catatan : ${tx.notes}\n")
                        }
                        sb.append("----------------------------------------\n")
                    }
                }
                fos.write(sb.toString().toByteArray(StandardCharsets.UTF_8))
            }
        }
    }

    private suspend fun generateRekapReport(file: File, format: String) {
        val walletsResult = walletRepository.getWallets()
        val holdingsResult = transactionRepository.getHoldings()
        val summaryResult = rebalancingRepository.getRebalancingSummary()
        val rateResult = rebalancingRepository.getExchangeRate()

        val wallets: List<WalletDto> = walletsResult.getOrNull() ?: emptyList()
        val holdings: List<HoldingDto> = holdingsResult.getOrNull() ?: emptyList()
        val summary: RebalancingSummaryDto? = summaryResult.getOrNull()
        val rate = rateResult.getOrNull()

        FileOutputStream(file).use { fos ->
            if (format.equals("csv", ignoreCase = true)) {
                val sb = StringBuilder()
                sb.append("# REKAP PORTOFOLIO DAN KAS\n")
                sb.append("# Kurs USD->IDR: ${rate?.rate ?: 0.0} (Tanggal: ${rate?.date ?: "-"})\n")
                sb.append("kategori,nama_item,detail_atau_ticker,jumlah_atau_unit,nilai_idr\n")

                wallets.forEach { w ->
                    sb.append(escapeCsv("DOMPET") + "," + escapeCsv(w.walletName) + "," + escapeCsv(w.platformName) + "," + escapeCsv(w.currency) + "," + escapeCsv(w.balance.toString()) + "\n")
                }
                holdings.forEach { h ->
                    val valIdr = if (h.currency.equals("USD", true)) h.marketValue * (rate?.rate ?: 16000.0) else h.marketValue
                    sb.append(escapeCsv("HOLDING") + "," + escapeCsv(h.assetName) + "," + escapeCsv(h.ticker) + "," + escapeCsv(h.totalUnits.toString()) + "," + escapeCsv(valIdr.toString()) + "\n")
                }
                summary?.allocations?.forEach { cat ->
                    sb.append(escapeCsv("ALOKASI") + "," + escapeCsv(cat.categoryName) + "," + escapeCsv("${cat.actualPercentage}%") + "," + escapeCsv("Target ${cat.targetPercentage}%") + "," + escapeCsv(cat.actualValueIdr.toString()) + "\n")
                }
                fos.write(sb.toString().toByteArray(StandardCharsets.UTF_8))
            } else {
                val sb = StringBuilder()
                sb.append("========================================\n")
                sb.append("          REKAP PORTOFOLIO KEUANGAN\n")
                sb.append("========================================\n")
                sb.append("Tanggal Cetak: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())}\n")
                sb.append("Kurs USD->IDR: ${rate?.rate ?: 0.0} (Tgl: ${rate?.date ?: "-"})\n")
                sb.append("Total Portofolio: Rp ${summary?.totalPortfolioValueIdr ?: 0.0}\n\n")

                sb.append("--- 1. SALDO KAS DOMPET SEKURITAS ---\n")
                if (wallets.isEmpty()) {
                    sb.append("Belum ada dompet terdaftar.\n")
                } else {
                    wallets.forEach { w ->
                        sb.append(" • ${w.walletName} (${w.platformName}): ${w.balance} ${w.currency}\n")
                    }
                }

                sb.append("\n--- 2. POSISI KEPEMILIKAN ASET (HOLDINGS) ---\n")
                if (holdings.isEmpty()) {
                    sb.append("Belum ada posisi aset.\n")
                } else {
                    holdings.forEach { h ->
                        sb.append(" • ${h.ticker} - ${h.assetName}: ${h.totalUnits} unit (Avg: ${h.averageBuyPrice} ${h.currency})\n")
                    }
                }

                sb.append("\n--- 3. REKAP ALOKASI KATEGORI ---\n")
                summary?.allocations?.forEach { cat ->
                    sb.append(" • ${cat.categoryName}: Aktual ${cat.actualPercentage}% (Target ${cat.targetPercentage}%) — Rp ${cat.actualValueIdr}\n")
                }
                sb.append("========================================\n")

                fos.write(sb.toString().toByteArray(StandardCharsets.UTF_8))
            }
        }
    }

    private fun escapeCsv(value: String): String {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            val escaped = value.replace("\"", "\"\"")
            return "\"$escaped\""
        }
        return value
    }
}
