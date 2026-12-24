# Build status — v1.26.9.1

## Current release state

- Previous release `v1.26.7.2` completed its required GitHub Actions build, regression, CodeQL, security and independent package-compatibility jobs successfully and was published.
- The next version is `1.26.9.1`, following the corrected rule that only the third version component changes for each update.
- Android `versionCode` is 41; Android `versionName` is `1.26.9.1`.
- The `1.26.9.1` multiplatform build, OCI ZIP validation/publication and physical-device validation are pending. Do not treat this version as verified or published until its required checks pass.

## Verification policy

Linux native ABI tests validate the C and C++ interfaces in CI. Android NDK and Windows architecture-specific native builds must pass on GitHub Actions before release. Runtime checks on physical Android, Windows and Linux devices remain separate from compile-time validation.
