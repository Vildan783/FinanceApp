package com.example.financeapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType

@Entity(tableName = "transactions")
internal data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Int,
    val type: TransactionType,
    val description: String,
) {
    fun toDomain(): Transaction = Transaction(
        id = id,
        amount = amount,
        type = type,
        description = description,
    )

    companion object {
        fun fromDomain(transaction: Transaction): TransactionEntity = TransactionEntity(
            id = transaction.id,
            amount = transaction.amount,
            type = transaction.type,
            description = transaction.description,
        )
    }
}
