#!/usr/bin/env python3
"""Boots the mod in a headless server and runs the permanent game tests, then greps the log. Standard library only.

Usage (repo root):  python3 tools/check_boot.py [--boot-only] [--sable] [--offline] [--timeout SECONDS] [--no-log] [--no-warn] [--grep REGEX [-m N] [-C N]]

Default: `./gradlew runGameTestServer` (no EULA needed, ~30 s once Gradle is warm). It loads every mod and mixin,
registers every block, item and fluid, loads every recipe and loot table, runs the game tests in
src/main/java/.../gametest/ (SmokeGameTests, MachineGameTests) and exits. Then check_log's rules run on run/logs/latest.log.
    --boot-only   `./gradlew runServer` instead: waits for "Done (", sends `stop`. Needs run/eula.txt with eula=true
                  (this script never writes it: accepting the EULA is yours to do).
    --sable       adds -Pwith_sable=true (the mixin check with Sable installed, see guide/systems/sable.md)
    --offline     pass --offline to Gradle (dependencies already cached)
    --timeout     kill the run after this many seconds (default 900)
    --no-log      skip the log grep
    --grep REGEX  after the run print the log lines matching REGEX (numbered; -m N lines, default 30; -C N context), so a
                  temporary game test's own lines need no `grep -n ... latest.log` / `sed -n` calls afterwards

Errors:
  boot-fail      Gradle or the server exited non-zero (a crash on boot, e.g. a duplicate registration, a bad mixin target)
  boot-timeout   the run did not finish in time (killed)
  boot-test      a game test failed; the finding lists the problems the test collected (all of them are in the log)
  boot-nogametest  the game test run reported no tests (the holder was not found)
Plus every log-* finding of check_log.py.
"""

import re
import subprocess
import sys
import threading
import time

from _check_common import ROOT, cli, rel

NAME = "check_boot"
OPTIONS = {"--boot-only": 0, "--sable": 0, "--offline": 0, "--timeout": 1, "--no-log": 0, "--no-warn": 0, "--grep": 1, "-m": 1,
           "-C": 1, "--log": 1, "--only": 1, "--changed": 0, "--allow-report": 0}  # option: how many values follow it
PREFIXES = ("boot-", "log-")  # finding ids this check emits (stale-allowlist detection)
TEST_LINE = re.compile(r"smoketest/\]: \[(\w+)\] (.*)")


def _arg(argv, flag, default):
    return argv[argv.index(flag) + 1] if flag in argv else default


def bad_option(argv):
    """The first argument this script does not know (a typo such as --sabel must not run a different test), or None."""
    i = 0
    while i < len(argv):
        if argv[i] not in OPTIONS:
            return argv[i]
        i += 1 + OPTIONS[argv[i]]
    return None


def run(ctx):
    argv = sys.argv[1:]
    boot_only = "--boot-only" in argv
    timeout = int(_arg(argv, "--timeout", 900))
    if boot_only:
        eula = ROOT / "run/eula.txt"
        if not eula.exists() or "eula=true" not in eula.read_text():
            ctx.error("boot-fail", "run/eula.txt does not say eula=true (accept the Minecraft EULA there yourself, or "
                      "drop --boot-only: the game test run needs none)")
            return
    task = "runServer" if boot_only else "runGameTestServer"
    cmd = [str(ROOT / "gradlew"), task] + (["--offline"] if "--offline" in argv else []) + (["-Pwith_sable=true"] if "--sable" in argv else [])
    print("running: %s (timeout %ds)" % (" ".join(cmd[1:]), timeout))
    started = time.time()
    proc = subprocess.Popen(cmd, cwd=ROOT, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                            text=True, errors="replace")
    lines = []
    done = threading.Event()

    def pump():
        for line in proc.stdout:
            lines.append(line.rstrip("\n"))
            if boot_only and "Done (" in line and not done.is_set():
                done.set()
                try:
                    proc.stdin.write("stop\n")
                    proc.stdin.flush()
                except OSError:
                    pass

    reader = threading.Thread(target=pump, daemon=True)
    reader.start()
    timed_out = False
    try:
        proc.wait(timeout=timeout)
    except subprocess.TimeoutExpired:
        timed_out = True
        proc.kill()
    reader.join(timeout=10)
    secs = time.time() - started
    text = "\n".join(lines)
    print("run finished in %.0fs (exit %s)" % (secs, "killed" if timed_out else proc.returncode))

    if timed_out:
        ctx.error("boot-timeout", "no result after %ds (the last lines: %s)" % (timeout, " | ".join(lines[-3:])[:300]))
    elif boot_only:
        if not done.is_set():
            ctx.error("boot-fail", "the server never printed 'Done (' (exit %s); last lines: %s"
                      % (proc.returncode, " | ".join(lines[-4:])[:400]))
        elif proc.returncode != 0:
            ctx.error("boot-fail", "the server booted but exited with %s" % proc.returncode)
        else:
            print("server booted and stopped cleanly")
    else:
        passed = re.search(r"All (\d+) required tests passed", text)
        failed = re.search(r"(\d+) required tests? failed", text)
        problems = {}
        for line in lines:
            m = TEST_LINE.search(line)
            if m and "/ERROR]" in line:
                problems.setdefault(m.group(1), []).append(m.group(2))
        for test, items in sorted(problems.items()):
            shown = "; ".join(i[:200] for i in items[:5])
            ctx.error("boot-test", "%s: %d problem(s): %s%s" % (test, len(items), shown, " ..." if len(items) > 5 else ""),
                      key=test)
        if passed:
            print("game tests: all %s required tests passed" % passed.group(1))
        elif failed:
            names = sorted({m.group(1) + ": " + m.group(2)[:200] for m in
                            (re.search(r"LogTestReporter\S*: (\w+) failed at [^!]*! (.*)", line) for line in lines) if m
                            and not any(m.group(1) == t.replace("_", "") or t in m.group(2) for t in problems)})
            for name in names:
                ctx.error("boot-test", "failed: " + name, key=name.split(":")[0])
            if not problems and not names:
                ctx.error("boot-test", "%s required game test(s) failed (see the log)" % failed.group(1))
        elif proc.returncode != 0:
            tail = [l for l in lines if l.strip()][-6:]
            ctx.error("boot-fail", "the game test server failed before the tests ran (exit %s): %s"
                      % (proc.returncode, " | ".join(tail)[:500]))
        else:
            ctx.error("boot-nogametest", "no game test result in the output")
        for line in lines:
            m = re.search(r"smoketest/\]: \[(\w+)\] checked (\d+)", line)
            if m:
                print("  %-20s %s checked" % (m.group(1), m.group(2)))

    if "--no-log" not in argv and not timed_out:
        import check_log
        check_log.run(ctx, all_common=not boot_only)


if __name__ == "__main__":
    if "-h" in sys.argv or "--help" in sys.argv:
        print(__doc__)
        sys.exit(0)
    unknown = bad_option(sys.argv[1:])
    if unknown:
        print("unknown option %s (known: %s)" % (unknown, " ".join(OPTIONS)))
        sys.exit(2)
    code = cli(NAME, run)
    if "--grep" in sys.argv:
        import check_log
        check_log.grep_log()
    sys.exit(code)
