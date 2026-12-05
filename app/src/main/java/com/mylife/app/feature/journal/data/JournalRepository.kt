package com.mylife.app.feature.journal.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.journal.data.model.JournalCreateRequest
import com.mylife.app.feature.journal.data.model.JournalDto
import com.mylife.app.feature.journal.data.model.JournalListResponse
import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepository @Inject constructor(
    private val apiService: ApiService
) {

    // -----------------------------------------------------
    // GET JOURNAL ENTRIES
    // -----------------------------------------------------

    suspend fun getJournalEntries(
        page: Int = 1,
        limit: Int = 20,
        search: String? = null,
        mood: String? = null,
        from: String? = null,
        to: String? = null,
        sort: String = "-entryDate"
    ): Result<JournalListResponse> {
        return executeRequest(
            apiService.getJournalEntries(
                page = page,
                limit = limit,
                search = search,
                mood = mood,
                from = from,
                to = to,
                sort = sort
            )
        )
    }

    // -----------------------------------------------------
    // GET SINGLE JOURNAL ENTRY
    // -----------------------------------------------------

    suspend fun getJournalEntry(
        id: String
    ): Result<JournalDto> {
        return executeRequest(
            apiService.getJournalEntry(id)
        ) { response ->
            response.data
        }
    }

    // -----------------------------------------------------
    // CREATE JOURNAL ENTRY
    // -----------------------------------------------------

    suspend fun createJournalEntry(
        request: JournalCreateRequest
    ): Result<JournalDto> {
        return executeRequest(
            apiService.createJournalEntry(request)
        ) { response ->
            response.data
        }
    }

    // -----------------------------------------------------
    // UPDATE JOURNAL ENTRY
    // -----------------------------------------------------

    suspend fun updateJournalEntry(
        id: String,
        changes: JsonObject
    ): Result<JournalDto> {
        if (changes.isEmpty()) {
            return Result.failure(
                IllegalArgumentException("No changes provided.")
            )
        }

        return executeRequest(
            apiService.updateJournalEntry(id, changes)
        ) { response ->
            response.data
        }
    }

    // -----------------------------------------------------
    // DELETE JOURNAL ENTRY
    // -----------------------------------------------------

    suspend fun deleteJournalEntry(
        id: String
    ): Result<Unit> {
        return executeRequest(
            apiService.deleteJournalEntry(id)
        ) {
            Unit
        }
    }

    // -----------------------------------------------------
    // RESPONSE HANDLING
    // -----------------------------------------------------

    private fun <T, R> executeRequest(
        response: Response<T>,
        transform: (T) -> R
    ): Result<R> {
        return try {
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(
                        Exception("The server returned an empty response.")
                    )

                Result.success(transform(body))
            } else {
                Result.failure(
                    Exception(
                        response.errorBody()?.string()
                            ?.takeIf { it.isNotBlank() }
                            ?: "Request failed with code ${response.code()}."
                    )
                )
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    private suspend fun <T> executeRequest(
        responseCall: Response<T>
    ): Result<T> {
        return try {
            if (responseCall.isSuccessful) {
                val body = responseCall.body()
                    ?: return Result.failure(
                        Exception("The server returned an empty response.")
                    )

                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        responseCall.errorBody()?.string()
                            ?.takeIf { it.isNotBlank() }
                            ?: "Request failed with code ${responseCall.code()}."
                    )
                )
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}