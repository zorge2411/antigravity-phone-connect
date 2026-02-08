package com.antigravity.phoneconnect.data.api

import com.antigravity.phoneconnect.data.model.AppState
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit API service for Antigravity Phone Connect.
 * Defines all REST API endpoints.
 */
interface ApiService {

    /**
     * Fetch the latest HTML/CSS snapshot from the server.
     */
    @GET("snapshot")
    suspend fun getSnapshot(): Response<ResponseBody>

    /**
     * Send a message to Antigravity.
     */
    @POST("send")
    suspend fun sendMessage(
        @Body body: RequestBody,
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Change the AI mode (Fast/Planning).
     */
    @POST("set-mode")
    suspend fun setMode(
        @Body body: RequestBody,
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Change the AI model.
     */
    @POST("set-model")
    suspend fun setModel(
        @Body body: RequestBody,
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Stop the current generation.
     */
    @POST("stop")
    suspend fun stopGeneration(
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Start a new chat session.
     */
    @POST("new-chat")
    suspend fun newChat(
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Get the chat history (conversation list).
     */
    @GET("chat-history")
    suspend fun getChatHistory(
        @Header("Cookie") cookie: String? = null
    ): Response<ResponseBody>

    /**
     * Select a specific conversation.
     */
    @POST("select-chat")
    suspend fun selectChat(
        @Body body: RequestBody,
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Sync scroll position to desktop.
     */
    @POST("remote-scroll")
    suspend fun remoteScroll(
        @Body body: RequestBody,
        @Header("Cookie") cookie: String? = null
    ): Response<Unit>

    /**
     * Get the current app state (mode and model).
     */
    @GET("app-state")
    suspend fun getAppState(
        @Header("Cookie") cookie: String? = null
    ): Response<AppState>

    /**
     * Check server health and CDP connection state.
     */
    @GET("health")
    suspend fun getHealth(): Response<ResponseBody>
}
