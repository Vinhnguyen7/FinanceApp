package com.example.financeapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.model.CategoryExpense
import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import com.example.financeapp.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State: đóng gói toàn bộ trạng thái màn hình vào 1 data class
 * Fragment chỉ cần observe 1 StateFlow thay vì nhiều LiveData riêng lẻ
 */
data class TransactionUiState(
    val transactions: List<Transaction> = emptyList(),
    val summary: FinanceSummary = FinanceSummary(0.0, 0.0, 0.0),
    val categoryExpenses: List<CategoryExpense> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TransactionViewModel(
    private val getAllTransactions: GetAllTransactionsUseCase,
    private val addTransaction: AddTransactionUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val getSummary: GetSummaryUseCase,
    private val getCategoryExpense: GetCategoryExpenseUseCase
) : ViewModel() {

    /**
     * MutableStateFlow: private, chỉ ViewModel được sửa
     * StateFlow (public): Fragment chỉ được đọc
     * Backing property pattern → encapsulation
     */
    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    init {
        // Khởi động collect ngay khi ViewModel được tạo
        collectTransactions()
        collectSummary()
        collectCategoryExpenses()
    }

    private fun collectTransactions() {
        viewModelScope.launch {
            getAllTransactions()
                .catch { e ->
                    // catch: xử lý lỗi trong Flow mà không crash app
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { transactions ->
                    // update: thread-safe, chỉ thay đổi field cần thiết
                    _uiState.update { it.copy(transactions = transactions) }
                }
        }
    }

    private fun collectSummary() {
        viewModelScope.launch {
            getSummary()
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { summary ->
                    _uiState.update { it.copy(summary = summary) }
                }
        }
    }

    private fun collectCategoryExpenses() {
        viewModelScope.launch {
            getCategoryExpense()
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { categories ->
                    _uiState.update { it.copy(categoryExpenses = categories) }
                }
        }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        category: String,
        type: TransactionType,
        note: String = ""
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val transaction = Transaction(
                title = title,
                amount = amount,
                category = category,
                type = type,
                date = System.currentTimeMillis(),
                note = note
            )
            val result = addTransaction(transaction)
            result.onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message) }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransaction.invoke(transaction)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
