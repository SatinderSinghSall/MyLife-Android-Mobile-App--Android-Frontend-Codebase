package com.mylife.app.feature.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.profile.data.ProfileRepository
import com.mylife.app.feature.profile.presentation.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // Prevent simultaneous profile requests.
    private var isProfileRequestRunning = false

    init {
        loadProfile()
    }

    // ------------------------------------------------
    // LOAD PROFILE
    // ------------------------------------------------

    fun loadProfile() {
        // Prevent duplicate requests without blocking
        // the initial request.
        if (isProfileRequestRunning) return

        isProfileRequestRunning = true

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                repository.getMyProfile()
                    .onSuccess { profile ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            profile = profile,
                            error = null
                        )
                    }
                    .onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message
                                ?: "Unable to load your profile. Please try again."
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message
                        ?: "Something went wrong while loading your profile."
                )
            } finally {
                isProfileRequestRunning = false
            }
        }
    }

    // ------------------------------------------------
    // UPDATE PROFILE
    // ------------------------------------------------

    fun updateProfile(name: String) {
        val cleanName = name.trim()

        // Validate name.
        if (cleanName.length !in 2..60) {
            _uiState.value = _uiState.value.copy(
                saveError = "Name must be between 2 and 60 characters.",
                saveSuccess = false
            )
            return
        }

        // Prevent duplicate save requests.
        if (_uiState.value.isSaving) return

        // Avoid unnecessary API requests.
        if (cleanName == _uiState.value.profile?.name) {
            _uiState.value = _uiState.value.copy(
                saveError = null,
                saveSuccess = false
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                saveError = null,
                saveSuccess = false
            )

            try {
                repository.updateMyProfile(cleanName)
                    .onSuccess { updatedProfile ->
                        _uiState.value = _uiState.value.copy(
                            profile = updatedProfile,
                            isSaving = false,
                            saveError = null,
                            saveSuccess = true
                        )
                    }
                    .onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            saveError = exception.message
                                ?: "Unable to update your profile. Please try again.",
                            saveSuccess = false
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saveError = exception.message
                        ?: "Something went wrong while updating your profile.",
                    saveSuccess = false
                )
            }
        }
    }

    // ------------------------------------------------
    // CLEAR SAVE ERROR
    // ------------------------------------------------

    fun clearSaveError() {
        _uiState.value = _uiState.value.copy(
            saveError = null
        )
    }

    // ------------------------------------------------
    // CLEAR SAVE RESULT
    // ------------------------------------------------

    fun clearSaveResult() {
        _uiState.value = _uiState.value.copy(
            saveError = null,
            saveSuccess = false
        )
    }
}
