package com.mylife.app.feature.documents.data

import com.mylife.app.feature.documents.data.model.DocumentDto
import com.mylife.app.feature.documents.data.model.DocumentListResponse
import com.mylife.app.feature.documents.data.model.DocumentUpdateRequest
import com.mylife.app.core.network.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import javax.inject.Inject
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class DocumentPage(
    val documents: List<DocumentDto>,
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int
)

class DocumentRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getDocuments(
        page: Int = 1,
        limit: Int = 20,
        category: String? = null
    ): Result<DocumentPage> = safeApiCall {
        val response = apiService.getDocuments(
            page = page,
            limit = limit,
            category = category?.takeIf { it.isNotBlank() }
        )

        val data = response.body()
            ?: throw IllegalStateException("Empty documents response.")

        DocumentPage(
            documents = data.documents,
            page = data.pagination.page,
            limit = data.pagination.limit,
            total = data.pagination.total,
            totalPages = data.pagination.totalPages
        )
    }

    suspend fun getDocumentDetails(
        id: String
    ): Result<DocumentDto> = safeApiCall {
        val response = apiService.getDocumentDetails(id)

        response.body()?.data
            ?: throw IllegalStateException("Document details not found.")
    }

    suspend fun uploadDocument(
        file: MultipartBody.Part,
        category: String,
        description: String
    ): Result<DocumentDto> = safeApiCall {
        val categoryBody = category
            .ifBlank { "General" }
            .toRequestBody("text/plain".toMediaType())

        val descriptionBody = description
            .toRequestBody("text/plain".toMediaType())

        val response = apiService.uploadDocument(
            file = file,
            category = categoryBody,
            description = descriptionBody
        )

        response.body()?.data
            ?: throw IllegalStateException("Upload response was empty.")
    }

    suspend fun updateDocument(
        id: String,
        category: String,
        description: String
    ): Result<DocumentDto> = safeApiCall {
        val response = apiService.updateDocument(
            id = id,
            request = DocumentUpdateRequest(
                category = category,
                description = description
            )
        )

        response.body()?.data
            ?: throw IllegalStateException("Updated document response was empty.")
    }

    suspend fun deleteDocument(
        id: String
    ): Result<Unit> = safeApiCall {
        val response = apiService.deleteDocument(id)

        if (response.body()?.success != true) {
            throw IllegalStateException("Document deletion was not confirmed.")
        }

        Unit
    }

    suspend fun downloadDocument(
        id: String
    ): Result<ByteArray> = safeApiCall {
        val response = apiService.downloadDocument(id)

        response.body()?.bytes()
            ?: throw IllegalStateException("Downloaded file was empty.")
    }

    private suspend fun <T> safeApiCall(
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (exception: retrofit2.HttpException) {
            Result.failure(
                Exception(
                    parseErrorMessage(exception.response()?.errorBody()?.string())
                )
            )
        } catch (exception: Exception) {
            Result.failure(
                Exception(
                    exception.message ?: "Something went wrong. Please try again.",
                    exception
                )
            )
        }
    }

    private fun parseErrorMessage(errorBody: String?): String {
        if (errorBody.isNullOrBlank()) {
            return "Request failed. Please try again."
        }

        return try {
            val json = JSONObject(errorBody)

            json.optString("message")
                .takeIf { it.isNotBlank() }
                ?: "Request failed. Please try again."
        } catch (_: Exception) {
            "Request failed. Please try again."
        }
    }
}
