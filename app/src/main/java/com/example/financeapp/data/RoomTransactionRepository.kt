package com.example.financeapp.data

import android.database.sqlite.SQLiteException
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionRepositoryException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal fun storageFailure(error: Throwable): Throwable = when (error) {
    is CancellationException -> error
    is IllegalArgumentException -> error
    is SQLiteException -> TransactionRepositoryException(error)
    else -> error
}

internal class RoomTransactionRepository(private val dao: TransactionDao) : TransactionRepository {

    override fun observeTransactions(): Flow<List<Transaction>> = dao.observeAll()
        .map { entities -> entities.map(TransactionEntity::toDomain) }
        .catch { error -> throw storageFailure(error) }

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
