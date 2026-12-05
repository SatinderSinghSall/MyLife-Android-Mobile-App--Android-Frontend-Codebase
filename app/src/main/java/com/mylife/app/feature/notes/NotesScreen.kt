package com.mylife.app.feature.notes

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mylife.app.feature.notes.data.model.NoteDto
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(
    onBackClick: () -> Unit,
    onAddNoteClick: () -> Unit,
    onEditNoteClick: (NoteDto) -> Unit,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var noteToDelete by remember { mutableStateOf<NoteDto?>(null) }
    var selectedNote by remember { mutableStateOf<NoteDto?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }

    val refreshNotes: () -> Unit = {
        scope.launch {
            listState.animateScrollToItem(0)
            viewModel.refresh()
        }
    }

    LaunchedEffect(state.actionMessage) {
        if (state.actionMessage != null) {
            kotlinx.coroutines.delay(2500)
            viewModel.clearMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 4.dp,
                bottom = 76.dp
            ),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {

            // HEADER
            item {
                NotesHeader(
                    totalNotes = state.totalNotes,
                    isRefreshing = state.isRefreshing,
                    onBackClick = onBackClick,
                    onRefresh = refreshNotes
                )
            }

            // SEARCH
            item {
                NoteSearchBar(
                    query = state.searchQuery,
                    onQueryChange = viewModel::search,
                    onSearch = {
                        viewModel.submitSearch()
                    }
                )
            }

            // FILTERS AND SORT
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = state.selectedFilter == NoteFilter.ACTIVE,
                                onClick = {
                                    viewModel.setFilter(NoteFilter.ACTIVE)
                                },
                                label = { Text("All") }
                            )
                        }

                        item {
                            FilterChip(
                                selected = state.selectedFilter == NoteFilter.PINNED,
                                onClick = {
                                    viewModel.setFilter(NoteFilter.PINNED)
                                },
                                label = { Text("Pinned") }
                            )
                        }

                        item {
                            FilterChip(
                                selected = state.selectedFilter == NoteFilter.ARCHIVED,
                                onClick = {
                                    viewModel.setFilter(NoteFilter.ARCHIVED)
                                },
                                label = { Text("Archived") }
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showSortMenu = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sort,
                                contentDescription = "Sort notes",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Recently updated") },
                                onClick = {
                                    showSortMenu = false
                                    viewModel.setSortOrder("-updatedAt")
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Recently created") },
                                onClick = {
                                    showSortMenu = false
                                    viewModel.setSortOrder("-createdAt")
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Title A–Z") },
                                onClick = {
                                    showSortMenu = false
                                    viewModel.setSortOrder("title")
                                }
                            )
                        }
                    }
                }
            }

            // SECTION TITLE
            item {
                Column(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = when (state.selectedFilter) {
                            NoteFilter.ACTIVE -> "Your notes"
                            NoteFilter.PINNED -> "Pinned notes"
                            NoteFilter.ARCHIVED -> "Archived notes"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when {
                            state.isLoading && state.notes.isEmpty() ->
                                "Getting your notes ready…"

                            state.visibleNotes.isEmpty() ->
                                "Your thoughts, all in one place"

                            else ->
                                "${state.visibleNotes.size} notes displayed"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // INITIAL LOADING SKELETONS
            if (state.isLoading && state.notes.isEmpty()) {
                items(4) {
                    NoteCardSkeleton()
                }
            }

            // ERROR STATE
            if (
                state.error != null &&
                state.notes.isEmpty() &&
                !state.isLoading
            ) {
                item {
                    NotesErrorState(
                        message = state.error ?: "Something went wrong.",
                        onRetry = {
                            viewModel.loadNotes()
                        }
                    )
                }
            }

            // EMPTY STATE
            if (
                state.visibleNotes.isEmpty() &&
                !state.isLoading &&
                state.error == null
            ) {
                item {
                    NotesEmptyState(
                        filter = state.selectedFilter,
                        isSearching = state.searchQuery.isNotBlank(),
                        onCreate = onAddNoteClick,
                        onClearSearch = {
                            viewModel.clearSearch()
                        }
                    )
                }
            }

            // NOTES
            items(
                items = state.visibleNotes,
                key = { it.id }
            ) { note ->
                NoteCard(
                    note = note,
                    onClick = {
                        selectedNote = note
                    },
                    onPinClick = {
                        viewModel.togglePin(note)
                    },
                    onArchiveClick = {
                        viewModel.toggleArchive(note)
                    },
                    onDeleteClick = {
                        noteToDelete = note
                    }
                )
            }

            // LOAD MORE
            if (state.hasMorePages && state.visibleNotes.isNotEmpty()) {
                item {
                    TextButton(
                        onClick = {
                            viewModel.loadMore()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoadingMore
                    ) {
                        if (state.isLoadingMore) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("Loading notes…")
                        } else {
                            Text("Load more notes")
                        }
                    }
                }
            }
        }

        // ADD NOTE BUTTON
        FloatingActionButton(
            onClick = onAddNoteClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 10.dp),
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Create note",
                modifier = Modifier.size(25.dp)
            )
        }
    }

    // NOTE DETAIL BOTTOM SHEET
    selectedNote?.let { note ->
        NoteDetailBottomSheet(
            note = note,
            onDismiss = {
                selectedNote = null
            },
            onEdit = {
                selectedNote = null
                onEditNoteClick(note)
            },
            onPin = {
                viewModel.togglePin(note)
                selectedNote = null
            },
            onArchive = {
                viewModel.toggleArchive(note)
                selectedNote = null
            },
            onDelete = {
                selectedNote = null
                noteToDelete = note
            }
        )
    }

    // DELETE CONFIRMATION
    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = {
                noteToDelete = null
            },
            icon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Delete this note?")
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${note.title}\"? This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteNote(note)
                        noteToDelete = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        noteToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ---------------------------------------------------------
