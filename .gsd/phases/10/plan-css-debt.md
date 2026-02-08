---
phase: 10
plan: fix-css-debt
wave: 1
gap_closure: true
---

# Fix: CSS Externalization

## Problem

`MOBILE_CSS` is currently a hardcoded multiline string in `ChatWebView.kt`. This is difficult to maintain, syntax-highlight, or theme dynamically.

## Root Cause

Quick implementation during Phase 2/3.

## Tasks

<task type="auto">
  <name>Externalize CSS to Assets</name>
  <files>
    <file>d:\Antigravity\antigravity_phone_chat\android\app\src\main\java\com\antigravity\phoneconnect\ui\screens\chat\ChatWebView.kt</file>
    <file>d:\Antigravity\antigravity_phone_chat\android\app\src\main\assets\mobile_overrides.css</file>
  </files>
  <action>
    - Create `src/main/assets/mobile_overrides.css`.
    - Move `MOBILE_CSS` content to the new file.
    - Update `ChatWebView.kt` to load this file from assets at runtime and inject it.
  </action>
  <verify>
    - Verify that the chat UI still maintains its mobile styling (bubbles, hidden sidebars) after the move.
  </verify>
  <done>
    Hardcoded CSS string is removed from Kotlin code.
  </done>
</task>
