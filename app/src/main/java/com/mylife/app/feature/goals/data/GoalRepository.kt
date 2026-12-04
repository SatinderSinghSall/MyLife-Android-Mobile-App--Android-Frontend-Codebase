package com.mylife.app.feature.goals.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.goals.data.model.GoalCreateRequest
import com.mylife.app.feature.goals.data.model.GoalDto
import com.mylife.app.feature.goals.data.model.GoalListResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonObject

@Singleton
class GoalRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getGoals(
        page: Int = 1,
        limit: Int = 20,
        status: String? = null,
        category: String? = null,
        search: String? = null,
        sort: String = "-createdAt",
        from: String? = null,
        to: String? = null
    ): GoalListResponse {

        val response = apiService.getGoals(
            page = page,
            limit = limit,
            status = status,
            category = category,
            search = search,
            sort = sort,
            from = from,
            to = to
        )

        if (!response.isSuccessful) {
            throw Exception("Unable to load goals (${response.code()})")
        }

        return response.body()
            ?: throw Exception("Goal response was empty.")
    }

    suspend fun getGoal(id: String): GoalDto {
        val response = apiService.getGoal(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to load goal (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Goal response was empty.")
    }

    suspend fun createGoal(request: GoalCreateRequest): GoalDto {
        val response = apiService.createGoal(request)

        if (!response.isSuccessful) {
            throw Exception("Unable to create goal (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Created goal response was empty.")
    }

    suspend fun updateGoal(
        id: String,
        changes: JsonObject
    ): GoalDto {
        require(changes.isNotEmpty()) {
            "No goal changes provided."
        }

        val response = apiService.updateGoal(
            id = id,
            changes = changes
        )

        if (!response.isSuccessful) {
            throw Exception("Unable to update goal (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Updated goal response was empty.")
    }

    suspend fun deleteGoal(id: String) {
        val response = apiService.deleteGoal(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to delete goal (${response.code()})")
        }
    }
}
