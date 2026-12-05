package com.example.financeapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun historyIsLoadedAndBalanceIsCalculated() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(
            FakeTransactionRepository(
                initial = listOf(
                    Transaction(1_000, TransactionType.INCOME, "Стипендия"),
                    Transaction(250, TransactionType.EXPENSE, "Обед"),
                ),
            ),
        )

        advanceUntilIdle()

        assertEquals(750, viewModel.uiState.balance)
        assertEquals(2, viewModel.uiState.transactionCount)
        assertFalse(viewModel.uiState.isLoading)
    }

    @Test
    fun expenseIsSavedAndFormIsCleared() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("250"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Кофе"))
        viewModel.addTransaction()
        advanceUntilIdle()

        assertEquals(-250, viewModel.uiState.balance)
        assertEquals(1, viewModel.uiState.transactionCount)
        assertEquals(1, viewModel.uiState.transactions.size)
        assertEquals("", viewModel.uiState.amount)
        assertEquals("", viewModel.uiState.description)
    }

    @Test
    fun saveFailureKeepsFormAndShowsDatabaseError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository(failOnAdd = true))
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("250"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Кофе"))
        viewModel.addTransaction()
        advanceUntilIdle()

        assertEquals(TransactionError.DATABASE_ERROR, viewModel.uiState.error)
        assertTrue(viewModel.uiState.saveFailed)
        assertEquals("250", viewModel.uiState.amount)
        assertEquals("Кофе", viewModel.uiState.description)
        assertTrue(viewModel.uiState.transactions.isEmpty())
    }

    @Test
    fun emptyDescriptionShowsInvalidInputError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("500"))
        viewModel.addTransaction()

        assertEquals(TransactionError.INVALID_INPUT, viewModel.uiState.error)
        assertEquals(0, viewModel.uiState.balance)
    }

    @Test
    fun amountOutsideIntShowsTooLargeError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("2147483648"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Крупная операция"))
        viewModel.addTransaction()

        assertEquals(TransactionError.AMOUNT_TOO_LARGE, viewModel.uiState.error)
        assertTrue(viewModel.uiState.transactions.isEmpty())
    }

    private class FakeTransactionRepository(
        initial: List<Transaction> = emptyList(),
        private val failOnAdd: Boolean = false,
    ) : TransactionRepository {

        private val transactions = MutableStateFlow(initial)

        override fun observeAll(): Flow<List<Transaction>> = transactions

        override suspend fun add(transaction: Transaction) {
            if (failOnAdd) {
                throw TransactionRepositoryException(IllegalStateException("database is broken"))
            }
            transactions.value = listOf(transaction) + transactions.value
        }
    }
}
