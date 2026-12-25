# Release Engineering

## Pipeline
1. Build every advertised platform and architecture.
2. Run Python, Rust, Java, Lua, Shell, XML, CMake, Android and Wear OS checks.
3. Run unit and regression tests.
4. Audit dependency consistency and known vulnerabilities.
5. Validate AppStream metadata.
6. Inspect APK, Windows PE, Linux DEB and AppImage structures.
7. Assert exact ELF/PE machine architecture for each target.
8. Generate a Python dependency SBOM, release manifest, SHA-256 checksums and validation report.
9. Create GitHub build-provenance attestations.
10. Create or update a draft GitHub Release.
11. Upload assets and compare remote names and byte sizes with local files.
12. Publish the draft only after comparison succeeds.

## Hard release gate
Any required job that fails, is skipped, is cancelled or is inconclusive blocks publication. No mandatory check may be bypassed with continue-on-error.

## Release assets
- Universal Android APK and standalone Wear OS APK.
- Windows x64, x86 and ARM64 EXE files.
- Linux amd64, ARM64 and i386 DEB files.
- Linux x86_64, ARM64 and i686 AppImages.
- SBOM-python.cdx.json: CycloneDX inventory of Python requirements.
- SHA256SUMS: hashes for the eleven platform packages and Python SBOM.
- release-manifest.json: version, source commit, sizes and SHA-256 values.
- RELEASE-VALIDATION.md: automated gate summary and limitations.

Release notes are extracted from the matching version section in CHANGELOG.md.

## Verification
Run sha256sum -c SHA256SUMS in the downloaded release directory. GitHub CLI can verify provenance with gh attestation verify against the repository and downloaded asset. Repeat for each asset. GitHub provenance is not a detached vendor code-signing certificate.

## Signing and trust boundaries
The Android workflow currently produces a debug APK. Production APK signing requires a separately managed keystore and protected CI secrets. Windows Authenticode signing requires a trusted certificate and protected signing workflow. The pipeline must not claim unsigned files are signed.

SHA-256 detects file changes only when the checksum source is trusted. The SBOM covers Python requirements, not every OS library, Android SDK, .NET runtime or build tool.

## Compatibility limits
ELF/PE headers, DEB metadata and APK structure prove package properties, not full runtime compatibility. Physical Android, Wear OS and Chromebook testing remains necessary. Unsupported counters must be reported as unavailable rather than fabricated.

## Recovery
If a published release is defective, stop promoting the download, withdraw or mark the release as draft, record the defect and source commit, prepare a new patch version, and repeat every mandatory gate. Do not silently replace the source of a distributed binary.
