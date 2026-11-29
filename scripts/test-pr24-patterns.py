#!/usr/bin/env python3
"""Synthetic checks for the history and working-tree guards; all Git setup stays in temporary fixtures."""
import os
import re
import runpy
import shutil
import subprocess
import tempfile
import unittest
import zipfile
from pathlib import Path

patterns = runpy.run_path(str(Path(__file__).with_name('pr24-path-patterns.py')))
python_pattern = re.compile('|'.join(patterns['PATTERNS']))
byte_pattern = re.compile(('|'.join(patterns['PATTERNS'])).encode('ascii'))
windows_root = 'Z:' + '\\' + 'Users' + '\\'
mac_root = '/' + 'Users' + '/'
linux_root = '/' + 'home' + '/'


class PathPatternTests(unittest.TestCase):
    def test_working_tree_guard_checks_all_three_home_formats_without_echoing_accounts(self):
        # This invokes the actual public CI command, not the historical regex.
        shell = shutil.which('pwsh') or shutil.which('powershell')
        self.assertIsNotNone(shell, 'PowerShell is required to exercise the public guard')
        with tempfile.TemporaryDirectory(prefix='ga-public-guard-') as temporary:
            root = Path(temporary)
            subprocess.run(['git', '-C', temporary, 'init', '-q'], check=True, capture_output=True)
            subprocess.run(['git', '-C', temporary, '-c', 'user.name=Fixture', '-c', 'user.email=noreply@github.com',
                            '-c', 'commit.gpgsign=false', 'commit', '-q', '--allow-empty', '-m', 'fixture'],
                           check=True, capture_output=True)
            script = Path(__file__).resolve().with_name('audit-public-repo.ps1')
            def scan():
                return subprocess.run([shell, '-NoProfile', '-File', str(script), temporary], capture_output=True, timeout=40)
            def hide_on_windows(path):
                if os.name == 'nt':
                    subprocess.run(['attrib', '+H', str(path)], check=True, capture_output=True)

            (root / 'safe.txt').write_text('docs/project/readme', encoding='utf-8')
            hidden = root / '.scanner-settings'
            hidden.write_text('docs/project/readme', encoding='utf-8')
            hide_on_windows(hidden)
            subprocess.run(['git', '-C', temporary, 'add', '--', hidden.name], check=True, capture_output=True)
            self.assertEqual(0, scan().returncode, 'Readable hidden files must not fail the audit')
            marker = "Synthetic O'Neil"
            private_name = 'PrivateFilenameCanary'
            for name, path in [(private_name + ' 測試.txt', windows_root), ('space name.txt', mac_root), ('未追蹤.txt', linux_root)]:
                (root / name).write_text(path + marker + '/Documents', encoding='utf-8')
            hidden_canary = root / ('.' + private_name)
            hidden_canary.write_text(linux_root + marker + '/Documents', encoding='utf-8')
            hide_on_windows(hidden_canary)
            subprocess.run(['git', '-C', temporary, 'add', '--', private_name + ' 測試.txt'], check=True, capture_output=True)
            apk = root / (private_name + ' 測試.apk')
            with zipfile.ZipFile(apk, 'w') as container:
                container.writestr(private_name + '.keystore', b'synthetic')
            subprocess.run(['git', '-C', temporary, 'add', '--', apk.name], check=True, capture_output=True)
            found = scan()
            self.assertEqual(1, found.returncode, 'Public guard must reject this synthetic checkout')
            self.assertEqual(4, found.stdout.count(b'[FAIL] Workstation home path in working file'))
            self.assertEqual(1, found.stdout.count(b'[FAIL] Sensitive entry inside tracked APK'))
            self.assertNotIn(marker.encode(), found.stdout + found.stderr)
            self.assertNotIn(private_name.encode(), found.stdout + found.stderr)

    def test_supported_accounts_in_both_engines(self):
        fixtures = [windows_root + 'Synthetic Person' + '\\Documents\\',
                    'c:/' + 'users/' + 'synthetic-person/Documents/',
                    mac_root + 'Synthetic Person/Documents/',
                    linux_root + 'synthetic-person/Documents/',
                    windows_root + '測試人' + '\\Documents\\',
                    mac_root + '測試人/Documents/',
                    linux_root + '測試人/Documents/']
        with tempfile.TemporaryDirectory(prefix='ga-pr24-synthetic-') as temporary:
            for index, value in enumerate(fixtures):
                with self.subTest(index=index):
                    self.assertIsNotNone(python_pattern.search(value))
                    self.assertIsNotNone(byte_pattern.search(value.encode('utf-8')))
                    fixture = Path(temporary) / 'fixture.txt'
                    fixture.write_bytes(('Synthetic: ' + value + '\r\n').encode('utf-8'))
                    result = subprocess.run(['git', '-c', 'core.fsmonitor=false', 'grep', '--no-index',
                        '-I', '-q', '-E', patterns['GREP_PATTERN'], '--', 'fixture.txt'],
                        cwd=temporary, capture_output=True)
                    self.assertEqual(0, result.returncode, 'Git ERE missed a supported synthetic account')

    def test_python_replacement_preserves_following_lines(self):
        for root, suffix in ((windows_root, '\\keep.txt'), (mac_root, '/keep.txt'), (linux_root, '/keep.txt')):
            for newline in ('\n', '\r\n', '\r'):
                with self.subTest(root=root[:1], newline=repr(newline)):
                    # A truncated first line must not eat a later path separator.
                    text = root + 'incomplete' + newline + 'following-line' + suffix + newline
                    self.assertEqual(text, python_pattern.sub('[REDACTED_HOME]/', text))
                    raw = text.encode('utf-8')
                    self.assertEqual(raw, byte_pattern.sub(b'[REDACTED_HOME]/', raw))
                    complete = root + '測試人' + suffix + newline + 'keep this exact line' + newline
                    output = python_pattern.sub('[REDACTED_HOME]/', complete)
                    self.assertEqual(complete.count('\r'), output.count('\r'))
                    self.assertEqual(complete.count('\n'), output.count('\n'))
                    self.assertTrue(output.endswith('keep this exact line' + newline))
                    self.assertNotIn('測試人', output)

    def test_negative_paths_and_truncated_lines(self):
        fixtures = ['C:/Windows/System32/', '/var/data/file', '/tmp/Users/foo', 'docs/project/local',
                    windows_root + 'incomplete\r\nnext-line/file',
                    mac_root + 'incomplete\r\nnext-line/file',
                    linux_root + 'incomplete\r\nnext-line/file']
        with tempfile.TemporaryDirectory(prefix='ga-pr24-negative-') as temporary:
            fixture = Path(temporary) / 'fixture.txt'
            for index, value in enumerate(fixtures):
                with self.subTest(index=index):
                    self.assertIsNone(python_pattern.search(value))
                    fixture.write_bytes(value.encode('utf-8'))
                    result = subprocess.run(['git', '-c', 'core.fsmonitor=false', 'grep', '--no-index',
                        '-I', '-q', '-E', patterns['GREP_PATTERN'], '--', 'fixture.txt'],
                        cwd=temporary, capture_output=True)
                    self.assertEqual(1, result.returncode, 'Git ERE false positive or operational failure')


if __name__ == '__main__':
    unittest.main()
