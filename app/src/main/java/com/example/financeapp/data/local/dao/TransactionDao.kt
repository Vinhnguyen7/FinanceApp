package com.example.financeapp.data.local.dao

import androidx.room.*
import com.example.financeapp.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

/**
 * @Dao: Data Access Object — nơi định nghĩa tất cả SQL query
 * Room tự generate code thực thi, ta chỉ cần khai báo interface
 * Flow<List<...>>: Room tự emit lại mỗi khi dữ liệu thay đổi (reactive!)
 */
@Dao
interface TransactionDao {

    // INSERT: conflict strategy = REPLACE nếu cùng id thì ghi đè
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    // Flow: Fragment collect → tự cập nhật UI mỗi khi DB thay đổi
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // Filter theo tháng: startDate và endDate là timestamp
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>

    // Tổng thu nhập
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'INCOME'")
    fun getTotalIncome(): Flow<Double>

    // Tổng chi tiêu
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'EXPENSE'")
    fun getTotalExpense(): Flow<Double>

    // Tổng theo danh mục (dùng cho PieChart)
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'EXPENSE' GROUP BY category")
    fun getExpenseByCategory(): Flow<List<CategorySum>>
}

// Data class nhỏ nhận kết quả GROUP BY query
data class CategorySum(
    val category: String,
    val total: Double
)
