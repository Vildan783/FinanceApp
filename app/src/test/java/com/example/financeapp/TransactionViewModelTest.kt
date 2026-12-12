package com.example.financeapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionViewModelTest {

    private val viewModel = TransactionViewModel()

    @Test
    fun incomeIsAddedAndFormIsCleared() {
        viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.INCOME))
        viewModel.onEvent(MainUiEvent.AmountChanged("500"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Стипендия"))
        viewModel.addTransaction()

        val state = viewModel.uiState
        assertEquals(500, state.balance)
        assertEquals(1, state.count)
        assertEquals(TransactionType.INCOME, state.transactions.single().type)
        assertEquals("", state.amount)
        assertEquals("", state.description)
        assertNull(state.error)
    }

    @Test
    fun expenseIsAddedAndFormIsCleared() {
        viewModel.onEvent(MainUiEvent.AmountChanged("250"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Кофе"))
        viewModel.addTransaction()

        val state = viewModel.uiState
        assertEquals(-250, state.balance)
        assertEquals(1, state.count)
        assertEquals(1, state.transactions.size)
        assertEquals("Кофе", state.transactions.single().description)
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
        assertTrue(viewModel.uiState.transactions.isEmpty())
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
    fun balanceOverflowShowsTooLargeError() {
        viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.INCOME))
        viewModel.onEvent(MainUiEvent.AmountChanged(Int.MAX_VALUE.toString()))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Первый доход"))
        viewModel.addTransaction()

        viewModel.onEvent(MainUiEvent.AmountChanged("1"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Второй доход"))
        viewModel.addTransaction()

        assertEquals(Int.MAX_VALUE, viewModel.uiState.balance)
        assertEquals(1, viewModel.uiState.count)
        assertEquals(TransactionError.AMOUNT_TOO_LARGE, viewModel.uiState.error)
    }

    @Test
    fun nonDigitInputIsIgnored() {
        viewModel.onEvent(MainUiEvent.AmountChanged("12"))
        viewModel.onEvent(MainUiEvent.AmountChanged("12a"))
        assertEquals("12", viewModel.uiState.amount)
    }

    @Test
    fun reduceAppliesIncomeAndExpenseInOrder() {
        val income = reduce(
            MainUiState(),
            MainUiEvent.AddTransaction(
                Transaction(amount = 500, type = TransactionType.INCOME, description = "Стипендия"),
            ),
        )
        val both = reduce(
            income,
            MainUiEvent.AddTransaction(
                Transaction(amount = 250, type = TransactionType.EXPENSE, description = "Кофе"),
            ),
        )

        assertEquals(250, both.balance)
        assertEquals(2, both.count)
        assertEquals("Кофе", both.transactions.last().description)
    }

    @Test
    fun reduceRejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException::class.java) {
            reduce(
                MainUiState(),
                MainUiEvent.AddTransaction(
                    Transaction(amount = 0, type = TransactionType.EXPENSE, description = "Пусто"),
                ),
            )
        }
    }

    @Test
    fun reduceReportsBalanceOverflow() {
        val full = MainUiState(balance = Int.MAX_VALUE)
        val updated = reduce(
            full,
            MainUiEvent.AddTransaction(
                Transaction(amount = 1, type = TransactionType.INCOME, description = "Лишнее"),
            ),
        )

        assertEquals(Int.MAX_VALUE, updated.balance)
        assertEquals(TransactionError.AMOUNT_TOO_LARGE, updated.error)
        assertTrue(updated.transactions.isEmpty())
    }
}