// HEADER
// ---------------------------------------------------------

@Composable
private fun NotesHeader(
    totalNotes: Int,
    isRefreshing: Boolean,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 5.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "My Notes",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = "$totalNotes ${if (totalNotes == 1) "note" else "notes"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onRefresh,
            enabled = !isRefreshing,
            modifier = Modifier.size(42.dp)
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh notes",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ---------------------------------------------------------
// SEARCH
// ---------------------------------------------------------

@Composable
private fun NoteSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text("Search notes…")
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        onSearch()
                    }
                ) {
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
            onSearch = {
                onSearch()
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        )
    )
}

// ---------------------------------------------------------
// NOTE CARD
// ---------------------------------------------------------

@Composable
private fun NoteCard(
    note: NoteDto,
    onClick: () -> Unit,
    onPinClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val fallbackColor = MaterialTheme.colorScheme.surfaceContainerLow

    val noteColor = remember(note.color, fallbackColor) {
        try {
            Color(AndroidColor.parseColor(note.color))
        } catch (_: Exception) {
            fallbackColor
        }
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = noteColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                end = 12.dp,
                top = 15.dp,
                bottom = 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title.ifBlank { "Untitled" },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        modifier = Modifier.size(17.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (note.content.isNotBlank()) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (note.tags.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(note.tags.take(4)) { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.09f
                            ),
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                modifier = Modifier.padding(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = 0.08f
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.updatedAt?.take(10) ?: "Recently",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.weight(1f))

                IconButton(
                    onClick = onPinClick,
                    modifier = Modifier.size(35.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = if (note.isPinned) {
                            "Unpin note"
                        } else {
                            "Pin note"
                        },
                        modifier = Modifier.size(18.dp),
                        tint = if (note.isPinned) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                IconButton(
                    onClick = onArchiveClick,
                    modifier = Modifier.size(35.dp)
                ) {
                    Icon(
                        imageVector = if (note.isArchived) {
                            Icons.Default.Unarchive
                        } else {
                            Icons.Default.Archive
                        },
                        contentDescription = if (note.isArchived) {
                            "Restore note"
                        } else {
                            "Archive note"
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(35.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete note",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------
// SKELETON LOADING
// ---------------------------------------------------------

@Composable
private fun NoteCardSkeleton() {
    val transition = rememberInfiniteTransition(
        label = "noteSkeleton"
    )

    val shimmerX by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1250,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "noteShimmer"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 250f, 80f)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonBlock(
                    width = 175.dp,
                    height = 16.dp,
                    brush = shimmerBrush
                )
                Spacer(Modifier.weight(1f))
                SkeletonBlock(
                    width = 17.dp,
                    height = 17.dp,
                    shape = CircleShape,
                    brush = shimmerBrush
                )
            }

            SkeletonBlock(
                modifier = Modifier.fillMaxWidth(),
                height = 11.dp,
                brush = shimmerBrush
            )

            SkeletonBlock(
                modifier = Modifier.fillMaxWidth(0.78f),
                height = 11.dp,
                brush = shimmerBrush
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                SkeletonBlock(
                    width = 55.dp,
                    height = 22.dp,
                    brush = shimmerBrush
                )
                SkeletonBlock(
                    width = 65.dp,
                    height = 22.dp,
                    brush = shimmerBrush
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.35f
                )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonBlock(
                    width = 75.dp,
                    height = 11.dp,
                    brush = shimmerBrush
                )
                Spacer(Modifier.weight(1f))
                SkeletonBlock(
                    width = 95.dp,
                    height = 25.dp,
                    brush = shimmerBrush
                )
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    width: Dp,
    height: Dp,
    shape: Shape = RoundedCornerShape(7.dp),
    brush: Brush
) {
    Box(
        modifier = Modifier
            .size(width, height)
            .clip(shape)
            .background(brush)
    )
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier,
    height: Dp,
    shape: Shape = RoundedCornerShape(7.dp),
    brush: Brush
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(brush)
    )
}

// ---------------------------------------------------------
// EMPTY STATE
// ---------------------------------------------------------

@Composable
private fun NotesEmptyState(
    filter: NoteFilter,
    isSearching: Boolean,
    onCreate: () -> Unit,
    onClearSearch: () -> Unit
) {
    val isEmptySearch = isSearching

    val title = when {
        isEmptySearch -> "No notes found"
        filter == NoteFilter.PINNED -> "Nothing pinned yet"
        filter == NoteFilter.ARCHIVED -> "Your archive is empty"
        else -> "Your ideas start here"
    }

    val description = when {
        isEmptySearch ->
            "Try a different keyword or clear your search."

        filter == NoteFilter.PINNED ->
            "Pin important notes and they will be easy to find here."

        filter == NoteFilter.ARCHIVED ->
            "Notes you archive will be safely kept here."

        else ->
            "Capture ideas, thoughts and everyday moments. Keep everything in one place."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 18.dp,
                vertical = 35.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = if (isEmptySearch) {
                    Icons.Outlined.SearchOff
                } else {
                    Icons.Outlined.Description
                },
                contentDescription = null,
                modifier = Modifier
                    .padding(20.dp)
                    .size(38.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (isEmptySearch) {
            TextButton(onClick = onClearSearch) {
                Text("Clear search")
            }
        } else if (filter == NoteFilter.ACTIVE) {
            TextButton(onClick = onCreate) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Create your first note")
            }
        }
    }
}

// ---------------------------------------------------------
// ERROR STATE
// ---------------------------------------------------------

@Composable
private fun NotesErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(30.dp)
            )

            Text(
                text = "Couldn't load your notes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            TextButton(onClick = onRetry) {
                Text("Try again")
            }
        }
    }
}


// ---------------------------------------------------------
// NOTE DETAIL BOTTOM SHEET
// ---------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteDetailBottomSheet(
    note: NoteDto,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val fallbackColor = MaterialTheme.colorScheme.surfaceContainerLow
    val noteColor = remember(note.color, fallbackColor) {
        try {
            Color(AndroidColor.parseColor(note.color))
        } catch (_: Exception) {
            fallbackColor
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            // Sheet heading
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Note details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your saved note",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close note details"
                    )
                }
            }

            // Full note preview
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = noteColor
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(19.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = note.title.ifBlank { "Untitled" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    if (note.isPinned || note.isArchived) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (note.isPinned) {
                                NoteDetailBadge(
                                    text = "Pinned",
                                    icon = Icons.Default.PushPin
                                )
                            }
                            if (note.isArchived) {
                                NoteDetailBadge(
                                    text = "Archived",
                                    icon = Icons.Default.Archive
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color.Black.copy(alpha = 0.12f)
                    )

                    Text(
                        text = note.content.ifBlank { "No content added." },
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp,
                        color = Color.Black.copy(alpha = 0.88f)
                    )

                    if (note.tags.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "TAGS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = Color.Black.copy(alpha = 0.55f)
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                items(note.tags) { tag ->
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.07f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "#$tag",
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 6.dp
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.Black.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Metadata
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text(
                    text = "NOTE INFORMATION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                NoteDetailInfoRow(
                    label = "Created",
                    value = note.createdAt?.replace("T", " ")?.take(16) ?: "Not available"
                )
                NoteDetailInfoRow(
                    label = "Last updated",
                    value = note.updatedAt?.replace("T", " ")?.take(16) ?: "Not available"
                )
                NoteDetailInfoRow(
                    label = "Color",
                    value = note.color
                )
                NoteDetailInfoRow(
                    label = "Status",
                    value = when {
                        note.isArchived && note.isPinned -> "Pinned · Archived"
                        note.isArchived -> "Archived"
                        note.isPinned -> "Pinned"
                        else -> "Active"
                    }
                )
            }

            // Main action
            androidx.compose.material3.Button(
                onClick = onEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null
                )
                Spacer(Modifier.width(9.dp))
                Text("Edit note", fontWeight = FontWeight.SemiBold)
            }

            // Secondary actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onPin,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (note.isPinned) "Unpin" else "Pin")
                }

                androidx.compose.material3.OutlinedButton(
                    onClick = onArchive,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (note.isArchived) {
                            Icons.Default.Unarchive
                        } else {
                            Icons.Default.Archive
                        },
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (note.isArchived) "Restore" else "Archive")
                }
            }

            TextButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Delete note",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun NoteDetailBadge(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        color = Color.Black.copy(alpha = 0.07f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = Color.Black.copy(alpha = 0.75f)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Black.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun NoteDetailInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}
