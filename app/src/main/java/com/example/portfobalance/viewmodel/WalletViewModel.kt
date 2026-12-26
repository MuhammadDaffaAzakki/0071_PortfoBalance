package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.model.WalletDto
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.WalletRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class WalletUiState(
    val wallets: List<WalletDto> = emptyList(),
    val selectedWallet: WalletDto? = null,
    val searchQuery: String = "",
    val selectedCurrency: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class WalletViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WalletRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    var uiState by mutableStateOf(WalletUiState())
        private set

    private var searchJob: Job? = null

    init {
        loadWallets()
    }

    fun loadWallets() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.getWallets(
                query = uiState.searchQuery,
                currency = uiState.selectedCurrency
            )
            result.onSuccess { list ->
                uiState = uiState.copy(
                    isLoading = false,
                    wallets = list
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        uiState = uiState.copy(searchQuery = newQuery)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L) // Debounce 300 ms sesuai REQ-22
            loadWallets()
        }
    }

    fun onCurrencyFilterChange(currency: String?) {
        val nextCurrency = if (uiState.selectedCurrency == currency) null else currency
        uiState = uiState.copy(selectedCurrency = nextCurrency)
        loadWallets()
    }

    fun loadWalletDetail(walletId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.getWalletById(walletId)
            result.onSuccess { wallet ->
                uiState = uiState.copy(
                    isLoading = false,
                    selectedWallet = wallet
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun createWallet(
        walletName: String,
        platformName: String,
        currency: String,
        balance: Double,
        notes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.createWallet(
                walletName = walletName,
                platformName = platformName,
                currency = currency,
                balance = balance,
                notes = notes
            )
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Dompet sekuritas berhasil ditambahkan."
                )
                loadWallets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun updateWallet(
        walletId: Int,
        walletName: String,
        platformName: String,
        currency: String,
        balance: Double,
        notes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.updateWallet(
                walletId = walletId,
                walletName = walletName,
                platformName = platformName,
                currency = currency,
                balance = balance,
                notes = notes
            )
            result.onSuccess { updated ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedWallet = updated,
                    successMessage = "Data dompet berhasil diperbarui."
                )
                loadWallets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun deleteWallet(
        walletId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.deleteWallet(walletId)
            result.onSuccess { msg ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedWallet = null,
                    successMessage = msg
                )
                loadWallets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    suspend fun hasTransactions(walletId: Int): Boolean {
        return repository.hasTransactions(walletId)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun clearSelectedWallet() {
        uiState = uiState.copy(selectedWallet = null)
    }
}