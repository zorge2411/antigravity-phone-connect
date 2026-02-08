---
phase: 3
plan: 2
wave: 1
---

# Plan 3.2: Scroll Sync & ViewModel Logic

## Objective

Connect WebView scroll events to the backend via `ChatViewModel` and implement smart auto-scroll.

## Context

- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatViewModel.kt
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt

## Tasks

<task type="auto">
  <name>Implement Scroll Sync Logic</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatViewModel.kt</files>
  <action>
    Implement `onScrollUpdate(y: Int, height: Int)` in `ChatViewModel`.
    - Throttle and send updates to `chatRepository.remoteScroll(y)`.
    - Track "isAtBottom" state to support smart auto-scroll.
  </action>
  <verify>Check ViewModel for scroll update handler and throttling.</verify>
  <done>Phone scroll position is mirrored to the desktop session.</done>
</task>

<task type="checkpoint:decision">
  <name>Verify Smart Scroll Behavior</name>
  <files>No modified files - verification activity</files>
  <action>
    Test that incoming messages auto-scroll to bottom ONLY if the user is already near the bottom.
  </action>
  <verify>Manual visual check.</verify>
  <done>Auto-scroll does not interrupt manual reading of older messages.</done>
</task>

## Success Criteria

- [ ] Scroll synchronization works bi-directionally where possible.
- [ ] Smart scroll behavior is implemented and verified.
