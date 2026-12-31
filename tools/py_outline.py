#!/usr/bin/env python3
"""Outline of a Python script (functions, classes, data tables, `# ---- section` banners) with line ranges, so you can
Read just the part you need. Made for the generator scripts under tools/ (some are 1,000 lines / 17k tokens whole).

Usage (repo root, standard library only):
    python3 tools/py_outline.py FILE_OR_NAME [FILE_OR_NAME ...] [options]

FILE_OR_NAME is a path, or a script name / stem (`gen_industry4`, `gen_industry4.py`) looked up under tools/. A partial
name (`industry4`) is accepted when it matches exactly one script; otherwise the candidates are listed. Each line is
`start-end  text`; Read it with offset=start, limit=end-start+1.

    -g, --grep REGEX  list only entries whose text matches REGEX (case-insensitive); enclosing classes stay as context
    -n, --nested      also list defs nested inside functions (default: only class members)
    -d N              nesting depth to show (default 2: top level + class members; with -n also nested defs)
    -w N              clip signatures to N characters (default 130)
    -m N              print at most N lines (default 400)

What it prints:
    `## text`            a banner comment at column 0 (`# ---- text ----`), i.e. the script's own section headings
    `def f(a, b) -> T`   a function (first docstring line after ` -- `); `class C(Base)` with its methods below it
    `NAME = list[24]`    a multi-line assignment: the kind and size of a data table (`dict[30]`, `list[24]`, `call(...)`)
    `A, B, C (3 ...)`    a run of one-line assignments (constants, paths) collapsed into one line

Examples:
    python3 tools/py_outline.py gen_industry4
    python3 tools/py_outline.py tools/industry4/gen_industry4.py -g "recipes|MACHINES"
    python3 tools/py_outline.py gen_fluid_recipes -n -m 80

It reads the file with `ast` (nothing is run or imported). A file that does not parse prints the SyntaxError and exits 1.
"""
import argparse
import ast
import io
import re
import sys
import tokenize
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TOOLS = ROOT / "tools"

BANNER_RX = re.compile(r"^#\s*[-=#*~_]{3,}\s*(\S.*?)\s*[-=#*~_]*\s*$")
DEFS = (ast.FunctionDef, ast.AsyncFunctionDef, ast.ClassDef)


def clip(s, n):
    s = re.sub(r"\s+", " ", s).strip()
    return s if len(s) <= n else s[: n - 3] + "..."


def unparse(node):
    try:
        return ast.unparse(node)
    except Exception:  # pragma: no cover - a node ast.unparse cannot print
        return type(node).__name__


def banners(src):
    out = []
    try:
        for tok in tokenize.generate_tokens(io.StringIO(src).readline):
            if tok.type == tokenize.COMMENT and tok.start[1] == 0:
                m = BANNER_RX.match(tok.string)
                if m:
                    out.append((tok.start[0], m.group(1)))
    except (tokenize.TokenError, IndentationError):
        pass
    return out


def first_line(node):
    return min([d.lineno for d in getattr(node, "decorator_list", [])] + [node.lineno])


def summary(v):
    if isinstance(v, (ast.List, ast.Tuple, ast.Set)):
        return "%s[%d]" % (type(v).__name__.lower(), len(v.elts))
    if isinstance(v, ast.Dict):
        return "dict[%d]" % len(v.keys)
    if isinstance(v, (ast.ListComp, ast.SetComp, ast.DictComp, ast.GeneratorExp)):
        return "comprehension"
    if isinstance(v, ast.Call):
        return unparse(v.func) + "(...)"
    return clip(unparse(v), 50)


def assign_text(node):
    if isinstance(node, ast.Assign):
        return "%s = %s" % (", ".join(unparse(t) for t in node.targets), summary(node.value))
    if isinstance(node, ast.AnnAssign):
        return "%s = %s" % (unparse(node.target), summary(node.value) if node.value is not None else "...")
    return "%s += %s" % (unparse(node.target), summary(node.value))  # AugAssign


def assign_names(node):
    if isinstance(node, ast.Assign):
        return ", ".join(unparse(t) for t in node.targets)
    return unparse(node.target)


def def_text(node):
    if isinstance(node, ast.ClassDef):
        bases = [unparse(b) for b in node.bases] + [unparse(k) for k in node.keywords]
        t = "class %s%s" % (node.name, "(%s)" % ", ".join(bases) if bases else "")
    else:
        kw = "async def" if isinstance(node, ast.AsyncFunctionDef) else "def"
        t = "%s %s(%s)" % (kw, node.name, unparse(node.args))
        if node.returns is not None:
            t += " -> " + unparse(node.returns)
    doc = ast.get_docstring(node)
    if doc:
        t += " -- " + doc.strip().splitlines()[0]
    return t


def stmt_text(node):
    """one line for a top-level statement that is not a def, class or assignment, or None to skip it"""
    if isinstance(node, (ast.Import, ast.ImportFrom, ast.Pass)):
        return None
    if isinstance(node, ast.Expr):
        if isinstance(node.value, ast.Constant):
            return None  # a docstring or a bare string
        return summary(node.value) if isinstance(node.value, ast.Call) else unparse(node.value)
    if isinstance(node, ast.If):
        return "if " + unparse(node.test)
    return type(node).__name__.lower()


