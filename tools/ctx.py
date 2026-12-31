#!/usr/bin/env python3
"""One-call orientation for a task: runs the lookup tools you would otherwise call one after another (stdlib only).

Usage (repo root):
    python3 tools/ctx.py TERM [TERM ...] [options]

TERM is a registry name (`acid_etcher`), an id, a class name (`FrameControllerBlockEntity`), a lang key or a plain word
(`thermal`). For all terms together it prints, each under its own `== heading ==` and clipped:
  guides   tools/guide_find.py  (which guide sections mention the terms)
  reg      tools/reg_find.py -s (java / assets / data / lang use of each registry name; terms nothing registers are skipped)
  gen      tools/which_gen.py   (is the file generated, and by which script)
  lang     tools/lang_find.py   (count of matching lang keys, first few keys; never the 3.8 MB file)
  java     tools/java_outline.py (only for terms that look like a class name, or with --class)

    --head GUIDE      also print the head (title, TL;DR, Contents) of that guide, e.g. --head thermal (repeatable)
    --section GUIDE=TITLE[,TITLE...]  also print those sections, e.g. --section fan="Bulk Fluxing,Extension Nozzle" (repeatable)
    --class NAME      also outline this Java class (repeatable; -g REGEX filter via --grep)
    --grep REGEX      member filter for the java outlines
    --only a,b,...    run only these parts (guides,reg,gen,lang,java)
    -m N              lines kept per part (default 25)

Each part is one subprocess of an existing tool, so the numbers match what that tool prints. Then Read only the ranges
it points to. Exit 0 always (a part with no hit just says so).
"""
import re
import subprocess
import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parent
PY = sys.executable
CLASS_RX = re.compile(r"^[A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*$")  # CamelCase, not a snake_case registry name


def run(*args):
    r = subprocess.run([PY, *map(str, args)], cwd=ROOT, capture_output=True, text=True, errors="replace")
    return (r.stdout + r.stderr).rstrip("\n")


def clip(text, n):
    lines = text.split("\n") if text else []
    if len(lines) > n:
        return "\n".join(lines[:n] + ["[... %d more lines; run the tool directly for all]" % (len(lines) - n)])
    return "\n".join(lines)


def section(title, text, n):
    print("== %s ==" % title)
    print(clip(text, n) if text.strip() else "(nothing)")
    print()


def pop_all(argv, flag):
    vals = []
    while flag in argv:
        i = argv.index(flag)
        vals.append(argv[i + 1])
        argv = argv[:i] + argv[i + 2:]
    return argv, vals


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    argv, heads = pop_all(argv, "--head")
    argv, sections = pop_all(argv, "--section")
    argv, classes = pop_all(argv, "--class")
    argv, grep = pop_all(argv, "--grep")
    argv, only = pop_all(argv, "--only")
    argv, mx = pop_all(argv, "-m")
    n = int(mx[-1]) if mx else 25
    parts = set(only[-1].split(",")) if only else {"guides", "reg", "gen", "lang", "java"}
    terms = [a for a in argv if not a.startswith("-")]
    if not terms:
        print(__doc__)
        return 2

    if "guides" in parts:
        section("guides: " + " ".join(terms), run("tools/guide_find.py", *terms, "-m", 12), n)
    if "reg" in parts:
        outs = []
        for t in terms:
            if CLASS_RX.match(t):
                continue
            out = run("tools/reg_find.py", t, "-s", "-n", 2)
            if out.strip() and "not found" not in out.lower() and "nothing" not in out.lower()[:40]:
                outs.append(out)
        section("reg", "\n".join(outs), n * 2)
    if "gen" in parts:
        section("gen", run("tools/which_gen.py", *terms, "-m", 3, "-w", 160), n)
    if "lang" in parts:
        out = run("tools/lang_find.py", *terms, "-k", "-m", 8)
        section("lang keys", out, 12)
    if "java" in parts:
        names = list(classes) + [t for t in terms if CLASS_RX.match(t)]
        if names:
            extra = ["-g", grep[-1]] if grep else []
            section("java: " + " ".join(names), run("tools/java_outline.py", *names, *extra, "-m", 200), n * 4)
    for h in heads:
        section("head: " + h, run("tools/guide_section.py", h), 60)
    for s in sections:
        guide, _, titles = s.partition("=")
        section("section: " + s, run("tools/guide_section.py", guide, *[t for t in titles.split(",") if t]), 400)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
