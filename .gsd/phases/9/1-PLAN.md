# Phase 9: Onboarding & UX Refinement Plan

This phase aims to eliminate the friction of manual IP entry and Node.js installation, while ensuring the Android app stays up-to-date with minimal effort.

## User Review Required

> [!IMPORTANT]
>
> - **Self-Signed Certificates**: When discovering a server via mDNS, we will still require users to accept the self-signed certificate if they haven't already, unless the server provides a way to export/trust the CA.
> - **Battery Impact**: Service discovery on Android will be scoped strictly to the `LoginScreen` lifecycle to prevent background drain.

## Proposed Changes

### [Component] Node.js Bridge Server

#### [MODIFY] [server.js](file:///d:/Antigravity/antigravity_phone_chat/server.js)

- Integrate `bonjour-service`.
- Advertise `_antigravity._tcp` on the local network.
- Include `hostname` and `priority` in the TXT record.

#### [NEW] [package_server.js](file:///d:/Antigravity/antigravity_phone_chat/package_server.js)

- Script to automate Node.js SEA (Single Executable Application) creation.
- Bundles `server.js` and dependencies into a single binary.

### [Component] Android Client

#### [MODIFY] [LoginViewModel.kt](file:///d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/login/LoginViewModel.kt)

- Add `NsdManager` discovery logic.
- Manage a list of `DiscoveredServer` objects.

#### [MODIFY] [LoginScreen.kt](file:///d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/login/LoginScreen.kt)

- Add a "Discovered Servers" horizontal list or dropdown.
- Auto-fill server address on selection.

#### [NEW] [UpdateManager.kt](file:///d:/Antigravity/antigravity_phone_chat/android/app/src/main/java/com/antigravity/phoneconnect/util/UpdateManager.kt)

- Coroutine-based checker for GitHub Releases API.
- Prompts user to download the latest APK if available.

### [Component] Documentation

#### [MODIFY] [README.md](file:///d:/Antigravity/antigravity_phone_chat/README.md)

- Update "Quick Start" to reflect auto-discovery.
- Add "Standalone Download" links for the portable executable.

## Verification Plan

### Automated Tests

- Server side: Verify that `bonjour-service` correctly broadcasts on the local interface.
- Android side: Unit test the `UpdateManager` with mocked GitHub API responses.

### Manual Verification

- Start the server on one PC, open the app on another device on the same Wi-Fi.
- Verify the server appears in the "Discovered" list.
- Run the SEA packaged executable on a machine without Node.js installed.
