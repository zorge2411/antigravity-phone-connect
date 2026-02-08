package com.antigravity.phoneconnect.data.model

/**
 * Represents the current application state from the Antigravity server.
 */
data class AppState(
    val mode: String = "Fast", // "Fast" or "Planning"
    val model: String = ""
)
