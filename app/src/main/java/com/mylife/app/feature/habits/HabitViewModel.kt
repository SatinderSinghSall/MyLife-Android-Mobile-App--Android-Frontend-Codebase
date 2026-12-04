package com.mylife.app.feature.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.habits.data.model.HabitCreateRequest
import com.mylife.app.feature.habits.data.model.HabitDto
import com.mylife.app.feature.habits.data.model.HabitLogCreateRequest
import com.mylife.app.feature.habits.data.model.HabitLogUpdateRequest
import com.mylife.app.feature.habits.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import retrofit2.Response

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadHabits()
    }

    // -----------------------------------------
    // LOAD HABITS
    // -----------------------------------------

    fun loadHabits() {
        val current = _uiState.value

        if (current.isLoading || current.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.habits.isEmpty(),
                    error = null
                )
            }

            try {
                val result = repository.getHabits(
                    page = 1,
                    frequency = current.selectedFrequency,
                    isArchived = current.showArchived.toString(),
                    search = current.searchQuery.takeIf {
                        it.isNotBlank()
                    }
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to load habits.")
                    )
                }

                _uiState.update {
                    it.copy(
                        habits = body.data,
                        currentPage = body.pagination?.page ?: 1,
                        totalPages = body.pagination?.totalPages ?: 1,
                        totalHabits = body.pagination?.total ?: body.data.size,
                        isLoading = false,
                        error = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load habits."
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

                val result = repository.getHabits(
                    page = 1,
                    frequency = state.selectedFrequency,
                    isArchived = state.showArchived.toString(),
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    }
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to refresh habits.")
                    )
                }

                _uiState.update {
                    it.copy(
                        habits = body.data,
                        currentPage = body.pagination?.page ?: 1,
                        totalPages = body.pagination?.totalPages ?: 1,
                        totalHabits = body.pagination?.total ?: body.data.size,
                        isRefreshing = false,
                        error = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Unable to refresh habits."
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
                val result = repository.getHabits(
                    page = state.currentPage + 1,
                    frequency = state.selectedFrequency,
                    isArchived = state.showArchived.toString(),
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    }
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to load more habits.")
                    )
                }

                _uiState.update { current ->
                    current.copy(
                        habits = (
                                current.habits + body.data
                                ).distinctBy { it.id },
                        currentPage = body.pagination?.page
                            ?: state.currentPage + 1,
                        totalPages = body.pagination?.totalPages
                            ?: current.totalPages,
                        totalHabits = body.pagination?.total
                            ?: current.totalHabits,
                        isLoadingMore = false
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        actionMessage = e.message
                            ?: "Unable to load more habits."
                    )
                }
            }
        }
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
        resetListAndLoad()
    }

    // -----------------------------------------
    // FREQUENCY FILTER
    // -----------------------------------------

    fun setFrequencyFilter(frequency: String?) {
        if (_uiState.value.selectedFrequency == frequency) return

        _uiState.update {
            it.copy(selectedFrequency = frequency)
        }

        resetListAndLoad()
    }

    // -----------------------------------------
    // ARCHIVED FILTER
    // -----------------------------------------

    fun setShowArchived(showArchived: Boolean) {
        if (_uiState.value.showArchived == showArchived) return

        _uiState.update {
            it.copy(showArchived = showArchived)
        }

        resetListAndLoad()
    }

    private fun resetListAndLoad() {
        _uiState.update {
            it.copy(
                habits = emptyList(),
                currentPage = 1,
                totalPages = 1,
                totalHabits = 0,
                error = null
            )
        }

        loadHabits()
    }

    // -----------------------------------------
    // GET SINGLE HABIT
    // -----------------------------------------

    fun loadHabit(id: String) {
        viewModelScope.launch {
            try {
                val result = repository.getHabit(id)
                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to load habit.")
                    )
                }

                _uiState.update {
                    it.copy(selectedHabit = body.data)
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message ?: "Unable to load habit."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // CREATE HABIT
    // -----------------------------------------

    fun createHabit(
        request: HabitCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Habit title is required.")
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
                val result = repository.createHabit(request)
                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to create habit.")
                    )
                }

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = "Habit created successfully."
                    )
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to create habit."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // UPDATE HABIT
    // -----------------------------------------

    fun updateHabit(
        id: String,
        request: HabitCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.title.isBlank()) {
            _uiState.update {
                it.copy(actionMessage = "Habit title is required.")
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
                    put("frequency", request.frequency)
                    put("weekdays", JsonArray(
                        request.weekdays.map {
                            JsonPrimitive(it)
                        }
                    ))
                    put("targetCount", request.targetCount)
                    put("color", request.color)

                    if (request.startDate != null) {
                        put("startDate", request.startDate)
                    }
                }

                val result = repository.updateHabit(id, changes)
                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to update habit.")
                    )
                }

                val updatedHabit = body.data

                _uiState.update { state ->
                    state.copy(
                        habits = state.habits.map {
                            if (it.id == id) updatedHabit else it
                        },
                        selectedHabit = if (
                            state.selectedHabit?.id == id
                        ) {
                            updatedHabit
                        } else {
                            state.selectedHabit
                        },
                        isSaving = false,
                        actionMessage = "Habit updated successfully."
                    )
                }

                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to update habit."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // ARCHIVE / RESTORE HABIT
    // -----------------------------------------

    fun setHabitArchived(
        habit: HabitDto,
        archived: Boolean
    ) {
        viewModelScope.launch {
            try {
                val changes = buildJsonObject {
                    put("isArchived", archived)
                }

                val result = repository.updateHabit(
                    habit.id,
                    changes
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to update habit.")
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        habits = state.habits.filterNot {
                            it.id == habit.id
                        },
                        selectedHabit = if (
                            state.selectedHabit?.id == habit.id
                        ) {
                            body.data
                        } else {
                            state.selectedHabit
                        },
                        actionMessage = if (archived) {
                            "Habit archived."
                        } else {
                            "Habit restored."
                        }
                    )
                }

                refresh()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to update habit."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // DELETE HABIT
    // -----------------------------------------

    fun deleteHabit(habit: HabitDto) {
        viewModelScope.launch {
            try {
                val result = repository.deleteHabit(habit.id)

                if (!result.isSuccessful) {
                    throw Exception(
                        errorMessage(result, "Unable to delete habit.")
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        habits = state.habits.filterNot {
                            it.id == habit.id
                        },
                        selectedHabit = if (
                            state.selectedHabit?.id == habit.id
                        ) null else state.selectedHabit,
                        totalHabits = (state.totalHabits - 1)
                            .coerceAtLeast(0),
                        actionMessage = "Habit deleted."
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to delete habit."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // COMPLETE HABIT
    // -----------------------------------------

    fun completeHabit(
        habit: HabitDto,
        completedCount: Int? = null,
        note: String = ""
    ) {
        viewModelScope.launch {
            try {
                val request = HabitLogCreateRequest(
                    date = LocalDate.now().toString(),
                    completedCount = completedCount,
                    note = note
                )

                val result = repository.completeHabit(
                    habitId = habit.id,
                    request = request
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to complete habit.")
                    )
                }

                _uiState.update {
                    it.copy(
                        actionMessage = "Habit completion saved."
                    )
                }

                loadHabitStats(habit.id)
                loadHabitLogs(habit.id)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to complete habit."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // HABIT HISTORY
    // -----------------------------------------

    fun loadHabitLogs(
        habitId: String,
        page: Int = 1,
        limit: Int = 30,
        from: String? = null,
        to: String? = null
    ) {
        viewModelScope.launch {
            try {
                val result = repository.getHabitLogs(
                    habitId = habitId,
                    page = page,
                    limit = limit,
                    from = from,
                    to = to
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to load habit history.")
                    )
                }

                _uiState.update {
                    it.copy(
                        habitLogs = if (page == 1) {
                            body.logs
                        } else {
                            (it.habitLogs + body.logs).distinctBy {
                                it.id
                            }
                        }
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to load habit history."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // UPDATE HABIT LOG
    // -----------------------------------------

    fun updateHabitLog(
        habitId: String,
        logId: String,
        request: HabitLogUpdateRequest
    ) {
        viewModelScope.launch {
            try {
                val result = repository.updateHabitLog(
                    habitId = habitId,
                    logId = logId,
                    request = request
                )

                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to update completion.")
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        habitLogs = state.habitLogs.map {
                            if (it.id == logId) body.data else it
                        },
                        actionMessage = "Completion updated."
                    )
                }

                loadHabitStats(habitId)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to update completion."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // DELETE HABIT LOG
    // -----------------------------------------

    fun deleteHabitLog(
        habitId: String,
        logId: String
    ) {
        viewModelScope.launch {
            try {
                val result = repository.deleteHabitLog(
                    habitId = habitId,
                    logId = logId
                )

                if (!result.isSuccessful) {
                    throw Exception(
                        errorMessage(result, "Unable to delete completion.")
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        habitLogs = state.habitLogs.filterNot {
                            it.id == logId
                        },
                        actionMessage = "Completion deleted."
                    )
                }

                loadHabitStats(habitId)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to delete completion."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // HABIT STATISTICS
    // -----------------------------------------

    fun loadHabitStats(habitId: String) {
        viewModelScope.launch {
            try {
                val result = repository.getHabitStats(habitId)
                val body = result.body()

                if (!result.isSuccessful || body == null) {
                    throw Exception(
                        errorMessage(result, "Unable to load habit statistics.")
                    )
                }

                _uiState.update {
                    it.copy(selectedHabitStats = body.data)
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to load habit statistics."
                    )
                }
            }
        }
    }

    // -----------------------------------------
    // SELECT HABIT
    // -----------------------------------------

    fun selectHabit(habit: HabitDto) {
        _uiState.update {
            it.copy(
                selectedHabit = habit,
                selectedHabitStats = null,
                habitLogs = emptyList()
            )
        }

        loadHabitStats(habit.id)
        loadHabitLogs(habit.id)
    }

    // -----------------------------------------
    // MESSAGES
    // -----------------------------------------

    fun clearMessage() {
        _uiState.update {
            it.copy(actionMessage = null)
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    // -----------------------------------------
    // API ERROR HELPER
    // -----------------------------------------

    private fun errorMessage(
        response: Response<*>,
        fallback: String
    ): String {
        return response.errorBody()
            ?.string()
            ?.takeIf { it.isNotBlank() }
            ?: fallback
    }
}
