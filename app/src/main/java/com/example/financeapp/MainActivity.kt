package com.example.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = RoomTransactionRepository(
            TransactionDatabase.open(applicationContext).transactionDao(),
        )
        setContent {
            MaterialTheme {
                TransactionScreen(
                    viewModel = viewModel(
                        factory = TransactionViewModel.factory(repository),
                    ),
                )
            }
        }
    }
}
