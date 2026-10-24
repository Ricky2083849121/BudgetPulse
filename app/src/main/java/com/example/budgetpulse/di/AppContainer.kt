package com.example.budgetpulse.di

import android.content.Context
import com.example.budgetpulse.data.local.db.BudgetPulseDatabase
import com.example.budgetpulse.data.repository.OfflineTransactionRepository
import com.example.budgetpulse.data.repository.TransactionRepository

/**
 * Manual dependency injection: one place that creates the app's main objects.
 * Later we will add the DataStore and the chat (network) repository here.
 */
interface AppContainer {
    val transactionRepository: TransactionRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // "lazy" = created the first time it is needed, then reused.
    private val database: BudgetPulseDatabase by lazy {
        BudgetPulseDatabase.build(context)
    }

    override val transactionRepository: TransactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }
}
