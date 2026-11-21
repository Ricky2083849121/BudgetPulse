package com.example.budgetpulse.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.budgetpulse.BudgetPulseApp
import com.example.budgetpulse.data.repository.ChatRepository
import com.example.budgetpulse.domain.model.ChatMessage
import com.example.budgetpulse.domain.model.ChatRole
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val sending: Boolean = false,
    val error: String? = null
)

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private var nextId = 1L
    private var job: Job? = null

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || _state.value.sending) return

        val userMessage = ChatMessage(nextId++, ChatRole.USER, clean)
        _state.update { it.copy(messages = it.messages + userMessage, sending = true, error = null) }
        Log.d(TAG, "State: sending, ${_state.value.messages.size} messages")
        requestReply()
    }

    /** Tries again after an error, without adding the question twice. */
    fun retry() {
        val s = _state.value
        if (s.sending || s.messages.lastOrNull()?.role != ChatRole.USER) return
        _state.update { it.copy(sending = true, error = null) }
        Log.d(TAG, "State: retrying")
        requestReply()
    }

    fun clear() {
        job?.cancel()
        _state.value = ChatUiState()
        Log.d(TAG, "State: chat cleared")
    }

    private fun requestReply() {
        job = viewModelScope.launch {
            repository.ask(_state.value.messages)
                .onSuccess { reply ->
                    val id = nextId++
                    _state.update {
                        it.copy(
                            messages = it.messages + ChatMessage(id, ChatRole.ASSISTANT, reply),
                            sending = false
                        )
                    }
                    Log.d(TAG, "State: reply shown, ${_state.value.messages.size} messages")
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(sending = false, error = e.message ?: "Something went wrong.")
                    }
                    Log.d(TAG, "State: error shown")
                }
        }
    }

    companion object {
        private const val TAG = "ChatViewModel"

        // Gets the repository from the AppContainer (our manual dependency injection).
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BudgetPulseApp
                ChatViewModel(app.container.chatRepository)
            }
        }
    }
}
