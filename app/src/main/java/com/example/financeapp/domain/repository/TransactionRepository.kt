package com.example.financeapp.domain.repository

import com.example.financeapp.domain.model.CategoryExpense
import com.example.financeapp.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Repository Interface ở Domain layer
 * Domain layer CHỈ biết interface này, không biết Room tồn tại
 * → Dependency Inversion Principle: high-level module không phụ thuộc low-level
 * → Dễ test: mock interface thay vì mock Room
 */
interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    fun getTotalIncome(): Flow<Double>
    fun getTotalExpense(): Flow<Double>
    fun getExpenseByCategory(): Flow<List<CategoryExpense>>
    suspend fun insertTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
}
