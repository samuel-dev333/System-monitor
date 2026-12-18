# Build status — v0.5.12

## Previous run diagnosis

The v0.5.8 run (50406507386) completed the Android, Windows, Linux, C++ and independent compatibility builds successfully. Publication was blocked by the Marketplace quality/security job and CodeQL Java/Kotlin job.

- **CodeQL Java/Kotlin:** Gradle resource linking failed because the CodeQL job had not generated the square and round Android launcher mipmaps before invoking `assembleDebug`.
- **OpenSSF Scorecard:** its result calculation completed, but publication was rejected because another job in the same workflow also requested `id-token: write`.
- **Super-Linter:** the broad default validator set produced unrelated formatting failures; actionlint did not recognize the configured Ubuntu 26.04 runner label; zizmor flagged missing Dependabot cooldown and an OSV action pin mismatch.
- **v0.5.10 workflow run:** GitHub rejected the workflow before job scheduling because the Super-Linter filter YAML value was missing its closing quote.
- **v0.5.11 tree:** the commit omitted untouched repository files. This v0.5.12 correction restores the complete source tree and reapplies the intended changes.

## Corrections in v0.5.9–v0.5.12

- Generate Android launcher resources before the CodeQL Kotlin Gradle build.
- Move Scorecard to a dedicated workflow with only the Scorecard job and OIDC permission.
- Add Dependency Review for pull requests.
- Scope Super-Linter to workflow/YAML validation and configure actionlint's Ubuntu 26.04 runner label.
- Keep zizmor as a dedicated workflow-security scan, fix Dependabot cooldowns and pin OSV-Scanner to the exact v2.8.0 commit.
- Add the MIT license and vulnerability disclosure policy.
- Remove the old Scorecard job and its stale release dependency from the build workflow.
- Repair the Super-Linter filter YAML syntax.
- Restore all original application, platform, native, script, test and documentation files.
- Increment Android versionCode to 22 and synchronize v0.5.12 labels.

## Verification policy

These are source changes, not evidence of a successful build. The v0.5.12 GitHub Actions run must start and finish before any build, scan or release success is claimed. Prowler may be skipped only when IaC detection succeeds and finds no supported IaC files. Physical-device testing remains separate from CI validation.
