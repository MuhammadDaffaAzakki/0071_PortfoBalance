package com.example.portfobalance.data.remote

import com.example.portfobalance.data.model.AuthResponse
import com.example.portfobalance.data.model.BasicResponse
import com.example.portfobalance.data.model.LoginRequest
import com.example.portfobalance.data.model.RefreshTokenRequest
import com.example.portfobalance.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<BasicResponse>
}