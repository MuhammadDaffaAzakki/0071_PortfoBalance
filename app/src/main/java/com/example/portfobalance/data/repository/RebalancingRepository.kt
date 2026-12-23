package com.example.portfobalance.data.repository

import com.example.portfobalance.data.model.AllocationTargetDto
import com.example.portfobalance.data.model.ExchangeRateDto
import com.example.portfobalance.data.model.RebalancingSummaryDto
import com.example.portfobalance.data.model.TargetItemRequest
import com.example.portfobalance.data.model.UpdateTargetsRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import java.io.IOException

class RebalancingRepository(private val apiService: ApiService) {

    suspend fun getExchangeRate(): Result<ExchangeRateDto> {
        return try {
            val response = apiService.getExchangeRate()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal memuat kurs mata uang."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun getAllocationTargets(): Result<List<AllocationTargetDto>> {
        return try {
            val response = apiService.getAllocationTargets()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memuat target alokasi."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateAllocationTargets(targets: List<TargetItemRequest>): Result<List<AllocationTargetDto>> {
        return try {
            val request = UpdateTargetsRequest(targets = targets)
            val response = apiService.updateAllocationTargets(request)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memperbarui target alokasi."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun getRebalancingSummary(): Result<RebalancingSummaryDto> {
        return try {
            val response = apiService.getRebalancingSummary()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal memuat ringkasan rebalancing."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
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
