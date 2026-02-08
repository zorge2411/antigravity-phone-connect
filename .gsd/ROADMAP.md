# ROADMAP.md

> **Current Milestone**: v1.0 - Native Android App
> **Goal**: Build a production-ready native Android app for Antigravity Phone Connect

## Must-Haves

- [x] Native Android app with Kotlin and Jetpack Compose
- [x] WebSocket connection to existing server
- [x] Real-time chat mirroring from Antigravity
- [x] Message sending and AI control from phone
- [ ] Background connection with foreground service (Partial)
- [x] SSL certificate handling for self-signed certs
- [ ] Ready for Google Play Store release

## Phases

### Phase 1: Project Foundation

**Status**: ✅ Completed
**Objective**: Set up Android project with dependencies and basic UI structure

---

### Phase 2: Network Layer

**Status**: ✅ Completed
**Objective**: Implement WebSocket and REST API integration

---

### Phase 3: Chat Interface

**Status**: ✅ Completed
**Objective**: Build chat display and message sending functionality

---

### Phase 4: AI Controls

**Status**: ✅ Completed
**Objective**: Add mode switching, model selection, and generation control

---

### Phase 5: Refinement & Mobile Native

**Status**: ✅ Completed
**Objective**: Enhance native integration and initial UI polish

**Tasks**:

- [x] Implement Share Intent support
- [x] Add "AI is working" activity feedback
- [x] Optimize mobile message bubble CSS
- [x] Handle deep routing for shared text

---

### Phase 6: Authentication & Security (Gap Closure)

**Status**: ✅ Completed
**Objective**: Secure the connection and fix login UI/UX

**Tasks**:

- [x] Fix login screen UI/UX (Native Polish - Material3)
- [x] Implement session management (DataStore Persistence)
- [x] Add Magic Link support (Deep Link auto-auth)
- [ ] Implement LAN auto-exemption logic (Deferred to Phase 8)
- [ ] Add certificate installation guide for production

---

### Phase 7: Background Service (Gap Closure)

**Status**: 🟡 Technical Debt (Gap)
**Objective**: Harden background persistence and lifecycle

**Tasks**:

- [x] Create foreground service with persistent notification
- [ ] Implement robust WebSocket lifecycle management
- [ ] Add connection status monitoring in notification
- [ ] Implement reconnection with exponential backoff
- [x] Add heartbeat/ping mechanism (Closed in Phase 10)

---

### Phase 8: Polish, Testing & Release

**Status**: ⬜ Not Started
**Objective**: Final stability checks and Play Store submission

**Tasks**:

- [ ] Add automated UI tests (Compose baseline)
- [ ] Refactor hardcoded CSS/Logic (from Audit)
- [ ] Create app icons and screenshots
- [ ] Write store listing description
- [ ] Implement privacy policy
- [ ] Submit to Google Play Store

---

### Phase 9: Onboarding & UX Refinement (Gap Closure)

**Status**: ✅ Completed
**Objective**: Zero-config discovery and frictionless installation

**Tasks**:

- [x] Implement mDNS Service Discovery (Server-side)
- [x] Add Server Discovery to Android Login UI
- [x] Implement Standalone Server Packaging (SEA)
- [x] Add In-App Update checks for Android
- [ ] Implement Pairing Code alternative for Auth (Deferred)

---

### Phase 10: Gap Closure & Stabilization

**Status**: ✅ Complete
**Objective**: Address critical stability and debt items from Milestone 1 audit

**Gaps Closed:**

- [x] WebSocket Heartbeat (ping/pong) -- [SUMMARY](phases/10/plan-ws-heartbeat-SUMMARY.md)
- [x] Externalize hardcoded CSS from `ChatWebView.kt` to assets -- [SUMMARY](phases/10/plan-css-debt-SUMMARY.md)
- [x] Create high-quality app icons and splash screen -- [SUMMARY](phases/10/plan-release-assets-SUMMARY.md)
- [ ] Refactor `WebSocketManager` connection state logic (Optional / Polish)
