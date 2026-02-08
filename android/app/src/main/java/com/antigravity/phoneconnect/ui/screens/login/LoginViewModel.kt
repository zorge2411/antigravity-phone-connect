package com.antigravity.phoneconnect.ui.screens.login

import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.phoneconnect.data.repository.ChatRepository
import com.antigravity.phoneconnect.service.ChatForegroundService
import com.antigravity.phoneconnect.util.UpdateManager
import com.antigravity.phoneconnect.data.model.GitHubRelease
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the login screen.
 * Handles connection to the Antigravity server.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val updateManager: UpdateManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val SERVICE_TYPE = "_antigravity._tcp."
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        observeConnectionState()
        loadSavedUrl()
        startDiscovery()
        checkForUpdates()
    }

    private fun checkForUpdates() {
        viewModelScope.launch {
            updateManager.checkForUpdates()
            updateManager.updateAvailable.collect { release ->
                _uiState.value = _uiState.value.copy(updateAvailable = release)
            }
        }
    }

    fun onUpdateClick() {
        _uiState.value.updateAvailable?.let {
            updateManager.openDownloadPage(it)
        }
    }

    private fun startDiscovery() {
        discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {
                _uiState.value = _uiState.value.copy(isSearching = true)
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceType == SERVICE_TYPE) {
                    nsdManager.resolveService(service, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                        override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                            val host = serviceInfo.host.hostAddress
                            val port = serviceInfo.port
                            val name = serviceInfo.serviceName
                            val secure = serviceInfo.attributes["secure"]?.let { String(it) == "true" } ?: false
                            val url = "${if (secure) "https" else "http"}://$host:$port"
                            
                            val discovered = DiscoveredServer(name, url, secure)
                            val currentServers = _uiState.value.discoveredServers.toMutableList()
                            if (currentServers.none { it.url == url }) {
                                currentServers.add(discovered)
                                _uiState.value = _uiState.value.copy(discoveredServers = currentServers)
                            }
                        }
                    })
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                val currentServers = _uiState.value.discoveredServers.filterNot { it.name == service.serviceName }
                _uiState.value = _uiState.value.copy(discoveredServers = currentServers)
            }

            override fun onDiscoveryStopped(regType: String) {
                _uiState.value = _uiState.value.copy(isSearching = false)
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                nsdManager.stopServiceDiscovery(this)
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                nsdManager.stopServiceDiscovery(this)
            }
        }

        nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
    }

    override fun onCleared() {
        super.onCleared()
        discoveryListener?.let { nsdManager.stopServiceDiscovery(it) }
    }

    private fun loadSavedUrl() {
        viewModelScope.launch {
            chatRepository.savedServerUrl.collect { url ->
                if (!url.isNullOrBlank()) {
                    _uiState.value = _uiState.value.copy(serverUrl = url)
                }
            }
        }
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            chatRepository.connectionState.collect { state ->
                when (state) {
                    is com.antigravity.phoneconnect.data.model.ConnectionState.Connected -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSuccess = true,
                            error = null
                        )
                        // Note: In a real scenario, we'd extract the cookie from the response.
                        // For now, we assume the connection was established (possibly using magic link later).
                    }
                    is com.antigravity.phoneconnect.data.model.ConnectionState.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = state.message
                        )
                    }
                    else -> {}
                }
            }
        }
    }

    fun onServerUrlChange(url: String) {
        _uiState.value = _uiState.value.copy(serverUrl = url)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun onLogin() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                val formattedUrl = formatServerUrl(_uiState.value.serverUrl)
                // Save the URL immediately as the user intended to connect here
                chatRepository.saveSession(formattedUrl, null)
                // Start foreground service which owns the WebSocket lifecycle
                ChatForegroundService.startConnection(
                    context,
                    formattedUrl,
                    _uiState.value.password.ifBlank { null }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Connection failed"
                )
            }
        }
    }

    private fun formatServerUrl(url: String): String {
        var formatted = url.trim()
        if (!formatted.startsWith("http://") && !formatted.startsWith("https://")) {
            formatted = "http://$formatted"
        }
        return formatted
    }
}

/**
 * UI state for the login screen.
 */
data class LoginUiState(
    val serverUrl: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val isSearching: Boolean = false,
    val discoveredServers: List<DiscoveredServer> = emptyList(),
    val updateAvailable: GitHubRelease? = null,
    val error: String? = null
)

data class DiscoveredServer(
    val name: String,
    val url: String,
    val isSecure: Boolean
)
