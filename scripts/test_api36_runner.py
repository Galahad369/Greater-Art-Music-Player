"""Exercise the API 36 runner's real evidence lifecycle without ADB or Gradle."""
from contextlib import redirect_stdout
from io import StringIO
import hashlib
import json
from pathlib import Path
import runpy
from subprocess import CompletedProcess
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch
from xml.etree import ElementTree as ET


class Api36RunnerTest(unittest.TestCase):
    def test_motion_summary_only_accepts_one_fresh_numeric_trace(self):
        script = Path(__file__).with_name("run-api36-fullscreen-smoke.py")
        read = runpy.run_path(str(script))["motion_summary"]
        values = "533 602 660 590 533 879 533 187 533 0 0 0"
        with patch("subprocess.run") as adb:
            adb.return_value = CompletedProcess([], 0, stdout=f"old {values}\nfresh {values}\n")
            self.assertEqual(read("fresh"), list(map(int, values.split())))
            for text in ("", f"old {values}", f"fresh {values} extra", "fresh 533",
                         f"fresh {values}\nfresh {values}"):
                adb.return_value = CompletedProcess([], 0, stdout=text)
                self.assertIsNone(read("fresh"))

    def test_receipt_must_match_both_installed_packages_and_current_invocation(self):
        verify = runpy.run_path(str(Path(__file__).with_name("run-api36-fullscreen-smoke.py")))["installed_receipt"]
        with TemporaryDirectory() as temp:
            project = Path(temp)
            apks = project / "app/build/outputs/apk"
            app, tests = apks / "debug/app-debug.apk", apks / "androidTest/debug/app-debug-androidTest.apk"
            for path in (app, tests):
                path.parent.mkdir(parents=True)
                path.write_bytes(path.name.encode())
            a, b = [hashlib.sha256(path.read_bytes()).hexdigest() for path in (app, tests)]
            with patch("subprocess.run") as adb:
                adb.return_value = CompletedProcess([], 0, stdout=f"fresh {a} {b}\n")
                self.assertEqual(verify(project, "fresh"), dict(app=a, tests=b))
                for invalid in ("", f"old {a} {b}", f"fresh {b} {b}", f"fresh {a} {a}",
                                f"fresh {a} {b}\nfresh {a} {b}"):
                    adb.return_value = CompletedProcess([], 0, stdout=invalid)
                    self.assertIsNone(verify(project, "fresh"))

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
                self.assertEqual("-Pandroid.testInstrumentationRunnerArguments.gaDisposableFolders=true" in command,
                                 short == "SettingsNavigationTest")
                self.assertEqual("-Pandroid.testInstrumentationRunnerArguments.gaDisposableDock=true" in command,
                                 short == "LibraryDockMenuTest")
                if short != missing:
                    suite = ET.Element("testsuite")
                    for index in range(groups[short]):
                        ET.SubElement(suite, "testcase", classname=name, name=str(index))
                    results.mkdir(parents=True)
                    ET.ElementTree(suite).write(results / "test.xml")
                return CompletedProcess(command, int(short == failed))

            with patch.dict(runner.__globals__, disposable_api36=lambda: True,
                            installed_receipt=lambda project, token: dict(app="first", tests="second"),
                            motion_summary=lambda token: list(range(12)),
                            allow_disposable_app_test=lambda project, dock: []), \
                    patch("subprocess.run", side_effect=gradle), redirect_stdout(StringIO()):
                failed = None
                missing = None
                self.assertEqual(runner(project), 0)
                first, = reports.iterdir()
                self.assertTrue((first / "preexisting-results/old.xml").is_file())
                missing = "LibraryDockMenuTest"
                self.assertEqual(runner(project), 1)
                second, = set(reports.iterdir()) - {first}
                missing = None
                failed = "NowPlayingToolbarChromeTest"
                self.assertEqual(runner(project), 1)
                third, = set(reports.iterdir()) - {first, second}
                cases = json.loads((third / "summary.json").read_text(encoding="utf-8"))["classes"]
                self.assertEqual(cases[0]["problems"], ["Gradle exited with 1"])
                self.assertIsNotNone(cases[0]["installed_sha256"])
                self.assertTrue(all(not case["problems"] for case in cases[1:]))
            for folder, count, passed in ((first, 68, True), (second, 67, False)):
                summary = json.loads((folder / "summary.json").read_text(encoding="utf-8"))
                self.assertEqual(summary["observed_tests"], count)
                self.assertEqual(summary["passed"], passed)


if __name__ == "__main__":
    unittest.main()
