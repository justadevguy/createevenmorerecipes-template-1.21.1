#!/usr/bin/env python3
"""Which script writes this file? (answers "is it generated, and by what" without reading guide/generated-files.md)

Usage (repo root, standard library only):
    python3 tools/which_gen.py PATH_OR_NAME [PATH_OR_NAME ...] [options]

PATH_OR_NAME is a repo path (src/main/resources/... or the part after it), a file name, a registry name
(`acid_etcher`, `createevenmorerecipes:acid_etcher`) or a lang key (`block.createevenmorerecipes.acid_etcher`).
It prints
  1. the scripts that wrote a file of that path or name in the last run of tools/check_generated.py (every full check_all.py run
     records them in build/generated_files.json); exact, but only as new as that run,
  2. the entries of guide/generated-files.md that list a matching path (with the line number and the script): notes and run order,
  3. when neither names the path, the tools/**/*.py scripts whose source mentions the name (generators first).
Exit 0 when something was found, 1 when nothing was (the file is most likely hand-written).

    -m N     show at most N entries / scripts per query (default 6)
    --refresh  run tools/check_generated.py first (about 30 s), for a new clone or after editing generators
    -w N     clip each guide entry to N characters around its match (default 260, 0 = no clipping)

Examples:
    python3 tools/which_gen.py src/main/resources/assets/createevenmorerecipes/blockstates/acid_etcher.json
    python3 tools/which_gen.py recipe/sifting/tuff_gravel_to_iron_nugget.json
    python3 tools/which_gen.py textures/block/basalt_gravel.png
    python3 tools/which_gen.py block.createevenmorerecipes.locked_vault.tooltip.summary

Steps 2 and 3 match text, so they can miss a file whose name a script builds from pieces (an f-string): the script search
then retries with shorter names (without a leading `compressed_` / `parallel_` / `routed_` or a trailing tier word).
Without step 1 a miss is not proof that a file is hand-written.
"""
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TOOLS = ROOT / "tools"
FILE_MAP = ROOT / "build" / "generated_files.json"
GEN_GUIDE = ROOT / "guide" / "generated-files.md"
RES_PREFIX = re.compile(r"^(?:\./)?(?:src/main/resources/)?(?:(?:assets|data)/[a-z0-9_.-]+/)?")
MOD = "createevenmorerecipes"
SPAN = re.compile(r"`([^`\n]+)`")


def normalize(q):
    """-> (path tail or None, stem). Handles repo paths, bare names, ids and lang keys."""
    q = q.strip().strip("\"'")
    if q.startswith("#"):
        q = q[1:]
    if re.match(r"^(?:block|item|fluid_type|entity|effect|tag|advancement|createevenmorerecipes)\.", q) and "/" not in q:
        # lang key: block.createevenmorerecipes.foo.tooltip.summary -> foo
        parts = q.split(".")
        if MOD in parts:
            parts = parts[parts.index(MOD) + 1:]
        else:
            parts = parts[1:]
        return None, parts[0] if parts else q
    if ":" in q and "/" not in q.split(":", 1)[0]:
        q = q.split(":", 1)[1]
    if "/" in q or re.search(r"\.(json|png|nbt|mcmeta|java|txt|lang)$", q):
        tail = RES_PREFIX.sub("", q)
        stem = Path(tail).name
        stem = re.sub(r"\.[A-Za-z0-9]+$", "", stem)
        return tail, stem
    return None, q


def brace_expand(s, limit=3000):
    m = re.search(r"\{([^{}]*)\}", s)
    if not m:
        return [s]
    out = []
    for alt in m.group(1).split(","):
        for rest in brace_expand(s[:m.start()] + alt + s[m.end():], limit):
            out.append(rest)
            if len(out) >= limit:
                return out
    return out


