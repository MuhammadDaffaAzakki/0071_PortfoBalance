package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.local.TokenManager
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.repository.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val userRole: String? = null,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application.applicationContext)
    private val repository = AuthRepository(RetrofitClient.instance, tokenManager)

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isLoginSuccess = false)
            val result = repository.login(email, password)
            result.fold(
                onSuccess = { response ->
                    uiState = uiState.copy(
                        isLoading = false,
                        isLoginSuccess = true,
                        userRole = response.user?.role ?: "INVESTOR"
                    )
                },
                onFailure = { exception ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Terjadi kesalahan saat login."
                    )
                }
            )
        }
    }

    fun register(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isRegisterSuccess = false)
            val result = repository.register(fullName, email, password)
            result.fold(
                onSuccess = {
                    uiState = uiState.copy(
                        isLoading = false,
                        isRegisterSuccess = true
                    )
                },
                onFailure = { exception ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Terjadi kesalahan saat registrasi."
                    )
                }
            )
        }
    }

    fun clearError() {
        if (uiState.errorMessage != null) {
            uiState = uiState.copy(errorMessage = null)
        }
    }

    fun resetFlags() {
        uiState = uiState.copy(
            isLoginSuccess = false,
            isRegisterSuccess = false,
            errorMessage = null
        )
    }

    fun isLoggedIn(): Boolean = repository.isLoggedIn()
    fun getSavedRole(): String? = repository.getSavedRole()
    fun logout() {
        repository.logout()
        uiState = AuthUiState()
    }
}