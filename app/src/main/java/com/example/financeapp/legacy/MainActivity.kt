package com.example.financeapp.legacy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.example.financeapp.FinanceAppContent
import com.example.financeapp.TransactionDatabase
import com.example.financeapp.data.RoomTransactionRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = RoomTransactionRepository(
            TransactionDatabase.open(applicationContext).transactionDao(),
        )
        setContent {
            MaterialTheme {
                FinanceAppContent(repository = repository)
            }
        }
    }
}
