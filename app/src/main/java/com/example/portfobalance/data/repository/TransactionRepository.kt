package com.example.portfobalance.data.repository

import com.example.portfobalance.data.model.HoldingDto
import com.example.portfobalance.data.model.TransactionDto
import com.example.portfobalance.data.model.TransactionRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response

class TransactionRepository(private val apiService: ApiService) {

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message", "Terjadi kesalahan (${response.code()})")
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    suspend fun getTransactions(
        query: String? = null,
        type: String? = null,
        walletId: Int? = null,
        assetId: Int? = null
    ): Result<List<TransactionDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val cleanType = type?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getTransactions(
                query = cleanQuery,
                type = cleanType,
                walletId = walletId,
                assetId = assetId
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memuat riwayat transaksi."))
        }
    }

    suspend fun getHoldings(): Result<List<HoldingDto>> {
        return try {
            val response = apiService.getPortfolioHoldings()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memuat kepemilikan aset."))
        }
    }

    suspend fun getTransactionById(transactionId: Int): Result<TransactionDto> {
        return try {
            val response = apiService.getTransactionById(transactionId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memuat detail transaksi."))
        }
    }

    suspend fun createTransaction(request: TransactionRequest): Result<TransactionDto> {
        return try {
            val response = apiService.createTransaction(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal mencatat transaksi."))
        }
    }

    suspend fun updateTransaction(
        transactionId: Int,
        request: TransactionRequest
    ): Result<TransactionDto> {
        return try {
            val response = apiService.updateTransaction(transactionId, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memperbarui transaksi."))
        }
    }

    suspend fun deleteTransaction(transactionId: Int): Result<String> {
        return try {
            val response = apiService.deleteTransaction(transactionId)
            if (response.isSuccessful) {
                val msg = response.body()?.message?.takeIf { it.isNotBlank() }
                    ?: "Transaksi berhasil dihapus."
                Result.success(msg)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menghapus transaksi."))
        }
    }
}