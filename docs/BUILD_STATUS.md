# Build status

## Stable toolchain updated — December 16, 2026

- Android Gradle Plugin: 9.5.3 stable.
- Gradle: 9.9.4 stable; AGP 9.5 requires at least Gradle 9.6.
- Android Kotlin: AGP built-in Kotlin enabled; removed the separate `org.jetbrains.kotlin.android` plugin to avoid the deprecated integration path.
- JDK: 17, the documented baseline for AGP 9.5.
- Node.js: 26 LTS.
- Python: 3.15.3 stable.
- .NET: latest stable .NET 10 LTS servicing SDK.
- CMake: 4.5.1 stable.
- GitHub Actions action references updated to current stable major releases.
- Workflow file: `.github/workflows/build.yml`; workflow display name and concurrency group use the Build identity.
- Windows job runner: `windows-2025` (Windows Server 2025 with the current stable Visual Studio image (Visual Studio 2027 as of December 2026)).

## Validation

The Build workflow configuration is committed, but the actual builds must be checked in the GitHub Actions run for the new commit. No build success is claimed until the jobs finish successfully.
