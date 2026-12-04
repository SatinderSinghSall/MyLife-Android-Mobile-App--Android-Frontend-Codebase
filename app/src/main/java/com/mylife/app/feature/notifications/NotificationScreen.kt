package com.mylife.app.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mylife.app.feature.notifications.data.model.NotificationDto
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    var selectedNotification by remember { mutableStateOf<NotificationDto?>(null) }
    var detailNotification by remember { mutableStateOf<NotificationDto?>(null) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LaunchedEffect(state.notifications.size, state.hasMorePages, state.isLoadingMore) {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        val totalItems = listState.layoutInfo.totalItemsCount
        if (state.hasMorePages && !state.isLoadingMore && !state.isLoading && totalItems > 0 && lastVisible >= totalItems - 3) {
            viewModel.loadMore()
        }
    }

    var showClearReadDialog by remember {
        mutableStateOf(false)
    }

    var showMarkAllDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NotificationTopBar(
                unreadCount = state.unreadCount,
                onBackClick = onBackClick,
                onMarkAllClick = {
                    showMarkAllDialog = true
                },
                onClearReadClick = {
                    showClearReadDialog = true
                },
                hasUnread = state.unreadCount > 0,
                hasNotifications = state.notifications.isNotEmpty()
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Stay in the loop",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (state.unreadCount > 0) {
                                "You have ${state.unreadCount} unread notifications."
                            } else {
                                "You're all caught up. Nothing new for now."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                state.unreadCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Read status filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationFilterChip(
                    label = "All",
                    selected = state.readFilter == null,
                    onClick = {
                        viewModel.setReadFilter(null)
                    }
                )

                NotificationFilterChip(
                    label = "Unread",
                    selected = state.readFilter == "false",
                    onClick = {
                        viewModel.setReadFilter("false")
                    }
                )

                NotificationFilterChip(
                    label = "Read",
                    selected = state.readFilter == "true",
                    onClick = {
                        viewModel.setReadFilter("true")
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            // Notification list
            when {
                state.isLoading && state.notifications.isEmpty() -> {
                    NotificationLoading()
                }

                state.error != null && state.notifications.isEmpty() -> {
                    NotificationError(
                        message = state.error ?: "Something went wrong.",
                        onRetry = viewModel::loadNotifications
                    )
                }

                state.notifications.isEmpty() -> {
                    NotificationEmptyState(
                        isUnreadFilter = state.readFilter == "false",
                        onRefresh = viewModel::refresh
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 4.dp,
                            end = 16.dp,
                            bottom = 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (state.isRefreshing) {
                            item {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        items(
                            items = state.notifications,
                            key = { it.id }
                        ) { notification ->

                            NotificationCard(
                                notification = notification,
                                onClick = {
                                    detailNotification = notification.copy(isRead = true)
                                    if (!notification.isRead) viewModel.markAsRead(notification)
                                },
                                onMoreClick = {
                                    selectedNotification = notification
                                }
                            )
                        }

                        if (state.hasMorePages) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (state.isLoadingMore) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                        Text(
                                            "Loading more notifications…",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        OutlinedButton(
                                            onClick = viewModel::loadMore,
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Load more")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "${state.totalNotifications} notifications",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (state.actionError != null) {
                Snackbar(
                    modifier = Modifier.padding(12.dp),
                    action = {
                        TextButton(
                            onClick = viewModel::clearMessages
                        ) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(state.actionError ?: "")
                }
            }
        }
    }

    // Tap a notification to open its full detail view; unread items are marked read above.
    detailNotification?.let { notification ->
        NotificationDetailDialog(
            notification = notification,
            onDismiss = { detailNotification = null },
            onMarkUnread = {
                detailNotification = null
                // The backend currently exposes mark-as-read only in this screen's ViewModel.
            },
            onDelete = {
                viewModel.deleteNotification(notification)
                detailNotification = null
            }
        )
    }

    // Individual notification overflow menu
    selectedNotification?.let { notification ->
        NotificationOptionsDialog(
            notification = notification,
            onDismiss = {
                selectedNotification = null
            },
            onMarkRead = {
                viewModel.markAsRead(notification)
                selectedNotification = null
            },
            onDelete = {
                viewModel.deleteNotification(notification)
                selectedNotification = null
            }
        )
    }

    // Mark all as read confirmation
    if (showMarkAllDialog) {
        AlertDialog(
            onDismissRequest = {
                showMarkAllDialog = false
            },
            icon = {
                Icon(Icons.Outlined.DoneAll, contentDescription = null)
            },
            title = {
                Text("Mark all as read?")
            },
            text = {
                Text("All your unread notifications will be marked as read.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.markAllAsRead()
                        showMarkAllDialog = false
                    }
                ) {
                    Text("Mark all read")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showMarkAllDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clear read notifications confirmation
    if (showClearReadDialog) {
        AlertDialog(
            onDismissRequest = {
                showClearReadDialog = false
            },
            icon = {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = null
                )
            },
            title = {
                Text("Clear read notifications?")
            },
            text = {
                Text("This permanently deletes all notifications that have already been read.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllRead()
                        showClearReadDialog = false
                    }
                ) {
                    Text(
                        "Clear read",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showClearReadDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ----------------------------------------------------
// TOP BAR
// ----------------------------------------------------

@Composable
private fun NotificationTopBar(
    unreadCount: Int,
    onBackClick: () -> Unit,
    onMarkAllClick: () -> Unit,
    onClearReadClick: () -> Unit,
    hasUnread: Boolean,
    hasNotifications: Boolean
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back"
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$unreadCount unread",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box {
            IconButton(
                onClick = {
                    menuExpanded = true
                },
                enabled = hasNotifications
            ) {
                Icon(
                    Icons.Outlined.MoreVert,
                    contentDescription = "More options"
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
                        Text("Mark all as read")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.DoneAll,
                            contentDescription = null
                        )
                    },
                    enabled = hasUnread,
                    onClick = {
                        menuExpanded = false
                        onMarkAllClick()
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("Clear read notifications")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onClearReadClick()
                    }
                )
            }
        }
    }
}

// ----------------------------------------------------
// FILTER CHIP
// ----------------------------------------------------

@Composable
private fun NotificationFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(label)
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            null
        }
    )
}

// ----------------------------------------------------
// NOTIFICATION CARD
// ----------------------------------------------------

@Composable
private fun NotificationCard(
    notification: NotificationDto,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val icon = notificationIcon(notification.type)
    val iconColor = notificationColor(notification.type)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = if (!notification.isRead) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (!notification.isRead) {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            )
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 15.dp,
                vertical = 16.dp
            ),
            verticalAlignment = Alignment.Top
        ) {
            // Type icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(iconColor.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = notification.type,
                    tint = iconColor,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (!notification.isRead) {
                            FontWeight.Bold
                        } else {
                            FontWeight.SemiBold
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = notification.type.replaceFirstChar {
                            it.uppercase()
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = iconColor,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = formatNotificationDate(notification.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onMoreClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "Notification options",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ----------------------------------------------------
// NOTIFICATION OPTIONS
// ----------------------------------------------------

@Composable
private fun NotificationOptionsDialog(
    notification: NotificationDto,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        },
        title = {
            Text("Notification options", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    notification.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (notification.isRead) "This notification has been read."
                    else "This notification is still unread.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    formatNotificationDate(notification.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!notification.isRead) {
                    TextButton(onClick = onMarkRead) {
                        Icon(Icons.Outlined.Check, contentDescription = null)
                        Spacer(Modifier.width(5.dp))
                        Text("Mark read")
                    }
                }
                TextButton(onClick = onDelete) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun NotificationDetailDialog(
    notification: NotificationDto,
    onDismiss: () -> Unit,
    onMarkUnread: () -> Unit,
    onDelete: () -> Unit
) {
    val icon = notificationIcon(notification.type)
    val tint = notificationColor(notification.type)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
                }
            }
        },
        title = {
            Text(
                notification.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        notification.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        notification.type.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                        color = tint,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            if (notification.isRead) "Read" else "Unread",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        formatNotificationDate(notification.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) { Text("Done") }
            }
        }
    )
}


// ----------------------------------------------------
// EMPTY STATE
// ----------------------------------------------------

@Composable
private fun NotificationEmptyState(
    isUnreadFilter: Boolean,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(94.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsNone,
                contentDescription = null,
                modifier = Modifier.size(43.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = if (isUnreadFilter) {
                "You're all caught up!"
            } else {
                "No notifications yet"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            text = if (isUnreadFilter) {
                "There are no unread notifications."
            } else {
                "When something needs your attention, you'll find it here."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(18.dp))

        OutlinedButton(onClick = onRefresh) {
            Icon(
                Icons.Outlined.Refresh,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text("Refresh")
        }
    }
}

// ----------------------------------------------------
// LOADING STATE
// ----------------------------------------------------

@Composable
private fun NotificationLoading() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(5) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.55f)
                                .height(14.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(0.9f)
                                .height(11.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(0.35f)
                                .height(9.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                    }
                }
            }
        }
    }
}


// ----------------------------------------------------
// ERROR STATE
// ----------------------------------------------------

@Composable
private fun NotificationError(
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
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsNone,
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Couldn't load notifications",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(18.dp))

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

// ----------------------------------------------------
// ICON HELPERS
// ----------------------------------------------------

private fun notificationIcon(type: String): ImageVector {
    return when (type.lowercase()) {
        "reminder" -> Icons.Outlined.Schedule
        "task" -> Icons.Outlined.TaskAlt
        "event" -> Icons.Outlined.Event
        "goal" -> Icons.Outlined.Flag
        "habit" -> Icons.Outlined.CheckCircle
        else -> Icons.Outlined.NotificationsNone
    }
}

private fun notificationColor(type: String): Color {
    return when (type.lowercase()) {
        "reminder" -> Color(0xFFB7791F)
        "task" -> Color(0xFF3974B8)
        "event" -> Color(0xFF16856B)
        "goal" -> Color(0xFF8055B5)
        "habit" -> Color(0xFF268A65)
        else -> Color(0xFF64748B)
    }
}

// ----------------------------------------------------
// DATE FORMATTER
// ----------------------------------------------------

private fun formatNotificationDate(value: String?): String {
    if (value.isNullOrBlank()) return "Recently"

    return try {
        val instant = Instant.parse(value)

        DateTimeFormatter
            .ofPattern("dd MMM, hh:mm a", Locale.getDefault())
            .withZone(java.time.ZoneId.systemDefault())
            .format(instant)

    } catch (_: Exception) {
        try {
            OffsetDateTime.parse(value).format(
                DateTimeFormatter.ofPattern(
                    "dd MMM, hh:mm a",
                    Locale.getDefault()
                )
            )
        } catch (_: Exception) {
            value
        }
    }
}
