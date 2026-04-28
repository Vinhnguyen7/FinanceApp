package com.example.financeapp.domain.usecase

import com.example.financeapp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class FinanceSummary(
    val totalIncome: Double,
    val totalExpense: Double,
    val balance: Double
)

class GetSummaryUseCase(private val repository: TransactionRepository) {
    /**
     * combine: kết hợp 2 Flow thành 1
     * Mỗi khi income hoặc expense thay đổi → emit FinanceSummary mới
     */
    operator fun invoke(): Flow<FinanceSummary> =
        combine(
            repository.getTotalIncome(),
            repository.getTotalExpense()
        ) { income, expense ->
            FinanceSummary(
                totalIncome = income,
                totalExpense = expense,
                balance = income - expense
            )
        }
}
