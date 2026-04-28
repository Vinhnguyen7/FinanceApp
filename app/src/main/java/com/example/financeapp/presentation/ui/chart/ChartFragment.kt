package com.example.financeapp.presentation.ui.chart

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.financeapp.databinding.FragmentChartBinding
import com.example.financeapp.presentation.viewmodel.TransactionViewModel
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChartFragment : Fragment() {

    private var _binding: FragmentChartBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TransactionViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPieChart()
        observeData()
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            description.isEnabled = false      // Tắt description label
            isDrawHoleEnabled = true           // Vẽ hole ở giữa (donut style)
            holeRadius = 40f
            setHoleColor(Color.TRANSPARENT)
            legend.isEnabled = true
            setEntryLabelTextSize(12f)
            animateY(1000)                     // Animation 1 giây khi load
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                updatePieChart(state)
                updateBarChart(state)
            }
        }
    }

    private fun updatePieChart(state: com.example.financeapp.presentation.viewmodel.TransactionUiState) {
        if (state.categoryExpenses.isEmpty()) return

        // Tạo PieEntry cho từng danh mục
        val entries = state.categoryExpenses.map { category ->
            PieEntry(category.total.toFloat(), category.category)
        }

        val dataSet = PieDataSet(entries, "Chi tiêu theo danh mục").apply {
            // ColorTemplate.MATERIAL_COLORS: bộ màu Material Design sẵn có
            colors = ColorTemplate.MATERIAL_COLORS.toList()
            valueTextSize = 11f
            valueTextColor = Color.WHITE
        }

        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate() // Trigger redraw
    }

    private fun updateBarChart(state: com.example.financeapp.presentation.viewmodel.TransactionUiState) {
        // BarChart: Income vs Expense
        val incomeEntry = BarEntry(0f, state.summary.totalIncome.toFloat())
        val expenseEntry = BarEntry(1f, state.summary.totalExpense.toFloat())

        val incomeSet = BarDataSet(listOf(incomeEntry), "Thu nhập").apply {
            color = Color.parseColor("#4CAF50") // Green
        }
        val expenseSet = BarDataSet(listOf(expenseEntry), "Chi tiêu").apply {
            color = Color.parseColor("#F44336") // Red
        }

        binding.barChart.apply {
            data = BarData(incomeSet, expenseSet)
            description.isEnabled = false
            animateY(800)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
