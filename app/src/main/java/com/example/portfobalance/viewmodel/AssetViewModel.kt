package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.model.AssetCategoryDto
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.AssetRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AssetUiState(
    val categories: List<AssetCategoryDto> = emptyList(),
    val assets: List<MasterAssetDto> = emptyList(),
    val selectedAsset: MasterAssetDto? = null,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val selectedCurrency: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AssetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AssetRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    var uiState by mutableStateOf(AssetUiState())
        private set

    private var searchJob: Job? = null

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        loadCategories()
        loadAssets()
    }

    fun loadCategories(query: String? = null) {
        viewModelScope.launch {
            val result = repository.getCategories(query)
            result.onSuccess { list ->
                uiState = uiState.copy(categories = list)
            }.onFailure { error ->
                uiState = uiState.copy(errorMessage = error.message)
            }
        }
    }

    fun loadAssets() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.getAssets(
                query = uiState.searchQuery,
                categoryId = uiState.selectedCategoryId,
                currency = uiState.selectedCurrency
            )
            result.onSuccess { list ->
                uiState = uiState.copy(
                    isLoading = false,
                    assets = list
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
            delay(300L)
            loadAssets()
        }
    }

    fun onCategoryFilterChange(categoryId: Int?) {
        val nextCategory = if (uiState.selectedCategoryId == categoryId) null else categoryId
        uiState = uiState.copy(selectedCategoryId = nextCategory)
        loadAssets()
    }

    fun onCurrencyFilterChange(currency: String?) {
        val nextCurrency = if (uiState.selectedCurrency == currency) null else currency
        uiState = uiState.copy(selectedCurrency = nextCurrency)
        loadAssets()
    }

    fun selectAsset(asset: MasterAssetDto) {
        uiState = uiState.copy(selectedAsset = asset)
    }

    fun clearSelectedAsset() {
        uiState = uiState.copy(selectedAsset = null)
    }

    // ==================== CRUD KATEGORI ASET ====================

    fun createCategory(
        categoryName: String,
        description: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.createCategory(categoryName, description)
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Kategori aset berhasil ditambahkan."
                )
                loadCategories()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun updateCategory(
        categoryId: Int,
        categoryName: String,
        description: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.updateCategory(categoryId, categoryName, description)
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Kategori aset berhasil diperbarui."
                )
                loadCategories()
                loadAssets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun deleteCategory(
        categoryId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.deleteCategory(categoryId)
            result.onSuccess { msg ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedCategoryId = if (uiState.selectedCategoryId == categoryId) null else uiState.selectedCategoryId,
                    successMessage = msg
                )
                loadCategories()
                loadAssets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    // ==================== CRUD MASTER ASET ====================

    fun createAsset(
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        isActive: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.createAsset(
                categoryId = categoryId,
                ticker = ticker,
                assetName = assetName,
                currency = currency,
                currentPrice = currentPrice,
                isActive = isActive
            )
            result.onSuccess {
                uiState = uiState.copy(
                    isSubmitting = false,
                    successMessage = "Master aset berhasil ditambahkan."
                )
                loadAssets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun updateAsset(
        assetId: Int,
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        isActive: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.updateAsset(
                assetId = assetId,
                categoryId = categoryId,
                ticker = ticker,
                assetName = assetName,
                currency = currency,
                currentPrice = currentPrice,
                isActive = isActive
            )
            result.onSuccess { updated ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedAsset = updated,
                    successMessage = "Master aset berhasil diperbarui."
                )
                loadAssets()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun deleteAsset(
        assetId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = repository.deleteAsset(assetId)
            result.onSuccess { msg ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    selectedAsset = null,
                    successMessage = msg
                )
                loadAssets()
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