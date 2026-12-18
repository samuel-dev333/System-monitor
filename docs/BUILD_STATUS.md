# Build status — v0.5.13

## Previous run diagnosis

The v0.5.8 run (50406507386) completed Android, Windows, Linux, C++ and independent compatibility builds. Publication was blocked by the Marketplace quality/security job and CodeQL Java/Kotlin job.

- **CodeQL Java/Kotlin:** launcher mipmaps were not generated in that CodeQL job before Gradle resource linking.
- **OpenSSF Scorecard:** publication was rejected because another job in the same workflow also requested `id-token: write`.
- **Super-Linter:** the broad default validator set produced unrelated formatting failures; actionlint did not recognize the Ubuntu 26.04 runner label; zizmor flagged missing Dependabot cooldown and an OSV pin mismatch.
- **v0.5.10:** GitHub rejected the workflow before job scheduling because the Super-Linter filter YAML value lacked its closing quote.
- **v0.5.12:** the complete repository tree was restored. This v0.5.13 workflow is rebuilt from the canonical single-copy pipeline to remove duplicate job sections.

## Corrections

- Generate Android launcher resources before the CodeQL Kotlin Gradle build.
- Run Scorecard only in its isolated workflow with OIDC permission.
- Add Dependency Review for pull requests.
- Scope Super-Linter to workflow/YAML validation and configure actionlint's Ubuntu 26.04 runner label.
- Keep zizmor as a dedicated workflow-security scan, add Dependabot cooldowns and pin OSV-Scanner to the exact v2.8.0 commit.
- Add the MIT license and vulnerability disclosure policy.
- Preserve the complete project tree and all existing application, platform, native, script, test and documentation files.
- Increment Android versionCode to 23 and synchronize v0.5.13 labels.

## Verification policy

These source changes are not evidence of a successful build. The v0.5.13 GitHub Actions run must start and finish before any build, scan or release success is claimed. Prowler may be skipped only when IaC detection succeeds and finds no supported IaC files. Physical-device testing remains separate from CI validation.
