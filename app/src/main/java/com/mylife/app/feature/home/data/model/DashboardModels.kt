package com.mylife.app.feature.home.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T
)

@Serializable
data class ProfileDto(
    val id: String,
    val name: String,
    val email: String,
    val profileImage: String? = null,
    val isEmailVerified: Boolean = false,
    val status: String? = null,
    val preferences: JsonElement? = null,
    val lastLoginAt: String? = null,
    val createdAt: String? = null
)

@Serializable
data class DashboardDto(
    val date: String,
    val timezone: String,
    val taskSummary: TaskSummaryDto,
    val calendar: CalendarDto,
    val reminders: RemindersDto,
    val finance: FinanceSummaryDto,
    val goals: GoalsDto,
    val habits: HabitsDto,
    val notifications: NotificationsDto
)

@Serializable
data class TaskSummaryDto(
    val dueToday: Int = 0,
    val completedToday: Int = 0,
    val pendingToday: Int = 0,
    val overdue: Int = 0,
    val tasks: List<DashboardTaskDto> = emptyList()
)

@Serializable
data class DashboardTaskDto(
    @SerialName("_id")
    val id: String? = null,
    val title: String,
    val status: String? = null,
    val priority: String? = null,
    val dueDate: String? = null
)

@Serializable
data class CalendarDto(
    val today: List<DashboardEventDto> = emptyList(),
    val upcoming: List<DashboardEventDto> = emptyList()
)

@Serializable
data class DashboardEventDto(
    @SerialName("_id")
    val id: String? = null,
    val title: String,
    val startAt: String? = null,
    val endAt: String? = null,
    val allDay: Boolean = false,
    val location: String? = null
)

@Serializable
data class RemindersDto(
    val upcoming: List<DashboardReminderDto> = emptyList(),
    val count: Int = 0
)

@Serializable
data class DashboardReminderDto(
    @SerialName("_id")
    val id: String? = null,
    val title: String,
    val remindAt: String? = null,
    val repeat: String? = null,
    val status: String? = null
)

@Serializable
data class FinanceSummaryDto(
    val period: FinancePeriodDto,
    val currency: String = "INR",
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val balance: Double = 0.0,
    val incomeCount: Int = 0,
    val expenseCount: Int = 0,
    val totalTransactions: Int = 0
)

@Serializable
data class FinancePeriodDto(
    val from: String,
    val to: String? = null,
    val timezone: String
)

@Serializable
data class GoalsDto(
    val activeCount: Int = 0,
    val items: List<DashboardGoalDto> = emptyList()
)

@Serializable
data class DashboardGoalDto(
    @SerialName("_id")
    val id: String? = null,
    val title: String,
    val progress: Double = 0.0,
    val targetDate: String? = null,
    val status: String? = null
)

@Serializable
data class HabitsDto(
    val activeCount: Int = 0,
    val completedToday: Int = 0,
    val pendingToday: Int = 0,
    val completionRate: Double = 0.0,
    val items: List<DashboardHabitDto> = emptyList()
)

@Serializable
data class DashboardHabitDto(
    val id: String? = null,
    val title: String,
    val frequency: String? = null,
    val weekdays: List<Int> = emptyList(),
    val targetCount: Int = 1,
    val color: String? = null,
    val startDate: String? = null,
    val completedCount: Int = 0,
    val isCompleted: Boolean = false
)

@Serializable
data class NotificationsDto(
    val unreadCount: Int = 0
)
