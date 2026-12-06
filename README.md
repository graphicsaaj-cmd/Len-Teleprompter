# LensFlow Teleprompter

An Android video teleprompter application built with **Kotlin**, **Jetpack Compose**, and **CameraX** that lets you record front-camera video while reading a scrolling script positioned near your camera lens—or float the script overlay on top of third-party camera apps.

## Features
- **Floating Eye-Line Overlay (`SYSTEM_ALERT_WINDOW`)**: Draggable, semi-transparent teleprompter window pinned near the front camera lens that works inside the app or over third-party camera apps.
- **Built-in CameraX Video Recording**: Records Full HD (`1080p`) front-camera video with synchronized audio directly to `Movies/Teleprompter`.
- **Live Scroll Speed Control**: Adjust reading pace dynamically from `60 WPM` to `260 WPM` with instant play/pause controls.
- **Automated Cloud APK Builds**: Includes a GitHub Actions workflow (`.github/workflows/build-apk.yml`) to compile `app-debug.apk` automatically on every push.

## Project Structure
```text
├── .github/workflows/
│   └── build-apk.yml
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/lensflow/teleprompter/
│       │   ├── MainActivity.kt
│       │   └── OverlayTeleprompterService.kt
│       └── res/values/
│           └── strings.xml
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

## How to Build the Installable `.apk`

### Option A: GitHub Actions (No Local Android Studio Required)
1. Push all files (preserving the folder hierarchy above) to a GitHub repository.
2. Open the **Actions** tab and select **Build Android APK**.
3. Wait for the workflow to complete with a green checkmark, then download **`LensFlow-Teleprompter-APK`** from the **Artifacts** section.
4. Extract `app-debug.apk`, transfer it to your Android device, and install it.

### Option B: Local Android Studio Build
1. Open the extracted project folder in **Android Studio**.
2. Allow Gradle sync to finish, then select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Locate the APK at `app/build/outputs/apk/debug/app-debug.apk`.
