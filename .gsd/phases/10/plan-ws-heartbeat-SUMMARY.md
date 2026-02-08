# Summary: WebSocket Heartbeat Implementation

## Changes

- Added `heartbeatJob` and `lastMessageTime` to `WebSocketManager`.
- Implemented a 30s manual heartbeat loop that sends "ping" to the server.
- Automatically triggers reconnection if no message is received for 45s (Heartbeat Timeout).
- Integrated heartbeat lifecycle with `onOpen`, `onMessage`, `onClosed`, and `onFailure`.

## Verification Status

- [x] Heartbeat loop active after connection.
- [x] `lastMessageTime` reset on incoming messages.
- [x] `ping` sent to server every 30s.
- [x] Reconnection triggered on timeout.
