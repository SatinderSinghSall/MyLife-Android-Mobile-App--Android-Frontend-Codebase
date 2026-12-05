package com.mylife.app.feature.journal

import com.mylife.app.feature.journal.data.model.JournalDto

data class JournalUiState(
    val entries: List<JournalDto> = emptyList(),

    val searchQuery: String = "",
    val selectedMood: String? = null,
    val sortOrder: String = "-entryDate",

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalEntries: Int = 0,

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val error: String? = null,
    val actionMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages

    val visibleEntries: List<JournalDto>
        get() = if (selectedMood == null) {
            entries
        } else {
            entries.filter {
                it.mood.equals(selectedMood, ignoreCase = true)
            }
        }
}

object JournalMoods {
    const val HAPPY = "happy"
    const val EXCITED = "excited"
    const val CALM = "calm"
    const val NEUTRAL = "neutral"
    const val SAD = "sad"
    const val STRESSED = "stressed"
    const val ANGRY = "angry"
    const val GRATEFUL = "grateful"

    val all = listOf(
        HAPPY,
        EXCITED,
        CALM,
        NEUTRAL,
        SAD,
        STRESSED,
        ANGRY,
        GRATEFUL
    )
}