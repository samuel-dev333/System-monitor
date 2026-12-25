# Project structure

- android/app/: native Kotlin Android app, JNI bridge and platform integration.
- android/wear/: standalone Wear OS Kotlin application, round-screen UI and shared JNI metrics.
- dotnet/SystemMonitor.Windows/: native Windows Forms application on .NET.
- native/: shared C/C++ hardware metrics ABI and tests.
- core/: shared Python system-information layer used by native desktop and CLI applications.
- desktop/: native PySide6 desktop application.
- system_info.py: terminal monitor and JSON metrics output, including Linux x86 32-bit.
- tests/: automated Python regression tests, including the native desktop UI.
- scripts/: read-only Shell diagnostics, Lua host and release/build automation.
- rust/system-monitor-core/: Rust validation facade for the shared C ABI.
- extensions/lua/: optional Lua 5.4 metrics extension.
- core/lua_extension_host.py: bounded optional Lua extension adapter.
- .github/workflows/: multiplatform build, validation and security workflows.

## Removed local web components

The project no longer contains the local HTML/CSS/JavaScript dashboard or its Python HTTP server. It does not start a loopback listener and does not require a browser to display the desktop monitor. This removal does not affect network access used by compilers, SDK installers, package managers, GitHub Actions or other build dependencies.

## CI behavior

The workflow validates Python and Shell sources, runs regression tests, builds the native C/C++ library, compiles Android Kotlin through Gradle/NDK, builds Windows C# with .NET, and packages Linux desktop/CLI targets. Missing project scaffolding is reported as a skipped job, never as a successful platform compilation.

## Shell conventions

- Use portable POSIX sh where possible; use Bash only when required.
- Quote variable expansions and handle unavailable system utilities gracefully.
- Keep diagnostics read-only and avoid sudo, package installation, destructive commands, and arbitrary command execution.
- Never place credentials, tokens, or private device data in script output or Git.

## Repository hygiene

- Keep generated build output, caches, local IDE state, and signing material out of Git.
- Keep credentials out of source files and workflow logs.
- Preserve read-only behavior for privileged diagnostics; use an explicit allowlist.
