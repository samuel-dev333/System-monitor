# Build status — v1.26.7.1

## v1.26.7.1 implementation status

- Android versionCode is 39; versionName is 1.26.7.1.
- Removed the local HTML/CSS/JavaScript dashboard and Python HTTP server. The application no longer binds to 127.0.0.1 or port 8765.
- Preserved the shared Python system-metrics layer and native PySide6 desktop application.
- Linux x86_64 and ARM64 package definitions target the PySide6 desktop entry point. Linux x86 32-bit remains a terminal-based Python monitor.
- Compiler, SDK, package-manager and build-tool download sources in GitHub Actions are intentionally retained.
- CI, package compatibility and physical-device validation for v1.26.7.1 are pending. Do not treat this version as verified or published until all required checks pass.

## Verification policy

Linux native ABI tests validate the C and C++ interfaces in CI. Android NDK and Windows architecture-specific native builds must pass on GitHub Actions before release. Runtime checks on physical Android, Windows and Linux devices remain separate from compile-time validation.
