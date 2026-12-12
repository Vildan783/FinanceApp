package com.example.financeapp.ui.history

import com.example.financeapp.FakeTransactionRepository
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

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
    fun loadFailedThenRetryShowsHistory() = runTest(dispatcher) {
        val repository = FakeTransactionRepository(
            initial = listOf(Transaction(amount = 250, type = TransactionType.EXPENSE, description = "Кофе")),
            failOnObserve = true,
        )
        val viewModel = HistoryViewModel(repository)
        advanceUntilIdle()
        assertEquals(HistoryState.LoadFailed, viewModel.state.value)

        repository.failOnObserve = false
        viewModel.onIntent(HistoryIntent.Retry)
        advanceUntilIdle()

        val ready = viewModel.state.value as HistoryState.Ready
        assertEquals(-250L, ready.balance)
        assertEquals("Кофе", ready.transactions.single().description)
    }

    @Test
    fun newestTransactionStaysFirstAndBalanceUsesLong() = runTest(dispatcher) {
        val repository = FakeTransactionRepository(
            initial = listOf(
                Transaction(id = 2, amount = Int.MAX_VALUE, type = TransactionType.INCOME, description = "Новая"),
                Transaction(id = 1, amount = Int.MAX_VALUE, type = TransactionType.INCOME, description = "Старая"),
            ),
        )
        val viewModel = HistoryViewModel(repository)
        advanceUntilIdle()

        val ready = viewModel.state.value as HistoryState.Ready
        assertEquals("Новая", ready.transactions.first().description)
        assertEquals(Int.MAX_VALUE.toLong() * 2, ready.balance)
        assertTrue(ready.balance > Int.MAX_VALUE)
    }
}
