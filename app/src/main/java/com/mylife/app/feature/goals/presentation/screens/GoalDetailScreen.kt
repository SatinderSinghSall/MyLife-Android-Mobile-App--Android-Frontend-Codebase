package com.mylife.app.feature.goals.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.goals.data.model.GoalDto
import com.mylife.app.feature.goals.data.model.GoalMilestoneDto
import com.mylife.app.feature.goals.presentation.viewmodel.GoalViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    viewModel: GoalViewModel,
    goal: GoalDto,
    onBackClick: () -> Unit,
    onEditClick: (GoalDto) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val displayedGoal = state.selectedGoal
        ?.takeIf { it.id == goal.id }
        ?: goal

    var progressValue by remember(goal.id, displayedGoal.progress) {
        mutableFloatStateOf(
            displayedGoal.progress.toFloat().coerceIn(0f, 100f)
        )
    }

    var showProgressEditor by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var isUpdatingProgress by remember { mutableStateOf(false) }
    var isUpdatingStatus by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val isActionRunning = isUpdatingProgress || isUpdatingStatus || isDeleting || state.isSaving

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(goal.id) {
        viewModel.selectGoal(goal)
    }

    LaunchedEffect(state.error) {
        if (state.error != null) {
            localError = state.error
            isUpdatingProgress = false
            isUpdatingStatus = false
            isDeleting = false
        }
    }

    LaunchedEffect(state.actionMessage) {
        val message = state.actionMessage
        if (message != null) {
            isUpdatingProgress = false
            isUpdatingStatus = false
            isDeleting = false
            showProgressEditor = false

            scope.launch {
                snackbarHostState.showSnackbar(message)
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
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Goal details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Track your progress",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMoreMenu = true },
                            enabled = !isActionRunning
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "More options"
                            )
                        }

                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = {
                                showMoreMenu = false
                            }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit goal") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null
                                    )
                                },
                                enabled = !isActionRunning,
                                onClick = {
                                    showMoreMenu = false
                                    onEditClick(displayedGoal)
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Delete goal",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                enabled = !isActionRunning,
                                onClick = {
                                    showMoreMenu = false
                                    showDeleteDialog = true
                                }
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
            Column(Modifier.fillMaxSize()) {
                if (state.isLoading && state.selectedGoal != null) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                Box(Modifier.weight(1f)) {
                    when {
                        state.isLoading && state.selectedGoal == null -> {
                            GoalDetailLoading()
                        }

                        localError != null && state.selectedGoal == null -> {
                            GoalDetailError(
                                message = localError ?: "Unable to load goal.",
                                onRetry = {
                                    localError = null
                                    viewModel.clearError()
                                    viewModel.loadGoal(goal.id)
                                }
                            )
                        }

                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 18.dp)
                                    .padding(top = 12.dp, bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {

                                // Action errors stay visible without hiding the goal details.
                                localError?.let { message ->
                                    GoalInlineError(
                                        message = message,
                                        onDismiss = {
                                            localError = null
                                            viewModel.clearError()
                                        },
                                        onRetry = {
                                            localError = null
                                            viewModel.clearError()
                                            viewModel.loadGoal(goal.id)
                                        }
                                    )
                                }

                                // GOAL HEADER
                                GoalHeaderCard(goal = displayedGoal)

                                // PROGRESS
                                GoalProgressCard(
                                    progress = displayedGoal.progress,
                                    onEditProgress = {
                                        progressValue = displayedGoal.progress
                                            .toFloat()
                                            .coerceIn(0f, 100f)
                                        showProgressEditor = true
                                    },
                                    enabled = !isActionRunning
                                )

                                // STATUS
                                GoalDetailSection(
                                    title = "Goal status",
                                    subtitle = "Manage the current state of this goal."
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box {
                                            OutlinedButton(
                                                onClick = {
                                                    showStatusMenu = true
                                                },
                                                enabled = !isActionRunning,
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                if (isUpdatingStatus) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(18.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                    Text("Updating status...")
                                                } else {
                                                    StatusDot(displayedGoal.status)
                                                    Spacer(Modifier.width(10.dp))
                                                    Text(
                                                        displayedGoal.status.toGoalDetailLabel(),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text("Change")
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = showStatusMenu,
                                                onDismissRequest = {
                                                    showStatusMenu = false
                                                }
                                            ) {
                                                listOf(
                                                    "active",
                                                    "completed",
                                                    "paused",
                                                    "cancelled"
                                                ).forEach { status ->
                                                    DropdownMenuItem(
                                                        enabled = !isActionRunning,
                                                        text = {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                StatusDot(status)
                                                                Spacer(Modifier.width(10.dp))
                                                                Text(status.toGoalDetailLabel())
                                                            }
                                                        },
                                                        onClick = {
                                                            showStatusMenu = false

                                                            if (status != displayedGoal.status) {
                                                                isUpdatingStatus = true
                                                                localError = null
                                                                viewModel.clearError()

                                                                viewModel.updateGoalStatus(
                                                                    displayedGoal,
                                                                    status
                                                                )
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            when (displayedGoal.status) {
                                                "active" -> "This goal is currently in progress."
                                                "completed" -> "Congratulations! This goal is marked as completed."
                                                "paused" -> "Work on this goal is temporarily paused."
                                                "cancelled" -> "This goal has been cancelled."
                                                else -> "Current goal status."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // TIMELINE
                                GoalDetailSection(
                                    title = "Timeline",
                                    subtitle = "Your goal dates."
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        GoalDateCard(
                                            modifier = Modifier.weight(1f),
                                            title = "Start date",
                                            date = displayedGoal.startDate,
                                            icon = Icons.Default.CalendarMonth
                                        )

                                        GoalDateCard(
                                            modifier = Modifier.weight(1f),
                                            title = "Target date",
                                            date = displayedGoal.targetDate,
                                            icon = Icons.Default.Schedule
                                        )
                                    }
                                }

                                // MILESTONES
                                GoalDetailSection(
                                    title = "Milestones",
                                    subtitle = "${displayedGoal.milestones.size} milestones in this goal."
                                ) {
                                    if (displayedGoal.milestones.isEmpty()) {
                                        EmptyMilestonesCard()
                                    } else {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            displayedGoal.milestones.forEachIndexed { index, milestone ->
                                                GoalMilestoneCard(
                                                    milestone = milestone,
                                                    index = index + 1,
                                                    isLast = index == displayedGoal.milestones.lastIndex
                                                )
                                            }
                                        }
                                    }
                                }

                                // DESCRIPTION
                                if (displayedGoal.description.isNotBlank()) {
                                    GoalDetailSection(
                                        title = "Description",
                                        subtitle = "More about this goal."
                                    ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(18.dp)
                                        ) {
                                            Text(
                                                displayedGoal.description,
                                                modifier = Modifier.padding(16.dp),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                // FOOTER
                                Text(
                                    "Goal created ${
                                        displayedGoal.createdAt?.let {
                                            formatGoalDetailDate(it)
                                        } ?: "recently"
                                    }",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // PROGRESS EDITOR
    if (showProgressEditor) {
        AlertDialog(
            onDismissRequest = {
                if (!isUpdatingProgress) {
                    showProgressEditor = false
                }
            },
            title = {
                Text(
                    "Update progress",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "How much of this goal have you completed?",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    localError?.let { message ->
                        Text(
                            message,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        "${progressValue.toInt()}%",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Slider(
                        value = progressValue,
                        onValueChange = {
                            progressValue = it
                        },
                        valueRange = 0f..100f,
                        enabled = !isUpdatingProgress
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0%", style = MaterialTheme.typography.labelSmall)
                        Text("100%", style = MaterialTheme.typography.labelSmall)
                    }

                    if (isUpdatingProgress) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isUpdatingProgress = true
                        localError = null
                        viewModel.clearError()

                        viewModel.updateProgress(
                            displayedGoal,
                            progressValue.toDouble()
                        )

                    },
                    enabled = !isActionRunning
                ) {
                    if (isUpdatingProgress || state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Saving...")
                    } else {
                        Text("Save progress")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showProgressEditor = false
                    },
                    enabled = !isActionRunning
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // DELETE CONFIRMATION
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isActionRunning) showDeleteDialog = false
            },
            icon = {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Delete this goal?")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "This will permanently delete \"${displayedGoal.title}\". " +
                                "This action cannot be undone."
                    )
                    localError?.let { message ->
                        Text(
                            message,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleting = true
                        localError = null
                        viewModel.clearError()
                        viewModel.deleteGoal(
                            displayedGoal,
                            onSuccess = onBackClick
                        )
                    },
                    enabled = !isActionRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    if (isDeleting || state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Deleting...")
                    } else {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        if (!isActionRunning) showDeleteDialog = false
                    },
                    enabled = !isActionRunning
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ----------------------------------------------------
// HEADER CARD
// ----------------------------------------------------

@Composable
private fun GoalHeaderCard(goal: GoalDto) {
    val progress = goal.progress.coerceIn(0.0, 100.0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = 0.10f
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            goal.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                GoalStatusBadge(goal.status)
            }

            Text(
                goal.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (goal.description.isNotBlank()) {
                Text(
                    goal.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = 0.80f
                    ),
                    maxLines = 3
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                    alpha = 0.15f
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Overall progress",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                            alpha = 0.75f
                        )
                    )

                    Text(
                        "${progress.toInt()}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = 0.10f
                    )
                ) {
                    Icon(
                        if (goal.status == "completed") {
                            Icons.Outlined.EmojiEvents
                        } else {
                            Icons.Default.Timeline
                        },
                        contentDescription = null,
                        modifier = Modifier
                            .padding(16.dp)
                            .size(34.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// PROGRESS CARD
// ----------------------------------------------------

@Composable
private fun GoalProgressCard(
    progress: Double,
    onEditProgress: () -> Unit,
    enabled: Boolean = true
) {
    val safeProgress = progress.coerceIn(0.0, 100.0)

    GoalDetailSection(
        title = "Progress overview",
        subtitle = "Keep moving towards your target."
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Completion",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        "${safeProgress.toInt()}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        (safeProgress / 100.0).toFloat()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(11.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Started",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        if (safeProgress >= 100) "Goal completed" else "In progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onEditProgress,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Update progress")
                }
            }
        }
    }
}

// ----------------------------------------------------
// STATUS BADGE
// ----------------------------------------------------

@Composable
private fun GoalStatusBadge(status: String) {
    val container = when (status) {
        "completed" -> Color(0xFFD6F5E3)
        "paused" -> Color(0xFFFFE9C7)
        "cancelled" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }

    val content = when (status) {
        "completed" -> Color(0xFF176B3A)
        "paused" -> Color(0xFF875000)
        "cancelled" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        color = container,
        shape = RoundedCornerShape(50.dp)
    ) {
        Text(
            status.toGoalDetailLabel(),
            modifier = Modifier.padding(
                horizontal = 11.dp,
                vertical = 7.dp
            ),
            color = content,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatusDot(status: String) {
    val color = when (status) {
        "completed" -> Color(0xFF2E9D5B)
        "paused" -> Color(0xFFE0A03B)
        "cancelled" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(color)
    )
}

// ----------------------------------------------------
// SECTION
// ----------------------------------------------------

@Composable
private fun GoalDetailSection(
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

// ----------------------------------------------------
// DATE CARD
// ----------------------------------------------------

@Composable
private fun GoalDateCard(
    modifier: Modifier = Modifier,
    title: String,
    date: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(17.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp)
            )

            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                date?.let { formatGoalDetailDate(it) } ?: "Not set",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ----------------------------------------------------
// MILESTONE CARD
// ----------------------------------------------------

@Composable
private fun GoalMilestoneCard(
    milestone: GoalMilestoneDto,
    index: Int,
    isLast: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(17.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (milestone.isCompleted) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                shape = CircleShape
            ) {
                if (milestone.isCompleted) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        modifier = Modifier.padding(9.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        "$index",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 9.dp
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    milestone.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    milestone.targetDate?.let {
                        "Target: ${formatGoalDetailDate(it)}"
                    } ?: "No target date",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (milestone.isCompleted) {
                    Text(
                        "Completed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Icon(
                if (milestone.isCompleted) {
                    Icons.Default.Check
                } else {
                    Icons.Outlined.RadioButtonUnchecked
                },
                contentDescription = null,
                tint = if (milestone.isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                }
            )
        }
    }
}

// ----------------------------------------------------
// EMPTY MILESTONES
// ----------------------------------------------------

@Composable
private fun EmptyMilestonesCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(23.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                Icons.Outlined.HourglassEmpty,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                "No milestones yet",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "Edit this goal to add smaller achievements.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ----------------------------------------------------
// LOADING
// ----------------------------------------------------

@Composable
private fun GoalDetailLoading() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(208.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonPill(92.dp)
                    Spacer(Modifier.weight(1f))
                    SkeletonPill(78.dp)
                }
                SkeletonLine(0.78f, 25.dp)
                SkeletonLine(0.95f, 12.dp)
                SkeletonLine(0.62f, 12.dp)
                Spacer(Modifier.weight(1f))
                SkeletonLine(0.42f, 34.dp)
            }
        }

        repeat(3) { index ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SkeletonLine(0.38f, 18.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (index == 1) 126.dp else 92.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(19.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SkeletonLine(0.55f, 14.dp)
                        SkeletonLine(0.88f, 11.dp)
                        if (index == 1) SkeletonLine(0.72f, 11.dp)
                    }
                }
            }
        }
        LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

@Composable
private fun SkeletonLine(
    fraction: Float,
    height: androidx.compose.ui.unit.Dp
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(height),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50.dp)
    ) {}
}

@Composable
private fun SkeletonPill(width: androidx.compose.ui.unit.Dp) {
    Surface(
        modifier = Modifier
            .width(width)
            .height(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50.dp)
    ) {}
}

// ----------------------------------------------------
// ERROR
// ----------------------------------------------------

@Composable
private fun GoalInlineError(
    message: String,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    "Something went wrong",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                TextButton(onClick = onDismiss) {
                    Text("Dismiss")
                }
            }
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun GoalDetailError(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                modifier = Modifier.padding(18.dp).size(34.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Couldn't load goal",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Try again")
        }
    }
}

// ----------------------------------------------------
// DATE HELPERS
// ----------------------------------------------------

private fun formatGoalDetailDate(value: String): String {
    return try {
        val cleanValue = value.take(10)

        val parsed = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).parse(cleanValue)

        if (parsed != null) {
            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            ).format(parsed)
        } else {
            cleanValue
        }
    } catch (_: Exception) {
        value.take(10)
    }
}

private fun String.toGoalDetailLabel(): String {
    return when (lowercase()) {
        "active" -> "Active"
        "completed" -> "Completed"
        "paused" -> "Paused"
        "cancelled" -> "Cancelled"
        else -> replaceFirstChar { it.uppercase() }
    }
}

