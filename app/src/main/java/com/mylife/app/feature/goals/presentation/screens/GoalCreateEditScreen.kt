package com.mylife.app.feature.goals.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Edit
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
import com.mylife.app.feature.goals.data.model.GoalDto
import com.mylife.app.feature.goals.data.model.GoalMilestoneRequest
import com.mylife.app.feature.goals.presentation.viewmodel.GoalViewModel
import androidx.compose.material.icons.outlined.Flag
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val GoalFormCategories = listOf(
    "Personal",
    "Career",
    "Health",
    "Finance",
    "Education",
    "Fitness",
    "Other"
)

private val GoalFormStatuses = listOf(
    "active",
    "completed",
    "paused",
    "cancelled"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalCreateEditScreen(
    viewModel: GoalViewModel,
    goal: GoalDto?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEditing = goal != null
    val isBusy = state.isSaving
    var title by remember(goal?.id) {
        mutableStateOf(goal?.title.orEmpty())
    }
    var titleTouched by remember(goal?.id) { mutableStateOf(false) }

    var description by remember(goal?.id) {
        mutableStateOf(goal?.description.orEmpty())
    }

    var category by remember(goal?.id) {
        mutableStateOf(goal?.category ?: "Personal")
    }

    var status by remember(goal?.id) {
        mutableStateOf(goal?.status ?: "active")
    }

    var progress by remember(goal?.id) {
        mutableFloatStateOf((goal?.progress ?: 0.0).toFloat().coerceIn(0f, 100f))
    }

    var startDate by remember(goal?.id) {
        mutableStateOf(goal?.startDate?.take(10) ?: todayDate())
    }

    var targetDate by remember(goal?.id) {
        mutableStateOf(goal?.targetDate?.take(10))
    }

    var milestones by remember(goal?.id) {
        mutableStateOf<List<GoalMilestoneRequest>>(
            goal?.milestones?.map { milestone ->
                GoalMilestoneRequest(
                    title = milestone.title,
                    targetDate = milestone.targetDate?.take(10)
                )
            } ?: emptyList()
        )
    }

    val titleError = when {
        title.isBlank() && titleTouched -> "Goal title is required."
        title.trim().length > 150 -> "Use 150 characters or fewer."
        else -> null
    }
    val descriptionError = if (description.length > 5000) {
        "Description cannot exceed 5,000 characters."
    } else null
    // Declare this before canSubmit because the submit condition depends on it.
    val invalidMilestoneIndex = milestones.indexOfFirst { it.title.isBlank() }
    val targetDateIsValid = targetDate?.let { it >= startDate } ?: true
    val canSubmit = title.isNotBlank() && title.trim().length <= 150 &&
            description.length <= 5000 && invalidMilestoneIndex == -1 &&
            targetDateIsValid

    var categoryExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showTargetDatePicker by remember { mutableStateOf(false) }
    var showMilestoneDialog by remember { mutableStateOf(false) }
    var editingMilestoneIndex by remember { mutableIntStateOf(-1) }

    var milestoneTitle by remember { mutableStateOf("") }
    var milestoneDate by remember { mutableStateOf<String?>(null) }

    var localError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.error) {
        if (state.error != null) localError = state.error
    }

    LaunchedEffect(state.actionMessage) {
        if (state.actionMessage != null && !state.isSaving) {
            scope.launch {
                snackbarHostState.showSnackbar(state.actionMessage!!)
                viewModel.clearMessage()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(60.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick, enabled = !isBusy) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (isEditing) "Edit goal" else "Create goal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            if (isEditing) "Update your goal details"
                            else "Define something worth achieving",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            if (isEditing) Icons.Outlined.Edit else Icons.Default.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(11.dp)
                        )
                    }
                }
            }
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(0.85f).height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            localError = null
                            viewModel.clearError()

                            when {
                                title.isBlank() -> {
                                    titleTouched = true
                                    localError = "Please enter a goal title."
                                }
                                titleError != null -> localError = titleError
                                descriptionError != null -> localError = descriptionError
                                invalidMilestoneIndex != -1 ->
                                    localError = "Please add a title to every milestone."
                                targetDate?.let { it < startDate } == true ->
                                    localError = "Target date must be on or after the start date."
                                else -> {
                                    if (isEditing) {
                                        viewModel.updateGoal(
                                            goalId = goal!!.id,
                                            title = title,
                                            description = description,
                                            category = category,
                                            status = status,
                                            startDate = startDate,
                                            targetDate = targetDate,
                                            progress = progress.toDouble(),
                                            milestones = milestones,
                                            onSuccess = onSaved
                                        )
                                    } else {
                                        viewModel.createGoal(
                                            title = title,
                                            description = description,
                                            category = category,
                                            startDate = startDate,
                                            targetDate = targetDate,
                                            milestones = milestones,
                                            onSuccess = onSaved
                                        )
                                    }
                                }
                            }
                        },
                        enabled = !isBusy && canSubmit,
                        modifier = Modifier.weight(1.35f).height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("Saving...")
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isEditing) "Save changes" else "Create goal",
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
                    .padding(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // INTRO
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        if (isEditing) "Refine your goal" else "What's your next goal?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Give your goal a clear direction and a realistic timeline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ERROR
                if (localError != null) {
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
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    "Check the details below",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    localError.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            IconButton(
                                onClick = {
                                    localError = null
                                    viewModel.clearError()
                                }
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Dismiss error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // BASIC INFORMATION
                FormSection(
                    title = "Basic information",
                    subtitle = "Start with the essentials."
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleTouched = true
                            localError = null
                            if (state.error != null) viewModel.clearError()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        isError = titleError != null,
                        label = { Text("Goal title *") },
                        placeholder = { Text("e.g. Learn Android development") },
                        singleLine = true,
                        supportingText = {
                            Text(
                                titleError ?: "${title.length}/150",
                                color = if (titleError != null) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        shape = RoundedCornerShape(15.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            localError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        isError = descriptionError != null,
                        label = { Text("Description") },
                        placeholder = {
                            Text("What do you want to achieve?")
                        },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = {
                            Text(
                                descriptionError ?: "${description.length}/5000",
                                color = if (descriptionError != null) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        shape = RoundedCornerShape(15.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = {
                            if (!isBusy) categoryExpanded = !categoryExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isBusy,
                            label = { Text("Category") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = categoryExpanded
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(15.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = {
                                categoryExpanded = false
                            }
                        ) {
                            GoalFormCategories.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        category = item
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // TIMELINE
                FormSection(
                    title = "Timeline",
                    subtitle = "Choose when you want to work on it."
                ) {
                    DateSelectionCard(
                        label = "Start date",
                        date = startDate,
                        icon = Icons.Default.CalendarMonth,
                        enabled = !isBusy,
                        onClick = { showStartDatePicker = true }
                    )

                    DateSelectionCard(
                        label = "Target date",
                        date = targetDate,
                        icon = Icons.Default.Schedule,
                        optional = true,
                        enabled = !isBusy,
                        onClick = { showTargetDatePicker = true },
                        onClear = {
                            targetDate = null
                        }
                    )
                }

                // PROGRESS AND STATUS
                if (isEditing) {
                    FormSection(
                        title = "Progress",
                        subtitle = "Update how far you've come."
                    ) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Completion",
                                        style = MaterialTheme.typography.titleSmall
                                    )

                                    Text(
                                        "${progress.toInt()}%",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Slider(
                                    value = progress,
                                    onValueChange = { progress = it },
                                    enabled = !isBusy,
                                    valueRange = 0f..100f
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("0%", style = MaterialTheme.typography.labelSmall)
                                    Text("100%", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = statusExpanded,
                            onExpandedChange = {
                                statusExpanded = !statusExpanded
                            }
                        ) {
                            OutlinedTextField(
                                value = status.toGoalFormLabel(),
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isBusy,
                                label = { Text("Goal status") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = statusExpanded
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                shape = RoundedCornerShape(15.dp)
                            )

                            ExposedDropdownMenu(
                                expanded = statusExpanded,
                                onDismissRequest = {
                                    statusExpanded = false
                                }
                            ) {
                                GoalFormStatuses.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item.toGoalFormLabel()) },
                                        onClick = {
                                            status = item
                                            if (item == "completed") progress = 100f
                                            statusExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // MILESTONES
                FormSection(
                    title = "Milestones",
                    subtitle = "Break your goal into smaller achievements."
                ) {
                    if (milestones.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Flag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )

                                Spacer(Modifier.width(12.dp))

                                Text(
                                    "No milestones added yet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    milestones.forEachIndexed { index, milestone ->
                        MilestoneItem(
                            milestone = milestone,
                            onEdit = {
                                if (!isBusy) {
                                    editingMilestoneIndex = index
                                    milestoneTitle = milestone.title
                                    milestoneDate = milestone.targetDate
                                    showMilestoneDialog = true
                                }
                            },
                            onDelete = {
                                if (!isBusy) {
                                    milestones = milestones.toMutableList().also {
                                        it.removeAt(index)
                                    }
                                }
                            }
                        )
                    }

                    OutlinedButton(
                        enabled = !isBusy,
                        onClick = {
                            editingMilestoneIndex = -1
                            milestoneTitle = ""
                            milestoneDate = null
                            showMilestoneDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add milestone")
                    }
                }

                // HELPER NOTE
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(15.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Small, measurable milestones can make a big goal easier to achieve.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // SAVING OVERLAY
            if (state.isSaving) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.32f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = 30.dp,
                                vertical = 24.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator()

                            Text(
                                if (isEditing) "Updating goal..." else "Creating goal...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Please wait",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // START DATE PICKER
    if (showStartDatePicker && !isBusy) {
        GoalDatePickerDialog(
            title = "Select start date",
            initialDate = startDate,
            onDismiss = { showStartDatePicker = false },
            onDateSelected = {
                startDate = it
                showStartDatePicker = false
            }
        )
    }

    // TARGET DATE PICKER
    if (showTargetDatePicker && !isBusy) {
        GoalDatePickerDialog(
            title = "Select target date",
            initialDate = targetDate,
            onDismiss = { showTargetDatePicker = false },
            onDateSelected = {
                targetDate = it
                showTargetDatePicker = false
            }
        )
    }

    // MILESTONE EDITOR
    if (showMilestoneDialog && !isBusy) {
        MilestoneEditorDialog(
            title = milestoneTitle,
            targetDate = milestoneDate,
            onTitleChange = { milestoneTitle = it },
            onDateChange = { milestoneDate = it },
            onDismiss = {
                showMilestoneDialog = false
            },
            onSave = {
                if (milestoneTitle.isNotBlank()) {
                    val updated = GoalMilestoneRequest(
                        title = milestoneTitle.trim(),
                        targetDate = milestoneDate
                    )

                    milestones = milestones.toMutableList().also {
                        if (editingMilestoneIndex >= 0) {
                            it[editingMilestoneIndex] = updated
                        } else {
                            it.add(updated)
                        }
                    }

                    showMilestoneDialog = false
                }
            }
        )
    }
}

// ----------------------------------------------------
// FORM SECTION
// ----------------------------------------------------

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

// ----------------------------------------------------
// DATE CARD
// ----------------------------------------------------

@Composable
private fun DateSelectionCard(
    label: String,
    date: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    optional: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    onClear: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) MaterialTheme.colorScheme.surfaceContainerLow
        else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f),
        onClick = onClick,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    date?.let { formatGoalFormDate(it) }
                        ?: if (optional) "Not set" else "Select date",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (date != null && onClear != null) {
                IconButton(onClick = onClear, enabled = enabled) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Clear date"
                    )
                }
            } else {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ----------------------------------------------------
// DATE PICKER DIALOG
// ----------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalDatePickerDialog(
    title: String,
    initialDate: String?,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val initialMillis = remember(initialDate) {
        parseGoalDate(initialDate) ?: System.currentTimeMillis()
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) {
                        onDateSelected(formatMillisToGoalDate(selected))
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
                title,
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
// MILESTONE ITEM
// ----------------------------------------------------

@Composable
private fun MilestoneItem(
    milestone: GoalMilestoneRequest,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    Icons.Default.Flag,
                    contentDescription = null,
                    modifier = Modifier.padding(9.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    milestone.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    milestone.targetDate?.let { formatGoalFormDate(it) }
                        ?: "No target date",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Edit milestone"
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete milestone",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ----------------------------------------------------
// MILESTONE EDITOR
// ----------------------------------------------------

@Composable
private fun MilestoneEditorDialog(
    title: String,
    targetDate: String?,
    onTitleChange: (String) -> Unit,
    onDateChange: (String?) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Text(
                    "Milestone",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    isError = title.isBlank(),
                    supportingText = {
                        if (title.isBlank()) {
                            Text("Milestone title is required.", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    label = { Text("Milestone title *") },
                    placeholder = { Text("e.g. Complete first project") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                DateSelectionCard(
                    label = "Target date",
                    date = targetDate,
                    icon = Icons.Default.CalendarMonth,
                    optional = true,
                    onClick = {
                        showDatePicker = true
                    },
                    onClear = {
                        onDateChange(null)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = onSave,
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        GoalDatePickerDialog(
            title = "Milestone target date",
            initialDate = targetDate,
            onDismiss = {
                showDatePicker = false
            },
            onDateSelected = {
                onDateChange(it)
                showDatePicker = false
            }
        )
    }
}

// ----------------------------------------------------
// DATE HELPERS
// ----------------------------------------------------

private fun todayDate(): String {
    return SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(Date())
}

private fun parseGoalDate(value: String?): Long? {
    if (value.isNullOrBlank()) return null

    return try {
        val date = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }.parse(value.take(10))

        date?.time?.let {
            // Material DatePicker uses UTC-based day values.
            val calendar = java.util.Calendar.getInstance(
                java.util.TimeZone.getTimeZone("UTC")
            )
            calendar.timeInMillis = it

            java.util.Calendar.getInstance(
                java.util.TimeZone.getTimeZone("UTC")
            ).apply {
                set(
                    calendar.get(java.util.Calendar.YEAR),
                    calendar.get(java.util.Calendar.MONTH),
                    calendar.get(java.util.Calendar.DAY_OF_MONTH),
                    0, 0, 0
                )
                set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
    } catch (_: Exception) {
        null
    }
}

private fun formatMillisToGoalDate(millis: Long): String {
    val calendar = java.util.Calendar.getInstance(
        java.util.TimeZone.getTimeZone("UTC")
    )
    calendar.timeInMillis = millis

    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        calendar.get(java.util.Calendar.YEAR),
        calendar.get(java.util.Calendar.MONTH) + 1,
        calendar.get(java.util.Calendar.DAY_OF_MONTH)
    )
}

private fun formatGoalFormDate(value: String): String {
    return try {
        val date = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).parse(value.take(10)) ?: return value.take(10)

        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(date)
    } catch (_: Exception) {
        value.take(10)
    }
}

private fun String.toGoalFormLabel(): String {
    return when (lowercase()) {
        "active" -> "Active"
        "completed" -> "Completed"
        "paused" -> "Paused"
        "cancelled" -> "Cancelled"
        else -> replaceFirstChar { it.uppercase() }
    }
}
