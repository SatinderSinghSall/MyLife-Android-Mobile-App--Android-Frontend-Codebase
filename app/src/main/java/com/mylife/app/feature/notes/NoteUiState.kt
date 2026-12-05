package com.mylife.app.feature.notes

import com.mylife.app.feature.notes.data.model.NoteDto

data class NoteUiState(
    val notes: List<NoteDto> = emptyList(),

    val searchQuery: String = "",
    val selectedFilter: NoteFilter = NoteFilter.ACTIVE,
    val sortOrder: String = "-updatedAt",

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalNotes: Int = 0,

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val error: String? = null,
    val actionMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages

    val visibleNotes: List<NoteDto>
        get() = when (selectedFilter) {
            NoteFilter.ACTIVE -> notes.filterNot { it.isArchived }
            NoteFilter.PINNED -> notes.filter {
                it.isPinned && !it.isArchived
            }
            NoteFilter.ARCHIVED -> notes.filter { it.isArchived }
        }
}

enum class NoteFilter {
    ACTIVE,
    PINNED,
    ARCHIVED
}
