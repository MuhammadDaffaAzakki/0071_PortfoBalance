package com.example.portfobalance.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.portfobalance.data.local.TokenManager
import com.example.portfobalance.data.remote.RetrofitClient
import com.example.portfobalance.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val userRole: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = AuthRepository(
        apiService = RetrofitClient.getApiService(application),
        tokenManager = tokenManager
    )

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isLoginSuccess = false)
            val result = repository.login(email, password)
            result.onSuccess { response ->
                uiState = uiState.copy(
                    isLoading = false,
                    isLoginSuccess = true,
                    userRole = response.user?.role ?: "INVESTOR"
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isRegisterSuccess = false)
            val result = repository.register(fullName, email, password)
            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    isRegisterSuccess = true
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = error.message
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            uiState = AuthUiState()
        }
    }

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun getSavedRole(): String? = repository.getSavedRole()

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun resetFlags() {
        uiState = uiState.copy(
            isLoginSuccess = false,
            isRegisterSuccess = false,
            errorMessage = null
        )
    }
}