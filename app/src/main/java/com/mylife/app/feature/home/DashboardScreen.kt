package com.mylife.app.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mylife.app.feature.home.data.model.DashboardDto
import com.mylife.app.feature.home.data.model.DashboardTaskDto
import java.text.NumberFormat
import java.time.Instant
import java.time.OffsetDateTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onTasksClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {},
    onRemindersClick: () -> Unit = {},
    onAddTaskClick: () -> Unit = {},
    onAddReminderClick: () -> Unit = {},
    onAddExpenseClick: () -> Unit = {},
    onAddNoteClick: () -> Unit = {},
    onTaskClick: (String) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val dashboard = state.dashboard
    val profile = state.profile

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val horizontalPadding = if (maxWidth >= 700.dp) 32.dp else 20.dp
            val contentWidth = if (maxWidth >= 900.dp) 900.dp else Dp.Unspecified

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                when {
                    state.isLoading && dashboard == null -> LoadingDashboard()
                    state.error != null && dashboard == null -> DashboardError(
                        message = state.error ?: "Unable to load dashboard.",
                        onRetry = viewModel::refresh
                    )
                    dashboard != null -> DashboardContent(
                        dashboard = dashboard,
                        userName = profile?.name ?: "there",
                        isRefreshing = state.isRefreshing,
                        horizontalPadding = horizontalPadding,
                        contentWidth = contentWidth,
                        onRefresh = viewModel::refresh,
                        onNotificationsClick = onNotificationsClick,
                        onProfileClick = onProfileClick,
                        onTasksClick = onTasksClick,
                        onCalendarClick = onCalendarClick,
                        onRemindersClick = onRemindersClick,
                        onAddTaskClick = onAddTaskClick,
                        onAddReminderClick = onAddReminderClick,
                        onAddExpenseClick = onAddExpenseClick,
                        onAddNoteClick = onAddNoteClick,
                        onTaskClick = onTaskClick
                    )
                    else -> DashboardError(
                        message = state.error ?: "Something went wrong.",
                        onRetry = viewModel::refresh
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardContent(
    dashboard: DashboardDto,
    userName: String,
    isRefreshing: Boolean,
    horizontalPadding: Dp,
    contentWidth: Dp,
    onRefresh: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onTasksClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onAddTaskClick: () -> Unit,
    onAddReminderClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onAddNoteClick: () -> Unit,
    onTaskClick: (String) -> Unit
) {
    val taskSummary = dashboard.taskSummary
    val finance = dashboard.finance
    val habits = dashboard.habits
    val goals = dashboard.goals

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (contentWidth != Dp.Unspecified) Modifier.widthIn(max = contentWidth) else Modifier),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            top = 8.dp,
            end = horizontalPadding,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            DashboardHeader(
                userName = userName,
                unreadNotifications = dashboard.notifications.unreadCount,
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Your day", "A snapshot of your productivity")
                DailyFocusCard(
                    pending = taskSummary.pendingToday,
                    completed = taskSummary.completedToday,
                    overdue = taskSummary.overdue
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Alarm,
                        title = "Reminders",
                        value = dashboard.reminders.count.toString(),
                        description = "Upcoming",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Flag,
                        title = "Overdue",
                        value = taskSummary.overdue.toString(),
                        description = "Need attention",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Quick actions", "Get things done faster")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Add,
                        title = "Add task",
                        onClick = onAddTaskClick
                    )
                    QuickAction(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Schedule,
                        title = "Reminder",
                        onClick = onAddReminderClick
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Payments,
                        title = "Add expense",
                        onClick = onAddExpenseClick
                    )
                    QuickAction(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.EditNote,
                        title = "Create note",
                        onClick = onAddNoteClick
                    )
                }
            }
        }

        item {
            SectionTitle(
                title = "Today's tasks",
                subtitle = "${taskSummary.pendingToday} pending · ${taskSummary.completedToday} completed",
                actionText = "See all",
                onActionClick = onTasksClick
            )
        }
        if (taskSummary.tasks.isEmpty()) {
            item {
                EmptyMessage(
                    icon = Icons.Outlined.CheckCircle,
                    title = "No tasks for today",
                    description = "You're all caught up. Enjoy your day!"
                )
            }
        } else {
            items(taskSummary.tasks) { task ->
                TaskCard(task = task, onClick = { onTaskClick(task.id ?: task.title) })
            }
        }

        item {
            SectionTitle(
                title = "Today's calendar",
                subtitle = "Your scheduled events",
                actionText = "Calendar",
                onActionClick = onCalendarClick
            )
        }
        if (dashboard.calendar.today.isEmpty()) {
            item {
                EmptyMessage(
                    icon = Icons.Outlined.CalendarMonth,
                    title = "No events today",
                    description = "Your calendar is clear for today."
                )
            }
        } else {
            items(dashboard.calendar.today) { event ->
                InformationCard(
                    icon = Icons.Outlined.CalendarMonth,
                    title = event.title,
                    subtitle = if (event.allDay) "All day" else formatDateTime(event.startAt),
                    trailing = event.location.orEmpty()
                )
            }
        }

        item {
            SectionTitle(
                title = "Upcoming reminders",
                subtitle = "Things you shouldn't forget",
                actionText = "See all",
                onActionClick = onRemindersClick
            )
        }
        if (dashboard.reminders.upcoming.isEmpty()) {
            item {
                EmptyMessage(
                    icon = Icons.Outlined.Alarm,
                    title = "No upcoming reminders",
                    description = "You have no scheduled reminders right now."
                )
            }
        } else {
            items(dashboard.reminders.upcoming) { reminder ->
                InformationCard(
                    icon = Icons.Outlined.Alarm,
                    title = reminder.title,
                    subtitle = formatDateTime(reminder.remindAt),
                    trailing = reminder.status.orEmpty()
                )
            }
        }

        item { SectionTitle("Finance", "Your current month's summary") }
        item {
            FinanceCard(
                income = finance.income,
                expense = finance.expense,
                balance = finance.balance,
                currency = finance.currency
            )
        }

        item { SectionTitle("Your goals", "${goals.activeCount} active goals") }
        if (goals.items.isEmpty()) {
            item {
                EmptyMessage(
                    icon = Icons.Outlined.Flag,
                    title = "No active goals",
                    description = "Create a goal to start tracking your progress."
                )
            }
        } else {
            items(goals.items) { goal ->
                val progress = goal.progress.coerceIn(0.0, 100.0).toFloat() / 100f
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = goal.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${goal.progress.roundToInt()}%",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                        )
                        Text(
                            text = goal.targetDate?.let { "Target: ${formatDate(it)}" }
                                ?: goal.status.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { SectionTitle("Habits", "${habits.completedToday} of ${habits.activeCount} completed today") }
        item {
            HabitSummaryCard(
                completed = habits.completedToday,
                total = habits.activeCount,
                completionRate = habits.completionRate
            )
        }
        if (habits.items.isNotEmpty()) {
            items(habits.items) { habit ->
                InformationCard(
                    icon = if (habit.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                    title = habit.title,
                    subtitle = if (habit.isCompleted) "Completed today" else "Still to do today",
                    trailing = "${habit.completedCount}/${habit.targetCount}"
                )
            }
        }

        item {
            Text(
                text = "Made for a more organized life.",
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DashboardHeader(
    userName: String,
    unreadNotifications: Int,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val firstName = userName.substringBefore(" ").ifBlank { "there" }
    val today = LocalDate.now().format(
        DateTimeFormatter.ofPattern("EEEE, dd MMMM", Locale.getDefault())
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "GOOD ${greetingForTime().uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = firstName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = today,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                                contentDescription = "Refresh dashboard"
                            )
                        }
                    }

                    IconButton(onClick = onNotificationsClick) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge {
                                        Text(
                                            if (unreadNotifications > 99) "99+"
                                            else unreadNotifications.toString()
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Outlined.NotificationsNone,
                                contentDescription = "Notifications"
                            )
                        }
                    }

                    FilledTonalIconButton(onClick = onProfileClick) {
                        Icon(
                            Icons.Outlined.AccountCircle,
                            contentDescription = "Your profile",
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        "A little progress adds up.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    "MYLIFE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp
                )
            }

            if (isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun greetingForTime(): String = when (LocalTime.now().hour) {
    in 5..11 -> "morning"
    in 12..16 -> "afternoon"
    in 17..20 -> "evening"
    else -> "night"
}

@Composable
private fun DailyFocusCard(pending: Int, completed: Int, overdue: Int) {
    val total = pending + completed
    val progress = if (total > 0) completed.toFloat() / total else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "DAILY PROGRESS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "$completed of $total tasks",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "$pending remaining",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "$overdue overdue",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: () -> Unit = {}
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionText != null) {
            TextButton(onClick = onActionClick, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text(actionText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    description: String,
    containerColor: androidx.compose.ui.graphics.Color
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = containerColor) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuickAction(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(94.dp),
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TaskCard(task: DashboardTaskDto, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (task.status == "completed") Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOfNotNull(
                        task.priority?.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() },
                        task.dueDate?.let { formatDateTime(it) }
                    ).joinToString(" · ").ifBlank { "Today's task" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!task.priority.isNullOrBlank()) {
                Text(
                    task.priority.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun InformationCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailing: String = ""
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (trailing.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    trailing,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FinanceCard(income: Double, expense: Double, balance: Double, currency: String) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 2 }
    fun money(value: Double): String = if (currency == "INR") formatter.format(value)
    else "$currency ${"%.2f".format(Locale.US, value)}"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Available balance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(money(balance), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Income", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(income), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Expenses", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(expense), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun HabitSummaryCard(completed: Int, total: Int, completionRate: Double) {
    val percentage = completionRate.coerceIn(0.0, 100.0)
    val progress = if (total > 0) (completed.toFloat() / total).coerceIn(0f, 1f) else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today's habit progress", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${percentage.roundToInt()}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape)
            )
            Text("$completed of $total habits completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun EmptyMessage(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun LoadingDashboard() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header placeholder
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeletonLine(92.dp, 12.dp)
                SkeletonLine(150.dp, 30.dp)
                SkeletonLine(120.dp, 12.dp)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SkeletonLine(190.dp, 13.dp)
            }
        }

        SkeletonLine(135.dp, 22.dp)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                SkeletonLine(110.dp, 12.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                SkeletonLine(175.dp, 27.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                SkeletonLine(Dp.Unspecified, 8.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                SkeletonLine(220.dp, 12.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SkeletonCard(Modifier.weight(1f))
            SkeletonCard(Modifier.weight(1f))
        }

        SkeletonLine(125.dp, 22.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SkeletonCard(Modifier.weight(1f), height = 92.dp)
            SkeletonCard(Modifier.weight(1f), height = 92.dp)
        }
        SkeletonCard(Modifier.fillMaxWidth(), height = 104.dp)
    }
}

@Composable
private fun SkeletonLine(
    width: Dp,
    height: Dp,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    Box(
        modifier = Modifier
            .then(if (width == Dp.Unspecified) Modifier.fillMaxWidth() else Modifier.width(width))
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(color)
    )
}

@Composable
private fun SkeletonCard(
    modifier: Modifier = Modifier,
    height: Dp = 116.dp
) {
    Surface(
        modifier = modifier.height(height),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            SkeletonLine(34.dp, 34.dp, MaterialTheme.colorScheme.surfaceContainerHighest)
            SkeletonLine(76.dp, 13.dp)
            SkeletonLine(105.dp, 10.dp)
        }
    }
}


@Composable
private fun DashboardError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Your dashboard couldn't load",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message.ifBlank { "Check your internet connection and try again." },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Outlined.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Try again")
        }
    }
}


private fun formatDateTime(value: String?): String {
    if (value.isNullOrBlank()) return ""
    return try {
        val instant = Instant.parse(value)
        DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.getDefault())
            .withZone(java.time.ZoneId.systemDefault()).format(instant)
    } catch (_: Exception) {
        try {
            OffsetDateTime.parse(value).format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.getDefault()))
        } catch (_: Exception) {
            value
        }
    }
}

private fun formatDate(value: String): String = try {
    LocalDate.parse(value.take(10)).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault()))
} catch (_: Exception) {
    value
}
