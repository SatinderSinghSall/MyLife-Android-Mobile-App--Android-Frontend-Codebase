package com.mylife.app.feature.profile.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileRequest(
    val name: String
)
