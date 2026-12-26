package com.example.portfobalance.data.repository

import com.example.portfobalance.data.model.WalletDto
import com.example.portfobalance.data.model.WalletRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import java.io.IOException

class WalletRepository(private val apiService: ApiService) {

    suspend fun getWallets(
        query: String? = null,
        currency: String? = null
    ): Result<List<WalletDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val cleanCurrency = currency?.trim()?.takeIf { it.equals("IDR", true) || it.equals("USD", true) }

            val response = apiService.getWallets(
                query = cleanQuery,
                currency = cleanCurrency
            )
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memuat daftar dompet sekuritas."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun getWalletById(walletId: Int): Result<WalletDto> {
        return try {
            val response = apiService.getWalletById(walletId)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Detail dompet tidak ditemukan."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun createWallet(
        walletName: String,
        platformName: String,
        currency: String,
        balance: Double,
        notes: String?
    ): Result<WalletDto> {
        return try {
            val request = WalletRequest(
                walletName = walletName.trim(),
                platformName = platformName.trim(),
                currency = currency.uppercase(),
                balance = balance,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = apiService.createWallet(request)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal menambahkan dompet sekuritas."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateWallet(
        walletId: Int,
        walletName: String,
        platformName: String,
        currency: String,
        balance: Double,
        notes: String?
    ): Result<WalletDto> {
        return try {
            val request = WalletRequest(
                walletName = walletName.trim(),
                platformName = platformName.trim(),
                currency = currency.uppercase(),
                balance = balance,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = apiService.updateWallet(walletId, request)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal memperbarui data dompet."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteWallet(walletId: Int): Result<String> {
        return try {
            val response = apiService.deleteWallet(walletId)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.message)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal menghapus dompet sekuritas."
                Result.failure(Exception(errMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun hasTransactions(walletId: Int): Boolean {
        return try {
            val response = apiService.getTransactions(walletId = walletId)
            val body = response.body()
            response.isSuccessful && body != null && body.data.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    private fun parseErrorMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            JSONObject(errorJson).optString("message").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}