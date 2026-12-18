"""Verify Windows PE/COFF machine architecture without external binary tools."""
from __future__ import annotations

import argparse
import struct
from pathlib import Path

MACHINE_TYPES = {
    "x86": 0x014C,
    "x64": 0x8664,
    "arm64": 0xAA64,
}


def read_pe_machine(path: str | Path) -> int:
    """Return the COFF machine identifier from a PE executable."""
    file_path = Path(path)
    with file_path.open("rb") as stream:
        dos_header = stream.read(64)
        if len(dos_header) < 64 or dos_header[:2] != b"MZ":
            raise ValueError(f"{file_path} is not a valid DOS/PE executable")
        pe_offset = struct.unpack_from("<I", dos_header, 0x3C)[0]
        stream.seek(pe_offset)
        if stream.read(4) != b"PE\0\0":
            raise ValueError(f"{file_path} has no valid PE signature")
        machine_bytes = stream.read(2)
        if len(machine_bytes) != 2:
            raise ValueError(f"{file_path} has a truncated COFF header")
        return struct.unpack("<H", machine_bytes)[0]


def verify_pe_architecture(path: str | Path, architecture: str) -> None:
    """Raise ValueError unless the executable has the requested PE machine type."""
    if architecture not in MACHINE_TYPES:
        raise ValueError(f"Unsupported expected architecture: {architecture}")
    actual = read_pe_machine(path)
    expected = MACHINE_TYPES[architecture]
    if actual != expected:
        raise ValueError(
            f"{path}: expected {architecture} PE machine 0x{expected:04X}, "
            f"found 0x{actual:04X}"
        )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("executable", type=Path)
    parser.add_argument("architecture", choices=sorted(MACHINE_TYPES))
    args = parser.parse_args()
    try:
        verify_pe_architecture(args.executable, args.architecture)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print(f"{args.executable}: valid {args.architecture} PE executable")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
