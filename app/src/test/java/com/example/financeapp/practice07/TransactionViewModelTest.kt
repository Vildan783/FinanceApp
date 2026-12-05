package com.example.financeapp.practice07

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionViewModelTest {

    private val viewModel = TransactionViewModel()

    @Test
    fun expenseIsAddedAndFormIsCleared() {
        viewModel.onEvent(MainUiEvent.AmountChanged("250"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Кофе"))
        viewModel.addTransaction()

        val state = viewModel.uiState
        assertEquals(-250, state.balance)
        assertEquals(1, state.transactionCount)
        assertEquals(1, state.transactions.size)
        assertEquals("", state.amount)
        assertEquals("", state.description)
    }

    @Test
    fun emptyDescriptionShowsInvalidInputError() {
        viewModel.onEvent(MainUiEvent.AmountChanged("500"))
        viewModel.addTransaction()

        assertEquals(TransactionError.INVALID_INPUT, viewModel.uiState.error)
        assertEquals(0, viewModel.uiState.balance)
    }

    @Test
    fun zeroAmountShowsInvalidInputError() {
        viewModel.onEvent(MainUiEvent.AmountChanged("0"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Обед"))
        viewModel.addTransaction()

        assertEquals(TransactionError.INVALID_INPUT, viewModel.uiState.error)
    }

    @Test
    fun amountOutsideIntShowsTooLargeError() {
        viewModel.onEvent(MainUiEvent.AmountChanged("2147483648"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Крупная операция"))
        viewModel.addTransaction()

        assertEquals(TransactionError.AMOUNT_TOO_LARGE, viewModel.uiState.error)
        assertTrue(viewModel.uiState.transactions.isEmpty())
    }

    @Test
    fun nonDigitInputIsIgnored() {
        viewModel.onEvent(MainUiEvent.AmountChanged("12"))
        viewModel.onEvent(MainUiEvent.AmountChanged("12a"))
        assertEquals("12", viewModel.uiState.amount)
    }
}
