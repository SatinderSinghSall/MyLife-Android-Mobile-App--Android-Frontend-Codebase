package com.mylife.app.feature.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.mylife.app.feature.notes.data.model.NoteCreateRequest
import com.mylife.app.feature.notes.data.model.NoteDto

private val NoteColors = listOf(
    "#FFFFFF",
    "#FFF3CD",
    "#FCE4EC",
    "#E3F2FD",
    "#E8F5E9",
    "#F3E5F5",
    "#FBE9E7",
    "#ECEFF1"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteCreateEditScreen(
    note: NoteDto?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    val isEditing = note != null
    val isSaving = state.isSaving

    var title by remember(note?.id) {
        mutableStateOf(note?.title.orEmpty())
    }

    var content by remember(note?.id) {
        mutableStateOf(note?.content.orEmpty())
    }

    var selectedColor by remember(note?.id) {
        mutableStateOf(note?.color ?: "#FFFFFF")
    }

    var isPinned by remember(note?.id) {
        mutableStateOf(note?.isPinned ?: false)
    }

    var isArchived by remember(note?.id) {
        mutableStateOf(note?.isArchived ?: false)
    }

    var tags by remember(note?.id) {
        mutableStateOf(note?.tags?.joinToString(", ") ?: "")
    }

    var showColorPicker by remember {
        mutableStateOf(false)
    }

    var localError by remember(note?.id) {
        mutableStateOf<String?>(null)
    }

    var titleTouched by remember(note?.id) {
        mutableStateOf(false)
    }

    val titleError = when {
        titleTouched && title.isBlank() ->
            "A note title is required."

        title.length > 200 ->
            "Title cannot exceed 200 characters."

        else -> null
    }

    val contentError = if (content.length > 50000) {
        "Content cannot exceed 50,000 characters."
    } else null

    val canSave = title.isNotBlank() &&
            title.length <= 200 &&
            content.length <= 50000 &&
            !isSaving

    fun saveNote() {
        titleTouched = true
        localError = null

        when {
            title.isBlank() -> {
                localError = "Please enter a title for your note."
            }

            title.length > 200 -> {
                localError = "Title cannot exceed 200 characters."
            }

            content.length > 50000 -> {
                localError = "Content cannot exceed 50,000 characters."
            }

            else -> {
                val tagList = tags
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()

                val request = NoteCreateRequest(
                    title = title.trim(),
                    content = content,
                    color = selectedColor,
                    isPinned = isPinned,
                    isArchived = isArchived,
                    tags = tagList
                )

                if (isEditing) {
                    viewModel.updateNote(
                        id = note!!.id,
                        request = request,
                        onSuccess = onSaved
                    )
                } else {
                    viewModel.createNote(
                        request = request,
                        onSuccess = onSaved
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(58.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        enabled = !isSaving
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = if (isEditing) "Edit note" else "New note",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (isEditing) {
                                "Make your changes"
                            } else {
                                "Capture a thought or idea"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = if (isEditing) {
                                Icons.Outlined.Edit
                            } else {
                                Icons.Outlined.Description
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(11.dp)
                        )
                    }
                }
            }
        },

        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(52.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = ::saveNote,
                        enabled = canSave,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(52.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(19.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Saving…")
                        } else {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                if (isEditing) "Save changes" else "Save note",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(19.dp)
            ) {

                // INTRO
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isEditing) {
                            "Refine your thoughts"
                        } else {
                            "What's on your mind?"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    )

                    Text(
                        text = "Write freely. Your notes are saved securely to your account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ERROR
                localError?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = error,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall
                            )

                            IconButton(
                                onClick = { localError = null },
                                enabled = !isSaving
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Dismiss error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // NOTE CONTENT
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Your note",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleTouched = true
                            localError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving,
                        isError = titleError != null,
                        label = { Text("Title") },
                        placeholder = {
                            Text("Give your note a title")
                        },
                        singleLine = true,
                        supportingText = {
                            Text(
                                text = titleError ?: "${title.length}/200",
                                color = if (titleError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = {
                            content = it
                            localError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp),
                        enabled = !isSaving,
                        isError = contentError != null,
                        label = { Text("Start writing") },
                        placeholder = {
                            Text(
                                "Write your thoughts, ideas, plans or anything you want to remember…"
                            )
                        },
                        supportingText = {
                            Text(
                                text = contentError ?: "${content.length}/50,000",
                                color = if (contentError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                // TAGS
                Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "Tags",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving,
                        label = { Text("Add tags") },
                        placeholder = {
                            Text("Work, ideas, personal…")
                        },
                        supportingText = {
                            Text("Separate tags with commas")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(15.dp)
                    )

                    val previewTags = tags
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()

                    if (previewTags.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            previewTags.take(4).forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "#$tag",
                                        modifier = Modifier.padding(
                                            horizontal = 9.dp,
                                            vertical = 6.dp
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // APPEARANCE
                Column(
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ColorLens,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            "Note color",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        "Choose a subtle color to recognize this note quickly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NoteColors.forEach { hex ->
                            val color = Color(
                                AndroidColorValue(hex)
                            )

                            val selected = selectedColor == hex

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable(enabled = !isSaving) {
                                        selectedColor = hex
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected color",
                                        tint = Color.DarkGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // OPTIONS
                Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "Options",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    NoteOptionRow(
                        title = "Pin this note",
                        description = "Keep it at the top of your notes.",
                        icon = {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = null
                            )
                        },
                        checked = isPinned,
                        enabled = !isSaving,
                        onCheckedChange = { isPinned = it }
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = 0.5f
                        )
                    )

                    NoteOptionRow(
                        title = "Archive this note",
                        description = "Move it out of your active notes.",
                        icon = {
                            Icon(
                                Icons.Default.Archive,
                                contentDescription = null
                            )
                        },
                        checked = isArchived,
                        enabled = !isSaving,
                        onCheckedChange = { isArchived = it }
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(
                        alpha = 0.55f
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(
                        text = "Your note is associated with your account and can be accessed whenever you sign in.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // SAVING OVERLAY
            if (isSaving) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.30f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = 30.dp,
                                vertical = 24.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = if (isEditing) {
                                    "Updating note…"
                                } else {
                                    "Creating note…"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Please wait",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteOptionRow(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                modifier = Modifier.padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

private fun AndroidColorValue(hex: String): Int {
    return try {
        android.graphics.Color.parseColor(hex)
    } catch (_: Exception) {
        android.graphics.Color.WHITE
    }
}
