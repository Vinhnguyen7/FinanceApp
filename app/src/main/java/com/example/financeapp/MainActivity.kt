package com.example.financeapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.financeapp.data.local.database.AppDatabase
import com.example.financeapp.data.repository.TransactionRepositoryImpl
import com.example.financeapp.databinding.ActivityMainBinding
import com.example.financeapp.domain.usecase.*
import com.example.financeapp.presentation.viewmodel.TransactionViewModel
import com.example.financeapp.presentation.viewmodel.TransactionViewModelFactory

/**
 * MainActivity: Activity duy nhất (Single Activity Architecture)
 * Navigation Component quản lý toàn bộ Fragment navigation
 * ViewModel được tạo ở đây để share giữa các Fragment
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Manual DI (Dependency Injection): tạo và inject các dependency theo thứ tự
        // Data layer
        val database = AppDatabase.getInstance(applicationContext)
        val dao = database.transactionDao()
        val repository = TransactionRepositoryImpl(dao)

        // Domain layer (Use Cases)
        val getAllTransactions = GetAllTransactionsUseCase(repository)
        val addTransaction = AddTransactionUseCase(repository)
        val deleteTransaction = DeleteTransactionUseCase(repository)
        val getSummary = GetSummaryUseCase(repository)
        val getCategoryExpense = GetCategoryExpenseUseCase(repository)

        // Presentation layer (ViewModel)
        val factory = TransactionViewModelFactory(
            getAllTransactions, addTransaction, deleteTransaction, getSummary, getCategoryExpense
        )
        // ViewModelProvider: đảm bảo ViewModel survive configuration change (xoay màn hình)
        ViewModelProvider(this, factory)[TransactionViewModel::class.java]

        // Navigation setup
        val navController = findNavController(R.id.nav_host_fragment)
        binding.bottomNavigation.setupWithNavController(navController)
    }
}
