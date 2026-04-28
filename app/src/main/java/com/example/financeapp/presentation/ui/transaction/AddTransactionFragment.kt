package com.example.financeapp.presentation.ui.transaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.financeapp.databinding.FragmentAddTransactionBinding
import com.example.financeapp.domain.model.TransactionType
import com.example.financeapp.presentation.viewmodel.TransactionViewModel
import com.google.android.material.snackbar.Snackbar

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TransactionViewModel by activityViewModels()

    private val categories = listOf(
        "Ăn uống", "Đi lại", "Giải trí", "Mua sắm",
        "Y tế", "Giáo dục", "Tiện ích", "Lương", "Thưởng", "Khác"
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCategoryDropdown()
        setupButtons()
    }

    private fun setupCategoryDropdown() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            categories
        )
        binding.autoCompleteCategory.setAdapter(adapter)
    }

    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val amountStr = binding.etAmount.text.toString().trim()
            val category = binding.autoCompleteCategory.text.toString()
            val note = binding.etNote.text.toString().trim()
            val isIncome = binding.radioIncome.isChecked

            // Validate input
            if (title.isEmpty()) {
                binding.tilTitle.error = "Vui lòng nhập tên giao dịch"
                return@setOnClickListener
            }
            if (amountStr.isEmpty()) {
                binding.tilAmount.error = "Vui lòng nhập số tiền"
                return@setOnClickListener
            }
            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                binding.tilAmount.error = "Số tiền không hợp lệ"
                return@setOnClickListener
            }

            viewModel.addTransaction(
                title = title,
                amount = amount,
                category = category.ifEmpty { "Khác" },
                type = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE,
                note = note
            )

            Snackbar.make(binding.root, "Đã thêm giao dịch!", Snackbar.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
