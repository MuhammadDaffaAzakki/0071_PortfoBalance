package com.example.portfobalance.data.remote

import com.example.portfobalance.data.model.LoginRequest
import com.example.portfobalance.data.model.LoginResponse
import com.example.portfobalance.data.model.RegisterRequest
import com.example.portfobalance.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}