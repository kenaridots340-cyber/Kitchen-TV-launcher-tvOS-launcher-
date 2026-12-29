# Kitchen TV Launcher — tvOS 27.2-style Android edition

This is an independent Android/Fire TV launcher inspired by the tvOS 27.2 interface. It is **not Apple's tvOS firmware**, does not contain Apple proprietary operating-system components, and does not replace Fire OS.

## Target television
Designed for a 1920 × 1080 (1080p) Insignia Fire TV. The interface is responsive and runs at the display's actual output resolution.

## Version
- Android app version: 27.2
- Version code: 2702
- Package: com.kenari.kitchentvlauncher
- Minimum Android API: 23
- No ADB dependency.

## Remote support
The Android host maps D-pad Left/Right/Up/Down to focused tile navigation, D-pad Center/Enter to select, and Back to dismiss the app picker. The launcher can enumerate installed launchable applications and launch their package activities. TV power, volume, input switching, and system Home behavior remain controlled by Fire OS and the physical remote; third-party apps cannot guarantee overriding those system functions.

## Assets
The source repository's existing five visual assets are retained. No asset files are overwritten by this version branch.

## Build
GitHub Actions runs `assembleDebug` and publishes universal and ARM64 APKs plus a source ZIP as a prerelease. These are debug-signed test APKs, not production-signed builds. A production signing key must be stored as protected GitHub Actions secrets and configured before distributing a signed release.

## Build locally
Use JDK 17, Android SDK platform 35, and Gradle 8.9:
```bash
gradle --no-daemon assembleDebug
```

APK outputs:
- `app/build/outputs/apk/debug/app-universal-debug.apk`
- `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk`
