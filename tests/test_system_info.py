import unittest
from unittest.mock import patch

import system_info


class SystemInfoTests(unittest.TestCase):
    def test_system_info_has_expected_keys(self):
        result = system_info.get_system_info()
        expected = {
            "system", "release", "architecture", "cpu", "cores",
            "ram_total", "ram_used", "ram_percent", "disk_percent",
            "battery", "processes",
        }
        self.assertTrue(expected.issubset(result.keys()))

    @patch("core.system_info.psutil.cpu_percent", return_value=[10.0, 20.0, 30.0])
    def test_cpu_aggregate_and_per_core_share_one_sample(self, cpu_percent):
        result = system_info.get_system_info()
        self.assertEqual(result["cpu"], 20.0)
        self.assertEqual(result["cpu_per_core"], [10.0, 20.0, 30.0])
        cpu_percent.assert_called_once_with(interval=0.15, percpu=True)

    def test_process_list_is_bounded(self):
        result = system_info.get_process_info()
        self.assertLessEqual(len(result["items"]), 20)


if __name__ == "__main__":
    unittest.main()
