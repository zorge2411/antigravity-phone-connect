---
phase: 10
plan: fix-release-assets
wave: 2
gap_closure: true
---

# Fix: Release Assets (Icons & Splash)

## Problem

The app still uses the default Android "green droid" launcher icon. This makes it feel unprofessional and incomplete for Milestone 1.

## Root Cause

Deferred during initial development to focus on functionality.

## Tasks

<task type="manual">
  <name>Generate App Icons</name>
  <files>
    <file>d:\Antigravity\antigravity_phone_chat\android\app\src\main\res\mipmap-*</file>
  </files>
  <action>
    - Use the provided brand assets to generate Adaptive Icons (Foreground/Background).
    - Update `AndroidManifest.xml` to point to the new icon resource.
  </action>
  <verify>
    - Build the APK and verify the new icon appears on the launcher and in the task switcher.
  </verify>
  <done>
    Custom Antigravity icon is visible on the device.
  </done>
</task>
