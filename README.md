# System Monitor — v0.4.1

Multiplatform system-monitoring project with Android (Kotlin), Windows desktop (C#/.NET), C/C++, Python, Shell and a shared web dashboard.

## Platform projects

| Path | Purpose |
|---|---|
| `android/` | Native Kotlin Android application; debug APK is built by CI |
| `dotnet/SystemMonitor.Windows/` | Windows Forms desktop monitor |
| `native/` | Shared C++17 system metadata library and smoke test |
| `core/` | Python system metrics API |
| `main.py`, `index.html`, `style.css`, `app.js` | Local web dashboard and HTTP service |
| `tests/` | Python unit tests |
| `.github/workflows/ci.yml` | Python, Android, Windows and native build pipeline |

## Local Python dashboard

Use Python 3 and install dependencies:

```sh
python -m pip install -r requirements.txt
python main.py
```

Open http://127.0.0.1:8765 on the same device. The service binds to loopback only.

## Android

The Android application uses Kotlin, Android Gradle Plugin 8.13.2, Gradle 8.13, JDK 17, compile/target SDK 36 and minimum SDK 23. CI builds a debug APK and uploads it as an Actions artifact. The first Android screen reports device identity, Android release, ABI, logical CPU count and memory information exposed by Android.

## Windows

Open `dotnet/SystemMonitor.Windows/SystemMonitor.Windows.csproj` with Visual Studio 2026 or a compatible .NET 10 SDK on Windows. CI builds and publishes the Windows Forms application. CPU and physical-memory readings depend on Windows performance-counter/WMI availability.

## Native C++

The C++17 library is configured with CMake and includes a smoke test. It is currently a separate native component; Android JNI integration is not yet connected.

## CI

GitHub Actions runs Python tests, JavaScript and Shell syntax checks, an Android debug APK build, a Windows .NET build/publish, and CMake/CTest. A successful workflow means those CI targets built in the runner; it does not replace testing on physical devices.

## Security

The Python HTTP server binds to 127.0.0.1 and exposes read-only metrics. Do not expose it publicly without adding authentication and a reviewed network-security design. Never commit signing keys, API tokens or credentials.
