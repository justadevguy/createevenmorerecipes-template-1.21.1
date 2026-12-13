#!/usr/bin/env python3
"""Runs every check_*.py safety script and prints one summary. Standard library only.

Usage (repo root):
    python3 tools/check_all.py [--fast] [--with-log] [--with-boot] [--only <substr>] [--changed] [--no-warn] [--checks a,b] [--serial] [--list]

Default: every static check plus check_generated (reruns all generators in a throwaway copy; ~40 s in all).
    --fast       skip check_generated (about 7 s; what CI runs)
    --with-log   also run check_log on run/logs/latest.log (after a runClient / runServer)
    --with-boot  also run check_boot: boots a headless server and runs the game tests (~30 s, needs no EULA)
    --checks     only these checks, comma separated (names without the check_ prefix, e.g. recipes,gates)
    --only s     show only findings containing the substring       --changed  only findings in files `git status` lists
    --no-warn    hide warnings                                       --allow-report  also list findings hidden by tools/check_allow.json
    --serial     run the checks one after another (default: side by side in forked processes sharing one cache)
    --list       list the checks and exit
Exit code 1 when any check reports an error. Each check also runs alone: python3 tools/check_<name>.py (same options).

check_assets.py and check_gated_tags.py are the older standalone scripts; they run as subprocesses.
"""

import contextlib
import importlib
import io
import multiprocessing
import os
import subprocess
import sys
import time

from _check_common import ROOT, TOOLS, Ctx

# (name, kind): "module" = tools/check_<name>.py with run(ctx); "script" = a standalone older script.
CHECKS = [
    ("assets", "script"), ("gated_tags", "script"), ("json", "module"), ("recipes", "module"), ("limits", "module"),
    ("registry", "module"), ("bus", "module"), ("mixins", "module"),
    ("tags", "module"), ("lang", "module"), ("gates", "module"), ("progression", "module"),
    ("numbers", "module"), ("balance", "module"), ("jei", "module"), ("jei_text", "module"), ("advancements", "module"),
    ("ponder", "module"), ("loot", "module"), ("unused", "module"), ("perf", "module"), ("version", "module"),
    ("guide", "module"), ("textures", "module"), ("occlusion", "module"), ("tabs", "module"),
    ("generated", "module"), ("log", "module"), ("boot", "module"),
]
SCRIPT_FILES = {"assets": "check_assets.py", "gated_tags": "check_gated_tags.py"}
SLOW = {"generated", "boot"}
OPT_IN = {"log", "boot"}


# Slowest first, so the pool is never left waiting on one long check at the end.
LONGEST_FIRST = ["generated", "boot", "bus", "assets", "unused", "registry", "gated_tags", "jei", "advancements", "textures",
                 "recipes", "json", "perf", "numbers", "progression"]
_CTX = None  # the parent's Ctx, inherited by forked workers (so the preloaded files are shared, not re-read)


def _preload(ctx):
    """Load what most checks read, once, before forking: the JSON tree, lang, recipes and the Java sources."""
    for path in ctx.json_files():
        ctx.load(path)
    ctx.lang()
    ctx.recipes()
    ctx.java_files()


def _run_check(name, kind, only, show_warnings):
    """Run one check; returns (name, kind, findings, stdout text, seconds, script returncode)."""
    ctx = _CTX
    started = time.time()
    before = len(ctx.findings)
    out = io.StringIO()
    rc = 0
    with contextlib.redirect_stdout(out):
        if kind == "script":
            proc = subprocess.run([sys.executable, str(TOOLS / SCRIPT_FILES[name])] + (["--only", only] if only else []),
                                  cwd=ROOT, capture_output=True, text=True)
            rc = proc.returncode
            print(proc.stdout, end="")
        else:
            module = importlib.import_module("check_" + name)
            try:
                if name == "registry":
                    module.run(ctx, deep=True)
                else:
                    module.run(ctx)
            except Exception as e:  # a crashing check is itself a failure, not a pass
                ctx.error(module.PREFIXES[0].rstrip("-"), "check_%s crashed: %s: %s" % (name, type(e).__name__, e))
    return name, kind, ctx.findings[before:], out.getvalue(), time.time() - started, rc


