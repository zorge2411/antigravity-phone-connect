# Phase 2 Research: Network Layer Gaps

## Current State Analysis

- **WebSocketManager:** Basic implementation exists, but lacks robust reconnection logic (exponential backoff) and lifecycle awareness (doesn't stop correctly on clear/destroy).
- **ApiService:** Interface is defined but needs verification of all endpoints against the Node.js server implementation.
- **SSL Handling:** `SSLUtils` has a "trust all" manager, but it's not yet integrated into `WebSocketManager` or `ApiService` via Hilt.
- **Error Handling:** Minimal error handling in the data layer. Needs a consistent `Result` wrapper or similar pattern across the repository.

## Recommendations

1. **Reconnection Logic:** Use OkHttp's built-in features or a custom listener with a Coroutine-based retry mechanism.
2. **DI Integration:** Correctly inject `OkHttpClient` with the custom `SSLSocketFactory` for debug builds.
3. **Repository Pattern:** Refine `ChatRepository` to better handle connection state and synchronization with the UI.

## Implementation Strategy

- **Plan 2.1:** Solidify SSL and DI integration.
- **Plan 2.2:** Implement robust WebSocket reconnection.
- **Plan 2.3:** Finalize Repository and API integration with error handling.
