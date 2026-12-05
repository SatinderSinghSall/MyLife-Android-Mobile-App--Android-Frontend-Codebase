package com.mylife.app.feature.journal.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JournalDto(
    @SerialName("_id")
    val id: String,

    val title: String = "My Journal",
    val content: String = "",
    val entryDate: String,
    val mood: String = "neutral",
    val tags: List<String> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class JournalCreateRequest(
    val title: String = "My Journal",
    val content: String,
    val entryDate: String,
    val mood: String = "neutral",
    val tags: List<String> = emptyList()
)

@Serializable
data class JournalPaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 1,
    val hasNextPage: Boolean = false,
    val hasPreviousPage: Boolean = false
)

@Serializable
data class JournalListResponse(
    val success: Boolean,
    val data: List<JournalDto> = emptyList(),
    val pagination: JournalPaginationDto
)
