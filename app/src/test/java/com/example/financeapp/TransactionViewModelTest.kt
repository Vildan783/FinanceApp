package com.example.financeapp

import android.database.sqlite.SQLiteException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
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
    fun historyIsLoadedAndBalanceUsesLong() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(
            FakeTransactionRepository(
                initial = listOf(
                    Transaction(1_000, TransactionType.INCOME, "Стипендия"),
                    Transaction(250, TransactionType.EXPENSE, "Обед"),
                ),
            ),
        )

        advanceUntilIdle()

        assertEquals(750L, viewModel.uiState.balance)
        assertEquals(2, viewModel.uiState.transactionCount)
        assertFalse(viewModel.uiState.isLoading)
    }

    @Test
    fun largeBalanceIsNotTruncated() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(
            FakeTransactionRepository(
                initial = listOf(
                    Transaction(Int.MAX_VALUE, TransactionType.INCOME, "Первый доход"),
                    Transaction(Int.MAX_VALUE, TransactionType.INCOME, "Второй доход"),
                    Transaction(1, TransactionType.EXPENSE, "Расход"),
                ),
            ),
        )

        advanceUntilIdle()

        assertEquals(4_294_967_293L, viewModel.uiState.balance)
    }

    @Test
    fun newestTransactionStaysFirst() = runTest(dispatcher) {
        val repository = FakeTransactionRepository()
        val viewModel = TransactionViewModel(repository)
        advanceUntilIdle()

        save(viewModel, amount = "100", description = "Старая")
        advanceUntilIdle()
        save(viewModel, amount = "50", description = "Новая")
        advanceUntilIdle()

        assertEquals("Новая", viewModel.uiState.transactions.first().description)
        assertEquals("Старая", viewModel.uiState.transactions.last().description)
        assertEquals(2, repository.addCount)
    }

    @Test
    fun expenseIsSavedAndFormIsCleared() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        save(viewModel, amount = "250", description = "Кофе")
        advanceUntilIdle()

        assertEquals(-250L, viewModel.uiState.balance)
        assertEquals(1, viewModel.uiState.transactionCount)
        assertEquals("", viewModel.uiState.amount)
        assertEquals("", viewModel.uiState.description)
        assertNull(viewModel.uiState.error)
    }

    @Test
    fun incomeIsSaved() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.INCOME))
        save(viewModel, amount = "500", description = "Стипендия")
        advanceUntilIdle()

        assertEquals(500L, viewModel.uiState.balance)
        assertEquals(TransactionType.INCOME, viewModel.uiState.transactions.single().type)
    }

    @Test
    fun saveFailureKeepsFormAndShowsDatabaseError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository(failOnAdd = true))
        advanceUntilIdle()

        save(viewModel, amount = "250", description = "Кофе")
        advanceUntilIdle()

        assertEquals(TransactionError.DATABASE_ERROR, viewModel.uiState.error)
        assertTrue(viewModel.uiState.saveFailed)
        assertEquals("250", viewModel.uiState.amount)
        assertEquals("Кофе", viewModel.uiState.description)
        assertTrue(viewModel.uiState.transactions.isEmpty())
    }

    @Test
    fun secondSaveWhileSavingIsIgnored() = runTest(dispatcher) {
        val repository = FakeTransactionRepository()
        val viewModel = TransactionViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("250"))
        viewModel.onEvent(MainUiEvent.DescriptionChanged("Кофе"))
        viewModel.addTransaction()
        viewModel.addTransaction()
        advanceUntilIdle()

        assertEquals(1, repository.addCount)
        assertEquals(1, viewModel.uiState.transactions.size)
    }

    @Test
    fun emptyDescriptionShowsInvalidInputError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("500"))
        viewModel.addTransaction()

        assertEquals(TransactionError.INVALID_INPUT, viewModel.uiState.error)
        assertEquals(0L, viewModel.uiState.balance)
    }

    @Test
    fun zeroAmountShowsInvalidInputError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        save(viewModel, amount = "0", description = "Обед")

        assertEquals(TransactionError.INVALID_INPUT, viewModel.uiState.error)
        assertTrue(viewModel.uiState.transactions.isEmpty())
    }

    @Test
    fun nonDigitInputIsIgnored() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        viewModel.onEvent(MainUiEvent.AmountChanged("12"))
        viewModel.onEvent(MainUiEvent.AmountChanged("12a"))

        assertEquals("12", viewModel.uiState.amount)
    }

    @Test
    fun amountOutsideIntShowsTooLargeError() = runTest(dispatcher) {
        val viewModel = TransactionViewModel(FakeTransactionRepository())
        advanceUntilIdle()

        save(viewModel, amount = "2147483648", description = "Крупная операция")

        assertEquals(TransactionError.AMOUNT_TOO_LARGE, viewModel.uiState.error)
        assertTrue(viewModel.uiState.transactions.isEmpty())
    }

    @Test
    fun loadFailureThenRetry() = runTest(dispatcher) {
        val repository = FakeTransactionRepository(failOnObserve = true)
        val viewModel = TransactionViewModel(repository)
        advanceUntilIdle()

        assertEquals(TransactionError.DATABASE_ERROR, viewModel.uiState.error)
        assertFalse(viewModel.uiState.isLoading)

        repository.failOnObserve = false
        viewModel.retry()
        advanceUntilIdle()

        assertNull(viewModel.uiState.error)
        assertFalse(viewModel.uiState.isLoading)
    }

    @Test
    fun reduceKeepsAddTransactionAndLongBalance() {
        val updated = reduce(
            MainUiState(isLoading = false),
            MainUiEvent.AddTransaction(
                Transaction(Int.MAX_VALUE, TransactionType.INCOME, "Доход"),
            ),
        )
        val both = reduce(
            updated,
            MainUiEvent.AddTransaction(
                Transaction(1, TransactionType.INCOME, "Ещё"),
            ),
        )

        assertEquals(Int.MAX_VALUE.toLong() + 1L, both.balance)
        assertEquals("Ещё", both.transactions.first().description)
        assertEquals(2, both.transactionCount)
    }

    @Test
    fun reduceRejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException::class.java) {
            reduce(
                MainUiState(),
                MainUiEvent.AddTransaction(Transaction(0, TransactionType.EXPENSE, "Пусто")),
            )
        }
    }

    @Test
    fun typeParsingErrorIsNotReportedAsDatabaseError() {
        val parsing = IllegalArgumentException("INCOME_OR_EXPENSE")
        assertSame(parsing, storageFailure(parsing))

        val database = SQLiteException("disk")
        val wrapped = storageFailure(database)
        assertTrue(wrapped is TransactionRepositoryException)
        assertSame(database, wrapped.cause)
    }

    private fun save(viewModel: TransactionViewModel, amount: String, description: String) {
        viewModel.onEvent(MainUiEvent.AmountChanged(amount))
        viewModel.onEvent(MainUiEvent.DescriptionChanged(description))
        viewModel.addTransaction()
    }

    private class FakeTransactionRepository(
        initial: List<Transaction> = emptyList(),
        var failOnObserve: Boolean = false,
        private val failOnAdd: Boolean = false,
    ) : TransactionRepository {
        var addCount: Int = 0
        private val transactions = MutableStateFlow(initial)

        override fun observeAll(): Flow<List<Transaction>> = if (failOnObserve) {
            flow { throw TransactionRepositoryException(IllegalStateException("database is broken")) }
        } else {
            transactions
        }

        override suspend fun add(transaction: Transaction) {
            if (failOnAdd) {
                throw TransactionRepositoryException(IllegalStateException("database is broken"))
            }
            addCount += 1
            transactions.value = listOf(transaction) + transactions.value
        }
    }
}
