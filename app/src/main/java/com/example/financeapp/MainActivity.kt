package com.example.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private val repository: TransactionRepository by lazy {
        RoomTransactionRepository(
            TransactionDatabase.open(applicationContext).transactionDao(),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val transactions = repository
        setContent {
            FinanceAppTheme {
                TransactionScreen(
                    viewModel = viewModel(
                        factory = TransactionViewModel.factory(transactions),
                    ),
                )
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun FinanceAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}
