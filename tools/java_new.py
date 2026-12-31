#!/usr/bin/env python3
"""Write new Java files without typing their path, package line or imports; or add missing imports to existing files (stdlib only).

Usage (repo root):
    python3 tools/java_new.py [--force] <<'JAVA'          write files (paths are relative to com/more_recipes/even_more_recipes/)
    === trolley/FooBlock.java
    public class FooBlock extends Block { ... }
    === trolley/FooBlockEntity.java
    import some.rare.Name;                                 (optional: only for static imports and names the tool reports)
    public class FooBlockEntity extends KineticBlockEntity { ... }
    JAVA
    python3 tools/java_new.py --imports FILE|Class ...     add the missing imports to files already there (after edits)
    python3 tools/java_new.py --imports --changed          the same for every changed or new Java file
    python3 tools/java_new.py --selftest [N]               accuracy: strips the imports of every Nth file in memory and compares
    python3 tools/java_new.py --add FILE|Class FQN ...     add these imports to one file

An import is added when the other files of the mod nearly always (90%) import that name from one place. Everything else is reported
and left out, never guessed:
    UNCLEAR   several classes have that name: put the right one in with --add (or as an import line in the block)
    UNKNOWN   no file of the mod imports it and the library jars do not have exactly one class of that name: find it, then --add
FROM JAR marks an import found only in a library jar (Minecraft, NeoForge, Create, ...): one class has that name, but no file of ours used it.
An existing file is only replaced with --force. The compiler still has the last word: run tools/build_quiet.py afterwards.
A file written here can be changed with Edit as usual.
"""
import os
import re
import subprocess
import sys
import zipfile
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "src/main/java"
BASE = SRC / "com/more_recipes/even_more_recipes"
SURE = 0.9
IMPORT = re.compile(r"^import (static )?([\w.*]+);[ \t]*\n?", re.M)
PACKAGE = re.compile(r"^package [\w.]+;[ \t]*\n?", re.M)
NOISE = re.compile(r'"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|//[^\n]*|/\*.*?\*/', re.S)
DECLARED = re.compile(r"\b(?:class|interface|enum|record)\s+(\w+)")
NAME = re.compile(r"(?<![\w.])([A-Z]\w*)")


def names(text):
    """(type-like names used without a qualifier, names declared here); comments and strings do not count."""
    body = NOISE.sub(" ", IMPORT.sub("", PACKAGE.sub("", text)))
    return set(NAME.findall(body)), set(DECLARED.findall(body))


def simple(fqn):
    return fqn.rsplit(".", 1)[1]


def jar_classes(wanted):
    """{name: full names of the top-level classes called that} over Minecraft, NeoForge and every library Gradle downloaded."""
    home = Path(os.environ.get("GRADLE_USER_HOME") or Path.home() / ".gradle")
    jars = list((ROOT / "build/moddev/artifacts").glob("neoforge-*-merged.jar"))
    jars += [j for j in (home / "caches/modules-2/files-2.1").rglob("*.jar") if not j.stem.endswith(("-sources", "-javadoc"))]
    found = defaultdict(set)
    for jar in jars:
        try:
            with zipfile.ZipFile(jar) as z:
                for entry in z.namelist():
                    name = entry.rpartition("/")[2][:-6]
                    if name in wanted and entry.endswith(".class") and not entry.startswith("META-INF/"):
                        found[name].add(entry[:-6].replace("/", "."))
        except (OSError, zipfile.BadZipFile):
            continue
    return found


