package com.mylife.app.feature.more

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class MoreMenuItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

private data class MoreMenuSection(
    val title: String,
    val items: List<MoreMenuItem>
)

@Composable
fun MoreScreen(
    onNavigate: (String) -> Unit
) {
    val sections = listOf(
        MoreMenuSection(
            title = "Productivity",
            items = listOf(
                MoreMenuItem(
                    title = "Reminders",
                    description = "Never miss something important",
                    icon = Icons.Outlined.NotificationsActive,
                    route = "reminders"
                ),
                MoreMenuItem(
                    title = "Habits",
                    description = "Build better daily routines",
                    icon = Icons.Outlined.Repeat,
                    route = "habits"
                ),
                MoreMenuItem(
                    title = "Goals",
                    description = "Keep track of your progress",
                    icon = Icons.Outlined.Flag,
                    route = "goals"
                )
            )
        ),

        MoreMenuSection(
            title = "Personal management",
            items = listOf(
                MoreMenuItem(
                    title = "Notes",
                    description = "Capture your thoughts and ideas",
                    icon = Icons.Outlined.EditNote,
                    route = "notes"
                ),
                MoreMenuItem(
                    title = "Journal",
                    description = "Your personal daily journal",
                    icon = Icons.Outlined.MenuBook,
                    route = "journal"
                ),
                MoreMenuItem(
                    title = "Documents",
                    description = "Keep your important files together",
                    icon = Icons.Outlined.FolderOpen,
                    route = "documents"
                ),
                MoreMenuItem(
                    title = "Notifications",
                    description = "View your recent notifications",
                    icon = Icons.Outlined.Notifications,
                    route = "notifications"
                )
            )
        ),

        MoreMenuSection(
            title = "Account",
            items = listOf(
                MoreMenuItem(
                    title = "Profile",
                    description = "Manage your personal information",
                    icon = Icons.Outlined.AccountCircle,
                    route = "profile"
                ),
                MoreMenuItem(
                    title = "Settings",
                    description = "Customize your MyLife experience",
                    icon = Icons.Outlined.Settings,
                    route = "settings"
                )
            )
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(21.dp)
    ) {
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "More",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Everything you need, all in one place.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        sections.forEach { section ->
            item {
                MoreSectionCard(
                    section = section,
                    onNavigate = onNavigate
                )
            }
        }

        item {
            Text(
                text = "MyLife  •  Your personal space",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MoreSectionCard(
    section: MoreMenuSection,
    onNavigate: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text(
            text = section.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
        ) {
            Column {
                section.items.forEachIndexed { index, item ->

                    MoreMenuRow(
                        item = item,
                        onClick = {
                            onNavigate(item.route)
                        }
                    )

                    if (index != section.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 70.dp),
                            thickness = 0.7.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                                .copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMenuRow(
    item: MoreMenuItem,
    onClick: () -> Unit
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(
                horizontal = 14.dp,
                vertical = 13.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.width(13.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = "Open ${item.title}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp)
        )
    }
}
