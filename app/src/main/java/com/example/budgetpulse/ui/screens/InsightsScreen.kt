package com.example.budgetpulse.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetpulse.BudgetPulseApp
import com.example.budgetpulse.data.network.*
import com.example.budgetpulse.data.repository.ExchangeRepository
import com.example.budgetpulse.data.settings.LocalUserSettings
import com.example.budgetpulse.ui.components.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
data class ExchangeState(val loading: Boolean = true, val rate: ExchangeRate? = null, val error: String? = null)
class InsightsViewModel(private val repository: ExchangeRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(ExchangeState())
    val state = mutableState.asStateFlow()
    init { refresh() }
    fun refresh() {
        mutableState.value = ExchangeState()
        viewModelScope.launch {
            repository.latestUsdMyr()
                .onSuccess { rate -> mutableState.value = ExchangeState(loading = false, rate = rate) }
                .onFailure { e -> mutableState.value = ExchangeState(loading = false, error = e.message ?: "Unable to load exchange rates.") }
        }
    }

    companion object {
        // Gets the repository from the AppContainer (our manual dependency injection).
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BudgetPulseApp
                InsightsViewModel(app.container.exchangeRepository)
            }
        }
    }
}
@Composable
fun InsightsScreen(onBack: () -> Unit, actions: BudgetActions, model: InsightsViewModel = viewModel(factory = InsightsViewModel.Factory)) {
    val state by model.state.collectAsStateWithLifecycle()
    val currency = LocalUserSettings.current.currency
    var imageAttempt by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val imageRequest = remember(imageAttempt, context) {
        ImageRequest.Builder(context).data("https://images.unsplash.com/photo-1579621970563-ebec7560ff3e?w=1000&auto=format&fit=crop&q=80&retry=" + imageAttempt).build()
    }
    BudgetPageScaffold(activePage = "Insights", actions = actions) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BudgetHeading("Financial Insights", "Exchange information and simple money habits")
            BudgetCard {
                Text("USD / MYR reference rate", color = BudgetColors.white, fontSize = 20.sp)
                if (state.loading) CircularProgressIndicator()
                state.error?.let { Text(it, color = BudgetColors.red) }
                state.rate?.let { rate ->
                    Text("1 USD = %.4f MYR".format(Locale.US, rate.rate), color = BudgetColors.mint, fontSize = 24.sp)
                    Text("Rate date: " + rate.date + " · Source: Frankfurter", color = BudgetColors.muted)
                    val summary = if (currency == "MYR") "100 USD ≈ %.2f MYR".format(Locale.US, 100 * rate.rate)
                        else "100 MYR ≈ %.2f USD".format(Locale.US, 100 / rate.rate)
                    Text("Preferred display: " + currency + " · " + summary, color = BudgetColors.white)
                }
                Text("Daily reference information; bank rates and fees may differ. This summary does not convert your USD ledger or savings target.", color = BudgetColors.muted)
                BudgetButton(if (state.loading) "Loading…" else "Refresh rate", { model.refresh() }, enabled = !state.loading)
            }
            ChatCard()
            BudgetCard {
                Text("Build a savings habit", color = BudgetColors.white, fontSize = 20.sp)
                SubcomposeAsyncImage(model = imageRequest, contentDescription = "Coins and a growing savings plant",
                    modifier = Modifier.fillMaxWidth().height(190.dp), contentScale = ContentScale.Crop,
                    loading = { Box(Modifier.fillMaxSize()) { CircularProgressIndicator() } },
                    error = { Column { Text("Image could not load.", color = BudgetColors.red); BudgetButton("Retry image", { imageAttempt++ }) } })
                Text("Photo: Unsplash · loaded from the web", color = BudgetColors.muted, fontSize = 11.sp)
                Text("Set aside savings when income arrives. Review recurring expenses monthly. Wait 24 hours before an unplanned purchase.", color = BudgetColors.white)
                Text("General educational tips, not personalised financial advice.", color = BudgetColors.muted)
            }
        }
    }
}
