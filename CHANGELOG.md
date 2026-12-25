## 1.26.12.1

- Add a separate standalone Wear OS application with a round-screen-friendly Kotlin interface and shared C/C++ JNI metrics.
- Build and verify a dedicated Wear OS APK alongside the universal Android APK; validate watch manifest declarations, APK integrity and all four native ABIs.
- Publish the Wear OS APK as an independent release asset and a separate GitHub Packages OCI artifact.
- Update Android versionCode from 44 to 45 and synchronize active platform identifiers to 1.26.12.1.
- Raise the phone/tablet app minimum from API 23 to API 24 to match the Shizuku API requirement; Android 7.0+ remains supported.
- Add a Rust facade for the shared C hardware ABI, a Java formatter used by the Wear OS UI, and a bounded Lua 5.4 extension host with tests.
- Keep Wear OS monitoring local and read-only, without location access, privileged commands, or a required phone companion.

## 1.26.11.1

- Redesign the Android dashboard with grouped device metrics, permissions and integration status.
- Add the official Shizuku/Sui API and explicit authorization status; detect KernelSU, APatch and SU manager packages without executing privileged commands.
- Remove Termux integration and its manifest declarations and components.
- Add Android network state, Wi-Fi settings entry point, activity-recognition permission flow and clearer battery/usage access controls.
- Advance Android versionCode from 43 to 44 and synchronize active platform release identifiers to 1.26.11.1.
- Add the README build dashboard updater with event-driven refreshes and a five-minute scheduled refresh.

## 1.26.10.1

- Fix CodeQL Java/Kotlin capture by disabling Gradle build-cache reuse and forcing Android compile tasks to execute during the traced build; keep the security analysis enabled.
- Make the Prowler IaC job report an explicit successful “not applicable” result when no supported IaC files exist, rather than silently showing the job as skipped.
- Expand IaC detection to cover root-level Terraform files and supported infrastructure directories, while excluding generated/build folders and unrelated YAML.
- Advance Android `versionCode` from 42 to 43 and synchronize platform artifacts, package references, app labels and release metadata to `1.26.10.1`.

## 1.26.10.1

- Add three separate OCI packages in GitHub Packages: Linux ZIP (x86, x86_64 and ARM64 DEB + AppImage), Android ZIP (universal APK), and Windows ZIP (x86, x86_64 and ARM64 EXE).
- Validate deterministic ZIP archives and embedded SHA-256 manifests before publishing them to GHCR with ORAS.
- Keep package publication separate from GitHub Releases; the release job and its asset list remain unchanged.
- Advance Android versionCode from 41 to 42.

## 1.26.10.1

- Apply the corrected version convention: only the third component advances for each update (`1.26.7.1` → `1.26.10.1`); the first, second and fourth components remain fixed.
- Synchronize Android, Windows, Linux, ChromeOS, package names, workflow identifiers, app labels and release metadata to `1.26.10.1`.
- Advance Android `versionCode` from 40 to 41; this platform identifier is separate from the four-part product version.
- Re-run the full multiplatform build, independent compatibility validation, regression tests, CodeQL and security gates before publishing this version.

## 1.26.7.2

- Fix the independent quality audit environment by installing the Qt runtime libraries `libegl1`, `libgl1` and `libxkbcommon0` before running PySide6 regression tests.
- Explicitly disable CodeQL overlay databases for this workflow; C++, Java/Kotlin and C# retain their manual traced builds and full database analysis without incompatible overlay warnings.
- Keep the NuGet dependency snapshot workflow unchanged: the snapshot succeeded; the cache write-scope warning is emitted by GitHub's managed dependency-submission token, not the repository build.
- Advance the Android versionCode to 40 and synchronize all platform/package metadata to `1.26.7.2`.

## 1.26.7.2

