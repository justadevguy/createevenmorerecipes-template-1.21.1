#!/usr/bin/env python3
"""Where the time of a full check_all.py run goes, against a saved baseline (backs the speed area of /optimize). Standard library only.

Usage (repo root):
    python3 tools/check_times.py [--run] [-n N] [--save]

    (none)   report the last full check_all.py run (build/check_times.json, which every full run writes)
    --run    do a full run first (about 45 s on 4 cores), with the phases of check_generated; its output goes to build/check_times.log
    -n N     how many checks and generators to list (default 8)
    --save   make the reported run the baseline of this kind of machine in tools/check_times_baseline.json (commit it)

Prints the wall time, the checks that use most CPU time, the slowest generators and one `verdict:` line:
    ok        nothing got clearly slower
    slower    the run or a check passed the limits below; each one is listed
    no baseline / not comparable   nothing to compare with, or the run cannot be trusted (see below)
Exit code 0 except when there is nothing to report, --run lacks the build it needs, or --save is refused. This is a report, not a check: check_all.py never runs it.

Checks are compared by CPU seconds: they run side by side, so a check's own wall time also counts waiting for the others.
A run is not comparable when a check failed (a failed generator is rerun, which costs time) or when it had to fill the
caches in build/ (javap output, generator order), as in a fresh clone or after a jar changed: run it again. A build or game
running at the same time (`precommit.py --check --boot`) slows a run down too, which nothing here can see: confirm a `slower` with --run on an idle machine. Baselines are kept per system and core count.
Not seen: check_boot.py, check_client.py and Gradle (they print their own seconds; guide/cloud.md has the table).
"""
import argparse
import json
import os
import platform
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LAST = ROOT / "build" / "check_times.json"
LOG = ROOT / "build" / "check_times.log"
BASELINE = ROOT / "tools" / "check_times_baseline.json"
GENERATORS = ROOT / "build" / "check_generated_seconds.json"
# Without these dozens of generators fail and are rerun one by one: the run takes minutes and measures nothing.
NEEDED = {"build/moddev": "python3 tools/build_quiet.py compileJava",
          "run/tacz/tacz_default_gun": "bash tools/cloud_setup.sh (after a compile; locally a game run also makes it)"}
JAVAP_CACHE = ROOT / "build" / "check_mixins_javap.json"  # check_mixins rewrites it only when it had to run javap
# Slower means BOTH the factor and the added seconds: runs differ by a few tenths of a second, which is a lot for a tiny check.
CHECK_FACTOR, CHECK_SECONDS = 1.5, 1.0
WALL_FACTOR, WALL_SECONDS = 1.25, 5.0


def cache_state():
    """Taken before a run and passed to was_cold() after it."""
    return GENERATORS.exists(), JAVAP_CACHE.stat().st_mtime_ns if JAVAP_CACHE.exists() else None


def was_cold(before):
    """True when the run since `before` paid for filling a cache: no generator order to start from, or javap had to run."""
    return not before[0] or cache_state()[1] != before[1]


def machine():
    return "%s-%dcpu" % (platform.system().lower(), os.cpu_count() or 0)


def read(path):
    try:
        return json.loads(path.read_text())
    except (OSError, ValueError):
        return {}


def slower(now, base):
    """Lines naming what passed the limits, the whole run first."""
    lines = []
    if now["wall"] > base["wall"] * WALL_FACTOR and now["wall"] - base["wall"] > WALL_SECONDS:
        lines.append("whole run: %.1fs -> %.1fs wall" % (base["wall"], now["wall"]))
    for name, t in now["checks"].items():
        old = base["cpu"].get(name)
        if old is None:
            if t["cpu"] > CHECK_SECONDS:
                lines.append("%s: new check, %.1fs CPU" % (name, t["cpu"]))
        elif t["cpu"] > old * CHECK_FACTOR and t["cpu"] - old > CHECK_SECONDS:
            lines.append("%s: %.1fs -> %.1fs CPU" % (name, old, t["cpu"]))
    return lines


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--run", action="store_true")
    ap.add_argument("-n", type=int, default=8)
    ap.add_argument("--save", action="store_true")
    args = ap.parse_args()

    if args.run:
        missing = [(p, fix) for p, fix in NEEDED.items() if not (ROOT / p).exists()]
        for path, fix in missing:
            print("%s is missing, so the generators would fail: run %s first" % (path, fix))
        if missing:
            return 1
        LAST.unlink(missing_ok=True)
        LOG.parent.mkdir(parents=True, exist_ok=True)
        with LOG.open("w") as log:
            subprocess.run([sys.executable, str(ROOT / "tools" / "check_all.py"), "--no-warn"], cwd=ROOT, stdout=log,
                           stderr=subprocess.STDOUT, env=dict(os.environ, CHECK_GENERATED_TIMING="1"))
    now = read(LAST)
    if not now:
        print("no times yet: use --run" if not args.run else "the run left no times: see %s" % LOG.relative_to(ROOT))
        return 1

    total = sum(t["cpu"] for t in now["checks"].values())
    print("full run: %.1fs wall, %.1fs CPU in %d checks (%s)" % (now["wall"], total, len(now["checks"]), machine()))
    base = read(BASELINE).get(machine())
    print("%-18s %7s %7s %9s" % ("check", "wall", "CPU", "baseline"))
    for name, t in sorted(now["checks"].items(), key=lambda kv: -kv[1]["cpu"])[:args.n]:
        old = (base or {}).get("cpu", {}).get(name)
        print("%-18s %6.1fs %6.1fs %9s" % (name, t["wall"], t["cpu"], "-" if old is None else "%.1fs" % old))
    gens = read(GENERATORS)
    if gens:
        print("slowest of %d generators (%.0fs in all, wall, run side by side):" % (len(gens), sum(gens.values())))
        for script, secs in sorted(gens.items(), key=lambda kv: -kv[1])[:args.n]:
            print("  %5.1fs %s" % (secs, script))
    if args.run:
        for line in LOG.read_text().splitlines():
            if line.startswith("timing: ") or line.endswith("rerun alone"):
                print(line[:200])

    problem = ("failed: " + ", ".join(now["failed"])) if now["failed"] else "it had to fill the caches in build/, run it again" if now["cold"] else None
    if problem:
        print("verdict: not comparable (%s)" % problem)
        return 1 if args.save else 0
    if args.save:
        data = read(BASELINE)
        data[machine()] = {"wall": now["wall"], "cpu": {n: t["cpu"] for n, t in sorted(now["checks"].items())}}
        BASELINE.write_text(json.dumps(data, indent=2, sort_keys=True) + "\n")
        print("saved as the %s baseline" % machine())
        return 0
    if base is None:
        print("verdict: no baseline for %s (--save makes this run the baseline)" % machine())
        return 0
    lines = slower(now, base)
    print("verdict: %s" % ("slower than the baseline (%.1fs wall)" % base["wall"] if lines else "ok (baseline %.1fs wall)" % base["wall"]))
    for line in lines:
        print("  " + line)
    return 0


if __name__ == "__main__":
    sys.exit(main())
