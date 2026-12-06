package com.example.portfobalance.data.remote

import com.example.portfobalance.data.model.AuthResponse
import com.example.portfobalance.data.model.BasicResponse
import com.example.portfobalance.data.model.LoginRequest
import com.example.portfobalance.data.model.RefreshTokenRequest
import com.example.portfobalance.data.model.RegisterRequest
import com.example.portfobalance.data.model.WalletListResponse
import com.example.portfobalance.data.model.WalletRequest
import com.example.portfobalance.data.model.WalletSingleResponse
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
}