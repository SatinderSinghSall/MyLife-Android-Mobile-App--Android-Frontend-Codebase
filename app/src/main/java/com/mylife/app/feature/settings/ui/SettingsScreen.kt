package com.mylife.app.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mylife.app.feature.settings.data.model.SettingsDto
import com.mylife.app.feature.settings.data.model.UpdateSettingsRequest
import com.mylife.app.feature.settings.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    var draft by remember {
        mutableStateOf<SettingsDto?>(null)
    }

    LaunchedEffect(state.settings) {
        state.settings?.let {
            draft = it
        }
    }

    val settings = draft
    val isSaving = state.isSaving
    val hasChanges = settings != null && settings != state.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // TOP APP BAR
        SettingsHeader(
            onBack = onBack
        )

        // Background refresh indicator
        if (state.isLoading && state.settings != null) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        // MAIN CONTENT
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                state.isLoading && state.settings == null -> {
                    SettingsLoadingContent()
                }

                state.error != null && state.settings == null -> {
                    SettingsMainError(
                        message = state.error ?: "Unable to load settings.",
                        onRetry = viewModel::loadSettings
                    )
                }

                settings != null -> {
                    SettingsContent(
                        settings = settings,
                        isSaving = isSaving,
                        saveError = state.saveError,
                        saveSuccess = state.saveSuccess,
                        onThemeChange = {
                            draft = settings.copy(theme = it)
                        },
                        onNotificationsChange = {
                            draft = settings.copy(notifications = it)
                        },
                        onTimezoneChange = {
                            draft = settings.copy(timezone = it)
                        },
                        onCurrencyChange = {
                            draft = settings.copy(currency = it)
                        },
                        onDateFormatChange = {
                            draft = settings.copy(dateFormat = it)
                        }
                    )
                }
            }
        }

        // STICKY BOTTOM SAVE BAR
        if (settings != null) {
            SettingsFooter(
                isSaving = isSaving,
                hasChanges = hasChanges,
                onSave = {
                    viewModel.updateSettings(
                        UpdateSettingsRequest(
                            theme = settings.theme,
                            timezone = settings.timezone,
                            currency = settings.currency,
                            dateFormat = settings.dateFormat,
                            notifications = settings.notifications
                        )
                    )
                }
            )
        }
    }
}

// ---------------------------------------------------------
// HEADER
// ---------------------------------------------------------

@Composable
private fun SettingsHeader(
    onBack: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = WindowInsets.statusBars.asPaddingValues()
                        .calculateTopPadding() + 8.dp,
                    start = 16.dp,
                    end = 20.dp,
                    bottom = 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back"
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Make MyLife work your way",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(21.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------
// MAIN SETTINGS CONTENT
// ---------------------------------------------------------

@Composable
private fun SettingsContent(
    settings: SettingsDto,
    isSaving: Boolean,
    saveError: String?,
    saveSuccess: Boolean,
    onThemeChange: (String) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onTimezoneChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onDateFormatChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Intro
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Your preferences",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Manage how your app looks, behaves and displays information.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Inline save feedback
        if (saveError != null) {
            SettingsFeedback(
                message = saveError,
                isError = true
            )
        }

        if (saveSuccess) {
            SettingsFeedback(
                message = "Your settings have been saved successfully.",
                isError = false
            )
        }

        // APPEARANCE
        SettingsGroup(
            title = "Appearance",
            subtitle = "Personalize your experience",
            icon = Icons.Default.Palette
        ) {
            SettingsDropdownRow(
                title = "App theme",
                description = "Choose your preferred appearance",
                value = settings.theme,
                displayValue = {
                    it.replaceFirstChar { character ->
                        character.uppercase()
                    }
                },
                options = listOf("system", "light", "dark"),
                enabled = !isSaving,
                onSelect = onThemeChange
            )
        }

        // NOTIFICATIONS
        SettingsGroup(
            title = "Notifications",
            subtitle = "Stay informed about what matters",
            icon = Icons.Default.Notifications
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Enable notifications",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Receive reminders and important updates",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = settings.notifications,
                    enabled = !isSaving,
                    onCheckedChange = onNotificationsChange
                )
            }
        }

        // REGIONAL PREFERENCES
        SettingsGroup(
            title = "Regional preferences",
            subtitle = "Set your local formats",
            icon = Icons.Default.Language
        ) {
            SettingsDropdownRow(
                title = "Time zone",
                description = "Used for reminders and calendar events",
                value = settings.timezone,
                options = listOf(
                    "Asia/Kolkata",
                    "Asia/Dubai",
                    "Asia/Singapore",
                    "Europe/London",
                    "Europe/Paris",
                    "America/New_York",
                    "America/Los_Angeles",
                    "UTC"
                ),
                enabled = !isSaving,
                onSelect = onTimezoneChange
            )

            SettingsDivider()

            SettingsDropdownRow(
                title = "Currency",
                description = "Used in expense tracking",
                value = settings.currency,
                options = listOf(
                    "INR",
                    "USD",
                    "EUR",
                    "GBP",
                    "AED",
                    "SGD"
                ),
                enabled = !isSaving,
                onSelect = onCurrencyChange
            )

            SettingsDivider()

            SettingsDropdownRow(
                title = "Date format",
                description = "Choose how dates appear",
                value = settings.dateFormat,
                options = listOf(
                    "dd-MM-yyyy",
                    "dd/MM/yyyy",
                    "MM/dd/yyyy",
                    "yyyy-MM-dd"
                ),
                enabled = !isSaving,
                onSelect = onDateFormatChange
            )
        }

        // Small footer note
        Text(
            text = "Your preferences are synced with your MyLife account.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = 4.dp,
                top = 2.dp
            )
        )
    }
}

