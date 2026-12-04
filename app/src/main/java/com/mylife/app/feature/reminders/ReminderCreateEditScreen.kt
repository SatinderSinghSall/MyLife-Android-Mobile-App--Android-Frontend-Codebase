package com.mylife.app.feature.reminders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mylife.app.feature.reminders.data.model.ReminderCreateRequest
import com.mylife.app.feature.reminders.data.model.ReminderDto
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private const val REMINDER_TIMEZONE = "Asia/Kolkata"

private val reminderRepeatOptions = listOf(
    "none" to "Does not repeat",
    "daily" to "Every day",
    "weekly" to "Every week",
    "monthly" to "Every month",
    "yearly" to "Every year"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderCreateEditScreen(
    reminder: ReminderDto? = null,
    viewModel: ReminderViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSaving = uiState.isSaving
    val isEditing = reminder != null
    val zone = remember { ZoneId.of(REMINDER_TIMEZONE) }

    var title by rememberSaveable(reminder?.id) {
        mutableStateOf(reminder?.title.orEmpty())
    }
    var description by rememberSaveable(reminder?.id) {
        mutableStateOf(reminder?.description.orEmpty())
    }

    val initialDateTime = remember(reminder?.id) {
        parseReminderDateTime(reminder?.remindAt)
    }
    var selectedDate by remember(reminder?.id) {
        mutableStateOf(initialDateTime.first)
    }
    var selectedTime by remember(reminder?.id) {
        mutableStateOf(initialDateTime.second)
    }
    var repeat by rememberSaveable(reminder?.id) {
        mutableStateOf(reminder?.repeat ?: "none")
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showRepeatMenu by remember { mutableStateOf(false) }
    var hasAttemptedSubmit by rememberSaveable(reminder?.id) {
        mutableStateOf(false)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, dd MMM yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val selectedDateTime = remember(selectedDate, selectedTime) {
        ZonedDateTime.of(selectedDate, selectedTime, zone)
    }
    val isDateTimeValid = selectedDateTime.isAfter(ZonedDateTime.now(zone))
    val titleError = when {
        hasAttemptedSubmit && title.isBlank() -> "A reminder title is required."
        hasAttemptedSubmit && title.trim().length > 150 -> "Use 150 characters or fewer."
        else -> null
    }
    val descriptionError = if (hasAttemptedSubmit && description.length > 2000) {
        "Description must be 2,000 characters or fewer."
    } else null
    val dateError = if (hasAttemptedSubmit && !isDateTimeValid) {
        "Choose a date and time in the future."
    } else null

    val mainError = validationError
        ?: uiState.error
        ?: uiState.actionMessage

    val canSubmit = !isSaving &&
            title.isNotBlank() &&
            title.trim().length <= 150 &&
            description.length <= 2000 &&
            isDateTimeValid

    fun submitReminder() {
        hasAttemptedSubmit = true
        validationError = when {
            title.isBlank() -> "Add a title before creating this reminder."
            title.trim().length > 150 -> "The title cannot exceed 150 characters."
            description.length > 2000 -> "The description cannot exceed 2,000 characters."
            !isDateTimeValid -> "Choose a future date and time for this reminder."
            else -> null
        }
        if (validationError != null) return

        val request = ReminderCreateRequest(
            title = title.trim(),
            description = description.trim(),
            remindAt = selectedDateTime.toOffsetDateTime().toString(),
            timezone = REMINDER_TIMEZONE,
            repeat = repeat,
            linkedEntityType = reminder?.linkedEntityType,
            linkedEntityId = reminder?.linkedEntityId
        )

        viewModel.clearMessage()
        if (reminder == null) {
            viewModel.createReminder(request = request, onSuccess = onSaved)
        } else {
            viewModel.updateReminder(
                id = reminder.id,
                request = request,
                onSuccess = onSaved
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 18.dp, top = 7.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            enabled = !isSaving,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Go back"
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEditing) "Edit reminder" else "New reminder",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEditing) "Update your reminder" else "Plan ahead. Stay on top of things.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Main form/API error is intentionally placed directly below the header.
                if (mainError != null && !isSaving) {
                    ErrorBanner(
                        message = mainError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .padding(bottom = 10.dp)
                    )
                }
                if (isSaving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        enabled = !isSaving,
                        modifier = Modifier.weight(0.9f).height(52.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cancel", maxLines = 1)
                    }
                    Button(
                        onClick = ::submitReminder,
                        enabled = canSubmit,
                        modifier = Modifier.weight(1.6f).height(52.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(19.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Saving…")
                        } else {
                            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = if (isEditing) "Save changes" else "Create reminder",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = if (isEditing) "Make an update" else "What's important?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add the details and choose when MyLife should remind you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FormSection(
                title = "Basic details",
                subtitle = "Give your reminder a clear name."
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving,
                    label = { Text("Reminder title") },
                    placeholder = { Text("e.g. Pay electricity bill") },
                    leadingIcon = {
                        Icon(Icons.Outlined.EditNote, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    isError = titleError != null,
                    supportingText = {
                        Text(
                            text = titleError ?: "${title.length}/150 · Required",
                            color = if (titleError != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        validationError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving,
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Add any useful details") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(15.dp),
                    isError = descriptionError != null,
                    supportingText = {
                        Text(
                            text = descriptionError ?: "${description.length}/2000",
                            color = if (descriptionError != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            FormSection(
                title = "Reminder schedule",
                subtitle = "Choose a future date and a convenient time."
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DateTimeSelector(
                        modifier = Modifier.weight(1.1f),
                        label = "DATE",
                        value = selectedDate.format(dateFormatter),
                        enabled = !isSaving,
                        icon = {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        onClick = { showDatePicker = true }
                    )
                    DateTimeSelector(
                        modifier = Modifier.weight(0.9f),
                        label = "TIME",
                        value = selectedTime.format(timeFormatter),
                        enabled = !isSaving,
                        icon = {
                            Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        onClick = { showTimePicker = true }
                    )
                }
                if (dateError != null) {
                    InlineFieldError(message = dateError!!)
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${selectedDate.format(dateFormatter)} at ${selectedTime.format(timeFormatter)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            FormSection(
                title = "Repeat",
                subtitle = "Choose how often this reminder repeats."
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showRepeatMenu = true },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Icon(Icons.Outlined.Repeat, contentDescription = null)
                        Spacer(Modifier.width(9.dp))
                        Text(
                            reminderRepeatOptions.firstOrNull { it.first == repeat }?.second ?: "Does not repeat",
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("Change", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                    DropdownMenu(
                        expanded = showRepeatMenu,
                        onDismissRequest = { showRepeatMenu = false }
                    ) {
                        reminderRepeatOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.second) },
                                leadingIcon = {
                                    if (repeat == option.first) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                onClick = {
                                    repeat = option.first
                                    showRepeatMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { if (!isSaving) showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            validationError = null
                        }
                        showDatePicker = false
                    },
                    enabled = !isSaving
                ) { Text("Apply date") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }, enabled = !isSaving) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text("Choose reminder date", modifier = Modifier.padding(start = 24.dp, top = 20.dp))
                },
                showModeToggle = true
            )
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { if (!isSaving) showTimePicker = false },
            title = { Text("Choose reminder time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                        validationError = null
                        showTimePicker = false
                    },
                    enabled = !isSaving
                ) { Text("Apply time") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }, enabled = !isSaving) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)) {
                Icon(
                    Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(7.dp).size(19.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Please check this",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun InlineFieldError(message: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun FormSection(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            content()
        }
    }
}

@Composable
private fun DateTimeSelector(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    enabled: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(112.dp).clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                icon()
                Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.5f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text("Tap to change", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun parseReminderDateTime(value: String?): Pair<LocalDate, LocalTime> {
    val zone = ZoneId.of(REMINDER_TIMEZONE)
    if (value.isNullOrBlank()) {
        val nextHour = ZonedDateTime.now(zone).plusHours(1).withSecond(0).withNano(0)
        return nextHour.toLocalDate() to nextHour.toLocalTime()
    }
    return try {
        val dateTime = try {
            OffsetDateTime.parse(value).atZoneSameInstant(zone)
        } catch (_: Exception) {
            Instant.parse(value).atZone(zone)
        }
        dateTime.toLocalDate() to dateTime.toLocalTime()
    } catch (_: Exception) {
        val nextHour = ZonedDateTime.now(zone).plusHours(1).withSecond(0).withNano(0)
        nextHour.toLocalDate() to nextHour.toLocalTime()
    }
}
