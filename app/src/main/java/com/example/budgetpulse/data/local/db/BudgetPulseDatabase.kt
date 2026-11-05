package com.example.budgetpulse.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BudgetPulseDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        // The AppContainer (step 2) will call this once and keep the result.
        fun build(context: Context, fileName: String = "budgetpulse.db"): BudgetPulseDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BudgetPulseDatabase::class.java,
                fileName
            ).build()
    }
}
