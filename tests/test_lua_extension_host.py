import shutil
import unittest

from core.lua_extension_host import render_system_summary


@unittest.skipUnless(shutil.which("lua5.4") or shutil.which("lua"), "Lua interpreter unavailable")
class LuaExtensionHostTests(unittest.TestCase):
    def test_renders_system_summary_through_lua(self):
        self.assertEqual(
            render_system_summary(25.5, 512, 1024),
            "CPU 25.5% | RAM 512 / 1024 MB",
        )

    def test_reports_unavailable_cpu(self):
        self.assertEqual(
            render_system_summary(None, 0, 0),
            "CPU unavailable | RAM 0 / 0 MB",
        )

    def test_rejects_invalid_memory_range(self):
        with self.assertRaises(ValueError):
            render_system_summary(10.0, 11, 10)


if __name__ == "__main__":
    unittest.main()
