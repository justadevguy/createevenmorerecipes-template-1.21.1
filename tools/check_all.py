#!/usr/bin/env python3
"""Runs every check_*.py safety script and prints one summary. Standard library only.

Usage (repo root):
    python3 tools/check_all.py [--fast] [--with-log] [--with-boot] [--only <substr>] [--changed] [--no-warn] [--checks a,b] [--serial] [--list]
                               [--accept-warnings]

Default: every static check plus check_generated (reruns all generators in a throwaway copy; about 30-60 s in all).
    --fast       skip check_generated (about 10 s; what CI runs)
    --with-log   also run check_log on run/logs/latest.log (after a runClient / runServer)
    --with-boot  also run check_boot: boots a headless server and runs the game tests (~30 s, needs no EULA)
    --checks     only these checks, comma separated (names without the check_ prefix, e.g. recipes,gates)
    --only s     show only findings containing the substring       --changed  only findings in files `git status` lists
    --no-warn    hide warnings                                       --allow-report  also list findings hidden by tools/check_allow.json
    --accept-warnings   (full run only) rewrite tools/check_warnings.json, the accepted long-standing warnings
    --serial     run the checks one after another (default: side by side in forked processes sharing one cache)
    --list       list the checks and exit
A full run saves its times to build/check_times.json (read by tools/check_times.py).
A warning that is not in tools/check_warnings.json is new and fails the run as `warnings`, also with --no-warn and --fast: fix it, or
if it is right as it is put it in tools/check_allow.json (deliberate) or accept it. Not with --changed or --only.
Exit code 1 when any check reports an error. Each check also runs alone: python3 tools/check_<name>.py (same options).
"""

import contextlib
import importlib
import io
import json
import multiprocessing
import os
import sys
import time

from _check_common import Ctx

# Each name is tools/check_<name>.py with run(ctx).
CHECKS = [
    "assets", "gated_tags", "json", "recipes", "recipe_conflicts", "limits", "registry", "bus", "mixins", "tags", "lang", "gates",
    "progression", "numbers", "balance", "yield", "jei", "jei_text", "advancements", "ponder", "loot", "unused", "perf", "version", "guide",
    "textures", "occlusion", "cutout", "tabs", "assembly_routes", "filter_items", "supercompressed", "actors", "food", "food2", "frontier2",
    "templates", "food_art", "generated", "log", "boot",
]
SLOW = {"generated", "boot"}
OPT_IN = {"log", "boot"}


# Slowest first, so the pool is never left waiting on one long check at the end.
LONGEST_FIRST = ["generated", "boot", "bus", "jei", "progression", "gates", "advancements", "version", "textures", "unused", "food",
                 "numbers", "perf", "registry", "recipes", "mixins"]
_CTX = None  # the parent's Ctx, inherited by forked workers (so the preloaded files are shared, not re-read)


def _preload(ctx):
    """Load what most checks read, once, before forking: the JSON tree, lang, recipes and the Java sources."""
    for path in ctx.json_files():
        ctx.load(path)
    ctx.lang()
    ctx.recipes()
    ctx.java_files()


def _run_module(name, ctx):
    module = importlib.import_module("check_" + name)
    try:
        if name == "registry":
            module.run(ctx, deep=True)
        else:
            module.run(ctx)
    except Exception as e:  # a crashing check is itself a failure, not a pass
        ctx.error(module.PREFIXES[0].rstrip("-"), "check_%s crashed: %s: %s" % (name, type(e).__name__, e))


def _cpu():
    """CPU seconds of this process and its finished children (javap, generators)."""
    return sum(os.times()[:4])


def _run_check(name):
    """Run one check in a worker; returns (name, findings, stdout text, seconds, CPU seconds)."""
    ctx = _CTX
    started, cpu = time.time(), _cpu()
    before = len(ctx.findings)
    out = io.StringIO()
    with contextlib.redirect_stdout(out):
        _run_module(name, ctx)
    return name, ctx.findings[before:], out.getvalue(), time.time() - started, _cpu() - cpu


def _run_parallel(todo, ctx, show_warnings, show_allowed):
    """Run the checks in forked workers; returns (rows, ran_prefixes, {check: CPU seconds}) with the output printed in CHECKS order."""
    global _CTX
    _preload(ctx)
    preload_findings = list(ctx.findings)  # JSON parse errors found while loading: reported under the json check
    ctx.findings.clear()
    _CTX = ctx
    order = sorted(todo, key=lambda n: LONGEST_FIRST.index(n) if n in LONGEST_FIRST else len(LONGEST_FIRST))
    results = {}
    with multiprocessing.get_context("fork").Pool(min(len(todo), os.cpu_count() or 4)) as pool:
        for res in pool.map(_run_check, order, chunksize=1):
            results[res[0]] = res
    rows, ran_prefixes = [], []
    for i, name in enumerate(todo):
        _, findings, text, secs, _ = results[name]
        if i == (todo.index("json") if "json" in todo else 0):
            findings = preload_findings + findings
        ran_prefixes += list(importlib.import_module("check_" + name).PREFIXES)
        print(text, end="")
        ctx.findings.extend(findings)
        errs, warns = _emit(findings, ctx, show_warnings, show_allowed)
        rows.append((name, "FAIL" if errs else "ok", "%d error(s), %d warning(s)" % (errs, warns), secs))
    return rows, ran_prefixes, {name: results[name][4] for name in todo}


