package com.example.financeapp.domain.usecase

import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case: đại diện cho MỘT hành động nghiệp vụ cụ thể
 * Tại sao cần Use Case thay vì gọi thẳng Repository?
 * → Có thể thêm business logic (validate, transform, combine nhiều repo)
 * → Dễ test riêng lẻ, dễ tái sử dụng ở nhiều ViewModel
 * → ViewModel gọn hơn, không chứa logic
 *
 * invoke() operator: gọi useCase() thay vì useCase.execute() cho gọn
 */
class GetAllTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.getAllTransactions()
}
