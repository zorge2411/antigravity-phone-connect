---
phase: 5
plan: 1
wave: 1
---

# Plan 5.1: Share Intent & Routing

## Objective

Implement system-level sharing support to send text/links to Antigravity.

## Context

- d:/Antigravity/antigravity_phone_chat/android/app/src/main/AndroidManifest.xml
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/MainActivity.kt
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/navigation/NavGraph.kt

## Tasks

<task type="auto">
  <name>Register Share Intent Filter</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/AndroidManifest.xml</files>
  <action>
    - Add intent-filter for `android.intent.action.SEND` with mimeType `text/plain`.
  </action>
  <verify>Check manifest for the new intent-filter.</verify>
  <done>The app appears in the system "Share" menu.</done>
</task>

<task type="auto">
  <name>Route Shared Text via NavGraph</name>
  <files>
    - d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/navigation/NavGraph.kt
    - d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/MainActivity.kt
  </files>
  <action>
    - Update `chat` route in `NavGraph.kt` to accept an optional `initialMessage` argument.
    - Extract intent data in `MainActivity.kt` and pass it to the navController.
  </action>
  <verify>Check for intent handling in MainActivity and route definition in NavGraph.</verify>
  <done>Shared text is successfully passed into the ChatScreen.</done>
</task>

## Success Criteria

- [ ] Sharing text from another app pre-fills the message input in Antigravity Chat.
