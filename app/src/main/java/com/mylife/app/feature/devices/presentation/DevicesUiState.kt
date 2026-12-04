package com.mylife.app.feature.devices.presentation

import com.mylife.app.feature.devices.data.model.DeviceDto
import com.mylife.app.feature.devices.data.model.SessionDto

data class DevicesUiState(
    val isLoadingDevices: Boolean = true,
    val isLoadingSessions: Boolean = true,
    val isSaving: Boolean = false,
    val devices: List<DeviceDto> = emptyList(),
    val sessions: List<SessionDto> = emptyList(),
    val deviceError: String? = null,
    val sessionError: String? = null,
    val actionError: String? = null,
    val actionSuccess: String? = null,
    val isLoggingOutAll: Boolean = false,
    val logoutAllSuccess: Boolean = false
)
