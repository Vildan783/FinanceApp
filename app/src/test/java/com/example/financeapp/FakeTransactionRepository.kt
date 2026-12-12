package com.example.financeapp

import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionRepositoryException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

internal class FakeTransactionRepository(
    initial: List<Transaction> = emptyList(),
    var failOnObserve: Boolean = false,
    private val failOnAdd: Boolean = false,
) : TransactionRepository {
    var addCount: Int = 0
    private val transactions = MutableStateFlow(initial)

    override fun observeTransactions(): Flow<List<Transaction>> = if (failOnObserve) {
        flow { throw TransactionRepositoryException(IllegalStateException("database is broken")) }
    } else {
        transactions
    }

    override suspend fun add(transaction: Transaction) {
        if (failOnAdd) {
            throw TransactionRepositoryException(IllegalStateException("database is broken"))
        }
        addCount += 1
        transactions.value = listOf(transaction.copy(id = addCount.toLong())) + transactions.value
    }
}
