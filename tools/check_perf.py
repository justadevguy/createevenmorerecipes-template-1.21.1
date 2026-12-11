#!/usr/bin/env python3
"""Static performance lint on Java tick/randomTick methods under src/main/java.

Targets hot paths (`tick`, `serverTick`, `clientTick`, `aiStep`, `randomTick`; skips `lazyTick`,
`ponder/`, `gametest/`, and `compat/jei/`). Checks for expensive operations running unthrottled on
every tick (no modulo/cooldown/timer/lazyTick guard) or allocating collections/streams in tick.

Suppress an intentional case by putting `// perf-ok` on the method header line or the flagged line.

Warnings:
  perf-tick-scan    unthrottled entity/AABB/recipe-manager scan (`getEntities`, `betweenClosed`,
                    `getRecipeManager`) inside a tick method without a cooldown/interval guard
  perf-tick-alloc   collection/stream allocation (`new ArrayList/HashMap/HashSet`, `.stream()`)
                    inside a hot tick method without a throttle guard
  perf-tick-lookup  `getCapability` or `BuiltInRegistries...get` inside a hot tick method without
                    an interval/cooldown guard

Usage (repo root, standard library only):
    python3 tools/check_perf.py [--only s] [--changed] [--no-warn]
"""

import re
import sys

from _check_common import cli

NAME = "check_perf"
PREFIXES = ("perf-",)

METHOD_RE = re.compile(
    r"(?:public|protected|private)?\s*(?:static\s+)?void\s+(tick|serverTick|clientTick|aiStep|randomTick)\s*\([^)]*\)\s*(?:throws\s+[\w., ]+)?\{"
)

THROTTLE_HINT = re.compile(
    r"(?:%\s*\d+|cooldown|timer|tickCount|gameTime|interval|delay|elapsed|ticksSince|remaining|lazyTick|nextCheck|scanTick)",
    re.I,
)

SCAN_PAT = re.compile(r"\b(?:getEntities(?:OfClass)?|BlockPos\.betweenClosed|getRecipeManager)\s*\(")
ALLOC_PAT = re.compile(r"\bnew\s+(?:ArrayList|HashMap|HashSet|LinkedList)\s*[<(]|\.stream\s*\(")
LOOKUP_PAT = re.compile(r"\b(?:getCapability|BuiltInRegistries\.\w+\.get)\s*\(")


def extract_brace_block(text, open_brace_idx):
    """Return (body_text, end_idx) from '{' at open_brace_idx, skipping strings/comments."""
    depth = 0
    i = open_brace_idx
    n = len(text)
    in_str = None
    in_line_cmt = False
    in_blk_cmt = False
    while i < n:
        ch = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if in_line_cmt:
            if ch == "\n":
                in_line_cmt = False
        elif in_blk_cmt:
            if ch == "*" and nxt == "/":
                in_blk_cmt = False
                i += 1
        elif in_str:
            if ch == "\\":
                i += 1
            elif ch == in_str:
                in_str = None
        else:
            if ch == "/" and nxt == "/":
                in_line_cmt = True
                i += 1
            elif ch == "/" and nxt == "*":
                in_blk_cmt = True
                i += 1
            elif ch in ('"', "'"):
                in_str = ch
            elif ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0:
                    return text[open_brace_idx:i + 1], i + 1
        i += 1
    return text[open_brace_idx:], n


def strip_comments_keep_lines(text):
    out = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    return re.sub(r"//[^\n]*", "", out)


def run(ctx):
    findings_by_kind = {"perf-tick-scan": [], "perf-tick-alloc": [], "perf-tick-lookup": []}

    for path, text in sorted(ctx.java_files().items()):
        if any(skip in path for skip in ("/ponder/", "/gametest/", "/compat/jei/")):
            continue
        lines = text.splitlines()
        for m in METHOD_RE.finditer(text):
            mname = m.group(1)
            sig_line = text[:m.start()].count("\n") + 1
            if sig_line - 1 < len(lines) and "perf-ok" in lines[sig_line - 1]:
                continue
            body, _ = extract_brace_block(text, m.end() - 1)
            if "perf-ok" in body.splitlines()[0]:
                continue
            clean_body = strip_comments_keep_lines(body)
            has_throttle = bool(THROTTLE_HINT.search(clean_body))
            if has_throttle:
                continue  # throttled/guarded methods are fine

            body_lines = body.splitlines()
            clean_lines = clean_body.splitlines()
            for offset, (raw_ln, ln) in enumerate(zip(body_lines, clean_lines)):
                if "perf-ok" in raw_ln:
                    continue
                lineno = sig_line + offset
                if SCAN_PAT.search(ln):
                    findings_by_kind["perf-tick-scan"].append((path, lineno, mname, ln.strip()[:90]))
                    break
                if ALLOC_PAT.search(ln):
                    findings_by_kind["perf-tick-alloc"].append((path, lineno, mname, ln.strip()[:90]))
                    break
                if LOOKUP_PAT.search(ln):
                    findings_by_kind["perf-tick-lookup"].append((path, lineno, mname, ln.strip()[:90]))
                    break

    for kind, items in findings_by_kind.items():
        if len(items) > 20:
            for path, lineno, mname, snippet in items[:15]:
                ctx.warn(kind, "%s:%d (%s): %s" % (path.rsplit("/", 1)[-1], lineno, mname, snippet), file=path)
            ctx.warn(kind, "%d more %s occurrence(s) (run --only %s or check methods)" % (len(items) - 15, kind, kind), key=kind + "-more")
        else:
            for path, lineno, mname, snippet in items:
                ctx.warn(kind, "%s:%d (%s): %s" % (path.rsplit("/", 1)[-1], lineno, mname, snippet), file=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
