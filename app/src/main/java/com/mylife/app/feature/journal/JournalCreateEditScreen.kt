package com.mylife.app.feature.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.journal.data.model.JournalCreateRequest
import com.mylife.app.feature.journal.data.model.JournalDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalCreateEditScreen(
    entry: JournalDto? = null,
    viewModel: JournalViewModel,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val isEditing = entry != null
    val isBusy = state.isSaving

    var title by rememberSaveable(entry?.id) {
        mutableStateOf(entry?.title.orEmpty())
    }

    var content by rememberSaveable(entry?.id) {
        mutableStateOf(entry?.content.orEmpty())
    }

    var entryDate by rememberSaveable(entry?.id) {
        mutableStateOf(
            entry?.entryDate?.take(10) ?: LocalDate.now().toString()
        )
    }

    var selectedMood by rememberSaveable(entry?.id) {
        mutableStateOf(entry?.mood ?: JournalMoods.NEUTRAL)
    }

    var tagsInput by rememberSaveable(entry?.id) {
        mutableStateOf(entry?.tags?.joinToString(", ").orEmpty())
    }

    var titleTouched by rememberSaveable(entry?.id) {
        mutableStateOf(false)
    }

    var contentTouched by rememberSaveable(entry?.id) {
        mutableStateOf(false)
    }

    var dateTouched by rememberSaveable(entry?.id) {
        mutableStateOf(false)
    }

    var localError by remember {
        mutableStateOf<String?>(null)
    }

    var dismissedServerError by remember {
        mutableStateOf<String?>(null)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val titleError = when {
        titleTouched && title.isBlank() ->
            "A journal title is required."

        title.length > 150 ->
            "Title cannot exceed 150 characters."

        else -> null
    }

    val contentError = when {
        contentTouched && content.isBlank() ->
            "Please write something in your journal."

        content.length > 20000 ->
            "Your entry cannot exceed 20,000 characters."

        else -> null
    }

    val parsedDate = runCatching {
        LocalDate.parse(entryDate.trim())
    }.getOrNull()

    val dateError = when {
        dateTouched && entryDate.isBlank() ->
            "Please select an entry date."

        dateTouched && parsedDate == null ->
            "Enter a valid date."

        else -> null
    }

    val serverError = state.error?.takeIf {
        it != dismissedServerError
    }

    val visibleError = serverError ?: localError

    val canSubmit = title.isNotBlank() &&
            title.length <= 150 &&
            content.isNotBlank() &&
            content.length <= 20000 &&
            parsedDate != null

    fun saveEntry() {
        if (isBusy) return

        titleTouched = true
        contentTouched = true
        dateTouched = true

        localError = when {
            title.isBlank() -> "Please enter a journal title."
            title.length > 150 -> "Title cannot exceed 150 characters."
            content.isBlank() -> "Please write something in your journal."
            content.length > 20000 -> "Your entry is too long."
            parsedDate == null -> "Please enter a valid entry date."
            else -> null
        }

        if (localError != null) return

        val request = JournalCreateRequest(
            title = title.trim(),
            content = content.trim(),
            entryDate = parsedDate.toString(),
            mood = selectedMood,
            tags = tagsInput
                .split(",")
                .map { it.trim().removePrefix("#") }
                .filter { it.isNotBlank() }
                .distinct()
        )

        if (isEditing) {
            viewModel.updateEntry(
                id = entry!!.id,
                request = request,
                onSuccess = onSaved
            )
        } else {
            viewModel.createEntry(
                request = request,
                onSuccess = onSaved
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            JournalFormHeader(
                isEditing = isEditing,
                enabled = !isBusy,
                onBackClick = onBackClick
            )
        },

        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = { saveEntry() },
                        enabled = !isBusy && canSubmit,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("Saving...")
                        } else {
                            Icon(
                                if (isEditing) Icons.Default.Check
                                else Icons.Default.Save,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isEditing) "Save changes"
                                else "Save entry",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(21.dp)
            ) {

                // INTRO
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        if (isEditing) "Refine your memory"
                        else "Capture this moment",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        if (isEditing)
                            "Make changes to your journal entry."
                        else
                            "A few words today can become a memory tomorrow.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ERROR BANNER
                if (visibleError != null) {
                    JournalErrorBanner(
                        message = visibleError,
                        onDismiss = {
                            if (serverError != null) {
                                dismissedServerError = serverError
                            }
                            localError = null
                        }
                    )
                }

                // BASIC INFORMATION
                JournalFormSection(
                    title = "Basic information",
                    subtitle = "Give this memory a name."
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleTouched = true
                            localError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        isError = titleError != null,
                        label = { Text("Entry title *") },
                        placeholder = {
                            Text("e.g. A wonderful day")
                        },
                        singleLine = true,
                        supportingText = {
                            Text(
                                titleError ?: "${title.length}/150",
                                color = if (titleError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        shape = RoundedCornerShape(15.dp)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = {
                            content = it
                            contentTouched = true
                            localError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp),
                        enabled = !isBusy,
                        isError = contentError != null,
                        label = { Text("Your thoughts *") },
                        placeholder = {
                            Text(
                                "Write about your day, thoughts, " +
                                        "memories or anything you want to remember..."
                            )
                        },
                        minLines = 5,
                        maxLines = 10,
                        supportingText = {
                            Text(
                                contentError ?: "${content.length}/20000",
                                color = if (contentError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        shape = RoundedCornerShape(15.dp)
                    )
                }

                // ENTRY DATE
                JournalFormSection(
                    title = "When did it happen?",
                    subtitle = "Choose the date for this memory."
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                enabled = !isBusy,
                                onClick = { showDatePicker = true }
                            ),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp)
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
                                    Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(11.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "Entry date",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    parsedDate?.format(
                                        DateTimeFormatter.ofPattern(
                                            "dd MMM yyyy",
                                            Locale.getDefault()
                                        )
                                    ) ?: entryDate,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = "Choose date",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (dateError != null) {
                        Text(
                            dateError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // MOOD
                JournalFormSection(
                    title = "How are you feeling?",
                    subtitle = "Choose the mood that best describes this moment."
                ) {
                    JournalMoods.all.chunked(2).forEach { moodRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            moodRow.forEach { mood ->
                                val selected = selectedMood == mood

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(15.dp))
                                        .clickable(
                                            enabled = !isBusy,
                                            onClick = { selectedMood = mood }
                                        ),
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (selected)
                                        MaterialTheme.colorScheme.secondaryContainer
                                    else
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = if (selected)
                                        androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary
                                        )
                                    else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 13.dp
                                        ),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(journalMoodEmoji(mood))
                                        Spacer(Modifier.width(7.dp))
                                        Text(
                                            mood.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected)
                                                FontWeight.Bold
                                            else FontWeight.Medium,
                                            color = if (selected)
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAGS
                JournalFormSection(
                    title = "Organize your entry",
                    subtitle = "Add tags to find this memory later."
                ) {
                    OutlinedTextField(
                        value = tagsInput,
                        onValueChange = { tagsInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        label = { Text("Tags") },
                        placeholder = {
                            Text("personal, work, memories")
                        },
                        supportingText = {
                            Text("Separate tags with commas.")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(15.dp)
                    )
                }

                // HELPER NOTE
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(
                        alpha = 0.55f
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(15.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "Your journal is your personal space. " +
                                    "Write freely and save the moments that matter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // BLOCKING SAVE OVERLAY
            if (isBusy) {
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
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = 32.dp,
                                vertical = 25.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator()

                            Text(
                                if (isEditing)
                                    "Updating journal..."
                                else
                                    "Saving your entry...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Please wait while we save your memory.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // DATE PICKER
    if (showDatePicker && !isBusy) {
        JournalDatePickerDialog(
            initialDate = parsedDate ?: LocalDate.now(),
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                entryDate = it.toString()
                dateTouched = true
                showDatePicker = false
                localError = null
            }
        )
    }
}

// ----------------------------------------------------
// HEADER
// ----------------------------------------------------


@Composable
private fun JournalFormHeader(
    isEditing: Boolean,
    enabled: Boolean,
    onBackClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(56.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                enabled = enabled
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (isEditing) "Edit journal" else "New journal entry",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (isEditing) "Update your personal memory"
                    else "A moment worth remembering",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    if (isEditing) Icons.Default.Edit
                    else Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(11.dp)
                )
            }
        }
    }
}

// ----------------------------------------------------
// FORM SECTION
// ----------------------------------------------------

@Composable
private fun JournalFormSection(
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

// ----------------------------------------------------
// ERROR BANNER
// ----------------------------------------------------

@Composable
private fun JournalErrorBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(23.dp)
            )

            Spacer(Modifier.width(11.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    "Unable to save journal entry",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Dismiss error",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

// ----------------------------------------------------
// DATE PICKER
// ----------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val initialMillis = remember(initialDate) {
        initialDate.atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        )
                    }
                }
            ) {
                Text("Select")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        Column {
            Text(
                "Choose entry date",
                modifier = Modifier.padding(
                    start = 24.dp,
                    top = 20.dp
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            DatePicker(
                state = datePickerState,
                showModeToggle = true
            )
        }
    }
}

// ----------------------------------------------------
// MOOD EMOJI
// ----------------------------------------------------

private fun journalMoodEmoji(mood: String): String {
    return when (mood.lowercase()) {
        "happy" -> "😊"
        "excited" -> "🤩"
        "calm" -> "😌"
        "sad" -> "😔"
        "stressed" -> "😣"
        "angry" -> "😠"
        "grateful" -> "🙏"
        else -> "😐"
    }
}
