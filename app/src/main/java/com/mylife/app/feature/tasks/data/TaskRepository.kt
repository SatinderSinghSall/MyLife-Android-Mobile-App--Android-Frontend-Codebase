package com.mylife.app.feature.tasks.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.tasks.data.model.TaskCreateRequest
import com.mylife.app.feature.tasks.data.model.TaskDto
import com.mylife.app.feature.tasks.data.model.TaskListResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonObject
import retrofit2.Response

@Singleton
class TaskRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getTasks(
        page: Int = 1,
        limit: Int = 20,
        status: String? = null,
        priority: String? = null,
        search: String? = null
    ): TaskListResponse {
        val response = apiService.getTasks(
            page = page,
            limit = limit,
            status = status,
            priority = priority,
            search = search
        )

        if (!response.isSuccessful) {
            throw Exception("Unable to load tasks (${response.code()})")
        }

        return response.body()
            ?: throw Exception("Task response was empty.")
    }

    suspend fun getTask(id: String): TaskDto {
        val response = apiService.getTask(id)
        if (!response.isSuccessful) {
            throw Exception("Unable to load task (${response.code()})")
        }
        return response.body()?.data
            ?: throw Exception("Task response was empty.")
    }

    suspend fun createTask(request: TaskCreateRequest): TaskDto {
        val response = apiService.createTask(request)
        if (!response.isSuccessful) {
            throw Exception("Unable to create task (${response.code()})")
        }
        return response.body()?.data
            ?: throw Exception("Created task response was empty.")
    }

    suspend fun updateTask(id: String, changes: JsonObject): TaskDto {
        require(changes.isNotEmpty()) { "No task changes provided." }

        val response = apiService.updateTask(id, changes)
        if (!response.isSuccessful) {
            throw Exception("Unable to update task (${response.code()})")
        }
        return response.body()?.data
            ?: throw Exception("Updated task response was empty.")
    }

    suspend fun deleteTask(id: String) {
        val response = apiService.deleteTask(id)
        if (!response.isSuccessful) {
            throw Exception("Unable to delete task (${response.code()})")
        }
    }
}
