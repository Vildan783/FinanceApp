package com.example.financeapp.coroutines

import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType
import java.io.IOException
import kotlinx.coroutines.delay

private const val LOAD_DELAY_MS = 1_200L

/**
 * Учебный источник данных. Задержка имитирует сетевой запрос,
 * а флаг [shouldFail] позволяет проверить обработку ошибки.
 */
internal class FakeTransactionsRepository {
    suspend fun load(shouldFail: Boolean = false): List<Transaction> {
        delay(LOAD_DELAY_MS)
        if (shouldFail) {
            throw IOException("Учебная ошибка загрузки")
        }
        return listOf(
            Transaction(amount = 4_000, type = TransactionType.INCOME, description = "Подработка"),
            Transaction(amount = 650, type = TransactionType.EXPENSE, description = "Продукты"),
            Transaction(amount = 250, type = TransactionType.EXPENSE, description = "Кофе"),
        )
    }
}
