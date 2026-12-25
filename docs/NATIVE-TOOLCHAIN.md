# Native toolchain

The project uses native platform UI and platform build toolchains. It does not require a browser, web server, HTML runtime, or JavaScript runtime for its desktop interface.

## Pinned stable toolchain

| Component | Version | Purpose |
|---|---:|---|
| PySide6 | 6.12.1 | Native Qt desktop interface (Linux/Windows supported wheels) |
| Python | 3.15.3 in CI | Python runtime and system metrics |
| .NET SDK | 10.0.405 | C# Windows application; LTS servicing SDK |
| Android SDK Platform | 36 | Android compile/target platform |
| Android NDK | 30.0.16248370 (r30 LTS) | Native C/C++ Android ABI |
| Android CMake | 3.31.6 | Native Android build |
| CMake | 4.5.1 | Shared native library build |

## Desktop UI

Install the desktop-only dependency set with:

    python -m pip install -r requirements.txt -r requirements-desktop.txt
    python desktop/main.py

PySide6 is intentionally separate from the base requirements because the legacy 32-bit Linux packaging environment does not provide a compatible PySide6 wheel. The 32-bit package must not attempt to install the desktop GUI dependency.

## Android native toolchain

The Android Gradle module pins NDK r30 and CMake 3.31.6 in its Gradle configuration. CI installs Android SDK Platform 36, NDK 30.0.16248370 and CMake 3.31.6 explicitly before compiling the JNI/C++ library.

## .NET SDK

The repository global.json pins .NET SDK 10.0.405 and disallows prerelease SDKs. The Windows and CodeQL jobs use the same SDK version.

## Wear OS

The standalone Wear OS module is built with the same AGP 9.5.3, Gradle 9.9.4, JDK 17, Android SDK Platform 36, NDK r30 and CMake 3.31.6 as the Android app. It builds the shared C/C++ metrics ABI through JNI and emits a separate APK. Its minimum API level is 30; physical-watch runtime validation remains required.
