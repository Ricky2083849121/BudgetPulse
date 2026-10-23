package com.example.budgetpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.budgetpulse.ui.theme.BudgetPulseTheme
import androidx.lifecycle.lifecycleScope
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- TEMPORARY TEST (delete after checking Logcat) ---
        val repo = (application as BudgetPulseApp).container.transactionRepository
        lifecycleScope.launch {
            val id = repo.add(
                Transaction(
                    title = "Test", amount = 5.0, type = TransactionType.EXPENSE,
                    category = "Food", date = System.currentTimeMillis()
                )
            )
            repo.update(repo.getById(id)!!.copy(title = "Test edited"))
            repo.delete(id)
        }
        // --- END TEMPORARY TEST ---

        enableEdgeToEdge()
        setContent {
            BudgetPulseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BudgetPulseTheme {
        Greeting("Android")
    }
}