package com.mylife.app.feature.settings.presentation.state

import com.mylife.app.feature.settings.data.model.SettingsDto

data class SettingsUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,

    val settings: SettingsDto? = null,

    val error: String? = null,
    val saveError: String? = null,

    val saveSuccess: Boolean = false
)
