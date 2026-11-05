package com.example.budgetpulse.di

import android.content.Context
import com.example.budgetpulse.BuildConfig
import com.example.budgetpulse.data.auth.AuthStore
import com.example.budgetpulse.data.local.db.BudgetPulseDatabase
import com.example.budgetpulse.data.local.db.accountDatabaseNameFor
import com.example.budgetpulse.data.network.createExchangeApi
import com.example.budgetpulse.data.network.createGroqApi
import com.example.budgetpulse.data.repository.ChatRepository
import com.example.budgetpulse.data.repository.ExchangeRepository
import com.example.budgetpulse.data.repository.FrankfurterExchangeRepository
import com.example.budgetpulse.data.repository.GroqChatRepository
import com.example.budgetpulse.data.repository.OfflineTransactionRepository
import com.example.budgetpulse.data.repository.TransactionRepository
import com.example.budgetpulse.data.settings.SettingsStore

/**
 * Manual dependency injection: one place that creates the app's main objects.
 * Screens and view models ask for them here and never build them themselves.
 */
interface AppContainer {
    val transactionRepository: TransactionRepository
    fun transactionRepositoryFor(email: String): TransactionRepository
    val chatRepository: ChatRepository
    val exchangeRepository: ExchangeRepository
    val authStore: AuthStore
    val settingsStore: SettingsStore
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // "lazy" = created the first time it is needed, then reused.
    private val database: BudgetPulseDatabase by lazy {
        BudgetPulseDatabase.build(context)
    }

    override val transactionRepository: TransactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }

    // Each local account gets its own Room file. The original budgetpulse.db is kept.
    private val accountRepositories = mutableMapOf<String, TransactionRepository>()

    override fun transactionRepositoryFor(email: String): TransactionRepository {
        val fileName = accountDatabaseNameFor(email)
        return accountRepositories.getOrPut(fileName) {
            val accountDatabase = BudgetPulseDatabase.build(context, fileName)
            OfflineTransactionRepository(accountDatabase.transactionDao())
        }
    }

    override val chatRepository: ChatRepository by lazy {
        GroqChatRepository(
            api = createGroqApi(BuildConfig.GROQ_API_KEY),
            hasApiKey = BuildConfig.GROQ_API_KEY.isNotBlank()
        )
    }

    override val exchangeRepository: ExchangeRepository by lazy {
        FrankfurterExchangeRepository(createExchangeApi())
    }

    override val authStore: AuthStore by lazy {
        AuthStore(context)
    }

    override val settingsStore: SettingsStore by lazy {
        SettingsStore(context)
    }
}
