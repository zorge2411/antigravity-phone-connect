# Antigravity Phone Connect - Android App

## Overview

This is the native Android application for Antigravity Phone Connect, providing mobile remote access to Antigravity AI sessions.

## Project Structure

```
android/
├── app/
│   ├── build.gradle.kts          # App-level build configuration
│   ├── proguard-rules.pro        # ProGuard rules
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/antigravity/phoneconnect/
│           │   ├── AntigravityApplication.kt    # Application class with Hilt
│           │   ├── MainActivity.kt              # Main activity
│           │   ├── data/
│           │   │   ├── api/
│           │   │   │   ├── ApiService.kt        # Retrofit API service
│           │   │   │   └── WebSocketManager.kt # WebSocket connection manager
│           │   │   ├── model/
│           │   │   │   ├── AppState.kt         # App state model
│           │   │   │   ├── ChatMessage.kt      # Chat message model
│           │   │   │   └── ConnectionState.kt   # Connection state model (Connecting, Connected, Disconnecting, Disconnected, Error)
│           │   │   └── repository/
│           │   │       └── ChatRepository.kt    # Data repository
│           │   ├── di/
│           │   │   ├── AppModule.kt            # App-level DI module
│           │   │   └── NetworkModule.kt        # Network DI module
│           │   ├── service/
│           │   │   └── ChatForegroundService.kt # Foreground service
│           │   ├── ui/
│           │   │   ├── navigation/
│           │   │   │   └── NavGraph.kt         # Navigation graph
│           │   │   ├── screens/
│           │   │   │   ├── chat/
│           │   │   │   │   ├── ChatScreen.kt   # Chat screen
│           │   │   │   │   ├── ChatViewModel.kt # Chat ViewModel
│           │   │   │   │   ├── ChatWebView.kt   # WebView component
│           │   │   │   │   └── ConnectionStatus.kt # Connection status component
│           │   │   │   ├── login/
│           │   │   │   │   ├── LoginScreen.kt  # Login screen
│           │   │   │   │   └── LoginViewModel.kt # Login ViewModel
│           │   │   │   └── settings/
│           │   │   │       ├── SettingsScreen.kt # Settings screen
│           │   │   │       └── SettingsViewModel.kt # Settings ViewModel
│           │   │   └── theme/
│           │   │       ├── Color.kt             # Color palette
│           │   │       ├── Theme.kt             # Material 3 theme
│           │   │       └── Type.kt             # Typography
│           │   └── util/
│           │       ├── Constants.kt             # App constants
│           │       └── SSLUtils.kt             # SSL certificate utilities
│           └── res/
│               ├── values/
│               │   ├── strings.xml              # String resources
│               │   └── themes.xml              # XML theme
│               └── xml/
│                   ├── backup_rules.xml         # Backup rules
│                   └── data_extraction_rules.xml # Data extraction rules
├── build.gradle.kts                  # Project-level build configuration
├── settings.gradle.kts               # Gradle settings
└── gradle.properties                 # Gradle properties
```

## Technology Stack

- **Language**: Kotlin 1.9.20
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Hilt dependency injection
- **Networking**: OkHttp 4.12.0, Retrofit 2.9.0
- **Async**: Kotlin Coroutines 1.7.3
- **Image Loading**: Coil 2.5.0
- **Data Storage**: DataStore Preferences 1.0.0
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34 (Android 14)

## Phase 1 Completion Status

Phase 1: Project Foundation has been completed with the following deliverables:

### ✅ Task 1.1: Create Android Studio Project

- Project structure created with Kotlin and Jetpack Compose
- Build configuration files set up
- AndroidManifest.xml with required permissions

### ✅ Task 1.2: Configure build.gradle Dependencies

- All required dependencies added:
  - Jetpack Compose BOM and UI components
  - OkHttp and Retrofit for networking
  - Hilt for dependency injection
  - Coil for image loading
  - DataStore for preferences
  - WebView for HTML rendering

### ✅ Task 1.3: Set Up MVVM Directory Structure

- Complete directory structure created:
  - `data/` - Data layer (API, models, repository)
  - `di/` - Dependency injection modules
  - `ui/` - UI layer (screens, navigation, theme)
  - `service/` - Foreground service
  - `util/` - Utility classes

### ✅ Task 1.4: Create Basic UI Shell with Navigation

- Navigation graph implemented with three routes:
  - `login` - Login screen
  - `chat` - Chat screen
  - `settings` - Settings screen
- Placeholder screens created for each route
- MainActivity configured with navigation

