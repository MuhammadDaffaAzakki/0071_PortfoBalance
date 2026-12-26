package com.example.portfobalance.data.repository

import com.example.portfobalance.data.model.WatchlistDto
import com.example.portfobalance.data.model.WatchlistRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response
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
                Result.failure(Exception(parseErrorMessage(response)))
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

            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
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

            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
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
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            val msg = if (!errorBody.isNullOrBlank()) {
                JSONObject(errorBody).optString("message", "").takeIf { it.isNotBlank() }
            } else null

            when {
                msg != null -> msg
                response.code() == 401 -> "Sesi Anda telah berakhir. Silakan masuk kembali."
                response.code() == 403 -> "Akses ditolak. Anda tidak memiliki izin untuk melakukan tindakan ini."
                response.code() == 404 -> "Item watchlist tidak ditemukan."
                response.code() == 409 -> "Aset ini sudah ada di dalam watchlist Anda."
                response.code() >= 500 -> "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
                else -> "Gagal memproses data (${response.code()})."
            }
        } catch (_: Exception) {
            when (response.code()) {
                401 -> "Sesi Anda telah berakhir. Silakan masuk kembali."
                403 -> "Akses ditolak. Anda tidak memiliki izin untuk melakukan tindakan ini."
                404 -> "Item watchlist tidak ditemukan."
                409 -> "Aset ini sudah ada di dalam watchlist Anda."
                else -> "Terjadi kesalahan (${response.code()})."
            }
        }
    }
}
