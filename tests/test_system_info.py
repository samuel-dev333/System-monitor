import unittest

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

    def test_process_list_is_bounded(self):
        result = system_info.get_process_info()
        self.assertLessEqual(len(result["items"]), 20)


if __name__ == "__main__":
    unittest.main()
