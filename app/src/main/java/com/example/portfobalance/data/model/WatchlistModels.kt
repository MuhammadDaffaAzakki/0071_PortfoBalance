package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

data class WatchlistDto(
    @SerializedName("watchlist_id") val watchlistId: Int = 0,
    @SerializedName("user_id") val userId: Int = 0,
    @SerializedName("asset_id") val assetId: Int = 0,
    @SerializedName("ticker") val ticker: String? = null,
    @SerializedName("ticker_symbol") val tickerSymbol: String? = null,
    @SerializedName("asset_name") val assetName: String? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("currency") val currency: String? = null,
    @SerializedName("current_price") val currentPrice: Double? = 0.0,
    @SerializedName("last_price") val lastPrice: Double? = null,
    @SerializedName("target_price") val targetPrice: Double? = null,
    @SerializedName("target_buy_price") val targetBuyPrice: Double? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("analysis_notes") val analysisNotes: String? = null,
    @SerializedName("created_by") val createdBy: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    val effectiveTicker: String get() = tickerSymbol?.takeIf { it.isNotBlank() } ?: ticker?.takeIf { it.isNotBlank() } ?: "N/A"
    val effectiveAssetName: String get() = assetName?.takeIf { it.isNotBlank() } ?: effectiveTicker
    val effectiveCurrency: String get() = currency?.takeIf { it.isNotBlank() } ?: "IDR"
    val effectiveCurrentPrice: Double get() = currentPrice ?: lastPrice ?: 0.0
    val effectiveTargetPrice: Double? get() = targetPrice ?: targetBuyPrice
    val effectiveNotes: String? get() = notes ?: analysisNotes
}

data class WatchlistListResponse(
    val status: String = "success",
    val count: Int = 0,
    val data: List<WatchlistDto> = emptyList()
)

data class WatchlistRequest(
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("target_price") val targetPrice: Double?,
    @SerializedName("target_buy_price") val targetBuyPrice: Double? = targetPrice,
    val notes: String?,
    @SerializedName("analysis_notes") val analysisNotes: String? = notes
)

data class WatchlistSingleResponse(
    val status: String = "success",
    val message: String? = null,
    val data: WatchlistDto? = null
)
