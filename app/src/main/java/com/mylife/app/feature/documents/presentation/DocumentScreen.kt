package com.mylife.app.feature.documents.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylife.app.feature.documents.data.model.DocumentDto
import java.text.SimpleDateFormat
import java.util.Locale

private val documentCategories = listOf(
    "All",
    "General",
    "Personal",
    "Work",
    "Finance",
    "Education"
)

@Composable
fun DocumentScreen(
    viewModel: DocumentViewModel,
    onUploadClick: () -> Unit,
    onDocumentClick: (DocumentDto) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val filteredDocuments = state.documents.filter { document ->
        document.originalName.contains(state.searchQuery, ignoreCase = true) ||
                document.category.contains(state.searchQuery, ignoreCase = true) ||
                document.description.contains(state.searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DocumentHeader(
                totalDocuments = state.totalDocuments,
                onUploadClick = onUploadClick
            )
        }

        item {
            DocumentSearchField(
                query = state.searchQuery,
                onQueryChange = viewModel::updateSearchQuery
            )
        }

        item {
            DocumentCategoryRow(
                selectedCategory = state.selectedCategory,
                onCategorySelected = { category ->
                    viewModel.selectCategory(category)
                }
            )
        }

        if (state.isLoading) {
            item {
                DocumentLoadingState()
            }
        } else if (state.error != null && state.documents.isEmpty()) {
            item {
                DocumentErrorState(
                    message = state.error ?: "Unable to load documents.",
                    onRetry = viewModel::retry
                )
            }
        } else if (filteredDocuments.isEmpty()) {
            item {
                DocumentEmptyState(
                    hasSearch = state.searchQuery.isNotBlank(),
                    onUploadClick = onUploadClick
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your documents",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "${filteredDocuments.size} shown",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(
                items = filteredDocuments,
                key = { it.id }
            ) { document ->
                DocumentCard(
                    document = document,
                    onClick = { onDocumentClick(document) }
                )
            }

            if (state.isLoadingMore) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            } else if (state.hasMorePages && state.searchQuery.isBlank()) {
                item {
                    TextButton(
                        onClick = viewModel::loadMoreDocuments,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Load more documents")
                    }
                }
            }
        }

        if (state.error != null && state.documents.isNotEmpty()) {
            item {
                Text(
                    text = state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DocumentHeader(
    totalDocuments: Int,
    onUploadClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Documents",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "$totalDocuments saved ${if (totalDocuments == 1) "document" else "documents"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(
            onClick = onUploadClick,
            contentPadding = PaddingValues(
                horizontal = 14.dp,
                vertical = 9.dp
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text("Upload")
        }
    }
}

@Composable
private fun DocumentSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text("Search documents...")
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}

@Composable
private fun DocumentCategoryRow(
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 4.dp)
    ) {
        items(documentCategories) { category ->
            val selected = if (category == "All") {
                selectedCategory == null
            } else {
                selectedCategory == category
            }

            FilterChip(
                selected = selected,
                onClick = {
                    onCategorySelected(
                        if (category == "All") null else category
                    )
                },
                label = {
                    Text(category)
                }
            )
        }
    }
}

@Composable
private fun DocumentCard(
    document: DocumentDto,
    onClick: () -> Unit
) {
    val icon = when (document.mimeType.lowercase()) {
        "application/pdf" -> Icons.Outlined.PictureAsPdf
        "image/jpeg", "image/png", "image/webp" -> Icons.Outlined.Image
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" ->
            Icons.Outlined.TableChart
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document" ->
            Icons.Outlined.Description
        else -> Icons.AutoMirrored.Outlined.InsertDriveFile
    }

    val iconColor = when (document.mimeType.lowercase()) {
        "application/pdf" -> Color(0xFFE05A5A)
        "image/jpeg", "image/png", "image/webp" -> Color(0xFF398BCE)
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" ->
            Color(0xFF269B72)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = document.originalName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = document.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = formatDocumentSize(document.sizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = formatDocumentDate(document.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Outlined.FolderOpen,
                contentDescription = "Open document",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun DocumentLoadingState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun DocumentEmptyState(
    hasSearch: Boolean,
    onUploadClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 36.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (hasSearch) {
                    Icons.Outlined.Search
                } else {
                    Icons.Outlined.CloudUpload
                },
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (hasSearch) "No matching documents" else "No documents yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = if (hasSearch) {
                "Try another name or search term."
            } else {
                "Upload your important files and keep them organised."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!hasSearch) {
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onUploadClick) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload document")
            }
        }
    }
}

@Composable
private fun DocumentErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 36.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(38.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Couldn't load documents",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onRetry) {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Try again")
        }
    }
}

private fun formatDocumentSize(sizeBytes: Long): String {
    return when {
        sizeBytes < 1024 -> "$sizeBytes B"
        sizeBytes < 1024 * 1024 ->
            String.format(Locale.getDefault(), "%.1f KB", sizeBytes / 1024.0)
        else ->
            String.format(
                Locale.getDefault(),
                "%.1f MB",
                sizeBytes / (1024.0 * 1024.0)
            )
    }
}

private fun formatDocumentDate(date: String?): String {
    if (date.isNullOrBlank()) return "Recently added"

    return try {
        val inputFormats = listOf(
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        )

        val parsedDate = inputFormats.firstNotNullOfOrNull { format ->
            runCatching { format.parse(date) }.getOrNull()
        }

        parsedDate?.let {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it)
        } ?: "Recently added"
    } catch (_: Exception) {
        "Recently added"
    }
}
