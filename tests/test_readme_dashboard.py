import importlib.util, unittest
from pathlib import Path
p=Path(__file__).resolve().parents[1]/"scripts"/"update_readme_dashboard.py"
spec=importlib.util.spec_from_file_location("dashboard",p)
dashboard=importlib.util.module_from_spec(spec); spec.loader.exec_module(dashboard)
class DashboardTests(unittest.TestCase):
    def test_preserves_content_outside_markers(self):
        src="# Title\n\n"+dashboard.START+"\nold\n"+dashboard.END+"\n\n## Keep"
        out=dashboard.replace_dashboard(src,"## New")
        self.assertTrue(out.startswith("# Title\n")); self.assertTrue(out.endswith("\n\n## Keep"))
        self.assertIn("## New",out); self.assertNotIn("\nold\n",out)
    def test_requires_exact_marker_pair(self):
        with self.assertRaises(ValueError): dashboard.replace_dashboard("no markers","new")
        with self.assertRaises(ValueError): dashboard.replace_dashboard(dashboard.START+dashboard.END+dashboard.START+dashboard.END,"new")
    def test_renders_job_and_escapes_pipe(self):
        run={"conclusion":"success","run_number":12,"html_url":"https://github.com/run/12","head_sha":"abcdef012345","head_branch":"main","updated_at":"2026-12-25T10:00:00Z"}
        out=dashboard.render_dashboard(run,[{"name":"Android | build","conclusion":"success","html_url":"https://github.com/job"}])
        self.assertIn("run #12",out); self.assertIn("Android \\| build",out)
if __name__=="__main__": unittest.main()
