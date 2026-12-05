# FocusMode — Android Focus & App Blocking App

A native Android focus-timer and distraction-blocking application built with **Kotlin** and **Jetpack Compose**, featuring a **spatial glassmorphic dark UI** with glowing Aurora Prism titles, strict `AccessibilityService`-powered app blocking, app whitelisting, Do Not Disturb automation, and boot-persistent sessions.

---

## Features

- **Strict App Blocking (`FocusAccessibilityService`)**
  - Monitors foreground window changes (`TYPE_WINDOW_STATE_CHANGED`) in real time.
  - Redirects away from any non-whitelisted app (`GLOBAL_ACTION_HOME`) and brings the Focus lock screen back to the foreground.
  - Protects essential system packages (launcher, dialer, system UI, settings) from being blocked.
  - Tracks **Interruptions (relapse count)** and displays a humorous **Roast Overlay** when a blocked app is opened.
- **Allowed Apps Whitelist (`WhitelistScreen`)**
  - Browse and search all installed launcher apps (`AppRepository`).
  - Toggle specific apps to allow them during an active focus session; all other apps are blocked by default.
- **Portrait Deep-Focus Timer (`StandByScreen`)**
  - Full-screen portrait timer with `FLAG_KEEP_SCREEN_ON` and transient immersive system bars.
  - Live countdown backed by a `ForegroundService` (`specialUse`) with an ongoing high-priority notification.
  - **Emergency Quit** button with a confirmation dialog to end a session early and restore normal app access.
- **Do Not Disturb & Reboot Persistence**
  - Automatically enables priority-only DND when a session starts (if DND access is granted) and restores normal interruption filtering when the session ends.
  - Persists active session timestamps and whitelist state in **Preferences DataStore** (`FocusDataStore`).
  - `BootReceiver` automatically resumes the foreground timer service if the device reboots mid-session.
- **Spatial Glassmorphic UI**
  - Pure OLED pitch-black (`#000000`) backdrop with slow-drifting ambient Aurora light pools (`SpatialBackdrop`).
  - Glowing horizontal Aurora Prism titles (`AuroraTitle`) and translucent specular-rimmed glass modules (`SpatialGlassModule`).

---

## Tech Stack

- **Language:** Kotlin (JVM 17)
- **UI:** Jetpack Compose, Material 3, Material Icons Extended
- **Navigation:** AndroidX Navigation 3 (`androidx.navigation3`)
- **Persistence:** AndroidX DataStore Preferences + `kotlinx.serialization` JSON
- **Concurrency:** Kotlin Coroutines & `StateFlow`
- **Android SDK:** `minSdk = 26` (Android 8.0), `compileSdk = 36`, `targetSdk = 36`

---

## Project Structure

```text
app/src/main/java/com/example/focusapp/
├── MainActivity.kt                  # Single-activity host, portrait lock, immersive bars, intent handling
├── Navigation.kt                    # Navigation 3 routes (Permissions, Home, StandBy, Whitelist)
├── data/
│   ├── AppRepository.kt             # Queries installed launcher apps via PackageManager
│   └── FocusDataStore.kt            # Preferences DataStore for session state, whitelist, and relapse count
├── service/
│   ├── FocusAccessibilityService.kt # Real-time foreground app blocker & roast trigger
│   └── FocusForegroundService.kt    # Persistent foreground timer notification service
├── receiver/
│   └── BootReceiver.kt              # Restores active focus session after device reboot
├── viewmodel/
│   └── FocusViewModel.kt            # Central UI state, countdown loop, permission checks, DND control
├── theme/
│   ├── Theme.kt                     # Pitch-black & Aurora Prism color palette + MaterialTheme
│   ├── Type.kt                      # System typography scale
│   └── SpatialGlass.kt              # SpatialBackdrop, AuroraTitle, SpatialGlassModule, SpatialPrimaryPillButton
└── ui/
    ├── home/HomeScreen.kt           # Duration picker, whitelist shortcut, Begin Session CTA
    ├── standby/StandByScreen.kt     # Portrait countdown orb, Emergency Quit dialog, Roast & Complete overlays
    ├── permissions/PermissionsScreen.kt # Guided 6-permission setup checklist
    └── whitelist/WhitelistScreen.kt # Searchable installed-apps whitelist manager
```

---

## Required & Optional Permissions

| Permission | Requirement | Purpose |
| :--- | :--- | :--- |
| **Accessibility Service** | Required | Detects when a blocked app opens and redirects back to FocusMode |
| **Display Over Other Apps** | Required | Brings the Focus lock screen back to the foreground over blocked apps |
| **Usage Access** | Optional | Supports accurate foreground app inspection across Android versions |
| **Do Not Disturb Access** | Optional | Silences notifications automatically during active sessions |
| **Battery Optimization** | Optional | Prevents the OS from killing the timer service in the background |
| **Notifications** | Optional | Shows the ongoing countdown notification |

---

## Build & Install

### Prerequisites
- Android Studio or JDK 17 + Android SDK (`compileSdk 36`)
- USB Debugging enabled on your Android device (for `adb` install)

### Commands (Windows PowerShell)

```powershell
# Build debug APK
.\gradlew.bat assembleDebug

# Build and install directly on a connected device via ADB
.\gradlew.bat installDebug
```

The generated debug APK is located at `app\build\outputs\apk\debug\app-debug.apk`.
