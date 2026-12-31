#!/usr/bin/env python3
"""Checks that CLAUDE.md and guide/ still describe the code: Contents blocks, file and class references.

Usage (repo root, standard library only):  python3 tools/check_guide.py [--only s] [--no-warn]

Errors:
  guide-toc     a guide's Contents block is stale (run `python3 tools/gen_guide_toc.py`)
  guide-ref     a backticked `tools/...py`, `guide/...md` or `src/main/...` path that does not exist (wildcards and
                `<placeholders>` are skipped); a `guide/systems/<file>` named in CLAUDE.md or guide/README.md that does not exist
Warnings:
  guide-class   a backticked `...Mixin` / `...Accessor` / `...Invoker` name, or a `holder `X``, with no matching Java
                class (renamed or deleted)
  guide-orphan  a guide/systems file that guide/README.md does not list
  guide-tldr    a guide/systems file over 40 KB (hub or single file) with no `<!-- tldr -->` block under its title
"""

import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

from _check_common import ROOT, TOOLS, cli, rel

NAME = "check_guide"
PREFIXES = ("guide-",)  # finding ids this check emits (stale-allowlist detection)
GUIDE = ROOT / "guide"
DOCS = [ROOT / "CLAUDE.md"] + sorted(p for p in GUIDE.rglob("*.md") if "plans" not in p.relative_to(GUIDE).parts)  # plans name files not built yet
# Notes written for another mod and screenshots: not ours to check.
SKIP_DOCS = {"guide/refrences.md", "guide/create_recipe_guide.md"}
TICKS = re.compile(r"`([^`\n]+)`")


def class_names(ctx):
    return {Path(p).stem for p in ctx.java_files()}


def run(ctx):
    # Contents blocks: regenerate into a copy and compare.
    tmp = Path(tempfile.mkdtemp(prefix="cemr_guide_"))
    try:
        shutil.copytree(GUIDE / "systems", tmp / "systems")
        copies = sorted((tmp / "systems").rglob("*.md"))
        proc = subprocess.run([sys.executable, str(TOOLS / "gen_guide_toc.py")] + [str(c) for c in copies], capture_output=True, text=True)
        if proc.returncode != 0:
            ctx.error("guide-toc", "gen_guide_toc.py failed: %s" % (proc.stderr.strip().splitlines() or [""])[-1])
        for c in copies:
            orig = GUIDE / "systems" / c.relative_to(tmp / "systems")
            if c.read_bytes() != orig.read_bytes():
                ctx.error("guide-toc", "Contents/Parts block is stale (python3 tools/gen_guide_toc.py)", file=orig)
    finally:
        shutil.rmtree(tmp, ignore_errors=True)

    classes = class_names(ctx)
    claude = (ROOT / "CLAUDE.md").read_text(encoding="utf-8") + "\n" + (GUIDE / "README.md").read_text(encoding="utf-8")  # the index lives in guide/README.md
    listed = set(re.findall(r"guide/systems/([\w.\-]+\.md)", claude)) | set(re.findall(r"`([\w\-]+\.md)`", claude))
    on_disk = {p.name for p in (GUIDE / "systems").glob("*.md")}
    for name in sorted(listed - on_disk):
        if re.fullmatch(r"[a-z\-]+\.md", name) and name not in {p.name for p in GUIDE.glob("*.md")}:
            ctx.error("guide-ref", "CLAUDE.md or guide/README.md names guide/systems/%s, which does not exist" % name, file=ROOT / "CLAUDE.md")
    for name in sorted(on_disk - listed):
        ctx.warn("guide-orphan", "guide/systems/%s is not listed in guide/README.md" % name, file=GUIDE / "systems" / name)

    for g in sorted((GUIDE / "systems").glob("*.md")):
        if g.stat().st_size > 40_000 and "<!-- tldr -->" not in g.read_text(encoding="utf-8")[:6000]:
            ctx.warn("guide-tldr", "%s is over 40 KB and has no TL;DR block under its title" % g.name, file=g)

    for doc in DOCS:
        if rel(doc) in SKIP_DOCS:
            continue
        text = doc.read_text(encoding="utf-8", errors="replace")
        for tick in TICKS.findall(text):
            token = tick.strip()
            if re.search(r"[*<>{}|$]|\.\.\.", token) or " " in token:
                continue
            if re.fullmatch(r"(?:tools|guide)/[\w/.\-]+\.(?:py|md|json)", token) or re.fullmatch(r"src/main/[\w/.\-]+", token):
                if not (ROOT / token).exists():
                    ctx.error("guide-ref", "`%s` does not exist" % token, file=doc)
            elif re.fullmatch(r"[A-Z]\w*(?:Mixin|Accessor|Invoker)", token) and token not in classes:
                ctx.warn("guide-class", "`%s` is not a Java class (renamed or deleted?)" % token, file=doc)
        for m in re.finditer(r"holder `([A-Z]\w+)`", text):
            if m.group(1) not in classes:
                ctx.warn("guide-class", "holder `%s` is not a Java class" % m.group(1), file=doc)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
