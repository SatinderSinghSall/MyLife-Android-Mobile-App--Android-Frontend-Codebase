package com.mylife.app.feature.goals.presentation.state

import com.mylife.app.feature.goals.data.model.GoalDto

data class GoalUiState(
    val goals: List<GoalDto> = emptyList(),
    val selectedGoal: GoalDto? = null,

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalGoals: Int = 0,

    val selectedStatus: String? = null,
    val selectedCategory: String? = null,
    val searchQuery: String = "",

    val error: String? = null,
    val actionMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages

    val activeGoals: List<GoalDto>
        get() = goals.filter { it.status == "active" }

    val completedGoals: List<GoalDto>
        get() = goals.filter { it.status == "completed" }

    val pausedGoals: List<GoalDto>
        get() = goals.filter { it.status == "paused" }

    val cancelledGoals: List<GoalDto>
        get() = goals.filter { it.status == "cancelled" }

    val averageProgress: Double
        get() = if (goals.isEmpty()) 0.0
        else goals.map { it.progress }.average()
}
