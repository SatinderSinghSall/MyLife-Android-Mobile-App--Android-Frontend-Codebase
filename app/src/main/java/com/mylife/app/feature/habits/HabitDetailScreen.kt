package com.mylife.app.feature.habits

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylife.app.feature.habits.data.model.HabitDto
import com.mylife.app.feature.habits.data.model.HabitLogDto
import com.mylife.app.feature.habits.data.model.HabitStatsDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HabitDetailScreen(
    viewModel: HabitViewModel,
    habit: HabitDto,
    onBackClick: () -> Unit,
    onEditClick: (HabitDto) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }
    var isCompleting by remember { mutableStateOf(false) }

    val currentHabit = state.selectedHabit?.takeIf { it.id == habit.id } ?: habit
    val stats = state.selectedHabitStats?.takeIf { it.habitId == habit.id }
    val logs = state.habitLogs.filter { it.habitId == habit.id }
    val accent = currentHabit.color.toHabitDetailColor()

    val todayCompleted = stats?.todayCompleted ?: 0
    val targetCount = (stats?.targetCount ?: currentHabit.targetCount).coerceAtLeast(1)
    val progress = (todayCompleted.toFloat() / targetCount).coerceIn(0f, 1f)
    val canComplete = !currentHabit.isArchived && todayCompleted < targetCount && !isCompleting

    LaunchedEffect(currentHabit.id) {
        viewModel.selectHabit(currentHabit)
    }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
            isCompleting = false
        }
    }

    LaunchedEffect(state.error) {
        if (state.error != null) isCompleting = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(62.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        "Habit details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Your progress and consistency",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit habit") },
                            leadingIcon = { Icon(Icons.Outlined.Edit, null) },
                            onClick = {
                                showMenu = false
                                onEditClick(currentHabit)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(if (currentHabit.isArchived) "Restore habit" else "Archive habit")
                            },
                            leadingIcon = {
                                Icon(
                                    if (currentHabit.isArchived) Icons.Outlined.Restore
                                    else Icons.Outlined.Archive,
                                    null
                                )
                            },
                            onClick = {
                                showMenu = false
                                showArchiveDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete habit", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Delete,
                                    null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                showMenu = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading && stats == null -> {
                HabitDetailLoading(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            state.error != null && stats == null -> {
                HabitDetailError(
                    message = state.error ?: "Something went wrong.",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    onRetry = {
                        viewModel.clearError()
                        viewModel.selectHabit(currentHabit)
                    }
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 14.dp,
                        bottom = 30.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    if (state.error != null) {
                        item {
                            InlineErrorCard(
                                message = state.error ?: "Unable to complete the request.",
                                onDismiss = { viewModel.clearError() }
                            )
                        }
                    }

                    item { HabitDetailHeader(currentHabit, accent) }

                    if (currentHabit.isArchived) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(15.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Archive, null)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        "This habit is archived. Restore it to resume tracking.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionTitle("Today's progress", "Keep moving towards your daily target")
                        Spacer(Modifier.height(10.dp))
                        TodayProgressCard(
                            completed = todayCompleted,
                            target = targetCount,
                            progress = progress,
                            accent = accent,
                            enabled = canComplete,
                            loading = isCompleting,
                            onComplete = {
                                if (!isCompleting) {
                                    viewModel.clearError()
                                    isCompleting = true
                                    viewModel.completeHabit(
                                        habit = currentHabit,
                                        completedCount = todayCompleted + 1
                                    )
                                }
                            }
                        )
                    }

                    item {
                        SectionTitle("Your consistency", "Small steps create lasting habits")
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                Modifier.weight(1f),
                                "Current streak",
                                stats?.streaks?.currentStreak?.toString() ?: "—",
                                "days",
                                Icons.Outlined.LocalFireDepartment,
                                MaterialTheme.colorScheme.tertiary
                            )
                            StatCard(
                                Modifier.weight(1f),
                                "Longest streak",
                                stats?.streaks?.longestStreak?.toString() ?: "—",
                                "days",
                                Icons.Outlined.TrendingUp,
                                MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                Modifier.weight(1f),
                                "Completed days",
                                stats?.streaks?.totalCompletedDays?.toString() ?: "—",
                                "total",
                                Icons.Outlined.CheckCircle,
                                MaterialTheme.colorScheme.primary
                            )
                            StatCard(
                                Modifier.weight(1f),
                                "Completion rate",
                                stats?.summary?.completionRate?.let { "${it.toInt()}%" } ?: "—",
                                "overall",
                                Icons.Outlined.Flag,
                                MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    item {
                        SectionTitle("Last 30 days", "Your recent habit activity")
                        Spacer(Modifier.height(10.dp))
                        ActivityCard(stats, accent)
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Completion history",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Your recorded habit activity",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = CircleShape
                            ) {
                                Text(
                                    logs.size.toString(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (logs.isEmpty()) {
                        item { HistoryEmptyState() }
                    } else {
                        items(logs.sortedByDescending { it.logDate }, key = { it.id }) { log ->
                            HistoryItem(log)
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = { onEditClick(currentHabit) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Icon(Icons.Outlined.Edit, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Edit habit")
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete habit?") },
            text = {
                Text(
                    "Delete “${currentHabit.title}” and its habit records? This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteHabit(currentHabit)
                        onBackClick()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showArchiveDialog) {
        val restoring = currentHabit.isArchived
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            icon = {
                Icon(
                    if (restoring) Icons.Outlined.Restore else Icons.Outlined.Archive,
                    null
                )
            },
            title = { Text(if (restoring) "Restore habit?" else "Archive habit?") },
            text = {
                Text(
                    if (restoring) {
                        "This habit will become active again and appear in your active habits."
                    } else {
                        "This habit will move to your archived habits. Its existing progress will be preserved."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showArchiveDialog = false
                        viewModel.setHabitArchived(currentHabit, !restoring)
                        onBackClick()
                    }
                ) {
                    Text(if (restoring) "Restore" else "Archive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HabitDetailLoading(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(strokeWidth = 3.dp)
            Text(
                "Loading habit details…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HabitDetailError(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit
) {
    Box(modifier.padding(24.dp), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Outlined.Flag,
                    null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    "Couldn't load habit details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Button(onClick = onRetry) { Text("Try again") }
            }
        }
    }
}

@Composable
private fun InlineErrorCard(message: String, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                message,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall
            )
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    }
}

@Composable
private fun HabitDetailHeader(habit: HabitDto, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(23.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(16.dp), color = accent) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        null,
                        modifier = Modifier.padding(15.dp),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        habit.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        habit.frequency.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (habit.isArchived) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            "Archived",
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            if (habit.description.isNotBlank()) {
                Text(
                    habit.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.CalendarMonth,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Started ${habit.startDate.toHabitDetailDate()}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Target: ${habit.targetCount}/day",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (habit.frequency != "daily" && habit.weekdays.isNotEmpty()) {
                Text(
                    "Scheduled: " + habit.weekdays.sorted().joinToString(" · ") {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                            .getOrElse(it) { "?" }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TodayProgressCard(
    completed: Int,
    target: Int,
    progress: Float,
    accent: Color,
    enabled: Boolean,
    loading: Boolean,
    onComplete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "$completed / $target",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (completed >= target) "Daily target completed!" else "Times completed today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = CircleShape, color = accent.copy(alpha = 0.13f)) {
                    Text(
                        "${(progress * 100).toInt()}%",
                        modifier = Modifier.padding(12.dp),
                        color = accent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }

            Button(
                onClick = onComplete,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(9.dp))
                    Text("Saving completion…")
                } else {
                    Icon(Icons.Outlined.Check, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (completed >= target) "Target completed" else "Log completion",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier,
    label: String,
    value: String,
    suffix: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(21.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(
                suffix,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityCard(stats: HabitStatsDto?, accent: Color) {
    val days = stats?.last30Days.orEmpty()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(accent)
                Text("Completed", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.width(7.dp))
                LegendDot(MaterialTheme.colorScheme.surfaceVariant)
                Text("Not completed", style = MaterialTheme.typography.labelSmall)
            }

            if (days.isEmpty()) {
                Text(
                    "Activity will appear here as you complete this habit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    days.sortedBy { it.date }.chunked(10).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            week.forEach { day ->
                                val tileColor = when {
                                    day.completed -> accent
                                    day.scheduled -> MaterialTheme.colorScheme.surfaceVariant
                                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(25.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(tileColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day.completed) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = "Completed",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            repeat(10 - week.size) {
                                Spacer(Modifier.weight(1f).height(25.dp))
                            }
                        }
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            val summary = stats?.summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryValue(summary?.completedDays?.toString() ?: "—", "Completed")
                SummaryValue(summary?.scheduledDays?.toString() ?: "—", "Scheduled")
                SummaryValue(summary?.let { "${it.completionRate.toInt()}%" } ?: "—", "Success rate")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color) {
    Box(
        Modifier
            .size(9.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
    )
}

@Composable
private fun SummaryValue(value: String, label: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HistoryItem(log: HabitLogDto) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(
                    Icons.Outlined.Check,
                    null,
                    modifier = Modifier.padding(9.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    log.logDate.toHabitDetailDate(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    log.note.ifBlank { "${log.completedCount} completion(s)" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                "${log.completedCount}×",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HistoryEmptyState() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Outlined.CalendarMonth,
                null,
                modifier = Modifier.size(31.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("No completion history yet", fontWeight = FontWeight.SemiBold)
            Text(
                "Your completed habit records will appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun String.toHabitDetailDate(): String = runCatching {
    LocalDate.parse(take(10)).format(
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
    )
}.getOrDefault(this)

private fun String.toHabitDetailColor(): Color = runCatching {
    Color(AndroidColor.parseColor(this))
}.getOrDefault(Color(0xFF6750A4))
