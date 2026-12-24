# Android permissions and capabilities — 1.26.10.1

## Implemented
- Read-only Wi-Fi enabled/disabled state through `ACCESS_WIFI_STATE`.
- Optional app-usage summaries through `UsageStatsManager`; the user grants Usage Access manually in Android Settings.
- User-started foreground monitoring service with a persistent RAM notification.
- User-controlled partial CPU wake lock with a ten-minute timeout; released when the Activity is destroyed.
- Battery-optimization settings shortcut; the user makes the final choice.
- Google Play Install Referrer integration, with a graceful unavailable state when the store does not provide data.
- Vibration test.
- Secure Storage Access Framework document picker; access is limited to the item the user selects.
- Game Booster overlay through `SYSTEM_ALERT_WINDOW`; the user must authorize the overlay in Android Settings.
- Read-only detection of available IR and heart-rate sensor hardware; no sensor measurements are collected.

## Not requested or not implemented
- Location collection, nearby Wi-Fi scanning and body-sensor measurements are not implemented. Their permission prompts and manifest declarations were removed.
- Boot receiver/autostart, package deletion and Wi-Fi configuration changes are not implemented; their unused permission declarations were removed.
- Shizuku, Magisk and SU/root: no privileged command execution or root modification is implemented.
- IR transmission: hardware presence is checked only; no IR emitter controller is implemented.

## Android platform and privacy limits
Android controls background service launches, notification visibility, Wi-Fi control, package removal, battery-exemption requests and special access. A permission declaration does not guarantee an operation is allowed. The foreground service starts only after the user taps its button. No location coordinates, health readings, file contents or privileged shell commands are collected.

## Validation
Compilation and device testing must be confirmed by a successful GitHub Actions run and actual device checks. CI success alone does not prove runtime compatibility on every Android device.
