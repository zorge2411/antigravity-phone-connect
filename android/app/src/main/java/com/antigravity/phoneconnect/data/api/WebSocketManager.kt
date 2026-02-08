package com.antigravity.phoneconnect.data.api

import com.antigravity.phoneconnect.data.model.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.math.pow

/**
 * Manages WebSocket connection to the Antigravity server.
 * Handles connection lifecycle, reconnection logic, and message handling.
 */
@Singleton
class WebSocketManager @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private var webSocket: WebSocket? = null
    private var reconnectionJob: Job? = null
    private var heartbeatJob: Job? = null
    private var lastMessageTime = 0L
    private val scope = CoroutineScope(Dispatchers.IO)

    private var currentUrl: String? = null
    private var currentCookie: String? = null
    private var retryCount = 0

    private val HEARTBEAT_INTERVAL = 30000L // 30s
    private val HEARTBEAT_TIMEOUT = 45000L  // 45s

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _snapshotHtml = MutableStateFlow<String>("")
    val snapshotHtml: StateFlow<String> = _snapshotHtml.asStateFlow()

    /**
     * Connect to the WebSocket server.
     */
    fun connect(serverUrl: String, cookie: String? = null) {
        currentUrl = serverUrl
        currentCookie = cookie
        retryCount = 0
        startConnection()
    }

    private fun startConnection() {
        val url = currentUrl ?: return
        
        _connectionState.value = ConnectionState.Connecting
        stopHeartbeat()

        val request = Request.Builder()
            .url("$url/ws")
            .apply {
                currentCookie?.let { addHeader("Cookie", it) }
            }
            .build()

        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                _connectionState.value = ConnectionState.Connected
                retryCount = 0 // Reset on success
                startHeartbeat()
            }

            override fun onMessage(ws: WebSocket, text: String) {
                lastMessageTime = System.currentTimeMillis()
                _snapshotHtml.value = text
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                ws.close(code, reason)
                _connectionState.value = ConnectionState.Disconnected
                stopHeartbeat()
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                _connectionState.value = ConnectionState.Disconnected
                stopHeartbeat()
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                _connectionState.value = ConnectionState.Error(t.message ?: "Unknown error")
                stopHeartbeat()
                scheduleReconnection()
            }
        })
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        lastMessageTime = System.currentTimeMillis()
        heartbeatJob = scope.launch {
            while (true) {
                delay(HEARTBEAT_INTERVAL)
                val now = System.currentTimeMillis()
                if (now - lastMessageTime > HEARTBEAT_TIMEOUT) {
                    _connectionState.value = ConnectionState.Error("Heartbeat timeout")
                    webSocket?.cancel() // Hard disconnect
                    startConnection()  // Trigger reconnect
                    break
                }
                // Send ping to server
                webSocket?.send("ping")
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    private fun scheduleReconnection() {
        if (reconnectionJob?.isActive == true) return

        reconnectionJob = scope.launch {
            retryCount++
            // Exponential backoff: 2^n seconds, capped at 30s
            val delayMs = min(2.0.pow(retryCount.toDouble()).toLong() * 1000, 30000L)
            delay(delayMs)
            startConnection()
        }
    }

    /**
     * Disconnect from the WebSocket server.
     */
    fun disconnect() {
        _connectionState.value = ConnectionState.Disconnecting
        reconnectionJob?.cancel()
        reconnectionJob = null
        stopHeartbeat()
        webSocket?.close(1000, "Client disconnect")
        webSocket = null
        _connectionState.value = ConnectionState.Disconnected
    }

    /**
     * Send a message through the WebSocket.
     */
    fun sendMessage(message: String) {
        webSocket?.send(message)
    }
}
