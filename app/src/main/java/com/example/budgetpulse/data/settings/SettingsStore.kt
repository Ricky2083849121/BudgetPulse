package com.example.budgetpulse.data.settings

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")
data class UserSettings(val currency: String = "USD", val theme: String = "System", val monthlyTarget: Double = 1000.0)
val LocalUserSettings = staticCompositionLocalOf { UserSettings() }
class SettingsStore(context: Context) {
    private val store = context.applicationContext.settingsDataStore
    private val currency = stringPreferencesKey("currency")
    private val theme = stringPreferencesKey("theme")
    private val target = doublePreferencesKey("monthly_target_usd")
    val settings = store.data.map { p ->
        UserSettings(p[currency]?.takeIf { it in listOf("USD", "MYR") } ?: "USD",
            p[theme]?.takeIf { it in listOf("Light", "Dark", "System") } ?: "System",
            p[target]?.takeIf { it.isFinite() && it > 0 } ?: 1000.0)
    }
    suspend fun setCurrency(value: String) { require(value in listOf("USD", "MYR")); store.edit { it[currency] = value } }
    suspend fun setTheme(value: String) { require(value in listOf("Light", "Dark", "System")); store.edit { it[theme] = value } }
    suspend fun setTarget(value: Double) { require(value.isFinite() && value > 0); store.edit { it[target] = value } }
}
