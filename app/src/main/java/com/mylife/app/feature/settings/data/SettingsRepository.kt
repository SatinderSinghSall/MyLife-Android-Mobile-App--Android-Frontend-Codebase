package com.mylife.app.feature.settings.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.settings.data.model.SettingsDto
import com.mylife.app.feature.settings.data.model.UpdateSettingsRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val apiService: ApiService
) {

    // -----------------------------------------
    // GET SETTINGS
    // -----------------------------------------

    suspend fun getMySettings(): Result<SettingsDto> {
        return try {
            val response = apiService.getMySettings()

            if (response.isSuccessful) {
                response.body()?.data?.let {
                    Result.success(it)
                } ?: Result.failure(
                    Exception("Settings response was empty.")
                )
            } else {
                Result.failure(
                    Exception(
                        "Unable to load settings (${response.code()})."
                    )
                )
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // -----------------------------------------
    // UPDATE SETTINGS
    // -----------------------------------------

    suspend fun updateMySettings(
        request: UpdateSettingsRequest
    ): Result<SettingsDto> {
        return try {
            val response = apiService.updateMySettings(request)

            if (response.isSuccessful) {
                response.body()?.data?.let {
                    Result.success(it)
                } ?: Result.failure(
                    Exception("Updated settings response was empty.")
                )
            } else {
                Result.failure(
                    Exception(
                        "Unable to update settings (${response.code()})."
                    )
                )
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
