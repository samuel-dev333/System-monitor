# System Monitor — v0.4.1

Multiplatform system-monitoring project with Android, Windows, Python, native C/C++, and a shared web interface.

## Project layout

| Path | Purpose |
|---|---|
| `android/` | Android application (Kotlin/Java) and native integration |
| `android/csharp/` | Separate .NET for Android prototype; not part of the Gradle APK |
| `dotnet/` | Windows desktop application (C#/.NET) |
| `native/` | Shared C/C++ components |
| `core/` | Python system-information layer |
| `frontend/` | Web dashboard |
| `tests/` | Python tests |
| `.github/workflows/` | CI workflows |
| `docs/` | Architecture and project documentation |

## Version 0.4.1

This is a development baseline. CI and platform builds still need to pass on their target runners, and device compatibility must be validated before describing the apps as production-ready.

## Security

Privileged diagnostics are designed around a read-only allowlist. Do not add arbitrary shell execution or commit credentials, API keys, signing keys, or local build outputs.

## Build validation

See the workflow files under `.github/workflows/`. Android and Windows artifacts are produced only when their respective CI jobs complete successfully.
