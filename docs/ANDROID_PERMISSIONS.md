# Android permissions and capabilities — 1.26.11.1

## Implemented in this update
- Network access and network/Wi-Fi state inspection through normal Android permissions.
- Wi-Fi settings panel on Android 10+; on Android 9 and older, the app may request a Wi-Fi state change through the legacy API. The operating system can still reject it.
- Optional app-usage summaries through UsageStatsManager; the user grants Usage Access manually in Android Settings.
- Activity Recognition runtime permission request on Android 10+; no continuous activity collection is started by this dashboard.
- User-started foreground monitoring service with a persistent RAM notification.
- User-controlled partial CPU wake lock with a ten-minute timeout.
- Battery-optimization settings shortcut; the user makes the final choice.
- Google Play Install Referrer integration, with a graceful unavailable state when the store does not provide data.
- Vibration test and secure Storage Access Framework document picker.
- Shizuku/Sui API integration with explicit permission request and Binder state.
- Read-only package detection for KernelSU, APatch and SuperSU manager packages. Detection does not prove root access is granted.

## Explicit boundaries
- No arbitrary shell, root or Shizuku commands are executed. No kernel or security settings are modified.
- No Termux compatibility remains.
- The app does not enumerate every running process; modern Android restricts cross-app process visibility.
- Storage shown in the dashboard is the app-private data filesystem, not per-app usage across the device.
- Traffic counters are device-wide cumulative counters exposed by Android, not per-app network accounting.
- Install Referrer is a Play Store attribution API, not a runtime permission.
- Boot auto-start is not enabled in this update; Android background-start and foreground-service restrictions require a separate, compliant opt-in implementation.
- Activity Recognition is only permission-ready; no sensor stream or behavioral profiling is started.

## Android platform and privacy limits
Android controls background service launches, notification visibility, Wi-Fi control, package visibility, battery-exemption requests and special access. A manifest declaration does not guarantee an operation is allowed. Shizuku and Sui must be installed and started by the user; their authorization is separate from ordinary Android permissions.

## Validation
Compilation, unit tests and physical-device checks must be confirmed independently. CI success alone does not prove runtime compatibility on every Android device.


## Minimum Android version

The phone/tablet application requires Android 7.0 (API 24) or newer because the selected stable Shizuku API declares minSdk 24. The standalone Wear OS application has its own minimum API 30. The project does not use manifest overrideLibrary to bypass a dependency's minimum SDK requirement.
