# Build status — v0.5.9

## Previous run diagnosis

The v0.5.8 run (50406507386) completed the Android, Windows, Linux, C++ and independent compatibility builds successfully. The release was not published because the Marketplace quality/security job and CodeQL Java/Kotlin job failed.

- **CodeQL Java/Kotlin:** Gradle resource linking failed because the workflow had not generated the square and round Android launcher mipmaps before invoking `assembleDebug`.
- **OpenSSF Scorecard:** Scorecard calculated the repository assessment, but its API rejected publication because another job in the same workflow also requested `id-token: write`.
- **Super-Linter:** the broad default validator set produced unrelated formatting/style failures; actionlint did not recognize the configured Ubuntu 26.04 runner label; zizmor also flagged missing Dependabot cooldown and an OSV action pin that did not match the v2.8.0 tag.
- **Prowler:** correctly skipped because no supported IaC directory was detected. This is an allowed conditional skip.

## v0.5.9 corrections

- Generate Android launcher resources in the CodeQL Kotlin job before the Gradle build.
- Move Scorecard into a dedicated workflow containing only the Scorecard job with OIDC permission.
- Add a separate pull-request Dependency Review workflow.
- Scope Super-Linter to workflow/YAML validation, teach actionlint about the Ubuntu 26.04 runner label, and keep application-language validation in the dedicated build, test and CodeQL jobs.
- Pin OSV-Scanner to the exact commit behind v2.8.0 and add seven-day Dependabot cooldowns.
- Add the declared MIT license and a vulnerability disclosure policy.
- Increment Android versionCode to 19 and synchronize all v0.5.9 labels.

## Verification policy

These are source changes, not evidence of a successful build. The v0.5.9 GitHub Actions run must finish before any build, scan or release success is claimed. A skipped Prowler job is acceptable only when the IaC detection job succeeds and finds no supported IaC files. Physical-device testing remains separate from CI validation.
