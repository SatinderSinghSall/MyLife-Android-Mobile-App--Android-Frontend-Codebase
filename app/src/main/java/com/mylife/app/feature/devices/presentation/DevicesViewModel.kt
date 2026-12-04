package com.mylife.app.feature.devices.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.data.local.auth.TokenDataStore
import com.mylife.app.feature.devices.data.DeviceRepository
import com.mylife.app.feature.devices.data.model.DeviceUpdateRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class DevicesViewModel @Inject constructor(
    private val repository: DeviceRepository,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(DevicesUiState())
    val uiState = _uiState.asStateFlow()

    fun loadDevices() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingDevices = true, deviceError = null)
            }

            repository.getDevices()
                .onSuccess { devices ->
                    _uiState.update {
                        it.copy(
                            isLoadingDevices = false,
                            devices = devices
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingDevices = false,
                            deviceError = error.message
                                ?: "Unable to load devices."
                        )
                    }
                }
        }
    }

    fun loadSessions() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingSessions = true, sessionError = null)
            }

            repository.getSessions()
                .onSuccess { sessions ->
                    _uiState.update {
                        it.copy(
                            isLoadingSessions = false,
                            sessions = sessions
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingSessions = false,
                            sessionError = error.message
                                ?: "Unable to load sessions."
                        )
                    }
                }
        }
    }

    fun renameDevice(id: String, name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update {
                it.copy(actionError = "Device name cannot be empty.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, actionError = null, actionSuccess = null)
            }

            repository.updateDevice(
                id,
                DeviceUpdateRequest(deviceName = trimmedName)
            ).onSuccess { updated ->
                _uiState.update { state ->
                    state.copy(
                        isSaving = false,
                        devices = state.devices.map {
                            if (it.id == updated.id) updated else it
                        },
                        actionSuccess = "Device name updated."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionError = error.message ?: "Unable to rename device."
                    )
                }
            }
        }
    }

    fun removeDevice(id: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, actionError = null, actionSuccess = null)
            }

            repository.removeDevice(id)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            devices = state.devices.filterNot { it.id == id },
                            actionSuccess = "Device removed."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionError = error.message ?: "Unable to remove device."
                        )
                    }
                }
        }
    }

    fun logoutAllSessions() {
        if (_uiState.value.isLoggingOutAll) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoggingOutAll = true,
                    actionError = null,
                    logoutAllSuccess = false
                )
            }

            repository.logoutAllSessions()
                .onSuccess {
                    // The server has revoked all refresh-token sessions.
                    tokenDataStore.clearTokens()

                    _uiState.update {
                        it.copy(
                            isLoggingOutAll = false,
                            sessions = emptyList(),
                            logoutAllSuccess = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoggingOutAll = false,
                            actionError = error.message
                                ?: "Unable to log out all sessions."
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(actionError = null, actionSuccess = null)
        }
    }
}