- Adopt the four-part `MAJOR.MINOR.PATCH.REVISION` version format inspired by Minecraft Bedrock; `7` is the patch/update number and the final `1` is its revision.
- Synchronize Android, Windows, Linux, ChromeOS, package names, workflow labels and release metadata to `1.26.7.2`; advance Android `versionCode` to 39.
- Install the desktop GUI dependency set in the independent quality audit so the complete regression suite can import and test the PySide6 UI.
- Replace the privileged `workflow_run` dashboard trigger with a main-branch push trigger, wait for the matching build run, and scope write permissions to the dashboard job.
- Keep publication blocked until all platform builds, tests, compatibility checks and security gates pass.

## 0.6.11

- Keep Android compileSdk/targetSdk at API 36 because the GitHub runner's SDK Manager does not currently expose the API 37 platform package; do not substitute the Android 18/API 38 beta.
- Advance Android versionCode to 38 and synchronize versionName, platform artifact labels and visible app versions to 0.6.11.
- Retain the 0.6.10 native ABI compile fix and the source-scoped Python coverage correction while the full matrix is revalidated.

## 0.6.10

- Fix the native C ABI test compilation by including the standard definition of NULL.
- Replace snprintf-based ABI text copying with an explicitly bounded copy that always null-terminates and removes compiler format-truncation warnings.
- Keep the added ABI contract tests for null pointers, undersized output buffers, memory bounds and CPU percentage bounds.
- Synchronize Android versionName to 0.6.10 and advance versionCode to 37; synchronize active release identifiers and documentation.

## 0.6.9

- Fix Python branch-coverage collection by restricting measured sources to project modules, avoiding missing source files from PySide6/Shiboken internals; pin coverage to 7.18.0.
- Pin tested Python runtime dependencies to stable releases: psutil 7.2.2, PyInstaller 6.22.3, WMI 1.5.1 and PySide6 6.12.1.
- Replace moving AppImage continuous-build downloads with immutable stable appimagetool 1.9.1 and type2-runtime 20251108 assets, verifying published SHA-256 digests before packaging.
- Move Android compile/target SDK to stable API 37; keep Android 18/API 38 beta out of the build.
- Declare the overlay permission used by the Game Booster and remove permission prompts and manifest entries for location, nearby Wi-Fi and body-sensor access that were not connected to data collection.
- Synchronize Android versionName to 0.6.9 and advance versionCode to 36; update visible Android and Windows version labels.
- Synchronize active build, dashboard, AppStream and documentation identifiers to 0.6.9.

## 0.6.8

- Install the native EGL, OpenGL and XKB runtime libraries required by PySide6 on Ubuntu runners before importing Qt or building the desktop executable.
- Compare Athena against the actual previous push commit (or pull-request base SHA) instead of its automatic baseline, preserving fail-on-breaking checks while limiting analysis to the intended change range.
- Synchronize Android versionName to 0.6.8 and advance versionCode to 35.
- Synchronize active build, dashboard and release identifiers to 0.6.8.

## 0.6.7

- Fix NuGet automatic dependency submission on Linux by enabling Windows targeting during .NET restore.
- Set Android versionName to 0.6.7 and advance versionCode to 34.
- Synchronize active build, dashboard and release identifiers to 0.6.7.
- Keep workflow token permissions least-privilege; the GitHub-managed NuGet submission workflow has its own permissions.

# Changelog

## 0.6.6

- Fix the invalid duplicate `runner` and `build_mode` YAML keys in the CodeQL Python matrix that prevented GitHub Actions from creating jobs.
- Synchronize the multiplatform workflow, Android versionName, release identifiers and metadata to 0.6.6.
- Advance Android versionCode to 33.
- Keep the universal APK build gated by native ABI verification and the full compatibility/security pipeline.

## 0.6.5

- Correct the native desktop CI validation step so the full regression suite installs its PySide6 test dependency.
- Remove the obsolete JavaScript audit step after eliminating the local web dashboard.
- Advance Android versionCode to 32 and synchronize active release identifiers to 0.6.5.

