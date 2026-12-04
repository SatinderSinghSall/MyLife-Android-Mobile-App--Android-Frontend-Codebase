package com.mylife.app.feature.goals.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GoalDto(
    @SerialName("_id")
    val _id: String,
    val userId: String? = null,
    val title: String,
    val description: String = "",
    val category: String = "Personal",
    val status: String = "active",
    val startDate: String,
    val targetDate: String? = null,
    val progress: Double = 0.0,
    val milestones: List<GoalMilestoneDto> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val id: String
        get() = _id
}

@Serializable
data class GoalMilestoneDto(
    @SerialName("_id")
    val _id: String? = null,
    val title: String,
    val targetDate: String? = null,
    val isCompleted: Boolean = false,
    val completedAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val id: String?
        get() = _id
}

/**
 * Milestone fields currently accepted by the backend Zod schema.
 * Completion fields are intentionally excluded.
 */
@Serializable
data class GoalMilestoneRequest(
    val title: String,
    val targetDate: String? = null
)

@Serializable
data class GoalCreateRequest(
    val title: String,
    val description: String = "",
    val category: String = "Personal",
    val status: String = "active",
    val startDate: String? = null,
    val targetDate: String? = null,
    val progress: Double = 0.0,
    val milestones: List<GoalMilestoneRequest> = emptyList()
)

@Serializable
data class GoalUpdateRequest(
    val title: String? = null,
    val description: String? = null,
    val category: String? = null,
    val status: String? = null,
    val startDate: String? = null,
    val targetDate: String? = null,
    val progress: Double? = null,
    val milestones: List<GoalMilestoneRequest>? = null
)

@Serializable
data class GoalListResponse(
    val success: Boolean = true,
    val data: List<GoalDto> = emptyList(),
    val pagination: GoalPaginationDto? = null
)

@Serializable
data class GoalPaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 1
)

@Serializable
data class GoalStatsDto(
    val totalGoals: Int = 0,
    val activeGoals: Int = 0,
    val completedGoals: Int = 0,
    val pausedGoals: Int = 0,
    val cancelledGoals: Int = 0,
    val averageProgress: Double = 0.0
)
