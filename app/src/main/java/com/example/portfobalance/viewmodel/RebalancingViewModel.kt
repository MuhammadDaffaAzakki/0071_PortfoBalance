package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.model.AllocationTargetDto
import com.example.portfobalance.data.model.AssetCategoryDto
import com.example.portfobalance.data.model.ExchangeRateDto
import com.example.portfobalance.data.model.RebalancingSummaryDto
import com.example.portfobalance.data.model.TargetItemRequest
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.AssetRepository
import com.example.portfobalance.data.repository.RebalancingRepository
import kotlinx.coroutines.launch

data class RebalancingUiState(
    val exchangeRate: ExchangeRateDto? = null,
    val targets: List<AllocationTargetDto> = emptyList(),
    val summary: RebalancingSummaryDto? = null,
    val categories: List<AssetCategoryDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showTargetDialog: Boolean = false
)

class RebalancingViewModel(application: Application) : AndroidViewModel(application) {

    private val rebalancingRepository = RebalancingRepository(
        apiService = RetrofitClient.getApiService(application)
    )
    private val assetRepository = AssetRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    var uiState by mutableStateOf(RebalancingUiState())
        private set

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            val rateResult = rebalancingRepository.getExchangeRate()
            val targetsResult = rebalancingRepository.getAllocationTargets()
            val summaryResult = rebalancingRepository.getRebalancingSummary()
            val categoriesResult = assetRepository.getCategories()

            val rate = rateResult.getOrNull()
            val targets = targetsResult.getOrNull() ?: emptyList()
            val summary = summaryResult.getOrNull()
            val categories = categoriesResult.getOrNull() ?: emptyList()

            val firstError = rateResult.exceptionOrNull()?.message
                ?: targetsResult.exceptionOrNull()?.message
                ?: summaryResult.exceptionOrNull()?.message

            uiState = uiState.copy(
                isLoading = false,
                exchangeRate = rate,
                targets = targets,
                summary = summary,
                categories = categories,
                errorMessage = firstError
            )
        }
    }

    fun saveTargets(targets: List<TargetItemRequest>, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            val result = rebalancingRepository.updateAllocationTargets(targets)
            result.onSuccess { updatedTargets ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    targets = updatedTargets,
                    successMessage = "Target alokasi berhasil diperbarui.",
                    showTargetDialog = false
                )
                loadSummary()
                onSuccess()
            }.onFailure { error ->
                uiState = uiState.copy(
                    isSubmitting = false,
                    errorMessage = error.message
                )
            }
        }
    }

    private fun loadSummary() {
        viewModelScope.launch {
            val result = rebalancingRepository.getRebalancingSummary()
            result.onSuccess { summary ->
                uiState = uiState.copy(summary = summary)
            }
        }
    }

    fun openTargetDialog() {
        uiState = uiState.copy(showTargetDialog = true, errorMessage = null, successMessage = null)
    }

    fun closeTargetDialog() {
        uiState = uiState.copy(showTargetDialog = false)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }
}
