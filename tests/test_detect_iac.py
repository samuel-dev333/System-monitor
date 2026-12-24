import tempfile
import unittest
from pathlib import Path

from scripts.detect_iac import find_iac_files


class DetectIaCTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)

    def tearDown(self):
        self.temp.cleanup()

    def touch(self, relative: str) -> None:
        path = self.root / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text("fixture", encoding="utf-8")

    def test_detects_root_terraform_and_nested_templates(self):
        self.touch("main.tf")
        self.touch("terraform/network.tf.json")
        self.touch("k8s/deployment.yaml")
        self.assertEqual(
            [p.as_posix() for p in find_iac_files(self.root)],
            ["k8s/deployment.yaml", "main.tf", "terraform/network.tf.json"],
        )

    def test_ignores_unrelated_yaml_and_generated_directories(self):
        self.touch(".github/workflows/build.yml")
        self.touch("build/terraform/main.tf")
        self.touch("node_modules/infra/template.yaml")
        self.assertEqual(find_iac_files(self.root), [])

    def test_detects_cloudformation_templates(self):
        self.touch("cloudformation/vpc.template")
        self.assertEqual(
            [p.as_posix() for p in find_iac_files(self.root)],
            ["cloudformation/vpc.template"],
        )


if __name__ == "__main__":
    unittest.main()
