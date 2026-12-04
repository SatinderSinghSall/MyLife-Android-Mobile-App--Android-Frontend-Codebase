package com.mylife.app.feature.notifications.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    @SerialName("_id")
    val id: String,

    val userId: String? = null,
    val title: String,
    val message: String,
    val type: String = "system",
    val isRead: Boolean = false,
    val readAt: String? = null,

    val relatedEntityType: String? = null,
    val relatedEntityId: String? = null,

    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class NotificationListDataDto(
    val notifications: List<NotificationDto> = emptyList(),
    val unreadCount: Int = 0,
    val pagination: NotificationPaginationDto
)

@Serializable
data class NotificationPaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int
)

@Serializable
data class UnreadCountDto(
    val unreadCount: Int
)

@Serializable
data class NotificationActionResultDto(
    val modifiedCount: Int? = null,
    val deletedCount: Int? = null
)