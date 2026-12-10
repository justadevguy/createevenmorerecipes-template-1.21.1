"""Shared plumbing of the check_*.py safety scripts (standard library only).

A check module defines NAME, a short DESCRIPTION and `run(ctx)`, and ends with

    if __name__ == "__main__":
        sys.exit(cli(NAME, run))

`ctx` is a Ctx: it loads and caches the project's JSON / lang / Java text once (the full tree is ~12.5k JSON
files, so every check shares them) and collects findings:

    ctx.error("check-id", "message", file="path/relative/to/repo")   # exit 1
    ctx.warn("check-id", "message", file=...)                        # reported, exit 0

Command line (every check and check_all.py): `--only <substr>` shows only findings whose text contains the
substring, `--changed` only findings in files that `git status` lists (findings without a file are kept),
`--no-warn` hides warnings, `--allow-report` also lists findings hidden by tools/check_allow.json.

Deliberate exceptions live in tools/check_allow.json: {"<check-id>": ["glob", ...]}, each glob matched
(fnmatch) against the finding's `key` (default: its file, else its message). Prefer fixing over allowing.
"""

import fnmatch
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = "createevenmorerecipes"
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets" / MOD
DATA = RES / "data" / MOD
JAVA = ROOT / "src/main/java"
TOOLS = ROOT / "tools"
ALLOW_FILE = TOOLS / "check_allow.json"


def rel(path):
    try:
        return Path(path).resolve().relative_to(ROOT).as_posix()
    except ValueError:
        return str(path)


class Finding:
    __slots__ = ("check", "level", "msg", "file", "key")

    def __init__(self, check, level, msg, file, key):
        self.check, self.level, self.msg, self.file, self.key = check, level, msg, file, key

    def text(self):
        where = "%s: " % self.file if self.file and self.file not in self.msg else ""
        return "[%s] %s%s" % (self.check, where, self.msg)


