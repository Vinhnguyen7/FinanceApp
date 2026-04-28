package com.example.financeapp.presentation.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.financeapp.R
import com.example.financeapp.databinding.FragmentDashboardBinding
import com.example.financeapp.domain.model.TransactionType
import com.example.financeapp.presentation.adapter.TransactionAdapter
import com.example.financeapp.presentation.viewmodel.TransactionViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class DashboardFragment : Fragment() {

    // ViewBinding: nullable vì Fragment lifecycle phức tạp (onDestroyView)
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    // activityViewModels: share ViewModel giữa các Fragment trong cùng Activity
    private val viewModel: TransactionViewModel by activityViewModels()
    private lateinit var adapter: TransactionAdapter
    private val currencyFormat = NumberFormat.getNumberInstance(Locale("vi", "VN"))

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFab()
        observeUiState()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            onItemClick = { transaction ->
                // Navigate đến Transaction Detail (có thể mở rộng)
            },
            onDeleteClick = { transaction ->
                viewModel.deleteTransaction(transaction)
                Snackbar.make(binding.root, "Đã xóa giao dịch", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@DashboardFragment.adapter
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_addTransaction)
        }
    }

    private fun observeUiState() {
        /**
         * lifecycleScope.launch + collectLatest:
         * - Chỉ collect khi Fragment ở trạng thái STARTED (tránh update khi ở background)
         * - collectLatest: cancel collect cũ khi có giá trị mới (tránh backpressure)
         */
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                // Update summary cards
                binding.tvBalance.text = "${currencyFormat.format(state.summary.balance)} ₫"
                binding.tvIncome.text = "+${currencyFormat.format(state.summary.totalIncome)} ₫"
                binding.tvExpense.text = "-${currencyFormat.format(state.summary.totalExpense)} ₫"

                // Update RecyclerView (DiffUtil tự tính diff)
                adapter.submitList(state.transactions)

                // Loading indicator
                binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                // Hiện lỗi qua Snackbar
                state.errorMessage?.let { error ->
                    Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                    viewModel.clearError()
                }
            }
        }
    }

    // QUAN TRỌNG: set _binding = null khi View bị destroy
    // Fragment có thể tồn tại sau khi View bị destroy → tránh memory leak
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
