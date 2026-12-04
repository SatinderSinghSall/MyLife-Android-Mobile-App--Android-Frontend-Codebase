package com.mylife.app.feature.habits

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.habits.data.model.HabitCreateRequest
import com.mylife.app.feature.habits.data.model.HabitDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

private val habitColors = listOf(
    "#6750A4",
    "#386A20",
    "#0061A4",
    "#BA1A1A",
    "#7D5260",
    "#8C5000",
    "#006B5E",
    "#49454F",
    "#D97706",
    "#0284C7"
)

private val habitWeekdays = listOf(
    "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitCreateEditScreen(
    viewModel: HabitViewModel,
    habit: HabitDto?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val isSaving = state.isSaving
    val isEditing = habit != null

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    val initialDate = remember(habit?.id) {
        habit?.startDate?.toHabitDate() ?: LocalDate.now()
    }

    var title by remember(habit?.id) {
        mutableStateOf(habit?.title.orEmpty())
    }

    var description by remember(habit?.id) {
        mutableStateOf(habit?.description.orEmpty())
    }

    var frequency by remember(habit?.id) {
        mutableStateOf(habit?.frequency ?: "daily")
    }

    var weekdays by remember(habit?.id) {
        mutableStateOf(habit?.weekdays?.toSet() ?: emptySet())
    }

    var targetCount by remember(habit?.id) {
        mutableIntStateOf(habit?.targetCount ?: 1)
    }

    var startDate by remember(habit?.id) {
        mutableStateOf(initialDate)
    }

    var selectedColor by remember(habit?.id) {
        mutableStateOf(habit?.color ?: "#6750A4")
    }

    var titleTouched by remember {
        mutableStateOf(false)
    }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val titleError = titleTouched && title.isBlank()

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

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),

            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.statusBars.only(
                                WindowInsetsSides.Top
                            )
                        )
                        .height(58.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.IconButton(
                        onClick = onBackClick,
                        enabled = !isSaving
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = if (isEditing) {
                                "Edit habit"
                            } else {
                                "Create habit"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (isEditing) {
                                "Update your routine"
                            } else {
                                "Build a better daily routine"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            Icons.Outlined.ShowChart,
                            contentDescription = null,
                            modifier = Modifier.padding(10.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(Modifier.width(8.dp))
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
                                title.isBlank() ->
                                    "Please enter a habit name."

                                title.trim().length > 120 ->
                                    "Habit name must be 120 characters or fewer."

                                description.length > 2000 ->
                                    "Description must be 2000 characters or fewer."

                                targetCount < 1 ->
                                    "Target count must be at least 1."

                                frequency != "daily" && weekdays.isEmpty() ->
                                    "Please select at least one weekday."

                                else -> null
                            }

                            if (validationError != null) return@Button

                            val request = HabitCreateRequest(
                                title = title.trim(),
                                description = description.trim(),
                                frequency = frequency,
                                weekdays = if (frequency == "daily") {
                                    emptyList()
                                } else {
                                    weekdays.sorted()
                                },
                                targetCount = targetCount,
                                startDate = startDate.toString(),
                                color = selectedColor
                            )

                            if (habit == null) {
                                viewModel.createHabit(
                                    request = request,
                                    onSuccess = onSaved
                                )
                            } else {
                                viewModel.updateHabit(
                                    id = habit.id,
                                    request = request,
                                    onSuccess = onSaved
                                )
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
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
                            Text("Saving habit...")
                        } else {
                            Icon(
                                Icons.Outlined.Save,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(9.dp))

                            Text(
                                text = if (isEditing) {
                                    "Save changes"
                                } else {
                                    "Create habit"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },

            snackbarHost = {
                SnackbarHost(snackbarHostState)
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(19.dp)
            ) {

                // INTRO
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isEditing) {
                            "Refine your routine"
                        } else {
                            "What do you want to build?"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Set a simple goal, choose your schedule, and stay consistent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ERROR MESSAGE
                state.error?.takeIf { it.isNotBlank() }?.let {
                    HabitErrorCard(message = it)
                }

                validationError?.let {
                    HabitErrorCard(message = it)
                }

                // HABIT DETAILS
                FormSection(
                    title = "Habit details",
                    subtitle = "Give your routine a name and description."
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleTouched = true
                            validationError = null
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Habit name *") },
                        placeholder = { Text("e.g. Morning exercise") },
                        singleLine = true,
                        isError = titleError,
                        supportingText = {
                            Text(
                                if (titleError) {
                                    "Please enter a habit name."
                                } else {
                                    "${title.length}/120"
                                }
                            )
                        },
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            validationError = null
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description") },
                        placeholder = {
                            Text("Why is this habit important to you?")
                        },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = {
                            Text("${description.length}/2000")
                        },
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                // FREQUENCY
                FormSection(
                    title = "Frequency",
                    subtitle = "How often do you want to do this?"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FrequencyOption(
                            label = "Daily",
                            selected = frequency == "daily",
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            frequency = "daily"
                            validationError = null
                        }

                        FrequencyOption(
                            label = "Weekly",
                            selected = frequency == "weekly",
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            frequency = "weekly"
                            validationError = null
                        }

                        FrequencyOption(
                            label = "Custom",
                            selected = frequency == "custom",
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            frequency = "custom"
                            validationError = null
                        }
                    }

                    if (frequency != "daily") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Text(
                                text = "Choose your days",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Select the days when this habit is scheduled.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                habitWeekdays.forEachIndexed { index, day ->
                                    val selected = index in weekdays

                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            weekdays = if (selected) {
                                                weekdays - index
                                            } else {
                                                weekdays + index
                                            }
                                            validationError = null
                                        },
                                        enabled = !isSaving,
                                        label = { Text(day) }
                                    )
                                }
                            }
                        }
                    }
                }

                // TARGET
                FormSection(
                    title = "Daily target",
                    subtitle = "How many times should you complete this habit?"
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 13.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Icon(
                                    Icons.Outlined.TrackChanges,
                                    contentDescription = null,
                                    modifier = Modifier.padding(11.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    "Target count",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    "Times per scheduled day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = {
                                    if (targetCount > 1) targetCount--
                                },
                                enabled = !isSaving && targetCount > 1
                            ) {
                                Text("−")
                            }

                            Text(
                                targetCount.toString(),
                                modifier = Modifier.padding(horizontal = 12.dp),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = {
                                    if (targetCount < 99) targetCount++
                                },
                                enabled = !isSaving && targetCount < 99
                            ) {
                                Text("+")
                            }
                        }
                    }
                }

                // START DATE
                FormSection(
                    title = "Start date",
                    subtitle = "Choose when you want to begin."
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSaving) {
                                showDatePicker = true
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.padding(11.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    "Habit begins",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    startDate.format(
                                        DateTimeFormatter.ofPattern(
                                            "EEEE, d MMMM yyyy",
                                            Locale.getDefault()
                                        )
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                "Change",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // COLOR
                FormSection(
                    title = "Appearance",
                    subtitle = "Choose a color for your habit."
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Habit color",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        habitColors.forEach { colorValue ->
                            val selected = selectedColor == colorValue
                            val color = colorValue.toHabitColor()

                            Box(
                                modifier = Modifier
                                    .size(if (selected) 42.dp else 36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .then(
                                        if (!isSaving) {
                                            Modifier.clickable {
                                                selectedColor = colorValue
                                            }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.CheckCircle,
                                        contentDescription = "Selected color",
                                        tint = Color.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // INFO
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(
                        alpha = 0.55f
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "Consistency matters more than perfection. Start small and keep going.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (isSaving) {
            HabitSavingOverlay(isEditing = isEditing)
        }
    }

    // DATE PICKER
    if (showDatePicker) {
        HabitDatePickerDialog(
            initialDate = startDate,
            enabled = !isSaving,
            onDismiss = {
                showDatePicker = false
            },
            onDateSelected = {
                startDate = it
                showDatePicker = false
            }
        )
    }
}

// --------------------------------------------------
// FORM SECTION
// --------------------------------------------------

@Composable
private fun FormSection(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(11.dp),
            content = content
        )
    }
}

// --------------------------------------------------
// FREQUENCY OPTION
// --------------------------------------------------

@Composable
private fun FrequencyOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (selected) {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
        } else {
            null
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

// --------------------------------------------------
// ERROR CARD
// --------------------------------------------------

@Composable
private fun HabitErrorCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(15.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// --------------------------------------------------
// DATE PICKER
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitDatePickerDialog(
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
            TextButton(
                onClick = onDismiss,
                enabled = enabled
            ) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(
            state = pickerState,
            showModeToggle = false
        )
    }
}

// --------------------------------------------------
// SAVING OVERLAY
// --------------------------------------------------

@Composable
private fun HabitSavingOverlay(isEditing: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.32f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.78f),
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
                    strokeWidth = 4.dp
                )

                Text(
                    text = if (isEditing) {
                        "Updating habit"
                    } else {
                        "Creating habit"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isEditing) {
                        "Saving your changes. Please wait..."
                    } else {
                        "Setting up your new routine..."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// --------------------------------------------------
// HELPERS
// --------------------------------------------------

private fun String.toHabitDate(): LocalDate {
    return runCatching {
        LocalDate.parse(take(10))
    }.getOrElse {
        LocalDate.now()
    }
}

private fun String.toHabitColor(): Color {
    return runCatching {
        Color(AndroidColor.parseColor(this))
    }.getOrDefault(Color(0xFF6750A4))
}
