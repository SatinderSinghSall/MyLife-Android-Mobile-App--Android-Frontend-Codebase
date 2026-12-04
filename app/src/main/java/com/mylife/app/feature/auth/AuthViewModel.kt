package com.mylife.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.data.local.auth.TokenDataStore
import com.mylife.app.data.remote.auth.*
import com.mylife.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<AuthUiState>(AuthUiState.Idle)

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> =
        _isAuthenticated.asStateFlow()

    private val _pendingEmail = MutableStateFlow("")
    val pendingEmail: StateFlow<String> =
        _pendingEmail.asStateFlow()

    // Logout state
    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> =
        _isLoggingOut.asStateFlow()

    private val _logoutCompleted = MutableStateFlow(false)
    val logoutCompleted: StateFlow<Boolean> =
        _logoutCompleted.asStateFlow()

    private val _logoutWarning = MutableStateFlow<String?>(null)
    val logoutWarning: StateFlow<String?> =
        _logoutWarning.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.login(
                LoginRequest(email.trim(), password)
            ).onSuccess {
                _isAuthenticated.value = true
                _uiState.value = AuthUiState.Success(it.message)
            }.onFailure {
                _uiState.value = AuthUiState.Error(
                    it.message ?: "Login failed"
                )
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.register(
                RegisterRequest(
                    name.trim(),
                    email.trim(),
                    password,
                    confirmPassword
                )
            ).onSuccess {
                _pendingEmail.value = it.email
                _uiState.value = AuthUiState.Success(it.message)
            }.onFailure {
                _uiState.value = AuthUiState.Error(
                    it.message ?: "Registration failed"
                )
            }
        }
    }

    fun verifyEmail(otp: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.verifyEmail(
                VerifyEmailRequest(
                    _pendingEmail.value,
                    otp
                )
            ).onSuccess {
                _uiState.value = AuthUiState.Success(it.message)
            }.onFailure {
                _uiState.value = AuthUiState.Error(
                    it.message ?: "OTP verification failed"
                )
            }
        }
    }

    fun resendOtp() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.resendOtp(
                ResendOtpRequest(_pendingEmail.value)
            ).onSuccess {
                _uiState.value = AuthUiState.Success(it.message)
            }.onFailure {
                _uiState.value = AuthUiState.Error(
                    it.message ?: "Unable to resend OTP"
                )
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.forgotPassword(
                ForgotPasswordRequest(email.trim())
            ).onSuccess {
                _pendingEmail.value = email.trim()
                _uiState.value = AuthUiState.Success(it.message)
            }.onFailure {
                _uiState.value = AuthUiState.Error(
                    it.message ?: "Request failed"
                )
            }
        }
    }

    fun resetPassword(
        otp: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.resetPassword(
                ResetPasswordRequest(
                    email = _pendingEmail.value,
                    otp = otp,
                    password = password,
                    confirmPassword = confirmPassword
                )
            ).onSuccess {
                _uiState.value = AuthUiState.Success(it.message)
            }.onFailure {
                _uiState.value = AuthUiState.Error(
                    it.message ?: "Password reset failed"
                )
            }
        }
    }

    // Updated logout
    fun logout() {
        if (_isLoggingOut.value) return

        viewModelScope.launch {
            _isLoggingOut.value = true
            _logoutCompleted.value = false
            _logoutWarning.value = null

            try {
                repository.logout()
                    .onSuccess {
                        _isAuthenticated.value = false
                        _logoutCompleted.value = true
                    }
                    .onFailure {
                        // Local tokens are cleared by AuthRepository.
                        _isAuthenticated.value = false
                        _logoutWarning.value =
                            "You were signed out on this device, but the server could not confirm session revocation."
                        _logoutCompleted.value = true
                    }
            } finally {
                _isLoggingOut.value = false
            }
        }
    }

    fun resetLogoutState() {
        _logoutCompleted.value = false
        _logoutWarning.value = null
    }

    fun checkSession() {
        viewModelScope.launch {
            val tokens = tokenDataStore.getTokens()
            _isAuthenticated.value = tokens != null
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
