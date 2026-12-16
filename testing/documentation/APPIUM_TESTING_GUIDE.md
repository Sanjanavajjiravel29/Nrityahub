# Appium Android Testing Guide (`AND-001`..`AND-084`)

## 1. Inspected Application Under Test (AUT) Metadata
| Property | Verified Value |
|---|---|
| **Application ID / Package** | `com.simats.nritahub` |
| **Main Launcher Activity** | `com.simats.nritahub.MainActivity` (`MainActivity`) |
| **Build Variant & APK Path** | `debug` -> `app/build/outputs/apk/debug/app-debug.apk` (`15.7 MB`, verified built) |
| **SDK Configuration** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24` |
| **Declared Permissions** | `INTERNET`, `ACCESS_NETWORK_STATE`, `CAMERA`, `POST_NOTIFICATIONS` |
| **Automation Engine** | Appium `2.19.0` + `appium-uiautomator2-driver@4.2.9` + WebdriverIO (`webdriverio@9`) |

## 2. Offline Verification vs Live Device Execution
- **`AND-001` (`PASSED`):** Verifies Gradle `app-debug.apk` binary presence and non-zero size (`~15.7 MB`).
- **`AND-002` (`PASSED`):** Verifies `AndroidManifest.xml` package, `.MainActivity`, `INTERNET`, `CAMERA`, and `POST_NOTIFICATIONS` declarations.
- **`AND-003` (`PASSED`):** Verifies Gradle `build.gradle.kts` (`minSdk=24`, `targetSdk=36`) and Jetpack Compose / CameraX dependency setup.
- **`AND-004`..`AND-084` (`81 BLOCKED`):** Live UI automation tests gracefully report **`BLOCKED`** when `adb devices` finds `0` connected emulators/devices instead of fabricating results. On this Windows host, `emulator-check.exe accel` returns `accel: 6` (Android Emulator Hypervisor Driver not installed) and `avdmanager` is not configured.

## 3. Running Live Appium Tests When a Device or AVD Is Available
```powershell
# 1. Verify emulator or USB device is online
adb devices   # Must show "<serial>  device"

# 2. Configure testing/.env if using non-default device/API host
# ANDROID_DEVICE_NAME=emulator-5554
# APPIUM_SERVER_URL=http://127.0.0.1:4723

# 3. Execute Android QA suite
cd "c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub\testing"
npm run test:android
```

## 4. Selector & Compose UI Strategy (`page-objects/android/AndroidPages.js`)
Selectors target Android accessibility semantics (`content-desc`), visible screen headings/buttons (`text`), and `UiSelector` scrollable queries matching Compose `Modifier.semantics` without modifying production app logic. Evidence captures (`reports/screenshots/android/` + ADB logcat excerpts) trigger automatically once an Appium session is active.
