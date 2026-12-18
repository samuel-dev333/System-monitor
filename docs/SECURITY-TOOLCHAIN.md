# GitHub Marketplace security toolchain

This repository uses the following pinned GitHub Actions and native GitHub features:

| Tool | Role | Execution policy |
|---|---|---|
| Super-Linter | Source and configuration linting | Runs in the required quality/security job. |
| TruffleHog OSS | Detect verified exposed credentials | Scans commit changes; fails on verified findings. |
| OSV-Scanner | Dependency vulnerability detection | Scans manifests recursively; a failed scan or detected vulnerability blocks the gate. |
| zizmor | Static analysis of GitHub Actions workflows | High-severity findings block the gate; annotations are emitted in the run. |
| CodeQL | Static application security analysis | Runs on Python, JavaScript/TypeScript, C++, C# and Kotlin/Java for non-PR events. |
| OpenSSF Scorecard | Repository supply-chain posture | Publishes results on pushes to `main`. |
| Prowler | Infrastructure-as-code security scanning | Runs only when IaC files are present under `infra/`, `infrastructure/`, `terraform/`, `k8s/`, `kubernetes/` or `cloudformation/`. |
| Dependabot | Dependency update proposals | Weekly for GitHub Actions, pip, Gradle and NuGet. |

## Trust and permissions

- Third-party Actions are pinned to full commit SHAs, with the release tag recorded in a comment.
- Checkout uses `persist-credentials: false` so the checkout token is not left in Git configuration for later steps.
- Jobs request only the permissions they need. CodeQL and Scorecard receive separate permission scopes.
- Prowler uses the IaC provider only. It receives no cloud-account credentials and does not push findings to an external Prowler Cloud account.
- Dependabot opens update pull requests; updates are not automatically merged.
- Findings from secret, dependency, workflow and code scans are release gates. Prowler is the only conditional job: it may be skipped when the repository contains no supported IaC directories.

## Maintenance

Dependabot tracks the pinned Action commits and dependency manifests. Review each proposed update, inspect its release notes, and allow the CI/security matrix to validate it before merging.
