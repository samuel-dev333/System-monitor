# Project structure

- `android/`: Kotlin Android app, Java platform helper, native integration, and privileged-access documentation.
- `android/csharp/`: separate .NET for Android prototype; it is not integrated into the Gradle APK.
- `dotnet/`: Windows desktop application.
- `native/`: shared C/C++ code.
- `core/`: Python system-information layer.
- `frontend/`: shared web dashboard assets.
- `tests/`: automated Python tests.
- `scripts/`: read-only Shell diagnostics and development/CI automation.
- `.github/workflows/ci.yml`: CI validation and conditional platform builds.

## CI behavior

The workflow validates Python, JavaScript, and Shell on every push, pull request, or manual run. It builds C# on Windows using .NET 10. Android and C/C++ jobs activate only when their real Gradle/CMake project files are present. Missing project scaffolding is reported as a skipped job, never as a successful platform compilation.

## Shell conventions

- Use portable POSIX `sh` where possible; use Bash only when a feature requires it.
- Quote variable expansions and handle unavailable system utilities gracefully.
- Keep diagnostics read-only and avoid `sudo`, package installation, destructive commands, and arbitrary command execution.
- Never place credentials, tokens, or private device data in script output or Git.

## Repository hygiene

- Keep generated build output, caches, local IDE state, and signing material out of Git.
- Keep credentials out of source files and workflow logs.
- Preserve read-only behavior for privileged diagnostics; use an explicit allowlist.
