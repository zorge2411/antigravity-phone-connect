---
phase: 7
plan: 2
wave: 2
depends_on: [1]
---

# Plan 7.2: Dynamic Notification with Connection Status

## Objective

Update the foreground service notification to reflect the current WebSocket connection state in real-time. Users should see at a glance whether they're connected, connecting, or disconnected.

## Context

- `android/app/src/main/java/com/antigravity/phoneconnect/service/ChatForegroundService.kt`
- `android/app/src/main/java/com/antigravity/phoneconnect/data/model/ConnectionState.kt`
- `android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt`

## Tasks

<task type="auto">
  <name>Observe connection state and update notification</name>
  <files>
    android/app/src/main/java/com/antigravity/phoneconnect/service/ChatForegroundService.kt
    android/app/src/main/res/values/strings.xml
  </files>
  <action>
    1. Create a `CoroutineScope` in the service with `SupervisorJob()`
    2. In `onStartCommand`, launch a coroutine collecting `webSocketManager.connectionState`
    3. For each state change, call `updateNotification(state)` to rebuild the notification
    4. Use `notificationManager.notify(NOTIFICATION_ID, notification)` to update in place

    **Notification text mapping:**
    | ConnectionState | Notification Text | Color Hint |
    |-----------------|-------------------|------------|
    | Connected | "Connected to Antigravity" | ✅ |
    | Connecting | "Connecting..." | ⏳ |
    | Disconnected | "Disconnected" | ❌ |
    | Error | "Connection error: {msg}" | ⚠️ |
    
    5. Add string resources for each state:
       - `notification_state_connected`
       - `notification_state_connecting`
       - `notification_state_disconnected`
       - `notification_state_error`
    
    **Avoid:**
    - Updating notification too frequently (debounce if needed)
    - Blocking the main thread with notification updates
  </action>
  <verify>./gradlew :app:compileDebugKotlin</verify>
  <done>Notification updates dynamically based on WebSocket connection state</done>
</task>

<task type="auto">
  <name>Add disconnect action to notification</name>
  <files>
    android/app/src/main/java/com/antigravity/phoneconnect/service/ChatForegroundService.kt
  </files>
  <action>
    1. Create a PendingIntent for ACTION_STOP_CONNECTION
    2. Add a "Disconnect" action button to the notification using `addAction()`
    3. Handle ACTION_STOP_CONNECTION in `onStartCommand`:
       - Call `webSocketManager.disconnect()`
       - Call `stopSelf()` to terminate the service

    **Why:**
    - Gives users quick access to disconnect without opening the app
    - Standard pattern for foreground services with user-controlled lifecycle
  </action>
  <verify>./gradlew :app:compileDebugKotlin</verify>
  <done>Notification has a "Disconnect" action that terminates the connection and service</done>
</task>

<task type="checkpoint:human-verify">
  <name>Test notification updates</name>
  <files>N/A</files>
  <action>
    1. Build and install the app on a device
    2. Login and observe the notification appearing with "Connected" status
    3. Turn on airplane mode and verify notification changes to "Disconnected" or "Connecting"
    4. Turn off airplane mode and verify reconnection and "Connected" status
    5. Tap "Disconnect" action and verify service terminates
  </action>
  <verify>Manual observation</verify>
  <done>User confirms notification reflects connection state correctly</done>
</task>

## Success Criteria

- [ ] Build passes without errors
- [ ] Notification text changes based on connection state
- [ ] Disconnect action button works correctly
- [ ] User verifies behavior on a real device
