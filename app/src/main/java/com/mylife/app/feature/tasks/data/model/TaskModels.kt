package com.mylife.app.feature.tasks.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    @SerialName("_id")
    val id: String,
    val title: String,
    val description: String = "",
    val status: String = "todo",
    val priority: String = "medium",
    val dueDate: String? = null,
    val completedAt: String? = null,
    val reminderAt: String? = null,
    val tags: List<String> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class TaskCreateRequest(
    val title: String,
    val description: String = "",
    val status: String = "todo",
    val priority: String = "medium",
    val dueDate: String? = null,
    val reminderAt: String? = null,
    val tags: List<String> = emptyList()
)

@Serializable
data class TaskPaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean
)

// The CRUD list endpoint returns data as an array,
// with pagination as a sibling of data.
@Serializable
data class TaskListResponse(
    val success: Boolean,
    val data: List<TaskDto> = emptyList(),
    val pagination: TaskPaginationDto
)
