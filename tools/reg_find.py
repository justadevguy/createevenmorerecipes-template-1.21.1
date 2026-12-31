#!/usr/bin/env python3
"""Everywhere one registry name is used (Java, assets, data, lang keys, scripts, guides) without reading any of them.

Usage (repo root, standard library only; needs git):
    python3 tools/reg_find.py NAME [NAME ...] [options]

NAME is a registry name (`acid_etcher`), an id (`createevenmorerecipes:acid_etcher`) or a lang key. Prints
  java       the register(...) line, its constant, and every Java file that uses the constant or the quoted name (count)
  assets     blockstate / models / item model / textures / loot table named after it (exact name or `name_...`)
  data       files that mention the quoted id, grouped by folder (recipes, tags, advancements ...), with examples
  lang       the lang keys that belong to it (keys only; see lang_find.py for the text)
  scripts    tools/**/*.py that mention it (the generators to edit instead of the JSON, see which_gen.py)
  guides     guide files that mention it (count)
Untracked-but-not-ignored files are included, so it works on a block you have not committed yet.

    -n N     examples per group (default 3)
    -a       list every path instead of N examples
    -s       short: skip the guides and scripts sections

Exit 1 when the name is found nowhere.
"""
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(Path(__file__).resolve().parent))
from which_gen import normalize, scripts_mentioning  # noqa: E402

MOD = "createevenmorerecipes"
RES = "src/main/resources/"
LANG = RES + "assets/%s/lang/en_us.json" % MOD


def git(*args):
    r = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, errors="replace")
    return r.stdout


_FILES = None


def all_files():
    global _FILES
    if _FILES is None:
        _FILES = [f for f in git("ls-files", "-co", "--exclude-standard").split("\n") if f]
    return _FILES


def grep_lines(pattern, paths, fixed=True, word=False, extra=()):
    """git grep over tracked + untracked files -> [(path, line number, text)]"""
    cmd = ["grep", "--untracked", "-I", "-n", "-F" if fixed else "-E"]
    if word:
        cmd.append("-w")
    cmd += [*extra, "-e", pattern, "--", *paths, ":(exclude)" + LANG]
    out = []
    for ln in git(*cmd).split("\n"):
        m = re.match(r"^(.*?):(\d+):(.*)$", ln)
        if m:
            out.append((m.group(1), int(m.group(2)), m.group(3)))
    return out


def grep_files(pattern, paths, fixed=True):
    cmd = ["grep", "--untracked", "-I", "-l", "-F" if fixed else "-E", "-e", pattern, "--", *paths, ":(exclude)" + LANG]
    return [f for f in git(*cmd).split("\n") if f]


def short(p):
    p = p.replace(RES + "assets/%s/" % MOD, "A:").replace(RES + "data/%s/" % MOD, "D:").replace(RES + "data/", "D:")
    return p.replace("src/main/java/com/more_recipes/even_more_recipes/", "J:")


def show(paths, n, every):
    paths = sorted(paths)
    shown = paths if every else paths[:n]
    s = ", ".join(short(p) for p in shown)
    if len(paths) > len(shown):
        s += ", (+%d more: -a)" % (len(paths) - len(shown))
    return s


def clip(s, n):
    s = re.sub(r"\s+", " ", s).strip()
    return s if len(s) <= n else s[: n - 3] + "..."


def group_key(path):
    p = path
    for pre in (RES + "data/%s/" % MOD, RES + "data/", RES + "assets/%s/" % MOD):
        if p.startswith(pre):
            p = p[len(pre):]
            break
    parts = p.split("/")
    if parts[0] in ("recipe", "tags", "loot_table", "advancement") and len(parts) > 2:
        return "/".join(parts[:2]) if parts[0] != "tags" else "/".join(parts[:3])
    return parts[0] if len(parts) > 1 else p


