import struct
import tempfile
import unittest
from pathlib import Path

from scripts.verify_pe import read_pe_machine, verify_pe_architecture


class VerifyPEArchitectureTests(unittest.TestCase):
    def make_pe(self, machine: int) -> Path:
        temp = tempfile.NamedTemporaryFile(delete=False)
        path = Path(temp.name)
        temp.close()
        data = bytearray(0x80 + 6)
        data[:2] = b"MZ"
        struct.pack_into("<I", data, 0x3C, 0x80)
        data[0x80:0x84] = b"PE\0\0"
        struct.pack_into("<H", data, 0x84, machine)
        path.write_bytes(data)
        self.addCleanup(path.unlink, missing_ok=True)
        return path

    def test_reads_x86_x64_and_arm64_machine_codes(self):
        for architecture, machine in (("x86", 0x014C), ("x64", 0x8664), ("arm64", 0xAA64)):
            with self.subTest(architecture=architecture):
                path = self.make_pe(machine)
                self.assertEqual(read_pe_machine(path), machine)
                verify_pe_architecture(path, architecture)

    def test_rejects_wrong_architecture(self):
        path = self.make_pe(0xAA64)
        with self.assertRaisesRegex(ValueError, "expected x64"):
            verify_pe_architecture(path, "x64")

    def test_rejects_non_pe_file(self):
        temp = tempfile.NamedTemporaryFile(delete=False)
        path = Path(temp.name)
        temp.write(b"not a PE executable")
        temp.close()
        self.addCleanup(path.unlink, missing_ok=True)
        with self.assertRaisesRegex(ValueError, "not a valid"):
            read_pe_machine(path)


if __name__ == "__main__":
    unittest.main()
