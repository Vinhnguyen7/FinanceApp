package com.example.financeapp.domain.usecase

import com.example.financeapp.domain.model.CategoryExpense
import com.example.financeapp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetCategoryExpenseUseCase(private val repository: TransactionRepository) {
    /**
     * map: transform Flow<List<CategoryExpense>> để tính % cho PieChart
     */
    operator fun invoke(): Flow<List<CategoryExpense>> =
        repository.getExpenseByCategory().map { list ->
            val total = list.sumOf { it.total }
            list.map { item ->
                item.copy(
                    percentage = if (total > 0) (item.total / total * 100).toFloat() else 0f
                )
            }.sortedByDescending { it.total }
        }
}
