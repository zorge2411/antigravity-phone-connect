package com.antigravity.phoneconnect.data.model

/**
 * Represents the current connection state to the Antigravity server.
 */
sealed class ConnectionState {
    /**
     * Currently connecting to the server.
     */
    data object Connecting : ConnectionState()

    /**
     * Successfully connected to the server.
     */
    data object Connected : ConnectionState()

    /**
     * Currently disconnecting from the server.
     */
    data object Disconnecting : ConnectionState()

    /**
     * Disconnected from the server.
     */
    data object Disconnected : ConnectionState()

    /**
     * Connection error occurred.
     */
    data class Error(val message: String) : ConnectionState()
}
