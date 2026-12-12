package com.example.financeapp

internal enum class TransactionType {
    INCOME,
    EXPENSE,
}

internal enum class TransactionError {
    INVALID_INPUT,
    AMOUNT_TOO_LARGE,
    DATABASE_ERROR,
}

internal data class Transaction(
    val amount: Int,
    val type: TransactionType,
    val description: String,
) {
    fun signedAmount(): Long = when (type) {
        TransactionType.INCOME -> amount.toLong()
        TransactionType.EXPENSE -> -amount.toLong()
    }
}

internal data class MainUiState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val balance: Long = 0,
    val transactionCount: Int = 0,
    val transactions: List<Transaction> = emptyList(),
    val error: TransactionError? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
)

internal sealed interface MainUiEvent {
    data class AmountChanged(val value: String) : MainUiEvent
    data class DescriptionChanged(val value: String) : MainUiEvent
    data class TypeChanged(val type: TransactionType) : MainUiEvent
    data class AddTransaction(val transaction: Transaction) : MainUiEvent
    data class HistoryLoaded(val transactions: List<Transaction>) : MainUiEvent
    data object LoadStarted : MainUiEvent
    data object LoadFailed : MainUiEvent
    data object SavingStarted : MainUiEvent
    data object SaveSucceeded : MainUiEvent
    data object SaveFailed : MainUiEvent
    data object InvalidTransaction : MainUiEvent
    data object AmountTooLarge : MainUiEvent
}

internal fun reduce(state: MainUiState, event: MainUiEvent): MainUiState = when (event) {
    is MainUiEvent.AmountChanged -> if (event.value.all(Char::isDigit)) {
        state.copy(amount = event.value, error = null)
    } else {
        state
    }

    is MainUiEvent.DescriptionChanged -> state.copy(description = event.value, error = null)

    is MainUiEvent.TypeChanged -> state.copy(type = event.type, error = null)

    is MainUiEvent.AddTransaction -> applyTransaction(state, event.transaction)

    is MainUiEvent.HistoryLoaded -> state.copy(
        transactions = event.transactions,
        balance = event.transactions.sumOf(Transaction::signedAmount),
        transactionCount = event.transactions.size,
        isLoading = false,
        error = if (state.error == TransactionError.DATABASE_ERROR) null else state.error,
    )

    MainUiEvent.LoadStarted -> state.copy(
        isLoading = true,
        error = null,
        saveFailed = false,
    )

    MainUiEvent.LoadFailed -> state.copy(
        isLoading = false,
        error = TransactionError.DATABASE_ERROR,
        saveFailed = false,
    )

    MainUiEvent.SavingStarted -> state.copy(
        isSaving = true,
        error = null,
        saveFailed = false,
    )

    MainUiEvent.SaveSucceeded -> state.copy(
        amount = "",
        description = "",
        isSaving = false,
        error = null,
        saveFailed = false,
    )

    MainUiEvent.SaveFailed -> state.copy(
        isSaving = false,
        error = TransactionError.DATABASE_ERROR,
        saveFailed = true,
    )

    MainUiEvent.InvalidTransaction -> state.copy(error = TransactionError.INVALID_INPUT)

    MainUiEvent.AmountTooLarge -> state.copy(error = TransactionError.AMOUNT_TOO_LARGE)
}

private fun applyTransaction(state: MainUiState, transaction: Transaction): MainUiState {
    require(transaction.amount > 0)
    require(transaction.description.isNotBlank())
    return state.copy(
        amount = "",
        description = "",
        balance = state.balance + transaction.signedAmount(),
        transactionCount = state.transactionCount + 1,
        transactions = listOf(transaction) + state.transactions,
        error = null,
        isSaving = false,
        saveFailed = false,
    )
}
