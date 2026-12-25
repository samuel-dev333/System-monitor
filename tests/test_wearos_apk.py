import tempfile
import unittest
import zipfile
from pathlib import Path
from scripts.verify_wearos_apk import REQUIRED_ABIS, verify_wearos_apk

class WearOsApkValidationTests(unittest.TestCase):
    def make_apk(self, path: Path, abis=REQUIRED_ABIS):
        with zipfile.ZipFile(path, "w") as apk:
            for item in ("AndroidManifest.xml", "classes.dex", "resources.arsc"):
                apk.writestr(item, b"test")
            for abi in abis:
                apk.writestr(f"lib/{abi}/libsystem_monitor_android.so", b"native")

    def test_accepts_complete_wearos_apk(self):
        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / "wear.apk"
            self.make_apk(apk)
            verify_wearos_apk(apk)

    def test_rejects_missing_native_abi(self):
        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / "wear.apk"
            self.make_apk(apk, REQUIRED_ABIS[:-1])
            with self.assertRaisesRegex(ValueError, "missing native ABIs"):
                verify_wearos_apk(apk)

if __name__ == "__main__":
    unittest.main()