def _save_times(rows, cpu, wall, cold):
    """Keep the times of a full run in build/check_times.json for tools/check_times.py; never fails the check run."""
    import check_times
    try:
        check_times.LAST.parent.mkdir(parents=True, exist_ok=True)
        check_times.LAST.write_text(json.dumps({
            "wall": round(wall, 1), "cold": cold, "failed": [r[0] for r in rows if r[1] == "FAIL"],
            "checks": {name: {"wall": round(secs, 2), "cpu": round(cpu[name], 2)} for name, _, _, secs in rows if name in cpu}}))
    except OSError as e:
        print("note: could not save the check times: %s" % e)


def main(argv):
    run_started = time.time()
    if "--list" in argv:
        for name in CHECKS:
            tag = " (slow)" if name in SLOW else " (opt-in: --with-%s)" % name if name in OPT_IN else ""
            print("%-16s%s" % (name, tag))
        return 0
    only = argv[argv.index("--only") + 1] if "--only" in argv else None
    selected = argv[argv.index("--checks") + 1].split(",") if "--checks" in argv else None
    ctx = Ctx(only=only, changed="--changed" in argv)
    show_warnings = "--no-warn" not in argv
    rows, ran_prefixes, cpu = [], [], None
    todo = []
    for name in CHECKS:
        if selected is not None:
            if name not in selected:
                continue
        elif name in OPT_IN and "--with-%s" % name not in argv:
            continue
        elif name in SLOW and "--fast" in argv and "--with-%s" % name not in argv:
            continue
        todo.append(name)
    if len(todo) > 1 and "--serial" not in argv and hasattr(os, "fork"):
        import check_times
        caches = check_times.cache_state()
        rows, ran_prefixes, cpu = _run_parallel(todo, ctx, show_warnings, "--allow-report" in argv)
        todo = []
    for name in todo:
        started = time.time()
        before = len(ctx.findings)
        ran_prefixes += list(importlib.import_module("check_" + name).PREFIXES)
        _run_module(name, ctx)
        mine = ctx.findings[before:]
        errs, warns = _emit(mine, ctx, show_warnings, "--allow-report" in argv)
        rows.append((name, "FAIL" if errs else "ok", "%d error(s), %d warning(s)" % (errs, warns), time.time() - started))

    # Allowlist hygiene: an entry that matched nothing is stale.
    if selected is None and only is None and "--changed" not in argv:
        for check_id, patterns in ctx.allow_patterns().items():
            if check_id.startswith("_") or not any(check_id.startswith(p) or check_id == p for p in ran_prefixes):
                continue
            for pat in patterns:
                if (check_id, pat) not in ctx.allow_hits:
                    print("WARNING [allowlist] tools/check_allow.json: %s entry %r matches no finding any more (remove it)" % (check_id, pat))

    # Warning ratchet: a warning nobody accepted fails the run, so it cannot drown in the long-standing ones.
    if only is None and "--changed" not in argv:
        import _warning_baseline
        found = [f for f in ctx.findings if not ctx.allowed(f)]
        crashed = any(" crashed: " in f.msg for f in found if f.level == "ERROR")
        if "--accept-warnings" in argv:
            if selected is not None or "--fast" in argv or crashed:
                print("--accept-warnings needs a full run without a crashed check: nothing written")
                return 2
            print("accepted %d warning(s) in tools/check_warnings.json" % _warning_baseline.accept(found))
        new = _warning_baseline.compare(found)
        for f in new:
            print("NEW WARNING %s" % f.text())
        rows.append(("warnings", "FAIL" if new else "ok", "%d new warning(s)" % len(new), 0.0))
        gone = _warning_baseline.stale(found, ran_prefixes)
        if gone and not crashed:
            print("note: %d accepted warning(s) are gone; `check_all.py --accept-warnings` tightens the list" % gone)

    print()
    width = max(len(r[0]) for r in rows) if rows else 8
    for name, status, summary, secs in rows:
        print("%-*s  %-4s  %5.1fs  %s" % (width, name, status, secs, summary))
    failed = [r[0] for r in rows if r[1] == "FAIL"]
    print("\n%s" % ("FAILED: " + ", ".join(failed) if failed else "all %d check(s) passed" % len(rows)))
    # A FULL run is every check with no narrowing option; only a full pass leaves the stamp tools/finish_merge.sh demands.
    full = not any(a in argv for a in ("--fast", "--changed", "--checks", "--only"))
    if full:
        if cpu is not None:
            _save_times(rows, cpu, time.time() - run_started, check_times.was_cold(caches))
        import tree_stamp
        tree_stamp.clear() if failed else tree_stamp.write()
    # The very last line, so a `| tail` can never hide the verdict.
    print("CHECK_ALL: %s" % ("FAIL (%s)" % ", ".join(failed) if failed else "PASS (%s)" % ("full, stamped" if full else "partial, NOT enough to merge")))
    return 1 if failed else 0


def _emit(findings, whole, show_warnings, show_allowed):
    """Print one check's findings (honouring --only / --changed / allowlist) and return (errors, warnings)."""
    changed = whole.changed_files() if whole.changed_only else None
    errors = warnings = 0
    for f in findings:
        if whole.allowed(f) and not show_allowed:
            continue
        if f.level == "WARNING" and not show_warnings:
            continue
        if whole.only and whole.only not in f.text():
            continue
        if changed is not None and f.file and f.file not in changed:
            continue
        print("%-7s %s" % (f.level, f.text()))
        if f.level == "ERROR":
            errors += 1
        else:
            warnings += 1
    return errors, warnings


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
