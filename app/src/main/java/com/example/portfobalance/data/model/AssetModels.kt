package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

// ==================== KATEGORI ASET ====================

data class AssetCategoryDto(
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AssetCategoryRequest(
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("description") val description: String? = null
)

data class AssetCategoryListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<AssetCategoryDto> = emptyList()
)

data class AssetCategorySingleResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: AssetCategoryDto? = null
)

// ==================== MASTER ASET ====================

data class MasterAssetDto(
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("category_id") val categoryId: Int? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("ticker") val ticker: String,
    @SerializedName("asset_name") val assetName: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("current_price") val currentPrice: Double = 0.0,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("created_by") val createdBy: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class MasterAssetRequest(
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("ticker") val ticker: String,
    @SerializedName("asset_name") val assetName: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("current_price") val currentPrice: Double = 0.0,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class MasterAssetListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<MasterAssetDto> = emptyList()
)

data class MasterAssetSingleResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: MasterAssetDto? = null
)