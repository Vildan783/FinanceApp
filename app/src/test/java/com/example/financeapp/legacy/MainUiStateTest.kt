package com.example.financeapp.legacy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MainUiStateTest {

    @Test
    fun incomeIncreasesBalanceAndCount() {
        val updated = reduce(
            MainUiState(),
            MainUiEvent.AddTransaction(Transaction(amount = 500, type = TransactionType.INCOME)),
        )

        assertEquals(25_500, updated.balance)
        assertEquals(1, updated.count)
    }

    @Test
    fun expenseDecreasesBalanceAndIncreasesCount() {
        val updated = reduce(
            MainUiState(),
            MainUiEvent.AddTransaction(Transaction(amount = 250, type = TransactionType.EXPENSE)),
        )

        assertEquals(24_750, updated.balance)
        assertEquals(1, updated.count)
    }

    @Test
    fun incomeOverflowLeavesStateUnchanged() {
        val initial = MainUiState(balance = Int.MAX_VALUE, count = 3)
        val updated = reduce(
            initial,
            MainUiEvent.AddTransaction(Transaction(amount = 1, type = TransactionType.INCOME)),
        )

        assertEquals(initial, updated)
    }

    @Test
    fun expenseOverflowLeavesStateUnchanged() {
        val initial = MainUiState(balance = Int.MIN_VALUE, count = 4)
        val updated = reduce(
            initial,
            MainUiEvent.AddTransaction(Transaction(amount = 1, type = TransactionType.EXPENSE)),
        )

        assertEquals(initial, updated)
    }

    @Test
    fun nonPositiveAmountIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            reduce(
                MainUiState(),
                MainUiEvent.AddTransaction(Transaction(amount = 0, type = TransactionType.INCOME)),
            )
        }
    }

    @Test
    fun largestFittingIncomeIsApplied() {
        val updated = reduce(
            MainUiState(balance = 0, count = 0),
            MainUiEvent.AddTransaction(
                Transaction(amount = Int.MAX_VALUE, type = TransactionType.INCOME),
            ),
        )

        assertEquals(Int.MAX_VALUE, updated.balance)
        assertEquals(1, updated.count)
    }
}
