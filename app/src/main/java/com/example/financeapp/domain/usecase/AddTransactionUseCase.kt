package com.example.financeapp.domain.usecase

import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.repository.TransactionRepository

class AddTransactionUseCase(private val repository: TransactionRepository) {

    // Business logic: validate trước khi insert
    suspend operator fun invoke(transaction: Transaction): Result<Unit> {
        if (transaction.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Tên giao dịch không được để trống"))
        }
        if (transaction.amount <= 0) {
            return Result.failure(IllegalArgumentException("Số tiền phải lớn hơn 0"))
        }
        return try {
            repository.insertTransaction(transaction)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
