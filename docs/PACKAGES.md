# GitHub Packages — platform ZIPs

The build workflow publishes three separate OCI artifacts to GitHub Container Registry (GHCR). Each OCI package contains one ZIP archive with the platform deliverables and a `PACKAGE-MANIFEST.json` containing SHA-256 hashes.

## Package references

For version `1.26.9.1`:

| Platform | OCI reference | ZIP contents |
|---|---|---|
| Linux | `ghcr.io/samuel-dev333/system-monitor-linux:v1.26.9.1` | x86, x86_64 and ARM64 DEB + AppImage |
| Android | `ghcr.io/samuel-dev333/system-monitor-android:v1.26.9.1` | Universal APK |
| Windows | `ghcr.io/samuel-dev333/system-monitor-windows:v1.26.9.1` | x86, x86_64 and ARM64 EXE |

## Download

Install ORAS CLI 1.5.0 or a compatible stable release, then pull the required package:

```sh
oras pull ghcr.io/samuel-dev333/system-monitor-linux:v1.26.9.1 --output ./System-monitor-Linux
oras pull ghcr.io/samuel-dev333/system-monitor-android:v1.26.9.1 --output ./System-monitor-Android
oras pull ghcr.io/samuel-dev333/system-monitor-windows:v1.26.9.1 --output ./System-monitor-Windows
```

Each output directory contains the corresponding ZIP. Extract it and verify the files against `PACKAGE-MANIFEST.json`.

## Publication and Release separation

- Package publication runs only for pushes or manual runs targeting `main`.
- It waits for all Android, Windows and Linux architecture builds and the independent compatibility job.
- The job uses its scoped `GITHUB_TOKEN` with `packages: write`; no personal access token or stored secret is required.
- OCI packages are independent of GitHub Releases. The `release` job does not depend on the package job, and ZIP files are not uploaded as Release assets.
- GHCR package visibility follows GitHub defaults. Review each package's visibility and repository access settings if public downloads are intended.

## Integrity

The packaging script rejects missing, duplicate, empty or unexpected platform inputs, creates deterministic ZIP metadata, validates each archive, and embeds SHA-256 hashes for every payload file. CI publishes nothing unless all required builds and compatibility checks succeed.
