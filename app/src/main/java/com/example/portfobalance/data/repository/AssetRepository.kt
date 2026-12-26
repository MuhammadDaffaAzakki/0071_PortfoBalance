package com.example.portfobalance.data.repository

import com.example.portfobalance.data.model.AssetCategoryDto
import com.example.portfobalance.data.model.AssetCategoryRequest
import com.example.portfobalance.data.model.MasterAssetDto
import com.example.portfobalance.data.model.MasterAssetRequest
import com.example.portfobalance.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response

class AssetRepository(private val apiService: ApiService) {

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            val msg = if (!errorBody.isNullOrBlank()) {
                JSONObject(errorBody).optString("message", "").takeIf { it.isNotBlank() }
            } else null

            when {
                !msg.isNullOrBlank() -> msg
                response.code() == 403 -> "Akses ditolak. Anda tidak memiliki izin untuk melakukan tindakan ini."
                else -> "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            if (response.code() == 403) {
                "Akses ditolak. Anda tidak memiliki izin untuk melakukan tindakan ini."
            } else {
                "Gagal memproses respons server (${response.code()})"
            }
        }
    }

    // ==================== KATEGORI ASET ====================

    suspend fun getCategories(query: String? = null): Result<List<AssetCategoryDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getAssetCategories(query = cleanQuery)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun createCategory(
        categoryName: String,
        description: String?
    ): Result<AssetCategoryDto> {
        return try {
            val request = AssetCategoryRequest(
                categoryName = categoryName.trim(),
                description = description?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = apiService.createAssetCategory(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menambahkan kategori aset."))
        }
    }

    suspend fun updateCategory(
        categoryId: Int,
        categoryName: String,
        description: String?
    ): Result<AssetCategoryDto> {
        return try {
            val request = AssetCategoryRequest(
                categoryName = categoryName.trim(),
                description = description?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = apiService.updateAssetCategory(categoryId, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memperbarui kategori aset."))
        }
    }

    suspend fun deleteCategory(categoryId: Int): Result<String> {
        return try {
            val response = apiService.deleteAssetCategory(categoryId)
            if (response.isSuccessful) {
                val msg = response.body()?.message?.takeIf { it.isNotBlank() }
                    ?: "Kategori aset berhasil dihapus."
                Result.success(msg)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menghapus kategori aset."))
        }
    }

    // ==================== MASTER ASET ====================

    suspend fun getAssets(
        query: String? = null,
        categoryId: Int? = null,
        currency: String? = null
    ): Result<List<MasterAssetDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val cleanCurrency = currency?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getMasterAssets(
                query = cleanQuery,
                categoryId = categoryId,
                currency = cleanCurrency
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memuat daftar master aset."))
        }
    }

    suspend fun getAssetById(assetId: Int): Result<MasterAssetDto> {
        return try {
            val response = apiService.getMasterAssetById(assetId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memuat detail master aset."))
        }
    }

    suspend fun createAsset(
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        isActive: Boolean = true
    ): Result<MasterAssetDto> {
        return try {
            val request = MasterAssetRequest(
                categoryId = categoryId,
                ticker = ticker.trim().uppercase(),
                assetName = assetName.trim(),
                currency = currency.trim().uppercase(),
                currentPrice = currentPrice,
                isActive = isActive
            )
            val response = apiService.createMasterAsset(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menambahkan master aset."))
        }
    }

    suspend fun updateAsset(
        assetId: Int,
        categoryId: Int,
        ticker: String,
        assetName: String,
        currency: String,
        currentPrice: Double,
        isActive: Boolean = true
    ): Result<MasterAssetDto> {
        return try {
            val request = MasterAssetRequest(
                categoryId = categoryId,
                ticker = ticker.trim().uppercase(),
                assetName = assetName.trim(),
                currency = currency.trim().uppercase(),
                currentPrice = currentPrice,
                isActive = isActive
            )
            val response = apiService.updateMasterAsset(assetId, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memperbarui master aset."))
        }
    }

    suspend fun deleteAsset(assetId: Int): Result<String> {
        return try {
            val response = apiService.deleteMasterAsset(assetId)
            if (response.isSuccessful) {
                val msg = response.body()?.message?.takeIf { it.isNotBlank() }
                    ?: "Master aset berhasil dihapus."
                Result.success(msg)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menghapus master aset."))
        }
    }
}