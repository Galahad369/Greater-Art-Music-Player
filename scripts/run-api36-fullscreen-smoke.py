#!/usr/bin/env python3
"""Run and verify API36 UI component and isolated real-dock menu tests."""
from datetime import datetime, timezone
import hashlib
import json
import uuid
import os
import re
from pathlib import Path
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET


CLASSES = (
    ("NowPlayingToolbarChromeTest", 5),
    ("FullscreenTransportIconColorTest", 4),
    ("FullscreenAmbientBoundsTest", 2),
    ("FullscreenToolbarTest", 4),
    ("SettingsClarityTest", 5),
    ("LibraryLocateSelectionTest", 12),
    ("LibraryFamilyTabsTest", 1),
    ("LibraryPlayingMarkerTest", 5),
    ("HistoryDialogTest", 2),
    ("CompactNowPlayingTest", 7),
    ("TimelineReadoutsTest", 1),
    ("StackRowDragTest", 7),
    ("StackCardStripTest", 7),
    ("SettingsNavigationTest", 5),
    ("LibraryDockMenuTest", 1),
)
PACKAGE = "com.local.listentomusic.ui."


def inspect_results(directory, class_name, expected):
    report = dict(class_name=class_name, expected=expected, tests=0,
                  failures=0, errors=0, skipped=0, cases=[], outcomes=[], problems=[])
    files = sorted(directory.rglob("*.xml")) if directory.exists() else []
    if not files:
        report["problems"].append("No fresh JUnit XML results")
    for path in files:
        try:
            root = ET.parse(path).getroot()
            suites = list(root.iter("testsuite"))
            if not suites:
                raise ValueError("Missing testsuite element")
            for suite in suites:
                actual = len(list(suite.iter("testcase")))
                if "tests" in suite.attrib and int(suite.attrib["tests"]) != actual:
                    raise ValueError("Declared suite count disagrees with testcase count")
                for key in ("failures", "errors", "skipped"):
                    if int(suite.attrib.get(key, "0")) != 0:
                        report["problems"].append(f"{path.name}: declared {key}={suite.attrib[key]}")
            for case in root.iter("testcase"):
                identity = (case.get("classname", ""), case.get("name", ""))
                if identity[0] != class_name or not identity[1]:
                    report["problems"].append(f"Unexpected testcase identity: {identity}")
                if identity in report["cases"]:
                    report["problems"].append(f"Duplicate testcase: {identity}")
                report["cases"].append(identity)
                report["tests"] += 1
                details = []
                for tag, key in (("failure", "failures"), ("error", "errors"), ("skipped", "skipped")):
                    report[key] += int(case.find(tag) is not None)
                    for result in case.findall(tag):
                        details.append(dict(kind=tag, attributes=dict(result.attrib),
                                            text="".join(result.itertext())))
                status = next((status for tag, status in
                               (("error", "error"), ("failure", "failed"), ("skipped", "skipped"))
                               if case.find(tag) is not None), "passed")
                report["outcomes"].append(dict(class_name=identity[0], name=identity[1],
                                              status=status, details=details))
        except (ET.ParseError, OSError, ValueError) as error:
            report["problems"].append(f"{path.name}: {error}")
    if report["tests"] != expected:
        report["problems"].append(f"Expected {expected} tests; observed {report['tests']}")
    if any(report[key] for key in ("failures", "errors", "skipped")):
        report["problems"].append("Test failures, errors, or skips are not a pass")
    return report


def disposable_api36():
    # connectedDebugAndroidTest can target more than one device. Refuse a
    # shared machine before Gradle can install anything, not just before grants.
    serial = os.environ.get("ANDROID_SERIAL", "")
    if (os.environ.get("GITHUB_ACTIONS") != "true" or
            os.environ.get("RUNNER_ENVIRONMENT") != "github-hosted" or
            not serial.startswith("emulator-") or not serial[9:].isdecimal()):
        return False
    devices = subprocess.run(("adb", "devices"), capture_output=True, text=True, check=True)
    rows = [line.split() for line in devices.stdout.splitlines()[1:] if line.strip()]
    if rows != [[serial, "device"]]:
        return False
    sdk = subprocess.run(("adb", "-s", serial, "shell", "getprop", "ro.build.version.sdk"),
                         capture_output=True, text=True, check=True)
    return sdk.stdout.strip() == "36"


def allow_disposable_app_test(project, *, dock):
    """Install the owned debug fixture and grant declared appops on hosted API36 only."""
    if not disposable_api36():
        return ["Refusing to modify permissions outside a disposable Android emulator"]
    package = "com.local.listentomusic"
    apk = project / "app/build/outputs/apk/debug/app-debug.apk"
    installed = subprocess.run(("adb", "shell", "pm", "path", package),
                               check=False, capture_output=True, text=True)
    if installed.returncode or "package:" not in installed.stdout:
        if not apk.is_file():
            return ["Prior Gradle build did not produce the expected disposable debug APK"]
        attempt = subprocess.run(("adb", "install", "-r", str(apk)),
                                 check=False, capture_output=True, text=True)
        if attempt.returncode:
            return [f"Could not install owned debug test APK: {attempt.stderr.strip()}"]
    commands = [("adb", "shell", "pm", "grant", package, "android.permission.POST_NOTIFICATIONS")]
    if dock:
        commands.extend([
            ("adb", "shell", "appops", "set", package, "SYSTEM_ALERT_WINDOW", "allow"),
            ("adb", "shell", "appops", "set", package, "MANAGE_EXTERNAL_STORAGE", "allow"),
        ])
    problems = []
    for command in commands:
        try:
            result = subprocess.run(command, check=False, capture_output=True, text=True)
        except OSError as error:
            problems.append(str(error))
            continue
        if result.returncode:
            problems.append(f"App permission preflight exit {result.returncode}: "
                            f"{' '.join(command)}: {result.stderr.strip()}")
    return problems


