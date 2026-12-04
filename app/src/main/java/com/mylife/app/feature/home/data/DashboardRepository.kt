package com.mylife.app.feature.home.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.home.data.model.DashboardDto
import com.mylife.app.feature.home.data.model.ProfileDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getDashboard(): DashboardDto {
        val response = apiService.getDashboard()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to load dashboard (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Dashboard response was empty.")
    }

    suspend fun getProfile(): ProfileDto {
        val response = apiService.getMyProfile()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to load profile (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Profile response was empty.")
    }
}
