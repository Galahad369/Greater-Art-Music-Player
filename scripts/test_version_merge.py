import importlib.util
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

spec = importlib.util.spec_from_file_location("guard", Path(__file__).with_name("validate-greater-art-version.py"))
guard = importlib.util.module_from_spec(spec)
spec.loader.exec_module(guard)


class BetaVersionTest(unittest.TestCase):
    def check_archive(self, latest, latest_code, extra=()):
        with tempfile.TemporaryDirectory() as folder, patch.object(guard, "ROOT", Path(folder)):
            def write(path, text):
                target = Path(folder) / path
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(text, encoding="utf-8")

            write(guard.GRADLE_REL, 'versionName = "0.22.86"\nversionCode = 408')
            write(guard.RULES_REL, f"""Current source: **0.22.86 (code 408)**
Current release state: **SOURCE_ONLY**
Latest verified APK: **{latest} (code {latest_code})**
Allowed series transition: **1.22.85 -> 0.22.85**
- 1.22.85 (code 406)
- 0.22.85 (code 407)
- 0.22.86 (code 408)
""")
            write(guard.HANDOFF_REL, f"""**Current version:** `{latest} (code {latest_code})`
**Latest APK:** `releases/GreaterArt-{latest}.apk`
""")
            for name in {"1.22.85", latest, *extra}:
                write(f"{guard.RELEASES_REL}/GreaterArt-{name}.apk", "fixture")
            errors = []
            guard.validate_current_state(errors, require_release=False)
            return errors

    def test_retained_1x_apk_is_older_than_verified_beta(self):
        self.assertEqual([], self.check_archive("0.22.85", 407))

    def test_unverified_beta_is_newer_than_last_1x_download(self):
        errors = self.check_archive("1.22.85", 406, ["0.22.85"])
        self.assertTrue(any("unverified APK newer" in e for e in errors), errors)

    def test_untracked_apk_cannot_hide_behind_low_major(self):
        errors = self.check_archive("1.22.85", 406, ["0.1.0"])
        self.assertTrue(any("not in the version ledger" in e for e in errors), errors)

    def test_beta_transition_never_reuses_an_install_code(self):
        rules = "Allowed series transition: **1.22.85 -> 0.22.85**"
        self.assertFalse(guard.is_allowed_version_code_step("1.22.85", 406, "0.22.85", 406, rules, rules))


class IntegrationMergeTest(unittest.TestCase):
    def test_only_desktop_owned_workflow_uses_desktop_guard(self):
        self.assertFalse(guard.is_versioned_code_path(".github/workflows/windows-desktop-ci.yml", "a", "b"))
        self.assertTrue(guard.is_versioned_code_path(".github/workflows/android-ci.yml", "a", "b"))
        self.assertTrue(guard.is_versioned_code_path(".github/workflows/version-consistency.yml", "a", "b"))

    def check_merge(self, parents, trees):
        def git(*args):
            if args[0] == "rev-list":
                return "commit " + " ".join(parents)
            return trees[args[1].split("^")[0]]
        with patch.object(guard, "run_git", side_effect=git):
            return guard.is_pure_integration_merge("commit")

    def test_normal_commit_never_exempt(self):
        self.assertFalse(self.check_merge(["a"], {"commit": "same", "a": "same"}))

    def test_exact_second_parent_integration(self):
        self.assertTrue(self.check_merge(["a", "b"], {"commit": "verified", "a": "old", "b": "verified"}))

    def test_conflict_resolution_not_exempt(self):
        self.assertFalse(self.check_merge(["a", "b"], {"commit": "new", "a": "old", "b": "branch"}))


if __name__ == "__main__":
    unittest.main()
