package com.example.budgetpulse.ui.components

/** UI preview records only. These are not persisted to Room. */
data class DemoTransaction(
    val id: Int,
    val title: String,
    val category: String,
    val amount: Double,
    val type: String,
    val date: String,
    val group: String,
    val note: String = ""
)

val demoTransactions = listOf(
    DemoTransaction(1, "Grocery shopping", "Food", 42.80, "Expense", "2025-05-20", "Today", "Weekly groceries"),
    DemoTransaction(2, "Morning coffee", "Food", 5.40, "Expense", "2025-05-20", "Today"),
    DemoTransaction(3, "Taxi ride", "Transport", 16.50, "Expense", "2025-05-19", "Yesterday"),
    DemoTransaction(4, "Salary payment", "Other", 3500.00, "Income", "2025-05-19", "Yesterday"),
    DemoTransaction(5, "Monthly rent", "Housing", 450.00, "Expense", "2025-05-18", "Sunday, May 18"),
    DemoTransaction(6, "Online shopping", "Shopping", 87.90, "Expense", "2025-05-18", "Sunday, May 18"),
    DemoTransaction(7, "Freelance work", "Other", 230.00, "Income", "2025-05-17", "Saturday, May 17")
)
