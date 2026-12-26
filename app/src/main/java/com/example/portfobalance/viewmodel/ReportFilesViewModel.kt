package com.example.portfobalance.viewmodel

import android.app.Application
import android.net.Uri
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReportFileItem(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val lastModified: Date,
    val type: String
)

data class ReportFilesUiState(
    val files: List<ReportFileItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val viewingFileName: String? = null,
    val viewingFileContentText: String? = null,
    val viewingFileContentCsvRows: List<List<String>>? = null
)

class ReportFilesViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(ReportFilesUiState())
        private set

    init {
        loadReportFiles()
    }

    fun loadReportFiles() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = withContext(Dispatchers.IO) {
                try {
                    val app = getApplication<Application>()
                    val reportsDir = File(app.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "reports")
                        .takeIf { it.exists() }
                        ?: File(app.filesDir, "reports").apply { if (!exists()) mkdirs() }

                    val list = reportsDir.listFiles()?.filter { it.isFile && (it.name.endsWith(".csv", true) || it.name.endsWith(".txt", true)) }
                        ?.map { file ->
                            val type = if (file.name.contains("mutasi", true)) "Mutasi Transaksi" else "Rekap Portofolio"
                            ReportFileItem(
                                file = file,
                                name = file.name,
                                sizeBytes = file.length(),
                                lastModified = Date(file.lastModified()),
                                type = type
                            )
                        }?.sortedByDescending { it.lastModified } ?: emptyList()

                    Result.success(list)
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            result.onSuccess { items ->
                uiState = uiState.copy(isLoading = false, files = items)
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Gagal memuat daftar file.")
            }
        }
    }

    fun deleteFile(file: File) {
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                try {
                    if (file.exists()) file.delete() else false
                } catch (_: Exception) {
                    false
                }
            }
            if (success) {
                uiState = uiState.copy(successMessage = "File ${file.name} berhasil dihapus.")
                loadReportFiles()
            } else {
                uiState = uiState.copy(errorMessage = "Gagal menghapus file.")
            }
        }
    }

    fun openAndValidateFile(file: File) {
        viewModelScope.launch {
            val validationResult = withContext(Dispatchers.IO) {
                validateAndRead(file.absolutePath, file.name, file.readBytes())
            }
            validationResult.onSuccess { (text, csvRows) ->
                uiState = uiState.copy(
                    viewingFileName = file.name,
                    viewingFileContentText = text,
                    viewingFileContentCsvRows = csvRows,
                    errorMessage = null
                )
            }.onFailure { err ->
                uiState = uiState.copy(errorMessage = err.localizedMessage)
            }
        }
    }

    fun openAndValidateUri(uri: Uri) {
        viewModelScope.launch {
            val validationResult = withContext(Dispatchers.IO) {
                try {
                    val app = getApplication<Application>()
                    val contentResolver = app.contentResolver
                    val fileName = uri.lastPathSegment ?: "external_file.txt"
                    
                    val inputStream = contentResolver.openInputStream(uri)
                        ?: return@withContext Result.failure<Pair<String?, List<List<String>>?>>(Exception("Gagal membuka file dari URI."))
                    
                    val bytes = inputStream.use { it.readBytes() }
                    validateAndRead(null, fileName, bytes)
                } catch (e: Exception) {
                    Result.failure<Pair<String?, List<List<String>>?>>(e)
                }
            }
            validationResult.onSuccess { (text, csvRows) ->
                uiState = uiState.copy(
                    viewingFileName = "External File",
                    viewingFileContentText = text,
                    viewingFileContentCsvRows = csvRows,
                    errorMessage = null
                )
            }.onFailure { err ->
                uiState = uiState.copy(errorMessage = err.localizedMessage)
            }
        }
    }

    private fun validateAndRead(path: String?, name: String, bytes: ByteArray): Result<Pair<String?, List<List<String>>?>> {
        // 1. Validate Extension
        val ext = name.substringAfterLast('.', "").lowercase()
        if (ext != "csv" && ext != "txt") {
            return Result.failure(Exception("Format file tidak didukung. Hanya file .csv dan .txt yang diizinkan."))
        }

        // 2. Validate Size (Max 5 MB)
        val maxSize = 5 * 1024 * 1024L
        if (bytes.size > maxSize) {
            return Result.failure(Exception("Ukuran file terlalu besar (maksimal 5 MB)."))
        }

        // 3. Validate Strict UTF-8 Encoding
        val decoder = StandardCharsets.UTF_8.newDecoder()
        decoder.onMalformedInput(CodingErrorAction.REPORT)
        decoder.onUnmappableCharacter(CodingErrorAction.REPORT)

        val text: String
        try {
            val byteBuffer = java.nio.ByteBuffer.wrap(bytes)
            val charBuffer = decoder.decode(byteBuffer)
            text = charBuffer.toString()
        } catch (e: Exception) {
            return Result.failure(Exception("File tidak valid atau rusak (bukan format teks UTF-8 yang benar)."))
        }

        // 4. Parse if CSV
        if (ext == "csv") {
            val rows = parseCsv(text)
            return Result.success(Pair(null, rows))
        } else {
            return Result.success(Pair(text, null))
        }
    }

    private fun parseCsv(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val lines = text.lines()
        for (line in lines) {
            if (line.isBlank()) continue
            val row = mutableListOf<String>()
            var inQuotes = false
            val curVal = StringBuilder()
            var i = 0
            while (i < line.length) {
                val c = line[i]
                when {
                    c == '"' -> {
                        if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                            curVal.append('"')
                            i++
                        } else {
                            inQuotes = !inQuotes
                        }
                    }
                    c == ',' && !inQuotes -> {
                        row.add(curVal.toString().trim())
                        curVal.setLength(0)
                    }
                    else -> {
                        curVal.append(c)
                    }
                }
                i++
            }
            row.add(curVal.toString().trim())
            rows.add(row)
        }
        return rows
    }

    fun closeViewer() {
        uiState = uiState.copy(viewingFileName = null, viewingFileContentText = null, viewingFileContentCsvRows = null)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }
}
