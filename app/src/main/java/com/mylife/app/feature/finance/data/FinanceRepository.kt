package com.mylife.app.feature.finance.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.finance.data.model.CategoryBreakdownDto
import com.mylife.app.feature.finance.data.model.CategoryCreateRequest
import com.mylife.app.feature.finance.data.model.CategoryListResponse
import com.mylife.app.feature.finance.data.model.FinanceCategoryDto
import com.mylife.app.feature.finance.data.model.FinanceSummaryDto
import com.mylife.app.feature.finance.data.model.FinanceTransactionDto
import com.mylife.app.feature.finance.data.model.FinanceTrendDto
import com.mylife.app.feature.finance.data.model.MonthlyReportDto
import com.mylife.app.feature.finance.data.model.TransactionCreateRequest
import com.mylife.app.feature.finance.data.model.TransactionListResponse
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinanceRepository @Inject constructor(
    private val apiService: ApiService
) {

    // -----------------------------------------
    // TRANSACTIONS
    // -----------------------------------------

    suspend fun getTransactions(
        page: Int = 1,
        type: String? = null,
        categoryId: String? = null,
        search: String? = null
    ): TransactionListResponse {

        val response = apiService.getFinanceTransactions(
            page = page,
            type = type,
            categoryId = categoryId,
            search = search
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load transactions (${response.code()})"
            )
        }

        return response.body()
            ?: throw Exception("Transaction response was empty.")
    }

    suspend fun getTransaction(
        id: String
    ): FinanceTransactionDto {

        val response = apiService.getFinanceTransaction(id)

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load transaction (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Transaction response was empty.")
    }

    suspend fun createTransaction(
        request: TransactionCreateRequest
    ): FinanceTransactionDto {

        val response = apiService.createFinanceTransaction(request)

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to create transaction (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Created transaction response was empty.")
    }

    suspend fun updateTransaction(
        id: String,
        changes: JsonObject
    ): FinanceTransactionDto {

        require(changes.isNotEmpty()) {
            "No transaction changes provided."
        }

        val response = apiService.updateFinanceTransaction(
            id,
            changes
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to update transaction (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Updated transaction response was empty.")
    }

    suspend fun deleteTransaction(id: String) {

        val response = apiService.deleteFinanceTransaction(id)

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to delete transaction (${response.code()})"
            )
        }
    }


    // -----------------------------------------
    // CATEGORIES
    // -----------------------------------------

    suspend fun getCategories(
        type: String? = null
    ): CategoryListResponse {

        val response = apiService.getFinanceCategories(
            type = type
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load categories (${response.code()})"
            )
        }

        return response.body()
            ?: throw Exception("Category response was empty.")
    }

    suspend fun createCategory(
        request: CategoryCreateRequest
    ): FinanceCategoryDto {

        val response = apiService.createFinanceCategory(request)

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to create category (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Created category response was empty.")
    }

    suspend fun updateCategory(
        id: String,
        request: CategoryCreateRequest
    ): FinanceCategoryDto {

        val changes = buildJsonObject {
            put("name", request.name)
            put("type", request.type)
            put("icon", request.icon)
            put("color", request.color)
        }

        val response = apiService.updateFinanceCategory(
            id,
            changes
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to update category (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Updated category response was empty.")
    }

    suspend fun deleteCategory(id: String) {

        val response = apiService.deleteFinanceCategory(id)

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to delete category (${response.code()})"
            )
        }
    }


    // -----------------------------------------
    // FINANCIAL SUMMARY
    // -----------------------------------------

    suspend fun getSummary(): FinanceSummaryDto {

        val response = apiService.getFinanceSummary()

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load financial summary (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Financial summary response was empty.")
    }


    // -----------------------------------------
    // MONTHLY REPORT
    // -----------------------------------------

    suspend fun getMonthlyReport(
        year: Int
    ): MonthlyReportDto {

        val response = apiService.getMonthlyFinanceReport(year)

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load monthly report (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Monthly report response was empty.")
    }


    // -----------------------------------------
    // CATEGORY BREAKDOWN
    // -----------------------------------------

    suspend fun getCategoryBreakdown(
        type: String
    ): CategoryBreakdownDto {

        val response = apiService.getFinanceCategoryBreakdown(
            type = type
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load category breakdown (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Category breakdown response was empty.")
    }


    // -----------------------------------------
    // FINANCIAL TREND
    // -----------------------------------------

    suspend fun getTrend(
        from: String,
        to: String,
        type: String? = null
    ): FinanceTrendDto {

        val response = apiService.getFinanceTrend(
            from = from,
            to = to,
            type = type
        )

        if (!response.isSuccessful) {
            throw Exception(
                "Unable to load financial trend (${response.code()})"
            )
        }

        return response.body()?.data
            ?: throw Exception("Financial trend response was empty.")
    }
}
