---
phase: 7
plan: 1
wave: 1
---

# Plan 7.1: Integrate WebSocket with Foreground Service

## Objective

Connect `ChatForegroundService` to `WebSocketManager` so the service becomes the owner of the WebSocket lifecycle. Currently the service is a notification-only shell with no actual connection management.

## Context

- `.gsd/SPEC.md`
- `.gsd/ARCHITECTURE.md`
- `android/app/src/main/java/com/antigravity/phoneconnect/service/ChatForegroundService.kt`
- `android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt`
- `android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt`

## Gap Analysis

| Roadmap Task | Status | Notes |
|--------------|--------|-------|
| Foreground service with notification | ✅ Done | `ChatForegroundService.kt` exists |
| Heartbeat/ping mechanism | ✅ Done | `WebSocketManager.kt` L103-119 |
| Exponential backoff reconnection | ✅ Done | `WebSocketManager.kt` L127-136 |
| Robust WebSocket lifecycle management | 🔴 Gap | Service doesn't own WebSocket |
| Connection status in notification | 🔴 Gap | Static notification text |

## Tasks

<task type="auto">
  <name>Inject WebSocketManager into ChatForegroundService</name>
  <files>
    android/app/src/main/java/com/antigravity/phoneconnect/service/ChatForegroundService.kt
  </files>
  <action>
    1. Inject `WebSocketManager` and `ChatRepository` via Hilt `@Inject`
    2. Add ACTION constants for START_CONNECTION and STOP_CONNECTION intents
    3. In `onStartCommand`, read server URL and cookie from intent extras
    4. Call `webSocketManager.connect(url, cookie)` when START_CONNECTION action is received
    5. Call `webSocketManager.disconnect()` in `onDestroy()`

    **Why this approach:**
    - Service becomes the owner of WebSocket lifecycle
    - Connection survives Activity destruction
    - Aligns with Android foreground service best practices
    
    **Avoid:**
    - Starting WebSocket from ViewModel directly (already done, needs migration)
    - Using a bound service pattern (adds complexity without benefit)
  </action>
  <verify>./gradlew :app:compileDebugKotlin</verify>
  <done>ChatForegroundService injects WebSocketManager and initiates connection on START_CONNECTION action</done>
</task>

<task type="auto">
  <name>Update ViewModel and Activity to use service for connection</name>
  <files>
    android/app/src/main/java/com/antigravity/phoneconnect/ui/viewmodel/ChatViewModel.kt
    android/app/src/main/java/com/antigravity/phoneconnect/MainActivity.kt
  </files>
  <action>
    1. Modify login success flow to start foreground service with connection intent
    2. Pass server URL and session cookie via intent extras
    3. Remove direct `chatRepository.connect()` calls from ViewModel (if any)
    4. Keep connection state observation in ViewModel (flows still work)

    **Pattern:**
    ```kotlin
    val intent = Intent(context, ChatForegroundService::class.java).apply {
        action = ChatForegroundService.ACTION_START_CONNECTION
        putExtra(EXTRA_SERVER_URL, serverUrl)
        putExtra(EXTRA_COOKIE, cookie)
    }
    context.startForegroundService(intent)
    ```
  </action>
  <verify>./gradlew :app:compileDebugKotlin</verify>
  <done>Connection lifecycle is initiated via foreground service, not direct repository calls</done>
</task>

## Success Criteria

- [ ] Build passes without errors
- [ ] Service manages WebSocket lifecycle (connect on start, disconnect on destroy)
- [ ] Connection survives Activity recreation
