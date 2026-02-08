---
phase: 10
plan: fix-ws-heartbeat
wave: 1
gap_closure: true
---

# Fix: WebSocket Heartbeat

## Problem

The current `WebSocketManager` relies on TCP/Socket timeouts alone. On some networks (especially mobile), idle connections can be silently dropped by NAT or firewalls without the client knowing, leading to "zombie" connections that don't receive messages but still show as "Connected".

## Root Cause

Lack of an application-level heartbeat (ping/pong) in the `WebSocketManager`.

## Tasks

<task type="auto">
  <name>Implement WebSocket Heartbeat</name>
  <files>
    <file>d:\Antigravity\antigravity_phone_chat\android\app\src\main\java\com\antigravity\phoneconnect\data\api\WebSocketManager.kt</file>
  </files>
  <action>
    - Add a periodic heartbeat loop (every 30 seconds) using a Coroutine.
    - Send a "ping" message if the server supports it, or a simple "HEARTBEAT" text message.
    - Reset the heartbeat timer on every incoming message.
    - Close the connection and trigger reconnection if no message/pong is received within 45 seconds.
  </action>
  <verify>
    - Monitor logcat for heartbeat messages.
    - Manually disable Wi-Fi/Data and verify that the app detects the dead connection within 45s.
  </verify>
  <done>
    Connection is automatically restored or enters Error state if heartbeats fail over an idle period.
  </done>
</task>
