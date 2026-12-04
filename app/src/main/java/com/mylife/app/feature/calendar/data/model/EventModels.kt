package com.mylife.app.feature.calendar.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventReminderDto(
    val minutesBefore: Int,
    val sentAt: String? = null
)

@Serializable
data class EventDto(
    @SerialName("_id")
    val id: String,

    val title: String,
    val description: String = "",

    val startAt: String,
    val endAt: String,

    val allDay: Boolean = false,
    val timezone: String = "Asia/Kolkata",

    val location: String = "",
    val color: String = "#6750A4",

    val reminders: List<EventReminderDto> = emptyList(),
    val repeat: String = "none",

    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class EventReminderRequest(
    val minutesBefore: Int
)

@Serializable
data class EventCreateRequest(
    val title: String,
    val description: String = "",
    val startAt: String,
    val endAt: String,
    val allDay: Boolean = false,
    val timezone: String = "Asia/Kolkata",
    val location: String = "",
    val color: String = "#6750A4",
    val reminders: List<EventReminderRequest> = emptyList(),
    val repeat: String = "none"
)

@Serializable
data class EventPaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean
)

@Serializable
data class EventListResponse(
    val success: Boolean,
    val data: List<EventDto> = emptyList(),
    val pagination: EventPaginationDto
)
