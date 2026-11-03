# AGENTS.md - Project Summary & Status

This document summarizes the work completed on the **yakult** Android application.

## 1. Startup Flow (Splash Screen -> Welcome Page -> MainActivity)
- **SplashActivity.kt**: Created a splash/welcome screen using Jetpack Compose displaying the Yakult bottle logo, app title, subtitle, and progress indicator.
- **Auto-Navigation**: Utilized `LaunchedEffect` with a 3-second delay (`delay(3000)`) to automatically transition to `MainActivity` (Beranda) without requiring button presses.
- **Manifest**: Registered `SplashActivity` as the MAIN launcher activity in [AndroidManifest.xml](file:///C:/Users/user/AndroidStudioProjects/yakult/app/src/main/AndroidManifest.xml).
- **Bottom Navigation**: Once inside `MainActivity`, the stationary Bottom Navigation (Beranda, Riwayat, Bantuan) operates in place without recreation.

## 2. Verification
- Successfully built and tested the app (`app:assembleDebug` completed with 0 errors and 0 warnings).
