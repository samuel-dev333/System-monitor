# Android permissions and capabilities

## Implemented in this iteration
- Internet and network-state access.
- Wi-Fi enabled/disabled state display; sensitive scan details remain gated by Android location/nearby-device permissions.
- Approximate and precise location runtime request.
- User-started foreground monitor service with a persistent notification.
- User-controlled partial CPU wake lock with a ten-minute safety timeout.
- Battery-optimization settings request; the user decides whether to grant the exception.
- Google Play Install Referrer client integration.

## Declared optional capabilities
- Vibration, body sensors, infrared hardware feature, boot-completed broadcast, package deletion request.
- Wi-Fi state/configuration permissions are declarations only; Android version, target SDK, system UI and device policy still determine which operations are allowed.

## Privileged integrations not enabled automatically
Shizuku, Magisk and SU/root are not silently activated. They require separate user-installed components, explicit authorization, compatibility checks and a reviewed feature implementation. No root command execution is included.

## Platform restrictions
- Android restricts background service starts, Wi-Fi control, package deletion, battery-optimization exemptions and access to sensitive Wi-Fi/location data.
- RECEIVE_BOOT_COMPLETED is declared, but this version deliberately does not auto-launch a foreground service at boot.
- IR and body-sensor capabilities depend on device hardware.
- Install Referrer returns data only when the installation source provides it (normally Google Play).
- The wake lock is released when the Activity is destroyed and has a ten-minute timeout.

## Validation
CI compilation and physical-device behavior must be checked separately. Manifest declarations do not guarantee that a device grants a capability.