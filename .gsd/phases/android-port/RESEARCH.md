---
phase: android-port
level: 2
researched_at: 2026-02-07
---

# Phase Android Port Research

## Questions Investigated

1. What is the best architectural approach for an Android app port?
2. What technology stack should be used?
3. How should the app handle the existing server backend?
4. What are the key challenges and risks?

## Findings

### Approach Comparison

#### Option 1: WebView Wrapper (Quickest)

**Description:** Wrap the existing web interface in an Android WebView component.

**Pros:**

- Minimal development time (1-2 days)
- Reuses 100% of existing web interface
- No backend changes required
- Easy to maintain (single codebase)

**Cons:**

- WebView performance overhead
- Limited native features (notifications, background sync)
- No offline capabilities
- WebView-specific bugs and limitations
- Poorer user experience compared to native

**Use Case:** Quick prototype or MVP, not production-ready

---

#### Option 2: Native Android with WebSocket API (Recommended)

**Description:** Build a native Android app using Kotlin that connects to the existing Node.js server via WebSocket and REST API.

**Pros:**

- Native performance and battery efficiency
- Full access to Android features (notifications, foreground service, background sync)
- Better UX with native UI components
- Can add features not possible in WebView
- Professional app store quality

**Cons:**

- More development effort (2-3 weeks)
- Requires maintaining separate codebase
- Need to handle SSL certificate validation for self-signed certs

**Use Case:** Production-ready mobile app

---

#### Option 3: Cross-Platform (React Native/Flutter)

**Description:** Use React Native or Flutter to build apps for both Android and iOS.

**Pros:**

- Single codebase for both platforms
- Native performance (near-native)
- Large ecosystem and community
- Hot reload for faster development

**Cons:**

- Learning curve if team unfamiliar
- Some platform-specific features require native modules
- Larger app bundle size
- More complex build process

**Use Case:** If iOS support is planned in the future

---

### Technology Stack Recommendation (Native Android)

**Language:** Kotlin (modern, null-safe, Google-recommended)

**UI Framework:** Jetpack Compose (modern declarative UI, better than XML)

**Networking:**

- OkHttp (WebSocket + REST) - Industry standard, reliable
- Retrofit (REST API) - Type-safe API calls

