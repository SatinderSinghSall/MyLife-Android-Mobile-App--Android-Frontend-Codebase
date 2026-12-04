package com.mylife.app.feature.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.tasks.data.model.TaskDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: TaskViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddTaskClick: () -> Unit = {},
    onTaskClick: (String) -> Unit = {},
    onEditTaskClick: (TaskDto) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var searchExpanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var selectedTask by remember { mutableStateOf<TaskDto?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "My Tasks",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Stay focused on what matters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) {
                                searchText = ""
                                viewModel.search("")
                                viewModel.submitSearch()
                            }
                        }
                    ) {
                        Icon(
                            if (searchExpanded) Icons.Outlined.Close
                            else Icons.Outlined.Search,
                            contentDescription = "Search tasks"
                        )
                    }

                    IconButton(
                        onClick = viewModel::refresh,
                        enabled = !state.isRefreshing
                    ) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Outlined.Refresh,
                                contentDescription = "Refresh tasks"
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${state.totalTasks} tasks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Your personal productivity space",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                            viewModel.search(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search your tasks...") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchText.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchText = ""
                                        viewModel.search("")
                                        viewModel.submitSearch()
                                    }
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp)
                    )
                }
            }
        },

        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddTaskClick,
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
                        "Add task",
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

            // FILTERS

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilterChip(
                    "All",
                    state.selectedStatus == null
                ) {
                    viewModel.setStatusFilter(null)
                }

                TaskFilterChip(
                    "To do",
                    state.selectedStatus == "todo"
                ) {
                    viewModel.setStatusFilter("todo")
                }

                TaskFilterChip(
                    "In progress",
                    state.selectedStatus == "in_progress"
                ) {
                    viewModel.setStatusFilter("in_progress")
                }

                TaskFilterChip(
                    "Completed",
                    state.selectedStatus == "completed"
                ) {
                    viewModel.setStatusFilter("completed")
                }
            }

            // REFRESHABLE CONTENT

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when {

                    // INITIAL LOADING

                    state.isLoading && state.tasks.isEmpty() -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(5) {
                                TaskSkeletonCard()
                            }
                        }
                    }

                    // ERROR

                    state.error != null && state.tasks.isEmpty() -> {
                        TaskEmptyState(
                            icon = "!",
                            title = "Couldn't load your tasks",
                            message = state.error
                                ?: "Please check your connection and try again.",
                            buttonText = "Try again",
                            onAction = viewModel::loadTasks,
                            isError = true
                        )
                    }

                    // EMPTY

                    state.tasks.isEmpty() -> {
                        TaskEmptyState(
                            icon = "✓",
                            title = if (searchText.isNotBlank()) {
                                "No matching tasks"
                            } else {
                                "Your list is clear"
                            },
                            message = if (searchText.isNotBlank()) {
                                "Try another search or clear your search."
                            } else {
                                "A fresh start! Add a task whenever you're ready."
                            },
                            buttonText = if (searchText.isNotBlank()) {
                                "Clear search"
                            } else {
                                "Create your first task"
                            },
                            onAction = {
                                if (searchText.isNotBlank()) {
                                    searchText = ""
                                    viewModel.search("")
                                    viewModel.submitSearch()
                                } else {
                                    onAddTaskClick()
                                }
                            }
                        )
                    }

                    // TASK LIST

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = 4.dp,
                                end = 16.dp,
                                bottom = 110.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            item {
                                Text(
                                    "Your task list",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }

                            items(
                                items = state.tasks,
                                key = { it.id }
                            ) { task ->

                                TaskCard(
                                    task = task,
                                    onClick = {
                                        selectedTask = task
                                    },
                                    onToggle = {
                                        viewModel.updateTaskStatus(
                                            task,
                                            if (task.status == "completed") {
                                                "todo"
                                            } else {
                                                "completed"
                                            }
                                        )
                                    },
                                    onMore = {
                                        selectedTask = task
                                    }
                                )
                            }

                            if (state.hasMorePages) {
                                item {
                                    OutlinedButton(
                                        onClick = viewModel::loadMore,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                        enabled = !state.isLoadingMore,
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        if (state.isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Loading...")
                                        } else {
                                            Text("Load more tasks")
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

    // TASK DETAIL BOTTOM SHEET

    selectedTask?.let { task ->

        TaskDetailSheet(
            task = task,

            onDismiss = {
                selectedTask = null
            },

            onEdit = {
                selectedTask = null
                onEditTaskClick(task)
            },

            onToggle = {
                viewModel.updateTaskStatus(
                    task,
                    if (task.status == "completed") "todo"
                    else "completed"
                )
                selectedTask = null
            },

            onPriority = { priority ->
                viewModel.updateTaskPriority(task, priority)
                selectedTask = null
            },

            onDelete = {
                showDeleteDialog = true
            }
        )
    }

    // DELETE CONFIRMATION

    if (showDeleteDialog && selectedTask != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            icon = {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Delete this task?")
            },
            text = {
                Text(
                    "This task will be permanently removed. " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedTask?.let(viewModel::deleteTask)
                        selectedTask = null
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }
}

// --------------------------------------------------
// FILTER CHIP
// --------------------------------------------------

@Composable
private fun TaskFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        shape = RoundedCornerShape(14.dp)
    )
}

// --------------------------------------------------
// TASK CARD
// --------------------------------------------------

@Composable
private fun TaskCard(
    task: TaskDto,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onMore: () -> Unit
) {
    val completed = task.status == "completed"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 14.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = completed,
                onCheckedChange = {
                    onToggle()
                }
            )

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityLabel(task.priority)

                    Text(
                        task.status.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!task.dueDate.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            task.dueDate.take(10),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            IconButton(onClick = onMore) {
                Icon(
                    Icons.Outlined.MoreVert,
                    contentDescription = "Task details and options"
                )
            }
        }
    }
}

// --------------------------------------------------
// PRIORITY LABEL
// --------------------------------------------------

@Composable
private fun PriorityLabel(priority: String) {
    val color = when (priority.lowercase()) {
        "urgent" -> Color(0xFFBA1A1A)
        "high" -> Color(0xFFB85C24)
        "medium" -> Color(0xFF927000)
        else -> Color(0xFF36836A)
    }

    Surface(
        color = color.copy(alpha = 0.13f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            priority.replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 5.dp
            ),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

// --------------------------------------------------
// TASK DETAIL BOTTOM SHEET
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDetailSheet(
    task: TaskDto,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onPriority: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showPriorityOptions by remember {
        mutableStateOf(false)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(
            topStart = 30.dp,
            topEnd = 30.dp
        ),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // SHEET HEADER

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Task details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Review and manage this task",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Close details"
                    )
                }
            }

            HorizontalDivider()

            // TITLE

            Text(
                task.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (task.description.isNotBlank()) {
                Text(
                    task.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    "No description added.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // STATUS AND PRIORITY

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailInfoCard(
                    label = "STATUS",
                    value = task.status.replace("_", " ")
                        .replaceFirstChar { it.uppercase() },
                    modifier = Modifier.weight(1f)
                )

                DetailInfoCard(
                    label = "PRIORITY",
                    value = task.priority.replaceFirstChar { it.uppercase() },
                    modifier = Modifier.weight(1f)
                )
            }

            // DUE DATE

            if (!task.dueDate.isNullOrBlank()) {
                DetailInfoCard(
                    label = "DUE DATE",
                    value = task.dueDate.take(10),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // EDIT TASK

            FilledTonalButton(
                onClick = onEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Edit task",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // PRIORITY ACTION

            OutlinedButton(
                onClick = {
                    showPriorityOptions = !showPriorityOptions
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Change priority")
            }

            if (showPriorityOptions) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("low", "medium", "high", "urgent").forEach { priority ->
                        TextButton(
                            onClick = {
                                onPriority(priority)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                priority.replaceFirstChar { it.uppercase() }
                            )
                        }
                    }
                }
            }

            // COMPLETE ACTION

            Button(
                onClick = onToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    if (task.status == "completed") {
                        "Mark as incomplete"
                    } else {
                        "Mark as completed"
                    }
                )
            }

            // DELETE ACTION

            TextButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Delete task",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// --------------------------------------------------
// DETAIL INFO CARD
// --------------------------------------------------

@Composable
private fun DetailInfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// --------------------------------------------------
// SKELETON LOADING
// --------------------------------------------------

@Composable
private fun TaskSkeletonCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(15.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(11.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Box(
                    modifier = Modifier
                        .width(75.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

// --------------------------------------------------
// EMPTY AND ERROR STATES
// --------------------------------------------------

@Composable
private fun TaskEmptyState(
    icon: String,
    title: String,
    message: String,
    buttonText: String,
    onAction: () -> Unit,
    isError: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.size(88.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        icon,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }

            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(buttonText)
            }
        }
    }
}
