package com.example.budgetpulse.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.budgetpulse.BudgetPulseApp
import com.example.budgetpulse.data.auth.AuthResult
import com.example.budgetpulse.data.auth.AuthStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AuthUiState(
    val busy: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val store: AuthStore) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    /** Reads the saved login flag once. Used to pick the first screen. */
    suspend fun isLoggedIn(): Boolean = store.authState.first().loggedIn

    fun login(email: String, password: String, onSuccess: () -> Unit) =
        submit({ store.login(email, password) }, onSuccess)

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) =
        submit({ store.register(name, email, password) }, onSuccess)

    fun logout() {
        viewModelScope.launch { store.logout() }
    }

    fun clearError() {
        _state.value = AuthUiState()
    }

    private fun submit(action: suspend () -> AuthResult, onSuccess: () -> Unit) {
        if (_state.value.busy) return
        _state.value = AuthUiState(busy = true)
        Log.d(TAG, "State: busy")
        viewModelScope.launch {
            when (val result = action()) {
                AuthResult.Success -> {
                    _state.value = AuthUiState()
                    Log.d(TAG, "State: success")
                    onSuccess()
                }
                is AuthResult.Failure -> {
                    _state.value = AuthUiState(error = result.message)
                    Log.d(TAG, "State: error shown")
                }
            }
        }
    }

    companion object {
        private const val TAG = "AuthViewModel"

        // Gets the AuthStore from the AppContainer (our manual dependency injection).
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BudgetPulseApp
                AuthViewModel(app.container.authStore)
            }
        }
    }
}
