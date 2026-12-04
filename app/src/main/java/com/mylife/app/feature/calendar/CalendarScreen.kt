package com.mylife.app.feature.calendar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.calendar.data.model.EventDto
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val calendarZone = ZoneId.of("Asia/Kolkata")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
    onAddEvent: () -> Unit = {},
    onEventClick: (EventDto) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedEvent by remember { mutableStateOf<EventDto?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val today = remember {
        LocalDate.now(calendarZone)
    }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            CalendarTopBar(
                eventCount = state.totalEvents,
                onRefresh = viewModel::refresh,
                isRefreshing = state.isRefreshing
            )
        },

        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddEvent,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                icon = {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        "Add event",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // MONTH NAVIGATION

            CalendarMonthHeader(
                month = state.displayedMonth,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth,
                onToday = viewModel::goToToday
            )

            // CALENDAR AND AGENDA

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when {

                    // INITIAL LOADING

                    state.isLoading && state.events.isEmpty() -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = 8.dp,
                                end = 16.dp,
                                bottom = 0.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                CalendarSkeleton()
                            }

                            item {
                                CalendarAgendaSkeleton()
                            }

                            items(3) {
                                CalendarEventSkeleton()
                            }
                        }
                    }

                    // ERROR

                    state.error != null && state.events.isEmpty() -> {
                        CalendarEmptyState(
                            isError = true,
                            title = "Couldn't load your calendar",
                            message = state.error
                                ?: "Please check your connection and try again.",
                            buttonText = "Try again",
                            onAction = viewModel::refresh
                        )
                    }

                    // CONTENT

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = 8.dp,
                                end = 16.dp,
                                bottom = 0.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {

                            // MONTH GRID

                            item {
                                CalendarMonthCard(
                                    month = state.displayedMonth,
                                    selectedDate = state.selectedDate,
                                    today = today,
                                    events = state.events,
                                    onDateSelected = viewModel::selectDate
                                )
                            }

                            // SELECTED DAY HEADER

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = state.selectedDate.format(
                                                DateTimeFormatter.ofPattern(
                                                    "EEEE, d MMMM",
                                                    Locale.getDefault()
                                                )
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = if (state.selectedDayEvents.size == 1) {
                                                "1 event scheduled"
                                            } else {
                                                "${state.selectedDayEvents.size} events scheduled"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (state.selectedDate != today) {
                                        TextButton(
                                            onClick = viewModel::goToToday,
                                            contentPadding = PaddingValues(
                                                horizontal = 10.dp
                                            )
                                        ) {
                                            Text("Today")
                                        }
                                    }
                                }
                            }

                            // ERROR WITH EXISTING CONTENT

                            if (state.error != null && state.events.isNotEmpty()) {
                                item {
                                    InlineCalendarError(
                                        message = state.error ?: "Unable to refresh.",
                                        onRetry = viewModel::refresh
                                    )
                                }
                            }

                            // EMPTY AGENDA

                            if (state.selectedDayEvents.isEmpty()) {
                                item {
                                    CalendarEmptyState(
                                        isError = false,
                                        title = "Nothing planned",
                                        message = "Your schedule is clear for this day. Add an event to get started.",
                                        buttonText = "Add event",
                                        onAction = onAddEvent,
                                        modifier = Modifier.fillParentMaxHeight(0.35f)
                                    )
                                }
                            } else {

                                // EVENTS

                                items(
                                    items = state.selectedDayEvents,
                                    key = { it.id }
                                ) { event ->
                                    CalendarEventCard(
                                        event = event,
                                        onClick = {
                                            selectedEvent = event
                                        }
                                    )
                                }
                            }

                            // PAGINATION

                            if (state.hasMorePages) {
                                item {
                                    OutlinedButton(
                                        onClick = viewModel::loadMore,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp),
                                        enabled = !state.isLoadingMore,
                                        shape = RoundedCornerShape(15.dp)
                                    ) {
                                        if (state.isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Loading...")
                                        } else {
                                            Text("Load more events")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Event details bottom sheet. The calendar itself remains unchanged.
    selectedEvent?.let { event ->
        ModalBottomSheet(
            onDismissRequest = { selectedEvent = null },
            sheetState = detailSheetState,
            dragHandle = {
                BottomSheetDefaults.DragHandle()
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            EventDetailsSheet(
                event = event,
                isDeleting = state.isDeleting,
                onClose = { selectedEvent = null },
                onEdit = {
                    selectedEvent = null
                    onEventClick(event)
                },
                onDelete = {
                    showDeleteConfirmation = true
                }
            )
        }
    }

    if (showDeleteConfirmation) {
        val eventToDelete = selectedEvent
        AlertDialog(
            onDismissRequest = {
                if (!state.isDeleting) showDeleteConfirmation = false
            },
            icon = {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete event?") },
            text = {
                Text(
                    "“${eventToDelete?.title.orEmpty()}” will be permanently deleted. " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        eventToDelete?.let {
                            viewModel.deleteEvent(event = it)
                        }
                        showDeleteConfirmation = false
                        selectedEvent = null
                    },
                    enabled = !state.isDeleting
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false },
                    enabled = !state.isDeleting
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --------------------------------------------------
// TOP BAR
// --------------------------------------------------

@Composable
private fun CalendarTopBar(
    eventCount: Int,
    onRefresh: () -> Unit,
    isRefreshing: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 2.dp, bottom = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "My Calendar",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$eventCount events in your calendar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(21.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = "Refresh calendar"
                    )
                }
            }
        }
    }
}

// --------------------------------------------------
// MONTH HEADER
// --------------------------------------------------

@Composable
private fun CalendarMonthHeader(
    month: java.time.YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 2.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = month.format(
                    DateTimeFormatter.ofPattern(
                        "MMMM yyyy",
                        Locale.getDefault()
                    )
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Select a date to view your agenda",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TextButton(
            onClick = onToday,
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Text("Today")
        }

        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                Icons.Outlined.ChevronLeft,
                contentDescription = "Previous month"
            )
        }

        IconButton(
            onClick = onNext,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = "Next month"
            )
        }
    }
}

