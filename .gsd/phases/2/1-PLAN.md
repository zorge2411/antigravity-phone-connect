---
phase: 2
plan: 1
wave: 1
---

# Plan 2.1: Robust WebSocket Reconnection

## Objective

Implement exponential backoff and lifecycle-aware reconnection logic in `WebSocketManager`.

## Context

- .gsd/SPEC.md
- .gsd/ARCHITECTURE.md
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt

## Tasks

<task type="auto">
  <name>Implement Exponential Backoff</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt</files>
  <action>
    Modify `connect` and `onFailure` to implement a retry mechanism with exponential backoff.
    - Track retry count.
    - Use a maximum delay (e.g., 30 seconds).
    - Ensure a clean reset of retry state upon successful connection.
  </action>
  <verify>Check code for loop/recursion with delay in failure path.</verify>
  <done>WebSocketManager attempts reconnection multiple times with increasing delays upon failure.</done>
</task>

<task type="auto">
  <name>Add Lifecycle Awareness</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt</files>
  <action>
    Add a method or update `disconnect` to ensure all pending reconnection jobs are cancelled.
  </action>
  <verify>Check for Job cancellation in disconnect/cleanup.</verify>
  <done>WebSocketManager does not attempt to reconnect after `disconnect()` is called.</done>
</task>

## Success Criteria

- [ ] WebSocketManager automatically reconnects after server drops.
- [ ] Reconnection delay increases exponentially.
- [ ] No reconnection attempts after explicit disconnect.