def _script_rows(name, text, rc, secs, show_warnings):
    lines = [l for l in text.splitlines() if l.strip()]
    for l in lines[:-1]:
        level = "ERROR" if l.startswith("ERROR") else "WARNING" if l.startswith("WARNING") else None
        if level and not (level == "WARNING" and not show_warnings):
            print("%-7s [%s] %s" % (level, name, l.split(None, 1)[1] if " " in l else l))
    return (name, "FAIL" if rc != 0 else "ok", lines[-1] if lines else "(no output)", secs)


def _run_parallel(todo, ctx, only, show_warnings, show_allowed):
    """Run the checks in forked workers; returns (rows, ran_prefixes) with the output printed in CHECKS order."""
    global _CTX
    started = time.time()
    _preload(ctx)
    preload_findings = list(ctx.findings)  # JSON parse errors found while loading: reported under the json check
    ctx.findings.clear()
    _CTX = ctx
    names = [n for n, _ in todo]
    order = sorted(todo, key=lambda nk: LONGEST_FIRST.index(nk[0]) if nk[0] in LONGEST_FIRST else len(LONGEST_FIRST))
    results = {}
    with multiprocessing.get_context("fork").Pool(min(len(todo), os.cpu_count() or 4)) as pool:
        for res in pool.starmap(_run_check, [(n, k, only, show_warnings) for n, k in order], chunksize=1):
            results[res[0]] = res
    rows, ran_prefixes = [], []
    for i, (name, kind) in enumerate(todo):
        _, _, findings, text, secs, rc = results[name]
        if i == (names.index("json") if "json" in names else 0):
            findings = preload_findings + findings
        if kind == "script":
            rows.append(_script_rows(name, text, rc, secs, show_warnings))
            continue
        ran_prefixes += list(importlib.import_module("check_" + name).PREFIXES)
        print(text, end="")
        ctx.findings.extend(findings)
        errs, warns = _emit(findings, ctx, show_warnings, show_allowed)
        rows.append((name, "FAIL" if errs else "ok", "%d error(s), %d warning(s)" % (errs, warns), secs))
    return rows, ran_prefixes


def main(argv):
    if "--list" in argv:
        for name, kind in CHECKS:
            tag = " (slow)" if name in SLOW else " (opt-in: --with-%s)" % name if name in OPT_IN else ""
            print("%-12s %s%s" % (name, kind, tag))
        return 0
    only = argv[argv.index("--only") + 1] if "--only" in argv else None
    selected = argv[argv.index("--checks") + 1].split(",") if "--checks" in argv else None
    ctx = Ctx(only=only, changed="--changed" in argv)
    show_warnings = "--no-warn" not in argv
    rows, ran_prefixes = [], []
    todo = []
    for name, kind in CHECKS:
        if selected is not None:
            if name not in selected:
                continue
        elif name in OPT_IN and "--with-%s" % name not in argv:
            continue
        elif name in SLOW and "--fast" in argv and "--with-%s" % name not in argv:
            continue
        todo.append((name, kind))
    if len(todo) > 1 and "--serial" not in argv and hasattr(os, "fork"):
        rows, ran_prefixes = _run_parallel(todo, ctx, only, show_warnings, "--allow-report" in argv)
        todo = []
    for name, kind in todo:
        started = time.time()
        before = len(ctx.findings)
        if kind == "script":
            proc = subprocess.run([sys.executable, str(TOOLS / SCRIPT_FILES[name])] + (["--only", only] if only else []),
                                  cwd=ROOT, capture_output=True, text=True)
            rows.append(_script_rows(name, proc.stdout, proc.returncode, time.time() - started, show_warnings))
            continue
        module = importlib.import_module("check_" + name)
        ran_prefixes += list(module.PREFIXES)
        try:
            if name == "registry":
                module.run(ctx, deep=True)
            else:
                module.run(ctx)
        except Exception as e:  # a crashing check is itself a failure, not a pass
            ctx.error(module.PREFIXES[0].rstrip("-"), "check_%s crashed: %s: %s" % (name, type(e).__name__, e))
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

    print()
    width = max(len(r[0]) for r in rows) if rows else 8
    for name, status, summary, secs in rows:
        print("%-*s  %-4s  %5.1fs  %s" % (width, name, status, secs, summary))
    failed = [r[0] for r in rows if r[1] == "FAIL"]
    print("\n%s" % ("FAILED: " + ", ".join(failed) if failed else "all %d check(s) passed" % len(rows)))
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
