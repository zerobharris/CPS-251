package com.example.finalproject.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finalproject.screens.HomeScreen
import com.example.finalproject.screens.TransactionListScreen
import com.example.finalproject.screens.AddEditTransactionScreen
import com.example.finalproject.screens.CategoryManagementScreen
import com.example.finalproject.viewmodel.FinanceViewModel

object Screen {
    const val HOME = "home"
    const val TRANSACTION_LIST = "transaction_list"
    const val ADD_TRANSACTION = "add_transaction"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}"
    const val CATEGORY_MANAGEMENT = "category_management"
}

@Composable
fun FinanceNavigation(viewModel: FinanceViewModel) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.HOME
    ) {

        composable(Screen.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onAddTransaction = {
                    navController.navigate(Screen.ADD_TRANSACTION)
                },
                onViewTransactions = {
                    navController.navigate(Screen.TRANSACTION_LIST)
                },
                onManageCategories = {
                    navController.navigate(Screen.CATEGORY_MANAGEMENT)
                }
            )
        }

        composable(Screen.TRANSACTION_LIST) {
            TransactionListScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onEditTransaction = { transactionId ->
                    navController.navigate("edit_transaction/$transactionId")
                }
            )
        }

        composable(Screen.ADD_TRANSACTION) {
            AddEditTransactionScreen(
                viewModel = viewModel,
                onSave = {
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.EDIT_TRANSACTION,
            arguments = listOf(
                navArgument("transactionId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val transactionId =
                backStackEntry.arguments?.getLong("transactionId")

            AddEditTransactionScreen(
                viewModel = viewModel,
                transactionId = transactionId,
                onSave = {
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CATEGORY_MANAGEMENT) {
            CategoryManagementScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}