package com.mylife.app.feature.finance

import com.mylife.app.feature.finance.data.model.CategoryBreakdownDto
import com.mylife.app.feature.finance.data.model.FinanceCategoryDto
import com.mylife.app.feature.finance.data.model.FinanceSummaryDto
import com.mylife.app.feature.finance.data.model.FinanceTransactionDto

data class FinanceUiState(
    val transactions: List<FinanceTransactionDto> = emptyList(),
    val categories: List<FinanceCategoryDto> = emptyList(),

    val summary: FinanceSummaryDto? = null,
    val expenseBreakdown: CategoryBreakdownDto? = null,
    val incomeBreakdown: CategoryBreakdownDto? = null,

    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,

    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalTransactions: Int = 0,

    val selectedType: String? = null,
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",

    val error: String? = null,
    val actionMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages
}