## 0.6.4

- Remove the local HTML/CSS/JavaScript dashboard and its Python HTTP server; no loopback listener or local browser UI remains.
- Preserve the shared Python system-metrics layer and native PySide6 desktop interface.
- Build Linux x86_64 and ARM64 packages from the native PySide6 application; keep 32-bit x86 packages as terminal-based Python monitor builds.
- Keep compiler, SDK, package-manager and build-tool download sources required by GitHub Actions.
- Advance Android versionCode to 31 and synchronize active release identifiers to 0.6.4.

## 0.6.3

- Fix compatibility and release artifact validation by excluding the separately uploaded source SBOM using its actual *-source-sbom artifact name.
- Add a versioned C-compatible native hardware ABI implemented in C and wrapped by the C++17 facade.
- Read CPU utilization, logical processor count, physical memory, uptime and platform identity through native Windows APIs or Linux/Android kernel interfaces.
- Connect Android JNI and Windows C# P/Invoke directly to the same native ABI; embed the architecture-matched Windows native library in each single-file EXE.
- Add C and C++ ABI smoke tests and advance Android versionCode to 30.

## 0.6.2

- Build the Android APK as one universal package containing native C++ libraries for `x86`, `x86_64`, `armeabi-v7a` and `arm64-v8a` (ARM64).
- Use the stable Android NDK r30 and connect the native C++ system metadata library to the Android app through JNI.
- Keep Windows EXEs as separate `x86`, `x86_64` and `ARM64` artifacts.
- Publish Linux DEB and AppImage packages as separate artifacts for `x86`, `x86_64` and `ARM64`.
- Fix the compatibility validator's `unzip | grep -q` pipefail/SIGPIPE failure by validating APK contents with a ZIP-based Python checker.
- Preserve CodeQL manual build mode; overlay database fallback messages are informational and the analyses completed successfully.

## 0.6.1

- Pin the Athena GitHub Action to its verified full commit SHA in both workflows.
- Scope `pull-requests: write` to the Athena audit job instead of granting it workflow-wide.
- Disable Grype's shared database cache in the Marketplace scan to avoid concurrent cache-reservation conflicts.
- Preserve CodeQL manual build mode for C++, C# and Kotlin/Java; overlay fallback messages remain informational.
- Advance Android `versionCode` to `28` and synchronize the application version to `0.6.1`.

## 0.6.0

- Synchronize Android, Windows, Linux, web dashboard, AppStream, documentation and GitHub Actions release identifiers to `0.6.0`.
- Advance Android `versionCode` to `27` while setting `versionName` to `0.6.0`.
- Collect aggregate and per-core CPU utilization from one shared sampling interval, avoiding separate waits and inconsistent readings.
- Add regression coverage for the single-sample CPU metrics path.
- Preserve existing platform targets, architecture checks, security scans and release publication gates.

## 0.5.16

- Exclude the CycloneDX source SBOM from the installer-only compatibility artifact set, preserving the exact ten-package validation.
- Pass TruffleHog container version `3.100.2` without the `v` prefix so the GHCR image tag resolves.
- Run OSV-Scanner and zizmor with `if: always()` so later independent security checks are not skipped after an earlier scanner failure.
- Keep CodeQL manual build mode for C++, C# and Kotlin/Java; overlay fallback warnings are non-fatal.

## 0.5.15

- Correct the Super-Linter YAML indentation and remove every explicit false validator toggle, keeping validator selection inclusion-only.
- Preserve Semgrep, Codecov, Anchore Syft/Grype, SARIF reporting and all existing CI checks from v0.5.14.
- Synchronize Android versionCode 25, versionName 0.5.15 and all active release artifact labels.

## 0.5.14

