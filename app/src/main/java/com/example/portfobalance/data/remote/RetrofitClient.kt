package com.example.portfobalance.data.remote

import android.content.Context
import com.example.portfobalance.data.local.TokenManager
import com.example.portfobalance.data.model.RefreshTokenRequest
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Menggunakan localhost dengan adb reverse (tcp:3000) agar tidak terblokir Local Network Protection Android 17
    private const val BASE_URL = "http://localhost:3000/"

    @Volatile
    private var apiServiceInstance: ApiService? = null

    private val rawAuthApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    fun getApiService(context: Context): ApiService {
        return apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: buildApiService(context.applicationContext).also {
                apiServiceInstance = it
            }
        }
    }

    private fun buildApiService(appContext: Context): ApiService {
        val tokenManager = TokenManager(appContext)

        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val accessToken = tokenManager.getAccessToken()

            val requestBuilder = originalRequest.newBuilder()
                .header("Accept", "application/json")

            if (!accessToken.isNullOrBlank() && originalRequest.header("Authorization") == null) {
                requestBuilder.header("Authorization", "Bearer $accessToken")
            }

            chain.proceed(requestBuilder.build())
        }

        val tokenAuthenticator = object : Authenticator {
            override fun authenticate(route: Route?, response: okhttp3.Response): Request? {
                val path = response.request.url.encodedPath
                if (path.endsWith("/login") || path.endsWith("/register") || path.endsWith("/refresh")) {
                    return null
                }

                if (responseCount(response) >= 2) {
                    tokenManager.clearSession()
                    return null
                }

                synchronized(this) {
                    val currentAccessToken = tokenManager.getAccessToken()
                    val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")

                    if (!currentAccessToken.isNullOrBlank() && currentAccessToken != requestToken) {
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer $currentAccessToken")
                            .build()
                    }

                    val refreshToken = tokenManager.getRefreshToken() ?: run {
                        tokenManager.clearSession()
                        return null
                    }

                    return try {
                        val refreshResponse = rawAuthApi.refreshTokenSync(
                            RefreshTokenRequest(refreshToken)
                        ).execute()

                        val body = refreshResponse.body()
                        val newAccessToken = body?.accessToken ?: body?.token

                        if (refreshResponse.isSuccessful && !newAccessToken.isNullOrBlank()) {
                            tokenManager.saveAccessToken(newAccessToken)
                            response.request.newBuilder()
                                .header("Authorization", "Bearer $newAccessToken")
                                .build()
                        } else {
                            tokenManager.clearSession()
                            null
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    private fun responseCount(response: okhttp3.Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}