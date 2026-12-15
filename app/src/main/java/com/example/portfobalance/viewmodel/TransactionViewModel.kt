package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.model.AssetCategoryDto
import com.example.portfobalance.data.model.HoldingDto
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.data.model.TransactionDto
import com.example.portfobalance.data.model.TransactionRequest
import com.example.portfobalance.data.model.WalletDto
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.AssetRepository
import com.example.portfobalance.data.repository.TransactionRepository
import com.example.portfobalance.data.repository.WalletRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TransactionUiState(
    val transactions: List<TransactionDto> = emptyList(),
    val holdings: List<HoldingDto> = emptyList(),
    val wallets: List<WalletDto> = emptyList(),
    val assets: List<MasterAssetDto> = emptyList(),
    val categories: List<AssetCategoryDto> = emptyList(),
    val selectedTransaction: TransactionDto? = null,
    val searchQuery: String = "",
    val selectedType: String? = null,
    val selectedWalletId: Int? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.getApiService(application)
    private val transactionRepository = TransactionRepository(apiService)
    private val walletRepository = WalletRepository(apiService)
    private val assetRepository = AssetRepository(apiService)

    var uiState by mutableStateOf(TransactionUiState())
        private set

    private var searchJob: Job? = null

    init {
        loadAllData()
    }

    fun loadAllData() {
        loadTransactions()
        loadHoldings()
        loadReferenceData()
    }

    fun loadReferenceData() {
        viewModelScope.launch {
            walletRepository.getWallets(query = null, currency = null).onSuccess { list ->
                uiState = uiState.copy(wallets = list)
            }
            assetRepository.getAssets(query = null, categoryId = null, currency = null).onSuccess { list ->
                uiState = uiState.copy(assets = list)
            }
            assetRepository.getCategories(query = null).onSuccess { list ->
                uiState = uiState.copy(categories = list)
            }
        }
    }

    fun createCustomAsset(
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        onSuccess: (MasterAssetDto) -> Unit
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = assetRepository.createAsset(
                categoryId = categoryId,
                ticker = ticker,
                assetName = assetName,
                currency = currency,
                currentPrice = currentPrice,
                isActive = true
            )
            result.onSuccess { created ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    assets = uiState.assets + created,
                    successMessage = "Instrumen kustom ${created.ticker} berhasil ditambahkan."
                )
                loadReferenceData()
                onSuccess(created)
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun loadTransactions() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = transactionRepository.getTransactions(
                query = uiState.searchQuery,
                type = uiState.selectedType,
                walletId = uiState.selectedWalletId
            )
            result.onSuccess { list ->
                uiState = uiState.copy(
                    isLoading = false,
                    transactions = list
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun loadHoldings() {
        viewModelScope.launch {
            transactionRepository.getHoldings().onSuccess { list ->
                uiState = uiState.copy(holdings = list)
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        uiState = uiState.copy(searchQuery = newQuery)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadTransactions()
        }
    }

    fun onTypeFilterChange(type: String?) {
        val nextType = if (uiState.selectedType == type) null else type
        uiState = uiState.copy(selectedType = nextType)
        loadTransactions()
    }

    fun onWalletFilterChange(walletId: Int?) {
        val nextWallet = if (uiState.selectedWalletId == walletId) null else walletId
        uiState = uiState.copy(selectedWalletId = nextWallet)
        loadTransactions()
    }

    fun selectTransaction(transaction: TransactionDto) {
        uiState = uiState.copy(selectedTransaction = transaction)
    }

    fun clearSelectedTransaction() {
        uiState = uiState.copy(selectedTransaction = null)
    }

    fun createTransaction(
        walletId: Int,
        assetId: Int,
        transactionType: String,
        units: Double,
        pricePerUnit: Double,
        fee: Double,
        totalAmount: Double? = null,
        transactionDate: String? = null,
        notes: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val request = TransactionRequest(
                walletId = walletId,
                assetId = assetId,
                transactionType = transactionType.uppercase(),
                units = units,
                pricePerUnit = pricePerUnit,
                fee = fee,
                totalAmount = totalAmount,
                transactionDate = transactionDate?.trim()?.takeIf { it.isNotEmpty() },
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            val result = transactionRepository.createTransaction(request)
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Transaksi berhasil dicatat & saldo dompet diperbarui."
                )
                loadAllData()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun updateTransaction(
        transactionId: Int,
        walletId: Int,
        assetId: Int,
        transactionType: String,
        units: Double,
        pricePerUnit: Double,
        fee: Double,
        totalAmount: Double? = null,
        transactionDate: String? = null,
        notes: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val request = TransactionRequest(
                walletId = walletId,
                assetId = assetId,
                transactionType = transactionType.uppercase(),
                units = units,
                pricePerUnit = pricePerUnit,
                fee = fee,
                totalAmount = totalAmount,
                transactionDate = transactionDate?.trim()?.takeIf { it.isNotEmpty() },
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            val result = transactionRepository.updateTransaction(transactionId, request)
            result.onSuccess { updated ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedTransaction = updated,
                    successMessage = "Transaksi berhasil diperbarui."
                )
                loadAllData()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun deleteTransaction(
        transactionId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = transactionRepository.deleteTransaction(transactionId)
            result.onSuccess { msg ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedTransaction = null,
                    successMessage = msg
                )
                loadAllData()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }
}