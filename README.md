# System Monitor — v0.4.5

Multiplatform system-monitoring project with Android (Kotlin), Windows desktop (C#/.NET), C/C++, Python, Shell and a shared web dashboard.

## Stable build toolchain (December 16, 2026)

| Tool | Version / channel |
|---|---|
| Android Gradle Plugin | 9.5.3 stable |
| Gradle | 9.9.4 stable |
| Android built-in Kotlin | AGP-managed Kotlin support; no separate kotlin-android plugin |
| JDK | 17 (AGP 9.5 documented baseline) |
| Android SDK | compile/target 36, min 23 |
| .NET SDK | latest stable .NET 10 LTS servicing release |
| Node.js | 26 LTS |
| Python | 3.15.3 stable |
| CMake | 4.5.1 stable |
| GitHub Actions | current stable major action releases |

The Android Gradle Plugin 9.5 line requires Gradle 9.6 or newer and uses JDK 17 as its documented baseline. AGP 9.x includes built-in Kotlin support, so the old `org.jetbrains.kotlin.android` plugin has been removed from the Android module. Kotlin 2.5.0 is not pinned separately because its published compatibility range does not include AGP 9.5.x; the Android build uses AGP's supported integrated Kotlin configuration.

## Platform projects

| Path | Purpose |
|---|---|
| `android/` | Native Kotlin Android application; debug APK built by the Build workflow |
| `dotnet/SystemMonitor.Windows/` | Windows Forms desktop monitor, built on Windows Server 2025 with the current stable Visual Studio image (Visual Studio 2027 as of December 2026) |
| `native/` | Shared C++17 system metadata library and smoke test |
| `core/` | Python system metrics API |
| `main.py`, `index.html`, `style.css`, `app.js` | Local web dashboard and HTTP service |
| `tests/` | Python unit tests |
| `.github/workflows/build.yml` | Multiplatform build pipeline |

## Local Python dashboard

```sh
python -m pip install -r requirements.txt
python main.py
```

Open http://127.0.0.1:8765 on the same device. The service binds to loopback only.

## Android

The Android app uses AGP 9.5.3, Gradle 9.9.4, JDK 17 and built-in Kotlin. The Build workflow builds a debug APK and uploads it as an individual APK asset in the GitHub Release. Windows and Linux builds are also published as separate, directly downloadable files (EXE, DEB and AppImage), not archive bundles.

## Windows

The Windows Forms app targets .NET 10 LTS. The Build workflow installs the latest stable servicing SDK from the .NET 10 channel, then builds and publishes the app.

## Native C++

The Build workflow installs CMake 4.5.1, configures the C++17 project with Ninja, compiles it and runs CTest. The native library is not yet connected to Android through JNI.

## Optional Termux integration (architecture plan)

Termux is planned as an optional local Linux-tools companion for the Android application. It is not a replacement for Android's native monitoring APIs, and the Android app must continue to work when Termux is absent.

### Responsibilities

- **System Monitor (Kotlin):** primary UI, Android-supported device metrics, permission explanations, connection status, task approvals, output display and history.
- **Termux:** user-installed command-line tools and scripts, such as Python, Bash, Git, Clang, CMake, SQLite and diagnostic utilities available inside the Termux environment.
- **Termux:API:** optional access to supported Android features through its own companion app and user-granted permissions. It does not expose every Android system metric.
- **Shizuku/Sui and Root integrations:** separate optional providers. They must not be required for the basic Termux bridge or normal monitoring.

### Proposed connection: Termux RUN_COMMAND

Use Termux's documented `com.termux.RUN_COMMAND` intent and `RunCommandService` for explicit command requests. The integration must:

1. Detect whether the official Termux package and compatible command service are available.
2. Explain that the user must enable external-app command access in Termux settings and grant the documented `com.termux.permission.RUN_COMMAND` permission to System Monitor where required by the installed Termux version.
3. Offer a small, visible allowlist of built-in diagnostic tasks rather than accepting arbitrary shell text from the dashboard.
4. Pass the executable path, arguments and working directory as separate intent fields; never concatenate user input into a shell command.
5. Request execution only after the user starts or approves the task.
6. Receive and display the exit code and standard output when the installed Termux version supports result callbacks.
7. Apply timeouts, output-size limits, cancellation and clear error states.
8. Keep the connection local; do not expose a network listener or remote command endpoint.

Example task names for the future allowlist: environment summary, CPU/memory snapshot using data available to the Termux user, storage-space summary for accessible paths, tool-version report, and project-folder diagnostics. The bridge must not claim that Termux can read protected Android process data or hardware counters that Android does not expose to it.

### Security and privacy

- No automatic command execution on app launch or device boot.
- No hidden background shell, remote shell, or arbitrary command editor in the initial integration.
- Show the exact task name and purpose before execution.
- Do not request Root or Shizuku just to connect to Termux.
- Do not transmit private files, environment variables, tokens or command output outside the device.
- Store task history locally and let the user clear it.
- Treat Termux output as untrusted text; never execute returned output as another command.
- If Termux or its permission is unavailable, show a helpful status and keep native System Monitor functions working.

### Planned interface

The Android app will have an **Advanced → Termux** page with installation detection, connection readiness, supported-task list, explicit Run/Cancel controls, output and exit status, and a short troubleshooting panel. Termux:API availability will be shown separately from RUN_COMMAND availability.

### Implementation status

The first Android integration milestone is now present in Kotlin: a user-started Termux detection/permission check, a fixed `printf` handshake through `com.termux.RUN_COMMAND`, and a result receiver that stores the handshake outcome locally. The Android screen exposes a **Connect to Termux** action and displays the latest bridge state.

This is a one-shot handshake, not yet the requested persistent bidirectional session. Persistent lifecycle management, heartbeat/reconnection, task allowlist, cancellation and on-device verification remain pending. The user must enable `allow-external-apps=true` in Termux and grant `com.termux.permission.RUN_COMMAND` to System Monitor in Android app permissions. No arbitrary shell input is accepted.

## Build workflow

The workflow at `.github/workflows/build.yml` intentionally selects stable release channels and excludes Alpha, Beta, RC, EAP, nightly and preview toolchains. Successful builds still need device-level Android and Windows runtime checks.
