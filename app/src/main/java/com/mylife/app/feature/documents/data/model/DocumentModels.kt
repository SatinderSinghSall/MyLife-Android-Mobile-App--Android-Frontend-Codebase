package com.mylife.app.feature.documents.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DocumentDto(
    @SerialName("_id")
    val id: String,
    val originalName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val category: String = "General",
    val description: String = "",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class DocumentPaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 0
)

@Serializable
data class DocumentListResponse(
    val success: Boolean,
    val documents: List<DocumentDto> = emptyList(),
    val pagination: DocumentPaginationDto
)

@Serializable
data class DocumentUploadResponse(
    val success: Boolean,
    val message: String? = null,
    val data: DocumentDto
)

@Serializable
data class DocumentDetailsResponse(
    val success: Boolean,
    val data: DocumentDto
)

@Serializable
data class DocumentUpdateRequest(
    val category: String? = null,
    val description: String? = null
)

@Serializable
data class DocumentDeleteResponse(
    val success: Boolean,
    val message: String? = null
)
