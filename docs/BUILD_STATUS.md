# Build status — v0.6.1

## v0.6.1 validation status

- Synchronize active application, Android, AppStream, documentation and CI artifact identifiers to `0.6.1`.
- Android `versionCode` advances monotonically to `28`; `versionName` is `0.6.1`.
- Pin Athena to its verified full commit SHA in both workflows.
- Restrict `pull-requests: write` to the Athena audit job in `athena.yml`.
- Disable Grype's shared database cache to avoid concurrent cache reservation conflicts.
- Keep CodeQL manual build mode for compiled C++, C# and Kotlin/Java targets; overlay fallback warnings are informational.
- CI and device-level validation are pending. Do not treat this version as verified or published until all required checks pass.


## v0.5.13 run diagnosis

The v0.5.13 build run (50409235170) completed all Android, Linux and Windows builds, native C++ tests, Python/dashboard validation, ChromeOS compatibility checks, independent compatibility validation, the independent quality audit and all five CodeQL language analyses successfully. OpenSSF Scorecard also completed successfully in its isolated workflow (50409235184).

The Marketplace quality/security job failed before running TruffleHog, OSV-Scanner or zizmor. Super-Linter v9.0.0 rejected the configuration because it mixed explicit validator inclusion (`VALIDATE_GITHUB_ACTIONS=true`, `VALIDATE_YAML=true`) with an explicit exclusion (`VALIDATE_GITHUB_ACTIONS_ZIZMOR=false`). This was a configuration error, not an application-code finding.

## v0.5.16 corrections

- Remove the conflicting Super-Linter exclusion setting; keep workflow/YAML validators in inclusion-only mode and retain the dedicated zizmor action.
- Add Semgrep CLI 1.190.0 with security-audit and OWASP Top 10 rules, SARIF upload, and a high-confidence error threshold.
- Generate Python branch coverage and upload it through Codecov Action 7.1.1 using OIDC; uploads are skipped for fork pull requests and external upload errors do not block CI.
- Generate a CycloneDX source SBOM with Anchore Syft and scan it with Grype; high/critical vulnerability findings block release publication.
- Upload Semgrep and Grype SARIF reports to GitHub code scanning.
- Keep all existing builds, tests, CodeQL, Scorecard, TruffleHog, OSV-Scanner, zizmor, Dependency Review and conditional Prowler checks.
- Synchronize Android versionCode 24, versionName 0.5.16 and every active release label.

## Verification policy

These changes are committed configuration, not proof that v0.5.16 passed. The new GitHub Actions run must finish before any success or release publication is claimed. Codecov upload is best-effort and requires the repository to be enabled in Codecov. Physical-device Android and Chromebook testing remains separate from CI validation.


## v0.5.16 CI corrections

The workflow excludes `anchore-sbom.cdx.json` from the ten installer/package files used by the independent architecture validator. TruffleHog receives container version `3.100.2` (without the `v` prefix). OSV-Scanner and zizmor run with `if: always()` so one scanner startup failure does not skip the remaining checks. CodeQL manual build mode remains unchanged; overlay database fallback warnings are informational. The v0.5.16 Actions run must complete before this version can be considered verified or released.
