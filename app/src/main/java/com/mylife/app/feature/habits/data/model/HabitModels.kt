package com.mylife.app.feature.habits.data.model

import kotlinx.serialization.Serializable

// -----------------------------------------
// HABIT
// -----------------------------------------

@Serializable
data class HabitDto(
    val _id: String,
    val userId: String? = null,
    val title: String,
    val description: String = "",
    val frequency: String = "daily",
    val weekdays: List<Int> = emptyList(),
    val targetCount: Int = 1,
    val startDate: String,
    val isArchived: Boolean = false,
    val color: String = "#6750A4",
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val id: String
        get() = _id
}

// -----------------------------------------
// CREATE HABIT REQUEST
// -----------------------------------------

@Serializable
data class HabitCreateRequest(
    val title: String,
    val description: String = "",
    val frequency: String = "daily",
    val weekdays: List<Int> = emptyList(),
    val targetCount: Int = 1,
    val startDate: String? = null,
    val color: String = "#6750A4"
)

// -----------------------------------------
// HABIT LIST RESPONSE
// -----------------------------------------

@Serializable
data class HabitListResponse(
    val success: Boolean,
    val data: List<HabitDto> = emptyList(),
    val pagination: HabitPaginationDto? = null
)

@Serializable
data class HabitPaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 0,
    val hasNextPage: Boolean = false,
    val hasPreviousPage: Boolean = false
)

// -----------------------------------------
// HABIT LOG
// -----------------------------------------

@Serializable
data class HabitLogDto(
    val _id: String,
    val userId: String? = null,
    val habitId: String,
    val logDate: String,
    val completedCount: Int = 1,
    val note: String = "",
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val id: String
        get() = _id
}

// -----------------------------------------
// CREATE HABIT LOG REQUEST
// -----------------------------------------

@Serializable
data class HabitLogCreateRequest(
    val date: String,
    val completedCount: Int? = null,
    val note: String = ""
)

// -----------------------------------------
// UPDATE HABIT LOG REQUEST
// -----------------------------------------

@Serializable
data class HabitLogUpdateRequest(
    val completedCount: Int,
    val note: String? = null
)

// -----------------------------------------
// HABIT HISTORY RESPONSE
// -----------------------------------------

@Serializable
data class HabitHistoryResponse(
    val success: Boolean,
    val logs: List<HabitLogDto> = emptyList(),
    val pagination: HabitPaginationDto? = null
)

// -----------------------------------------
// HABIT STATS
// -----------------------------------------

@Serializable
data class HabitStatsDto(
    val habitId: String,
    val targetCount: Int,
    val todayCompleted: Int = 0,
    val streaks: HabitStreakDto,
    val last30Days: List<HabitDayDto> = emptyList(),
    val summary: HabitSummaryDto? = null
)

@Serializable
data class HabitStreakDto(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalCompletedDays: Int = 0
)

@Serializable
data class HabitDayDto(
    val date: String,
    val scheduled: Boolean,
    val completed: Boolean
)

@Serializable
data class HabitSummaryDto(
    val scheduledDays: Int = 0,
    val completedDays: Int = 0,
    val completionRate: Double = 0.0
)
