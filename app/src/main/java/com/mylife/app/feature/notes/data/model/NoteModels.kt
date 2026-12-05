package com.mylife.app.feature.notes.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoteDto(
    @SerialName("_id")
    val id: String,
    val title: String = "Untitled",
    val content: String = "",
    val color: String = "#FFFFFF",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class NoteCreateRequest(
    val title: String,
    val content: String = "",
    val color: String = "#FFFFFF",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val tags: List<String> = emptyList()
)

@Serializable
data class NotePaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean
)

@Serializable
data class NoteListResponse(
    val success: Boolean,
    val data: List<NoteDto> = emptyList(),
    val pagination: NotePaginationDto
)
