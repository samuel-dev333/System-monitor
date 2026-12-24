# Build status — v1.26.10.1

## Current validation target

- Previous attempt: workflow run #219 for v1.26.9.1 failed in CodeQL Java/Kotlin finalization. The Kotlin compile task was restored from the Gradle build cache, so CodeQL did not observe a fresh compiler invocation.
- Android `versionCode` is 43; Android `versionName` is `1.26.10.1`.
- The v1.26.10.1 multiplatform build, security scans, OCI package publication and physical-device validation are pending. Do not treat this version as verified or published until all required checks pass.
- CodeQL's Kotlin build disables Gradle build-cache reuse and forces task execution so the analyzer can capture actual Kotlin compilation.
- Prowler reports a successful “not applicable” result when no supported IaC files exist, and runs whenever supported IaC is detected.

## Verification policy

Linux native ABI tests validate the C and C++ interfaces in CI. Android NDK and Windows architecture-specific native builds must pass on GitHub Actions before release. Runtime checks on physical Android, Windows and Linux devices remain separate from compile-time validation. CI success alone does not prove runtime compatibility on every device.
