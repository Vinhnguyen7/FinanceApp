package com.example.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @Entity: Room sẽ tạo bảng "transactions" trong SQLite
 * Mỗi field là một cột trong bảng
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,          // autoGenerate: Room tự tăng id

    val title: String,         // Tên giao dịch
    val amount: Double,        // Số tiền (luôn dương)
    val category: String,      // Danh mục: "Food", "Transport"...
    val type: String,          // "INCOME" hoặc "EXPENSE"
    val date: Long,            // Timestamp milliseconds (dễ sort, filter)
    val note: String = ""      // Ghi chú tùy chọn
)
