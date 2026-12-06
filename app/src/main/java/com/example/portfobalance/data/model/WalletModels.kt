package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

data class WalletDto(
    @SerializedName("wallet_id") val walletId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("wallet_name") val walletName: String,
    @SerializedName("platform_name") val platformName: String,
    val currency: String,
    val balance: Double,
    val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class WalletRequest(
    @SerializedName("wallet_name") val walletName: String,
    @SerializedName("platform_name") val platformName: String,
    val currency: String,
    val balance: Double,
    val notes: String?
)

data class WalletListResponse(
    val status: String,
    val count: Int,
    val data: List<WalletDto>
)

data class WalletSingleResponse(
    val status: String,
    val message: String? = null,
    val data: WalletDto
)