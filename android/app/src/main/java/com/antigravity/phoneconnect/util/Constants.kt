package com.antigravity.phoneconnect.util

/**
 * Application constants.
 */
object Constants {

    /**
     * Default server URL.
     */
    const val DEFAULT_SERVER_URL = "http://192.168.1.100:3000"

    /**
     * WebSocket endpoint path.
     */
    const val WEBSOCKET_PATH = "/ws"

    /**
     * Snapshot polling interval in milliseconds.
     */
    const val SNAPSHOT_POLL_INTERVAL = 1000L

    /**
     * Connection timeout in milliseconds.
     */
    const val CONNECTION_TIMEOUT = 30000L

    /**
     * Reconnection delay in milliseconds.
     */
    const val RECONNECT_DELAY = 5000L

    /**
     * Maximum reconnection attempts.
     */
    const val MAX_RECONNECT_ATTEMPTS = 10

    /**
     * Scroll lock duration in milliseconds.
     */
    const val SCROLL_LOCK_DURATION = 3000L

    /**
     * DataStore preference keys.
     */
    object Preferences {
        const val SERVER_URL = "server_url"
        const val AUTH_COOKIE = "auth_cookie"
        const val REMEMBER_SERVER = "remember_server"
    }

    /**
     * AI modes.
     */
    object Mode {
        const val FAST = "Fast"
        const val PLANNING = "Planning"
    }
}
