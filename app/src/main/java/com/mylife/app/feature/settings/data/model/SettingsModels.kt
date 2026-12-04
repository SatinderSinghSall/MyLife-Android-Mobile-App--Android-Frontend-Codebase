package com.mylife.app.feature.settings.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SettingsDto(
    val theme: String = "system",
    val timezone: String = "Asia/Kolkata",
    val currency: String = "INR",
    val dateFormat: String = "dd-MM-yyyy",
    val notifications: Boolean = true
)

@Serializable
data class UpdateSettingsRequest(
    val theme: String? = null,
    val timezone: String? = null,
    val currency: String? = null,
    val dateFormat: String? = null,
    val notifications: Boolean? = null
)
