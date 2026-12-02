package com.example.portfobalance.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "portfobalance_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveSession(token: String, userId: Int, fullName: String, email: String, role: String) {
        prefs.edit().apply {
            putString("jwt_token", token)
            putInt("user_id", userId)
            putString("full_name", fullName)
            putString("email", email)
            putString("role", role)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString("jwt_token", null)
    fun getUserRole(): String? = prefs.getString("role", null)
    fun getUserName(): String? = prefs.getString("full_name", null)
    fun isLoggedIn(): Boolean = !getToken().isNullOrEmpty()

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}