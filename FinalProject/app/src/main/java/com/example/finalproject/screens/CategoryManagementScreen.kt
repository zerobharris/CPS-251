package com.example.finalproject.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finalproject.data.Category
import com.example.finalproject.data.TransactionType
import com.example.finalproject.viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()

    var categoryName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var budgetLimit by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Categories") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = categoryName,
                onValueChange = { categoryName = it },
                label = { Text("Category Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Category Type", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedType == TransactionType.EXPENSE,
                    onClick = { selectedType = TransactionType.EXPENSE },
                    label = { Text("Expense") }
                )

                FilterChip(
                    selected = selectedType == TransactionType.INCOME,
                    onClick = { selectedType = TransactionType.INCOME },
                    label = { Text("Income") }
                )
            }

            OutlinedTextField(
                value = budgetLimit,
                onValueChange = { budgetLimit = it },
                label = { Text("Budget Limit (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val parsedBudget = if (budgetLimit.isBlank()) {
                        null
                    } else {
                        budgetLimit.toDoubleOrNull()
                    }

                    when {
                        categoryName.isBlank() ->
                            errorMessage = "Enter a category name."

                        budgetLimit.isNotBlank() && (parsedBudget == null || parsedBudget <= 0) ->
                            errorMessage = "Enter a valid budget amount."

                        categories.any {
                            it.name.equals(categoryName.trim(), ignoreCase = true) &&
                                    it.type == selectedType
                        } ->
                            errorMessage = "This category already exists."

                        else -> {
                            val category = Category(
                                name = categoryName.trim(),
                                type = selectedType,
                                budgetLimit = parsedBudget
                            )

                            viewModel.addCategory(category)

                            categoryName = ""
                            budgetLimit = ""
                            errorMessage = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Category")
            }

            HorizontalDivider()

            Text(
                text = "Your Categories",
                style = MaterialTheme.typography.titleLarge
            )

            if (categories.isEmpty()) {
                Text("No categories yet. Add one above.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = if (category.type == TransactionType.EXPENSE)
                                            "Expense"
                                        else
                                            "Income"
                                    )

                                    category.budgetLimit?.let {
                                        Text("Budget: $${"%.2f".format(it)}")
                                    }
                                }

                                TextButton(
                                    onClick = { categoryToDelete = category }
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete Category?") },
            text = {
                Text("Are you sure you want to delete ${category.name}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCategory(category)
                        categoryToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}