def report(name, n, every, short_mode):
    found = False
    ident = '"%s:%s"' % (MOD, name)
    print("== %s" % name)

    # ---- java -----------------------------------------------------------------------------------------
    lit_rx = r'"(%s:)?%s"' % (MOD, re.escape(name))
    lits = grep_lines(lit_rx, ["src/main/java"], fixed=False)
    reg = [h for h in lits if re.search(r'register\w*\("%s"' % re.escape(name), h[2])]
    consts = []
    for path, ln, text in reg:
        m = re.search(r"\b([A-Z][A-Z0-9_]{2,})\s*=", text)
        consts.append(m.group(1) if m else None)
        print("  java  registered  %s:%d  %s" % (short(path), ln, clip(text, 120)))
    rest = [h for h in lits if h not in reg]
    for path, ln, text in rest if every else rest[:n]:
        m = re.search(r"\b([A-Z][A-Z0-9_]{2,})\s*=", text)
        if m and re.search(r"register|BLOCKS|ITEMS|Registry|Holder", text):
            consts.append(m.group(1))
        print("  java  literal     %s:%d  %s" % (short(path), ln, clip(text, 110)))
    if len(rest) > (len(rest) if every else n):
        print("        (+%d more literal lines: -a)" % (len(rest) - n))
    found |= bool(lits)
    for const in sorted({c for c in consts if c}):
        uses = grep_lines(const, ["src/main/java"], word=True)
        per = {}
        for path, ln, _t in uses:
            per.setdefault(path, []).append(ln)
        print("  java  %s used in %d file%s: %s" % (
            const, len(per), "" if len(per) == 1 else "s",
            ", ".join("%s(%d)" % (short(p), len(l)) for p, l in sorted(per.items())[: (None if every else 8)])
            + ("" if every or len(per) <= 8 else ", (+%d more: -a)" % (len(per) - 8))))

    # ---- asset / data files named after it ---------------------------------------------------------------
    exact, prefixed = [], []
    for f in all_files():
        if not f.startswith(RES):
            continue
        base = Path(f).name
        stem = base.split(".")[0]
        if stem == name:
            exact.append(f)
        elif stem.startswith(name + "_"):
            prefixed.append(f)
    if exact:
        found = True
        print("  files named exactly '%s' (%d): %s" % (name, len(exact), show(exact, max(n, 6), every)))
    if prefixed:
        found = True
        print("  files named '%s_...' (%d, may include longer ids): %s" % (name, len(prefixed), show(prefixed, n, every)))

    # ---- files that mention the id --------------------------------------------------------------------
    mention = [f for f in grep_files(ident, [RES + "data", RES + "assets"]) if f not in exact]
    mention = sorted(set(mention))
    if mention:
        found = True
        groups = {}
        for f in mention:
            groups.setdefault(group_key(f), []).append(f)
        print("  files that mention %s (%d):" % (ident, len(mention)))
        for g, fs in sorted(groups.items(), key=lambda kv: (-len(kv[1]), kv[0])):
            print("    %-34s %3d  %s" % (g, len(fs), show(fs, n, every)))

    # ---- lang keys (keys only) ------------------------------------------------------------------------
    lang_path = ROOT / LANG
    if lang_path.exists():
        try:
            keys = json.loads(lang_path.read_text(encoding="utf-8")).keys()
            hit = [k for k in keys if re.search(r"(?:^|\.)%s\.%s(?:\.|$)" % (MOD, re.escape(name)), k)
                   or k.endswith("." + MOD + "." + name)]
            if hit:
                found = True
                shown = hit if every else hit[:n]
                print("  lang  %d key%s: %s%s" % (len(hit), "" if len(hit) == 1 else "s", ", ".join(shown),
                                                  "" if len(hit) == len(shown) else ", (+%d more: -a)" % (len(hit) - len(shown))))
        except (OSError, ValueError):
            pass

    if not short_mode:
        v, scripts = scripts_mentioning(name, limit=n)
        if scripts:
            found = True
            print("  scripts mentioning '%s': %s" % (v, ", ".join("%s(%d)" % (p, c) for p, c, _l in (scripts if every else scripts[: max(n, 4)]))
                                                    + ("" if every or len(scripts) <= max(n, 4) else ", (+%d more: -a)" % (len(scripts) - max(n, 4)))))
        guides = {}
        for path, _ln, _t in grep_lines(name, ["guide", "CLAUDE.md"], word=True):
            guides[path] = guides.get(path, 0) + 1
        if guides:
            found = True
            top = sorted(guides.items(), key=lambda kv: -kv[1])
            print("  guides: " + ", ".join("%s(%d)" % (p, c) for p, c in (top if every else top[:5])))
    if not found:
        print("  not found anywhere (check the spelling; a block id is lowercase with underscores)")
    return found


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    n, every, short_mode, names, i = 3, False, False, [], 0
    while i < len(argv):
        a = argv[i]
        if a == "-n":
            n = int(argv[i + 1]); i += 2
        elif a == "-a":
            every = True; i += 1
        elif a == "-s":
            short_mode = True; i += 1
        else:
            names.append(a); i += 1
    rc = 0
    for q in names:
        _tail, stem = normalize(q)
        if not report(stem, n, every, short_mode):
            rc = 1
    return rc


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
