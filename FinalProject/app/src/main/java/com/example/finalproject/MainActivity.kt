package com.example.finalproject

import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.FinanceDatabase
import com.example.finalproject.data.FinanceRepository
import com.example.finalproject.navigation.FinanceNavigation
import com.example.finalproject.viewmodel.FinanceViewModel
import com.example.finalproject.ui.theme.FinalProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = FinanceDatabase.getDatabase(applicationContext)
        val repository = FinanceRepository(
            database.transactionDao(),
            database.categoryDao()
        )

        val factory = FinanceViewModelFactory(repository)

        setContent {
            FinalProjectTheme {
                val financeViewModel: FinanceViewModel = viewModel(
                    factory = factory
                )
                FinanceNavigation(financeViewModel)
            }
        }
    }
}

class FinanceViewModelFactory(
    private val repository: FinanceRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