def span_regexes(span):
    """A backticked span of the guide -> list of regexes that match a path tail (braces expanded, <x> / * wildcards)."""
    if " " in span or span.startswith(("python3", "./gradlew", "tools/", "http")) or span.endswith(".py"):
        return []
    if len(span) < 5 or "/" not in span and "." not in span and "_" not in span:
        return []
    out = []
    for e in brace_expand(span):
        e = RES_PREFIX.sub("", e).rstrip("/")
        if len(e) < 5:
            continue
        rx = re.escape(e)
        rx = re.sub(r"\\<[^>]*?\\>", "[^/]+", rx)  # <type> placeholders (escaped by re.escape)
        rx = rx.replace(r"\*", "[^/]*")
        out.append(re.compile(rx))
    return out


def guide_entries():
    """(line number, text) of every `- ` bullet of guide/generated-files.md (continuation lines are joined)."""
    entries = []
    if not GEN_GUIDE.exists():
        return entries
    cur = None
    for i, line in enumerate(GEN_GUIDE.read_text(encoding="utf-8").split("\n"), 1):
        if line.startswith("- "):
            if cur:
                entries.append(cur)
            cur = [i, line[2:]]
        elif cur and line.startswith("  ") and line.strip():
            cur[1] += " " + line.strip()
        elif cur and not line.strip():
            entries.append(cur)
            cur = None
    if cur:
        entries.append(cur)
    return entries


def scripts_in(text):
    return re.findall(r"tools/[\w./-]+\.py", text)


