package com.mylife.app.feature.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import com.mylife.app.feature.journal.data.model.JournalDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun JournalScreen(
    state: JournalUiState,
    onSearchChange: (String) -> Unit,
    onSearch: () -> Unit,
    onMoodSelected: (String?) -> Unit,
    onSortChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onEntryClick: (JournalDto) -> Unit,
    onAddClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        if (state.entries.isEmpty() && !state.isLoading) {
            onRefresh()
        }
    }

    val isInitialLoading = state.isLoading && state.entries.isEmpty()
    val hasSearch = state.searchQuery.isNotBlank()
    val hasMoodFilter = state.selectedMood != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // HEADER
            JournalHeader(
                totalEntries = state.totalEntries,
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh
            )

            // SEARCH
            JournalSearchField(
                query = state.searchQuery,
                onQueryChange = onSearchChange,
                onSearch = {
                    keyboardController?.hide()
                    onSearch()
                },
                onClear = {
                    onSearchChange("")
                    onSearch()
                }
            )

            Spacer(Modifier.height(15.dp))

            // MOOD FILTERS
            MoodFilterRow(
                selectedMood = state.selectedMood,
                onMoodSelected = onMoodSelected
            )

            Spacer(Modifier.height(17.dp))

            // LIST HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        when {
                            hasSearch -> "Search results"
                            hasMoodFilter -> "Filtered entries"
                            else -> "Your entries"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        when {
                            hasSearch -> "Results for your search"
                            hasMoodFilter -> "Entries matching your mood"
                            else -> "Your personal collection of memories"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SortButton(
                    sortOrder = state.sortOrder,
                    onClick = {
                        onSortChange(
                            if (state.sortOrder == "-entryDate") {
                                "entryDate"
                            } else {
                                "-entryDate"
                            }
                        )
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            // ERROR WITH EXISTING DATA
            if (state.error != null && state.entries.isNotEmpty()) {
                JournalInlineError(
                    message = state.error,
                    onRetry = onRetry
                )
                Spacer(Modifier.height(8.dp))
            }

            // CONTENT
            when {
                isInitialLoading -> {
                    JournalSkeletonList()
                }

                state.error != null && state.entries.isEmpty() -> {
                    JournalErrorState(
                        message = state.error,
                        onRetry = onRetry
                    )
                }

                state.visibleEntries.isEmpty() -> {
                    JournalEmptyState(
                        hasSearch = hasSearch,
                        hasMoodFilter = hasMoodFilter,
                        selectedMood = state.selectedMood,
                        searchQuery = state.searchQuery,
                        onClearFilters = {
                            onSearchChange("")
                            onSearch()
                            onMoodSelected(null)
                        },
                        onAddClick = onAddClick
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            start = 18.dp,
                            end = 18.dp,
                            top = 2.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.visibleEntries,
                            key = { it.id }
                        ) { entry ->
                            JournalEntryCard(
                                entry = entry,
                                onClick = { onEntryClick(entry) }
                            )
                        }

                        if (state.hasMorePages) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (state.isLoadingMore) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp
                                            )

                                            Text(
                                                "Loading more entries...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = onLoadMore,
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Load more entries")
                                        }
                                    }
                                }
                            }
                        }

                        if (state.isRefreshing) {
                            item {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // FLOATING ACTION BUTTON
        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 16.dp,
                    bottom = 12.dp
                ),
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Create journal entry",
                modifier = Modifier.size(27.dp)
            )
        }
    }
}

// ----------------------------------------------------
// HEADER
// ----------------------------------------------------

