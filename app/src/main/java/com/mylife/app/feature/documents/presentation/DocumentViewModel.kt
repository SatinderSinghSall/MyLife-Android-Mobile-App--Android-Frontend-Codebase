package com.mylife.app.feature.documents.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.documents.data.DocumentRepository
import com.mylife.app.feature.documents.data.model.DocumentDto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

@HiltViewModel
class DocumentViewModel @Inject constructor(
    private val repository: DocumentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentUiState())
    val uiState: StateFlow<DocumentUiState> = _uiState.asStateFlow()

    fun loadDocuments(
        refresh: Boolean = false,
        category: String? = _uiState.value.selectedCategory
    ) {
        val state = _uiState.value

        if (state.isLoading || state.isLoadingMore) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !refresh && it.documents.isEmpty(),
                    isRefreshing = refresh,
                    error = null,
                    selectedCategory = category
                )
            }

            repository.getDocuments(
                page = 1,
                limit = 20,
                category = category
            ).onSuccess { page ->
                _uiState.update {
                    it.copy(
                        documents = page.documents,
                        currentPage = page.page,
                        totalPages = page.totalPages,
                        totalDocuments = page.total,
                        hasMorePages = page.page < page.totalPages,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = error.message ?: "Unable to load documents."
                    )
                }
            }
        }
    }

    fun loadMoreDocuments() {
        val state = _uiState.value

        if (!state.hasMorePages ||
            state.isLoadingMore ||
            state.isLoading ||
            state.isRefreshing
        ) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            repository.getDocuments(
                page = state.currentPage + 1,
                limit = 20,
                category = state.selectedCategory
            ).onSuccess { page ->
                _uiState.update {
                    it.copy(
                        documents = it.documents + page.documents,
                        currentPage = page.page,
                        totalPages = page.totalPages,
                        totalDocuments = page.total,
                        hasMorePages = page.page < page.totalPages,
                        isLoadingMore = false
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        error = error.message ?: "Unable to load more documents."
                    )
                }
            }
        }
    }

    fun selectCategory(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadDocuments(refresh = true, category = category)
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun uploadDocument(
        file: MultipartBody.Part,
        category: String,
        description: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isUploading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isUploading = true, error = null)
            }

            repository.uploadDocument(
                file = file,
                category = category,
                description = description
            ).onSuccess { uploadedDocument ->
                _uiState.update {
                    it.copy(
                        documents = listOf(uploadedDocument) + it.documents,
                        totalDocuments = it.totalDocuments + 1,
                        isUploading = false,
                        error = null
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isUploading = false,
                        error = error.message ?: "Unable to upload document."
                    )
                }
            }
        }
    }

    fun updateDocument(
        id: String,
        category: String,
        description: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isUpdating) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdating = true, error = null)
            }

            repository.updateDocument(
                id = id,
                category = category,
                description = description
            ).onSuccess { updatedDocument ->
                _uiState.update { state ->
                    state.copy(
                        documents = state.documents.map {
                            if (it.id == id) updatedDocument else it
                        },
                        isUpdating = false,
                        error = null
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isUpdating = false,
                        error = error.message ?: "Unable to update document."
                    )
                }
            }
        }
    }

    fun deleteDocument(
        id: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isDeleting = true, error = null)
            }

            repository.deleteDocument(id)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            documents = state.documents.filterNot { it.id == id },
                            totalDocuments = (state.totalDocuments - 1)
                                .coerceAtLeast(0),
                            isDeleting = false,
                            error = null
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            error = error.message ?: "Unable to delete document."
                        )
                    }
                }
        }
    }

    fun downloadDocument(
        id: String,
        onSuccess: (ByteArray) -> Unit
    ) {
        if (_uiState.value.isDownloading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDownloading = true,
                    downloadError = null
                )
            }

            repository.downloadDocument(id)
                .onSuccess { bytes ->
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            downloadError = null
                        )
                    }
                    onSuccess(bytes)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            downloadError = error.message
                                ?: "Unable to download document."
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null, downloadError = null)
        }
    }

    fun retry() {
        loadDocuments(refresh = true)
    }
}
