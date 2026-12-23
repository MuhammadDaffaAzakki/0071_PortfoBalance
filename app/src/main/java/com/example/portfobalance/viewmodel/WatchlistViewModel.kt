package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.data.model.WatchlistDto
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.AssetRepository
import com.example.portfobalance.data.repository.WatchlistRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class WatchlistUiState(
    val watchlists: List<WatchlistDto> = emptyList(),
    val masterAssets: List<MasterAssetDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showAddDialog: Boolean = false,
    val editingItem: WatchlistDto? = null
)

class WatchlistViewModel(application: Application) : AndroidViewModel(application) {

    private val watchlistRepository = WatchlistRepository(
        apiService = RetrofitClient.getApiService(application)
    )
    private val assetRepository = AssetRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    var uiState by mutableStateOf(WatchlistUiState())
        private set

    private var searchJob: Job? = null

    init {
        loadWatchlists()
        loadMasterAssets()
    }

    fun loadWatchlists() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = watchlistRepository.getWatchlists(query = uiState.searchQuery)
            result.onSuccess { list ->
                uiState = uiState.copy(
                    isLoading = false,
                    watchlists = list
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun loadMasterAssets() {
        viewModelScope.launch {
            val result = assetRepository.getAssets()
            result.onSuccess { list ->
                uiState = uiState.copy(masterAssets = list)
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        uiState = uiState.copy(searchQuery = newQuery)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadWatchlists()
        }
    }

    fun addToWatchlist(
        assetId: Int,
        targetPrice: Double?,
        notes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = watchlistRepository.addWatchlist(assetId, targetPrice, notes)
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Aset berhasil ditambahkan ke watchlist.",
                    showAddDialog = false
                )
                loadWatchlists()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun updateWatchlistItem(
        watchlistId: Int,
        targetPrice: Double?,
        notes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = watchlistRepository.updateWatchlist(watchlistId, targetPrice, notes)
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Item watchlist berhasil diperbarui.",
                    editingItem = null
                )
                loadWatchlists()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun deleteWatchlistItem(
        watchlistId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = watchlistRepository.deleteWatchlist(watchlistId)
            result.onSuccess { msg ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = msg
                )
                loadWatchlists()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun openAddDialog() {
        if (uiState.masterAssets.isEmpty()) {
            loadMasterAssets()
        }
        uiState = uiState.copy(showAddDialog = true, errorMessage = null, successMessage = null)
    }

    fun closeAddDialog() {
        uiState = uiState.copy(showAddDialog = false)
    }

    fun openEditDialog(item: WatchlistDto) {
        uiState = uiState.copy(editingItem = item, errorMessage = null, successMessage = null)
    }

    fun closeEditDialog() {
        uiState = uiState.copy(editingItem = null)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }
}
