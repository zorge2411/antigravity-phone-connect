---
phase: 1
title: Project Foundation
status: planned
created_at: 2026-02-07
---

# Phase 1: Project Foundation

## Objective

Set up Android project with dependencies and basic UI structure.

## Overview

This phase establishes the foundation for the Antigravity Android app by creating the Android Studio project, configuring dependencies, setting up the MVVM architecture, and implementing the basic UI shell with navigation and theming.

## Tasks

### Task 1.1: Create Android Studio Project

**Description:** Initialize a new Android project with Kotlin and Jetpack Compose.

**Steps:**

1. Open Android Studio and create a new project
2. Select "Empty Activity" template
3. Configure project settings:
   - Name: `AntigravityPhoneConnect`
   - Package name: `com.antigravity.phoneconnect`
   - Minimum SDK: API 24 (Android 7.0)
   - Language: Kotlin
   - Build configuration: Kotlin DSL (build.gradle.kts)
4. Select "Jetpack Compose" for UI
5. Create project in a new directory: `android/`

**Expected Output:**

- Android project structure created
- `build.gradle.kts` files generated
- `MainActivity.kt` with basic Compose setup
- `AndroidManifest.xml` with basic permissions

**Estimated Time:** 30 minutes

---

### Task 1.2: Configure build.gradle Dependencies

**Description:** Add all required dependencies for the project.

**Steps:**

1. Open `android/app/build.gradle.kts`
2. Add Jetpack Compose BOM for version management
3. Add the following dependencies:

```kotlin
// Jetpack Compose BOM
implementation(platform("androidx.compose:compose-bom:2024.01.00"))

// Compose UI
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.ui:ui-graphics")
implementation("androidx.compose.ui:ui-tooling-preview")
implementation("androidx.compose.material3:material3")

// Activity Compose
implementation("androidx.activity:activity-compose:1.8.2")

// Lifecycle
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

// Navigation
implementation("androidx.navigation:navigation-compose:2.7.6")

// Networking
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Hilt (Dependency Injection)
implementation("com.google.dagger:hilt-android:2.48")
kapt("com.google.dagger:hilt-compiler:2.48")
implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

// Coil (Image Loading)
implementation("io.coil-kt:coil-compose:2.5.0")

// WebView
implementation("androidx.webkit:webkit:1.9.0")

// DataStore (Preferences)
implementation("androidx.datastore:datastore-preferences:1.0.0")
```

1. Add kapt plugin to `build.gradle.kts` plugins block
2. Sync Gradle

**Expected Output:**

- All dependencies successfully added and synced
- No Gradle errors

**Estimated Time:** 30 minutes

---

### Task 1.3: Set Up Project Structure (MVVM Architecture)

**Description:** Create the directory structure for MVVM architecture.

**Steps:**

1. Create the following directory structure under `android/app/src/main/java/com/antigravity/phoneconnect/`:

```
com.antigravity.phoneconnect/
├── data/
│   ├── api/
│   │   ├── ApiService.kt
│   │   └── WebSocketManager.kt
│   ├── model/
│   │   ├── ChatMessage.kt
│   │   ├── ConnectionState.kt
│   │   └── AppState.kt
│   └── repository/
│       └── ChatRepository.kt
├── di/
│   ├── AppModule.kt
│   └── NetworkModule.kt
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   ├── screens/
│   │   ├── login/
│   │   │   ├── LoginScreen.kt
│   │   │   └── LoginViewModel.kt
│   │   ├── chat/
│   │   │   ├── ChatScreen.kt
│   │   │   └── ChatViewModel.kt
│   │   └── settings/
│   │       ├── SettingsScreen.kt
│   │       └── SettingsViewModel.kt
│   ├── components/
│   │   ├── ChatWebView.kt
│   │   ├── MessageInput.kt
│   │   └── ConnectionStatus.kt
│   └── navigation/
│       └── NavGraph.kt
├── service/
│   └── ChatForegroundService.kt
├── util/
│   ├── SSLUtils.kt
│   └── Constants.kt
└── MainActivity.kt
```

