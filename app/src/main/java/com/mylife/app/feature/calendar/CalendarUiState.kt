package com.mylife.app.feature.calendar

import com.mylife.app.feature.calendar.data.model.EventDto
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val events: List<EventDto> = emptyList(),

    val selectedDate: LocalDate = LocalDate.now(),
    val displayedMonth: YearMonth = YearMonth.now(),

    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,

    val error: String? = null,
    val actionMessage: String? = null,

    val searchQuery: String = "",
    val selectedAllDay: Boolean? = null,
    val selectedRepeat: String? = null,

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalEvents: Int = 0
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages

    val selectedDayEvents: List<EventDto>
        get() = events.filter { event ->
            runCatching {
                val eventDate = LocalDate.parse(
                    event.startAt.substringBefore("T")
                )
                eventDate == selectedDate
            }.getOrDefault(false)
        }

    val hasEvents: Boolean
        get() = events.isNotEmpty()
}