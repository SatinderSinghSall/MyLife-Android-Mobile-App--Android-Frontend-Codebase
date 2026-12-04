package com.mylife.app.feature.profile.presentation.state

import com.mylife.app.feature.home.data.model.ProfileDto

data class ProfileUiState(

    // Profile loading
    val isLoading: Boolean = true,

    // Profile data
    val profile: ProfileDto? = null,

    // Profile loading error
    val error: String? = null,

    // Profile update loading
    val isSaving: Boolean = false,

    // Profile update error
    val saveError: String? = null,

    // Successful profile update
    val saveSuccess: Boolean = false
)
