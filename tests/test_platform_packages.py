import json
import tempfile
import unittest
import zipfile
from pathlib import Path

from scripts.create_platform_packages import create_platform_packages, expected_files


class PlatformPackageTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.inputs = self.root / "inputs"
        self.outputs = self.root / "outputs"
        self.version = "1.26.10.1"
        for platform, names in expected_files(self.version).items():
            folder = self.inputs / f"artifact-{platform.lower()}"
            folder.mkdir(parents=True, exist_ok=True)
            for name in names:
                (folder / name).write_bytes((platform + ":" + name).encode("utf-8"))

    def tearDown(self):
        self.temp.cleanup()

    def test_creates_four_valid_archives_with_manifests(self):
        archives = create_platform_packages(self.inputs, self.outputs, self.version)
        self.assertEqual(set(archives), {"Linux", "Android", "WearOS", "Windows"})
        for platform, archive in archives.items():
            with zipfile.ZipFile(archive) as bundle:
                self.assertIsNone(bundle.testzip())
                manifest = json.loads(bundle.read("PACKAGE-MANIFEST.json"))
                self.assertEqual(manifest["platform"], platform)
                self.assertEqual(manifest["version"], self.version)
                self.assertEqual(len(manifest["files"]), len(expected_files(self.version)[platform]))

    def test_rejects_missing_artifact(self):
        missing = expected_files(self.version)["Linux"][0]
        next(self.inputs.rglob(missing)).unlink()
        with self.assertRaisesRegex(ValueError, "Linux package is incomplete"):
            create_platform_packages(self.inputs, self.outputs, self.version)

    def test_rejects_duplicate_artifact(self):
        duplicate = expected_files(self.version)["Android"][0]
        extra = self.inputs / "duplicate"
        extra.mkdir()
        (extra / duplicate).write_bytes(b"duplicate")
        with self.assertRaisesRegex(ValueError, "Duplicate artifact filename"):
            create_platform_packages(self.inputs, self.outputs, self.version)

    def test_rejects_invalid_version(self):
        with self.assertRaisesRegex(ValueError, "Invalid four-part version"):
            expected_files("1.26.9")


if __name__ == "__main__":
    unittest.main()
