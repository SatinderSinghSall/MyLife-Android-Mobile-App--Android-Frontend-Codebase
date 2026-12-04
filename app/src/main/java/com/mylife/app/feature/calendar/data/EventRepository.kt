package com.mylife.app.feature.calendar.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.calendar.data.model.EventCreateRequest
import com.mylife.app.feature.calendar.data.model.EventDto
import com.mylife.app.feature.calendar.data.model.EventListResponse
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getEvents(
        page: Int = 1,
        limit: Int = 100,
        search: String? = null,
        allDay: Boolean? = null,
        repeat: String? = null,
        sort: String = "startAt",
        from: String? = null,
        to: String? = null
    ): EventListResponse {
        val response = apiService.getEvents(
            page = page,
            limit = limit,
            search = search,
            allDay = allDay,
            repeat = repeat,
            sort = sort,
            from = from,
            to = to
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to load events."
            )
        }

        return response.body()
            ?: throw Exception("Empty response received from server.")
    }

    suspend fun getEvent(id: String): EventDto {
        val response = apiService.getEvent(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to load event."
            )
        }

        return response.body()?.data
            ?: throw Exception("Event not found.")
    }

    suspend fun createEvent(
        request: EventCreateRequest
    ): EventDto {
        val response = apiService.createEvent(request)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to create event."
            )
        }

        return response.body()?.data
            ?: throw Exception("Unable to create event.")
    }

    suspend fun updateEvent(
        id: String,
        changes: JsonObject
    ): EventDto {
        val response = apiService.updateEvent(id, changes)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to update event."
            )
        }

        return response.body()?.data
            ?: throw Exception("Unable to update event.")
    }

    suspend fun deleteEvent(id: String): JsonElement {
        val response = apiService.deleteEvent(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Unable to delete event."
            )
        }

        return response.body()
            ?: throw Exception("Unable to delete event.")
    }
}