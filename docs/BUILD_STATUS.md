# Build status — v0.5.10

## Previous run diagnosis

The v0.5.8 run (50406507386) completed the Android, Windows, Linux, C++ and independent compatibility builds successfully. Publication was blocked by the Marketplace quality/security job and CodeQL Java/Kotlin job.

- **CodeQL Java/Kotlin:** Gradle resource linking failed because launcher mipmaps were not generated in the CodeQL job.
- **OpenSSF Scorecard:** its result calculation completed, but publication was rejected because another job in the same workflow also requested `id-token: write`.
- **Super-Linter:** the default validator set produced unrelated formatting failures; actionlint did not recognize the configured Ubuntu 26.04 runner label; zizmor flagged missing Dependabot cooldown and an OSV action pin mismatch.
- **Prowler:** correctly skipped because no supported IaC directory was detected.

## v0.5.9 and v0.5.10 corrections

- Generate Android launcher resources before the CodeQL Kotlin Gradle build.
- Move Scorecard to a dedicated workflow with only the Scorecard job and OIDC permission.
- Add Dependency Review for pull requests.
- Scope Super-Linter to workflow/YAML validation and configure actionlint's Ubuntu 26.04 runner label.
- Keep zizmor as a dedicated workflow-security scan, fix Dependabot cooldowns and pin OSV-Scanner to the exact v2.8.0 commit.
- Add the MIT license and vulnerability disclosure policy.
- Remove the old Scorecard job and its stale release dependency from the build workflow.
- Increment Android versionCode to 20 and synchronize v0.5.10 labels.

## Verification policy

These are source changes, not evidence of a successful build. The v0.5.10 GitHub Actions run must finish before any build, scan or release success is claimed. Prowler may be skipped only when IaC detection succeeds and finds no supported IaC files. Physical-device testing remains separate from CI validation.
