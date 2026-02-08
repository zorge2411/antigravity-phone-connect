package com.antigravity.phoneconnect.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.phoneconnect.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the chat screen.
 * Handles chat operations and connection state.
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var lastRemoteScrollTime = 0L
    private val scrollThrottleMs = 200L

    init {
        observeConnectionState()
        observeSnapshotUpdates()
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            chatRepository.connectionState.collect { state ->
                _uiState.value = _uiState.value.copy(connectionState = state)
            }
        }
    }

    private fun observeSnapshotUpdates() {
        viewModelScope.launch {
            chatRepository.snapshotHtml.collect { html ->
                val shouldScroll = _uiState.value.isAtBottom
                _uiState.value = _uiState.value.copy(
                    snapshotHtml = html,
                    autoScrollToBottom = shouldScroll
                )
            }
        }
    }

    fun onScrollUpdate(y: Int, height: Int) {
        val screenHeight = 2000 // Approximate, should be passed or detected
        val isAtBottom = y + screenHeight >= height - 100
        
        _uiState.value = _uiState.value.copy(
            isAtBottom = isAtBottom,
            autoScrollToBottom = false // Reset after update
        )

        // Throttle remote scroll sync
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastRemoteScrollTime > scrollThrottleMs) {
            lastRemoteScrollTime = currentTime
            viewModelScope.launch {
                chatRepository.remoteScroll(y)
            }
        }
    }

    fun onAutoScrollComplete() {
        _uiState.value = _uiState.value.copy(autoScrollToBottom = false)
    }

    fun sendMessage(message: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true)
            val result = chatRepository.sendMessage(message)
            _uiState.value = _uiState.value.copy(isSending = false)

            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = result.exceptionOrNull()?.message,
                    showError = true
                )
            }
        }
    }

    fun setMode(mode: String) {
        viewModelScope.launch {
            chatRepository.setMode(mode)
        }
    }

    fun setModel(model: String) {
        viewModelScope.launch {
            chatRepository.setModel(model)
        }
    }

    fun stopGeneration() {
        viewModelScope.launch {
            chatRepository.stopGeneration()
        }
    }

    fun newChat() {
        viewModelScope.launch {
            chatRepository.newChat()
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(showError = false)
    }

    fun disconnect() {
        chatRepository.disconnect()
    }
}

/**
 * UI state for the chat screen.
 */
data class ChatUiState(
    val connectionState: com.antigravity.phoneconnect.data.model.ConnectionState = com.antigravity.phoneconnect.data.model.ConnectionState.Disconnected,
    val snapshotHtml: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val showError: Boolean = false,
    val isAtBottom: Boolean = true,
    val autoScrollToBottom: Boolean = false
)
