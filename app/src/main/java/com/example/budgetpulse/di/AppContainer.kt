package com.example.budgetpulse.di

import android.content.Context
import com.example.budgetpulse.BuildConfig
import com.example.budgetpulse.data.auth.AuthStore
import com.example.budgetpulse.data.local.db.BudgetPulseDatabase
import com.example.budgetpulse.data.network.createGroqApi
import com.example.budgetpulse.data.repository.ChatRepository
import com.example.budgetpulse.data.repository.GroqChatRepository
import com.example.budgetpulse.data.repository.OfflineTransactionRepository
import com.example.budgetpulse.data.repository.TransactionRepository

/**
 * Manual dependency injection: one place that creates the app's main objects.
 */
interface AppContainer {
    val transactionRepository: TransactionRepository
    val chatRepository: ChatRepository
    val authStore: AuthStore
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // "lazy" = created the first time it is needed, then reused.
    private val database: BudgetPulseDatabase by lazy {
        BudgetPulseDatabase.build(context)
    }

    override val transactionRepository: TransactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }

    override val chatRepository: ChatRepository by lazy {
        GroqChatRepository(
            api = createGroqApi(BuildConfig.GROQ_API_KEY),
            hasApiKey = BuildConfig.GROQ_API_KEY.isNotBlank()
        )
    }

    override val authStore: AuthStore by lazy {
        AuthStore(context)
    }
}
