package com.mylife.app.feature.reminders.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReminderDto(
    @SerialName("_id")
    val id: String,
    val title: String,
    val description: String = "",
    val remindAt: String,
    val timezone: String = "Asia/Kolkata",
    val status: String = "scheduled",
    val repeat: String = "none",
    val linkedEntityType: String? = null,
    val linkedEntityId: String? = null,
    val lastSentAt: String? = null,
    val processingAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class ReminderCreateRequest(
    val title: String,
    val description: String = "",
    val remindAt: String,
    val timezone: String = "Asia/Kolkata",
    val repeat: String = "none",
    val linkedEntityType: String? = null,
    val linkedEntityId: String? = null
)

@Serializable
data class ReminderPaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean
)

@Serializable
data class ReminderListResponse(
    val success: Boolean,
    val data: List<ReminderDto> = emptyList(),
    val pagination: ReminderPaginationDto
)
