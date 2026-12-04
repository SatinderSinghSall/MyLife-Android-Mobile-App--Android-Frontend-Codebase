package com.mylife.app.feature.settings.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.settings.data.SettingsRepository
import com.mylife.app.feature.settings.data.model.UpdateSettingsRequest
import com.mylife.app.feature.settings.presentation.state.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private var isLoadRequestRunning = false

    init {
        loadSettings()
    }

    // -----------------------------------------
    // LOAD SETTINGS
    // -----------------------------------------

    fun loadSettings() {
        if (isLoadRequestRunning) return

        isLoadRequestRunning = true

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                repository.getMySettings()
                    .onSuccess { settings ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            settings = settings,
                            error = null
                        )
                    }
                    .onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message
                                ?: "Unable to load your settings."
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message
                        ?: "Something went wrong while loading settings."
                )
            } finally {
                isLoadRequestRunning = false
            }
        }
    }

    // -----------------------------------------
    // UPDATE SETTINGS
    // -----------------------------------------

    fun updateSettings(request: UpdateSettingsRequest) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                saveError = null,
                saveSuccess = false
            )

            try {
                repository.updateMySettings(request)
                    .onSuccess { updatedSettings ->
                        _uiState.value = _uiState.value.copy(
                            settings = updatedSettings,
                            isSaving = false,
                            saveError = null,
                            saveSuccess = true
                        )
                    }
                    .onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            saveError = exception.message
                                ?: "Unable to save your settings.",
                            saveSuccess = false
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saveError = exception.message
                        ?: "Something went wrong while saving settings.",
                    saveSuccess = false
                )
            }
        }
    }

    // -----------------------------------------
    // CLEAR SAVE RESULT
    // -----------------------------------------

    fun clearSaveResult() {
        _uiState.value = _uiState.value.copy(
            saveError = null,
            saveSuccess = false
        )
    }

    // -----------------------------------------
    // CLEAR ERROR
    // -----------------------------------------

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            error = null,
            saveError = null
        )
    }
}
