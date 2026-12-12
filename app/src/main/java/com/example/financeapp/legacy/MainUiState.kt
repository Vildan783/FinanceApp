package com.example.financeapp.legacy

private const val INITIAL_BALANCE = 25_000

internal data class MainUiState(
    val balance: Int = INITIAL_BALANCE,
    val count: Int = 0,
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
    is MainUiEvent.AddTransaction -> applyTransaction(state, event.transaction)
}

private fun applyTransaction(state: MainUiState, transaction: Transaction): MainUiState {
    require(transaction.amount > 0)
    val change = when (transaction.type) {
        TransactionType.INCOME -> transaction.amount.toLong()
        TransactionType.EXPENSE -> -transaction.amount.toLong()
    }
    val nextBalance = state.balance.toLong() + change
    if (nextBalance !in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) {
        return state
    }
    return state.copy(
        balance = nextBalance.toInt(),
        count = state.count + 1,
    )
}
