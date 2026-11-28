#!/usr/bin/env python3
"""Read-only repository health report. No write, merge, branch-delete or publish capability."""
import argparse
import importlib.util
from pathlib import Path
import subprocess
import sys

PATH = Path(__file__).resolve()
SPEC = importlib.util.spec_from_file_location("safe_sync", PATH.with_name("sync-greater-art.py"))
sync = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(sync)

ROOT = sync.ROOT
REPOSITORY = sync.REPOSITORY


def gh(root, *args):
    """gh query; 'unavailable' on auth/network failure so the report never crashes."""
    try:
        return sync.run(root, sync.gh_command(), *args)
    except (RuntimeError, OSError, subprocess.TimeoutExpired):
        return "unavailable"


def section(title, lines):
    print(f"\n{title}")
    for line in lines:
        print(f"  {line}")


def current_source(root):
    text = sync.git(root, "show", f"HEAD:{sync.RULES}")
    marker = "Current source:"
    return text.split(marker)[1].splitlines()[0].strip(" *") if marker in text else "not found"


def doctor(root, args):
    sync.check_remote(root)
    head = sync.git(root, "rev-parse", "--short=12", "HEAD")
    branch = sync.git(root, "branch", "--show-current")
    ahead, behind = map(int, sync.git(root, "rev-list", "--left-right", "--count", "HEAD...origin/main").split())
    section("REPOSITORY", [
        f"remote={REPOSITORY}",
        f"local_head={head} branch={branch} ahead={ahead} behind={behind}",
        f"current_source={current_source(root)}",
        f"latest_verified_apk={sync.latest_apk(root).name}",
    ])
    branches = gh(root, "api", f"repos/{REPOSITORY}/branches", "--jq", ".[].name")
    section("BRANCHES", [
        f"remote branches: {', '.join(branches.splitlines()) if branches else 'unavailable'}",
        "",
    ])
    prs = gh(root, "pr", "list", "--repo", REPOSITORY, "--state", "open",
             "--json", "number,title,headRefName", "--jq", '.[] | [.number,.headRefName,.title] | @tsv')
    section("OPEN PRs", prs.splitlines() if prs not in ("unavailable", "") else [prs or "none"])
    runs = gh(root, "run", "list", "--branch", "main", "--limit", "6",
              "--json", "name,conclusion,createdAt", "--jq",
              '.[] | [.createdAt[0:19],(.conclusion // "pending"),.name] | @tsv')
    section("RECENT MAIN CI", runs.splitlines() if runs != "unavailable" else [runs])
    issue = gh(root, "issue", "view", "24", "--repo", REPOSITORY,
               "--json", "state,title", "--jq", '[.state,.title] | @tsv')
    section("BLOCKERS", [f"issue #24 {issue}" if issue != "unavailable" else issue])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Read-only health check (default)")
    args = parser.parse_args()
    try:
        doctor(ROOT, args)
        return 0
    except (RuntimeError, OSError, subprocess.TimeoutExpired) as error:
        print(f"STOPPED: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
