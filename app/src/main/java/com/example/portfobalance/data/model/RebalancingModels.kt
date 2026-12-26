package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

data class ExchangeRateDto(
    val base: String,
    val target: String,
    val rate: Double,
    val date: String,
    @SerializedName("is_fallback") val isFallback: Boolean = false
)

data class ExchangeRateResponse(
    val status: String,
    val message: String? = null,
    val data: ExchangeRateDto
)

data class AllocationTargetDto(
    @SerializedName("target_id") val targetId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("target_percentage") val targetPercentage: Double,
    @SerializedName("drift_tolerance") val driftTolerance: Double = 1.0,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class AllocationTargetListResponse(
    val status: String,
    val count: Int,
    val data: List<AllocationTargetDto>
)

data class TargetItemRequest(
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("target_percentage") val targetPercentage: Double,
    @SerializedName("drift_tolerance") val driftTolerance: Double = 1.0
)

data class UpdateTargetsRequest(
    val targets: List<TargetItemRequest>
)

data class RebalancingCategorySummaryDto(
    @SerializedName("category_id") val categoryId: Int?,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("actual_value_idr") val actualValueIdr: Double,
    @SerializedName("actual_percentage") val actualPercentage: Double,
    @SerializedName("actual_percent") val actualPercent: Double = actualPercentage,
    @SerializedName("target_percentage") val targetPercentage: Double,
    @SerializedName("target_percent") val targetPercent: Double = targetPercentage,
    @SerializedName("drift_tolerance") val driftTolerance: Double = 1.0,
    @SerializedName("drift_percentage") val driftPercentage: Double,
    @SerializedName("target_value_idr") val targetValueIdr: Double? = null,
    @SerializedName("difference_idr") val differenceIdr: Double? = null,
    @SerializedName("adjustment_amount_idr") val adjustmentAmountIdr: Double? = null,
    val action: String, // JUAL, BUY, TAHAN, BELUM_LENGKAP
    @SerializedName("status") val status: String? = null,
    @SerializedName("status_srs") val statusSrs: String? = null
) {
    val effectiveStatus: String get() = status ?: statusSrs ?: "Seimbang"
}

data class RebalancingSummaryDto(
    @SerializedName("total_portfolio_value_idr") val totalPortfolioValueIdr: Double,
    @SerializedName("total_cash_idr") val totalCashIdr: Double = 0.0,
    @SerializedName("total_assets_idr") val totalAssetsIdr: Double = 0.0,
    @SerializedName("total_portfolio_idr") val totalPortfolioIdr: Double = 0.0,
    @SerializedName("exchange_rate") val exchangeRate: ExchangeRateDto?,
    @SerializedName("allocations") val allocations: List<RebalancingCategorySummaryDto> = emptyList(),
    @SerializedName("total_target_percentage") val totalTargetPercentage: Double = 0.0,
    @SerializedName("unallocated_percentage") val unallocatedPercentage: Double = 0.0,
    @SerializedName("holdings_count") val holdingsCount: Int = 0,
    @SerializedName("is_target_complete") val isTargetComplete: Boolean = true,
    @SerializedName("notes") val notes: List<String>? = emptyList()
) {
    val totalPortfolioIdrVal: Double get() = if (totalPortfolioIdr > 0.0) totalPortfolioIdr else totalPortfolioValueIdr
    val categories: List<RebalancingCategorySummaryDto> get() = allocations
    val notesJoined: String? get() = notes?.takeIf { it.isNotEmpty() }?.joinToString("\n")
}

data class RebalancingSummaryResponse(
    val status: String,
    val message: String? = null,
    val data: RebalancingSummaryDto
)
