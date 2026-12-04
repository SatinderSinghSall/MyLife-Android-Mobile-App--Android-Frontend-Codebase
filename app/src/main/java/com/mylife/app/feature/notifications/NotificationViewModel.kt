package com.mylife.app.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.notifications.data.NotificationRepository
import com.mylife.app.feature.notifications.data.model.NotificationDto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val repository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        val state = _uiState.value
        if (state.isLoading || state.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.notifications.isEmpty(),
                    error = null
                )
            }

            try {
                val result = repository.getNotifications(
                    page = 1,
                    read = state.readFilter,
                    type = state.typeFilter
                )

                _uiState.update {
                    it.copy(
                        notifications = result.notifications,
                        unreadCount = result.unreadCount,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalNotifications = result.pagination.total,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load notifications."
                    )
                }
            }
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isRefreshing = true, error = null)
            }

            try {
                val result = repository.getNotifications(
                    page = 1,
                    read = _uiState.value.readFilter,
                    type = _uiState.value.typeFilter
                )

                _uiState.update {
                    it.copy(
                        notifications = result.notifications,
                        unreadCount = result.unreadCount,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalNotifications = result.pagination.total,
                        isRefreshing = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Unable to refresh notifications."
                    )
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isRefreshing ||
            state.isLoadingMore ||
            !state.hasMorePages
        ) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            try {
                val nextPage = state.currentPage + 1
                val result = repository.getNotifications(
                    page = nextPage,
                    read = state.readFilter,
                    type = state.typeFilter
                )

                _uiState.update { current ->
                    current.copy(
                        notifications = (current.notifications + result.notifications)
                            .distinctBy { notification -> notification.id },
                        unreadCount = result.unreadCount,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalNotifications = result.pagination.total,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        actionError = e.message ?: "Unable to load more notifications."
                    )
                }
            }
        }
    }

    fun setReadFilter(filter: String?) {
        if (_uiState.value.readFilter == filter) return

        _uiState.update {
            it.copy(
                readFilter = filter,
                notifications = emptyList(),
                currentPage = 1,
                totalPages = 1,
                totalNotifications = 0,
                error = null
            )
        }
        loadNotifications()
    }

    fun setTypeFilter(type: String?) {
        if (_uiState.value.typeFilter == type) return

        _uiState.update {
            it.copy(
                typeFilter = type,
                notifications = emptyList(),
                currentPage = 1,
                totalPages = 1,
                totalNotifications = 0,
                error = null
            )
        }
        loadNotifications()
    }

    fun markAsRead(notification: NotificationDto) {
        if (notification.isRead) return

        viewModelScope.launch {
            try {
                repository.markAsRead(notification.id)

                _uiState.update { state ->
                    state.copy(
                        notifications = state.notifications.map {
                            if (it.id == notification.id) {
                                it.copy(isRead = true)
                            } else {
                                it
                            }
                        },
                        unreadCount = (state.unreadCount - 1).coerceAtLeast(0)
                    )
                }

                if (_uiState.value.readFilter == "false") {
                    refresh()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionError = e.message ?: "Unable to mark notification as read."
                    )
                }
            }
        }
    }

    fun markAllAsRead() {
        if (_uiState.value.unreadCount == 0) return

        viewModelScope.launch {
            try {
                repository.markAllAsRead()

                _uiState.update { state ->
                    state.copy(
                        notifications = state.notifications.map {
                            it.copy(isRead = true)
                        },
                        unreadCount = 0
                    )
                }

                if (_uiState.value.readFilter == "false") {
                    refresh()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionError = e.message ?: "Unable to mark all as read."
                    )
                }
            }
        }
    }

    fun deleteNotification(notification: NotificationDto) {
        viewModelScope.launch {
            try {
                repository.deleteNotification(notification.id)

                _uiState.update { state ->
                    state.copy(
                        notifications = state.notifications.filterNot {
                            it.id == notification.id
                        },
                        unreadCount = if (notification.isRead) {
                            state.unreadCount
                        } else {
                            (state.unreadCount - 1).coerceAtLeast(0)
                        },
                        totalNotifications = (state.totalNotifications - 1)
                            .coerceAtLeast(0)
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionError = e.message ?: "Unable to delete notification."
                    )
                }
            }
        }
    }

    fun deleteAllRead() {
        viewModelScope.launch {
            try {
                repository.deleteAllRead()

                _uiState.update { state ->
                    state.copy(
                        notifications = state.notifications.filterNot { it.isRead },
                        totalNotifications = state.unreadCount
                    )
                }

                if (_uiState.value.readFilter == "true") {
                    refresh()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionError = e.message ?: "Unable to clear read notifications."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(actionError = null)
        }
    }
}
