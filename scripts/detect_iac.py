#!/usr/bin/env python3
"""Detect supported infrastructure-as-code files for the Prowler CI job."""

from __future__ import annotations

import argparse
from pathlib import Path

IAC_DIRECTORIES = {
    "infra", "infrastructure", "iac", "terraform", "cloudformation",
    "cloudformation-templates", "k8s", "kubernetes", "pulumi", "cdk",
    "arm", "bicep",
}
IAC_SUFFIXES = {".tf", ".yaml", ".yml", ".json", ".template"}
EXCLUDED_DIRECTORIES = {
    ".git", ".venv", "venv", "build", "dist", "node_modules",
    ".gradle", "__pycache__", ".pytest_cache",
}


def find_iac_files(root: Path) -> list[Path]:
    """Return sorted, repository-relative IaC candidates without generated files."""
    root = root.resolve()
    matches: list[Path] = []
    for path in root.rglob("*"):
        if not path.is_file():
            continue
        relative = path.relative_to(root)
        if any(part in EXCLUDED_DIRECTORIES for part in relative.parts[:-1]):
            continue
        in_iac_directory = any(part.lower() in IAC_DIRECTORIES for part in relative.parts[:-1])
        is_terraform = path.name.endswith((".tf", ".tf.json"))
        is_template = path.suffix.lower() in IAC_SUFFIXES
        if (in_iac_directory and (is_terraform or is_template)) or (
            relative.parent == Path(".") and is_terraform
        ):
            matches.append(relative)
    return sorted(matches, key=lambda item: item.as_posix())


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    parser.add_argument("--github-output", type=Path)
    parser.add_argument("--summary", type=Path)
    args = parser.parse_args()

    matches = find_iac_files(args.root)
    has_iac = bool(matches)
    if args.github_output:
        with args.github_output.open("a", encoding="utf-8") as output:
            output.write(f"has_iac={'true' if has_iac else 'false'}\n")
    if args.summary:
        with args.summary.open("a", encoding="utf-8") as summary:
            summary.write("## Prowler IaC detection\n\n")
            if has_iac:
                summary.write(f"Detected {len(matches)} supported IaC file(s):\n")
                for path in matches:
                    summary.write(f"- `{path.as_posix()}`\n")
            else:
                summary.write("No supported IaC files detected. Prowler will report the scan as not applicable.\n")
    print(f"Detected {len(matches)} IaC file(s).")
    for path in matches:
        print(path.as_posix())
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
