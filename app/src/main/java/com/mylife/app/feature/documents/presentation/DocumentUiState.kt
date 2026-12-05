package com.mylife.app.feature.documents.presentation

import com.mylife.app.feature.documents.data.model.DocumentDto

data class DocumentUiState(
    val documents: List<DocumentDto> = emptyList(),

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isUploading: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val isDownloading: Boolean = false,
    val isLoadingMore: Boolean = false,

    val error: String? = null,
    val downloadError: String? = null,

    val currentPage: Int = 1,
    val totalPages: Int = 0,
    val totalDocuments: Int = 0,

    val selectedCategory: String? = null,
    val searchQuery: String = "",

    val hasMorePages: Boolean = false
)