class Ctx:
    def __init__(self, only=None, changed=False):
        self.only = only
        self.changed_only = changed
        self.findings = []
        self._cache = {}
        self._allow = None
        self._changed = None
        self.allow_hits = set()

    # ---- findings ----
    def error(self, check, msg, file=None, key=None):
        self.findings.append(Finding(check, "ERROR", msg, rel(file) if file else None, key))

    def warn(self, check, msg, file=None, key=None):
        self.findings.append(Finding(check, "WARNING", msg, rel(file) if file else None, key))

    def allow_patterns(self):
        if self._allow is None:
            self._allow = json.loads(ALLOW_FILE.read_text()) if ALLOW_FILE.exists() else {}
        return self._allow

    def allowed(self, f):
        subject = f.key or f.file or f.msg
        hit = False
        for pat in self.allow_patterns().get(f.check, []):
            if fnmatch.fnmatch(subject, pat):
                self.allow_hits.add((f.check, pat))
                hit = True
        return hit

    def changed_files(self):
        if self._changed is None:
            out = subprocess.run(["git", "status", "--porcelain", "-uall"], cwd=ROOT, capture_output=True, text=True).stdout
            files = set()
            for line in out.splitlines():
                path = line[3:].split(" -> ")[-1].strip().strip('"')
                files.add(path)
            self._changed = files
        return self._changed

    def report(self, show_warnings=True, show_allowed=False):
        shown, hidden = [], 0
        changed = self.changed_files() if self.changed_only else None
        for f in self.findings:
            if self.allowed(f) and not show_allowed:
                hidden += 1
                continue
            if f.level == "WARNING" and not show_warnings:
                continue
            if self.only and self.only not in f.text():
                continue
            if changed is not None and f.file and f.file not in changed:
                continue
            shown.append(f)
        for f in shown:
            print("%-7s %s" % (f.level, f.text()))
        errors = sum(1 for f in shown if f.level == "ERROR")
        warnings = sum(1 for f in shown if f.level == "WARNING")
        extra = ""
        if hidden:
            extra += ", %d allowed" % hidden
        if self.only:
            extra += " (filtered by %r)" % self.only
        if changed is not None:
            extra += " (changed files only)"
        print("%d error(s), %d warning(s)%s" % (errors, warnings, extra))
        return errors, warnings

    # ---- cached project data ----
    def _memo(self, name, fn):
        if name not in self._cache:
            self._cache[name] = fn()
        return self._cache[name]

    def load(self, path):
        """Parsed JSON of a file, or None (a parse error is reported once, as check 'json')."""
        def go():
            try:
                return json.loads(Path(path).read_text(encoding="utf-8"))
            except (OSError, ValueError) as e:
                self.error("json", "not valid JSON: %s" % e, file=path)
                return None
        return self._memo(("json", str(path)), go)

    def json_files(self):
        return self._memo("json_files", lambda: sorted(RES.rglob("*.json")))

    def lang(self):
        return self._memo("lang", lambda: self.load(ASSETS / "lang/en_us.json") or {})

    def item_models(self):
        return self._memo("item_models", lambda: {p.stem for p in (ASSETS / "models/item").glob("*.json")})

    def blockstates(self):
        return self._memo("blockstates", lambda: {p.stem for p in (ASSETS / "blockstates").glob("*.json")})

    def java_files(self):
        """{repo-relative path: text} of every Java file (main source set)."""
        return self._memo("java", lambda: {rel(p): p.read_text(encoding="utf-8", errors="replace")
                                           for p in sorted(JAVA.rglob("*.java"))})

    def java_text(self):
        return self._memo("java_text", lambda: "\n".join(self.java_files().values()))

    def java_literals(self):
        """Every double-quoted string literal in the Java sources (a rough registry of dynamic names)."""
        return self._memo("java_literals", lambda: set(re.findall(r'"([A-Za-z0-9_./:\-]*)"', self.java_text())))

    def fluids(self):
        """Own fluid ids: `fluid_type.<mod>.<id>` lang keys (every registered fluid has one)."""
        prefix = "fluid_type.%s." % MOD
        return self._memo("fluids", lambda: {k[len(prefix):] for k in self.lang() if k.startswith(prefix)})

    def tags(self, kind):
        """Own tag ids (e.g. 'gated/ingots/bronze') of data/<mod>/tags/<kind>/."""
        def go():
            base = DATA / "tags" / kind
            return {p.relative_to(base).with_suffix("").as_posix() for p in base.rglob("*.json")} if base.exists() else set()
        return self._memo(("tags", kind), go)

    def recipes(self):
        """[(repo-relative path, data)] of every own recipe that parsed."""
        def go():
            out = []
            for p in sorted((DATA / "recipe").rglob("*.json")):
                data = self.load(p)
                if data is not None:
                    out.append((rel(p), data))
            return out
        return self._memo("recipes", go)

    def own_item_exists(self, ident):
        return ident in self.item_models() or ident in self.blockstates()


def own(ref):
    """Path part of a `createevenmorerecipes:x` reference, else None."""
    if isinstance(ref, str) and ref.startswith(MOD + ":"):
        return ref[len(MOD) + 1:]
    return None


def walk(node, path=()):
    """Yield (path, node) for every dict / list / scalar in a JSON tree."""
    yield path, node
    if isinstance(node, dict):
        for k, v in node.items():
            yield from walk(v, path + (k,))
    elif isinstance(node, list):
        for i, v in enumerate(node):
            yield from walk(v, path + (i,))


def cli(name, run, argv=None):
    argv = sys.argv[1:] if argv is None else argv
    only = argv[argv.index("--only") + 1] if "--only" in argv else None
    ctx = Ctx(only=only, changed="--changed" in argv)
    print("== %s ==" % name)
    run(ctx)
    errors, _ = ctx.report(show_warnings="--no-warn" not in argv, show_allowed="--allow-report" in argv)
    return 1 if errors else 0
