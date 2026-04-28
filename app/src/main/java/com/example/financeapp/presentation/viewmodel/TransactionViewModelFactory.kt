package com.example.financeapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.financeapp.domain.usecase.*

/**
 * ViewModelFactory: cần thiết khi ViewModel có constructor params
 * (Android mặc định chỉ tạo ViewModel với constructor rỗng)
 * Khi dùng DI (Hilt/Dagger), không cần Factory này nữa
 */
class TransactionViewModelFactory(
    private val getAllTransactions: GetAllTransactionsUseCase,
    private val addTransaction: AddTransactionUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val getSummary: GetSummaryUseCase,
    private val getCategoryExpense: GetCategoryExpenseUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            return TransactionViewModel(
                getAllTransactions,
                addTransaction,
                deleteTransaction,
                getSummary,
                getCategoryExpense
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
