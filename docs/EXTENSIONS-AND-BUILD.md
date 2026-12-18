# Extension system and build architecture

## Purpose

Create a safe, versioned extension ecosystem without turning the monitor into an unrestricted code runner. The core application remains useful without extensions and must continue to work offline.

## Extension types

1. **Metric collectors** — add a documented metric source with units, sampling interval and capability reporting.
2. **Hardware adapters** — expose device-specific information through a narrow, platform-owned interface.
3. **Dashboard widgets** — add visual cards without direct access to privileged system APIs.
4. **Alert rules** — evaluate user-configured thresholds against approved metrics.
5. **Report exporters** — export selected data to documented formats such as JSON, CSV and HTML.
6. **Integrations** — connect explicitly paired services or devices with visible consent and revocable credentials.

## Package format proposal

Use a versioned `.smext` package (ZIP container) with a required `manifest.json` containing:
- Extension identifier and publisher.
- Extension version and supported System Monitor API range.
- Supported operating systems and CPU architectures.
- Entry point and declared extension type.
- Requested capabilities and permissions.
- Dependency list and minimum core version.
- Package file hashes and signing metadata.

Reject path traversal, duplicate manifest keys, undeclared executable files, incompatible API ranges and missing dependencies. Validate the package before installation and verify its signature and hashes before loading.

## Security model

- No arbitrary shell commands or privilege escalation.
- Third-party logic should run in a restricted WebAssembly runtime with explicit imports and resource limits.
- Native extensions are a separate trusted tier, signed and built for each OS/architecture; never load them from an untrusted source.
- Permissions are deny-by-default, shown to the user, scoped and revocable.
- Network access is disabled unless the extension declares a purpose and the user approves it.
- Extensions cannot read unrelated application data or secrets.
- Provide crash isolation, timeouts, memory/CPU quotas, audit logs and a disable-all safe mode.
- Support signature revocation, uninstall, rollback and offline verification.

## SDK and developer experience

- Publish a small, stable API with capability discovery and typed metric contracts.
- Provide templates, a local validator, sample extensions and conformance tests.
- Add a CLI proposal: `sm-build`, `smext validate`, `smext package` and `smext test`.
- Keep API compatibility semantic-versioned and publish a deprecation policy.
- Provide extension diagnostics and a compatibility report before installation.

## Build pipeline improvements

- Build the core app, native adapters and extensions as separate targets.
- Use explicit debug, release, CI and reproducible-release profiles.
- Lock dependencies and pin toolchain versions to stable releases.
- Cache by toolchain, dependency lockfile, OS and architecture.
- Test extensions against each supported API version and target architecture.
- Generate SBOMs for Python, .NET, Android/Gradle, native and extension dependencies.
- Verify hashes, provenance and optional platform signatures.
- Add clean-environment install, update, rollback and uninstall tests.
- Keep release publication draft-first and require every mandatory gate to pass.

## Additional package formats to evaluate

| Platform | Existing deliverable | Candidate addition | Required proof |
|---|---|---|---|
| Android | Universal APK | AAB for store distribution | Bundle validation, signing and device tests |
| Windows | EXE | MSI or MSIX installer | Install, upgrade, repair and uninstall tests |
| Linux | DEB and AppImage | RPM and Flatpak | Package lint, sandbox checks and runtime tests |
| ChromeOS | Android APK and Linux packages | No separate package initially | Physical Chromebook tests and Crostini checks |

## Delivery stages

1. Specify the manifest, extension API and permission vocabulary.
2. Implement a parser and static package validator with adversarial test fixtures.
3. Implement the restricted runtime and resource quotas.
4. Build the extension manager and safe rollback.
5. Publish the SDK and sample extensions.
6. Add per-platform packaging only after install/update/uninstall tests exist.

## Status

Design proposal only. No in-app extension loader, extension manager, SDK, CLI or additional package format is claimed to exist in v0.5.14. Each feature must be implemented, tested and documented before being advertised.


## GitHub Marketplace integrations

The CI extension set is separate from the in-app `.smext` plugin system described above. Installed workflow integrations include Super-Linter, TruffleHog, OSV-Scanner, zizmor, CodeQL, OpenSSF Scorecard, Prowler, Dependabot and Dependency Review.

Integrated in v0.5.14:

- **Semgrep CLI 1.190.0** runs the security-audit and OWASP Top 10 rule packs from its official container; SARIF is sent to GitHub code scanning.
- **Codecov Action 7.1.1** receives Python branch-coverage XML through GitHub OIDC. Upload errors are non-blocking, and fork pull requests skip the upload step.
- **Anchore SBOM Action 0.24.4 / Syft** generates a CycloneDX JSON SBOM of the source repository and retains it as a workflow artifact.
- **Anchore Scan Action 7.4.2 / Grype** scans that SBOM; high/critical findings fail the security gate and SARIF is sent to GitHub code scanning.

All third-party Actions are pinned to immutable commit SHAs. The Semgrep container is pinned to stable 1.190.0. Codecov currently reports Python unit-test coverage only; Kotlin and C++ coverage are not claimed. The Syft SBOM describes the source tree and discoverable dependencies, not a complete inventory of hosted runners, SDKs or platform runtimes.
