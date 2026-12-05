package com.example.financeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {

    @Test
    fun balanceDoesNotOverflowInt() {
        val transactions = listOf(
            Transaction(
                id = 1,
                amount = Int.MAX_VALUE,
                type = TransactionType.INCOME,
                description = "Первый доход",
            ),
            Transaction(
                id = 2,
                amount = Int.MAX_VALUE,
                type = TransactionType.INCOME,
                description = "Второй доход",
            ),
            Transaction(
                id = 3,
                amount = 1,
                type = TransactionType.EXPENSE,
                description = "Расход",
            ),
        )

        assertEquals(4_294_967_293L, transactions.sumOf(Transaction::signedAmount))
    }
}
