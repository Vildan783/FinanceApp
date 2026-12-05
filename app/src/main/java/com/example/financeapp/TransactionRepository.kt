package com.example.financeapp

import android.database.sqlite.SQLiteException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal interface TransactionRepository {
    fun observeAll(): Flow<List<Transaction>>

    suspend fun add(transaction: Transaction)
}

internal class TransactionRepositoryException(cause: Throwable) : Exception(cause)

internal class RoomTransactionRepository(
    private val dao: TransactionDao,
) : TransactionRepository {

    override fun observeAll(): Flow<List<Transaction>> = dao.observeAll()
        .map { entities -> entities.map(TransactionEntity::toDomain) }
        .catch { error -> throw TransactionRepositoryException(error) }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun add(transaction: Transaction) {
        try {
            dao.insert(TransactionEntity.fromDomain(transaction))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: SQLiteException) {
            throw TransactionRepositoryException(error)
        }
    }
}
