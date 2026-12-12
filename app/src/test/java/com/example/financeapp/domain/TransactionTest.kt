package com.example.financeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TransactionTest {

    @Test
    fun balanceDoesNotOverflowInt() {
        val transactions = listOf(
            Transaction(id = 1, amount = Int.MAX_VALUE, type = TransactionType.INCOME, description = "Первый доход"),
            Transaction(id = 2, amount = Int.MAX_VALUE, type = TransactionType.INCOME, description = "Второй доход"),
            Transaction(id = 3, amount = 1, type = TransactionType.EXPENSE, description = "Расход"),
        )

        assertEquals(4_294_967_293L, transactions.sumOf { transaction -> transaction.signedAmount })
    }

    @Test
    fun nonPositiveAmountIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(amount = 0, type = TransactionType.EXPENSE, description = "Пусто")
        }
    }

    @Test
    fun blankDescriptionIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(amount = 10, type = TransactionType.INCOME, description = " ")
        }
    }
}
