package com.mylife.app.feature.finance

import com.mylife.app.feature.finance.data.model.CategoryBreakdownDto
import com.mylife.app.feature.finance.data.model.FinanceSummaryDto
import com.mylife.app.feature.finance.data.model.FinanceTrendDto
import com.mylife.app.feature.finance.data.model.MonthlyReportDto

data class FinanceAnalyticsUiState(
    val summary: FinanceSummaryDto? = null,
    val monthlyReport: MonthlyReportDto? = null,
    val expenseBreakdown: CategoryBreakdownDto? = null,
    val incomeBreakdown: CategoryBreakdownDto? = null,
    val trend: FinanceTrendDto? = null,
    val selectedYear: Int = java.time.LocalDate.now().year,
    val selectedTrendType: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
