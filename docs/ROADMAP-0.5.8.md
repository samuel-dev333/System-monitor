# System Monitor 0.5.8 — Feature Roadmap

## Status
This is the complete requested feature scope, not a claim that every item is implemented in v0.5.8. Existing working features must be preserved. A feature is delivered only after implementation, platform capability checks, automated tests and regression tests pass.

## Monitoring and hardware
- CPU: total/per-core load, frequency and history.
- Memory: used, available, cached and swap/page-file metrics where exposed.
- GPU: adapter identity, memory, utilization and temperature only where supported.
- Storage: volumes, free space, read/write throughput, I/O activity and large-directory inventory.
- Sensors and battery: values only when exposed by the operating system.
- Hardware Explorer: visual inventory and topology of CPU, memory, GPU, storage and network adapters.

## Processes and services
- Process manager with PID, name, owner, CPU, memory, threads and parent/child tree.
- Search, filters, sorting and bounded process history.
- Safe process termination only with OS permission and explicit user action.
- Service/startup manager showing state, dependencies and startup configuration.
- No arbitrary shell execution, privilege bypass or hidden background termination.

## Network
- Download/upload rates and cumulative traffic by interface.
- Connection state, latency and packet-loss diagnostics.
- Historical traffic graphs and interface inventory.
- Optional remote monitoring only for explicitly paired devices, with authentication, encryption and opt-in.

## Diagnostics and performance
- System Health Score with transparent factors.
- Diagnostic engine for CPU, memory, storage, connectivity, startup and dependency issues.
- Evidence-linked recommendations; no automatic destructive repair.
- CPU, memory and storage benchmarks with methodology and hardware context.
- Session comparison and resource trend forecasting with uncertainty disclosed.
- Timeline of startup events, alerts, errors and system events.
- JSON, CSV and HTML reports.

## Alerts and user experience
- Configurable CPU, memory, thermal, disk, network and process alerts.
- Historical dashboard with short and long intervals.
- Dark/light themes, compact mode, configurable cards and responsive layouts.
- Accessible keyboard navigation, contrast and scalable text.
- Global search and explicit unavailable/permission-denied states.

## Diagnostic assistant
- Explain observed metrics and detected issues in plain language.
- Show evidence and data source behind each explanation.
- Keep telemetry local by default.
- Any external AI service must be opt-in and disclose what data leaves the device.

## Platform integration
Targets remain Android, Linux, Windows and ChromeOS. Kotlin handles Android APIs; C/C++ is used for measurable native performance needs; Python handles shared collection/diagnostics; HTML/CSS/JavaScript provide the dashboard; .NET supports Windows integration where appropriate. Every adapter reports capability, permission and sensor availability. Unsupported metrics are unavailable, never guessed.

## Delivery sequence
1. Expand shared metrics and tests for missing permissions/sensors.
2. Complete process, disk and network telemetry.
3. Add history, alerts and event timeline.
4. Build Hardware Explorer and System Health Score.
5. Add benchmark methodology and session comparison.
6. Modernize dashboard and accessibility.
7. Add diagnostic explanations and opt-in remote monitoring.
8. Validate runtime behavior separately on Android, Linux, Windows and ChromeOS.

## Acceptance criteria
- No placeholder controls or dead buttons.
- Every metric has a documented source and unit.
- Unsupported capabilities are visibly unavailable.
- Least-privilege permissions requested only when needed.
- Bounded collection with low monitoring overhead.
- Unit, integration, failure-path, security and regression tests pass.
- Documentation and versions are synchronized.
- No feature appears in release notes before its tests pass.

## Extension ecosystem (planned)
- Extension Manager with install, update, disable, remove and compatibility status.
- Extension categories: metric collectors, hardware adapters, dashboard widgets, alert rules, report exporters and integrations.
- A documented Extension SDK with stable public interfaces, examples and automated conformance tests.
- Extension dependency graph, API-version compatibility checks and conflict detection.
- Signed extension packages with hashes, publisher identity and revocation support.
- Permission declarations and explicit user approval; no silent access to files, network or privileged system APIs.
- Prefer a restricted WebAssembly runtime for third-party extension logic. Native modules remain first-party/platform-specific and require a separate trust path.
- Offline installation and rollback to the previous compatible extension version.
- Extension diagnostics, logs, resource limits and crash isolation.

## Build and packaging evolution (planned)
- Build profiles: debug, release, CI verification and reproducible-release mode.
- Separate build targets for the core app, native adapters and extension packages.
- Extension compile/test matrix by API version, OS and architecture.
- Android APK for direct testing and Android App Bundle (AAB) for a future Play distribution path.
- Windows EXE retained; evaluate MSI/MSIX installers after install/uninstall and upgrade tests.
- Linux DEB retained; evaluate RPM and Flatpak only with per-format runtime and sandbox validation.
- Build cache keyed by toolchain, dependency lockfiles and target architecture.
- Dependency lockfiles, license inventory, vulnerability audit and SBOM coverage for every ecosystem, not only Python.
- Reproducible-build comparison, artifact checksums, provenance and optional platform code signing.
- Installation, upgrade, downgrade/rollback and uninstall smoke tests in clean environments.
- Publish extension SDK templates and a local command-line build tool only after its interface is specified and tested.

These are design proposals. They are not part of the shipped 0.5.8 binaries unless implementation and validation are explicitly recorded in a later changelog.
