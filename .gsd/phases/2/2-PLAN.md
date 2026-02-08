---
phase: 2
plan: 2
wave: 1
---

# Plan 2.2: Repository and API Integration

## Objective

Finalize the Repository pattern and integrate all REST API endpoints for full session control.

## Context

- .gsd/SPEC.md
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/api/ApiService.kt

## Tasks

<task type="auto">
  <name>Finalize Repository Methods</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt</files>
  <action>
    Complete all methods in `ChatRepository` to wrap `ApiService` calls.
    - Ensure `sendMessage`, `setMode`, `setModel`, `stopGeneration`, `newChat`, and `getAppState` are correctly implemented.
    - Use the provided `ApiService` via constructor injection.
  </action>
  <verify>Check `ChatRepository` for implementation of all session control methods.</verify>
  <done>ChatRepository provides a unified API for the UI to interact with all server endpoints.</done>
</task>

<task type="auto">
  <name>Implement API Retry Logic</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt</files>
  <action>
    Add basic retry logic for critical REST API calls (e.g., fetching initial state) using Coroutines `retry` or similar delay-based approach.
  </action>
  <verify>Check for retry loop/logic in Repository methods.</verify>
  <done>Critical API calls have primitive retry-on-failure behavior.</done>
</task>

## Success Criteria

- [ ] ChatRepository exposes all necessary session control functions.
- [ ] API calls are wrapped in robust Error/Result handling.
