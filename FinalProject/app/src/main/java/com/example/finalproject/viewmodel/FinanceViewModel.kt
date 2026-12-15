package com.example.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FinanceViewModel (
    private val repository: FinanceRepository
) : ViewModel() {

    val transactions: StateFlow<List<Transaction>> =
        repository.getAllTransactions()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val categories: StateFlow<List<Category>> =
        repository.getAllCategories()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val totalIncome: StateFlow<Double> =
        transactions.map { list ->
            list.filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )
    val totalExpenses: StateFlow<Double> =
        transactions.map { list ->
            list.filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )
    val balance: StateFlow<Double> =
        combine(totalIncome, totalExpenses) { income, expenses ->
            income - expenses
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }
    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
    fun addCategory(category: Category) {
        viewModelScope.launch {
            repository.insertCategory(category)
        }
    }
    fun updateCategory(category: Category) {
        viewModelScope.launch {
            repository.updateCategory(category)
        }
    }
    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }
    fun getCategoriesByType(type: TransactionType): Flow<List<Category>> {
        return repository.getCategoriesByType(type)
    }
    suspend fun getTransactionById(id: Long): Transaction? {
        return repository.getTransactionById(id)
    }
    suspend fun getCategoryById(id: Long): Category? {
        return repository.getCategoryById(id)
    }
}