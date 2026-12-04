package com.mylife.app.feature.habits

import com.mylife.app.feature.habits.data.model.HabitDto
import com.mylife.app.feature.habits.data.model.HabitLogDto
import com.mylife.app.feature.habits.data.model.HabitStatsDto

data class HabitUiState(
    val habits: List<HabitDto> = emptyList(),

    val selectedHabit: HabitDto? = null,
    val selectedHabitStats: HabitStatsDto? = null,
    val habitLogs: List<HabitLogDto> = emptyList(),

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalHabits: Int = 0,

    val selectedFrequency: String? = null,
    val showArchived: Boolean = false,
    val searchQuery: String = "",

    val error: String? = null,
    val actionMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages

    val activeHabits: List<HabitDto>
        get() = habits.filterNot { it.isArchived }

    val archivedHabits: List<HabitDto>
        get() = habits.filter { it.isArchived }
}
