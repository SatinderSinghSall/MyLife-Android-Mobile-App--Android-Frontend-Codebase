package com.mylife.app.feature.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.reminders.data.model.ReminderDto
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderScreen(
    viewModel: ReminderViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddReminderClick: () -> Unit = {},
    onEditReminder: (ReminderDto) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedReminder by remember {
        mutableStateOf<ReminderDto?>(null)
    }

    var deleteReminder by remember {
        mutableStateOf<ReminderDto?>(null)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddReminderClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                icon = {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                },
                text = {
                    Text(
                        "New reminder",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // HEADER

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 5.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back"
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Reminders",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when (state.totalReminders) {
                            1 -> "1 reminder"
                            else -> "${state.totalReminders} reminders"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { viewModel.refresh() },
                    enabled = !state.isRefreshing
                ) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                }
            }

            // SEARCH

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::search,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                placeholder = {
                    Text("Search your reminders")
                },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                viewModel.search("")
                                viewModel.submitSearch()
                            }
                        ) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.submitSearch()
                    }
                )
            )

            Spacer(Modifier.height(15.dp))

            // FILTERS

            FilterRow(
                selectedStatus = state.selectedStatus,
                selectedRepeat = state.selectedRepeat,
                onStatusChange = viewModel::setStatusFilter,
                onRepeatChange = viewModel::setRepeatFilter
            )

            Spacer(Modifier.height(12.dp))

            // MAIN CONTENT

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when {

                    // INITIAL LOADING

                    state.isLoading && state.reminders.isEmpty() -> {
                        ReminderLoadingState()
                    }

                    // FULL ERROR STATE

                    state.error != null && state.reminders.isEmpty() -> {
                        ReminderErrorState(
                            message = state.error
                                ?: "Something went wrong.",
                            onRetry = viewModel::loadReminders
                        )
                    }

                    // EMPTY STATE

                    state.reminders.isEmpty() -> {
                        ReminderEmptyState(
                            searchActive = state.searchQuery.isNotBlank(),
                            onAdd = onAddReminderClick
                        )
                    }

                    // REMINDER LIST

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                end = 18.dp,
                                top = 5.dp,
                                bottom = 110.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "YOUR REMINDERS",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(Modifier.weight(1f))

                                    Text(
                                        "${state.reminders.size} shown",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Non-blocking error while old data is visible

                            if (state.error != null) {
                                item {
                                    InlineErrorCard(
                                        message = state.error
                                            ?: "Unable to refresh reminders",
                                        onRetry = viewModel::refresh
                                    )
                                }
                            }

                            items(
                                items = state.reminders,
                                key = { it.id }
                            ) { reminder ->

                                ReminderCard(
                                    reminder = reminder,
                                    onClick = {
                                        selectedReminder = reminder
                                    },
                                    onEdit = {
                                        onEditReminder(reminder)
                                    },
                                    onDelete = {
                                        deleteReminder = reminder
                                    }
                                )
                            }

                            if (state.hasMorePages) {
                                item {
                                    OutlinedButton(
                                        onClick = viewModel::loadMore,
                                        enabled = !state.isLoadingMore,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 5.dp),
                                        shape = RoundedCornerShape(15.dp)
                                    ) {
                                        if (state.isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp
                                            )

                                            Spacer(Modifier.width(9.dp))

                                            Text("Loading reminders...")
                                        } else {
                                            Text("Load more reminders")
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

    // DETAILS SHEET

    selectedReminder?.let { reminder ->
        ReminderDetailSheet(
            reminder = reminder,
            onDismiss = {
                selectedReminder = null
            },
            onEdit = {
                selectedReminder = null
                onEditReminder(reminder)
            },
            onDelete = {
                selectedReminder = null
                deleteReminder = reminder
            }
        )
    }

    // DELETE CONFIRMATION

    deleteReminder?.let { reminder ->
        AlertDialog(
            onDismissRequest = {
                deleteReminder = null
            },
            icon = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = null,
                        modifier = Modifier.padding(12.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            title = {
                Text(
                    "Delete reminder?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${reminder.title}\"? This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteReminder(reminder)
                        deleteReminder = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deleteReminder = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ----------------------------------------------------
// FILTER ROW
// ----------------------------------------------------

@Composable
private fun FilterRow(
    selectedStatus: String?,
    selectedRepeat: String?,
    onStatusChange: (String?) -> Unit,
    onRepeatChange: (String?) -> Unit
) {
    var statusExpanded by remember {
        mutableStateOf(false)
    }

    var repeatExpanded by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            FilterChip(
                selected = selectedStatus != null,
                onClick = {
                    statusExpanded = true
                },
                label = {
                    Text(
                        selectedStatus?.replaceFirstChar {
                            it.uppercase()
                        } ?: "All statuses"
                    )
                },
                trailingIcon = {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )

            DropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = {
                    statusExpanded = false
                }
            ) {
                listOf(
                    null to "All statuses",
                    "scheduled" to "Scheduled",
                    "sent" to "Sent",
                    "dismissed" to "Dismissed",
                    "cancelled" to "Cancelled"
                ).forEach { (value, label) ->

                    DropdownMenuItem(
                        text = {
                            Text(label)
                        },
                        onClick = {
                            onStatusChange(value)
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        Box {
            FilterChip(
                selected = selectedRepeat != null,
                onClick = {
                    repeatExpanded = true
                },
                label = {
                    Text(
                        selectedRepeat?.replaceFirstChar {
                            it.uppercase()
                        } ?: "Repeat"
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Repeat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )

            DropdownMenu(
                expanded = repeatExpanded,
                onDismissRequest = {
                    repeatExpanded = false
                }
            ) {
                listOf(
                    null to "All repeat types",
                    "none" to "Does not repeat",
                    "daily" to "Daily",
                    "weekly" to "Weekly",
                    "monthly" to "Monthly",
                    "yearly" to "Yearly"
                ).forEach { (value, label) ->

                    DropdownMenuItem(
                        text = {
                            Text(label)
                        },
                        onClick = {
                            onRepeatChange(value)
                            repeatExpanded = false
                        }
                    )
                }
            }
        }

        if (selectedStatus != null || selectedRepeat != null) {
            TextButton(
                onClick = {
                    onStatusChange(null)
                    onRepeatChange(null)
                }
            ) {
                Text("Clear")
            }
        }
    }
}

// ----------------------------------------------------
// REMINDER CARD
// ----------------------------------------------------

@Composable
private fun ReminderCard(
    reminder: ReminderDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val statusColor = when (reminder.status) {
        "sent" -> MaterialTheme.colorScheme.tertiary
        "dismissed" -> MaterialTheme.colorScheme.outline
        "cancelled" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {

            // ICON

            Surface(
                modifier = Modifier.size(47.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(Modifier.width(13.dp))

            // CONTENT

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (reminder.description.isNotBlank()) {
                    Text(
                        text = reminder.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = formatReminderDate(reminder.remindAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = reminder.status.replaceFirstChar {
                                it.uppercase()
                            },
                            modifier = Modifier.padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (reminder.repeat != "none") {
                        Icon(
                            Icons.Outlined.Repeat,
                            contentDescription = "Repeating reminder",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            reminder.repeat.replaceFirstChar {
                                it.uppercase()
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // OPTIONS MENU

            Box {
                IconButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = "Reminder options"
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Edit")
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Edit, null)
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Delete")
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Delete,
                                null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// DETAILS BOTTOM SHEET
// ----------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderDetailSheet(
    reminder: ReminderDto,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(19.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(55.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Alarm,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "REMINDER DETAILS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        reminder.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (reminder.description.isNotBlank()) {
                Text(
                    reminder.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            DetailRow(
                icon = Icons.Outlined.CalendarMonth,
                label = "Date and time",
                value = formatReminderDate(reminder.remindAt)
            )

            DetailRow(
                icon = Icons.Outlined.Repeat,
                label = "Repeat",
                value = reminder.repeat.replaceFirstChar {
                    it.uppercase()
                }
            )

            DetailRow(
                icon = Icons.Outlined.NotificationsActive,
                label = "Status",
                value = reminder.status.replaceFirstChar {
                    it.uppercase()
                }
            )

            reminder.linkedEntityType?.let {
                DetailRow(
                    icon = Icons.Outlined.CheckCircle,
                    label = "Linked to",
                    value = it.replaceFirstChar { char ->
                        char.uppercase()
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Outlined.Delete, null)
                    Spacer(Modifier.width(7.dp))
                    Text("Delete")
                }

                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Outlined.Edit, null)
                    Spacer(Modifier.width(7.dp))
                    Text("Edit")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.padding(10.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(Modifier.width(13.dp))

        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ----------------------------------------------------
// SKELETON LOADING
// ----------------------------------------------------

@Composable
private fun ReminderLoadingState() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 18.dp,
            vertical = 8.dp
        ),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        items(5) {
            Card(
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(47.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(16.dp)
                            )
                    )

                    Spacer(Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.65f)
                                .height(15.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
                        )

                        Box(
                            Modifier
                                .fillMaxWidth(0.9f)
                                .height(11.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
                        )

                        Box(
                            Modifier
                                .fillMaxWidth(0.4f)
                                .height(10.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// FULL ERROR STATE
// ----------------------------------------------------

@Composable
private fun ReminderErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(82.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    modifier = Modifier.size(39.dp),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Couldn't load reminders",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            message,
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Outlined.Refresh, null)
            Spacer(Modifier.width(8.dp))
            Text("Try again")
        }
    }
}

// ----------------------------------------------------
// INLINE ERROR
// ----------------------------------------------------

@Composable
private fun InlineErrorCard(
    message: String,
    onRetry: () -> Unit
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
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(Modifier.width(10.dp))

            Text(
                message,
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

// ----------------------------------------------------
// EMPTY STATE
// ----------------------------------------------------

@Composable
private fun ReminderEmptyState(
    searchActive: Boolean,
    onAdd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(94.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (searchActive) {
                        Icons.Outlined.Search
                    } else {
                        Icons.Outlined.NotificationsActive
                    },
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = if (searchActive) {
                "No matching reminders"
            } else {
                "Nothing planned yet"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = if (searchActive) {
                "Try another search or change your filters."
            } else {
                "Keep important moments in mind. Create your first reminder and let MyLife help you stay organised."
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 9.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        if (!searchActive) {
            Spacer(Modifier.height(22.dp))

            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Create reminder")
            }
        }
    }
}

// ----------------------------------------------------
// DATE FORMATTER
// ----------------------------------------------------

private fun formatReminderDate(value: String): String {
    return try {
        val instant = try {
            Instant.parse(value)
        } catch (_: Exception) {
            OffsetDateTime.parse(value).toInstant()
        }

        DateTimeFormatter.ofPattern(
            "EEE, dd MMM yyyy • hh:mm a",
            Locale.getDefault()
        )
            .withZone(ZoneId.of("Asia/Kolkata"))
            .format(instant)

    } catch (_: Exception) {
        value
    }
}
