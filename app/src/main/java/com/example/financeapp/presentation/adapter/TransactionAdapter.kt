package com.example.financeapp.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.financeapp.databinding.ItemTransactionBinding
import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * ListAdapter + DiffUtil: tự động tính diff giữa list cũ và mới
 * Chỉ redraw item thực sự thay đổi → performance tốt hơn notifyDataSetChanged()
 * DiffUtil chạy trên background thread, không block UI
 */
class TransactionAdapter(
    private val onItemClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // ViewBinding: type-safe, không dùng findViewById, không NullPointerException
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val currencyFormat = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        fun bind(transaction: Transaction) {
            binding.apply {
                tvTitle.text = transaction.title
                tvCategory.text = transaction.category
                tvDate.text = dateFormat.format(Date(transaction.date))

                // Format số tiền: 1500000 → "1.500.000 ₫"
                val amountText = "${currencyFormat.format(transaction.amount)} ₫"
                tvAmount.text = if (transaction.type == TransactionType.INCOME) {
                    "+$amountText"
                } else {
                    "-$amountText"
                }

                // Màu xanh cho thu nhập, đỏ cho chi tiêu
                tvAmount.setTextColor(
                    itemView.context.getColor(
                        if (transaction.type == TransactionType.INCOME)
                            android.R.color.holo_green_dark
                        else
                            android.R.color.holo_red_dark
                    )
                )

                root.setOnClickListener { onItemClick(transaction) }
                btnDelete.setOnClickListener { onDeleteClick(transaction) }
            }
        }
    }

    // DiffCallback: so sánh items để ListAdapter biết cái nào thay đổi
    class DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        // areItemsTheSame: so sánh id (identity)
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) =
            oldItem.id == newItem.id

        // areContentsTheSame: so sánh toàn bộ nội dung (data class tự implement equals)
        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) =
            oldItem == newItem
    }
}
