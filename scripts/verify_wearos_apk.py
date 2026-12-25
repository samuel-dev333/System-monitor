#!/usr/bin/env python3
"""Validate the standalone Wear OS APK archive and native ABI payload."""
from __future__ import annotations
import sys
import zipfile
from pathlib import Path

REQUIRED_ABIS = ("armeabi-v7a", "arm64-v8a", "x86", "x86_64")

def verify_wearos_apk(path: Path) -> None:
    if not path.is_file() or path.stat().st_size == 0:
        raise ValueError(f"Wear OS APK is missing or empty: {path}")
    with zipfile.ZipFile(path) as apk:
        bad = apk.testzip()
        if bad is not None:
            raise ValueError(f"Corrupt APK member: {bad}")
        names = set(apk.namelist())
        for required in ("AndroidManifest.xml", "classes.dex", "resources.arsc"):
            if required not in names:
                raise ValueError(f"Wear OS APK is missing {required}")
        missing = [abi for abi in REQUIRED_ABIS if f"lib/{abi}/libsystem_monitor_android.so" not in names]
        if missing:
            raise ValueError(f"Wear OS APK is missing native ABIs: {', '.join(missing)}")

def main() -> int:
    if len(sys.argv) != 2:
        print("Usage: verify_wearos_apk.py PATH", file=sys.stderr)
        return 2
    try:
        verify_wearos_apk(Path(sys.argv[1]))
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        print(f"Wear OS APK validation failed: {error}", file=sys.stderr)
        return 1
    print("Wear OS APK structure and all four native ABIs verified.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
