package com.mylife.app.feature.habits.presentation.state

import com.mylife.app.feature.habits.data.model.HabitDayDto
import com.mylife.app.feature.habits.data.model.HabitDto
import com.mylife.app.feature.habits.data.model.HabitLogDto
import com.mylife.app.feature.habits.data.model.HabitPaginationDto
import com.mylife.app.feature.habits.data.model.HabitStatsDto

data class HabitUiState(
    val habits: List<HabitDto> = emptyList(),
    val selectedHabit: HabitDto? = null,
    val selectedHabitStats: HabitStatsDto? = null,
    val habitLogs: List<HabitLogDto> = emptyList(),

    val pagination: HabitPaginationDto? = null,
    val currentPage: Int = 1,

    val searchQuery: String = "",
    val selectedFrequency: String? = null,
    val showArchived: Boolean = false,

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val error: String? = null,
    val message: String? = null
) {
    val activeHabits: List<HabitDto>
        get() = habits.filterNot { it.isArchived }

    val todayCompletedCount: Int
        get() = habits.count { habit ->
            habit.id == selectedHabit?.id &&
                    (selectedHabitStats?.todayCompleted ?: 0) >= habit.targetCount
        }

    val totalActiveHabits: Int
        get() = activeHabits.size
}

data class HabitDashboardSummary(
    val totalHabits: Int = 0,
    val completedToday: Int = 0,
    val pendingToday: Int = 0,
    val completionRate: Double = 0.0,
    val bestStreak: Int = 0
)