- Fix Super-Linter configuration by removing conflicting mixed include/exclude validator settings.
- Add Semgrep 1.190.0 security-pattern analysis with SARIF upload to GitHub code scanning.
- Add Codecov v7.1.1 OIDC coverage uploads for Python unit tests; fork pull requests do not request upload credentials.
- Add Anchore Syft v0.24.4 CycloneDX source SBOM generation and Grype v7.4.2 vulnerability scanning; high/critical findings block release and SARIF is uploaded.
- Synchronize Android versionCode 24, versionName 0.5.14 and all release labels.

## 0.5.13

- Rebuild the main workflow from the canonical single-job layout, removing duplicate Scorecard, Prowler and release sections.
- Isolate Scorecard in its own workflow and remove it from the build workflow's release dependencies.
- Recreate the Super-Linter environment block with a correctly quoted YAML filter and explicit workflow/YAML validators.
- Synchronize Android versionCode 23, versionName 0.5.13 and all release artifact labels.

## 0.5.12

- Restore the complete repository tree and preserve all existing application, native, build, test and documentation files.
- Reapply the CI corrections on top of the full source tree instead of replacing unrelated repository paths.
- Synchronize Android versionCode 22, versionName 0.5.12 and every release artifact label.

## 0.5.11

- Fix the Super-Linter file-filter YAML value that prevented GitHub from parsing and scheduling the build workflow.
- Confirm the Scorecard job remains isolated in its dedicated workflow and is no longer referenced by the release job.
- Synchronize Android versionCode 21, versionName 0.5.11 and all release artifact labels.

## 0.5.10

- Remove the legacy in-workflow Scorecard job so OIDC publication is handled only by the isolated Scorecard workflow.
- Correct the release job dependency list to match the isolated security workflows.
- Keep Super-Linter's workflow checks aligned with the custom Ubuntu 26.04 runner label and preserve dedicated zizmor scanning.
- Synchronize Android versionCode 20, versionName 0.5.10 and all release artifact labels.

## 0.5.9

- Fix the CodeQL Java/Kotlin build by generating the Android launcher resources before Gradle resource linking.
- Isolate OpenSSF Scorecard in its own OIDC-only workflow and make publication rejection fail visibly.
- Add Dependency Review for pull requests using the latest stable v5.0.1 action.
- Narrow Super-Linter to workflow/YAML validation, configure the Ubuntu 26.04 runner label, and grant only the status permission needed for its annotations.
- Correct the OSV-Scanner v2.8.0 immutable commit pin and add a seven-day Dependabot cooldown.
- Add the MIT license file and a coordinated vulnerability disclosure policy.
- Synchronize Android versionCode 19, versionName 0.5.9 and all release artifact labels.
- Keep release publication blocked until every required build, test, compatibility check and security gate passes.

## 0.5.8

- Add pinned GitHub Marketplace checks: Super-Linter, TruffleHog, OSV-Scanner, zizmor, CodeQL and OpenSSF Scorecard.
- Add conditional Prowler IaC scanning; it runs only when supported infrastructure directories contain IaC files.
- Configure Dependabot for GitHub Actions, Python, Gradle and NuGet dependency updates.
- Pin workflow Actions to immutable commit SHAs and disable persisted checkout credentials.
- Fix Windows ARM64 PE validation by reading the COFF machine field directly, avoiding GNU objdump's unsupported ARM64 PE parsing.
- Synchronize Android versionCode 18, versionName 0.5.8 and all release artifact labels.
- Keep release publication blocked until all required builds, scans, tests and compatibility checks pass.


## 0.5.7

- Fix DEB package validation by capturing the full package listing before searching, avoiding a false SIGPIPE failure under pipefail.
- Synchronize Android versionCode 17, versionName 0.5.7, desktop labels, package names and release metadata.
- Keep release publication blocked unless every build, regression, compatibility and security gate passes.
- Add an engineering plan for a secure extension system, extension SDK, build profiles and expanded package formats; these are proposals, not shipped features.

## 0.5.6

