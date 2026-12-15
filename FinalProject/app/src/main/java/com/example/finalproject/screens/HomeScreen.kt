package com.example.finalproject.screens

import android.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.Transaction
import com.example.finalproject.data.TransactionType
import com.example.finalproject.viewmodel.FinanceViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.exp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    onAddTransaction: () -> Unit,
    onViewTransactions: () -> Unit,
    onManageCategories: () -> Unit
) {
    val transactions by viewModel.transactions.collectAsState()
    val income by viewModel.totalIncome.collectAsState()
    val expenses by viewModel.totalExpenses.collectAsState()
    val balance by viewModel.balance.collectAsState()
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("My Finances")},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (balance > 0)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Current Balance",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currencyFormat.format(balance),
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (balance > 0)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Income")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currencyFormat.format(income),
                                color = androidx.compose.ui.graphics.Color(0xFF4CAF50),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Expenses")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currencyFormat.format(expenses),
                                color = androidx.compose.ui.graphics.Color(0xFFF44336),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onAddTransaction,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Transaction")
                }

                OutlinedButton(
                    onClick = onViewTransactions,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Transactions")
                }

                OutlinedButton(
                    onClick = onManageCategories,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Manage Categories")
                }
            }
            item {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Text("No transactions yet. Add one to get started.")
                }
            } else {
                items(transactions.take(5)) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        currencyFormat = currencyFormat
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    currencyFormat: NumberFormat
) {
    val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = dateFormat.format(Date(transaction.date)),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = (if (transaction.type == TransactionType.EXPENSE)
                    "-"
                else
                    "+") + currencyFormat.format(transaction.amount),
                color = if (transaction.type == TransactionType.EXPENSE)
                    androidx.compose.ui.graphics.Color(0xFFF44336)
                else
                    androidx.compose.ui.graphics.Color(0xFF4CAF50),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}