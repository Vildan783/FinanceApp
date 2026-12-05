package com.example.financeapp.practice04

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MainUiStateTest {

    @Test
    fun incomeAndExpenseChangeBalanceAndCount() {
        val initial = MainUiState()
        assertEquals(25_000, initial.balance)
        assertEquals(0, initial.transactionCount)

        val afterIncome = reduce(
            initial,
            MainUiEvent.AddTransaction(Transaction(500, TransactionType.INCOME)),
        )
        assertEquals(25_500, afterIncome.balance)
        assertEquals(1, afterIncome.transactionCount)

        val afterExpense = reduce(
            afterIncome,
            MainUiEvent.AddTransaction(Transaction(250, TransactionType.EXPENSE)),
        )
        assertEquals(25_250, afterExpense.balance)
        assertEquals(2, afterExpense.transactionCount)
    }

    @Test
    fun nonPositiveAmountIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            reduce(
                MainUiState(),
                MainUiEvent.AddTransaction(Transaction(0, TransactionType.INCOME)),
            )
        }
    }
}
