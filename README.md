# System Monitor — v0.4.1

Multiplatform system-monitoring project using Kotlin/Java, C#, C/C++, Python, Shell (Bash/POSIX), and a shared web interface.

## Languages and components

| Language | Role |
|---|---|
| Kotlin / Java | Android application and platform integration |
| C# | Windows desktop application and separate .NET for Android prototype |
| C / C++ | Native system-information components |
| Python | System-information layer and local monitoring service |
| Shell (Bash/POSIX) | Read-only host diagnostics and development/CI automation |
| JavaScript / HTML / CSS | Web dashboard |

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
| `scripts/` | Read-only Shell diagnostics and automation helpers |
| `.github/workflows/` | CI workflows |
| `docs/` | Architecture and project documentation |

## Version 0.4.1

This is a development baseline. CI and platform builds still need to pass on their target runners, and device compatibility must be validated before describing the apps as production-ready.

## Shell scripts

The initial Shell utility is `scripts/system-report.sh`. It collects basic, read-only operating-system, kernel, architecture, uptime, and storage information. It does not install packages, change settings, access privileged data, or execute arbitrary commands supplied by the user.

Run on a compatible Bash or POSIX-like environment:

```sh
sh scripts/system-report.sh
```

## Security

Privileged diagnostics are designed around a read-only allowlist. Do not add arbitrary shell execution or commit credentials, API keys, signing keys, or local build outputs. Shell utilities must remain read-only unless a separate change is reviewed and explicitly approved.

## Build validation

See the workflow files under `.github/workflows/`. Android and Windows artifacts are produced only when their respective CI jobs complete successfully.