**Async:** Coroutines + Flow (Kotlin's async primitives)

**Dependency Injection:** Hilt (Google's DI framework)

**Image Loading:** Coil (Kotlin-first, Compose-friendly)

**Architecture:** MVVM with Jetpack ViewModel

---

### Backend Integration Strategy

**No Changes Required to Existing Server:**

- The existing [`server.js`](server.js) already provides REST API and WebSocket
- All endpoints are compatible with mobile clients
- No need to modify backend code

**Key Endpoints to Use:**

- `GET /snapshot` - Fetch chat HTML/CSS
- `POST /send` - Send messages
- `POST /set-mode` - Change mode
- `POST /set-model` - Change model
- `POST /stop` - Stop generation
- `POST /new-chat` - Start new chat
- `GET /chat-history` - Get conversation list
- `POST /select-chat` - Switch conversation
- `POST /remote-scroll` - Sync scroll to desktop
- `GET /app-state` - Get current mode/model
- `WebSocket` - Real-time updates

**HTML Rendering Strategy:**

- Use Android WebView for rendering captured HTML/CSS
- WebView is necessary because Antigravity's HTML is complex and dynamic
- Apply CSS overrides for mobile optimization (similar to [`app.js`](public/js/app.js))

---

### SSL Certificate Handling

**Challenge:** Self-signed certificates cause SSL errors in Android.

**Solutions:**

1. **Development:** Create custom TrustManager that accepts all certificates

   ```kotlin
   val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
       override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
       override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
       override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
   })
   ```

2. **Production:** Guide users to install the self-signed certificate as a trusted CA
   - Provide instructions in the app
   - Or use a proper CA-signed certificate (Let's Encrypt with DNS challenge)

---

### Background Service Requirements

**Foreground Service:** Required to keep WebSocket connection alive when app is in background.

**Implementation:**

- Create `ChatForegroundService` with persistent notification
- Service manages WebSocket connection
- Shows "Antigravity Connected" notification
- Handles reconnection logic

**Permissions Needed:**

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

---

## Decisions Made

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Architecture | Native Android (Kotlin + Jetpack Compose) | Best performance, full Android features, professional quality |
| Backend Integration | Use existing server unchanged | Server already provides all needed APIs |
| HTML Rendering | Android WebView | Antigravity HTML is too complex to parse natively |
| SSL Handling | Custom TrustManager for dev, CA cert for prod | Balances development ease with production security |
| Background Connection | Foreground Service | Required to keep WebSocket alive |

---

## Patterns to Follow

### WebSocket Connection Management

- Centralized WebSocket manager with reconnection logic
- Exponential backoff for reconnection attempts
- Heartbeat/ping to detect connection health

### MVVM Architecture

- ViewModel holds UI state and business logic
- Repository pattern for data layer (API + WebSocket)
- Single source of truth for state

### Coroutines for Async

- Use `viewModelScope.launch` for ViewModel coroutines
- Use `Flow` for state streams (connection state, snapshots)
- Proper coroutine cancellation to prevent leaks

### Jetpack Compose UI

- Declarative UI with state hoisting
- Composable functions for reusable components
- Material 3 design system

---

## Anti-Patterns to Avoid

- **Blocking the main thread:** All network calls must be off-main-thread
- **Leaking coroutines:** Always use proper scopes and cancellation
- **Hardcoded URLs:** Use BuildConfig for server URL configuration
- **Ignoring SSL errors in production:** Only allow self-signed certs in debug builds
- **Not handling configuration changes:** ViewModel survives screen rotations
- **WebView without JavaScript:** Must enable JavaScript for HTML rendering

---

## Dependencies Identified

| Package | Version | Purpose |
|---------|---------|---------|
| OkHttp | 4.12.0 | WebSocket and HTTP client |
| Retrofit | 2.9.0 | Type-safe REST API calls |
| Kotlin Coroutines | 1.7.3 | Async programming |
| Jetpack Compose BOM | 2024.01.00 | Modern UI framework |
| Hilt | 2.48 | Dependency injection |
| Coil | 2.5.0 | Image loading |
| Material 3 | - | Design system |

---

## Risks

| Risk | Mitigation |
|-------|------------|
| Self-signed SSL certificates rejected by Android | Custom TrustManager for dev, provide CA cert installation guide for prod |
| WebSocket connection drops frequently | Implement exponential backoff reconnection, heartbeat ping |
| WebView performance issues with large HTML | Optimize CSS, lazy-load content, consider virtualization |
| Background service killed by Android OS | Use foreground service with persistent notification |
| Antigravity UI changes break HTML rendering | Use WebView (flexible), not native parsing |
| Server IP changes (dynamic IP) | Allow user to configure server URL, support QR code scanning |

---

## Ready for Planning

- [x] Questions answered
- [x] Approach selected (Native Android with Kotlin + Jetpack Compose)
- [x] Dependencies identified
- [x] Risks documented
- [x] Backend integration strategy defined

---

## Development Roadmap Estimate

| Phase | Tasks | Duration |
|-------|-------|----------|
| 1 | Project setup, dependencies, basic UI | 2-3 days |
| 2 | WebSocket connection, API integration | 3-4 days |
| 3 | Chat rendering, message sending | 3-4 days |
| 4 | Mode switching, model selection | 2-3 days |
| 5 | Authentication, SSL handling | 2-3 days |
| 6 | Background service, notifications | 2-3 days |
| 7 | Testing, polish, release | 3-4 days |

**Total:** ~17-24 days for a complete native app

---

## Next Steps

1. Create Android Studio project with Kotlin and Jetpack Compose
2. Implement WebSocket connection to existing server
3. Build UI with Jetpack Compose
4. Add authentication and SSL handling
5. Test with real Antigravity sessions
6. Prepare for Play Store release
