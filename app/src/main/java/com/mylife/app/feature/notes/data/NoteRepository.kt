package com.mylife.app.feature.notes.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.notes.data.model.NoteCreateRequest
import com.mylife.app.feature.notes.data.model.NoteDto
import com.mylife.app.feature.notes.data.model.NoteListResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonObject

@Singleton
class NoteRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getNotes(
        page: Int = 1,
        limit: Int = 20,
        search: String? = null,
        isPinned: String? = null,
        isArchived: String? = null,
        sort: String = "-updatedAt"
    ): NoteListResponse {
        val response = apiService.getNotes(
            page = page,
            limit = limit,
            search = search,
            isPinned = isPinned,
            isArchived = isArchived,
            sort = sort
        )

        if (!response.isSuccessful) {
            throw Exception("Unable to load notes (${response.code()})")
        }

        return response.body()
            ?: throw Exception("Notes response was empty.")
    }

    suspend fun getNote(id: String): NoteDto {
        val response = apiService.getNote(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to load note (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Note response was empty.")
    }

    suspend fun createNote(request: NoteCreateRequest): NoteDto {
        val response = apiService.createNote(request)

        if (!response.isSuccessful) {
            throw Exception("Unable to create note (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Created note response was empty.")
    }

    suspend fun updateNote(
        id: String,
        changes: JsonObject
    ): NoteDto {
        require(changes.isNotEmpty()) {
            "No note changes provided."
        }

        val response = apiService.updateNote(id, changes)

        if (!response.isSuccessful) {
            throw Exception("Unable to update note (${response.code()})")
        }

        return response.body()?.data
            ?: throw Exception("Updated note response was empty.")
    }

    suspend fun deleteNote(id: String) {
        val response = apiService.deleteNote(id)

        if (!response.isSuccessful) {
            throw Exception("Unable to delete note (${response.code()})")
        }
    }
}
