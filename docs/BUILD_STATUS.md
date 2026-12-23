# Build status — v0.6.3

## v0.6.3 validation status

- Android versionCode advances to 30; versionName is 0.6.3.
- The independent compatibility validator excludes the separately uploaded source SBOM artifact by its actual *-source-sbom artifact name; the release staging job applies the same exclusion before enforcing the ten-package set.
- The shared native hardware API is a versioned C ABI implemented in C, wrapped by C++17, called by Android through JNI and by Windows C# through P/Invoke.
- The native snapshot exposes CPU utilization, logical CPU count, RAM, uptime and OS/architecture/kernel identity using read-only operating-system/kernel interfaces.
- C and C++ ABI smoke tests are included. CI and physical-device validation are pending; do not treat this version as verified or published until all required checks pass.

## Verification policy

The Linux native ABI tests can validate the C and C++ interfaces in CI. Android NDK and Windows architecture-specific native builds must pass on GitHub Actions before release. Runtime checks on the Moto E6 Play and representative Windows/Linux devices remain separate from compile-time validation.

