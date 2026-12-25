# System Monitor — v1.26.12.1

System-monitoring project for Android, Wear OS, Linux, Windows and ChromeOS, using Kotlin, Java, C#/.NET, C, C++, Rust, Lua, Shell, Python and a PySide6 desktop interface.

<!-- SYSTEM-MONITOR-DASHBOARD:START -->
## GitHub Actions dashboard

🟢 **Latest build:** [success — run #313](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413)

- **Branch:** main
- **Commit:** \`cfbe3b4\`
- **Last update:** 2026-12-25T14:36:30Z

| Job | Status | Details |
|---|---|---|
| Android and Wear OS APKs | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898183) |
| Linux arm64 DEB and AppImage | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898397) |
| Detect infrastructure-as-code files for Prowler | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898488) |
| Windows arm64 EXE | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898599) |
| Windows x86 EXE | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898601) |
| Linux x86 32-bit DEB | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898607) |
| Linux x86 32-bit AppImage | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898618) |
| Build and test native C++17 library | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898623) |
| Windows x86_64 EXE | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898651) |
| Validate Python and native desktop sources | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898670) |
| Linux x86_64 DEB and AppImage | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898681) |
| PySide6 native desktop UI | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898688) |
| Athena breaking-change audit | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140898713) |
| Prowler IaC security scan | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160140963439) |
| CodeQL java-kotlin analysis | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141281726) |
| Marketplace quality and security checks | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141281741) |
| Independent quality and security audit | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141281759) |
| CodeQL python analysis | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141281777) |
| CodeQL cpp analysis | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141281784) |
| CodeQL csharp analysis | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141281817) |
| ChromeOS compatibility checks (Android and Linux) | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160141806854) |
| Independent compatibility validation | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160142207908) |
| Publish platform ZIPs to GitHub Packages (OCI) | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160142620259) |
| Prepare, verify and publish GitHub Release | success | [Logs](https://github.com/samuel-dev333/System-monitor/actions/runs/51800041413/job/160142620344) |

_Dashboard refreshed: 2026-12-25T15:10:13+00:00_
<!-- SYSTEM-MONITOR-DASHBOARD:END -->

## Versioning

System Monitor uses a four-part numeric version inspired by Minecraft Bedrock release numbering: `MAJOR.MINOR.UPDATE.REVISION`.

For `1.26.12.1`, `1` is the major version, `26` is the minor line, `10` is the update number, and the final `1` is a fixed revision marker. Only the third component changes for each update: `1.26.9.1` → `1.26.12.1`. Android's integer `versionCode` remains a separate, monotonically increasing platform identifier.

## Stable build toolchain (December 23, 2026)

| Tool | Version / channel |
|---|---|
| Android Gradle Plugin | 9.5.3 stable |
| Gradle | 9.9.4 stable |
| Android built-in Kotlin | AGP-managed Kotlin support; no separate kotlin-android plugin |
| JDK | 17 (AGP 9.5 documented baseline) |
| Android SDK | compile/target 36 (stable and available in SDK Manager), min 23 |
| .NET SDK | latest stable .NET 10 LTS servicing release |
| Rust | stable toolchain from Ubuntu runner packages | 
| Java | JDK 17 for Wear OS formatter and Android builds |
| Lua | Lua 5.4 for the optional extension host |
| GitHub Actions runtime | Node.js 24 (action-managed; no standalone Node app runtime) |
| Python | 3.15.3 stable |
| CMake | 4.5.1 stable (desktop); 3.31.6 Android SDK CMake |
| AppImage tooling | appimagetool 1.9.1 + type2-runtime 20251108 (stable, SHA-256 verified) |
| GitHub Actions | current stable major action releases |

The Android Gradle Plugin 9.5 line requires Gradle 9.6 or newer and uses JDK 17 as its documented baseline. AGP 9.x includes built-in Kotlin support, so the old `org.jetbrains.kotlin.android` plugin has been removed from the Android module. Kotlin 2.5.0 is not pinned separately because its published compatibility range does not include AGP 9.5.x; the Android build uses AGP's supported integrated Kotlin configuration.

## Release architecture matrix

| Platform | Separate deliverables |
|---|---|
| Android / ChromeOS Android apps | One universal phone/tablet APK with `x86`, `x86_64`, `armeabi-v7a` and `arm64-v8a` native libraries. ARM64 is the `arm64-v8a` ABI. |
| Wear OS | Separate standalone watch APK with the same four ABI filters; the interface is designed for round watch displays. |
| Windows | Separate EXEs for `x86`, `x86_64` and `ARM64`. |
| Linux DEB | Separate packages for `x86` (`i386`), `x86_64` (`amd64`) and `ARM64` (`arm64`). |
| Linux AppImage | Separate images for `x86`, `x86_64` and `ARM64`. |

Each Windows executable, Linux DEB and Linux AppImage is uploaded as its own GitHub Actions artifact and release asset. Linux x86_64 and ARM64 packages launch the native PySide6 desktop UI; 32-bit x86 packages provide the terminal monitor. The Android phone/tablet APK is the universal multi-ABI package; Wear OS has its own standalone APK. ChromeOS Android support reuses that same APK; Crostini packages remain separate Linux deliverables.

## Language architecture

The project uses Shell, C, C++, C#, Kotlin, Rust, Java and Lua in distinct roles. C/C++/Rust use native compilation; Java/Kotlin use the Android toolchain; C# uses .NET; Lua runs through its optional bounded extension host. See [docs/LANGUAGES.md](docs/LANGUAGES.md) for compiler, runtime, ABI and validation details.

## Platform projects

| Path | Purpose |
|---|---|
| `android/app/` | Native Kotlin Android application; universal debug APK built by the Build workflow; also the Android app route for supported ChromeOS devices |
| `android/wear/` | Standalone Wear OS Kotlin/Java application with watch-shaped UI and shared C/C++ JNI metrics ABI |
| `rust/system-monitor-core/` | Rust ABI facade and native snapshot validation |
| `extensions/lua/` | Lua 5.4 metrics presentation extension |
| `core/lua_extension_host.py` | Bounded Python-to-Lua extension adapter |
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

The Android phone/tablet app requires Android 7.0 (API 24) or newer because the supported Shizuku API requires API 24; it uses AGP 9.5.3, Gradle 9.9.4, JDK 17 and built-in Kotlin. The separate Wear OS app requires API 30 or newer. The Build workflow also compiles the standalone Wear OS module against the same stable Android SDK/NDK toolchain. It uploads two separate APK assets: the universal Android APK and the Wear OS APK. Windows and Linux builds are also published as separate, directly downloadable files (EXE, DEB and AppImage), not archive bundles.

## Wear OS

The `android/wear/` module is a separate standalone Wear OS application. It uses a compact, scrollable interface designed for round watch screens, refreshes local CPU/RAM/battery/uptime metrics every 30 seconds while visible, and links to the same C/C++ system snapshot through JNI. It does not require a phone companion, account, location permission, background service or privileged access. The build produces `System-monitor-v1.26.12.1-wearos.apk`; CI checks APK integrity, all four native ABIs and the watch/standalone manifest declarations. Physical-watch validation is still required before a production release.

## ChromeOS

ChromeOS support reuses the existing Android and Linux deliverables; it does not create a separate ChromeOS package. On Chromebooks that support Android apps, use the Android APK through a supported Android app distribution path. In the ChromeOS Linux development environment (Crostini), use the matching Linux architecture package (DEB or AppImage). The workflow checks package structure and manifest compatibility, but those checks are not a substitute for testing on a physical Chromebook.

The Android manifest declares touch input optional and the main activity resizable for Chromebook form factors. Wear OS is delivered as a separate watch-optimized APK with a standalone launcher, round-screen layout and low-overhead local metrics.

## Windows

The Windows Forms app targets .NET 10 LTS. The Build workflow installs the latest stable servicing SDK from the .NET 10 channel, then builds and publishes the app.

## Native hardware ABI

The `native/` module exports a versioned C-compatible ABI (`sm_get_snapshot`) implemented in C and wrapped by the C++17 facade. It reads CPU utilization, logical processor count, RAM, uptime and platform identity through read-only OS/kernel interfaces (`/proc` and `sysinfo` on Linux and Android; Windows system APIs on Windows). Android and Wear OS call the same implementation through JNI. Windows C# calls the exported ABI through `DllImport`/`P/Invoke`; the Rust facade validates the same ABI layout without duplicating hardware sampling, and the architecture-matched native DLL is embedded in each single-file EXE. There is no project-specific data translator between these languages: JNI, P/Invoke and the shared C ABI define their boundaries. Kernel drivers and OS permissions remain the hardware access boundary. GPU telemetry is not claimed by this ABI yet.

## Android integrations

The Android application uses native Android APIs. Optional Shizuku/Sui support requires the user to install and start the companion service and explicitly authorize this app. KernelSU and APatch status are detected by package presence only; the app does not execute privileged commands. Termux compatibility has been removed.

## Release Engineering and publication gates (v1.26.12.1)

A GitHub Release is created as a draft only after every required build, regression, compatibility and quality/security job succeeds. The workflow uploads the complete asset set, compares every remote asset name and byte size with local files, and publishes the draft only after verification.

Mandatory gates include all platform builds, native C++ tests, Rust, Java and Lua checks, Python/Shell/XML checks, regression tests, Super-Linter workflow/YAML validation, Semgrep security-pattern analysis, TruffleHog, OSV-Scanner, Anchore Syft/Grype SBOM and vulnerability checks, zizmor, CodeQL, conditional Prowler IaC scanning, dependency vulnerability audit, AppStream validation, APK/package integrity, and exact Windows PE/Linux ELF architecture checks. Python branch coverage is generated from unit tests and uploaded to Codecov through OIDC on eligible non-fork runs. Any failed, skipped, cancelled or inconclusive required job blocks publication.

Release assets include platform packages, SHA256SUMS, a JSON release manifest, a validation report and a CycloneDX SBOM for Python requirements. Anchore also publishes a separate CycloneDX source-tree SBOM as a workflow artifact; it is not a complete inventory of hosted runners, SDKs or platform runtimes. GitHub build-provenance attestations are generated for uploaded assets. The SBOM currently covers Python dependencies, not every operating-system or Android SDK component.

Checksums detect file changes when the checksum source is trusted. GitHub provenance is not the same as Android production signing or Windows Authenticode signing. The Android workflow currently produces a debug APK unless a separately configured production-signing process is added.

CI package checks do not prove runtime compatibility on every physical device. Android, Wear OS and ChromeOS hardware tests remain necessary.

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

CI publishes four independent OCI artifacts to GHCR, without adding ZIPs to GitHub Releases:

| Platform | Package | ZIP contents |
|---|---|---|
| Linux | `ghcr.io/samuel-dev333/system-monitor-linux:v1.26.12.1` | x86, x86_64 and ARM64 DEB + AppImage |
| Android | `ghcr.io/samuel-dev333/system-monitor-android:v1.26.12.1` | Universal phone/tablet APK |
| Wear OS | `ghcr.io/samuel-dev333/system-monitor-wearos:v1.26.12.1` | Standalone Wear OS APK |
| Windows | `ghcr.io/samuel-dev333/system-monitor-windows:v1.26.12.1` | x86, x86_64 and ARM64 EXE |

Each OCI package contains one ZIP with a `PACKAGE-MANIFEST.json` SHA-256 manifest. Download with ORAS:

```sh
oras pull ghcr.io/samuel-dev333/system-monitor-linux:v1.26.12.1 --output ./System-monitor-Linux
```

Publication runs only from `main` after platform builds and compatibility checks pass. It is independent of the GitHub Release asset upload job.