- Correct the release job indentation so GitHub Actions recognizes it as a job under the jobs section.
- Repair the AppStream validation shell step and keep metadata validation inside the quality audit.
- Preserve exact architecture checks, draft-first release publication, remote asset verification, SHA-256, SBOM and provenance gates.
- Synchronize Android versionCode 16, versionName 0.5.6 and all visible application version labels.

## 0.5.5 (superseded CI iteration)

- Added release manifest generation, SHA-256 checksums, validation report and CycloneDX SBOM for Python dependencies.
- Added GitHub build-provenance attestations and draft-first publication with remote asset verification.
- Added release-engineering documentation and the requested feature roadmap.
- The v0.5.5 workflow configuration was invalid and did not produce a successful build or release; this iteration is superseded by v0.5.6.

## 0.5.1

- Add AppStream metadata to Linux DEB and AppImage packages, including the 32-bit x86 AppImage, using the canonical `/usr/share/metainfo/system-monitor.appdata.xml` path.
- Upgrade `actions/download-artifact` from v6 to v7 so the release job runs on Node.js 24 instead of the forced Node.js 24 compatibility mode from Node.js 20.
- Synchronize Android versionCode 11 and versionName 0.5.1, and update the displayed app version.


## 0.5.0

- Add an integrated Game Booster diagnostics screen with 15 tools: thermal history, optional overlay, FPS availability, CPU, GPU capability, battery, RAM history, network, sensors, report export, developer diagnostics, bounded benchmarks, thermal limitation status, session comparison and dashboard customization.
- Use only public Android APIs and clearly disclose metrics that the operating system does not expose to ordinary apps.
- Synchronize Android versionCode 10 and versionName 0.5.0.


## 0.4.9

- Add thermal-status monitoring on Android 10+ with lifecycle-safe listener registration and a fallback on older versions.
- Display battery temperature when exposed by the device and show Usage Access authorization state.
- Add optional last-24-hour app usage summaries through UsageStatsManager; the user must enable Usage Access in Android Settings.
- Keep privileged BATTERY_STATS, notification access, overlays and cross-app performance manipulation out of this release.
- Increment Android versionCode to 9 and versionName to 0.4.9.


## 0.4.8

- Add a native Game Booster section that detects Android-classified games and provides direct launch shortcuts.
- Keep the feature compatible with Android 8+ game categorization and clearly document that CPU/GPU scheduling remains system-controlled.
- Increment Android versionCode to 8 and versionName to 0.4.8.

## 0.4.7

- Add user-started allowlisted Termux RUN_COMMAND tasks for kernel, accessible storage, battery and Wi-Fi diagnostics.
- Detect Termux and the separate Termux:API companion independently; limit callback output and store the latest task result locally.
- Increment Android versionCode to 7 and versionName to 0.4.7.


## 0.4.6

- Align all multiplatform artifact names and release metadata on version 0.4.6.
- Run validation and build jobs on every pushed branch, not only on main.
- Increment Android versionCode to 6 and versionName to 0.4.6.


## 0.4.5

- Add Android internal-storage usage, battery state, cumulative network traffic, sensor inventory and uptime to the dashboard.
- Preserve existing Termux, permission, foreground-service and safe file-picker actions.
- Increment Android versionCode to 5 and versionName to 0.4.5.


## 0.4.4

- Add the square System Monitor logo to Windows executables and Linux DEB packages.
- Keep square and round launcher icons in the Android APK.
- Publish APK, EXE, DEB and AppImage outputs as individual GitHub Release assets.
- Preserve all seven platform and architecture build targets.

# Changelog

## 0.4.1

- Establish a documented, consistent project layout.
- Record the roles of Android, Windows, Python, native C/C++, frontend, tests, and CI.
- Clarify that the C# Android host is a separate prototype, not integrated into the Gradle APK.
- Document the read-only privileged-diagnostics boundary.
- State build-validation limitations accurately.

