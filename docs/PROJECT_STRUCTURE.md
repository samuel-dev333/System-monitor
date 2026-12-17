# Project structure

- `android/`: Kotlin Android app, Java platform helper, native integration, and privileged-access documentation.
- `android/csharp/`: separate .NET for Android prototype; it is not integrated into the Gradle APK.
- `dotnet/`: Windows desktop application.
- `native/`: shared C/C++ code.
- `core/`: Python system-information layer.
- `frontend/`: shared web dashboard assets.
- `tests/`: automated Python tests.
- `.github/workflows/`: CI build and validation workflows.

## Repository hygiene

- Keep generated build output, caches, local IDE state, and signing material out of Git.
- Keep credentials out of source files and workflow logs.
- Preserve read-only behavior for privileged diagnostics; use an explicit allowlist.