class Index:
    """What the mod's own files import, per simple name, and how often a name is used with no import at all."""

    def __init__(self, skip=()):
        self.imported, self.bare = defaultdict(Counter), Counter()
        self.own, self.package = defaultdict(set), defaultdict(set)
        texts = {}
        for path in SRC.rglob("*.java"):
            self.own[path.stem].add(".".join(path.relative_to(SRC).with_suffix("").parts))
            self.package[path.parent].add(path.stem)
            if path not in skip:
                texts[path] = path.read_text(encoding="utf-8", errors="replace")
        for path, text in texts.items():
            have = set()
            for static, fqn in IMPORT.findall(text):
                have.add(simple(fqn))
                if not static:
                    self.imported[simple(fqn)][fqn] += 1
            used, declared = names(text)
            self.bare.update(used - declared - have - self.package[path.parent])

    def resolve(self, path, text):
        """(imports to add, report lines) for this text at this path."""
        used, declared = names(text)
        have = {simple(fqn) for _, fqn in IMPORT.findall(text)}
        add, report, unknown = set(), [], []
        for name in sorted(used - declared - have - self.package[path.parent] - {path.stem}):
            seen = self.imported.get(name, Counter()).copy()
            for fqn in self.own.get(name, ()):
                seen[fqn] += 0  # a class of ours nobody imports yet is still a candidate
            if not seen:
                if not self.bare[name] and re.search("[a-z]", name):
                    unknown.append(name)
                continue
            total = sum(seen.values()) + self.bare[name]
            best, count = seen.most_common(1)[0]
            if (len(seen) == 1 and total == 0) or (total and count / total >= SURE):
                add.add(best)
            elif total and self.bare[name] / total >= SURE:
                continue  # nearly always inherited or nested (Properties, State): no import needed
            else:
                options = ["%s (%d)" % c for c in seen.most_common(4)]
                if self.bare[name]:
                    options.append("no import, inherited or nested (%d)" % self.bare[name])
                report.append("UNCLEAR  %s: %s" % (name, ", ".join(options)))
        jars = jar_classes(set(unknown)) if unknown else {}
        for name in unknown:
            hits = sorted(jars.get(name, ()))
            if len(hits) == 1:
                add.add(hits[0])
                report.append("FROM JAR %s" % hits[0])
            else:
                report.append("UNKNOWN  %s%s" % (name, ": " + ", ".join(hits[:4]) if hits else ""))
        return add, report


def with_imports(text, add):
    """The text with these imports merged into its import block, grouped like the rest of the mod: java, others, static."""
    statics, plain = [], set(add)
    for static, fqn in IMPORT.findall(text):
        statics.append(fqn) if static else plain.add(fqn)
    java = sorted(i for i in plain if i.startswith(("java.", "javax.")))
    rest = sorted(plain - set(java))
    groups = [["import %s;" % i for i in g] for g in (java, rest)] + [["import static %s;" % i for i in sorted(set(statics))]]
    return "\n\n".join("\n".join(g) for g in groups if g)


def insert(text, add):
    """Add imports to an existing file without reordering the ones it has."""
    lines = "".join("import %s;\n" % i for i in sorted(add))
    last = [m for m in IMPORT.finditer(text) if not m.group(1)]
    if last:
        return text[:last[-1].end()] + lines + text[last[-1].end():]
    package = PACKAGE.search(text)
    return text[:package.end()] + "\n" + lines + text[package.end():]


def locate(name):
    for path in (ROOT / name, BASE / name, Path(name)):
        if path.is_file():
            return path.resolve()
    hits = list(SRC.rglob(Path(name).stem + ".java"))
    if len(hits) != 1:
        sys.exit("%s: %s" % (name, "no such file" if not hits else "several files: " + ", ".join(str(h.relative_to(BASE)) for h in hits)))
    return hits[0]


def say(path, count, report):
    print("%s: %d import(s) added" % (path.relative_to(BASE) if path.is_relative_to(BASE) else path, count))
    for line in report:
        print("  " + line)


