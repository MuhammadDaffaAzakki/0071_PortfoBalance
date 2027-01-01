package com.example.portfobalance.data.repository

import com.example.portfobalance.data.local.TokenManager
import com.example.portfobalance.data.model.AuthResponse
import com.example.portfobalance.data.model.LoginRequest
import com.example.portfobalance.data.model.RefreshTokenRequest
import com.example.portfobalance.data.model.RegisterRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val body = response.body()
            val accessToken = body?.accessToken ?: body?.token
            val refreshToken = body?.refreshToken
            val user = body?.user

            if (response.isSuccessful && !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank() && user != null) {
                tokenManager.saveSession(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    role = user.role,
                    fullName = user.fullName,
                    email = user.email
                )
                Result.success(body)
            } else {
                val rawError = response.errorBody()?.string()
                val errMsg = parseErrorMessage(rawError)
                    ?: body?.message
                    ?: "Email atau password salah."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            val detail = e.localizedMessage ?: e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Gagal terhubung ke server ($detail). Pastikan server API menyala."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun register(fullName: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.register(RegisterRequest(fullName, email, password))
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val rawError = response.errorBody()?.string()
                val errMsg = parseErrorMessage(rawError)
                    ?: body?.message
                    ?: "Registrasi gagal."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            val detail = e.localizedMessage ?: e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Gagal terhubung ke server ($detail). Pastikan server API menyala."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        val refreshToken = tokenManager.getRefreshToken()
        try {
            if (!refreshToken.isNullOrBlank()) {
                apiService.logout(RefreshTokenRequest(refreshToken))
            }
        } catch (_: Exception) {
            // Tetap hapus sesi lokal meskipun server tidak terjangkau
        } finally {
            tokenManager.clearSession()
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getSavedRole(): String? = tokenManager.getUserRole()

    private fun parseErrorMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            JSONObject(errorJson).optString("message").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}