def clip_around(text, needle_pos, width):
    if not width or len(text) <= width:
        return text
    a = max(0, needle_pos - width // 2)
    b = min(len(text), a + width)
    return ("..." if a else "") + text[a:b] + ("..." if b < len(text) else "")


def guide_matches(tail, stem, entries):
    """Score each bullet: 3 = a listed path pattern matches the full path, 2 = pattern matches the stem as a file name,
    1 = the stem appears as a whole word in the bullet's prose / paths."""
    word = re.compile(r"(?<![A-Za-z0-9_])" + re.escape(stem) + r"(?![A-Za-z0-9_])") if stem else None
    hits = []
    for ln, text in entries:
        score, pos = 0, 0
        for m in SPAN.finditer(text):
            for rx in span_regexes(m.group(1)):
                if tail and rx.search(tail):
                    # a directory-ish pattern matches by prefix, a file pattern by the whole tail
                    if score < 3:
                        score, pos = 3, m.start()
                elif stem and not tail and rx.search(stem):
                    if score < 2:
                        score, pos = 2, m.start()
                elif stem and rx.search("/" + stem):
                    if score < 2:
                        score, pos = 2, m.start()
        if score == 0 and word:
            m = word.search(text)
            if m:
                score, pos = 1, m.start()
        if score:
            hits.append((score, ln, text, pos))
    hits.sort(key=lambda h: (-h[0], h[1]))
    return hits


def name_variants(stem):
    """stem, then shorter forms a script may spell without a prefix / tier suffix."""
    seen, out = set(), []

    def add(v):
        if v and len(v) >= 6 and v not in seen:
            seen.add(v)
            out.append(v)

    add(stem)
    words = stem.split("_")
    for i in range(1, len(words) - 1):
        add("_".join(words[i:]))
    for i in range(len(words) - 1, 1, -1):
        add("_".join(words[:i]))
    return out


_SCRIPT_CACHE = None


def all_scripts():
    global _SCRIPT_CACHE
    if _SCRIPT_CACHE is None:
        _SCRIPT_CACHE = []
        for p in sorted(TOOLS.rglob("*.py")):
            if p.name.startswith("check_") or p.name in ("which_gen.py", "reg_find.py", "lang_find.py", "lang_add.py", "guide_find.py", "java_outline.py"):
                continue
            try:
                _SCRIPT_CACHE.append((p, p.read_text(encoding="utf-8", errors="replace")))
            except OSError:
                pass
    return _SCRIPT_CACHE


def scripts_mentioning(stem, limit=6):
    """-> (variant used, [(path, hit count, first line number)]) for the first name variant any script contains."""
    for v in name_variants(stem):
        rx = re.compile(r"(?<![A-Za-z0-9])" + re.escape(v) + r"(?![A-Za-z0-9])")
        found = []
        for p, text in all_scripts():
            ms = list(rx.finditer(text))
            if ms:
                found.append((p.relative_to(ROOT).as_posix(), len(ms), text.count("\n", 0, ms[0].start()) + 1))
        if found:
            found.sort(key=lambda f: (0 if Path(f[0]).name.startswith("gen_") else 1, -f[1], f[0]))
            return v, found
    return None, []


def recorded(tail, stem, file_map):
    """[(script, files, sure)] of the recorded run: files with this path tail, or this name when no path was asked for."""
    out = []
    for script, entry in file_map.items():
        sure = "wrote" in entry
        files = [f for f in entry.get("wrote" if sure else "read", ())
                 if (("/" + f).endswith("/" + tail) if tail else f.rsplit("/", 1)[-1].split(".")[0] == stem)]
        if files:
            out.append((script, files, sure))
    certain = [e for e in out if e[2]]
    return sorted(certain or out, key=lambda e: (-len(e[1]), e[0]))


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    mx, width, qs = 6, 260, []
    i = 0
    while i < len(argv):
        a = argv[i]
        if a == "-m":
            mx = int(argv[i + 1]); i += 2
        elif a == "--refresh":
            subprocess.run([sys.executable, str(TOOLS / "check_generated.py"), "--no-warn"], cwd=ROOT); i += 1
        elif a == "-w":
            width = int(argv[i + 1]); i += 2
        else:
            qs.append(a); i += 1
    entries = guide_entries()
    try:
        file_map = json.loads(FILE_MAP.read_text())
    except (OSError, ValueError):
        file_map = {}
        print("(no record of a generator run in this clone: text matches only; `--refresh` makes one in about 30 s)")
    rc = 1
    for q in qs:
        tail, stem = normalize(q)
        print("== %s   (path %s, name %s)" % (q, tail or "-", stem))
        exact = recorded(tail, stem, file_map)
        for script, files, sure in exact[:mx]:
            print("  %s %s%s" % ("written by" if sure else "written or read by", script,
                                 "" if tail else ": %d file(s), e.g. %s" % (len(files), files[0].replace("src/main/resources/", ""))))
        if len(exact) > mx:
            print("  (+%d more scripts: -m N)" % (len(exact) - mx))
        if exact:
            rc = 0
        hits = guide_matches(tail, stem, entries)
        if tail and exact and exact[0][2]:  # the scripts are known: only the guide's notes about them are of use
            names = {script for script, _, _ in exact}
            hits = [h for h in hits if h[0] == 3 and names & set(scripts_in(h[2]))]
        # a prose-only match (score 1) is shown only when no path pattern matched
        top = [h for h in hits if h[0] == hits[0][0]] if hits else []
        found_here = bool(top or exact)
        for score, ln, text, pos in top[:mx]:
            kind = {3: "path", 2: "name", 1: "text"}[score]
            scr = sorted(set(scripts_in(text)))
            print("  guide/generated-files.md:%d [%s match] scripts: %s" % (ln, kind, ", ".join(scr) or "(none named)"))
            print("    " + clip_around(text, pos, width))
        if len(top) > mx:
            print("  (+%d more guide entries: -m N)" % (len(top) - mx))
        if top:
            rc = 0
        if not exact and (not top or top[0][0] < 3):
            v, found = scripts_mentioning(stem)
            if found:
                rc = 0
                found_here = True
                note = "" if v == stem else " (via shorter name '%s')" % v
                print("  scripts that mention '%s'%s:" % (v, note))
                for path, n, line in found[:mx]:
                    print("    %s:%d  (%d hit%s)" % (path, line, n, "" if n == 1 else "s"))
                if len(found) > mx:
                    print("  (+%d more scripts: -m N)" % (len(found) - mx))
        if not found_here:
            print("  no generator wrote it and no script mentions it: hand-written" if file_map
                  else "  no entry and no script mentions it: probably hand-written")
    return rc


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
