---
phase: 4
plan: 1
wave: 1
---

# Plan 4.1: AI State & Controls

## Objective

Implement mode switching and model selection with server state synchronization.

## Context

- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatViewModel.kt
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatScreen.kt

## Tasks

<task type="auto">
  <name>Enhance ChatViewModel with AppState Sync</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatViewModel.kt</files>
  <action>
    - Add `fetchAppState()` to sync mode and model from `chatRepository.getAppState()`.
    - Update `setMode` and `setModel` to fetch state again on success.
    - Add `currentMode` and `currentModel` to `ChatUiState`.
  </action>
  <verify>Check ViewModel for fetchAppState calls and UI state updates.</verify>
  <done>ViewModel reflects the server's AI state in real-time.</done>
</task>

<task type="auto">
  <name>Implement Control Bar UI</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatScreen.kt</files>
  <action>
    - Add a horizontal row below the TopAppBar.
    - Include a Segmented Button or Toggle for Fast/Planning.
    - Add an Outlined Dropdown or Chip for Model selection.
  </action>
  <verify>Check for new UI components in ChatScreen.</verify>
  <done>User can switch AI modes and models from the chat screen.</done>
</task>

## Success Criteria

- [ ] UI correctly shows the current AI mode and model.
- [ ] Switching mode/model triggers immediate server updates and UI refreshes.
