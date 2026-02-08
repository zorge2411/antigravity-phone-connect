# ROADMAP.md

> **Current Milestone**: v1.0 - Native Android App
> **Goal**: Build a production-ready native Android app for Antigravity Phone Connect

## Must-Haves

- [ ] Native Android app with Kotlin and Jetpack Compose
- [ ] WebSocket connection to existing server
- [ ] Real-time chat mirroring from Antigravity
- [ ] Message sending and AI control from phone
- [ ] Background connection with foreground service
- [ ] SSL certificate handling for self-signed certs
- [ ] Ready for Google Play Store release

## Phases

### Phase 1: Project Foundation

**Status**: ✅ Completed
**Objective**: Set up Android project with dependencies and basic UI structure

**Tasks**:

- Create Android Studio project with Kotlin and Jetpack Compose
- Configure build.gradle with required dependencies
- Set up project structure (MVVM architecture)
- Create basic UI shell with navigation
- Implement theme and design system

---

### Phase 2: Network Layer

**Status**: ⬜ Not Started
**Objective**: Implement WebSocket and REST API integration

**Tasks**:

- Create WebSocket manager with reconnection logic
- Implement Retrofit API service for REST endpoints
- Create repository pattern for data layer
- Implement SSL certificate handling (custom TrustManager)
- Add error handling and retry logic

---

### Phase 3: Chat Interface

**Status**: ⬜ Not Started
**Objective**: Build chat display and message sending functionality

**Tasks**:

- Implement WebView for HTML/CSS rendering
- Create chat message list UI
- Implement message input and send functionality
- Add scroll synchronization (phone → desktop)
- Implement smart scroll behavior (user lock protection)

---

### Phase 4: AI Controls

**Status**: ⬜ Not Started
**Objective**: Add mode switching, model selection, and generation control

**Tasks**:

- Implement mode switching (Fast/Planning)
- Implement model selection dropdown
- Add stop generation button
- Implement new chat functionality
- Add chat history browsing

---

### Phase 5: Authentication & Security

**Status**: ⬜ Not Started
**Objective**: Implement login flow and secure connection handling

**Tasks**:

- Create login screen with password input
- Implement session management
- Add Magic Link support (auto-login via URL)
- Implement LAN auto-exemption logic
- Add certificate installation guide for production

---

### Phase 6: Background Service

**Status**: ⬜ Not Started
**Objective**: Implement foreground service for persistent connection

**Tasks**:

- Create foreground service with persistent notification
- Implement WebSocket lifecycle management
- Add connection status monitoring
- Implement reconnection with exponential backoff
- Add heartbeat/ping mechanism

---

### Phase 7: Polish & Testing

**Status**: ⬜ Not Started
**Objective**: Refine UI, fix bugs, and prepare for release

**Tasks**:

- Add loading states and error handling
- Implement pull-to-refresh
- Add settings screen (server URL configuration)
- Test on multiple Android versions
- Performance optimization
- Accessibility improvements

---

### Phase 8: Release Preparation

**Status**: ⬜ Not Started
**Objective**: Prepare app for Google Play Store release

**Tasks**:

- Create app icons and screenshots
- Write store listing description
- Implement privacy policy
- Add in-app rating prompt
- Test release build
- Submit to Google Play Store
