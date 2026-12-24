import hashlib
import json
import tempfile
import unittest
from pathlib import Path
from scripts.prepare_release import expected_assets, prepare_release

class PrepareReleaseTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.artifacts = self.root / "artifacts"
        self.artifacts.mkdir()
        self.sbom = self.root / "sbom.json"
        self.sbom.write_text('{"bomFormat":"CycloneDX"}', encoding="utf-8")
        self.changelog = self.root / "CHANGELOG.md"
        self.changelog.write_text("# Changelog\n\n## 1.26.10.1\n\n- Release pipeline improvements.\n\n## 0.5.4\n", encoding="utf-8")
        self.notes = self.root / "out" / "RELEASE-NOTES.md"
        for name in expected_assets("1.26.10.1"):
            (self.artifacts / name).write_bytes(("artifact:" + name).encode())

    def tearDown(self):
        self.temp.cleanup()

    def test_generates_manifest_checksums_and_notes(self):
        manifest = prepare_release("1.26.10.1", "a" * 40, self.artifacts, self.sbom, self.changelog, self.notes)
        self.assertEqual(len(manifest["assets"]), 11)
        self.assertTrue((self.artifacts / "SHA256SUMS").is_file())
        self.assertTrue((self.artifacts / "release-manifest.json").is_file())
        self.assertTrue((self.artifacts / "RELEASE-VALIDATION.md").is_file())
        self.assertIn("Release pipeline improvements", self.notes.read_text(encoding="utf-8"))
        for asset in manifest["assets"]:
            self.assertEqual(hashlib.sha256((self.artifacts / asset["name"]).read_bytes()).hexdigest(), asset["sha256"])
        loaded = json.loads((self.artifacts / "release-manifest.json").read_text(encoding="utf-8"))
        self.assertEqual(loaded["source_commit"], "a" * 40)

    def test_requires_four_part_version(self):
        with self.assertRaisesRegex(ValueError, "Invalid semantic version"):
            expected_assets("1.26.7")
        self.assertEqual(len(expected_assets("1.26.10.1")), 10)

    def test_rejects_missing_platform_artifact(self):
        (self.artifacts / expected_assets("1.26.10.1")[-1]).unlink()
        with self.assertRaisesRegex(ValueError, "artifact set mismatch"):
            prepare_release("1.26.10.1", "a" * 40, self.artifacts, self.sbom, self.changelog, self.notes)

    def test_rejects_invalid_source_commit(self):
        with self.assertRaisesRegex(ValueError, "40-character"):
            prepare_release("1.26.10.1", "short", self.artifacts, self.sbom, self.changelog, self.notes)

if __name__ == "__main__":
    unittest.main()
