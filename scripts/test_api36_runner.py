"""Exercise the API 36 runner's real evidence lifecycle without ADB or Gradle."""
from contextlib import redirect_stdout
from io import StringIO
import json
from pathlib import Path
import runpy
from subprocess import CompletedProcess
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch
from xml.etree import ElementTree as ET


class Api36RunnerTest(unittest.TestCase):
    def test_each_run_uses_fresh_reports_and_preserves_prior_results(self):
        script = Path(__file__).with_name("run-api36-fullscreen-smoke.py")
        module = runpy.run_path(str(script))
        runner = module["run"]
        groups = dict(module["CLASSES"])
        with TemporaryDirectory() as temp:
            project = Path(temp)
            results = project / "app/build/outputs/androidTest-results/connected"
            reports = project / "app/build/reports/api36-fullscreen-components"
            results.mkdir(parents=True)
            (results / "old.xml").write_text("<old/>", encoding="utf-8")

            def gradle(command, cwd, check):
                self.assertEqual(command[1], ":app:connectedDebugAndroidTest")
                self.assertEqual(cwd, project)
                self.assertFalse(results.exists())
                name = command[3].split("=", 1)[1]
                short = name.removeprefix(module["PACKAGE"])
                if short != missing:
                    suite = ET.Element("testsuite")
                    for index in range(groups[short]):
                        ET.SubElement(suite, "testcase", classname=name, name=str(index))
                    results.mkdir(parents=True)
                    ET.ElementTree(suite).write(results / "test.xml")
                return CompletedProcess(command, 0)

            with patch.dict(runner.__globals__, disposable_api36=lambda: True,
                            allow_disposable_dock_test=lambda project: []), \
                    patch("subprocess.run", side_effect=gradle), redirect_stdout(StringIO()):
                missing = None
                self.assertEqual(runner(project), 0)
                first, = reports.iterdir()
                self.assertTrue((first / "preexisting-results/old.xml").is_file())
                missing = "LibraryDockMenuTest"
                self.assertEqual(runner(project), 1)
            second, = set(reports.iterdir()) - {first}
            for folder, count, passed in ((first, 15, True), (second, 14, False)):
                summary = json.loads((folder / "summary.json").read_text(encoding="utf-8"))
                self.assertEqual(summary["observed_tests"], count)
                self.assertEqual(summary["passed"], passed)


if __name__ == "__main__":
    unittest.main()
