---
phase: 9
level: 2
researched_at: 2026-02-08
---

# Phase 9 Research: User-Friendly Onboarding & Onboarding UX

## Questions Investigated

1. **Service Discovery**: How to auto-discover the bridge server on a local network?
2. **Simplified Install**: Can we provide a standalone server executable?
3. **App Updates**: How to handle frictionless Android app updates without Play Store?
4. **Login Polish**: How to further simplify the authentication handshake?

## Findings

### 📶 Local Service Discovery

**Recommendation**: Implement mDNS (Multicast DNS) / ZeroConf.

- **Server**: Integrate `bonjour-service`. It is a pure JavaScript implementation (modern rewrite of `bonjour`) which avoids native build dependencies (no `node-gyp`).
- **Android**: Use native `NsdManager` (Network Service Discovery). It is the standard, battery-efficient way to browse for services on Android.
- **UX**: The "Server Address" field in the Login Screen will be replaced or supplemented by a "Found Servers" list, making login a one-tap process.

### 📦 Standalone Desktop Server

**Recommendation**: Use Node.js **SEA (Single Executable Applications)**.

- **Findings**: `pkg` is deprecated, and `nexe` had compatibility issues with newer Node versions. SEA is the native Node.js feature (experimental but stable for simple CLI apps) that embeds the script into a Node binary.
- **Benefit**: Users can run `antigravity-bridge.exe` without installing Node.js or runing `npm install`.

### 🔄 Android In-App Updates

**Recommendation**: Direct GitHub Releases Integration.

- **Findings**: `APKUpdater-Library` or a custom Coroutine-based fetcher can check the GitHub Tags API and prompt for manual installation.
- **Benefit**: Users won't have to manually check the repo for new APK versions.

### 🔐 Auth Handshake

**Recommendation**: Pairing Codes.

- **Findings**: If mDNS finds a server but the session isn't authenticated, the server could display a 6-digit code.
- **UX**: Easier than a full password for local-only use cases.

## Decisions Made

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Discovery | `bonjour-service` + `NsdManager` | Zero-config, pure-JS server side, native Android side. |
| Server Packaging| Node.js SEA | Official path forward, no external tool bloat. |
| App Distribution| Custom GitHub Fetcher | Lightweight, avoids unnecessary dependencies. |

## Patterns to Follow

- **Lifecycle Awareness**: Start mDNS discovery in `onStart` and stop in `onStop` to save battery.
- **Error Transparency**: If mDNS fails (common on some routers), fall back gracefully to manual IP entry.

## Anti-Patterns to Avoid

- **Native Node Modules**: Avoid using the `mdns` npm package as it requires C++ compilation which breaks "zero-config" for many users.
- **Continuous Polling**: Do not poll for updates constantly; check once on app launch.

## Risks

- **mDNS Portability**: Some Windows Firewall configurations or public Wi-Fi networks block multicast traffic.
- **SEA Size**: A single executable includes the Node.js runtime, adding ~30-50MB to the server download.

## Ready for Planning

- [x] Questions answered
- [x] Approach selected
- [x] Dependencies identified
