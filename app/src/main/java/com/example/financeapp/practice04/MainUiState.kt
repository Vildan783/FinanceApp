package com.example.financeapp.practice04

private const val INITIAL_BALANCE = 25_000

internal data class MainUiState(
    val balance: Int = INITIAL_BALANCE,
    val transactionCount: Int = 0,
)

internal enum class TransactionType {
    INCOME,
    EXPENSE,
}

internal data class Transaction(
    val amount: Int,
    val type: TransactionType,
)

internal sealed interface MainUiEvent {
    data class AddTransaction(val transaction: Transaction) : MainUiEvent
}

internal fun reduce(state: MainUiState, event: MainUiEvent): MainUiState = when (event) {
    is MainUiEvent.AddTransaction -> {
        val transaction = event.transaction
        require(transaction.amount > 0)
        val change = when (transaction.type) {
            TransactionType.INCOME -> transaction.amount
            TransactionType.EXPENSE -> -transaction.amount
        }
        state.copy(
            balance = state.balance + change,
            transactionCount = state.transactionCount + 1,
        )
    }
}
