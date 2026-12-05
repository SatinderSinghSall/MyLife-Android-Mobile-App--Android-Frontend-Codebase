package com.mylife.app.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.journal.data.JournalRepository
import com.mylife.app.feature.journal.data.model.JournalCreateRequest
import com.mylife.app.feature.journal.data.model.JournalDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val repository: JournalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadEntries()
    }

    // -----------------------------------------------------
    // LOAD ENTRIES
    // -----------------------------------------------------

    fun loadEntries() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            fetchEntries(page = 1, append = false)
        }
    }

    // -----------------------------------------------------
    // REFRESH
    // -----------------------------------------------------

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    error = null
                )
            }

            fetchEntries(page = 1, append = false)
        }
    }

    // -----------------------------------------------------
    // LOAD MORE
    // -----------------------------------------------------

    fun loadMore() {
        val current = _uiState.value

        if (
            current.isLoading ||
            current.isLoadingMore ||
            !current.hasMorePages
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingMore = true)
            }

            fetchEntries(
                page = current.currentPage + 1,
                append = true
            )
        }
    }

    // -----------------------------------------------------
    // FETCH DATA
    // -----------------------------------------------------

    private suspend fun fetchEntries(
        page: Int,
        append: Boolean
    ) {
        val current = _uiState.value

        val result = repository.getJournalEntries(
            page = page,
            limit = 20,
            search = current.searchQuery
                .trim()
                .takeIf { it.isNotEmpty() },
            mood = null,
            sort = current.sortOrder
        )

        result.fold(
            onSuccess = { response ->
                _uiState.update { state ->
                    state.copy(
                        entries = if (append) {
                            (state.entries + response.data)
                                .distinctBy { it.id }
                        } else {
                            response.data
                        },
                        currentPage = response.pagination.page,
                        totalPages = response.pagination.totalPages,
                        totalEntries = response.pagination.total,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        error = null
                    )
                }
            },
            onFailure = { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        error = exception.message
                            ?: "Unable to load journal entries."
                    )
                }
            }
        )
    }

    // -----------------------------------------------------
    // SEARCH
    // -----------------------------------------------------

    fun search(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun submitSearch() {
        refresh()
    }

    fun clearSearch() {
        _uiState.update {
            it.copy(searchQuery = "")
        }
        refresh()
    }

    // -----------------------------------------------------
    // MOOD FILTER
    // -----------------------------------------------------

    fun setMood(mood: String?) {
        _uiState.update {
            it.copy(selectedMood = mood)
        }
    }

    // -----------------------------------------------------
    // SORT
    // -----------------------------------------------------

    fun setSortOrder(sort: String) {
        if (_uiState.value.sortOrder == sort) return

        _uiState.update {
            it.copy(sortOrder = sort)
        }

        refresh()
    }

    // -----------------------------------------------------
    // CREATE ENTRY
    // -----------------------------------------------------

    fun createEntry(
        request: JournalCreateRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    error = null
                )
            }

            repository.createJournalEntry(request)
                .fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                actionMessage = "Journal entry created successfully."
                            )
                        }

                        onSuccess()
                        refresh()
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                error = exception.message
                                    ?: "Unable to create journal entry."
                            )
                        }
                    }
                )
        }
    }

    // -----------------------------------------------------
    // UPDATE ENTRY
    // -----------------------------------------------------

    fun updateEntry(
        id: String,
        request: JournalCreateRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    error = null
                )
            }

            val changes = buildJsonObject {
                put("title", request.title)
                put("content", request.content)
                put("entryDate", request.entryDate)
                put("mood", request.mood)

                put(
                    "tags",
                    kotlinx.serialization.json.buildJsonArray {
                        request.tags.forEach { tag ->
                            add(
                                kotlinx.serialization.json.JsonPrimitive(tag)
                            )
                        }
                    }
                )
            }

            repository.updateJournalEntry(
                id = id,
                changes = changes
            ).fold(
                onSuccess = { updatedEntry ->
                    _uiState.update { state ->
                        state.copy(
                            entries = state.entries.map {
                                if (it.id == id) updatedEntry else it
                            },
                            isSaving = false,
                            actionMessage = "Journal entry updated successfully."
                        )
                    }

                    onSuccess()
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = exception.message
                                ?: "Unable to update journal entry."
                        )
                    }
                }
            )
        }
    }

    // -----------------------------------------------------
    // DELETE ENTRY
    // -----------------------------------------------------

    fun deleteEntry(
        entry: JournalDto
    ) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entry.id)
                .fold(
                    onSuccess = {
                        _uiState.update { state ->
                            state.copy(
                                entries = state.entries.filterNot {
                                    it.id == entry.id
                                },
                                totalEntries = (state.totalEntries - 1)
                                    .coerceAtLeast(0),
                                actionMessage = "Journal entry deleted."
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                error = exception.message
                                    ?: "Unable to delete journal entry."
                            )
                        }
                    }
                )
        }
    }

    // -----------------------------------------------------
    // CLEAR MESSAGES
    // -----------------------------------------------------

    fun clearMessage() {
        _uiState.update {
            it.copy(
                error = null,
                actionMessage = null
            )
        }
    }
}
