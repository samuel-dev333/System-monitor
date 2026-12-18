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


## Release Engineering v0.5.6

- All build and validation jobs remain mandatory dependencies of the release job.
- Linux ELF and Windows PE checks validate exact target machine types.
- AppStream metadata includes the developer identifier required by current validation.
- Release generation produces SHA-256 checksums, a JSON manifest, a validation report and a Python dependency SBOM.
- GitHub build provenance is attested; assets are uploaded to a draft release and checked by remote filename and byte size before publication.
- Failed, skipped or inconclusive mandatory checks block publication.
- Physical-device runtime validation remains separate from structural CI checks.

The v0.5.6 workflow run must be inspected before claiming successful builds or publication.


The prior v0.5.5 workflow definition was invalid because the release job was placed outside the jobs map. v0.5.6 corrects the job indentation and the AppStream validation shell block. Verify the new Actions run before claiming success.
