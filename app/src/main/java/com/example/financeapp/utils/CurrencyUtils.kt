package com.example.financeapp.utils

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {
    private val format = NumberFormat.getNumberInstance(Locale("vi", "VN"))

    fun formatVND(amount: Double): String = "${format.format(amount)} ₫"

    fun formatWithSign(amount: Double, isIncome: Boolean): String {
        val sign = if (isIncome) "+" else "-"
        return "$sign${formatVND(amount)}"
    }
}