class Outline:
    def __init__(self, src):
        self.items = []  # [depth, start, end, text, parent]
        self.banners = banners(src)
        self.bi = 0

    def add(self, depth, a, b, text, parent):
        self.items.append([depth, a, b, text, parent])
        return len(self.items) - 1

    def flush_run(self, run, depth, parent):
        if not run:
            return
        a, b = run[0].lineno, run[-1].end_lineno
        if len(run) == 1:
            self.add(depth, a, b, assign_text(run[0]), parent)
        else:
            names = ", ".join(assign_names(n) for n in run)
            self.add(depth, a, b, "%s (%d one-line assignments)" % (names, len(run)), parent)
        run.clear()

    def emit_banners(self, upto, run):
        while self.bi < len(self.banners) and (upto is None or self.banners[self.bi][0] < upto):
            self.flush_run(run, 0, None)
            line, text = self.banners[self.bi]
            self.add(0, line, line, "## " + text, None)
            self.bi += 1

    def walk(self, body, depth, parent, max_depth, nested, in_class):
        run = []
        for node in body:
            if depth == 0:
                self.emit_banners(first_line(node), run)
            if isinstance(node, (ast.Assign, ast.AnnAssign, ast.AugAssign)) and (in_class or depth == 0):
                if node.lineno == node.end_lineno:
                    run.append(node)
                else:
                    self.flush_run(run, depth, parent)
                    self.add(depth, node.lineno, node.end_lineno, assign_text(node), parent)
                continue
            self.flush_run(run, depth, parent)
            if isinstance(node, DEFS):
                idx = self.add(depth, first_line(node), node.end_lineno, def_text(node), parent)
                is_class = isinstance(node, ast.ClassDef)
                if depth + 1 < max_depth and (is_class or nested):
                    self.walk(node.body, depth + 1, idx, max_depth, nested, is_class)
            elif depth == 0:
                t = stmt_text(node)
                if t:
                    self.add(depth, node.lineno, node.end_lineno, t, parent)
        self.flush_run(run, depth, parent)
        if depth == 0:
            self.emit_banners(None, run)


def render(path, grep, max_depth, nested, width):
    src = path.read_text(encoding="utf-8", errors="replace")
    try:
        tree = ast.parse(src)
    except SyntaxError as e:
        return ["%s: SyntaxError line %s: %s" % (path.name, e.lineno, e.msg)], 1
    try:
        rel = path.relative_to(ROOT).as_posix()
    except ValueError:
        rel = str(path)
    o = Outline(src)
    o.walk(tree.body, 0, None, max_depth, nested, False)
    lines = ["%s (%d lines)" % (rel, src.count("\n") + 1)]
    doc = ast.get_docstring(tree)
    if doc and not grep:
        lines.append("  doc: " + clip(doc.strip().splitlines()[0], width))
    keep = list(range(len(o.items)))
    if grep:
        rx = re.compile(grep, re.I)
        wanted = set()
        for k in keep:
            if o.items[k][3].startswith("## "):
                continue
            if rx.search(o.items[k][3]):
                p = k
                while p is not None:
                    wanted.add(p)
                    p = o.items[p][4]
        keep = [k for k in keep if k in wanted]
    for k in keep:
        depth, a, b, text, _ = o.items[k]
        rng = "%d-%d" % (a, b) if b != a else "%d" % a
        lines.append("%s%-9s %s" % ("  " * depth, rng, clip(text, width)))
    return lines, 0


def resolve(arg):
    p = Path(arg)
    if p.is_file():
        return [p.resolve()]
    if (ROOT / arg).is_file():
        return [(ROOT / arg).resolve()]
    name = p.name if p.name.endswith(".py") else p.name + ".py"
    exact = sorted(TOOLS.rglob(name))
    if exact:
        return exact
    stem = name[:-3]
    return sorted(q for q in TOOLS.rglob("*%s*.py" % stem) if "__pycache__" not in q.parts)


def main(argv):
    ap = argparse.ArgumentParser(description="Outline of a Python script with line ranges (see the module docstring).")
    ap.add_argument("files", nargs="+", metavar="FILE_OR_NAME")
    ap.add_argument("-g", "--grep", default=None)
    ap.add_argument("-n", "--nested", action="store_true")
    ap.add_argument("-d", type=int, default=2)
    ap.add_argument("-w", type=int, default=130)
    ap.add_argument("-m", type=int, default=400)
    a = ap.parse_args(argv)
    rc, printed = 0, 0
    depth = max(a.d, 3) if a.nested else a.d
    for arg in a.files:
        paths = resolve(arg)
        if not paths:
            print("no Python script matches %s" % arg)
            rc = 1
            continue
        if len(paths) > 1:
            print("%s matches %d scripts; pick one:" % (arg, len(paths)))
            for p in paths[:15]:
                print("  " + p.relative_to(ROOT).as_posix())
            rc = 1
            continue
        lines, r = render(paths[0], a.grep, depth, a.nested, a.w)
        rc = rc or r
        for ln in lines:
            if printed >= a.m:
                print("(output cut at %d lines: -m N, -g REGEX or -d N)" % a.m)
                return rc
            print(ln)
            printed += 1
    return rc


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
