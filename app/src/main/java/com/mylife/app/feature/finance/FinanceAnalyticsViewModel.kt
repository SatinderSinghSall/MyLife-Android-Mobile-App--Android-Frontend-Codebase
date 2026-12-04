package com.mylife.app.feature.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.finance.data.FinanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class FinanceAnalyticsViewModel @Inject constructor(
    private val repository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceAnalyticsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val year = _uiState.value.selectedYear
                val trendType = _uiState.value.selectedTrendType
                val today = LocalDate.now()
                val from = today.withDayOfMonth(1).toString()
                val to = today.toString()

                val result = coroutineScope {
                    val summary = async {
                        repository.getSummary()
                    }
                    val monthly = async {
                        repository.getMonthlyReport(year)
                    }
                    val expenses = async {
                        repository.getCategoryBreakdown("expense")
                    }
                    val incomes = async {
                        repository.getCategoryBreakdown("income")
                    }
                    val trend = async {
                        repository.getTrend(
                            from = from,
                            to = to,
                            type = trendType
                        )
                    }

                    AnalyticsResult(
                        summary = summary.await(),
                        monthlyReport = monthly.await(),
                        expenseBreakdown = expenses.await(),
                        incomeBreakdown = incomes.await(),
                        trend = trend.await()
                    )
                }

                _uiState.update {
                    it.copy(
                        summary = result.summary,
                        monthlyReport = result.monthlyReport,
                        expenseBreakdown = result.expenseBreakdown,
                        incomeBreakdown = result.incomeBreakdown,
                        trend = result.trend,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load financial analytics."
                    )
                }
            }
        }
    }

    fun refresh() {
        loadAnalytics()
    }

    fun selectYear(year: Int) {
        if (year == _uiState.value.selectedYear) return

        _uiState.update {
            it.copy(selectedYear = year)
        }
        loadAnalytics()
    }

    fun selectTrendType(type: String?) {
        if (type == _uiState.value.selectedTrendType) return

        _uiState.update {
            it.copy(selectedTrendType = type)
        }
        loadAnalytics()
    }

    private data class AnalyticsResult(
        val summary: com.mylife.app.feature.finance.data.model.FinanceSummaryDto,
        val monthlyReport: com.mylife.app.feature.finance.data.model.MonthlyReportDto,
        val expenseBreakdown: com.mylife.app.feature.finance.data.model.CategoryBreakdownDto,
        val incomeBreakdown: com.mylife.app.feature.finance.data.model.CategoryBreakdownDto,
        val trend: com.mylife.app.feature.finance.data.model.FinanceTrendDto
    )
}
