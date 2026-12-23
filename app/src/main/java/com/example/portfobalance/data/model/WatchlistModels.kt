package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

data class WatchlistDto(
    @SerializedName("watchlist_id") val watchlistId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("ticker_symbol") val tickerSymbol: String,
    @SerializedName("asset_name") val assetName: String,
    @SerializedName("category_name") val categoryName: String?,
    val currency: String,
    @SerializedName("current_price") val currentPrice: Double,
    @SerializedName("target_price") val targetPrice: Double? = null,
    val notes: String? = null,
    @SerializedName("created_by") val createdBy: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class WatchlistListResponse(
    val status: String,
    val count: Int,
    val data: List<WatchlistDto>
)

data class WatchlistRequest(
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("target_price") val targetPrice: Double?,
    val notes: String?
)

data class WatchlistSingleResponse(
    val status: String,
    val message: String? = null,
    val data: WatchlistDto
)
