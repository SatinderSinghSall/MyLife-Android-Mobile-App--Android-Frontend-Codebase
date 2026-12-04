package com.mylife.app.feature.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.data.local.OnboardingDataStore
import com.mylife.app.data.local.auth.TokenDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StartupState {
    data object Loading : StartupState
    data object Onboarding : StartupState
    data object Landing : StartupState
    data object Authenticated : StartupState
}

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    private val onboardingDataStore: OnboardingDataStore
) : ViewModel() {

    private val _state =
        MutableStateFlow<StartupState>(StartupState.Loading)

    val state: StateFlow<StartupState> = _state.asStateFlow()

    fun checkStartup() {
        viewModelScope.launch {
            try {
                val onboardingCompleted =
                    onboardingDataStore.isCompleted.first()

                val tokens = tokenDataStore.getTokens()

                _state.value = when {
                    tokens != null -> StartupState.Authenticated
                    !onboardingCompleted -> StartupState.Onboarding
                    else -> StartupState.Landing
                }
            } catch (exception: Exception) {
                _state.value = StartupState.Landing
            }
        }
    }
}
