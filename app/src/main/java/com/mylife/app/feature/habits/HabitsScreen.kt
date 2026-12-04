package com.mylife.app.feature.habits

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylife.app.feature.habits.data.model.HabitDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: HabitViewModel,
    onCreateHabit: () -> Unit,
    onEditHabit: (HabitDto) -> Unit,
    onHabitClick: (HabitDto) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var selectedMenuHabit by remember {
        mutableStateOf<HabitDto?>(null)
    }

    var habitToDelete by remember {
        mutableStateOf<HabitDto?>(null)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateHabit,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create habit"
                )
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // HEADER
            item {
                HabitsHeader(
                    isLoading = state.isLoading && state.habits.isNotEmpty(),
                    onRefresh = viewModel::refresh
                )
            }

            // SUMMARY
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = "Total habits",
                        value = state.totalHabits.toString(),
                        icon = Icons.Default.ShowChart,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Active habits",
                        value = state.activeHabits.size.toString(),
                        icon = Icons.Default.Check,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // SEARCH
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::search,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search your habits")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    viewModel.search("")
                                    viewModel.submitSearch()
                                }
                            ) {
                                Text("Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            // FREQUENCY FILTERS
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = "Your routines",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedFrequency == null,
                            onClick = {
                                viewModel.setFrequencyFilter(null)
                            },
                            label = { Text("All") }
                        )

                        FilterChip(
                            selected = state.selectedFrequency == "daily",
                            onClick = {
                                viewModel.setFrequencyFilter("daily")
                            },
                            label = { Text("Daily") }
                        )

                        FilterChip(
                            selected = state.selectedFrequency == "weekly",
                            onClick = {
                                viewModel.setFrequencyFilter("weekly")
                            },
                            label = { Text("Weekly") }
                        )

                        FilterChip(
                            selected = state.selectedFrequency == "custom",
                            onClick = {
                                viewModel.setFrequencyFilter("custom")
                            },
                            label = { Text("Custom") }
                        )
                    }
                }
            }

            // ARCHIVED FILTER
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 15.dp,
                            vertical = 10.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Archive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                "Archived habits",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Include your archived routines",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = state.showArchived,
                            onCheckedChange = viewModel::setShowArchived
                        )
                    }
                }
            }

            // LOADING INDICATOR FOR REFRESH
            if (state.isLoading && state.habits.isNotEmpty()) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                    )
                }
            }

            // ERROR WITH EXISTING DATA
            if (state.error != null && state.habits.isNotEmpty()) {
                item {
                    ErrorBanner(
                        message = state.error ?: "Something went wrong.",
                        onRetry = viewModel::refresh
                    )
                }
            }

            // INITIAL LOADING
            if (state.isLoading && state.habits.isEmpty()) {
                item {
                    LoadingHabits()
                }
            }

            // ERROR WITHOUT DATA
            else if (state.error != null && state.habits.isEmpty()) {
                item {
                    HabitsEmptyState(
                        title = "Unable to load habits",
                        message = state.error
                            ?: "Please check your connection and try again.",
                        action = "Try again",
                        onAction = viewModel::refresh,
                        showIcon = true
                    )
                }
            }

            // EMPTY STATE
            else if (state.habits.isEmpty()) {
                item {
                    HabitsEmptyState(
                        title = if (state.showArchived) {
                            "No archived habits"
                        } else {
                            "Start a new routine"
                        },
                        message = if (state.showArchived) {
                            "Habits you archive will appear here."
                        } else {
                            "Small daily actions create big changes. Add your first habit and start building consistency."
                        },
                        action = if (state.showArchived) null else "Create your first habit",
                        onAction = onCreateHabit,
                        showIcon = false
                    )
                }
            }

            // HABIT LIST
            else {
                items(
                    items = state.habits,
                    key = { it.id }
                ) { habit ->

                    HabitCard(
                        habit = habit,
                        isSelected = state.selectedHabit?.id == habit.id,
                        streak = if (
                            state.selectedHabit?.id == habit.id
                        ) {
                            state.selectedHabitStats
                                ?.streaks?.currentStreak
                        } else {
                            null
                        },
                        archived = state.showArchived,
                        onClick = {
                            viewModel.selectHabit(habit)
                            onHabitClick(habit)
                        },
                        onComplete = {
                            viewModel.completeHabit(habit)
                        },
                        onEdit = {
                            onEditHabit(habit)
                        },
                        onMenu = {
                            selectedMenuHabit = habit
                        }
                    )
                }

                // PAGINATION
                if (state.isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                        }
                    }
                } else if (state.hasMorePages) {
                    item {
                        TextButton(
                            onClick = viewModel::loadMore,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Load more habits")
                        }
                    }
                }
            }
        }
    }

    // HABIT OPTIONS
    selectedMenuHabit?.let { habit ->
        AlertDialog(
            onDismissRequest = {
                selectedMenuHabit = null
            },
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = habit.title,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = {
                            selectedMenuHabit = null
                            onEditHabit(habit)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Edit habit",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TextButton(
                        onClick = {
                            selectedMenuHabit = null
                            viewModel.setHabitArchived(
                                habit,
                                !habit.isArchived
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Archive, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (habit.isArchived) "Restore habit" else "Archive habit",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TextButton(
                        onClick = {
                            habitToDelete = habit
                            selectedMenuHabit = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Delete habit",
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedMenuHabit = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    // DELETE CONFIRMATION
    habitToDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = {
                habitToDelete = null
            },
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "Delete habit?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to permanently delete \"${habit.title}\"? " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteHabit(habit)
                        habitToDelete = null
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
                        habitToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --------------------------------------------------
// HEADER
// --------------------------------------------------

@Composable
private fun HabitsHeader(
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "My Habits",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Build consistency, one day at a time.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onRefresh,
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(21.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Refresh habits"
                )
            }
        }
    }
}

// --------------------------------------------------
// SUMMARY CARD
// --------------------------------------------------

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(21.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

// --------------------------------------------------
// HABIT CARD
// --------------------------------------------------

@Composable
private fun HabitCard(
    habit: HabitDto,
    isSelected: Boolean,
    streak: Int?,
    archived: Boolean,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onMenu: () -> Unit
) {
    val defaultColor = MaterialTheme.colorScheme.primary

    val habitColor = remember(habit.color, defaultColor) {
        try {
            Color(AndroidColor.parseColor(habit.color))
        } catch (_: Exception) {
            defaultColor
        }
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = if (isSelected) {
            BorderStroke(
                1.5.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            )
        } else {
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
        },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {

            // TITLE AND OPTIONS
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = habitColor.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = habitColor,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = habitColor.copy(alpha = 0.13f)
                        ) {
                            Text(
                                text = habit.frequency.replaceFirstChar {
                                    it.uppercase()
                                },
                                modifier = Modifier.padding(
                                    horizontal = 9.dp,
                                    vertical = 4.dp
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = habitColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (habit.isArchived) {
                            Text(
                                "Archived",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(onClick = onMenu) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Habit options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // DESCRIPTION
            if (habit.description.isNotBlank()) {
                Text(
                    text = habit.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // TARGET AND STREAK
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "Daily target",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        "${habit.targetCount} ${
                            if (habit.targetCount == 1) "time" else "times"
                        }",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (streak != null && streak > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(16.dp)
                            )

                            Spacer(Modifier.width(5.dp))

                            Text(
                                "$streak day streak",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // WEEKDAYS
            if (habit.weekdays.isNotEmpty()) {
                val dayNames = listOf(
                    "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
                )

                Text(
                    text = habit.weekdays.sorted()
                        .mapNotNull { dayNames.getOrNull(it) }
                        .joinToString("  ·  "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ACTIONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!archived) {
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 11.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(7.dp))

                        Text("Complete")
                    }
                }

                TextButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Edit")
                }
            }
        }
    }
}

// --------------------------------------------------
// LOADING STATE
// --------------------------------------------------

@Composable
private fun LoadingHabits() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            strokeWidth = 3.dp
        )

        Text(
            "Loading your habits...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        repeat(3) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                        ) {}

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LoadingBar(0.75f)
                            LoadingBar(0.45f)
                        }
                    }

                    LoadingBar(1f)
                }
            }
        }
    }
}

@Composable
private fun LoadingBar(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(9.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    )
}

// --------------------------------------------------
// ERROR BANNER
// --------------------------------------------------

@Composable
private fun ErrorBanner(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    "Couldn't refresh habits",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

// --------------------------------------------------
// EMPTY AND FULL ERROR STATE
// --------------------------------------------------

@Composable
private fun HabitsEmptyState(
    title: String,
    message: String,
    action: String?,
    onAction: () -> Unit,
    showIcon: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(68.dp),
                shape = CircleShape,
                color = if (showIcon) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (showIcon) {
                            Icons.Default.Refresh
                        } else {
                            Icons.Default.ShowChart
                        },
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = if (showIcon) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (action != null) {
                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(action)
                }
            }
        }
    }
}
