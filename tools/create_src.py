#!/usr/bin/env python3
"""Read Create's own source (the sources jar in the Gradle cache) without unzipping, cat-ing or printing whole files.

Usage (repo root, standard library only):
    python3 tools/create_src.py CLASS [CLASS ...] [options]

CLASS is a class name (`LogisticsManager`), a file name or a path suffix (`logistics/LogisticsManager.java`). With no option
you get the same outline as tools/java_outline.py (types, methods with line ranges, fields counted); then print only the part
you need with --lines.

    -g, --grep REGEX    outline limited to members whose signature matches REGEX (case-insensitive)
    -s, --search REGEX  print the source lines matching REGEX with their line numbers (max -m, default 60)
    -l, --lines A-B     print lines A..B (numbered); several -l allowed; at most 250 lines per call
    -f, --fields        outline lists fields too
    -m N                maximum lines printed (default 400 for the outline, 60 for --search)
    --jar PATH          use another sources jar (default: newest com.simibubi.create create-*-sources.jar in ~/.gradle)

Examples:
    python3 tools/create_src.py LogisticsManager -g "request|broadcast"
    python3 tools/create_src.py packagerLink/LogisticsManager.java -l 30-120
    python3 tools/create_src.py LogisticallyLinkedBehaviour -s "Tuning|freq" -m 20

Output is capped on purpose: when it is cut, narrow with -g / -s or a smaller -l range. The file is extracted to
build/create_src/ (ignored by git) so the outline scanner of java_outline.py can read it.
"""
import re
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import java_outline as jo  # noqa: E402

ROOT = jo.ROOT
CACHE = ROOT / "build" / "create_src"
GRADLE = Path.home() / ".gradle" / "caches" / "modules-2" / "files-2.1" / "com.simibubi.create"
MAX_LINES = 250


def find_jar(override=None):
    if override:
        return Path(override).expanduser()
    jars = sorted(GRADLE.glob("create-*/*/*/create-*-sources.jar"), key=lambda p: p.stat().st_mtime, reverse=True)
    return jars[0] if jars else None


def resolve(zf, arg):
    """-> sorted list of entry names matching a class name / file name / path suffix."""
    arg = arg.replace(".", "/") if re.fullmatch(r"[\w.]+", arg) and not arg.endswith(".java") else arg
    suffix = "/" + (arg if arg.endswith(".java") else arg + ".java")
    suffix = suffix.replace("//", "/")
    return sorted(n for n in zf.namelist() if ("/" + n).endswith(suffix))


def extract(zf, name):
    dest = CACHE / name
    dest.parent.mkdir(parents=True, exist_ok=True)
    data = zf.read(name)
    if not dest.exists() or dest.read_bytes() != data:
        dest.write_bytes(data)
    return dest


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    grep = search = jar = None
    ranges, fields, mx = [], False, None
    args, i = [], 0
    while i < len(argv):
        a = argv[i]
        if a in ("-g", "--grep"):
            grep = argv[i + 1]; i += 2
        elif a in ("-s", "--search"):
            search = argv[i + 1]; i += 2
        elif a in ("-l", "--lines"):
            ranges.append(argv[i + 1]); i += 2
        elif a in ("-f", "--fields"):
            fields = True; i += 1
        elif a == "-m":
            mx = int(argv[i + 1]); i += 2
        elif a == "--jar":
            jar = argv[i + 1]; i += 2
        else:
            args.append(a); i += 1
    jp = find_jar(jar)
    if not jp or not jp.exists():
        print("no Create sources jar found under %s (run ./gradlew build once, or pass --jar)" % GRADLE)
        return 1
    rc = 0
    with zipfile.ZipFile(jp) as zf:
        for arg in args:
            names = resolve(zf, arg)
            if not names:
                print("no Create source matches %s" % arg)
                rc = 1
                continue
            if len(names) > 1:
                print("%s matches %d files; pick one (use a path suffix):" % (arg, len(names)))
                for n in names[:15]:
                    print("  " + n)
                rc = 1
                continue
            name = names[0]
            path = extract(zf, name)
            text = path.read_text(encoding="utf-8", errors="replace").split("\n")
            if ranges:
                budget = MAX_LINES
                for r in ranges:
                    m = re.fullmatch(r"(\d+)(?:-(\d+))?", r)
                    if not m:
                        print("bad range %r (use A-B)" % r)
                        return 2
                    a = int(m.group(1))
                    b = int(m.group(2) or a)
                    b = min(b, a + budget - 1, len(text))
                    print("// %s %d-%d of %d" % (name, a, b, len(text)))
                    for n in range(a, b + 1):
                        print("%d\t%s" % (n, text[n - 1]))
                    budget -= max(0, b - a + 1)
                    if budget <= 0:
                        print("(cut at %d lines per call: use a smaller range)" % MAX_LINES)
                        break
            elif search:
                rx = re.compile(search, re.I)
                cap = mx or 60
                print("// %s (%d lines)" % (name, len(text)))
                shown = 0
                for n, ln in enumerate(text, 1):
                    if rx.search(ln):
                        if shown >= cap:
                            print("(cut at %d matches: use -m N or a tighter REGEX)" % cap)
                            break
                        print("%d\t%s" % (n, ln.strip()[:200]))
                        shown += 1
            else:
                cap = mx or 400
                out = jo.render(path, fields, grep, 3, 130)
                out[0] = "%s (%d lines)" % (name, len(text))
                for k, ln in enumerate(out):
                    if k >= cap:
                        print("(output cut at %d lines: -g REGEX or -m N)" % cap)
                        break
                    print(ln)
    return rc


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
