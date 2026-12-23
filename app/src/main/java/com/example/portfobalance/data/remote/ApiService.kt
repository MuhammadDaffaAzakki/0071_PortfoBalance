package com.example.portfobalance.data.remote

import com.example.portfobalance.data.model.AssetCategoryListResponse
import com.example.portfobalance.data.model.AssetCategoryRequest
import com.example.portfobalance.data.model.AssetCategorySingleResponse
import com.example.portfobalance.data.model.AuthResponse
import com.example.portfobalance.data.model.BasicResponse
import com.example.portfobalance.data.model.HoldingListResponse
import com.example.portfobalance.data.model.LoginRequest
import com.example.portfobalance.data.model.MasterAssetListResponse
import com.example.portfobalance.data.model.MasterAssetRequest
import com.example.portfobalance.data.model.MasterAssetSingleResponse
import com.example.portfobalance.data.model.RefreshTokenRequest
import com.example.portfobalance.data.model.RegisterRequest
import com.example.portfobalance.data.model.TransactionListResponse
import com.example.portfobalance.data.model.TransactionRequest
import com.example.portfobalance.data.model.TransactionSingleResponse
import com.example.portfobalance.data.model.WalletListResponse
import com.example.portfobalance.data.model.WalletRequest
import com.example.portfobalance.data.model.WalletSingleResponse
import com.example.portfobalance.data.model.ExchangeRateResponse
import com.example.portfobalance.data.model.AllocationTargetListResponse
import com.example.portfobalance.data.model.UpdateTargetsRequest
import com.example.portfobalance.data.model.RebalancingSummaryResponse
import com.example.portfobalance.data.model.WatchlistListResponse
import com.example.portfobalance.data.model.WatchlistRequest
import com.example.portfobalance.data.model.WatchlistSingleResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Autentikasi
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<BasicResponse>

    // Dompet Sekuritas (CRUDS Wallets)
    @GET("api/wallets")
    suspend fun getWallets(
        @Query("q") query: String? = null,
        @Query("currency") currency: String? = null
    ): Response<WalletListResponse>

    @GET("api/wallets/{id}")
    suspend fun getWalletById(@Path("id") id: Int): Response<WalletSingleResponse>

    @POST("api/wallets")
    suspend fun createWallet(@Body request: WalletRequest): Response<WalletSingleResponse>

    @PUT("api/wallets/{id}")
    suspend fun updateWallet(
        @Path("id") id: Int,
        @Body request: WalletRequest
    ): Response<WalletSingleResponse>

    @DELETE("api/wallets/{id}")
    suspend fun deleteWallet(@Path("id") id: Int): Response<BasicResponse>

    // Kategori Aset
    @GET("api/asset-categories")
    suspend fun getAssetCategories(
        @Query("q") query: String? = null
    ): Response<AssetCategoryListResponse>

    @POST("api/asset-categories")
    suspend fun createAssetCategory(
        @Body request: AssetCategoryRequest
    ): Response<AssetCategorySingleResponse>

    @PUT("api/asset-categories/{id}")
    suspend fun updateAssetCategory(
        @Path("id") id: Int,
        @Body request: AssetCategoryRequest
    ): Response<AssetCategorySingleResponse>

    @DELETE("api/asset-categories/{id}")
    suspend fun deleteAssetCategory(@Path("id") id: Int): Response<BasicResponse>

    // Master Aset
    @GET("api/master-assets")
    suspend fun getMasterAssets(
        @Query("q") query: String? = null,
        @Query("category_id") categoryId: Int? = null,
        @Query("currency") currency: String? = null
    ): Response<MasterAssetListResponse>

    @GET("api/master-assets/{id}")
    suspend fun getMasterAssetById(@Path("id") id: Int): Response<MasterAssetSingleResponse>

    @POST("api/master-assets")
    suspend fun createMasterAsset(
        @Body request: MasterAssetRequest
    ): Response<MasterAssetSingleResponse>

    @PUT("api/master-assets/{id}")
    suspend fun updateMasterAsset(
        @Path("id") id: Int,
        @Body request: MasterAssetRequest
    ): Response<MasterAssetSingleResponse>

    @DELETE("api/master-assets/{id}")
    suspend fun deleteMasterAsset(@Path("id") id: Int): Response<BasicResponse>

    // Transaksi Investasi & Kepemilikan (Holdings)
    @GET("api/transactions")
    suspend fun getTransactions(
        @Query("q") query: String? = null,
        @Query("type") type: String? = null,
        @Query("wallet_id") walletId: Int? = null,
        @Query("asset_id") assetId: Int? = null
    ): Response<TransactionListResponse>

    @GET("api/transactions/holdings")
    suspend fun getPortfolioHoldings(): Response<HoldingListResponse>

    @GET("api/transactions/{id}")
    suspend fun getTransactionById(@Path("id") id: Int): Response<TransactionSingleResponse>

    @POST("api/transactions")
    suspend fun createTransaction(
        @Body request: TransactionRequest
    ): Response<TransactionSingleResponse>

    @PUT("api/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Int,
        @Body request: TransactionRequest
    ): Response<TransactionSingleResponse>

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Int): Response<BasicResponse>

    // Rebalancing & Kurs Nilai Tukar
    @GET("api/rebalancing/exchange-rate")
    suspend fun getExchangeRate(): Response<ExchangeRateResponse>

    @GET("api/rebalancing/targets")
    suspend fun getAllocationTargets(): Response<AllocationTargetListResponse>

    @PUT("api/rebalancing/targets")
    suspend fun updateAllocationTargets(
        @Body request: UpdateTargetsRequest
    ): Response<AllocationTargetListResponse>

    @GET("api/rebalancing/summary")
    suspend fun getRebalancingSummary(): Response<RebalancingSummaryResponse>

    // Watchlist Aset
    @GET("api/watchlists")
    suspend fun getWatchlists(
        @Query("q") query: String? = null
    ): Response<WatchlistListResponse>

    @POST("api/watchlists")
    suspend fun addWatchlist(
        @Body request: WatchlistRequest
    ): Response<WatchlistSingleResponse>

    @PUT("api/watchlists/{id}")
    suspend fun updateWatchlist(
        @Path("id") id: Int,
        @Body request: WatchlistRequest
    ): Response<WatchlistSingleResponse>

    @DELETE("api/watchlists/{id}")
    suspend fun deleteWatchlist(@Path("id") id: Int): Response<BasicResponse>
}