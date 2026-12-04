package com.mylife.app.feature.notifications

import com.mylife.app.feature.notifications.data.model.NotificationDto

data class NotificationUiState(
    val notifications: List<NotificationDto> = emptyList(),
    val unreadCount: Int = 0,

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalNotifications: Int = 0,

    // null = All, "false" = Unread, "true" = Read
    val readFilter: String? = null,
    val typeFilter: String? = null,

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,

    val error: String? = null,
    val actionError: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages
}
