package com.mylife.app.feature.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mylife.app.feature.finance.data.FinanceRepository
import com.mylife.app.feature.finance.data.model.CategoryCreateRequest
import com.mylife.app.feature.finance.data.model.FinanceCategoryDto
import com.mylife.app.feature.finance.data.model.FinanceTransactionDto
import com.mylife.app.feature.finance.data.model.TransactionCreateRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.add

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val repository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    // -----------------------------------------
    // DASHBOARD
    // -----------------------------------------

    fun loadDashboard() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val summary = repository.getSummary()
                val categories = repository.getCategories().data
                val expenses = repository.getCategoryBreakdown("expense")
                val incomes = repository.getCategoryBreakdown("income")
                val transactions = repository.getTransactions(page = 1)

                _uiState.update {
                    it.copy(
                        summary = summary,
                        categories = categories,
                        expenseBreakdown = expenses,
                        incomeBreakdown = incomes,
                        transactions = transactions.data,
                        currentPage = transactions.pagination.page,
                        totalPages = transactions.pagination.totalPages,
                        totalTransactions = transactions.pagination.total,
                        isLoading = false,
                        error = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load finance."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // REFRESH
    // -----------------------------------------

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    error = null
                )
            }

            try {
                val summary = repository.getSummary()
                val categories = repository.getCategories().data
                val expenses = repository.getCategoryBreakdown("expense")
                val incomes = repository.getCategoryBreakdown("income")

                val state = _uiState.value

                val result = repository.getTransactions(
                    page = 1,
                    type = state.selectedType,
                    categoryId = state.selectedCategoryId,
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    }
                )

                _uiState.update {
                    it.copy(
                        summary = summary,
                        categories = categories,
                        expenseBreakdown = expenses,
                        incomeBreakdown = incomes,
                        transactions = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalTransactions = result.pagination.total,
                        isRefreshing = false
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        actionMessage = e.message
                            ?: "Unable to refresh finance."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // TRANSACTION LIST
    // -----------------------------------------

    fun loadTransactions() {
        val state = _uiState.value

        if (state.isLoading || state.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val result = repository.getTransactions(
                    page = 1,
                    type = state.selectedType,
                    categoryId = state.selectedCategoryId,
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    }
                )

                _uiState.update {
                    it.copy(
                        transactions = result.data,
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalTransactions = result.pagination.total,
                        isLoading = false,
                        error = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                            ?: "Unable to load transactions."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // TRANSACTION PAGINATION
    // -----------------------------------------

    fun loadMore() {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isRefreshing ||
            state.isLoadingMore ||
            !state.hasMorePages
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingMore = true)
            }

            try {
                val result = repository.getTransactions(
                    page = state.currentPage + 1,
                    type = state.selectedType,
                    categoryId = state.selectedCategoryId,
                    search = state.searchQuery.takeIf {
                        it.isNotBlank()
                    }
                )

                _uiState.update { current ->
                    current.copy(
                        transactions = (
                                current.transactions + result.data
                                ).distinctBy { it.id },
                        currentPage = result.pagination.page,
                        totalPages = result.pagination.totalPages,
                        totalTransactions = result.pagination.total,
                        isLoadingMore = false
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        actionMessage = e.message
                            ?: "Unable to load more transactions."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // TRANSACTION FILTERS
    // -----------------------------------------

    fun setTypeFilter(type: String?) {
        if (_uiState.value.selectedType == type) return

        _uiState.update {
            it.copy(
                selectedType = type,
                transactions = emptyList(),
                currentPage = 1,
                totalPages = 1
            )
        }

        loadTransactions()
    }

    fun setCategoryFilter(categoryId: String?) {
        if (_uiState.value.selectedCategoryId == categoryId) return

        _uiState.update {
            it.copy(
                selectedCategoryId = categoryId,
                transactions = emptyList(),
                currentPage = 1,
                totalPages = 1
            )
        }

        loadTransactions()
    }

    fun search(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun submitSearch() {
        _uiState.update {
            it.copy(
                transactions = emptyList(),
                currentPage = 1,
                totalPages = 1
            )
        }

        loadTransactions()
    }


    // -----------------------------------------
    // CREATE TRANSACTION
    // -----------------------------------------

    fun createTransaction(
        request: TransactionCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.amountPaise <= 0L) {
            _uiState.update {
                it.copy(
                    actionMessage = "Enter an amount greater than zero."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                repository.createTransaction(request)

                _uiState.update {
                    it.copy(isSaving = false)
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to save transaction."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // UPDATE TRANSACTION
    // -----------------------------------------

    fun updateTransaction(
        id: String,
        request: TransactionCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.amountPaise <= 0L) {
            _uiState.update {
                it.copy(
                    actionMessage = "Enter an amount greater than zero."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                val changes = buildJsonObject {
                    put("type", request.type)
                    put("title", request.title)
                    put("amountPaise", request.amountPaise)

                    if (request.categoryId == null) {
                        put("categoryId", JsonNull)
                    } else {
                        put("categoryId", request.categoryId)
                    }

                    put("date", request.date)
                    put("paymentMethod", request.paymentMethod)
                    put("note", request.note)

                    putJsonArray("tags") {
                        request.tags.forEach {
                            add(it)
                        }
                    }
                }

                repository.updateTransaction(id, changes)

                _uiState.update {
                    it.copy(isSaving = false)
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to update transaction."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // DELETE TRANSACTION
    // -----------------------------------------

    fun deleteTransaction(transaction: FinanceTransactionDto) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(transaction.id)

                _uiState.update {
                    it.copy(
                        transactions = it.transactions.filterNot {
                                item -> item.id == transaction.id
                        },
                        totalTransactions = (
                                it.totalTransactions - 1
                                ).coerceAtLeast(0),
                        actionMessage = "Transaction deleted."
                    )
                }

                refresh()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        actionMessage = e.message
                            ?: "Unable to delete transaction."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // CREATE CATEGORY
    // -----------------------------------------

    fun createCategory(
        request: CategoryCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.name.isBlank()) {
            _uiState.update {
                it.copy(
                    actionMessage = "Category name is required."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                repository.createCategory(request)

                _uiState.update {
                    it.copy(isSaving = false)
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to create category."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // UPDATE CATEGORY
    // -----------------------------------------

    fun updateCategory(
        id: String,
        request: CategoryCreateRequest,
        onSuccess: () -> Unit = {}
    ) {
        if (request.name.isBlank()) {
            _uiState.update {
                it.copy(
                    actionMessage = "Category name is required."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                repository.updateCategory(id, request)

                _uiState.update {
                    it.copy(isSaving = false)
                }

                refresh()
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to update category."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // DELETE CATEGORY
    // -----------------------------------------

    fun deleteCategory(category: FinanceCategoryDto) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionMessage = null
                )
            }

            try {
                repository.deleteCategory(category.id)

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = "Category deleted."
                    )
                }

                refresh()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionMessage = e.message
                            ?: "Unable to delete category."
                    )
                }
            }
        }
    }


    // -----------------------------------------
    // CLEAR MESSAGE
    // -----------------------------------------

    fun clearMessage() {
        _uiState.update {
            it.copy(actionMessage = null)
        }
    }
}
