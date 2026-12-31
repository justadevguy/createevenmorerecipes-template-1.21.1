#!/usr/bin/env python3
"""Outline of a Java file (types, constructors, methods with line ranges) so you can Read just the part you need.

Usage (repo root, standard library only):
    python3 tools/java_outline.py FILE_OR_CLASS [FILE_OR_CLASS ...] [options]

FILE_OR_CLASS is a path, or a class name / file name (`CreateEvenMoreRecipes`, `FrameControllerBlockEntity.java`) looked up
under src/main/java. Each line is `start-end  signature`; Read it with offset=start, limit=end-start+1.
Fields are only counted by default (the registration file has hundreds); annotations are dropped from signatures.

    -f, --fields      also list the fields (one line each, initializer not shown)
    -g, --grep REGEX  list only members whose signature matches REGEX (case-insensitive); enclosing types stay as context
    -d N              show nesting down to depth N (default 3: top-level type, its members, a nested type's members)
    -w N              clip signatures to N characters (default 130)
    -m N              print at most N lines (default 400)

Examples:
    python3 tools/java_outline.py CreateEvenMoreRecipes -g "commonSetup|registerCapabilities"
    python3 tools/java_outline.py BlastFurnaceBlockEntity
    python3 tools/java_outline.py src/main/java/.../CollectionScenes.java -f -g "Scene"

It is a small brace scanner, not a parser: comments, strings, text blocks and char literals are skipped, a body
(method, initializer, lambda, anonymous class) is not looked into, and enum constants are one `constants:` line.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA = ROOT / "src" / "main" / "java"

MODS = r"(?:(?:public|protected|private|static|final|abstract|sealed|non-sealed|strictfp)\s+)*"
TYPE_RX = re.compile(r"^" + MODS + r"(class|interface|enum|record|@interface)\s+([A-Za-z_]\w*)")
ANNOT_RX = re.compile(r"@(?!interface\b)[A-Za-z_][\w.]*(?:\s*\((?:[^()]|\((?:[^()]|\([^()]*\))*\))*\))?\s*")
ENUM_NAMES_RX = re.compile(r"(?:^|,)\s*([A-Za-z_]\w*)")
INNER_RX = re.compile(r"\([^()]*\)|\{[^{}]*\}")


def clean(t):
    return re.sub(r"\s+", " ", t).strip()


def scan(src):
    """-> list of [kind, text, start_line, end_line, depth]; kind in type / method / field / constants."""
    n = len(src)
    i, line = 0, 1
    out = []
    stack = []  # ("type" | "skip", index into out or None)
    enum_consts = []  # parallel to the "type" frames: True while an enum is still listing its constants
    enum_text = []
    hdr = []  # (char, line) since the last ; { } at member level
    paren = 0

    def member_level():
        return not stack or stack[-1][0] == "type"

    def header():
        """annotation-free header text and the line of its first real token"""
        text = "".join(c for c, _ in hdr)
        first = next((ln for c, ln in hdr if not c.isspace()), line)
        pos = len(text) - len(text.lstrip())
        t = text[pos:]
        while t.startswith("@") and not t.startswith("@interface"):
            m = ANNOT_RX.match(t)
            if not m:
                break
            pos += m.end()
            t = t[m.end():]
        stripped = t.lstrip()
        pos += len(t) - len(stripped)
        ln = next((l for k, (c, l) in enumerate(hdr) if k >= pos and not c.isspace()), first)
        return stripped, ln

    def flush_enum_constants(ln_default, depth):
        names = ENUM_NAMES_RX.findall(INNER_RX.sub("", INNER_RX.sub("", ", ".join(enum_text))))
        if names:
            out.append(["constants", ", ".join(names), enum_text_line[0] or ln_default, line, depth])
        enum_text.clear()
        enum_text_line[0] = 0

    enum_text_line = [0]

    while i < n:
        c = src[i]
        nxt = src[i + 1] if i + 1 < n else ""
        if c == "\n":
            line += 1
            if hdr:
                hdr.append((" ", line - 1))
            i += 1
            continue
        if c == "/" and nxt == "/":
            while i < n and src[i] != "\n":
                i += 1
            continue
        if c == "/" and nxt == "*":
            j = src.find("*/", i + 2)
            j = n if j < 0 else j + 2
            line += src.count("\n", i, j)
            i = j
            continue
        if c == '"' and src.startswith('"""', i):
            j = i + 3
            while j < n and not (src.startswith('"""', j) and src[j - 1] != "\\"):
                j += 1
            j = min(n, j + 3)
            if member_level():
                hdr.append(('""', line))
            line += src.count("\n", i, j)
            i = j
            continue
        if c == '"' or c == "'":
            j = i + 1
            while j < n and src[j] != c:
                if src[j] == "\\":
                    j += 1
                if j < n and src[j] == "\n":
                    break
                j += 1
            if member_level():
                hdr.append((c + c, line))
            i = j + 1
            continue
        if not member_level():
            if c == "{":
                stack.append(("skip", None))
            elif c == "}":
                kind, idx = stack.pop()
                if idx is not None:
                    out[idx][3] = line
                if member_level() and idx is None and paren > 0:
                    hdr.append(("{}", line))  # a lambda / array body inside call arguments
            i += 1
            continue
        # ---- member level: the file top level, or directly inside a type body ----
        if c == "(":
            paren += 1
        elif c == ")":
            paren = max(0, paren - 1)
        if c == "{":
            if paren > 0:
                stack.append(("skip", None))
                i += 1
                continue
            t, ln = header()
            depth = len(stack)
            in_consts = bool(enum_consts) and bool(stack) and stack[-1][0] == "type" and enum_consts[-1]
            m = TYPE_RX.match(t)
            before_paren = t.split("(")[0]
            if in_consts:
                if not enum_text_line[0]:
                    enum_text_line[0] = ln
                enum_text.append(clean(t))
                stack.append(("skip", None))
            elif m:
                out.append(["type", clean(t), ln, ln, depth])
                stack.append(("type", len(out) - 1))
                enum_consts.append(m.group(1) == "enum")
                if m.group(1) == "enum":
                    enum_text.clear()
                    enum_text_line[0] = 0
            elif "(" in t and "=" not in before_paren:
                out.append(["method", clean(t), ln, ln, depth])
                stack.append(("skip", len(out) - 1))
            elif "=" in t or "->" in t:
                out.append(["field", clean(t.split("=")[0]), ln, ln, depth])
                stack.append(("skip", len(out) - 1))
            else:
                stack.append(("skip", None))  # initializer block, compact record constructor
            hdr.clear()
            i += 1
            continue
        if c == ";" and paren == 0:
            t, ln = header()
            depth = len(stack)
            if stack and stack[-1][0] == "type" and enum_consts[-1]:
                if t:
                    if not enum_text_line[0]:
                        enum_text_line[0] = ln
                    enum_text.append(clean(t))
                flush_enum_constants(ln, depth)
                enum_consts[-1] = False
            elif t and not re.match(r"^(package|import)\b", t):
                head = t.split("=")[0]
                if "(" in head:
                    out.append(["method", clean(head) + ";", ln, line, depth])  # interface / abstract method
                else:
                    out.append(["field", clean(head), ln, line, depth])
            hdr.clear()
            i += 1
            continue
        if c == "}":
            if stack and stack[-1][0] == "type":
                if enum_consts[-1]:
                    t, ln = header()
                    if t:
                        if not enum_text_line[0]:
                            enum_text_line[0] = ln
                        enum_text.append(clean(t))
                    flush_enum_constants(ln, len(stack))
                kind, idx = stack.pop()
                enum_consts.pop()
                out[idx][3] = line
            hdr.clear()
            paren = 0
            i += 1
            continue
        hdr.append((c, line))
        i += 1
    return out


