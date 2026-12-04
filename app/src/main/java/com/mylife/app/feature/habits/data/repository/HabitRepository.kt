package com.mylife.app.feature.habits.data.repository

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.habits.data.model.HabitCreateRequest
import com.mylife.app.feature.habits.data.model.HabitLogCreateRequest
import com.mylife.app.feature.habits.data.model.HabitLogUpdateRequest
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject

class HabitRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getHabits(
        page: Int = 1,
        limit: Int = 20,
        frequency: String? = null,
        isArchived: String? = "false",
        search: String? = null,
        sort: String = "-createdAt"
    ) = apiService.getHabits(
        page = page,
        limit = limit,
        frequency = frequency,
        isArchived = isArchived,
        search = search,
        sort = sort
    )

    suspend fun getHabit(id: String) =
        apiService.getHabit(id)

    suspend fun createHabit(request: HabitCreateRequest) =
        apiService.createHabit(request)

    suspend fun updateHabit(
        id: String,
        changes: JsonObject
    ) = apiService.updateHabit(id, changes)

    suspend fun deleteHabit(id: String) =
        apiService.deleteHabit(id)

    suspend fun completeHabit(
        habitId: String,
        request: HabitLogCreateRequest
    ) = apiService.completeHabit(habitId, request)

    suspend fun getHabitLogs(
        habitId: String,
        page: Int = 1,
        limit: Int = 30,
        from: String? = null,
        to: String? = null
    ) = apiService.getHabitLogs(
        habitId = habitId,
        page = page,
        limit = limit,
        from = from,
        to = to
    )

    suspend fun updateHabitLog(
        habitId: String,
        logId: String,
        request: HabitLogUpdateRequest
    ) = apiService.updateHabitLog(
        habitId = habitId,
        logId = logId,
        request = request
    )

    suspend fun deleteHabitLog(
        habitId: String,
        logId: String
    ) = apiService.deleteHabitLog(habitId, logId)

    suspend fun getHabitStats(habitId: String) =
        apiService.getHabitStats(habitId)
}
