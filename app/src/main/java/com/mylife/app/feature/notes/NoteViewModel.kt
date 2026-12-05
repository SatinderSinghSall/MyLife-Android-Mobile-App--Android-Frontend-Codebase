package com.mylife.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.notes.data.NoteRepository
import com.mylife.app.feature.notes.data.model.NoteCreateRequest
import com.mylife.app.feature.notes.data.model.NoteDto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    // ------------------------------------------------
    // LOAD NOTES
    // ------------------------------------------------

    fun loadNotes() {
        val current = _uiState.value

        if (current.isLoading || current.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.notes.isEmpty(),
                    error = null
                )
            }

            try {
                val result = repository.getNotes(
                    page = 1,
                    search = current.searchQuery.takeIf {
                        it.isNotBlank()
                    },
                    sort = current.sortOrder
                )

                _uiState.update {
                    it.copy(
                        notes = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalNotes = result.pagination.total,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load notes."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // REFRESH
    // ------------------------------------------------

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    error = null
                )
            }

            try {
                val state = _uiState.value

                val result = repository.getNotes(
                    page = 1,
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    },
                    sort = state.sortOrder
                )

                _uiState.update {
                    it.copy(
                        notes = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalNotes = result.pagination.total,
                        isRefreshing = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Unable to refresh notes."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // LOAD MORE
    // ------------------------------------------------

    fun loadMore() {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isRefreshing ||
            state.isLoadingMore ||
            !state.hasMorePages
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingMore = true)
            }

            try {
                val result = repository.getNotes(
                    page = state.currentPage + 1,
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    },
                    sort = state.sortOrder
                )

                _uiState.update { current ->
                    current.copy(
                        notes = (
                                current.notes + result.data
                                ).distinctBy { it.id },
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalNotes = result.pagination.total,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        actionMessage = e.message
                            ?: "Unable to load more notes."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // SEARCH
    // ------------------------------------------------

    fun search(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun submitSearch() {
        _uiState.update {
            it.copy(
                notes = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }

        loadNotes()
    }

    fun clearSearch() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                notes = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }

        loadNotes()
    }

    // ------------------------------------------------
    // FILTER
    // ------------------------------------------------

    fun setFilter(filter: NoteFilter) {
        if (_uiState.value.selectedFilter == filter) return

        _uiState.update {
            it.copy(selectedFilter = filter)
        }
    }

    // ------------------------------------------------
    // SORT
    // ------------------------------------------------

    fun setSortOrder(sort: String) {
        if (_uiState.value.sortOrder == sort) return

        _uiState.update {
            it.copy(
                sortOrder = sort,
                notes = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }

        loadNotes()
    }

    // ------------------------------------------------
    // CREATE NOTE
    // ------------------------------------------------

    fun createNote(
        request: NoteCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Note title is required.")
            }
            return
        }

        if (request.title.length > 200) {
            _uiState.update {
                it.copy(
                    actionMessage = "Title cannot exceed 200 characters."
                )
            }
            return
        }

        if (request.content.length > 50000) {
            _uiState.update {
                it.copy(
                    actionMessage = "Note content is too long."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                repository.createNote(request)

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        notes = emptyList(),
                        currentPage = 1,
                        totalPages = 1
                    )
                }

                refresh()
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to create note."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // UPDATE NOTE
    // ------------------------------------------------

    fun updateNote(
        id: String,
        request: NoteCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Note title is required.")
            }
            return
        }

        if (request.title.length > 200) {
            _uiState.update {
                it.copy(
                    actionMessage = "Title cannot exceed 200 characters."
                )
            }
            return
        }

        if (request.content.length > 50000) {
            _uiState.update {
                it.copy(
                    actionMessage = "Note content is too long."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                val changes = buildJsonObject {
                    put("title", request.title)
                    put("content", request.content)
                    put("color", request.color)
                    put("isPinned", request.isPinned)
                    put("isArchived", request.isArchived)

                    put(
                        "tags",
                        JsonArray(
                            request.tags.map {
                                kotlinx.serialization.json.JsonPrimitive(it)
                            }
                        )
                    )
                }

                val updated = repository.updateNote(id, changes)

                _uiState.update { state ->
                    state.copy(
                        notes = state.notes.map {
                            if (it.id == id) updated else it
                        },
                        isSaving = false,
                        actionMessage = "Note updated."
                    )
                }

                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to update note."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // PIN / UNPIN
    // ------------------------------------------------

    fun togglePin(note: NoteDto) {
        updateNoteField(
            note = note,
            field = "isPinned",
            value = !note.isPinned
        )
    }

    // ------------------------------------------------
    // ARCHIVE / RESTORE
    // ------------------------------------------------

    fun toggleArchive(note: NoteDto) {
        updateNoteField(
            note = note,
            field = "isArchived",
            value = !note.isArchived
        )
    }

    // ------------------------------------------------
    // UPDATE SINGLE FIELD
    // ------------------------------------------------

    private fun updateNoteField(
        note: NoteDto,
        field: String,
        value: Boolean
    ) {
        viewModelScope.launch {
            try {
                val changes = buildJsonObject {
                    put(field, value)
                }

                val updated = repository.updateNote(
                    note.id,
                    changes
                )

                _uiState.update { state ->
                    state.copy(
                        notes = state.notes.map {
                            if (it.id == note.id) updated else it
                        },
                        actionMessage = when (field) {
                            "isPinned" -> {
                                if (value) "Note pinned."
                                else "Note unpinned."
                            }

                            "isArchived" -> {
                                if (value) "Note archived."
                                else "Note restored."
                            }

                            else -> null
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to update note."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // DELETE NOTE
    // ------------------------------------------------

    fun deleteNote(note: NoteDto) {
        viewModelScope.launch {
            try {
                repository.deleteNote(note.id)

                _uiState.update { state ->
                    state.copy(
                        notes = state.notes.filterNot {
                            it.id == note.id
                        },
                        totalNotes = (state.totalNotes - 1)
                            .coerceAtLeast(0),
                        actionMessage = "Note deleted."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to delete note."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // MESSAGES
    // ------------------------------------------------

    fun clearMessage() {
        _uiState.update {
            it.copy(actionMessage = null)
        }
    }
}
