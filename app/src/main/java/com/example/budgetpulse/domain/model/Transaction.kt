package com.example.budgetpulse.domain.model

/** Income adds to your balance, expense takes away from it. */
enum class TransactionType { INCOME, EXPENSE }

/**
 * One money record, as the rest of the app sees it.
 * The amount is always positive. The [type] tells us if it is + or -.
 * [date] is stored as milliseconds (like System.currentTimeMillis()).
 */
data class Transaction(
    val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: Long,
    val note: String = ""
)
