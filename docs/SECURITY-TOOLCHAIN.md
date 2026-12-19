# GitHub Marketplace security toolchain

The repository uses stable, non-preview GitHub Actions pinned to immutable commit SHAs. Dependabot proposes updates; it does not merge them automatically.

| Tool | Role | Execution policy |
|---|---|---|
| Super-Linter v9.0.0 | Workflow and YAML linting | Checks GitHub workflow syntax and repository YAML with inclusion-only validator settings. |
| TruffleHog OSS v3.100.2 | Detect verified exposed credentials | Scans commit changes; verified findings block the gate. |
| OSV-Scanner v2.8.0 | Dependency vulnerability detection | Scans manifests recursively; failed scans or actionable vulnerabilities block the gate. |
| zizmor action v0.9.2 | Static analysis of GitHub Actions workflows | High-severity findings block the gate; annotations are emitted in the run. |
| CodeQL Action v4.39.7 | Static application security analysis | Runs on Python, JavaScript/TypeScript, C++, C# and Kotlin/Java for non-PR events. |
| OpenSSF Scorecard v2.6.0 | Repository supply-chain posture | Runs in the isolated `.github/workflows/scorecard.yml` workflow on main pushes and weekly schedule. |
| Dependency Review v5.0.1 | Review dependency changes | Runs on pull requests and blocks newly introduced high/critical vulnerabilities. |
| Prowler v5.55.0 | Infrastructure-as-code security scanning | Runs only when supported IaC files exist in designated infrastructure directories. |
| Semgrep CLI v1.190.0 | Security-pattern static analysis | Runs the official pinned container with security-audit and OWASP Top 10 rules; uploads SARIF to GitHub code scanning. |
| Codecov Action v7.1.1 | Python test coverage reporting | Generates branch coverage from Python unit tests and uploads via GitHub OIDC; fork PR uploads are skipped and upload errors are non-blocking. |
| Anchore SBOM Action v0.24.4 (Syft) | Source dependency inventory | Generates a CycloneDX JSON SBOM for the repository source tree and stores it as a workflow artifact. |
| Anchore Scan Action v7.4.2 (Grype) | SBOM vulnerability analysis | Scans the Syft SBOM; high/critical findings fail the security gate and SARIF is uploaded to GitHub code scanning. |
| Dependabot | Dependency update proposals | Weekly for GitHub Actions, pip, Gradle and NuGet, with a seven-day cooldown. |

## Trust and permissions

- Third-party Actions are pinned to full commit SHAs, with the release tag recorded in a comment.
- Checkout uses `persist-credentials: false` so the checkout token is not left in Git configuration for later steps.
- Scorecard is isolated in a workflow with one job because publishing requires `id-token: write`; no unrelated job receives that permission in the Scorecard workflow.
- CodeQL, dependency review and the build pipeline receive separate, least-privilege permission scopes.
- Prowler uses the IaC provider only. It receives no cloud-account credentials and does not push findings to an external Prowler Cloud account.
- Dependabot and Dependency Review do not automatically merge or install proposed dependencies.
- Findings from secret, dependency, workflow, Semgrep and Anchore scans in the build pipeline are release gates. Codecov is a best-effort coverage publisher until the repository is authorized in Codecov. Scorecard runs independently as a repository-posture assessment. Prowler may be skipped only when IaC detection succeeds and no supported IaC files exist.

## Maintenance

Review Dependabot pull requests, inspect the upstream release notes and immutable commit, and let the complete CI/security matrix validate each update before merging. Preview, alpha, beta, RC, EAP and nightly releases are excluded.


## v0.5.16 scanner execution notes

TruffleHog's action remains pinned to the v3.100.2 commit, while its container version input is `3.100.2` without the `v` prefix to match the GHCR image tag. OSV-Scanner and zizmor are configured with `if: always()` so they execute independently if an earlier scanner fails. CodeQL's C++, C# and Kotlin/Java manual build modes are retained; overlay database fallback messages are informational and do not indicate failed analyses.
