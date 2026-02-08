package com.antigravity.phoneconnect.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represents a single chat session in history.
 */
data class ChatHistoryItem(
    val id: String,
    val title: String,
    @SerializedName("last_message") val lastMessage: String = "",
    val timestamp: Long = 0L
)

/**
 * Wrapper for the chat history response.
 */
data class ChatHistoryResponse(
    val chats: List<ChatHistoryItem>
)
