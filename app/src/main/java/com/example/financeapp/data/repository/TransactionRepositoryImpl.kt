package com.example.financeapp.data.repository

import com.example.financeapp.data.local.dao.TransactionDao
import com.example.financeapp.data.local.entity.TransactionEntity
import com.example.financeapp.domain.model.CategoryExpense
import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import com.example.financeapp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository Implementation: cầu nối giữa Domain và Data layer
 * Implements TransactionRepository interface (Domain) nhưng dùng Room (Data)
 *
 * Mapper functions: convert Entity ↔ Domain Model
 * Tại sao cần mapper? Room Entity có thể có cột riêng của DB (foreign key...),
 * còn Domain Model chỉ chứa data business cần.
 */
class TransactionRepositoryImpl(
    private val dao: TransactionDao
) : TransactionRepository {

    // Mapper: Entity → Domain Model
    private fun TransactionEntity.toDomain() = Transaction(
        id = id,
        title = title,
        amount = amount,
        category = category,
        type = TransactionType.valueOf(type), // String "INCOME" → enum
        date = date,
        note = note
    )

    // Mapper: Domain Model → Entity
    private fun Transaction.toEntity() = TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        category = category,
        type = type.name, // enum → String "INCOME"
        date = date,
        note = note
    )

    override fun getAllTransactions(): Flow<List<Transaction>> =
        dao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    override fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> =
        dao.getTransactionsByDateRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun getTotalIncome(): Flow<Double> = dao.getTotalIncome()

    override fun getTotalExpense(): Flow<Double> = dao.getTotalExpense()

    override fun getExpenseByCategory(): Flow<List<CategoryExpense>> =
        dao.getExpenseByCategory().map { list ->
            list.map { CategoryExpense(category = it.category, total = it.total) }
        }

    // suspend: Room yêu cầu chạy trên background thread (Coroutines)
    override suspend fun insertTransaction(transaction: Transaction) =
        dao.insert(transaction.toEntity())

    override suspend fun updateTransaction(transaction: Transaction) =
        dao.update(transaction.toEntity())

    override suspend fun deleteTransaction(transaction: Transaction) =
        dao.delete(transaction.toEntity())
}
