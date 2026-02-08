# Phase 4 Research: AI Controls

## AppState Synchronization

The Antigravity server maintains the current AI mode and model. The mobile app needs to stay in sync.

- **Polling vs. Reactive:** Since snapshots are already sent via WebSocket, we should ideally get state updates there. However, the current WebSocket implementation mainly sends HTML snapshots.
- **Strategy:** Fetch `AppState` on initialization and after any "Write" operation (`setMode`, `setModel`, `newChat`). This ensures the UI is consistent with the server.

## Mode & Model Controls

- **Mode:** Binary choice between "Fast" and "Planning".
- **Model:** A dynamic list of strings. We'll start with common ones (GPT-4o, Claude-3.5-Sonnet) but aim to fetch them from the server.

## Session Management

- **New Chat:** Clears the current session on the server.
- **Chat History:** Fetches a list of previous conversations.
- **Select Chat:** Switches the active session. This requires a new UI component (likely a Navigation Drawer or a separate screen).

## Implementation Path

1. Add `ChatHistoryItem` and `AppState` UI models.
2. Expand `ChatUiState` to hold these values.
3. Implement a "Tools" sub-header in the Chat UI for quick access to Mode/Model.
4. Add a `ModalNavigationDrawer` for chat history.
