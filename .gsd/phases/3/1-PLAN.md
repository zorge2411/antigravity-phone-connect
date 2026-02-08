---
phase: 3
plan: 1
wave: 1
---

# Plan 3.1: WebView Enhancement

## Objective

Enhance `ChatWebView` with CSS injection for mobile styling and a `JavascriptInterface` for scroll event tracking.

## Context

- .gsd/SPEC.md
- d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatWebView.kt

## Tasks

<task type="auto">
  <name>Implement CSS Injection</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatWebView.kt</files>
  <action>
    Define a `MOBILE_CSS` string that hides sidebars, headers, and footer in Antigravity.
    - Inject this CSS into the WebView using `evaluateJavascript` on `onPageFinished`.
  </action>
  <verify>Check code for CSS injection logic in WebViewClient.</verify>
  <done>WebView renders snapshots without desktop-specific UI elements.</done>
</task>

<task type="auto">
  <name>Add JavascriptInterface Bridge</name>
  <files>d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatWebView.kt</files>
  <action>
    Create a `ChatScrollBridge` class with a `@JavascriptInterface` method: `onScroll(y: Int, height: Int)`.
    - Add this bridge to the WebView using `addJavascriptInterface`.
  </action>
  <verify>Check for `addJavascriptInterface` and bridge class definition.</verify>
  <done>WebView scroll events are captured in Kotlin code.</done>
</task>

## Success Criteria

- [ ] Antigravity snapshots are visually optimized for mobile.
- [ ] Scroll events are successfully bridged to Kotlin.
