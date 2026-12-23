import tempfile
import unittest
import zipfile
from pathlib import Path
from scripts.verify_android_apk import REQUIRED_ABIS, verify_android_apk

class VerifyAndroidApkTests(unittest.TestCase):
    def make_apk(self, path: Path, abis=REQUIRED_ABIS):
        with zipfile.ZipFile(path, "w") as archive:
            archive.writestr("AndroidManifest.xml", b"manifest")
            for abi in abis:
                archive.writestr(f"lib/{abi}/libsystem_monitor_android.so", b"native")

    def test_accepts_universal_apk_with_all_required_abis(self):
        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / "universal.apk"
            self.make_apk(apk)
            self.assertEqual(verify_android_apk(apk), REQUIRED_ABIS)

    def test_rejects_apk_missing_an_abi(self):
        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / "missing-abi.apk"
            self.make_apk(apk, REQUIRED_ABIS[:-1])
            with self.assertRaisesRegex(ValueError, "arm64-v8a"):
                verify_android_apk(apk)

    def test_rejects_apk_without_manifest(self):
        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / "no-manifest.apk"
            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("lib/x86/libsystem_monitor_android.so", b"native")
            with self.assertRaisesRegex(ValueError, "AndroidManifest.xml"):
                verify_android_apk(apk)

if __name__ == "__main__":
    unittest.main()
