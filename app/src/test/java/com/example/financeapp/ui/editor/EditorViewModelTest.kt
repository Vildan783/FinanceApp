package com.example.financeapp.ui.editor

import com.example.financeapp.FakeTransactionRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {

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
    fun saveFailureKeepsTheForm() = runTest(dispatcher) {
        val viewModel = EditorViewModel(FakeTransactionRepository(failOnAdd = true))
        fill(viewModel, amount = "250", description = "Кофе")
        viewModel.onIntent(EditorIntent.Save)
        advanceUntilIdle()

        assertEquals(EditorStatus.SAVE_FAILED, viewModel.state.value.status)
        assertEquals("250", viewModel.state.value.amount)
        assertEquals("Кофе", viewModel.state.value.description)
        assertFalse(viewModel.state.value.amountError)
    }

    @Test
    fun secondSaveWhileSavingIsIgnored() = runTest(dispatcher) {
        val repository = FakeTransactionRepository()
        val viewModel = EditorViewModel(repository)
        fill(viewModel, amount = "100", description = "Обед")
        viewModel.onIntent(EditorIntent.Save)
        viewModel.onIntent(EditorIntent.Save)
        advanceUntilIdle()

        assertEquals(1, repository.addCount)
        assertEquals(EditorStatus.SAVED, viewModel.state.value.status)
    }

    @Test
    fun zeroAndNonNumericAmountsAreRejected() = runTest(dispatcher) {
        val repository = FakeTransactionRepository()
        val viewModel = EditorViewModel(repository)
        fill(viewModel, amount = "0", description = "Обед")
        viewModel.onIntent(EditorIntent.Save)
        assertTrue(viewModel.state.value.amountError)
        assertEquals(0, repository.addCount)

        viewModel.onIntent(EditorIntent.AmountChanged("12a"))
        viewModel.onIntent(EditorIntent.Save)
        assertTrue(viewModel.state.value.amountError)
        assertEquals(EditorStatus.EDITING, viewModel.state.value.status)
        assertEquals(TransactionType.EXPENSE, viewModel.state.value.type)
    }

    private fun fill(viewModel: EditorViewModel, amount: String, description: String) {
        viewModel.onIntent(EditorIntent.AmountChanged(amount))
        viewModel.onIntent(EditorIntent.DescriptionChanged(description))
    }
}
