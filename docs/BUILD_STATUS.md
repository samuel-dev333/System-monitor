# Build status

This repository is being brought toward a real multiplatform build.

## Implemented in this step

- Native C++ library scaffold using CMake and C++17.
- Native smoke test for basic platform metadata.
- Python unit tests for the existing system-information API.
- Explicit Python dependency declaration.

## Not yet implemented

- Android Gradle application and APK.
- A full Windows desktop UI/project.
- Integration of the native library into Android or the desktop application.

A CI job passing validates only the code paths it actually builds and tests. It does not establish compatibility with every device or operating system.
