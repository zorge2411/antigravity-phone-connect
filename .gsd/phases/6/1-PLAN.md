---
phase: 6
plan: fix-auth-gap
wave: 1
gap_closure: true
---

# Fix: Authentication & Security Gap

## Problem

The app current allows navigation to the chat screen without a verified session or secure authentication. The login screen is a placeholder with basic UI.

## Root Cause

The development prioritized the core real-time syncing features ("Refinement & Mobile Native") over the security layer, resulting in a roadmap divergence.

## Tasks

<task type="auto">
  <name>Login UI/UX Refinement</name>
  <files>
    - d:\Antigravity\antigravity_phone_chat\android\app\src\main\java\com\antigravity\phoneconnect\ui\screens\login\LoginScreen.kt
  </files>
  <action>Polish the login screen with Material3 aesthetics, better error feedback, and loading states.</action>
  <verify>Visual inspection and manual login test.</verify>
  <done>Screen looks premium and handles error states gracefully.</done>
</task>

<task type="auto">
  <name>Session Persistence</name>
  <files>
    - d:\Antigravity\antigravity_phone_chat\android\app\src\main\java\com\antigravity\phoneconnect\data\repository\ChatRepository.kt
    - d:\Antigravity\antigravity_phone_chat\android\app\src\main\java\com\antigravity\phoneconnect\di\AppModule.kt
  </files>
  <action>Implement secure cookie/token storage using EncryptedSharedPreferences or DataStore. Ensure sessions persist across app restarts.</action>
  <verify>Restart app after login; should skip login screen if session valid.</verify>
  <done>Session persists and auto-logins work.</done>
</task>

<task type="auto">
  <name>Magic Link / Deep Link Support</name>
  <files>
    - d:\Antigravity\antigravity_phone_chat\android\app\src\main\AndroidManifest.xml
    - d:\Antigravity\antigravity_phone_chat\android\app\src\main\java\com\antigravity\phoneconnect\MainActivity.kt
  </files>
  <action>Register intent filter for magic link URLs. Extract token and trigger auto-login flow.</action>
  <verify>Click a magic link URL; app should open and authenticate automatically.</verify>
  <done>Auto-login via link works.</done>
</task>
