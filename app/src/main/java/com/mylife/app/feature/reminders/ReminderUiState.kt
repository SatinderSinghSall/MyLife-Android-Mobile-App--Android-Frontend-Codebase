package com.mylife.app.feature.reminders

import com.mylife.app.feature.reminders.data.model.ReminderDto

data class ReminderUiState(
    val reminders: List<ReminderDto> = emptyList(),

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val error: String? = null,
    val actionMessage: String? = null,

    val searchQuery: String = "",

    val selectedStatus: String? = null,
    val selectedRepeat: String? = null,

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalReminders: Int = 0
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages
}
