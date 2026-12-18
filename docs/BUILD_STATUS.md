# Build status

## Current release candidate: v0.5.8

- Source branch: `main`.
- Android versionCode: 18.
- Android versionName: 0.5.8.
- Android Gradle Plugin: 9.5.3 stable.
- Gradle: 9.9.4 stable.
- Android Kotlin: AGP built-in Kotlin integration.
- JDK: 17.
- Node.js: 26 LTS.
- Python: 3.15.3 stable.
- .NET: latest stable .NET 10 LTS servicing SDK.
- CMake: 4.5.1 stable.
- GitHub Actions: pinned stable action commits.
- Linux runner: Ubuntu 26.04; Windows runner: Windows Server 2025.

## Previous run diagnosis: v0.5.7

Run `50403961228` completed with a failure in independent compatibility validation. All platform builds, ChromeOS compatibility checks and the independent quality/security audit passed. The release job was correctly skipped.

The remaining failure was specific to Windows ARM64 PE inspection: GNU `objdump` on the Ubuntu validation runner reported that the ARM64 executable's file format was not recognized. The v0.5.8 validator reads the DOS header, PE signature and COFF machine field using Python's standard library, then checks the exact machine code for x86, x64 or ARM64. It does not depend on objdump's PE/ARM64 support.

## Marketplace quality and security checks

- Super-Linter: source-code validation.
- TruffleHog: verified-secret detection on repository changes.
- OSV-Scanner: dependency vulnerability scanning.
- zizmor: static security audit of GitHub Actions workflows.
- CodeQL: static analysis for Python, JavaScript/TypeScript, C++, C# and Kotlin/Java.
- OpenSSF Scorecard: supply-chain posture assessment on pushes to `main`.
- Prowler: conditional IaC scan, enabled only when supported files exist in designated infrastructure directories.
- Dependabot: weekly update proposals for GitHub Actions, pip, Gradle and NuGet.

Third-party Actions are pinned to full commit SHAs. Checkout steps disable persisted Git credentials. Prowler does not receive cloud credentials and is not used as a cloud-account scanner in this repository.

## Required verification

The v0.5.8 commit must run through every mandatory job. No build, scan or release success is claimed until the live Actions run finishes and all required jobs pass.

Mandatory checks include all advertised platform builds, native C++ tests, Python regression tests (including PE-header parser tests), dashboard syntax, Super-Linter, TruffleHog, OSV-Scanner, zizmor, CodeQL, Scorecard, conditional Prowler IaC validation, dependency/security audit, AppStream metadata, APK integrity, DEB/AppImage contents and exact Linux ELF / Windows PE architecture validation.

## Publication gate

A failed, skipped, cancelled or inconclusive mandatory job blocks publication, except the Prowler job may be skipped when no IaC is present. The IaC detection job itself must succeed. Release assets are uploaded to a draft first; remote filenames and byte sizes must match local outputs before the draft can be published.

CI package checks do not prove runtime compatibility on every physical Android device or Chromebook. Those tests remain separate. The Android APK is debug-signed unless a production signing process and protected keystore are configured.
