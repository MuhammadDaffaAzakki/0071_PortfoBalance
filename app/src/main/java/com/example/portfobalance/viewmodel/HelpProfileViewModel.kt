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

data class HelpProfileUiState(
    val userName: String = "",
    val userEmail: String = "",
    val userRole: String = "INVESTOR",
    val isLoggingOut: Boolean = false,
    val isLoggedOut: Boolean = false
)

class HelpProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val authRepository = AuthRepository(
        apiService = RetrofitClient.getApiService(application),
        tokenManager = tokenManager
    )

    var uiState by mutableStateOf(HelpProfileUiState())
        private set

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        uiState = uiState.copy(
            userName = tokenManager.getUserName() ?: "User PortfoBalance",
            userEmail = tokenManager.getUserEmail() ?: "-",
            userRole = tokenManager.getUserRole() ?: "INVESTOR"
        )
    }

    fun logout(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoggingOut = true)
            authRepository.logout()
            uiState = uiState.copy(isLoggingOut = false, isLoggedOut = true)
            onSuccess()
        }
    }
}