// --------------------------------------------------
// MONTH GRID
// --------------------------------------------------

@Composable
private fun CalendarMonthCard(
    month: java.time.YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    events: List<EventDto>,
    onDateSelected: (LocalDate) -> Unit
) {
    val days = (1..month.lengthOfMonth()).map {
        month.atDay(it)
    }

    // Monday-first calendar
    val firstDayOffset = month.atDay(1).dayOfWeek.value - 1
    val calendarCells = List(firstDayOffset) { null } + days
    val weeks = calendarCells.chunked(7)

    val weekDays = listOf(
        "M", "T", "W", "T", "F", "S", "S"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 12.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                            )
                        } else {
                            val hasEvents = events.any { event ->
                                eventDateInCalendarZone(event) == date
                            }

                            CalendarDayCell(
                                date = date,
                                selected = date == selectedDate,
                                isToday = date == today,
                                hasEvents = hasEvents,
                                onClick = {
                                    onDateSelected(date)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    repeat(7 - week.size) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.15f)
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// DAY CELL
// --------------------------------------------------

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    selected: Boolean,
    isToday: Boolean,
    hasEvents: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = when {
        selected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }

    val numberColor = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier
            .aspectRatio(1.15f)
            .clip(RoundedCornerShape(13.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(29.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isToday && !selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer
                        )
                )
            }

            Text(
                text = date.dayOfMonth.toString(),
                color = if (isToday && !selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    numberColor
                },
                fontWeight = if (selected || isToday) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    when {
                        !hasEvents -> Color.Transparent
                        selected -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
        )
    }
}

// --------------------------------------------------
// EVENT CARD
// --------------------------------------------------

@Composable
private fun CalendarEventCard(
    event: EventDto,
    onClick: () -> Unit
) {
    val eventColor = parseCalendarColor(event.color)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 13.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 5.dp, height = 58.dp)
                    .clip(CircleShape)
                    .background(eventColor)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (event.allDay) {
                        "All day"
                    } else {
                        formatCalendarEventTime(
                            event.startAt,
                            event.endAt
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                if (event.location.isNotBlank()) {
                    Text(
                        text = event.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// --------------------------------------------------
// EMPTY AND ERROR STATE
// --------------------------------------------------

@Composable
private fun CalendarEmptyState(
    isError: Boolean,
    title: String,
    message: String,
    buttonText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 18.dp,
                bottom = 0.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceContainerLow
                )
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
        ) {
            Surface(
                modifier = Modifier.size(68.dp),
                shape = CircleShape,
                color = if (isError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    if (isError) {
                        Text(
                            text = "!",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    } else {
                        Icon(
                            Icons.Outlined.EventBusy,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(buttonText)
            }
        }
    }
}

@Composable
private fun InlineCalendarError(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

// --------------------------------------------------
// SKELETON LOADING
// --------------------------------------------------

@Composable
private fun CalendarSkeleton() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            repeat(5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(7) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarAgendaSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(19.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.35f)
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
    }
}

@Composable
private fun CalendarEventSkeleton() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 5.dp, height = 55.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(15.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(11.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

// --------------------------------------------------
// DATE AND TIME HELPERS
// --------------------------------------------------

private fun eventDateInCalendarZone(event: EventDto): LocalDate? {
    return runCatching {
        OffsetDateTime.parse(event.startAt)
            .atZoneSameInstant(calendarZone)
            .toLocalDate()
    }.recoverCatching {
        LocalDate.parse(event.startAt.substringBefore("T"))
    }.getOrNull()
}

private fun formatCalendarEventTime(
    startAt: String,
    endAt: String
): String {
    fun format(value: String): String {
        return runCatching {
            OffsetDateTime.parse(value)
                .atZoneSameInstant(calendarZone)
                .toLocalTime()
                .format(DateTimeFormatter.ofPattern("h:mm a"))
        }.recoverCatching {
            LocalTime.parse(value.substringAfter("T").take(5))
                .format(DateTimeFormatter.ofPattern("h:mm a"))
        }.getOrDefault(value)
    }

    return "${format(startAt)} – ${format(endAt)}"
}

private fun parseCalendarColor(value: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(value))
    }.getOrDefault(Color(0xFF6750A4))
}


@Composable
private fun EventDetailsSheet(
    event: EventDto,
    isDeleting: Boolean,
    onClose: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val eventColor = parseCalendarColor(event.color)
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
            .padding(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Surface(
                    color = eventColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (event.allDay) "ALL-DAY EVENT" else "CALENDAR EVENT",
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = eventColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onClose, enabled = !isDeleting) {
                Icon(Icons.Outlined.Close, contentDescription = "Close event details")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                EventDetailRow(
                    icon = Icons.Outlined.CalendarMonth,
                    label = "Date",
                    value = runCatching {
                        OffsetDateTime.parse(event.startAt)
                            .atZoneSameInstant(calendarZone)
                            .toLocalDate()
                            .format(dateFormatter)
                    }.getOrElse {
                        event.startAt.substringBefore("T")
                    }
                )
                EventDetailRow(
                    icon = Icons.Outlined.Schedule,
                    label = "Time",
                    value = if (event.allDay) {
                        "All day"
                    } else {
                        formatCalendarEventTime(event.startAt, event.endAt)
                    }
                )
                if (event.location.isNotBlank()) {
                    EventDetailRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Location",
                        value = event.location
                    )
                }
                if (event.repeat != "none") {
                    EventDetailRow(
                        icon = Icons.Outlined.EventRepeat,
                        label = "Repeats",
                        value = event.repeat.replaceFirstChar { it.uppercase() }
                    )
                }
                if (event.reminders.isNotEmpty()) {
                    val minutes = event.reminders.first().minutesBefore
                    EventDetailRow(
                        icon = Icons.Outlined.NotificationsActive,
                        label = "Reminder",
                        value = when {
                            minutes == 0 -> "At event time"
                            minutes < 60 -> "$minutes minutes before"
                            minutes % 60 == 0 -> "${minutes / 60} hour(s) before"
                            else -> "$minutes minutes before"
                        }
                    )
                }
            }
        }

        if (event.description.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    "Description",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    event.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDelete,
                enabled = !isDeleting,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text("Delete")
            }
            Button(
                onClick = onEdit,
                enabled = !isDeleting,
                modifier = Modifier.weight(1.25f),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text("Edit event")
            }
        }
    }
}

@Composable
private fun EventDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(13.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
