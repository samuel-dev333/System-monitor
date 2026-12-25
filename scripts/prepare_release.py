"""Prepare verifiable System Monitor release metadata."""
from __future__ import annotations
import argparse, hashlib, json, re, shutil
from datetime import datetime, timezone
from pathlib import Path

def expected_assets(version: str) -> list[str]:
    if not re.fullmatch(r"\d+\.\d+\.\d+\.\d+", version):
        raise ValueError(f"Invalid semantic version: {version}")
    return [
        f"System-monitor-v{version}.apk", f"System-monitor-v{version}-wearos.apk",
        f"System-monitor-v{version}-x86_64.exe",
        f"System-monitor-v{version}-x86.exe", f"System-monitor-v{version}-arm64.exe",
        f"System-monitor-v{version}-x86_64.deb", f"System-monitor-v{version}-x86_64.AppImage",
        f"System-monitor-v{version}-arm64.deb", f"System-monitor-v{version}-arm64.AppImage",
        f"System-monitor-v{version}-x86.deb", f"System-monitor-v{version}-x86.AppImage",
    ]

def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()

def extract_release_notes(changelog: Path, version: str) -> str:
    lines = changelog.read_text(encoding="utf-8").splitlines()
    try:
        start = lines.index(f"## {version}") + 1
    except ValueError as exc:
        raise ValueError(f"Changelog has no section for version {version}") from exc
    end = next((i for i in range(start, len(lines)) if lines[i].startswith("## ")), len(lines))
    notes = "\n".join(lines[start:end]).strip()
    if not notes:
        raise ValueError(f"Changelog section for {version} is empty")
    return notes + "\n"

def prepare_release(version: str, commit: str, artifacts_dir: Path, sbom_path: Path,
                    changelog_path: Path, notes_path: Path) -> dict:
    if not re.fullmatch(r"[0-9a-f]{40}", commit):
        raise ValueError("Source commit must be a full 40-character Git SHA.")
    expected = sorted(expected_assets(version))
    actual = sorted(p.name for p in artifacts_dir.iterdir() if p.is_file())
    if actual != expected:
        missing, extra = sorted(set(expected)-set(actual)), sorted(set(actual)-set(expected))
        raise ValueError(f"Platform artifact set mismatch; missing={missing}, unexpected={extra}")
    if not sbom_path.is_file() or sbom_path.stat().st_size == 0:
        raise ValueError("Python dependency SBOM is missing or empty.")
    sbom_target = artifacts_dir / "SBOM-python.cdx.json"
    shutil.copyfile(sbom_path, sbom_target)
    files = [artifacts_dir / name for name in expected] + [sbom_target]
    for path in files:
        if not path.is_file() or path.stat().st_size == 0:
            raise ValueError(f"Release asset is missing or empty: {path.name}")
    records = [{"name": p.name, "size_bytes": p.stat().st_size, "sha256": sha256_file(p)}
               for p in sorted(files, key=lambda item: item.name)]
    (artifacts_dir / "SHA256SUMS").write_text(
        "".join(f"{item['sha256']}  {item['name']}\n" for item in records), encoding="utf-8")
    manifest = {"schema_version": 1, "application": "System Monitor", "version": version,
                "source_commit": commit, "generated_at": datetime.now(timezone.utc).isoformat(),
                "assets": records}
    (artifacts_dir / "release-manifest.json").write_text(
        json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    report = [
        "# System Monitor release validation report", "", f"- Version: {version}",
        f"- Source commit: {commit}",
        "- Required CI gates: passed (generated only by the gated release job).",
        "- Platform build artifacts: all eleven expected packages present and non-empty.",
        "- Dependency inventory: CycloneDX JSON SBOM generated for Python requirements.",
        "- Integrity: SHA-256 checksums generated for all eleven packages and the SBOM.",
        "- Publication: remote asset names and byte sizes must match before publication.", "",
        "## Platform packages", "",
    ]
    report.extend(f"- {name}" for name in expected)
    report.extend(["- SBOM-python.cdx.json", "", "## Limitations", "",
        "CI validates build completion, package structure, metadata and declared binary architectures. "
        "It does not prove execution on every physical device. Android/Wear OS/ChromeOS hardware tests and "
        "platform-specific production code signing remain separate tasks.", ""])
    (artifacts_dir / "RELEASE-VALIDATION.md").write_text("\n".join(report), encoding="utf-8")
    notes_path.parent.mkdir(parents=True, exist_ok=True)
    notes_path.write_text(extract_release_notes(changelog_path, version), encoding="utf-8")
    return manifest

def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--version", required=True)
    parser.add_argument("--commit", required=True)
    parser.add_argument("--artifacts-dir", type=Path, required=True)
    parser.add_argument("--sbom", type=Path, required=True)
    parser.add_argument("--changelog", type=Path, required=True)
    parser.add_argument("--notes-file", type=Path, required=True)
    args = parser.parse_args()
    result = prepare_release(args.version, args.commit, args.artifacts_dir, args.sbom,
                             args.changelog, args.notes_file)
    print(f"Prepared {len(result['assets'])} checksummed assets for {args.version}.")

if __name__ == "__main__":
    main()
