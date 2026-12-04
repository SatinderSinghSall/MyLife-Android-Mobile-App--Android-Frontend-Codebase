package com.mylife.app.feature.goals.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.goals.data.GoalRepository
import com.mylife.app.feature.goals.data.model.GoalCreateRequest
import com.mylife.app.feature.goals.data.model.GoalDto
import com.mylife.app.feature.goals.data.model.GoalMilestoneRequest
import com.mylife.app.feature.goals.presentation.state.GoalUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.serialization.json.buildJsonArray
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(GoalUiState())
    val uiState: kotlinx.coroutines.flow.StateFlow<GoalUiState> = _uiState

    private var searchJob: Job? = null

    init {
        loadGoals()
    }

    fun loadGoals() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            runCatching {
                repository.getGoals(
                    page = 1,
                    limit = PAGE_SIZE,
                    status = _uiState.value.selectedStatus,
                    category = _uiState.value.selectedCategory,
                    search = _uiState.value.searchQuery.ifBlank { null }
                )
            }.onSuccess { response ->
                _uiState.value = _uiState.value.copy(
                    goals = response.data,
                    currentPage = response.pagination?.page ?: 1,
                    totalPages = response.pagination?.totalPages ?: 1,
                    totalGoals = response.pagination?.total ?: response.data.size,
                    isLoading = false,
                    error = null
                )
            }.onFailure { error ->
                setError(error.message ?: "Unable to load goals.")
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRefreshing = true,
                error = null
            )

            runCatching {
                repository.getGoals(
                    page = 1,
                    limit = PAGE_SIZE,
                    status = _uiState.value.selectedStatus,
                    category = _uiState.value.selectedCategory,
                    search = _uiState.value.searchQuery.ifBlank { null }
                )
            }.onSuccess { response ->
                _uiState.value = _uiState.value.copy(
                    goals = response.data,
                    currentPage = response.pagination?.page ?: 1,
                    totalPages = response.pagination?.totalPages ?: 1,
                    totalGoals = response.pagination?.total ?: response.data.size,
                    isRefreshing = false,
                    error = null
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isRefreshing = false,
                    error = error.message ?: "Unable to refresh goals."
                )
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (
            state.isLoading ||
            state.isLoadingMore ||
            !state.hasMorePages
        ) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)

            runCatching {
                repository.getGoals(
                    page = state.currentPage + 1,
                    limit = PAGE_SIZE,
                    status = state.selectedStatus,
                    category = state.selectedCategory,
                    search = state.searchQuery.ifBlank { null }
                )
            }.onSuccess { response ->
                val existingIds = _uiState.value.goals.map { it.id }.toSet()
                val newGoals = response.data.filterNot { it.id in existingIds }

                _uiState.value = _uiState.value.copy(
                    goals = _uiState.value.goals + newGoals,
                    currentPage = response.pagination?.page ?: state.currentPage + 1,
                    totalPages = response.pagination?.totalPages ?: state.totalPages,
                    totalGoals = response.pagination?.total ?: state.totalGoals,
                    isLoadingMore = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoadingMore = false,
                    error = error.message ?: "Unable to load more goals."
                )
            }
        }
    }

    fun search(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(350)
            loadGoals()
        }
    }

    fun submitSearch() {
        searchJob?.cancel()
        loadGoals()
    }

    fun setStatusFilter(status: String?) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.value = _uiState.value.copy(selectedStatus = status)
        loadGoals()
    }

    fun setCategoryFilter(category: String?) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        loadGoals()
    }

    fun loadGoal(id: String, onLoaded: ((GoalDto) -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            runCatching {
                repository.getGoal(id)
            }.onSuccess { goal ->
                _uiState.value = _uiState.value.copy(
                    selectedGoal = goal,
                    isLoading = false
                )
                onLoaded?.invoke(goal)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Unable to load this goal."
                )
            }
        }
    }

    fun selectGoal(goal: GoalDto) {
        _uiState.value = _uiState.value.copy(
            selectedGoal = goal,
            error = null,
            actionMessage = null
        )
    }

    fun createGoal(
        title: String,
        description: String,
        category: String,
        startDate: String?,
        targetDate: String?,
        milestones: List<GoalMilestoneRequest>,
        onSuccess: () -> Unit
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            setError("Please enter a goal title.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                error = null,
                actionMessage = null
            )

            val request = GoalCreateRequest(
                title = cleanTitle,
                description = description.trim(),
                category = category.trim().ifBlank { "Personal" },
                startDate = startDate,
                targetDate = targetDate,
                milestones = milestones
            )

            runCatching {
                repository.createGoal(request)
            }.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    actionMessage = "Goal created successfully."
                )
                refreshAfterSave()
                onSuccess()
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = error.message ?: "Unable to create goal."
                )
            }
        }
    }

    fun updateGoal(
        goalId: String,
        title: String,
        description: String,
        category: String,
        status: String,
        startDate: String?,
        targetDate: String?,
        progress: Double,
        milestones: List<GoalMilestoneRequest>,
        onSuccess: () -> Unit
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            setError("Please enter a goal title.")
            return
        }

        if (progress !in 0.0..100.0) {
            setError("Progress must be between 0 and 100.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                error = null,
                actionMessage = null
            )

            val changes = buildJsonObject {
                put("title", cleanTitle)
                put("description", description.trim())
                put("category", category.trim().ifBlank { "Personal" })
                put("status", status)
                put("progress", progress)
                if (startDate != null) put("startDate", startDate)
                if (targetDate != null) put("targetDate", targetDate)
                put("milestones", buildJsonArray {
                    milestones.forEach { milestone ->
                        add(
                            buildJsonObject {
                                put("title", milestone.title)

                                milestone.targetDate?.let {
                                    put("targetDate", it)
                                }
                            }
                        )
                    }
                })
            }

            runCatching {
                repository.updateGoal(goalId, changes)
            }.onSuccess { updatedGoal ->
                _uiState.value = _uiState.value.copy(
                    selectedGoal = updatedGoal,
                    isSaving = false,
                    actionMessage = "Goal updated successfully."
                )
                refreshAfterSave()
                onSuccess()
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = error.message ?: "Unable to update goal."
                )
            }
        }
    }

    fun updateProgress(goal: GoalDto, progress: Double) {
        if (progress !in 0.0..100.0) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                error = null
            )

            val newStatus = if (progress >= 100.0) "completed" else goal.status
            val changes = buildJsonObject {
                put("progress", progress)
                put("status", newStatus)
            }

            runCatching {
                repository.updateGoal(goal.id, changes)
            }.onSuccess { updated ->
                _uiState.value = _uiState.value.copy(
                    selectedGoal = updated,
                    goals = _uiState.value.goals.map {
                        if (it.id == updated.id) updated else it
                    },
                    isSaving = false,
                    actionMessage = "Progress updated."
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = error.message ?: "Unable to update progress."
                )
            }
        }
    }

    fun updateGoalStatus(goal: GoalDto, status: String) {
        val allowed = setOf("active", "completed", "paused", "cancelled")
        if (status !in allowed) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)

            val changes = buildJsonObject {
                put("status", status)
                if (status == "completed") put("progress", 100.0)
            }

            runCatching {
                repository.updateGoal(goal.id, changes)
            }.onSuccess { updated ->
                _uiState.value = _uiState.value.copy(
                    selectedGoal = updated,
                    goals = _uiState.value.goals.map {
                        if (it.id == updated.id) updated else it
                    },
                    isSaving = false,
                    actionMessage = "Goal status updated."
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = error.message ?: "Unable to update goal status."
                )
            }
        }
    }

    fun deleteGoal(goal: GoalDto, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                error = null
            )

            runCatching {
                repository.deleteGoal(goal.id)
            }.onSuccess {
                _uiState.value = _uiState.value.copy(
                    goals = _uiState.value.goals.filterNot { it.id == goal.id },
                    selectedGoal = if (_uiState.value.selectedGoal?.id == goal.id) {
                        null
                    } else {
                        _uiState.value.selectedGoal
                    },
                    totalGoals = (_uiState.value.totalGoals - 1).coerceAtLeast(0),
                    isSaving = false,
                    actionMessage = "Goal deleted."
                )
                onSuccess()
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = error.message ?: "Unable to delete goal."
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(actionMessage = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun refreshAfterSave() {
        viewModelScope.launch {
            runCatching {
                repository.getGoals(
                    page = 1,
                    limit = PAGE_SIZE,
                    status = _uiState.value.selectedStatus,
                    category = _uiState.value.selectedCategory,
                    search = _uiState.value.searchQuery.ifBlank { null }
                )
            }.onSuccess { response ->
                _uiState.value = _uiState.value.copy(
                    goals = response.data,
                    currentPage = response.pagination?.page ?: 1,
                    totalPages = response.pagination?.totalPages ?: 1,
                    totalGoals = response.pagination?.total ?: response.data.size
                )
            }
        }
    }

    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
