# Build status — v0.5.11

## Previous run diagnosis

The v0.5.8 run (50406507386) completed the Android, Windows, Linux, C++ and independent compatibility builds successfully. Publication was blocked by the Marketplace quality/security job and CodeQL Java/Kotlin job.

The v0.5.10 workflow run (50408609264) failed before job scheduling because the Super-Linter `FILTER_REGEX_INCLUDE` YAML value was missing its closing quote. GitHub reported no jobs for that run; it did not test or build the application.

## Corrections in v0.5.9–v0.5.11

- Generate Android launcher resources before the CodeQL Kotlin Gradle build.
- Move Scorecard to a dedicated workflow with only the Scorecard job and OIDC permission.
- Add Dependency Review for pull requests.
- Scope Super-Linter to workflow/YAML validation and configure actionlint's Ubuntu 26.04 runner label.
- Keep zizmor as a dedicated workflow-security scan, fix Dependabot cooldowns and pin OSV-Scanner to the exact v2.8.0 commit.
- Add the MIT license and vulnerability disclosure policy.
- Remove the old Scorecard job and its stale release dependency from the build workflow.
- Repair the Super-Linter filter YAML syntax.
- Increment Android versionCode to 21 and synchronize v0.5.11 labels.

## Verification policy

These are source changes, not evidence of a successful build. The v0.5.11 GitHub Actions run must start and finish before any build, scan or release success is claimed. Prowler may be skipped only when IaC detection succeeds and finds no supported IaC files. Physical-device testing remains separate from CI validation.
