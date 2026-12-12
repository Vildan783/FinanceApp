package com.example.financeapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

internal class TransactionViewModel : ViewModel() {

    var uiState by mutableStateOf(MainUiState())
        private set

    fun onEvent(event: MainUiEvent) {
        uiState = reduce(uiState, event)
    }

    fun addTransaction() {
        onEvent(createTransactionEvent(uiState))
    }
}

private fun createTransactionEvent(state: MainUiState): MainUiEvent {
    val description = state.description.trim()
    val amount = state.amount.toIntOrNull()
    val nonPositive = amount != null && amount <= 0
    val invalidInput = state.amount.isEmpty() || description.isEmpty() || nonPositive
    return when {
        invalidInput -> MainUiEvent.InvalidTransaction

        amount == null -> MainUiEvent.AmountTooLarge

        else -> MainUiEvent.AddTransaction(
            Transaction(
                amount = amount,
                type = state.type,
                description = description,
            ),
        )
    }
}
