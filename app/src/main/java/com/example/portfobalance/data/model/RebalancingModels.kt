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
    @SerializedName("drift_tolerance") val driftTolerance: Double = 5.0,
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
    @SerializedName("drift_tolerance") val driftTolerance: Double = 5.0
)

data class UpdateTargetsRequest(
    val targets: List<TargetItemRequest>
)

data class RebalancingCategorySummaryDto(
    @SerializedName("category_id") val categoryId: Int?,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("actual_value_idr") val actualValueIdr: Double,
    @SerializedName("actual_percentage") val actualPercentage: Double,
    @SerializedName("target_percentage") val targetPercentage: Double,
    @SerializedName("drift_tolerance") val driftTolerance: Double = 5.0,
    @SerializedName("drift_percentage") val driftPercentage: Double,
    @SerializedName("target_value_idr") val targetValueIdr: Double,
    @SerializedName("difference_idr") val differenceIdr: Double,
    val action: String // BELI, JUAL, TAHAN
)

data class RebalancingSummaryDto(
    @SerializedName("total_portfolio_value_idr") val totalPortfolioValueIdr: Double,
    @SerializedName("exchange_rate") val exchangeRate: ExchangeRateDto?,
    @SerializedName("allocations") val allocations: List<RebalancingCategorySummaryDto> = emptyList(),
    @SerializedName("total_target_percentage") val totalTargetPercentage: Double = 0.0,
    @SerializedName("unallocated_percentage") val unallocatedPercentage: Double = 0.0,
    @SerializedName("holdings_count") val holdingsCount: Int = 0
) {
    val totalPortfolioIdr: Double get() = totalPortfolioValueIdr
    val categories: List<RebalancingCategorySummaryDto> get() = allocations
}

data class RebalancingSummaryResponse(
    val status: String,
    val message: String? = null,
    val data: RebalancingSummaryDto
)
