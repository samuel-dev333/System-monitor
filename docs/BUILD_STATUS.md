# Build status

## Current release candidate: v0.5.7

- Source branch: `main`.
- Android versionCode: 17.
- Android versionName: 0.5.7.
- Android Gradle Plugin: 9.5.3 stable.
- Gradle: 9.9.4 stable.
- Android Kotlin: AGP built-in Kotlin integration.
- JDK: 17.
- Node.js: 26 LTS.
- Python: 3.15.3 stable.
- .NET: latest stable .NET 10 LTS servicing SDK.
- CMake: 4.5.1 stable.
- GitHub Actions: stable major action releases.
- Linux runner: Ubuntu 26.04; Windows runner: Windows Server 2025.

## Previous run diagnosis

The v0.5.6 run `50352660009` completed with a failure in the independent package-compatibility job. All platform build jobs and the independent quality/security audit passed. The release job was correctly skipped.

The failure was a validator false negative: `dpkg-deb --contents` was piped to `grep -q` while `pipefail` was enabled. Early termination by grep could signal SIGPIPE to the package-listing process. The v0.5.7 workflow writes the complete listing to a temporary file before searching it, then extracts the package and independently verifies the executable and exact ELF architecture. The architecture and payload checks remain mandatory.

## Required verification

The v0.5.7 commit must run through every mandatory job. No build or release success is claimed until the live Actions run finishes and all required jobs pass.

Mandatory checks include all advertised platform builds, native C++ tests, Python regression tests, dashboard syntax, dependency/security audit, AppStream metadata, APK integrity, DEB/AppImage contents and exact Linux ELF / Windows PE architecture validation.

## Publication gate

A failed, skipped, cancelled or inconclusive mandatory job blocks publication. Release assets are uploaded to a draft first; remote filenames and byte sizes must match local outputs before the draft can be published.

CI package checks do not prove runtime compatibility on every physical Android device or Chromebook. Those tests remain separate. The Android APK is debug-signed unless a production signing process and protected keystore are configured.
