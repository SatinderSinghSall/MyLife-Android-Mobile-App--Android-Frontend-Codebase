package com.mylife.app.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.calendar.data.EventRepository
import com.mylife.app.feature.calendar.data.model.EventCreateRequest
import com.mylife.app.feature.calendar.data.model.EventDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val timezone = ZoneId.of("Asia/Kolkata")

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    // ------------------------------------------------
    // LOAD EVENTS FOR DISPLAYED MONTH
    // ------------------------------------------------

    fun loadEvents() {
        val state = _uiState.value

        if (state.isLoading || state.isRefreshing) return

        loadMonthEvents(
            month = state.displayedMonth,
            page = 1,
            refreshing = false
        )
    }

    private fun loadMonthEvents(
        month: YearMonth,
        page: Int,
        refreshing: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !refreshing && page == 1,
                    isRefreshing = refreshing,
                    error = null
                )
            }

            try {
                val from = month.atDay(1)
                    .atStartOfDay(timezone)
                    .toOffsetDateTime()
                    .toString()

                val to = month.atEndOfMonth()
                    .atTime(23, 59, 59)
                    .atZone(timezone)
                    .toOffsetDateTime()
                    .toString()

                val current = _uiState.value

                val result = withContext(Dispatchers.IO) {
                    repository.getEvents(
                        page = page,
                        limit = 100,
                        search = current.searchQuery
                            .takeIf { it.isNotBlank() },
                        allDay = current.selectedAllDay,
                        repeat = current.selectedRepeat,
                        sort = "startAt",
                        from = from,
                        to = to
                    )
                }

                _uiState.update { old ->
                    old.copy(
                        events = if (page == 1) {
                            result.data
                        } else {
                            old.events + result.data
                        },
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalEvents = result.pagination.total,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = e.message
                            ?: "Unable to load calendar events."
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

        loadMonthEvents(
            month = _uiState.value.displayedMonth,
            page = 1,
            refreshing = true
        )
    }

    // ------------------------------------------------
    // MONTH NAVIGATION
    // ------------------------------------------------

    fun nextMonth() {
        val next = _uiState.value.displayedMonth.plusMonths(1)

        _uiState.update {
            it.copy(
                displayedMonth = next,
                selectedDate = next.atDay(1),
                events = emptyList()
            )
        }

        loadMonthEvents(next, 1, false)
    }

    fun previousMonth() {
        val previous = _uiState.value.displayedMonth.minusMonths(1)

        _uiState.update {
            it.copy(
                displayedMonth = previous,
                selectedDate = previous.atDay(1),
                events = emptyList()
            )
        }

        loadMonthEvents(previous, 1, false)
    }

    fun goToToday() {
        val today = LocalDate.now(timezone)
        val month = YearMonth.from(today)

        _uiState.update {
            it.copy(
                displayedMonth = month,
                selectedDate = today,
                events = emptyList()
            )
        }

        loadMonthEvents(month, 1, false)
    }

    // ------------------------------------------------
    // SELECT DATE
    // ------------------------------------------------

    fun selectDate(date: LocalDate) {
        val newMonth = YearMonth.from(date)
        val oldMonth = _uiState.value.displayedMonth

        _uiState.update {
            it.copy(
                selectedDate = date,
                displayedMonth = newMonth
            )
        }

        if (newMonth != oldMonth) {
            _uiState.update {
                it.copy(
                    events = emptyList(),
                    currentPage = 1
                )
            }

            loadMonthEvents(
                month = newMonth,
                page = 1,
                refreshing = false
            )
        }
    }

    // ------------------------------------------------
    // PAGINATION
    // ------------------------------------------------

    fun loadMore() {
        val state = _uiState.value

        if (!state.hasMorePages ||
            state.isLoading ||
            state.isLoadingMore ||
            state.isRefreshing
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingMore = true)
            }

            try {
                val month = _uiState.value.displayedMonth

                val from = month.atDay(1)
                    .atStartOfDay(timezone)
                    .toOffsetDateTime()
                    .toString()

                val to = month.atEndOfMonth()
                    .atTime(23, 59, 59)
                    .atZone(timezone)
                    .toOffsetDateTime()
                    .toString()

                val current = _uiState.value

                val result = withContext(Dispatchers.IO) {
                    repository.getEvents(
                        page = current.currentPage + 1,
                        limit = 100,
                        search = current.searchQuery
                            .takeIf { it.isNotBlank() },
                        allDay = current.selectedAllDay,
                        repeat = current.selectedRepeat,
                        sort = "startAt",
                        from = from,
                        to = to
                    )
                }

                _uiState.update {
                    it.copy(
                        events = it.events + result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalEvents = result.pagination.total,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        error = e.message
                            ?: "Unable to load more events."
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
                events = emptyList(),
                currentPage = 1
            )
        }

        loadMonthEvents(
            month = _uiState.value.displayedMonth,
            page = 1,
            refreshing = false
        )
    }

    // ------------------------------------------------
    // FILTERS
    // ------------------------------------------------

    fun setAllDayFilter(value: Boolean?) {
        _uiState.update {
            it.copy(
                selectedAllDay = value,
                events = emptyList(),
                currentPage = 1
            )
        }

        loadMonthEvents(
            _uiState.value.displayedMonth,
            1,
            false
        )
    }

    fun setRepeatFilter(value: String?) {
        _uiState.update {
            it.copy(
                selectedRepeat = value,
                events = emptyList(),
                currentPage = 1
            )
        }

        loadMonthEvents(
            _uiState.value.displayedMonth,
            1,
            false
        )
    }

    // ------------------------------------------------
    // CREATE EVENT
    // ------------------------------------------------

    fun createEvent(
        request: EventCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    error = null,
                    actionMessage = null
                )
            }

            try {
                withContext(Dispatchers.IO) {
                    repository.createEvent(request)
                }

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = "Event created successfully."
                    )
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Unable to create event."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // UPDATE EVENT
    // ------------------------------------------------

    fun updateEvent(
        id: String,
        changes: JsonObject,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    error = null,
                    actionMessage = null
                )
            }

            try {
                withContext(Dispatchers.IO) {
                    repository.updateEvent(id, changes)
                }

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = "Event updated successfully."
                    )
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Unable to update event."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // DELETE EVENT
    // ------------------------------------------------

    fun deleteEvent(
        event: EventDto,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDeleting = true,
                    error = null,
                    actionMessage = null
                )
            }

            try {
                withContext(Dispatchers.IO) {
                    repository.deleteEvent(event.id)
                }

                _uiState.update {
                    it.copy(
                        events = it.events.filterNot { item ->
                            item.id == event.id
                        },
                        totalEvents = (it.totalEvents - 1).coerceAtLeast(0),
                        isDeleting = false,
                        actionMessage = "Event deleted successfully."
                    )
                }

                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        error = e.message ?: "Unable to delete event."
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // CLEAR MESSAGES
    // ------------------------------------------------

    fun clearMessage() {
        _uiState.update {
            it.copy(
                actionMessage = null,
                error = null
            )
        }
    }
}
