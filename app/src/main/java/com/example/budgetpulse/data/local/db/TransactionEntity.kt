package com.example.budgetpulse.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType

/** The row that Room saves in the "transactions" table. */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: String,       // "INCOME" or "EXPENSE"
    val category: String,
    val date: Long,         // milliseconds
    val note: String = ""
)

// Convert between the database row and the app model.
fun TransactionEntity.toModel() = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = TransactionType.valueOf(type),
    category = category,
    date = date,
    note = note
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    title = title,
    amount = amount,
    type = type.name,
    category = category,
    date = date,
    note = note
)
