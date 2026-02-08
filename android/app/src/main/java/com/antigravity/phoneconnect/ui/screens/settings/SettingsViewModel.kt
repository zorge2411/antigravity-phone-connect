package com.antigravity.phoneconnect.ui.screens.settings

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
 * ViewModel for the settings screen.
 * Handles app configuration and mode/model changes.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadAppState()
    }

    private fun loadAppState() {
        viewModelScope.launch {
            val result = chatRepository.getAppState()
            if (result.isSuccess) {
                val appState = result.getOrNull()
                _uiState.value = _uiState.value.copy(
                    currentMode = appState?.mode ?: "",
                    currentModel = appState?.model ?: ""
                )
            }
        }
    }

    fun setMode(mode: String) {
        viewModelScope.launch {
            chatRepository.setMode(mode)
            _uiState.value = _uiState.value.copy(currentMode = mode)
        }
    }

    fun setModel(model: String) {
        viewModelScope.launch {
            chatRepository.setModel(model)
            _uiState.value = _uiState.value.copy(currentModel = model)
        }
    }

    fun disconnect() {
        chatRepository.disconnect()
    }
}

/**
 * UI state for the settings screen.
 */
data class SettingsUiState(
    val currentMode: String = "",
    val currentModel: String = ""
)
