package com.example.financeapp.domain

internal enum class TransactionType {
    INCOME,
    EXPENSE,
}

/**
 * Операция в предметной модели.
 *
 * [amount] всегда положительная сумма в целых рублях,
 * а [signedAmount] учитывает направление операции.
 */
internal data class Transaction(
    val id: Long = 0,
    val amount: Int,
    val type: TransactionType,
    val description: String,
) {
    init {
        require(amount > 0)
        require(description.isNotBlank())
    }

    val signedAmount: Long
        get() = when (type) {
            TransactionType.INCOME -> amount.toLong()
            TransactionType.EXPENSE -> -amount.toLong()
        }
}
