package com.mylife.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.home.data.DashboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: DashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            val hasData = _uiState.value.dashboard != null

            _uiState.value = _uiState.value.copy(
                isLoading = !hasData,
                isRefreshing = hasData,
                error = null
            )

            try {
                // Load dashboard and profile concurrently.
                val dashboardRequest = async {
                    repository.getDashboard()
                }

                val profileRequest = async {
                    repository.getProfile()
                }

                val dashboard = dashboardRequest.await()
                val profile = profileRequest.await()

                _uiState.value = DashboardUiState(
                    isLoading = false,
                    dashboard = dashboard,
                    profile = profile
                )
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = exception.message
                        ?: "Something went wrong. Please try again."
                )
            }
        }
    }

    fun refresh() {
        loadDashboard()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
