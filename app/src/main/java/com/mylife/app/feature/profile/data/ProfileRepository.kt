package com.mylife.app.feature.profile.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.home.data.model.ProfileDto
import com.mylife.app.feature.profile.data.model.UpdateProfileRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getMyProfile(): Result<ProfileDto> {
        return try {
            val response = apiService.getMyProfile()

            if (response.isSuccessful) {
                response.body()?.data?.let {
                    Result.success(it)
                } ?: Result.failure(
                    Exception("Profile response was empty.")
                )
            } else {
                Result.failure(
                    Exception("Unable to load profile (${response.code()}).")
                )
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateMyProfile(
        name: String
    ): Result<ProfileDto> {
        return try {
            val response = apiService.updateMyProfile(
                UpdateProfileRequest(name = name.trim())
            )

            if (response.isSuccessful) {
                response.body()?.data?.let {
                    Result.success(it)
                } ?: Result.failure(
                    Exception("Updated profile response was empty.")
                )
            } else {
                Result.failure(
                    Exception(
                        "Unable to update profile (${response.code()})."
                    )
                )
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
