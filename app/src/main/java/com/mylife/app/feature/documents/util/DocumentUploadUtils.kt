package com.mylife.app.feature.documents.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

data class SelectedDocument(
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long
)

object DocumentUploadUtils {

    private const val MAX_FILE_SIZE = 10L * 1024L * 1024L

    private val allowedMimeTypes = setOf(
        "application/pdf",
        "image/jpeg",
        "image/png",
        "image/webp",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )

    fun getSelectedDocument(
        context: Context,
        uri: Uri
    ): Result<SelectedDocument> {
        return try {
            val resolver = context.contentResolver

            var fileName = "document"
            var sizeBytes = -1L

            resolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

                    if (nameIndex >= 0) {
                        fileName = cursor.getString(nameIndex) ?: fileName
                    }

                    if (sizeIndex >= 0) {
                        sizeBytes = cursor.getLong(sizeIndex)
                    }
                }
            }

            val mimeType = resolver.getType(uri)
                ?: return Result.failure(
                    IllegalArgumentException("Unable to identify this file type.")
                )

            if (mimeType !in allowedMimeTypes) {
                return Result.failure(
                    IllegalArgumentException(
                        "Unsupported file type. Select a PDF, JPG, PNG, WEBP, DOCX or XLSX file."
                    )
                )
            }

            if (sizeBytes < 0) {
                sizeBytes = resolver.openAssetFileDescriptor(uri, "r")?.use {
                    it.length
                } ?: -1L
            }

            if (sizeBytes <= 0) {
                return Result.failure(
                    IllegalArgumentException("Unable to read the selected file.")
                )
            }

            if (sizeBytes > MAX_FILE_SIZE) {
                return Result.failure(
                    IllegalArgumentException("Maximum file size is 10 MB.")
                )
            }

            Result.success(
                SelectedDocument(
                    uri = uri,
                    fileName = fileName,
                    mimeType = mimeType,
                    sizeBytes = sizeBytes
                )
            )
        } catch (exception: Exception) {
            Result.failure(
                Exception(
                    exception.message ?: "Unable to access the selected file.",
                    exception
                )
            )
        }
    }

    fun createMultipartPart(
        context: Context,
        document: SelectedDocument
    ): Result<MultipartBody.Part> {
        return try {
            val bytes = context.contentResolver
                .openInputStream(document.uri)
                ?.use { it.readBytes() }
                ?: return Result.failure(
                    IllegalArgumentException("Unable to read the selected file.")
                )

            if (bytes.isEmpty()) {
                return Result.failure(
                    IllegalArgumentException("The selected file is empty.")
                )
            }

            if (bytes.size > MAX_FILE_SIZE) {
                return Result.failure(
                    IllegalArgumentException("Maximum file size is 10 MB.")
                )
            }

            val requestBody: RequestBody = bytes.toRequestBody(
                document.mimeType.toMediaTypeOrNull()
            )

            Result.success(
                MultipartBody.Part.createFormData(
                    name = "file",
                    filename = document.fileName,
                    body = requestBody
                )
            )
        } catch (exception: Exception) {
            Result.failure(
                Exception(
                    exception.message ?: "Unable to prepare the file for upload.",
                    exception
                )
            )
        }
    }
}
