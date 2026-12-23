import os
import unittest
from unittest.mock import patch

os.environ.setdefault("QT_QPA_PLATFORM", "offscreen")

from PySide6.QtWidgets import QApplication
from desktop.window import SystemMonitorWindow


class DesktopUiTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.app = QApplication.instance() or QApplication([])

    @patch("desktop.window.get_system_info", return_value={
        "system": "Linux", "release": "test", "architecture": "x86_64",
        "cores": 4, "cpu": 12.5, "ram_used": 1.0, "ram_total": 4.0,
        "ram_percent": 25.0, "disk_percent": 50.0,
        "battery": {"percentage": 80},
    })
    def test_window_renders_native_metrics(self, get_info):
        window = SystemMonitorWindow(refresh_interval_ms=5000)
        self.assertEqual(window.windowTitle(), "Samuel System Monitor")
        self.assertEqual(window.metrics["cpu"].text(), "12.5%")
        self.assertEqual(window.metrics["ram"].text(), "1.00 / 4.00 GB (25.0%)")
        self.assertEqual(window.metrics["disk"].text(), "50.0% usado")
        self.assertEqual(window.metrics["battery"].text(), "80%")
        window.close()
        get_info.assert_called_once()


if __name__ == "__main__":
    unittest.main()