// ---------------------------------------------------------
// SETTINGS GROUP CARD
// ---------------------------------------------------------

@Composable
private fun SettingsGroup(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(17.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(21.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            content()
        }
    }
}

// ---------------------------------------------------------
// DROPDOWN ROW
// ---------------------------------------------------------

@Composable
private fun SettingsDropdownRow(
    title: String,
    description: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    displayValue: (String) -> String = { it },
    onSelect: (String) -> Unit
) {
    var expanded by rememberSaveable(title) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        enabled = enabled,
                        onClick = { expanded = true }
                    ),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 15.dp,
                            vertical = 13.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayValue(value),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Select $title",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(
                    MaterialTheme.colorScheme.surface
                )
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = displayValue(option),
                                fontWeight = if (option == value) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                        },
                        trailingIcon = {
                            if (option == value) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------
// DIVIDER
// ---------------------------------------------------------

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 15.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.65f
        )
    )
}

// ---------------------------------------------------------
// INLINE FEEDBACK
// ---------------------------------------------------------

@Composable
private fun SettingsFeedback(
    message: String,
    isError: Boolean
) {
    val containerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val contentColor = if (isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) {
                    Icons.Default.Warning
                } else {
                    Icons.Default.CheckCircle
                },
                contentDescription = null,
                tint = contentColor
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}

// ---------------------------------------------------------
// LOADING SKELETON
// ---------------------------------------------------------

@Composable
private fun SettingsLoadingContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SettingsSkeletonBlock(
            height = 32.dp,
            widthFraction = 0.62f
        )

        SettingsSkeletonBlock(
            height = 16.dp,
            widthFraction = 0.9f
        )

        repeat(3) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsSkeletonBlock(
                            height = 42.dp,
                            widthFraction = 0.12f
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            SettingsSkeletonBlock(
                                height = 15.dp,
                                widthFraction = 0.55f
                            )

                            SettingsSkeletonBlock(
                                height = 11.dp,
                                widthFraction = 0.75f
                            )
                        }
                    }

                    SettingsSkeletonBlock(
                        height = 48.dp,
                        widthFraction = 1f
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSkeletonBlock(
    height: androidx.compose.ui.unit.Dp,
    widthFraction: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.75f
                )
            )
    )
}

// ---------------------------------------------------------
// FULL PAGE ERROR
// ---------------------------------------------------------

@Composable
private fun SettingsMainError(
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
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier
                    .padding(20.dp)
                    .size(34.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Couldn't load settings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text("Try again")
        }
    }
}

// ---------------------------------------------------------
// STICKY FOOTER
// ---------------------------------------------------------

@Composable
private fun SettingsFooter(
    isSaving: Boolean,
    hasChanges: Boolean,
    onSave: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 13.dp,
                    bottom = WindowInsets.navigationBars
                        .asPaddingValues()
                        .calculateBottomPadding() + 12.dp
                )
        ) {
            Button(
                onClick = onSave,
                enabled = !isSaving && hasChanges,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(21.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(Modifier.width(10.dp))

                    Text("Saving your preferences...")
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = if (hasChanges) {
                            "Save changes"
                        } else {
                            "All changes saved"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isSaving) {
                Spacer(Modifier.height(9.dp))

                Text(
                    text = "Please wait while we update your account.",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
