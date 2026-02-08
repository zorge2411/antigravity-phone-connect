package com.antigravity.phoneconnect.data.repository

import com.antigravity.phoneconnect.data.api.ApiService
import com.antigravity.phoneconnect.data.api.WebSocketManager
import com.antigravity.phoneconnect.data.model.AppState
import com.antigravity.phoneconnect.data.model.ConnectionState
import kotlinx.coroutines.flow.StateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing chat data and API calls.
 * Provides a single source of truth for chat-related data.
 */
@Singleton
class ChatRepository @Inject constructor(
    private val apiService: ApiService,
    private val webSocketManager: WebSocketManager
) {
    /**
     * Connection state from WebSocket manager.
     */
    val connectionState: StateFlow<ConnectionState> = webSocketManager.connectionState

    /**
     * Snapshot HTML from WebSocket manager.
     */
    val snapshotHtml: StateFlow<String> = webSocketManager.snapshotHtml

    /**
     * Connect to the server via WebSocket.
     */
    fun connect(serverUrl: String, cookie: String? = null) {
        webSocketManager.connect(serverUrl, cookie)
    }

    /**
     * Disconnect from the server.
     */
    fun disconnect() {
        webSocketManager.disconnect()
    }

    /**
     * Send a message to Antigravity.
     */
    suspend fun sendMessage(message: String, cookie: String? = null): Result<Unit> {
        return safeCall {
            val json = """{"message":${message.jsonEncode()}}"""
            val body = json.toRequestBody("application/json".toMediaType())
            apiService.sendMessage(body, cookie)
        }
    }

    /**
     * Helper function to execute API calls and wrap the result.
     */
    private suspend fun <T> safeCall(
        retries: Int = 0,
        call: suspend () -> retrofit2.Response<T>
    ): Result<T> {
        var currentRetry = 0
        while (true) {
            try {
                val response = call()
                if (response.isSuccessful) {
                    val body = response.body()
                    return if (body != null || response.code() == 204 || response.code() == 200) {
                        @Suppress("UNCHECKED_CAST")
                        Result.success(body as T)
                    } else {
                        Result.failure(Exception("Empty response body"))
                    }
                } else {
                    if (currentRetry < retries) {
                        currentRetry++
                        kotlinx.coroutines.delay(1000L * currentRetry)
                        continue
                    }
                    return Result.failure(Exception("API Error: ${response.code()} ${response.message()}"))
                }
            } catch (e: Exception) {
                if (currentRetry < retries) {
                    currentRetry++
                    kotlinx.coroutines.delay(1000L * currentRetry)
                    continue
                }
                return Result.failure(e)
            }
        }
    }

    /**
     * Helper function to encode a string as JSON.
     */
    private fun String.jsonEncode(): String {
        return buildString {
            append('"')
            for (char in this@jsonEncode) {
                when (char) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(char)
                }
            }
            append('"')
        }
    }

    /**
     * Change the AI mode.
     */
    suspend fun setMode(mode: String, cookie: String? = null): Result<Unit> {
        return safeCall {
            val json = """{"mode":"$mode"}"""
            val body = json.toRequestBody("application/json".toMediaType())
            apiService.setMode(body, cookie)
        }
    }

    /**
     * Change the AI model.
     */
    suspend fun setModel(model: String, cookie: String? = null): Result<Unit> {
        return safeCall {
            val json = """{"model":"$model"}"""
            val body = json.toRequestBody("application/json".toMediaType())
            apiService.setModel(body, cookie)
        }
    }

    /**
     * Stop the current generation.
     */
    suspend fun stopGeneration(cookie: String? = null): Result<Unit> {
        return safeCall { apiService.stopGeneration(cookie) }
    }

    /**
     * Start a new chat session.
     */
    suspend fun newChat(cookie: String? = null): Result<Unit> {
        return safeCall { apiService.newChat(cookie) }
    }

    /**
     * Select a specific conversation.
     */
    suspend fun selectChat(chatId: String, cookie: String? = null): Result<Unit> {
        return safeCall {
            val json = """{"chatId":"$chatId"}"""
            val body = json.toRequestBody("application/json".toMediaType())
            apiService.selectChat(body, cookie)
        }
    }

    /**
     * Sync scroll position to desktop.
     */
    suspend fun remoteScroll(y: Int, cookie: String? = null): Result<Unit> {
        return safeCall {
            val json = """{"y":$y}"""
            val body = json.toRequestBody("application/json".toMediaType())
            apiService.remoteScroll(body, cookie)
        }
    }

    /**
     * Get the current app state.
     */
    suspend fun getAppState(cookie: String? = null): Result<AppState> {
        return safeCall(retries = 3) { apiService.getAppState(cookie) }
    }

    /**
     * Get the chat history.
     */
    suspend fun getChatHistory(cookie: String? = null): Result<String> {
        return try {
            val response = apiService.getChatHistory(cookie)
            if (response.isSuccessful) {
                Result.success(response.body()?.string() ?: "")
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Check server health.
     */
    suspend fun getHealth(): Result<Unit> {
        return safeCall { apiService.getHealth() }.map { Unit }
    }
}