### ✅ Task 1.5: Implement Theme and Design System

- Material 3 theme with custom Antigravity brand colors
- Dark and light theme support
- Custom typography scale
- Status bar integration

## Phase 2 Completion Status

Phase 2: Core Functionality Implementation has been completed with the following deliverables:

### ✅ Task 2.1: Implement API Service Layer

- [`ApiService.kt`](app/src/main/java/com/antigravity/phoneconnect/data/api/ApiService.kt) - Retrofit API service interface with all REST endpoints
- [`NetworkModule.kt`](app/src/main/java/com/antigravity/phoneconnect/di/NetworkModule.kt) - Network module with SSL support for self-signed certificates
- Proper dependency injection setup

### ✅ Task 2.2: Implement WebSocket Connection Manager

- [`WebSocketManager.kt`](app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt) - WebSocket connection manager with StateFlow for connection state
- Real-time snapshot updates via WebSocket
- Connection state management with Connecting, Connected, Disconnecting, Disconnected, and Error states
- Error handling and reconnection support

### ✅ Task 2.3: Implement Chat Repository

- [`ChatRepository.kt`](app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt) - Repository layer combining API service and WebSocket manager
- All chat operations with Result type error handling
- JSON encoding helper for proper message escaping

### ✅ Task 2.4: Implement Login Screen

- [`LoginViewModel.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/login/LoginViewModel.kt) - ViewModel for login screen with connection state management
- [`LoginScreen.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/login/LoginScreen.kt) - Composable login screen with server URL and password inputs
- Connection state management and auto-navigation on success
- Loading states and error handling

### ✅ Task 2.5: Implement Chat Screen with WebView

- [`ChatViewModel.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatViewModel.kt) - ViewModel for chat screen with chat operations
- [`ChatWebView.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatWebView.kt) - WebView component for displaying Antigravity HTML content
- [`ChatScreen.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatScreen.kt) - Main chat screen with WebView, message input, and connection status
- Message input with send/stop functionality
- Connection status display and error dialogs

### ✅ Task 2.6: Implement Settings Screen

- [`SettingsViewModel.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/settings/SettingsViewModel.kt) - ViewModel for settings screen
- [`SettingsScreen.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/settings/SettingsScreen.kt) - Settings screen with mode and model selection radio buttons
- Disconnect functionality
- Integration with repository for state management

### ✅ Task 2.7: Implement Connection Status Component

- [`ConnectionStatus.kt`](app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ConnectionStatus.kt) - Reusable component for displaying connection state
- Visual feedback with appropriate icons and colors
- Integrated into ChatScreen top bar

## Building the Project

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or later
- Android SDK with API 24+

### Build Steps

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Click "Run" or press Shift+F10 to build and run

```bash
cd android
./gradlew assembleDebug
```

## 🔐 How to Login

The Android app supports both manual and automated login methods.

### 1. Magic Link (Automated)

- Scan the **Magic QR Code** or click the **Magic Link URL** displayed in the server terminal.
- The app will open automatically and establish a secure connection without requiring manual input.

### 2. Magic Link Support (Native implementation)

- The app handles `antigravity://login` deep links. If the Antigravity server is running and provides a deep link, simply tapping it on your Android device will launch the app and authenticate.

### 3. Manual Login

1. **Server Address**: Use the URL shown in the server terminal (e.g., `https://192.168.1.5:3000`).
2. **Password**: Use the `APP_PASSWORD` string defined in your `.env` file.
3. Tap **Connect Now**.

> [!TIP]
> The app is built with **DataStore** to persist your server address, so you only need to enter it once!

---

## Configuration

### Server URL

The default server URL is configured in `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "DEFAULT_SERVER_URL", "\"http://192.168.1.100:3000\"")
```

To change the server URL, modify this value or use the settings screen.

### SSL Certificates

For development with self-signed certificates, the app uses a custom TrustManager that accepts all certificates. This is only enabled in debug builds.

For production, users will need to install the self-signed certificate as a trusted CA or use a proper CA-signed certificate.

## Next Steps

Proceed to **Phase 3: Advanced Features** to implement:

- Chat history management
- Message persistence
- Offline mode support
- Push notifications
- Advanced error handling

Or test the current implementation by:

1. Starting the Antigravity server with CDP enabled
2. Running the Android app
3. Connecting to the server from the login screen

## Notes

- Phase 1 and Phase 2 have been completed
- All core functionality is implemented and ready for testing
- The theme can be refined as the app develops
- The project follows Android best practices and Material 3 guidelines
