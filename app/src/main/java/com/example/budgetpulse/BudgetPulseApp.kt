package com.example.budgetpulse

import android.app.Application
import com.example.budgetpulse.di.AppContainer
import com.example.budgetpulse.di.DefaultAppContainer

/** Android creates this once when the app starts. It keeps the container alive. */
class BudgetPulseApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
