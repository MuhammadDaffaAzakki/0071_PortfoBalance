package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

data class TransactionDto(
    @SerializedName("transaction_id") val transactionId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("wallet_id") val walletId: Int,
    @SerializedName("wallet_name") val walletName: String,
    @SerializedName("platform_name") val platformName: String? = null,
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("ticker") val ticker: String,
    @SerializedName("asset_name") val assetName: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("transaction_type") val transactionType: String,
    @SerializedName("units") val units: Double = 0.0,
    @SerializedName("price_per_unit") val pricePerUnit: Double = 0.0,
    @SerializedName("fee") val fee: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("transaction_date") val transactionDate: String,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class TransactionRequest(
    @SerializedName("wallet_id") val walletId: Int,
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("transaction_type") val transactionType: String,
    @SerializedName("units") val units: Double,
    @SerializedName("price_per_unit") val pricePerUnit: Double,
    @SerializedName("fee") val fee: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double? = null,
    @SerializedName("transaction_date") val transactionDate: String? = null,
    @SerializedName("notes") val notes: String? = null
)

data class TransactionListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<TransactionDto> = emptyList()
)

data class TransactionSingleResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: TransactionDto? = null
)

data class HoldingDto(
    @SerializedName("asset_id") val assetId: Int,
    @SerializedName("ticker") val ticker: String,
    @SerializedName("asset_name") val assetName: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("valuation_price") val valuationPrice: Double = 0.0,
    @SerializedName("has_transaction_price") val hasTransactionPrice: Boolean = true,
    @SerializedName("category_id") val categoryId: Int? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("total_units") val totalUnits: Double = 0.0,
    @SerializedName("total_buy_cost") val totalBuyCost: Double = 0.0,
    @SerializedName("total_buy_units") val totalBuyUnits: Double = 0.0,
    @SerializedName("average_buy_price") val averageBuyPrice: Double = 0.0,
    @SerializedName("market_value") val marketValue: Double = 0.0
)

data class HoldingListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<HoldingDto> = emptyList()
)