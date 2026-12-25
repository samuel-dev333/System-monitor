#!/usr/bin/env python3
"""Create deterministic platform ZIPs for GitHub Packages OCI publication."""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import zipfile
from pathlib import Path


def expected_files(version: str) -> dict[str, tuple[str, ...]]:
    if not re.fullmatch(r"\d+\.\d+\.\d+\.\d+", version):
        raise ValueError(f"Invalid four-part version: {version}")
    prefix = f"System-monitor-v{version}"
    return {
        "Linux": tuple(
            f"{prefix}-{arch}{suffix}"
            for arch in ("x86", "x86_64", "arm64")
            for suffix in (".deb", ".AppImage")
        ),
        "Android": (f"{prefix}.apk",),
        "WearOS": (f"{prefix}-wearos.apk",),
        "Windows": tuple(f"{prefix}-{arch}.exe" for arch in ("x86", "x86_64", "arm64")),
    }


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def create_platform_packages(input_dir: Path, output_dir: Path, version: str) -> dict[str, Path]:
    expected = expected_files(version)
    output_dir.mkdir(parents=True, exist_ok=True)
    discovered: dict[str, dict[str, Path]] = {platform: {} for platform in expected}

    for path in sorted(input_dir.rglob("*")):
        if path.is_symlink():
            raise ValueError(f"Symbolic links are not accepted: {path}")
        if not path.is_file():
            continue
        for platform, names in expected.items():
            if path.name in names:
                if path.name in discovered[platform]:
                    raise ValueError(f"Duplicate artifact filename: {path.name}")
                if path.stat().st_size == 0:
                    raise ValueError(f"Empty build artifact: {path}")
                discovered[platform][path.name] = path

    outputs: dict[str, Path] = {}
    for platform, names in expected.items():
        missing = sorted(set(names) - set(discovered[platform]))
        if missing:
            raise ValueError(f"{platform} package is incomplete; missing: {', '.join(missing)}")

        entries = [
            {"name": name, "size": discovered[platform][name].stat().st_size,
             "sha256": sha256(discovered[platform][name])}
            for name in names
        ]
        manifest = {
            "schemaVersion": 1,
            "application": "System Monitor",
            "version": version,
            "platform": platform,
            "files": entries,
        }
        archive = output_dir / f"System-monitor-{platform}-v{version}.zip"
        with zipfile.ZipFile(archive, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as bundle:
            for name in names:
                info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                info.external_attr = 0o100644 << 16
                bundle.writestr(info, discovered[platform][name].read_bytes(),
                                compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
            info = zipfile.ZipInfo("PACKAGE-MANIFEST.json", date_time=(1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            bundle.writestr(info, json.dumps(manifest, indent=2, sort_keys=True) + "\n")

        with zipfile.ZipFile(archive, "r") as check:
            if check.testzip() is not None:
                raise ValueError(f"ZIP integrity check failed: {archive.name}")
            if set(check.namelist()) != set(names) | {"PACKAGE-MANIFEST.json"}:
                raise ValueError(f"Unexpected ZIP contents: {archive.name}")
        outputs[platform] = archive
    return outputs


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input-dir", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--version", required=True)
    args = parser.parse_args()
    for platform, path in create_platform_packages(args.input_dir, args.output_dir, args.version).items():
        print(f"{platform}: {path} ({path.stat().st_size} bytes; SHA-256 {sha256(path)})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