1. Create placeholder files for each directory
2. Add package declarations to each file

**Expected Output:**

- Complete MVVM directory structure created
- All placeholder files with package declarations

**Estimated Time:** 45 minutes

---

### Task 1.4: Create Basic UI Shell with Navigation

**Description:** Implement the main navigation structure and basic screens.

**Steps:**

1. Create `ui/navigation/NavGraph.kt`:

```kotlin
@Composable
fun AntigravityNavGraph(
    navController: NavHostController,
    startDestination: String = "login"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("chat") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("chat") {
            ChatScreen(
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
```

1. Create placeholder screens:
   - `ui/screens/login/LoginScreen.kt`
   - `ui/screens/chat/ChatScreen.kt`
   - `ui/screens/settings/SettingsScreen.kt`

2. Update `MainActivity.kt` to use navigation:

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AntigravityTheme {
                val navController = rememberNavController()
                AntigravityNavGraph(navController)
            }
        }
    }
}
```

**Expected Output:**

- Navigation graph implemented
- Three placeholder screens created
- App can navigate between screens

**Estimated Time:** 1 hour

---

### Task 1.5: Implement Theme and Design System

**Description:** Create the Material 3 theme with custom colors and typography.

**Steps:**

1. Create `ui/theme/Color.kt`:

```kotlin
import androidx.compose.ui.graphics.Color

// Primary colors (Antigravity brand)
val Primary = Color(0xFF6366F1) // Indigo
val PrimaryDark = Color(0xFF4338CA)
val PrimaryLight = Color(0xFF818CF8)

// Secondary colors
val Secondary = Color(0xFF10B981) // Emerald
val SecondaryDark = Color(0xFF059669)
val SecondaryLight = Color(0xFF34D399)

// Background colors
val Background = Color(0xFF0F172A) // Dark slate
val Surface = Color(0xFF1E293B)
val SurfaceVariant = Color(0xFF334155)

// Text colors
val OnPrimary = Color.White
val OnBackground = Color(0xFFF1F5F9)
val OnSurface = Color(0xFFF1F5F9)

// Status colors
val Success = Color(0xFF10B981)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFEF4444)
val Info = Color(0xFF3B82F6)
```

1. Create `ui/theme/Type.kt`:

```kotlin
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
```

1. Create `ui/theme/Theme.kt`:

```kotlin
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryDark,
    secondary = Secondary,
    onSecondary = Color.White,
    secondaryContainer = SecondaryDark,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    error = Error,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryLight,
    secondary = Secondary,
    onSecondary = Color.White,
    secondaryContainer = SecondaryLight,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    error = Error,
    onError = Color.White
)

@Composable
fun AntigravityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

1. Update placeholder screens to use the theme

**Expected Output:**

- Complete Material 3 theme implemented
- Custom colors and typography defined
- Dark/light theme support
- Screens styled with the theme

**Estimated Time:** 1 hour

---

## Dependencies

**Prerequisites:**

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or later
- Android SDK with API 24+

**External Resources:**

- None

---

## Success Criteria

- [ ] Android project created with Kotlin and Jetpack Compose
- [ ] All required dependencies configured and synced
- [ ] MVVM directory structure established
- [ ] Navigation graph implemented with three screens
- [ ] Material 3 theme with custom colors and typography
- [ ] App builds and runs without errors
- [ ] Basic navigation between screens works

---

## Risks and Mitigations

| Risk | Mitigation |
|------|------------|
| Gradle sync issues with dependencies | Use stable versions from BOM, check internet connection |
| Theme conflicts with existing code | Start with clean project, apply theme from beginning |
| Navigation setup complexity | Follow official Navigation Compose documentation |

---

## Notes

- This phase creates the foundation for all subsequent phases
- Keep the UI simple at this stage - focus on structure
- All placeholder screens will be fully implemented in later phases
- The theme can be refined as the app develops

---

## Next Phase

After completing Phase 1, proceed to **Phase 2: Network Layer** to implement WebSocket and REST API integration.
