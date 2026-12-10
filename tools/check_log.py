#!/usr/bin/env python3
"""Greps a dev-run log (./gradlew runClient / runServer) for the problems guide/testing.md lists.

Usage (repo root, standard library only):
    python3 tools/check_log.py [--log run/logs/latest.log] [--sable] [--only s] [--no-warn]

Reads run/logs/latest.log (and run/logs/debug.log next to it, for the mixin lines) by default. Messages are grouped
(numbers, coordinates and timestamps stripped) and counted.

Errors:
  log-error      an `/ERROR]` line, an InvalidInjection / MixinApplyError / "Mixin apply failed", a "Missing textures in
                 model", an "Unable to", a "Failed to load / parse", a "Parsing error loading recipe" / "Couldn't parse",
                 an "Unbound values in registry".
  log-mixin      no `createevenmorerecipes.mixins.json` mixin was applied at all (the config never loaded)
Warnings:
  log-stale      the log is older than the newest file under src/ (a run of an older build)
  log-sable      --sable given but Sable is not among the loaded mods (run with -Pwith_sable=true)
  log-mixin      fewer of this mod's mixins applied than are listed (lazily loaded targets that the run never reached)

Known expected lines (the TaCZ `minecraft:placeable` tag error) are filtered; add more under "log" in
tools/check_allow.json (glob on the normalised message).
"""

import re
import sys
from pathlib import Path

from _check_common import ROOT, RES, cli, rel

NAME = "check_log"
PREFIXES = ("log-",)  # finding ids this check emits (stale-allowlist detection)
BAD = re.compile(r"/ERROR\]|InvalidInjection|MixinApplyError|Mixin apply failed|Missing textures in model|Unable to|"
                 r"Failed to (?:load|parse)|Parsing error loading recipe|Couldn't parse|Unbound values in registry")
EXPECTED = re.compile(r"minecraft:placeable|smoketest/\]|LogTestReporter")  # TaCZ's tag error, harmless; game test failures (check_boot reports them)


def normalise(line):
    line = re.sub(r"^\[[^\]]*\]\s*", "", line)  # timestamp
    line = re.sub(r"\[[^\]]*/(?:ERROR|WARN|INFO|DEBUG)\]\s*", "", line)
    line = re.sub(r"-?\d+(\.\d+)?", "#", line)
    return line.strip()[:240]


def run(ctx):
    argv = sys.argv[1:]
    latest = Path(argv[argv.index("--log") + 1]) if "--log" in argv else ROOT / "run/logs/latest.log"
    if not latest.is_absolute():
        latest = ROOT / latest
    if not latest.exists():
        ctx.error("log-error", "no log at %s (run ./gradlew runClient first)" % rel(latest))
        return
    lines = latest.read_text(encoding="utf-8", errors="replace").splitlines()
    groups = {}
    for line in lines:
        if BAD.search(line) and not EXPECTED.search(line):
            key = normalise(line)
            groups.setdefault(key, [0, line])[0] += 1
    for key, (count, example) in sorted(groups.items(), key=lambda kv: -kv[1][0]):
        ctx.error("log-error", "x%d  %s" % (count, example.strip()[:260]), file=latest, key=key)

    debug = latest.with_name("debug.log")
    source = debug if debug.exists() else latest
    text = source.read_text(encoding="utf-8", errors="replace")
    applied = set(re.findall(r"Mixing ([\w.$]+) from createevenmorerecipes\.mixins\.json", text))
    cfg = ctx.load(RES / "createevenmorerecipes.mixins.json") or {}
    listed = len(cfg.get("mixins", [])) + len(cfg.get("client", []))
    if not applied:
        ctx.error("log-mixin", "no mixin of createevenmorerecipes.mixins.json was applied in %s (config not loaded, or the log "
                  "is from a run without DEBUG logging)" % rel(source), file=source)
    elif len(applied) < listed:
        ctx.warn("log-mixin", "%d of %d listed mixins applied (the rest target classes this run never loaded; a mixin that "
                 "should have loaded would show as InvalidInjection above)" % (len(applied), listed), file=source)

    newest = max((p.stat().st_mtime for sub in ("src",) for p in (ROOT / sub).rglob("*")
                  if p.is_file() and "__pycache__" not in p.parts), default=0)
    if newest > latest.stat().st_mtime:
        ctx.warn("log-stale", "the log is older than the newest file under src/ (run again before trusting it)", file=latest)
    if "--sable" in argv and not re.search(r"\(sable\)", text):
        ctx.warn("log-sable", "Sable is not among the loaded mods (run -Pwith_sable=true)", file=latest)
    print("%d log line(s) read, %d distinct problem(s), %d mixin(s) applied" % (len(lines), len(groups), len(applied)))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
