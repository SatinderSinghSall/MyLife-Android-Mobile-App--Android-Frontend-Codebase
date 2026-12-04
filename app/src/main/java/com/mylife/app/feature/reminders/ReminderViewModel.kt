package com.mylife.app.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.reminders.data.ReminderRepository
import com.mylife.app.feature.reminders.data.model.ReminderCreateRequest
import com.mylife.app.feature.reminders.data.model.ReminderDto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val repository: ReminderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadReminders()
    }

    // -----------------------------------------
    // LOAD REMINDERS
    // -----------------------------------------

    fun loadReminders() {
        val current = _uiState.value

        if (current.isLoading || current.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.reminders.isEmpty(),
                    error = null
                )
            }

            try {
                val state = _uiState.value

                val result = repository.getReminders(
                    page = 1,
                    status = state.selectedStatus,
                    repeat = state.selectedRepeat,
                    search = state.searchQuery.takeIf { it.isNotBlank() }
                )

                _uiState.update {
                    it.copy(
                        reminders = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalReminders = result.pagination.total,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load reminders."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // REFRESH
    // -----------------------------------------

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

                val result = repository.getReminders(
                    page = 1,
                    status = state.selectedStatus,
                    repeat = state.selectedRepeat,
                    search = state.searchQuery.takeIf { it.isNotBlank() }
                )

                _uiState.update {
                    it.copy(
                        reminders = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalReminders = result.pagination.total,
                        isRefreshing = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Unable to refresh reminders."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // PAGINATION
    // -----------------------------------------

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
                val result = repository.getReminders(
                    page = state.currentPage + 1,
                    status = state.selectedStatus,
                    repeat = state.selectedRepeat,
                    search = state.searchQuery.takeIf { it.isNotBlank() }
                )

                _uiState.update { current ->
                    current.copy(
                        reminders = (
                                current.reminders + result.data
                                ).distinctBy { it.id },

                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalReminders = result.pagination.total,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        actionMessage = e.message
                            ?: "Unable to load more reminders."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // STATUS FILTER
    // -----------------------------------------

    fun setStatusFilter(status: String?) {
        if (_uiState.value.selectedStatus == status) return

        _uiState.update {
            it.copy(
                selectedStatus = status,
                reminders = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }

        loadReminders()
    }

    // -----------------------------------------
    // REPEAT FILTER
    // -----------------------------------------

    fun setRepeatFilter(repeat: String?) {
        if (_uiState.value.selectedRepeat == repeat) return

        _uiState.update {
            it.copy(
                selectedRepeat = repeat,
                reminders = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }

        loadReminders()
    }

    // -----------------------------------------
    // SEARCH
    // -----------------------------------------

    fun search(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun submitSearch() {
        _uiState.update {
            it.copy(
                reminders = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }

        loadReminders()
    }

    // -----------------------------------------
    // CREATE
    // -----------------------------------------

    fun createReminder(
        request: ReminderCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Reminder title is required.")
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
                repository.createReminder(request)

                _uiState.update {
                    it.copy(isSaving = false)
                }

                refresh()
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to create reminder."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // UPDATE
    // -----------------------------------------

    fun updateReminder(
        id: String,
        request: ReminderCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Reminder title is required.")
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
                    put("description", request.description)
                    put("remindAt", request.remindAt)
                    put("timezone", request.timezone)
                    put("repeat", request.repeat)

                    if (request.linkedEntityType == null) {
                        put("linkedEntityType", JsonNull)
                    } else {
                        put("linkedEntityType", request.linkedEntityType)
                    }

                    if (request.linkedEntityId == null) {
                        put("linkedEntityId", JsonNull)
                    } else {
                        put("linkedEntityId", request.linkedEntityId)
                    }
                }

                val updated = repository.updateReminder(id, changes)

                _uiState.update { state ->
                    state.copy(
                        reminders = state.reminders.map {
                            if (it.id == id) updated else it
                        },
                        isSaving = false
                    )
                }

                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to update reminder."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // UPDATE STATUS
    // -----------------------------------------

    fun updateReminderStatus(
        reminder: ReminderDto,
        status: String
    ) {
        viewModelScope.launch {
            try {
                val updated = repository.updateReminder(
                    reminder.id,
                    buildJsonObject {
                        put("status", status)
                    }
                )

                _uiState.update { state ->
                    state.copy(
                        reminders = state.reminders.map {
                            if (it.id == reminder.id) updated else it
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to update reminder status."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // DELETE
    // -----------------------------------------

    fun deleteReminder(reminder: ReminderDto) {
        viewModelScope.launch {
            try {
                repository.deleteReminder(reminder.id)

                _uiState.update { state ->
                    state.copy(
                        reminders = state.reminders.filterNot {
                            it.id == reminder.id
                        },
                        totalReminders = (
                                state.totalReminders - 1
                                ).coerceAtLeast(0),
                        actionMessage = "Reminder deleted."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to delete reminder."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // CLEAR MESSAGE
    // -----------------------------------------

    fun clearMessage() {
        _uiState.update {
            it.copy(actionMessage = null)
        }
    }
}
