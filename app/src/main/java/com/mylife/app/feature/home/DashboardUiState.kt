package com.mylife.app.feature.home

import com.mylife.app.feature.home.data.model.DashboardDto
import com.mylife.app.feature.home.data.model.ProfileDto

data class DashboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val dashboard: DashboardDto? = null,
    val profile: ProfileDto? = null,
    val error: String? = null
)
