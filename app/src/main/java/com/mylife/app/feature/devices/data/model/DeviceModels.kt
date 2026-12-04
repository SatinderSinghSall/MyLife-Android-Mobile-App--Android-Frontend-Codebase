package com.mylife.app.feature.devices.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceDto(
    @SerialName("_id")
    val id: String,
    val userId: String? = null,
    val deviceId: String,
    val deviceName: String = "Android device",
    val manufacturer: String = "",
    val model: String = "",
    val platform: String = "android",
    val osVersion: String = "",
    val appVersion: String = "",
    val isActive: Boolean = true,
    val lastActiveAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class SessionDto(
    @SerialName("_id")
    val id: String,
    val deviceName: String = "Unknown device",
    val ipAddress: String? = null,
    val userAgent: String? = null,
    val lastUsedAt: String? = null,
    val createdAt: String? = null,
    val expiresAt: String? = null
)

@Serializable
data class DeviceRegisterRequest(
    val deviceId: String,
    val deviceName: String,
    val manufacturer: String,
    val model: String,
    val platform: String = "android",
    val osVersion: String,
    val appVersion: String
)

@Serializable
data class DeviceUpdateRequest(
    val deviceName: String? = null,
    val manufacturer: String? = null,
    val model: String? = null,
    val osVersion: String? = null,
    val appVersion: String? = null,
    val isActive: Boolean? = null
)

@Serializable
data class DeviceApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val results: Int? = null,
    val data: T? = null,
    val revokedSessions: Int? = null
)
