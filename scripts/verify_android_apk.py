"""Validate the universal Android APK's manifest and required native ABIs."""
from __future__ import annotations
import argparse
import zipfile
from pathlib import Path

REQUIRED_ABIS = ("x86", "x86_64", "armeabi-v7a", "arm64-v8a")
NATIVE_LIBRARY = "libsystem_monitor_android.so"

def verify_android_apk(path: str | Path) -> tuple[str, ...]:
    apk = Path(path)
    if not apk.is_file() or apk.stat().st_size == 0:
        raise ValueError(f"APK is missing or empty: {apk}")
    try:
        with zipfile.ZipFile(apk) as archive:
            names = set(archive.namelist())
            if "AndroidManifest.xml" not in names:
                raise ValueError("APK does not contain AndroidManifest.xml")
            missing = [abi for abi in REQUIRED_ABIS if f"lib/{abi}/{NATIVE_LIBRARY}" not in names]
            if missing:
                raise ValueError("APK is missing native library ABI(s): " + ", ".join(missing))
            bad_member = archive.testzip()
            if bad_member is not None:
                raise ValueError(f"APK contains a corrupt ZIP member: {bad_member}")
    except zipfile.BadZipFile as exc:
        raise ValueError(f"Invalid APK/ZIP archive: {apk}") from exc
    return REQUIRED_ABIS

def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    args = parser.parse_args()
    try:
        abis = verify_android_apk(args.apk)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print("Universal APK validated for: " + ", ".join(abis) + " (ARM64 = arm64-v8a).")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
