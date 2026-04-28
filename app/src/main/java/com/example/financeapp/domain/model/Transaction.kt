package com.example.financeapp.domain.model

/**
 * Domain Model: object thuần Kotlin, không phụ thuộc Room hay Android
 * Đây là "ngôn ngữ" của Domain layer — business logic chỉ biết class này
 * Tách biệt với TransactionEntity (Data layer) để dễ thay đổi DB mà không ảnh hưởng logic
 */
data class Transaction(
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val type: TransactionType,
    val date: Long,
    val note: String = ""
)

enum class TransactionType {
    INCOME, EXPENSE
}

data class CategoryExpense(
    val category: String,
    val total: Double,
    val percentage: Float = 0f
)
