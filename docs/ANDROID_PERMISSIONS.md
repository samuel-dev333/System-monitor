# Android permissions and capabilities — 0.4.2

## Implemented
- Network connectivity status and Wi-Fi enabled/disabled state (read-only).
- Runtime requests for approximate/precise location, nearby Wi-Fi devices (Android 13+), body sensors, and notifications (Android 13+).
- User-started foreground monitoring service. It updates a persistent notification with RAM usage every 15 seconds.
- User-controlled partial CPU wake lock with a ten-minute timeout; released when the Activity is destroyed.
- Battery-optimization settings request; the user makes the final choice.
- Google Play Install Referrer integration, with a graceful unavailable state when the store does not provide data.
- Vibration test.
- Secure Storage Access Framework document picker; access is limited to the item the user selects.
- Read-only detection of available IR and heart-rate sensor hardware.

## Declared but not functionally implemented
- Boot receiver/autostart: RECEIVE_BOOT_COMPLETED remains declared, but there is no receiver and no automatic service start.
- Package deletion: permission is declared, but no uninstall flow is exposed.
- Wi-Fi configuration changes: permission is declared, but the app does not toggle Wi-Fi or bypass Android restrictions.
- Shizuku, Magisk and SU/root: no privileged command execution or root modification is implemented.
- IR transmission: hardware presence is checked only; no IR emitter controller is implemented.
- Body sensor data: permission can be requested and hardware presence is checked, but no health measurements are collected.

## Android platform and privacy limits
Android controls background service launches, notification visibility, Wi-Fi control, package removal, battery-exemption requests, and access to location/Wi-Fi details. A permission declaration does not guarantee an operation is allowed. The foreground service is started only after the user taps the button. No location coordinates, health readings, file contents, or privileged shell commands are collected.

## Validation
The source changes are published, but compilation and device testing must be confirmed by a successful GitHub Actions run and/or an actual device test.