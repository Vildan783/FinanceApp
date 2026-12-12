package com.example.financeapp.data

import androidx.room.TypeConverter
import com.example.financeapp.domain.TransactionType

internal class TransactionTypeConverter {
    @TypeConverter
    fun fromType(type: TransactionType): String = type.name

    @TypeConverter
    fun toType(value: String): TransactionType = TransactionType.valueOf(value)
}
