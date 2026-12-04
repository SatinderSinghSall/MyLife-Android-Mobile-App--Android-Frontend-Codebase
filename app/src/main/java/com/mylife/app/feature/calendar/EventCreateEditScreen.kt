package com.mylife.app.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.calendar.data.model.EventCreateRequest
import com.mylife.app.feature.calendar.data.model.EventDto
import com.mylife.app.feature.calendar.data.model.EventReminderRequest
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val eventZone: ZoneId = ZoneId.of("Asia/Kolkata")

private val eventColors = listOf(
    "#6750A4", "#386A20", "#0061A4", "#BA1A1A",
    "#7D5260", "#8C5000", "#006B5E", "#49454F"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventCreateEditScreen(
    viewModel: CalendarViewModel,
    event: EventDto?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaving = state.isSaving
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    val initialStart = remember(event?.id) {
        event?.startAt?.toLocalDateTimeInEventZone()
            ?: LocalDate.now(eventZone).atTime(9, 0)
    }
    val initialEnd = remember(event?.id) {
        event?.endAt?.toLocalDateTimeInEventZone()
            ?: initialStart.plusHours(1)
    }

    var title by remember(event?.id) { mutableStateOf(event?.title.orEmpty()) }
    var description by remember(event?.id) { mutableStateOf(event?.description.orEmpty()) }
    var location by remember(event?.id) { mutableStateOf(event?.location.orEmpty()) }
    var startDate by remember(event?.id) { mutableStateOf(initialStart.toLocalDate()) }
    var endDate by remember(event?.id) { mutableStateOf(initialEnd.toLocalDate()) }
    var startTime by remember(event?.id) { mutableStateOf(initialStart.toLocalTime()) }
    var endTime by remember(event?.id) { mutableStateOf(initialEnd.toLocalTime()) }
    var allDay by remember(event?.id) { mutableStateOf(event?.allDay ?: false) }
    var selectedColor by remember(event?.id) { mutableStateOf(event?.color ?: "#6750A4") }
    var repeat by remember(event?.id) { mutableStateOf(event?.repeat ?: "none") }
    var reminderMinutes by remember(event?.id) {
        mutableIntStateOf(event?.reminders?.firstOrNull()?.minutesBefore ?: 10)
    }
    var reminderEnabled by remember(event?.id) {
        mutableStateOf(event?.reminders?.isNotEmpty() ?: true)
    }

    var titleTouched by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val titleError = titleTouched && title.isBlank()
    val dateError = validationError?.contains("date", ignoreCase = true) == true ||
            validationError?.contains("time", ignoreCase = true) == true

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val canSave = title.isNotBlank() && !isSaving

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                        .height(58.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        enabled = !isSaving
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = if (event == null) "Create event" else "Edit event",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (event == null) "Plan something for your day"
                            else "Update your event details",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 2.dp
                ) {
                    Button(
                        onClick = {
                            titleTouched = true
                            validationError = when {
                                title.isBlank() -> "Please enter an event title."
                                title.trim().length > 150 -> "Event title must be 150 characters or fewer."
                                allDay && endDate < startDate ->
                                    "The end date cannot be before the start date."
                                !allDay && endDate.atTime(endTime) <= startDate.atTime(startTime) ->
                                    "The end date and time must be after the start."
                                else -> null
                            }

                            if (validationError != null) return@Button

                            val startDateTime = startDate.atTime(
                                if (allDay) LocalTime.MIDNIGHT else startTime
                            )
                            val endDateTime = endDate.atTime(
                                if (allDay) LocalTime.MIDNIGHT else endTime
                            )
                            val startIso = startDateTime.atZone(eventZone).toOffsetDateTime().toString()
                            val endIso = endDateTime.atZone(eventZone).toOffsetDateTime().toString()
                            val reminders = if (reminderEnabled) {
                                listOf(EventReminderRequest(reminderMinutes))
                            } else {
                                emptyList()
                            }

                            if (event == null) {
                                viewModel.createEvent(
                                    EventCreateRequest(
                                        title = title.trim(),
                                        description = description.trim(),
                                        startAt = startIso,
                                        endAt = endIso,
                                        allDay = allDay,
                                        timezone = eventZone.id,
                                        location = location.trim(),
                                        color = selectedColor,
                                        reminders = reminders,
                                        repeat = repeat
                                    ),
                                    onSuccess = onSaved
                                )
                            } else {
                                val changes = buildJsonObject {
                                    put("title", title.trim())
                                    put("description", description.trim())
                                    put("startAt", startIso)
                                    put("endAt", endIso)
                                    put("allDay", allDay)
                                    put("timezone", eventZone.id)
                                    put("location", location.trim())
                                    put("color", selectedColor)
                                    put("repeat", repeat)
                                    put("reminders", buildJsonArray {
                                        reminders.forEach { reminder ->
                                            add(buildJsonObject {
                                                put("minutesBefore", reminder.minutesBefore)
                                            })
                                        }
                                    })
                                }
                                viewModel.updateEvent(
                                    id = event.id,
                                    changes = changes,
                                    onSuccess = onSaved
                                )
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp)
                            .padding(top = 12.dp, bottom = 12.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Saving event...")
                        } else {
                            Icon(Icons.Outlined.Save, contentDescription = null)
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = if (event == null) "Create event" else "Save changes",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = if (event == null) "What's happening?" else "Event information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Add the details, choose when it happens, and set a reminder.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Server/API error remains visible in the form as well as the snackbar.
                state.error?.takeIf { it.isNotBlank() }?.let { message ->
                    ErrorMessageCard(message = message)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("Event details")

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleTouched = true
                            validationError = null
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Event title *") },
                        placeholder = { Text("e.g. Team meeting") },
                        singleLine = true,
                        isError = titleError,
                        supportingText = {
                            Text(
                                text = if (titleError) "Please enter an event title."
                                else "${title.length}/150"
                            )
                        },
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description") },
                        placeholder = { Text("Add more details...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Location") },
                        placeholder = { Text("Add a place or address") },
                        leadingIcon = {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("Date and time")

                    DateTimePickerField(
                        label = "Starts",
                        date = startDate,
                        time = startTime,
                        allDay = allDay,
                        enabled = !isSaving,
                        onDateClick = { showStartDatePicker = true },
                        onTimeClick = { showStartTimePicker = true }
                    )

                    DateTimePickerField(
                        label = "Ends",
                        date = endDate,
                        time = endTime,
                        allDay = allDay,
                        enabled = !isSaving,
                        onDateClick = { showEndDatePicker = true },
                        onTimeClick = { showEndTimePicker = true }
                    )

                    if (dateError) {
                        Text(
                            text = validationError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("All-day event", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Hide start and end times",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = allDay,
                            onCheckedChange = { allDay = it },
                            enabled = !isSaving
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("Appearance")
                    Text(
                        "Event color",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        eventColors.forEach { colorValue ->
                            val selected = selectedColor == colorValue
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colorValue.toComposeColor())
                                    .then(
                                        if (!isSaving) Modifier.clickable {
                                            selectedColor = colorValue
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Text(
                                        "✓",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    SectionLabel("Repeat")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RepeatChip("none", "Never", repeat, !isSaving) { repeat = it }
                        RepeatChip("daily", "Daily", repeat, !isSaving) { repeat = it }
                        RepeatChip("weekly", "Weekly", repeat, !isSaving) { repeat = it }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RepeatChip("monthly", "Monthly", repeat, !isSaving) { repeat = it }
                        RepeatChip("yearly", "Yearly", repeat, !isSaving) { repeat = it }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("Reminder")
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("Notify me before", fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (reminderEnabled) "Reminder enabled"
                                    else "No reminder for this event",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { reminderEnabled = it },
                                enabled = !isSaving
                            )
                        }
                    }

                    if (reminderEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 30, 60).forEach { minutes ->
                                FilterChip(
                                    selected = reminderMinutes == minutes,
                                    onClick = { reminderMinutes = minutes },
                                    enabled = !isSaving,
                                    label = {
                                        Text(if (minutes == 60) "1 hour" else "$minutes min")
                                    }
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            "You can update this event anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Full-screen progress layer; the existing form UI is unchanged.
        if (isSaving) {
            EventSavingOverlay(isEditing = event != null)
        }
    }

    if (showStartDatePicker) {
        EventDatePickerDialog(
            initialDate = startDate,
            enabled = !isSaving,
            onDismiss = { showStartDatePicker = false },
            onDateSelected = {
                startDate = it
                if (endDate < it) endDate = it
                validationError = null
                showStartDatePicker = false
            }
        )
    }

    if (showEndDatePicker) {
        EventDatePickerDialog(
            initialDate = endDate,
            enabled = !isSaving,
            onDismiss = { showEndDatePicker = false },
            onDateSelected = {
                endDate = it
                validationError = null
                showEndDatePicker = false
            }
        )
    }

    if (showStartTimePicker) {
        EventTimePickerDialog(
            initialTime = startTime,
            enabled = !isSaving,
            onDismiss = { showStartTimePicker = false },
            onTimeSelected = {
                startTime = it
                validationError = null
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        EventTimePickerDialog(
            initialTime = endTime,
            enabled = !isSaving,
            onDismiss = { showEndTimePicker = false },
            onTimeSelected = {
                endTime = it
                validationError = null
                showEndTimePicker = false
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ErrorMessageCard(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun DateTimePickerField(
    label: String,
    date: LocalDate,
    time: LocalTime,
    allDay: Boolean,
    enabled: Boolean,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            OutlinedButton(
                onClick = onDateClick,
                enabled = enabled,
                modifier = Modifier.weight(1.35f),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
            ) {
                Icon(
                    Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())),
                    maxLines = 1
                )
            }
            if (!allDay) {
                OutlinedButton(
                    onClick = onTimeClick,
                    enabled = enabled,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        time.format(DateTimeFormatter.ofPattern("h:mm a")),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun RepeatChip(
    value: String,
    label: String,
    selectedValue: String,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    FilterChip(
        selected = selectedValue == value,
        onClick = { onSelect(value) },
        enabled = enabled,
        label = { Text(label) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventDatePickerDialog(
    initialDate: LocalDate,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        )
                    }
                },
                enabled = enabled
            ) {
                Text("Select date")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = enabled) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(
            state = pickerState,
            showModeToggle = false,
            title = {
                Text(
                    "Choose date",
                    modifier = Modifier.padding(start = 24.dp, top = 20.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            headline = {
                Text(
                    pickerState.selectedDateMillis?.let { millis ->
                        Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                            .format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
                    } ?: "Select a date",
                    modifier = Modifier.padding(start = 24.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventTimePickerDialog(
    initialTime: LocalTime,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onTimeSelected: (LocalTime) -> Unit
) {
    val pickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = false
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Choose time",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TimePicker(
                    state = pickerState,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, enabled = enabled) {
                        Text("Cancel")
                    }
                    TextButton(
                        onClick = {
                            onTimeSelected(LocalTime.of(pickerState.hour, pickerState.minute))
                        },
                        enabled = enabled
                    ) {
                        Text("Select time")
                    }
                }
            }
        }
    }
}

private fun String.toLocalDateTimeInEventZone(): LocalDateTime {
    return runCatching {
        OffsetDateTime.parse(this)
            .atZoneSameInstant(eventZone)
            .toLocalDateTime()
    }.recoverCatching {
        LocalDateTime.parse(this)
    }.getOrElse {
        LocalDate.now(eventZone).atTime(9, 0)
    }
}

private fun String.toComposeColor(): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(this))
    }.getOrDefault(Color(0xFF6750A4))
}

@Composable
private fun EventSavingOverlay(
    isEditing: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.32f))
            .clickable(
                interactionSource = remember {
                    androidx.compose.foundation.interaction.MutableInteractionSource()
                },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 26.dp,
                    vertical = 30.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(46.dp),
                    strokeWidth = 4.dp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = if (isEditing) "Updating event" else "Creating event",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (isEditing) {
                        "Saving your changes. Please wait..."
                    } else {
                        "Adding your event to the calendar..."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
