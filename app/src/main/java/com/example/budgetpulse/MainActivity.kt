package com.example.budgetpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.example.budgetpulse.ui.navigation.BudgetPulseRoot
import com.example.budgetpulse.ui.theme.BudgetPulseTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BudgetPulseTheme {
                // Tells us if the screen is phone-sized or tablet-sized.
                val windowSize = calculateWindowSizeClass(this)
                BudgetPulseRoot(windowSize)
            }
        }
    }
}
