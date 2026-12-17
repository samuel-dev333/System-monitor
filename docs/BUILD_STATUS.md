# Build status

## Implemented

- Python API moved to `core/system_info.py`; compatibility imports remain in `system_info.py`.
- Local HTTP dashboard routes now point to the actual root-level HTML, CSS and JavaScript files.
- Kotlin Android application scaffold with a native metrics screen and Gradle build configuration.
- Windows Forms desktop application scaffold using .NET 10.
- C++17 CMake library and smoke test.
- GitHub Actions jobs for Python tests, Android debug APK, Windows desktop build/publish and native CMake/CTest.

## Validation still required

- GitHub Actions execution after the commit must be inspected before reporting CI success.
- Android APK must be installed and checked on supported physical devices; emulator/runner compilation does not prove compatibility with every phone.
- Windows UI and hardware counters need runtime verification on Windows.
- C++ library is not yet connected to Android through JNI.
- The Android and Windows apps are initial platform-specific monitoring screens, not feature parity with the web dashboard.
