package com.example.financeapp.data

import android.database.sqlite.SQLiteException
import com.example.financeapp.domain.TransactionRepositoryException
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageFailureTest {

    @Test
    fun typeParsingErrorIsNotMaskedAsDatabaseError() {
        val parsing = IllegalArgumentException("bad type")
        assertSame(parsing, storageFailure(parsing))

        val database = SQLiteException("disk")
        val wrapped = storageFailure(database)
        assertTrue(wrapped is TransactionRepositoryException)
        assertSame(database, wrapped.cause)
    }
}
