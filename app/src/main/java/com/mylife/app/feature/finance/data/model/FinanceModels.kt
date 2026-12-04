package com.mylife.app.feature.finance.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FinanceTransactionDto(
    @SerialName("_id") val id: String,
    val type: String,
    val title: String = "",
    val amountPaise: Long,
    val currency: String = "INR",
    val categoryId: String? = null,
    val date: String,
    val paymentMethod: String = "other",
    val note: String = "",
    val tags: List<String> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class FinanceCategoryDto(
    @SerialName("_id") val id: String,
    val name: String,
    val type: String,
    val icon: String = "category",
    val color: String = "#6750A4",
    val isDefault: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class TransactionCreateRequest(
    val type: String,
    val title: String = "",
    val amountPaise: Long,
    val categoryId: String? = null,
    val date: String,
    val paymentMethod: String = "other",
    val note: String = "",
    val tags: List<String> = emptyList()
)

@Serializable
data class CategoryCreateRequest(
    val name: String,
    val type: String,
    val icon: String = "category",
    val color: String = "#6750A4"
)

@Serializable
data class FinancePaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 1,
    val hasNextPage: Boolean = false,
    val hasPreviousPage: Boolean = false
)

@Serializable
data class TransactionListResponse(
    val success: Boolean,
    val data: List<FinanceTransactionDto> = emptyList(),
    val pagination: FinancePaginationDto = FinancePaginationDto()
)

@Serializable
data class CategoryListResponse(
    val success: Boolean,
    val data: List<FinanceCategoryDto> = emptyList(),
    val pagination: FinancePaginationDto = FinancePaginationDto()
)

@Serializable
data class FinanceSummaryDto(
    val period: FinancePeriodDto? = null,
    val currency: String = "INR",
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val balance: Double = 0.0,
    val incomeCount: Int = 0,
    val expenseCount: Int = 0,
    val totalTransactions: Int = 0
)

@Serializable
data class FinancePeriodDto(
    val from: String? = null,
    val to: String? = null,
    val timezone: String = "Asia/Kolkata"
)

@Serializable
data class MonthlyReportDto(
    val year: Int,
    val currency: String = "INR",
    val months: List<MonthlyFinanceItemDto> = emptyList(),
    val totals: MonthlyFinanceTotalsDto? = null
)

@Serializable
data class MonthlyFinanceItemDto(
    val month: Int,
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val balance: Double = 0.0,
    val incomeCount: Int = 0,
    val expenseCount: Int = 0
)

@Serializable
data class MonthlyFinanceTotalsDto(
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val balance: Double = 0.0
)

@Serializable
data class CategoryBreakdownDto(
    val type: String,
    val currency: String = "INR",
    val total: Double = 0.0,
    val categories: List<CategoryBreakdownItemDto> = emptyList()
)

@Serializable
data class CategoryBreakdownItemDto(
    val categoryId: String? = null,
    val name: String,
    val icon: String = "category",
    val color: String = "#6750A4",
    val amount: Double = 0.0,
    val count: Int = 0,
    val percentage: Double = 0.0
)

@Serializable
data class FinanceTrendDto(
    val from: String,
    val to: String,
    val timezone: String = "Asia/Kolkata",
    val currency: String = "INR",
    val entries: List<FinanceTrendEntryDto> = emptyList()
)

@Serializable
data class FinanceTrendEntryDto(
    val date: String,
    val type: String,
    val amount: Double = 0.0
)
