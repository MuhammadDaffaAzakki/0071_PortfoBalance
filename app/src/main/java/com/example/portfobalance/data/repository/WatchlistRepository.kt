package com.example.portfobalance.data.repository

import com.example.portfobalance.data.model.WatchlistDto
import com.example.portfobalance.data.model.WatchlistRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import java.io.IOException

class WatchlistRepository(private val apiService: ApiService) {

    suspend fun getWatchlists(query: String? = null): Result<List<WatchlistDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getWatchlists(query = cleanQuery)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memuat daftar watchlist."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun addWatchlist(assetId: Int, targetPrice: Double?, notes: String?): Result<WatchlistDto> {
        return try {
            val request = WatchlistRequest(
                assetId = assetId,
                targetPrice = targetPrice,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = apiService.addWatchlist(request)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val statusCode = response.code()
                val rawError = response.errorBody()?.string()
                val errMsg = parseErrorMessage(rawError)
                    ?: body?.message
                    ?: if (statusCode == 409) "Aset ini sudah ada di dalam watchlist Anda." else "Gagal menambahkan ke watchlist."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateWatchlist(watchlistId: Int, targetPrice: Double?, notes: String?): Result<WatchlistDto> {
        return try {
            val request = WatchlistRequest(
                assetId = 0,
                targetPrice = targetPrice,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = apiService.updateWatchlist(watchlistId, request)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal memperbarui item watchlist."
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteWatchlist(watchlistId: Int): Result<String> {
        return try {
            val response = apiService.deleteWatchlist(watchlistId)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body.message ?: "Item watchlist berhasil dihapus.")
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string())
                    ?: body?.message
                    ?: "Gagal menghapus item watchlist."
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