def installed_receipt(project, token):
    apks = project / "app/build/outputs/apk"
    player = apks / "debug/app-debug.apk"
    tests = apks / "androidTest/debug/app-debug-androidTest.apk"
    if not player.is_file() or not tests.is_file():
        return None
    hashes = [hashlib.sha256(file.read_bytes()).hexdigest() for file in (player, tests)]
    log = subprocess.run(("adb", "logcat", "-d", "-v", "raw", "GreaterArtUiHash:I", "*:S"),
                         capture_output=True, text=True, check=False)
    matches = [line.split() for line in log.stdout.splitlines() if line.startswith(token + " ")]
    if log.returncode or matches != [[token, *hashes]]:
        return None
    return dict(app=hashes[0], tests=hashes[1])


def motion_summary(token):
    # These are nine pixel positions and three differences. Never export screenshots or logcat.
    log = subprocess.run(("adb", "logcat", "-d", "-v", "raw", "GreaterArtMotion:I", "*:S"),
                         capture_output=True, text=True, check=False)
    rows = [line.removeprefix(token + " ") for line in log.stdout.splitlines()
            if line.startswith(token + " ")]
    if log.returncode or len(rows) != 1 or not re.fullmatch(r"[0-9]{1,7}(?: [0-9]{1,7}){11}", rows[0]):
        return None
    return list(map(int, rows[0].split()))


def run(project):
    if not disposable_api36():
        print("Expected one disposable GitHub-hosted API 36 emulator")
        return 1
    evidence_root = project / "app/build/reports/api36-fullscreen-components"
    evidence_root.mkdir(parents=True, exist_ok=True)
    timestamp = datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%S.%fZ-")
    evidence = Path(tempfile.mkdtemp(prefix=timestamp, dir=evidence_root))
    results = project / "app/build/outputs/androidTest-results/connected"

    def archive(label):
        destination = evidence / label
        if results.exists():
            shutil.move(str(results), str(destination))
        return destination

    # Keep prior reports, but never count them as this invocation's results.
    archive("preexisting-results")
    print(f"Component evidence directory: {evidence}", flush=True)
    reports = []
    baseline = None
    for short_name, expected in CLASSES:
        class_name = PACKAGE + short_name
        print(f"Running {class_name}; expected {expected} tests", flush=True)
        preflight = []
        if short_name in ("SettingsNavigationTest", "LibraryDockMenuTest"):
            preflight = allow_disposable_app_test(project, dock=short_name == "LibraryDockMenuTest")
        if preflight:
            print(f"{short_name} permission setup failed: {preflight}", flush=True)
        token = uuid.uuid4().hex
        command = [str(project / "gradlew"), ":app:connectedDebugAndroidTest", "--no-daemon",
                   f"-Pandroid.testInstrumentationRunnerArguments.class={class_name}",
                   f"-Pandroid.testInstrumentationRunnerArguments.listener={PACKAGE}InstalledAppReceipt",
                   f"-Pandroid.testInstrumentationRunnerArguments.gaReceipt={token}"]
        if short_name == "SettingsNavigationTest":
            command.append("-Pandroid.testInstrumentationRunnerArguments.gaDisposableFolders=true")
        if short_name == "LibraryDockMenuTest":
            command.append("-Pandroid.testInstrumentationRunnerArguments.gaDisposableDock=true")
        try:
            exit_code = subprocess.run(command, cwd=project, check=False).returncode if not preflight else None
            launch_error = None
        except OSError as error:
            exit_code, launch_error = None, str(error)
        report = inspect_results(archive(short_name), class_name, expected)
        receipt = installed_receipt(project, token) if exit_code is not None else None
        report["installed_sha256"] = receipt
        if short_name == "SettingsNavigationTest" and receipt:
            report["rail_centers_and_deltas_px"] = motion_summary(token)
            if report["rail_centers_and_deltas_px"] is None:
                report["problems"].append("Missing or invalid motion trace")
        if receipt:
            if baseline is None:
                baseline = receipt
            elif receipt != baseline:
                report["problems"].append("Installed APKs changed between groups")
        elif exit_code is not None:
            report["problems"].append("Could not verify installed app/test APK hashes")
        report["gradle_exit_code"] = exit_code
        report["problems"].extend(preflight)
        if exit_code:
            report["problems"].append(f"Gradle exited with {exit_code}")
        if launch_error:
            report["problems"].append(launch_error)
        reports.append(report)
        print(json.dumps(report, indent=2), flush=True)
    summary = dict(scope="Fixture-free components plus temporary WAV/playlist real-dock integration; "
                   "not exact-APK or physical A55 acceptance",
                   expected_tests=sum(count for _, count in CLASSES),
                   observed_tests=sum(report["tests"] for report in reports), classes=reports)
    passed = all(not report["problems"] for report in reports)
    summary["passed"] = passed
    (evidence / "summary.json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print(f"Component suite {'PASS' if passed else 'FAIL'}: "
          f"{summary['observed_tests']}/{summary['expected_tests']} tests; evidence {evidence}", flush=True)
    return 0 if passed else 1


if __name__ == "__main__":
    raise SystemExit(run(Path(__file__).resolve().parent.parent / "greater-art"))