def resolve(arg):
    p = Path(arg)
    if p.is_file():
        return [p.resolve()]
    if (ROOT / arg).is_file():
        return [(ROOT / arg).resolve()]
    name = p.name if p.name.endswith(".java") else p.name + ".java"
    return sorted(JAVA.rglob(name))


def owner_of(items, k):
    """index of the innermost enclosing type of items[k], or None"""
    depth = items[k][4]
    for j in range(k - 1, -1, -1):
        if items[j][0] == "type" and items[j][4] < depth:
            return j
    return None


def clip(s, n):
    return s if len(s) <= n else s[: n - 3] + "..."


def render(path, show_fields, grep, max_depth, width):
    src = path.read_text(encoding="utf-8", errors="replace")
    items = scan(src)
    try:
        rel = path.relative_to(ROOT).as_posix()
    except ValueError:
        rel = str(path)
    lines = ["%s (%d lines)" % (rel, src.count("\n") + 1)]
    rx = re.compile(grep, re.I) if grep else None
    nfields, span = {}, {}
    keep = []
    for k, (kind, text, a, b, depth) in enumerate(items):
        if kind == "field":
            o = owner_of(items, k)
            nfields[o] = nfields.get(o, 0) + 1
            lo, hi = span.get(o, (a, b))
            span[o] = (min(lo, a), max(hi, b))
            if not show_fields:
                continue
        keep.append(k)
    if rx:
        wanted = set()
        for k in keep:
            if items[k][0] != "type" and rx.search(items[k][1]):
                wanted.add(k)
                o = owner_of(items, k)
                while o is not None:
                    wanted.add(o)
                    o = owner_of(items, o)
        keep = [k for k in keep if k in wanted]
    for k in keep:
        kind, text, a, b, depth = items[k]
        if depth >= max_depth:
            continue
        rng = "%d-%d" % (a, b) if b != a else "%d" % a
        lines.append("%s%-9s %s" % ("  " * depth, rng, clip(("constants: " if kind == "constants" else "") + text, width)))
    if not show_fields and not rx:
        for o, cnt in sorted(nfields.items(), key=lambda kv: (kv[0] is None, kv[0] or 0)):
            lo, hi = span[o]
            who = clip(re.sub(r"\s+(extends|implements)\s.*", "", items[o][1]), 50) if o is not None else "(file)"
            lines.append("  fields: %d in %s, lines %d-%d (-f lists them, -g REGEX filters)" % (cnt, who, lo, hi))
    return lines


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    show_fields, grep, depth, width, mx = False, None, 3, 130, 400
    args, i = [], 0
    while i < len(argv):
        a = argv[i]
        if a in ("-f", "--fields"):
            show_fields = True; i += 1
        elif a in ("-g", "--grep"):
            grep = argv[i + 1]; i += 2
        elif a == "-d":
            depth = int(argv[i + 1]); i += 2
        elif a == "-w":
            width = int(argv[i + 1]); i += 2
        elif a == "-m":
            mx = int(argv[i + 1]); i += 2
        else:
            args.append(a); i += 1
    rc, printed = 0, 0
    for a in args:
        paths = resolve(a)
        if not paths:
            print("no Java file matches %s" % a)
            rc = 1
            continue
        if len(paths) > 1:
            print("%s matches %d files; pick one:" % (a, len(paths)))
            for p in paths[:15]:
                print("  " + p.relative_to(ROOT).as_posix())
            rc = 1
            continue
        for ln in render(paths[0], show_fields, grep, depth, width):
            if printed >= mx:
                print("(output cut at %d lines: -m N, -g REGEX or -d N)" % mx)
                return rc
            print(ln)
            printed += 1
    return rc


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