@Composable
private fun JournalHeader(
    totalEntries: Int,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                end = 12.dp,
                top = 8.dp,
                bottom = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(15.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                Icons.Default.Book,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(Modifier.width(13.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                "My Journal",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                "$totalEntries ${if (totalEntries == 1) "memory" else "memories"} saved",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onRefresh,
            enabled = !isRefreshing
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Refresh journal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ----------------------------------------------------
// SEARCH
// ----------------------------------------------------

@Composable
private fun JournalSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        placeholder = {
            Text("Search memories, thoughts, tags...")
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Clear search"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(17.dp),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = { onSearch() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    )
}

// ----------------------------------------------------
// MOOD FILTERS
// ----------------------------------------------------

@Composable
private fun MoodFilterRow(
    selectedMood: String?,
    onMoodSelected: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedMood == null,
                onClick = { onMoodSelected(null) },
                label = { Text("All moods") },
                shape = RoundedCornerShape(13.dp)
            )
        }

        items(JournalMoods.all) { mood ->
            FilterChip(
                selected = selectedMood == mood,
                onClick = {
                    onMoodSelected(
                        if (selectedMood == mood) null else mood
                    )
                },
                label = {
                    Text(
                        "${moodEmoji(mood)} " +
                                mood.replaceFirstChar { it.uppercase() }
                    )
                },
                shape = RoundedCornerShape(13.dp)
            )
        }
    }
}

// ----------------------------------------------------
// SORT BUTTON
// ----------------------------------------------------

@Composable
private fun SortButton(
    sortOrder: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                if (sortOrder == "-entryDate") "Newest" else "Oldest",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            Icon(
                Icons.AutoMirrored.Filled.Sort,
                contentDescription = "Change sorting",
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

// ----------------------------------------------------
// ENTRY CARD
// ----------------------------------------------------

@Composable
private fun JournalEntryCard(
    entry: JournalDto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(17.dp)
                    )
                }

                Spacer(Modifier.width(9.dp))

                Text(
                    formatJournalDate(entry.entryDate),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(moodEmoji(entry.mood))

                        Text(
                            entry.mood.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Text(
                entry.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (entry.content.isNotBlank()) {
                Text(
                    entry.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 21.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (entry.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    entry.tags.take(3).forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "#$tag",
                                modifier = Modifier.padding(
                                    horizontal = 9.dp,
                                    vertical = 5.dp
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    if (entry.tags.size > 3) {
                        Text(
                            "+${entry.tags.size - 3}",
                            modifier = Modifier.align(Alignment.CenterVertically),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Open entry",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.width(5.dp))

                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

// ----------------------------------------------------
// SKELETON LOADING
// ----------------------------------------------------

@Composable
private fun JournalSkeletonList() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 18.dp,
            vertical = 4.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(4) {
            JournalSkeletonCard()
        }
    }
}

@Composable
private fun JournalSkeletonCard() {
    val skeletonColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(skeletonColor)
                )

                Spacer(Modifier.width(10.dp))

                Box(
                    Modifier
                        .weight(1f)
                        .height(13.dp)
                        .clip(CircleShape)
                        .background(skeletonColor)
                )

                Spacer(Modifier.width(14.dp))

                Box(
                    Modifier
                        .width(75.dp)
                        .height(27.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(skeletonColor)
                )
            }

            Box(
                Modifier
                    .fillMaxWidth(0.72f)
                    .height(19.dp)
                    .clip(CircleShape)
                    .background(skeletonColor)
            )

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(skeletonColor)
            )

            Box(
                Modifier
                    .fillMaxWidth(0.88f)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(skeletonColor)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(2) {
                    Box(
                        Modifier
                            .width(65.dp)
                            .height(25.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(skeletonColor)
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// EMPTY STATE
// ----------------------------------------------------

@Composable
private fun JournalEmptyState(
    hasSearch: Boolean,
    hasMoodFilter: Boolean,
    selectedMood: String?,
    searchQuery: String,
    onClearFilters: () -> Unit,
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(112.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (hasSearch || hasMoodFilter)
                        Icons.Default.Search
                    else
                        Icons.Default.Book,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            when {
                hasSearch -> "No memories found"
                hasMoodFilter -> "No entries for this mood"
                else -> "Your story starts here"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(9.dp))

        Text(
            when {
                hasSearch ->
                    "We couldn't find anything matching \"$searchQuery\". Try a different keyword."

                hasMoodFilter ->
                    "You don't have any ${selectedMood.orEmpty()} journal entries yet. Try another mood or clear the filter."

                else ->
                    "Every day has a story worth remembering. Start writing your thoughts, experiences and little moments."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(24.dp))

        if (hasSearch || hasMoodFilter) {
            OutlinedButton(
                onClick = onClearFilters,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Clear filters")
            }
        } else {
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Write your first entry")
            }
        }
    }
}

// ----------------------------------------------------
// ERROR STATES
// ----------------------------------------------------

@Composable
private fun JournalInlineError(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 13.dp,
                vertical = 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(Modifier.width(9.dp))

            Text(
                message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun JournalErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Couldn't load your journal",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Try again")
        }
    }
}

// ----------------------------------------------------
// HELPERS
// ----------------------------------------------------

private fun moodEmoji(mood: String): String = when (mood.lowercase()) {
    "happy" -> "😊"
    "excited" -> "🤩"
    "calm" -> "😌"
    "sad" -> "😔"
    "stressed" -> "😣"
    "angry" -> "😠"
    "grateful" -> "🙏"
    else -> "😐"
}

private fun formatJournalDate(value: String): String {
    return try {
        val date = LocalDate.parse(value.take(10))
        date.format(
            DateTimeFormatter.ofPattern(
                "EEE, dd MMM yyyy",
                Locale.getDefault()
            )
        )
    } catch (_: Exception) {
        value
    }
}