def write_new(source, force):
    parts = re.split(r"^=== +(\S+\.java)[ \t]*\n", source, flags=re.M)
    if parts[0].strip() or len(parts) < 3:
        sys.exit("start every file with a line `=== folder/Name.java` (see --help)")
    files = {}
    for name, body in zip(parts[1::2], parts[2::2]):
        path = (BASE / name).resolve()
        if not path.is_relative_to(BASE):
            sys.exit("%s is outside %s" % (name, BASE.relative_to(ROOT)))
        if path in files:
            sys.exit("%s is in the input twice" % name)
        if path.exists() and not force:
            sys.exit("%s exists already: nothing written (--force replaces it)" % name)
        if path.stem not in names(body)[1]:
            sys.exit("%s does not declare %s: nothing written" % (name, path.stem))
        files[path] = body
    index = Index(skip=files)
    for path in files:  # the new files can use each other
        index.package[path.parent].add(path.stem)
        index.own[path.stem].add(".".join(path.relative_to(SRC).with_suffix("").parts))
    for path, body in files.items():
        add, report = index.resolve(path, body)
        block = with_imports(body, add)
        code = IMPORT.sub("", PACKAGE.sub("", body)).strip("\n")
        package = "package %s;" % ".".join(path.parent.relative_to(SRC).parts)
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text("\n\n".join(p for p in (package, block, code) if p) + "\n", encoding="utf-8")
        say(path, len(add), report)


def changed():
    out = subprocess.run(["git", "status", "--porcelain", "-uall", "--no-renames", "--", "src/main/java"], cwd=ROOT, capture_output=True, text=True).stdout
    return [ROOT / l[3:] for l in out.splitlines() if l.endswith(".java") and (ROOT / l[3:]).is_file()]


def selftest(step):
    """Leaves each file out of the index, so it cannot learn a file's imports from that file."""
    global jar_classes
    jar_classes = lambda wanted: {}  # a name only the jars know is counted as "left"
    index, right, wrong, left, extra = Index(), 0, Counter(), 0, Counter()
    for path in sorted(SRC.rglob("*.java"))[::step]:
        text = path.read_text(encoding="utf-8")
        plain = {fqn for static, fqn in IMPORT.findall(text) if not static}
        if any(fqn.endswith("*") for fqn in plain):
            continue
        used, _ = names(text)
        real = {fqn for fqn in plain if simple(fqn) in used}
        for fqn in plain:
            index.imported[simple(fqn)] -= Counter({fqn: 1})
        added, _ = index.resolve(path, IMPORT.sub(lambda m: m.group(0) if m.group(1) else "", text))
        for fqn in plain:
            index.imported[simple(fqn)][fqn] += 1
        right += len(real & added)
        by_name = {simple(fqn) for fqn in real}
        wrong.update(f for f in added - real if simple(f) in by_name)
        extra.update(f for f in added - real if simple(f) not in by_name)
        left += len(real - added) - sum(simple(f) in by_name for f in added - real)
    total = right + left + sum(wrong.values())
    print("%d imports: %.2f%% right, %d wrong, %d reported instead of added, %d added needlessly"
          % (total, 100.0 * right / max(total, 1), sum(wrong.values()), left, sum(extra.values())))
    for kind, counter in (("wrong", wrong), ("needless", extra)):
        for fqn, n in counter.most_common(5):
            print("  %s x%d  %s" % (kind, n, fqn))


def main(argv):
    if "-h" in argv or "--help" in argv:
        print(__doc__)
    elif argv[:1] == ["--selftest"]:
        selftest(int(argv[1]) if len(argv) > 1 else 1)
    elif argv[:1] == ["--add"] and len(argv) > 2:
        path, wanted = locate(argv[1]), argv[2:]
        if any("." not in fqn for fqn in wanted):
            sys.exit("--add needs full names (java.util.List)")
        text = path.read_text(encoding="utf-8")
        add = set(wanted) - {fqn for _, fqn in IMPORT.findall(text)}
        path.write_text(insert(text, add) if add else text, encoding="utf-8")
        say(path, len(add), [])
    elif argv[:1] == ["--imports"] and len(argv) > 1:
        paths = changed() if argv[1] == "--changed" else [locate(a) for a in argv[1:]]
        index = Index(skip=set(paths))
        for path in paths:
            text = path.read_text(encoding="utf-8")
            add, report = index.resolve(path, text)
            if add:
                path.write_text(insert(text, add), encoding="utf-8")
            if add or report:
                say(path, len(add), report)
        print("%d file(s) looked at" % len(paths))
    elif argv in ([], ["--force"]) and not sys.stdin.isatty():
        write_new(sys.stdin.read(), bool(argv))
    else:
        print(__doc__)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
