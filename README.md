# System Monitor — v1.26.10.1

System-monitoring project for Android, Linux, Windows and ChromeOS, using native Kotlin, C#/.NET, C/C++, Python, Shell and a PySide6 desktop interface.

<!-- SYSTEM-MONITOR-DASHBOARD:START -->
## GitHub Actions dashboard

🟡 **Latest build:** [In Progress — run #229](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666)

- **Branch:** main
- **Commit:** 7f3a490
- **Last update:** 2026-12-25T13:35:26Z

| Job | Status | Details |
|---|---|---|
| ⚪ Android universal APK | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119304611) |
| ⚪ Validate Python and native desktop sources | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119304906) |
| ⚪ Athena breaking-change audit | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119304973) |
| ⚪ PySide6 native desktop UI | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119304974) |
| ⚪ Linux arm64 DEB and AppImage | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305001) |
| ⚪ Build and test native C++17 library | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305002) |
| ⚪ Linux x86_64 DEB and AppImage | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305084) |
| ⚪ Linux x86 32-bit DEB | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305099) |
| ⚪ Detect infrastructure-as-code files for Prowler | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305134) |
| ⚪ Windows x86 EXE | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305189) |
| ⚪ Windows arm64 EXE | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305244) |
| 🟡 Windows x86_64 EXE | in progress | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305271) |
| ⚪ Linux x86 32-bit AppImage | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119305428) |
| ⚪ Prowler IaC security scan | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119324144) |
| ⚪ Marketplace quality and security checks | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119324151) |
| ⚪ CodeQL ${{ matrix.language }} analysis | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119324299) |
| ⚪ Independent quality and security audit | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119324389) |
| ⚪ ChromeOS compatibility checks (Android and Linux) | cancelled | [Open job](https://github.com/samuel-dev333/System-monitor/actions/runs/51793259666/job/160119324951) |

<!-- SYSTEM-MONITOR-DASHBOARD:END -->

## Versioning

System Monitor uses a four-part numeric version inspired by Minecraft Bedrock release numbering: `MAJOR.MINOR.UPDATE.REVISION`.

For `1.26.10.1`, `1` is the major version, `26` is the minor line, `10` is the update number, and the final `1` is a fixed revision marker. Only the third component changes for each update: `1.26.9.1` → `1.26.10.1`. Android's integer `versionCode` remains a separate, monotonically increasing platform identifier.

## Stable build toolchain (December 23, 2026)

| Tool | Version / channel |
|---|---|
| Android Gradle Plugin | 9.5.3 stable |
| Gradle | 9.9.4 stable |
| Android built-in Kotlin | AGP-managed Kotlin support; no separate kotlin-android plugin |
| JDK | 17 (AGP 9.5 documented baseline) |
| Android SDK | compile/target 36 (stable and available in SDK Manager), min 23 |
| .NET SDK | latest stable .NET 10 LTS servicing release |
| GitHub Actions runtime | Node.js 24 (action-managed; no standalone Node app runtime) |
| Python | 3.15.3 stable |
| CMake | 4.5.1 stable (desktop); 3.31.6 Android SDK CMake |
| AppImage tooling | appimagetool 1.9.1 + type2-runtime 20251108 (stable, SHA-256 verified) |
| GitHub Actions | current stable major action releases |

The Android Gradle Plugin 9.5 line requires Gradle 9.6 or newer and uses JDK 17 as its documented baseline. AGP 9.x includes built-in Kotlin support, so the old `org.jetbrains.kotlin.android` plugin has been removed from the Android module. Kotlin 2.5.0 is not pinned separately because its published compatibility range does not include AGP 9.5.x; the Android build uses AGP's supported integrated Kotlin configuration.

## Release architecture matrix

| Platform | Separate deliverables |
|---|---|
| Android / ChromeOS Android apps | One universal APK with `x86`, `x86_64`, `armeabi-v7a` and `arm64-v8a` native libraries. ARM64 is the `arm64-v8a` ABI. |
| Windows | Separate EXEs for `x86`, `x86_64` and `ARM64`. |
| Linux DEB | Separate packages for `x86` (`i386`), `x86_64` (`amd64`) and `ARM64` (`arm64`). |
| Linux AppImage | Separate images for `x86`, `x86_64` and `ARM64`. |

Each Windows executable, Linux DEB and Linux AppImage is uploaded as its own GitHub Actions artifact and release asset. Linux x86_64 and ARM64 packages launch the native PySide6 desktop UI; 32-bit x86 packages provide the terminal monitor. The Android APK is the only universal multi-ABI package. ChromeOS Android support reuses that same APK; Crostini packages remain separate Linux deliverables.

## Platform projects

| Path | Purpose |
|---|---|
| `android/` | Native Kotlin Android application; debug APK built by the Build workflow; also the Android app route for supported ChromeOS devices |
| `dotnet/SystemMonitor.Windows/` | Windows Forms desktop monitor, built on Windows Server 2025 with the current stable Visual Studio image (Visual Studio 2027 as of December 2026) |
| ChromeOS | Android APK on ChromeOS devices with Android app support; x86_64/ARM64 Linux packages through the ChromeOS Linux development environment (Crostini) |
| `native/` | Shared C++17 system metadata library and smoke test |
| `core/` | Python system metrics API |
| `desktop/` | Native PySide6 desktop interface for Linux x86_64 and ARM64 |
| `system_info.py` | Terminal-based Python monitor for Linux x86 32-bit and CLI use |
| `tests/` | Python unit tests |
| `.github/workflows/build.yml` | Multiplatform build pipeline |

## Native Python desktop interface

Linux x86_64 and ARM64 desktop packages use the native PySide6 interface. Run it from source with `python -m pip install -r requirements.txt -r requirements-desktop.txt` followed by `python -m desktop.main`. Linux x86 32-bit keeps a terminal-based monitor; run `python system_info.py` to stream metrics as JSON. The project no longer includes a local web dashboard, HTTP server, browser UI, or loopback listener.

## Android

The Android app uses AGP 9.5.3, Gradle 9.9.4, JDK 17 and built-in Kotlin. The Build workflow builds a debug APK and uploads it as an individual APK asset in the GitHub Release. Windows and Linux builds are also published as separate, directly downloadable files (EXE, DEB and AppImage), not archive bundles.

## ChromeOS

ChromeOS support reuses the existing Android and Linux deliverables; it does not create a separate ChromeOS package. On Chromebooks that support Android apps, use the Android APK through a supported Android app distribution path. In the ChromeOS Linux development environment (Crostini), use the matching Linux architecture package (DEB or AppImage). The workflow checks package structure and manifest compatibility, but those checks are not a substitute for testing on a physical Chromebook.

The Android manifest declares touch input optional and the main activity resizable for Chromebook form factors. Wear OS and Galaxy Watch are not targets.

## Windows

The Windows Forms app targets .NET 10 LTS. The Build workflow installs the latest stable servicing SDK from the .NET 10 channel, then builds and publishes the app.

## Native hardware ABI

The `native/` module exports a versioned C-compatible ABI (`sm_get_snapshot`) implemented in C and wrapped by the C++17 facade. It reads CPU utilization, logical processor count, RAM, uptime and platform identity through read-only OS/kernel interfaces (`/proc` and `sysinfo` on Linux and Android; Windows system APIs on Windows). Android calls the same implementation through JNI. Windows C# calls the exported ABI through `DllImport`/`P/Invoke`; the architecture-matched native DLL is embedded in each single-file EXE. There is no project-specific data translator between C, C++ and C#. Kernel drivers and OS permissions remain the hardware access boundary. GPU telemetry is not claimed by this ABI yet.

## Optional Termux integration

The Android app provides a user-started local bridge through the documented `com.termux.RUN_COMMAND` intent and `RunCommandService`. Native monitoring remains available when Termux is absent.

### Allowlisted tasks

- Environment and kernel: `uname -a`.
- Accessible Termux home storage: `df -h` for the Termux home directory.
- Battery: `termux-battery-status`.
- Wi-Fi: `termux-wifi-connectioninfo`.

Battery and Wi-Fi tasks require both the separate Termux:API companion app and the `termux-api` package installed inside Termux. The app checks the companion package separately.

Each task runs only after the user presses its visible button. Executable paths and arguments are passed separately; arbitrary shell input is not accepted. Callback output is limited to 1,200 characters and the latest result is stored locally.

Install Termux, enable `allow-external-apps=true`, and grant `com.termux.permission.RUN_COMMAND` to System Monitor where requested. This is request/response execution, not a permanent session, live stream, cancellation system or full command history. No Root, Shizuku, network listener or remote shell is required. Returned output is treated as text and never executed.

## Release Engineering and publication gates (v1.26.10.1)

A GitHub Release is created as a draft only after every required build, regression, compatibility and quality/security job succeeds. The workflow uploads the complete asset set, compares every remote asset name and byte size with local files, and publishes the draft only after verification.

Mandatory gates include all platform builds, native C++ tests, Python/Shell/XML checks, regression tests, Super-Linter workflow/YAML validation, Semgrep security-pattern analysis, TruffleHog, OSV-Scanner, Anchore Syft/Grype SBOM and vulnerability checks, zizmor, CodeQL, conditional Prowler IaC scanning, dependency vulnerability audit, AppStream validation, APK/package integrity, and exact Windows PE/Linux ELF architecture checks. Python branch coverage is generated from unit tests and uploaded to Codecov through OIDC on eligible non-fork runs. Any failed, skipped, cancelled or inconclusive required job blocks publication.

Release assets include platform packages, SHA256SUMS, a JSON release manifest, a validation report and a CycloneDX SBOM for Python requirements. Anchore also publishes a separate CycloneDX source-tree SBOM as a workflow artifact; it is not a complete inventory of hosted runners, SDKs or platform runtimes. GitHub build-provenance attestations are generated for uploaded assets. The SBOM currently covers Python dependencies, not every operating-system or Android SDK component.

Checksums detect file changes when the checksum source is trusted. GitHub provenance is not the same as Android production signing or Windows Authenticode signing. The Android workflow currently produces a debug APK unless a separately configured production-signing process is added.

CI package checks do not prove runtime compatibility on every physical device. Android and ChromeOS hardware tests remain necessary.

See docs/RELEASE_ENGINEERING.md, docs/ROADMAP-0.5.8.md and docs/SECURITY-TOOLCHAIN.md. Roadmap and extension-system proposals are not represented as shipped until implemented and tested. See docs/EXTENSIONS-AND-BUILD.md for the extension and packaging design.

## Build workflow

Dependabot monitors GitHub Actions, Python, Gradle and NuGet dependencies weekly. Dependency Review checks dependency changes in pull requests. OpenSSF Scorecard runs in its own isolated workflow because its publication requires exclusive OIDC permissions. Marketplace Actions are pinned to full commit SHAs; Prowler runs only when IaC is present in designated infrastructure directories. See [the security toolchain](docs/SECURITY-TOOLCHAIN.md).

The workflow at `.github/workflows/build.yml` intentionally selects stable release channels and excludes Alpha, Beta, RC, EAP, nightly and preview toolchains. Successful builds still need device-level Android and Windows runtime checks.


## Advanced Android diagnostics (v0.4.9)

- Thermal status uses `PowerManager.OnThermalStatusChangedListener` on Android 10+; older versions show an unavailable status.
- Battery temperature is shown only when exposed by the device's standard battery broadcast.
- Optional app-usage summaries use `UsageStatsManager` for the last 24 hours. The user must enable **Usage access** manually in Android Settings.
- `SensorManager`, `BatteryManager` and `ActivityManager` provide the sensor inventory, battery and memory information shown by the dashboard.
- `BATTERY_STATS` is privileged and is not requested. Notification access and overlay windows are not enabled because current features do not need them. `PerformanceHintManager` is not used to imply control over third-party games.

## Game Booster (Android)

The native Game Booster section detects launchable apps that Android classifies as games (Android 8.0+), lists them alphabetically and opens the selected game. Detection follows the category declared by each installed app, so some games may not appear. The module does not kill background processes, change protected CPU/GPU settings, bypass thermal limits or claim artificial FPS gains. Android and the device firmware retain control of scheduling, graphics and thermal management.


## Game Booster module (v0.5.0)

The integrated Android module provides 15 diagnostics: thermal history/status, a user-controlled overlay, FPS availability disclosure, CPU information, GPU capability disclosure, battery diagnostics, RAM history, network traffic/latency check, sensor inventory, report export, developer diagnostics, bounded CPU/storage benchmark, thermal-limit status, session comparison and configurable dashboard. Overlay requires Android special-access authorization. FPS and detailed GPU counters for other apps are not exposed through ordinary public APIs on many devices; unavailable metrics are never fabricated. Benchmarks are short local tests and do not change system settings.


## Extension ecosystem and future packaging

The proposed extension architecture, trust model, SDK, build profiles and additional package formats are documented in [docs/EXTENSIONS-AND-BUILD.md](docs/EXTENSIONS-AND-BUILD.md). These are plans, not current app capabilities.


## GitHub Packages (OCI)

CI publishes three independent OCI artifacts to GHCR, without adding ZIPs to GitHub Releases:

| Platform | Package | ZIP contents |
|---|---|---|
| Linux | `ghcr.io/samuel-dev333/system-monitor-linux:v1.26.10.1` | x86, x86_64 and ARM64 DEB + AppImage |
| Android | `ghcr.io/samuel-dev333/system-monitor-android:v1.26.10.1` | Universal APK |
| Windows | `ghcr.io/samuel-dev333/system-monitor-windows:v1.26.10.1` | x86, x86_64 and ARM64 EXE |

Each OCI package contains one ZIP with a `PACKAGE-MANIFEST.json` SHA-256 manifest. Download with ORAS:

```sh
oras pull ghcr.io/samuel-dev333/system-monitor-linux:v1.26.10.1 --output ./System-monitor-Linux
```

Publication runs only from `main` after platform builds and compatibility checks pass. It is independent of the GitHub Release asset upload job.
