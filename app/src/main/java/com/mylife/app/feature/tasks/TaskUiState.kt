package com.mylife.app.feature.tasks

import com.mylife.app.feature.tasks.data.model.TaskDto

data class TaskUiState(
    val tasks: List<TaskDto> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalTasks: Int = 0,
    val selectedStatus: String? = null,
    val selectedPriority: String? = null,
    val searchQuery: String = "",
    val error: String? = null,
    val actionMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages
}
