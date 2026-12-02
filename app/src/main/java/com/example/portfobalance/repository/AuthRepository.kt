package com.example.portfobalance.repository

import com.example.portfobalance.data.local.TokenManager
import com.example.portfobalance.data.model.LoginRequest
import com.example.portfobalance.data.model.LoginResponse
import com.example.portfobalance.data.model.RegisterRequest
import com.example.portfobalance.data.model.RegisterResponse
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            val body = response.body()

            if (response.isSuccessful && body != null && body.token != null && body.user != null) {
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user.userId,
                    fullName = body.user.fullName,
                    email = body.user.email,
                    role = body.user.role
                )
                Result.success(body)
            } else {
                val errorMsg = parseErrorMessage(response) ?: "Email atau kata sandi salah."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server. Pastikan server API menyala."))
        }
    }

    suspend fun register(fullName: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    fullName = fullName.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val errorMsg = parseErrorMessage(response) ?: "Registrasi gagal. Periksa kembali data Anda."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server. Pastikan server API menyala."))
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getSavedRole(): String? = tokenManager.getUserRole()
    fun logout() = tokenManager.clearSession()

    private fun parseErrorMessage(response: Response<*>): String? {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrEmpty()) {
                JSONObject(errorJson).optString("message", null)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}