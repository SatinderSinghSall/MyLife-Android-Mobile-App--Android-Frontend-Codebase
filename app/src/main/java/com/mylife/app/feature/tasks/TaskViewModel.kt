package com.mylife.app.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.tasks.data.TaskRepository
import com.mylife.app.feature.tasks.data.model.TaskCreateRequest
import com.mylife.app.feature.tasks.data.model.TaskDto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonNull

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        val current = _uiState.value
        if (current.isLoading || current.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.tasks.isEmpty(),
                    error = null
                )
            }

            try {
                val result = repository.getTasks(
                    page = 1,
                    status = current.selectedStatus,
                    priority = current.selectedPriority,
                    search = current.searchQuery.takeIf { it.isNotBlank() }
                )

                _uiState.update {
                    it.copy(
                        tasks = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalTasks = result.pagination.total,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load tasks."
                    )
                }
            }
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isRefreshing = true, error = null)
            }

            try {
                val state = _uiState.value
                val result = repository.getTasks(
                    page = 1,
                    status = state.selectedStatus,
                    priority = state.selectedPriority,
                    search = state.searchQuery.takeIf { it.isNotBlank() }
                )

                _uiState.update {
                    it.copy(
                        tasks = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalTasks = result.pagination.total,
                        isRefreshing = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Unable to refresh tasks."
                    )
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (
            state.isLoading ||
            state.isRefreshing ||
            state.isLoadingMore ||
            !state.hasMorePages
        ) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            try {
                val result = repository.getTasks(
                    page = state.currentPage + 1,
                    status = state.selectedStatus,
                    priority = state.selectedPriority,
                    search = state.searchQuery.takeIf { it.isNotBlank() }
                )

                _uiState.update { current ->
                    current.copy(
                        tasks = (current.tasks + result.data).distinctBy { it.id },
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalTasks = result.pagination.total,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        actionMessage = e.message ?: "Unable to load more tasks."
                    )
                }
            }
        }
    }

    fun setStatusFilter(status: String?) {
        if (_uiState.value.selectedStatus == status) return

        _uiState.update {
            it.copy(
                selectedStatus = status,
                tasks = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }
        loadTasks()
    }

    fun setPriorityFilter(priority: String?) {
        if (_uiState.value.selectedPriority == priority) return

        _uiState.update {
            it.copy(
                selectedPriority = priority,
                tasks = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }
        loadTasks()
    }

    fun search(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        // Call search explicitly from the screen when the user submits.
    }

    fun submitSearch() {
        _uiState.update {
            it.copy(
                tasks = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
        }
        loadTasks()
    }

    fun createTask(request: TaskCreateRequest, onSuccess: () -> Unit = {}) {
        if (request.title.isBlank()) {
            _uiState.update { it.copy(actionMessage = "Task title is required.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, actionMessage = null) }

            try {
                repository.createTask(request)
                _uiState.update { it.copy(isSaving = false) }
                refresh()
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message ?: "Unable to create task."
                    )
                }
            }
        }
    }

    fun updateTaskStatus(task: TaskDto, status: String) {
        viewModelScope.launch {
            val changes = buildJsonObject {
                put("status", status)
            }

            try {
                val updated = repository.updateTask(task.id, changes)

                _uiState.update { state ->
                    state.copy(
                        tasks = state.tasks.map {
                            if (it.id == task.id) updated else it
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(actionMessage = e.message ?: "Unable to update task.")
                }
            }
        }
    }

    fun updateTaskPriority(task: TaskDto, priority: String) {
        viewModelScope.launch {
            try {
                val updated = repository.updateTask(
                    task.id,
                    buildJsonObject { put("priority", priority) }
                )

                _uiState.update { state ->
                    state.copy(
                        tasks = state.tasks.map {
                            if (it.id == task.id) updated else it
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(actionMessage = e.message ?: "Unable to update priority.")
                }
            }
        }
    }

    fun deleteTask(task: TaskDto) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task.id)

                _uiState.update { state ->
                    state.copy(
                        tasks = state.tasks.filterNot { it.id == task.id },
                        totalTasks = (state.totalTasks - 1).coerceAtLeast(0),
                        actionMessage = "Task deleted."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(actionMessage = e.message ?: "Unable to delete task.")
                }
            }
        }
    }


    fun updateTask(
        id: String,
        request: TaskCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Task title is required.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, actionMessage = null)
            }

            try {
                val changes = buildJsonObject {
                    put("title", request.title)
                    put("description", request.description)
                    put("status", request.status)
                    put("priority", request.priority)

                    if (request.dueDate == null) {
                        put("dueDate", kotlinx.serialization.json.JsonNull)
                    } else {
                        put("dueDate", request.dueDate)
                    }

                    put("tags", kotlinx.serialization.json.JsonArray(
                        request.tags.map {
                            kotlinx.serialization.json.JsonPrimitive(it)
                        }
                    ))
                }

                val updated = repository.updateTask(id, changes)

                _uiState.update { state ->
                    state.copy(
                        tasks = state.tasks.map {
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
                        actionMessage = e.message ?: "Unable to update task."
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }
}
