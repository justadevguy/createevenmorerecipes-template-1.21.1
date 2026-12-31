#!/usr/bin/env python3
"""Greps a dev-run log (./gradlew runClient / runServer) for the problems guide/testing.md lists.

Usage (repo root, standard library only):
    python3 tools/check_log.py [--log run/logs/latest.log] [--sable] [--only s] [--no-warn] [--grep REGEX [-m N] [-C N]]

Reads run/logs/latest.log (and run/logs/debug.log next to it, for the mixin lines) by default. Messages are grouped
(numbers, coordinates and timestamps stripped) and counted.

Errors:
  log-error      an `/ERROR]` line, an InvalidInjection / MixinApplyError / "Mixin apply failed", a "Missing textures in
                 model", an "Unable to", a "Failed to load / parse", a "Parsing error loading recipe" / "Couldn't parse",
                 an "Unbound values in registry", an "Exception loading blockstate definition".
  log-mixin      no `createevenmorerecipes.mixins.json` mixin was applied at all (the config never loaded)
Warnings:
  log-stale      the log is older than the newest file under src/ (a run of an older build)
  log-sable      --sable given but Sable is not among the loaded mods (run with -Pwith_sable=true)
  log-mixin      fewer of this mod's mixins applied than are listed (lazily loaded targets that the run never reached)

--grep REGEX prints the matching lines of the log (numbered, at most -m, default 30, each cut to 300 chars, -C N lines of
context, default 0) after the checks, so a test run's results need no separate `grep -n ... latest.log` or `sed -n` calls
(`check_boot.py --grep REGEX` does the same after its run).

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
                 r"Failed to (?:load|parse)|Parsing error loading recipe|Couldn't parse|Unbound values in registry|"
                 r"Exception loading blockstate definition|Could not decode GlobalLootModifier")
EXPECTED = re.compile(
    r"minecraft:placeable|smoketest/\]|LogTestReporter"  # TaCZ's tag error, harmless; game test failures (check_boot reports them)
    r"|Failed to load properties from file: server\.properties"  # the first server run in a new clone: it then writes the file
    # No route to Mojang's account servers or no sound card (a cloud VM): nothing of ours is involved.
    r"|Failed to request yggdrasil public key|Failed to read from https://(?:api\.minecraftservices|sessionserver\.mojang)\.com"
    r"|Error starting SoundSystem|Failed to open OpenAL device")


def normalise(line):
    line = re.sub(r"^\[[^\]]*\]\s*", "", line)  # timestamp
    line = re.sub(r"\[[^\]]*/(?:ERROR|WARN|INFO|DEBUG)\]\s*", "", line)
    # One finding per block, not one per variant or model part.
    line = re.sub(r"(Unable to load model: '[^'/]+/[^'/]+)/.*", r"\1/...'", line)
    line = re.sub(r"(Exception loading blockstate definition: '[^']+').*", r"\1", line)
    line = re.sub(r"-?\d+(\.\d+)?", "#", line)
    return line.strip()[:240]


def grep_log(argv=None):
    """--grep REGEX [-m N] [-C N]: print matching lines of the log (see the module docstring)."""
    argv = sys.argv[1:] if argv is None else argv
    if "--grep" not in argv:
        return
    def val(flag, default):
        return int(argv[argv.index(flag) + 1]) if flag in argv else default
    rx = re.compile(argv[argv.index("--grep") + 1], re.I)
    latest = Path(argv[argv.index("--log") + 1]) if "--log" in argv else ROOT / "run/logs/latest.log"
    if not latest.is_absolute():
        latest = ROOT / latest
    if not latest.exists():
        print("no log at %s" % rel(latest))
        return
    lines = latest.read_text(encoding="utf-8", errors="replace").splitlines()
    limit, ctx_n = val("-m", 30), val("-C", 0)
    hits = [i for i, l in enumerate(lines) if rx.search(l)]
    print("== log lines matching /%s/ in %s: %d ==" % (rx.pattern, rel(latest), len(hits)))
    last = -2
    for h in hits[:limit]:
        lo, hi = max(0, h - ctx_n), min(len(lines) - 1, h + ctx_n)
        if lo <= last + 1:
            lo = last + 1
        elif last >= 0:
            print("--")
        for i in range(lo, hi + 1):
            print("%d%s%s" % (i + 1, ":" if i == h else "-", lines[i][:300]))
        last = max(last, hi)
    if len(hits) > limit:
        print("[%d more: raise -m or narrow the regex]" % (len(hits) - limit))


def run(ctx, all_common=False):
    """all_common: the run loaded every class (everyCommonMixinApplies), so each common mixin must have been applied."""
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

    if applied and all_common:
        names = {a.rsplit(".mixin.", 1)[-1] for a in applied}
        for name in cfg.get("mixins", []):
            if name not in names:
                ctx.error("log-mixin", "common mixin %s was never applied, although the smoke tests loaded every target" % name,
                          file=source, key=name)

    newest = max((p.stat().st_mtime for sub in ("src",) for p in (ROOT / sub).rglob("*")
                  if p.is_file() and "__pycache__" not in p.parts), default=0)
    if newest > latest.stat().st_mtime:
        ctx.warn("log-stale", "the log is older than the newest file under src/ (run again before trusting it)", file=latest)
    if "--sable" in argv and not re.search(r"\(sable\)", text):
        ctx.warn("log-sable", "Sable is not among the loaded mods (run -Pwith_sable=true)", file=latest)
    print("%d log line(s) read, %d distinct problem(s), %d mixin(s) applied" % (len(lines), len(groups), len(applied)))


if __name__ == "__main__":
    code = cli(NAME, run)
    grep_log()
    sys.exit(code)
