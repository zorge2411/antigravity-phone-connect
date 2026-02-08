package com.antigravity.phoneconnect.data.model

/**
 * Data model for a chat message.
 */
data class ChatMessage(
    val id: String,
    val role: String, // "user" or "assistant"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
