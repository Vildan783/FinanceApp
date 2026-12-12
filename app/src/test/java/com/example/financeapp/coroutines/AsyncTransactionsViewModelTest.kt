package com.example.financeapp.coroutines

import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AsyncTransactionsViewModelTest {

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
    fun loadPublishesCoffeeExpenseAfterDelay() = runTest(dispatcher) {
        val viewModel = AsyncTransactionsViewModel()
        viewModel.load()
        runCurrent()
        assertEquals(AsyncTransactionsState.Loading, viewModel.state.value)

        advanceUntilIdle()

        val content = viewModel.state.value as AsyncTransactionsState.Content
        val coffee = content.transactions.last()
        assertEquals("Кофе", coffee.description)
        assertEquals(250, coffee.amount)
        assertEquals(TransactionType.EXPENSE, coffee.type)
    }

    @Test
    fun failureCanBeRetried() = runTest(dispatcher) {
        val viewModel = AsyncTransactionsViewModel()
        viewModel.load(shouldFail = true)
        advanceUntilIdle()
        assertEquals(AsyncTransactionsState.Error, viewModel.state.value)

        viewModel.retry()
        advanceUntilIdle()

        assertTrue(viewModel.state.value is AsyncTransactionsState.Content)
    }

    @Test
    fun secondLoadWhileActiveIsIgnored() = runTest(dispatcher) {
        val viewModel = AsyncTransactionsViewModel()
        viewModel.load()
        viewModel.load(shouldFail = true)
        advanceUntilIdle()

        assertTrue(viewModel.state.value is AsyncTransactionsState.Content)
    }
}
