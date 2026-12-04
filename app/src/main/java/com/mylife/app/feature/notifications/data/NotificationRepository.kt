package com.mylife.app.feature.notifications.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.notifications.data.model.NotificationDto
import com.mylife.app.feature.notifications.data.model.NotificationListDataDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getNotifications(
        page: Int = 1,
        limit: Int = 20,
        read: String? = null,
        type: String? = null
    ): NotificationListDataDto {
        val response = apiService.getNotifications(page, limit, read, type)

        if (!response.isSuccessful) {
            throw Exception("Unable to load notifications (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Notification response was empty.")
    }

    suspend fun getUnreadCount(): Int {
        val response = apiService.getUnreadNotificationCount()

        if (!response.isSuccessful) {
            throw Exception("Unable to load unread count (${response.code()})")
        }

        return response.body()?.data?.unreadCount
            ?: throw Exception("Unread count response was empty.")
    }

    suspend fun markAsRead(id: String): NotificationDto {
        val response = apiService.markNotificationRead(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to mark notification as read (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Updated notification response was empty.")
    }

    suspend fun markAllAsRead() {
        val response = apiService.markAllNotificationsRead()

        if (!response.isSuccessful) {
            throw Exception("Unable to mark all notifications as read (${response.code()})")
        }
    }

    suspend fun deleteNotification(id: String) {
        val response = apiService.deleteNotification(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to delete notification (${response.code()})")
        }
    }

    suspend fun deleteAllRead() {
        val response = apiService.deleteAllReadNotifications()

        if (!response.isSuccessful) {
            throw Exception("Unable to clear read notifications (${response.code()})")
        }
    }
}
