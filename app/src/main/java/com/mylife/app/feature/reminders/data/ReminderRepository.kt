package com.mylife.app.feature.reminders.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.reminders.data.model.ReminderCreateRequest
import com.mylife.app.feature.reminders.data.model.ReminderDto
import com.mylife.app.feature.reminders.data.model.ReminderListResponse
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getReminders(
        page: Int = 1,
        limit: Int = 20,
        status: String? = null,
        repeat: String? = null,
        search: String? = null,
        sort: String = "remindAt",
        from: String? = null,
        to: String? = null
    ): ReminderListResponse {

        val response = apiService.getReminders(
            page = page,
            limit = limit,
            status = status,
            repeat = repeat,
            search = search,
            sort = sort,
            from = from,
            to = to
        )

        if (!response.isSuccessful) {
            throw Exception("Unable to load reminders (${response.code()})")
        }

        return response.body()
            ?: throw Exception("Reminder response was empty.")
    }

    suspend fun getReminder(id: String): ReminderDto {
        val response = apiService.getReminder(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to load reminder (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Reminder response was empty.")
    }

    suspend fun createReminder(
        request: ReminderCreateRequest
    ): ReminderDto {
        val response = apiService.createReminder(request)

        if (!response.isSuccessful) {
            throw Exception("Unable to create reminder (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Created reminder response was empty.")
    }

    suspend fun updateReminder(
        id: String,
        changes: JsonObject
    ): ReminderDto {
        require(changes.isNotEmpty()) {
            "No reminder changes provided."
        }

        val response = apiService.updateReminder(id, changes)

        if (!response.isSuccessful) {
            throw Exception("Unable to update reminder (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Updated reminder response was empty.")
    }

    suspend fun deleteReminder(id: String) {
        val response = apiService.deleteReminder(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to delete reminder (${response.code()})")
        }
    }
}