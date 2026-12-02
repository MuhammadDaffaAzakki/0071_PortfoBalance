package com.example.portfobalance.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val password: String
)

data class UserDto(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val role: String
)

data class LoginResponse(
    val status: String,
    val message: String,
    val token: String?,
    val user: UserDto?
)

data class RegisterResponse(
    val status: String,
    val message: String,
    val data: UserDto?
)