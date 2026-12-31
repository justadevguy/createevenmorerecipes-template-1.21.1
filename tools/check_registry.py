#!/usr/bin/env python3
"""Checks Java registration and the mixin config against the assets and the Create jar.

Usage (repo root, standard library only):  python3 tools/check_registry.py [--deep] [--only s] [--changed] [--no-warn]

Errors:
  mixin-config   a class in createevenmorerecipes.mixins.json with no file, a file under mixin/ that is not listed or
                 has no @Mixin (helper classes must not live in the mixin package), a client class listed as common,
                 a duplicate entry
  mixin-target   a `@Mixin(X.class)` / `targets = "..."` Create class that is not in the Create jar (a wrong target
                 crashes on class load: defaultRequire is 1)
  mixin-member   (--deep, javap) a `method = "..."`, @Invoker / @Accessor / @Shadow name that the target class (or
                 any of its Create ancestors) does not declare
  reg-duplicate  one literal id registered twice on the same DeferredRegister field, in one file or in two (two update
                 holders both claiming `cast_iron_fence` on BLOCKS crash the boot with a duplicate registration; only
                 literal ids on a qualified UPPER_CASE field are seen, ids built by helpers such as `machine("x")` are not)
  reg-assets     an id registered with a literal on an ITEMS / BLOCKS register that has no item model / blockstate
Warnings:
  mixin-client   a common mixin that imports client-only classes

Stale blockstates and item models: the smoke test everyAssetHasItsBlockOrItem, which knows every registered id.

Deliberate exceptions: tools/check_allow.json. Create's jar is found in the Gradle cache (version from
gradle.properties); without it the target checks are skipped with a warning.
"""

import glob
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

from _check_common import ASSETS, JAVA, MOD, RES, ROOT, cli, rel

NAME = "check_registry"
PREFIXES = ("mixin-", "reg-")  # finding ids this check emits (stale-allowlist detection)
MIXIN_DIR = JAVA / "com/more_recipes/even_more_recipes/mixin"
MIXIN_PKG = "com.more_recipes.even_more_recipes.mixin"

# Blocks / items registered with a literal id that deliberately have no blockstate / item model.
REG_SKIP = {"colorful_block", "transparent_floor"}  # MDK template leftovers


def create_jar():
    props = (ROOT / "gradle.properties").read_text()
    m = re.search(r"^create_version=(\S+)", props, re.M)
    pattern = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1/com.simibubi.create/create-1.21.1/%s/*/create-1.21.1-%s.jar"
                                 % (m.group(1) if m else "*", m.group(1) if m else "*"))
    jars = glob.glob(pattern)
    return jars[0] if jars else None


def find_javap():
    exe = shutil.which("javap")
    if exe:
        return exe
    for base in [os.environ.get("JAVA_HOME")] + glob.glob(os.path.expanduser("~/.gradle/jdks/*/Contents/Home")) \
            + glob.glob(os.path.expanduser("~/.gradle/jdks/*")):
        if base and Path(base, "bin/javap").exists():
            return str(Path(base, "bin/javap"))
    return None


def split_annotation(text, start):
    """Text inside the parentheses of the annotation whose '(' is at `start` (balanced)."""
    depth, i = 0, start
    while i < len(text):
        if text[i] == "(":
            depth += 1
        elif text[i] == ")":
            depth -= 1
            if depth == 0:
                return text[start + 1:i]
        i += 1
    return ""


def mixin_targets(text):
    """[fully qualified binary class names] named by the file's @Mixin annotation."""
    imports = {}
    for m in re.finditer(r"^import\s+(?:static\s+)?([\w.]+)\.(\w+);", text, re.M):
        imports[m.group(2)] = m.group(1) + "." + m.group(2)
    m = re.search(r"@Mixin\s*\(", text)
    if not m:
        return None
    body = split_annotation(text, m.end() - 1)
    out = []
    for cls in re.findall(r"([\w.]+)\.class", body):
        parts = cls.split(".")
        if parts[0] in imports:
            out.append(imports[parts[0]] + "".join("$" + p for p in parts[1:]))
        else:
            out.append(cls)  # same package or already qualified
    for t in re.findall(r'"([\w.$]+)"', re.sub(r"remap\s*=\s*\w+", "", body)):
        out.append(t)
    return out


def check_mixin_config(ctx, jar_classes):
    cfg_path = RES / "createevenmorerecipes.mixins.json"
    cfg = ctx.load(cfg_path) or {}
    listed = {"common": cfg.get("mixins", []), "client": cfg.get("client", []), "server": cfg.get("server", [])}
    seen = set()
    all_listed = []
    for side, names in listed.items():
        for name in names:
            if name in seen:
                ctx.error("mixin-config", "%s listed twice" % name, file=cfg_path)
            seen.add(name)
            all_listed.append((side, name))
    on_disk = {}
    for p in MIXIN_DIR.rglob("*.java"):
        on_disk[p.relative_to(MIXIN_DIR).with_suffix("").as_posix().replace("/", ".")] = p
    for side, name in all_listed:
        if name not in on_disk:
            ctx.error("mixin-config", "%s is listed in the mixin config but has no file" % name, file=cfg_path)
    targets = {}
    for name, p in sorted(on_disk.items()):
        text = ctx.java_files()[rel(p)]
        tg = mixin_targets(text)
        if tg is None:
            ctx.error("mixin-config", "%s has no @Mixin: helper classes must not live in the mixin package" % name, file=p)
            continue
        targets[name] = (p, text, tg)
        if name not in seen:
            ctx.error("mixin-config", "%s is not listed in the mixin config (it is silently not applied)" % name, file=p)
        side = next((s for s, n in all_listed if n == name), None)
        if side == "common" and re.search(r"import\s+(net\.minecraft\.client|com\.mojang\.blaze3d|dev\.engine_room\.flywheel\.lib\.visual)", text):
            ctx.warn("mixin-client", "%s is a common mixin but imports client-only classes (a dedicated server crashes)" % name, file=p)
        if name.startswith("client.") and side != "client":
            ctx.error("mixin-config", "%s is in mixin/client/ but not listed under \"client\"" % name, file=p)
    if jar_classes is not None:
        for name, (p, text, tg) in targets.items():
            for cls in tg:
                if cls.startswith(("com.simibubi.create", "net.createmod")) and cls.replace(".", "/") + ".class" not in jar_classes:
                    ctx.error("mixin-target", "%s targets %s, which is not in the Create jar" % (name, cls), file=p)
    return targets


def javap_members(javap, jar, classes):
    """{class: (set of member names, [ancestor class names])} for the given binary class names."""
    result = {}
    if not classes:
        return result
    proc = subprocess.run([javap, "-p", "-cp", jar] + sorted(classes), capture_output=True, text=True)
    current = None
    for line in proc.stdout.splitlines():
        m = re.match(r'^(?:Compiled from.*|)\s*(?:public |protected |private |abstract |final |static )*(?:class|interface|enum|record)\s+([\w.$]+)'
                     r'(?:<.*?>)?(?:\s+extends\s+([\w.$<>,? ]+?))?(?:\s+implements\s+([\w.$<>,? ]+?))?\s*\{', line)
        if m:
            current = m.group(1)
            ancestors = []
            for grp in (m.group(2), m.group(3)):
                if grp:
                    for a in re.split(r",\s*(?![^<]*>)", re.sub(r"<.*?>", "", grp)):
                        ancestors.append(a.strip())
            result[current] = (set(), ancestors)
            continue
        if current is None:
            continue
        mm = re.match(r"^\s+(?:[\w<>\[\],.$? ]+\s+)?([\w$]+|<init>)\s*\(", line) or re.match(r"^\s+[\w<>\[\],.$? ]+\s+([\w$]+);\s*$", line)
        if mm:
            result[current][0].add(mm.group(1))
    return result


def member_names(text):
    """[(kind, name)] a mixin file expects on its target."""
    out = []
    for m in re.finditer(r"\bmethod\s*=\s*(\{[^}]*\}|\"[^\"]*\")", text):
        for s in re.findall(r'"([^"]*)"', m.group(1)):
            name = re.split(r"[(;]", s.lstrip("L") if False else s)[0]
            if name and name not in ("<init>", "<clinit>") and not name.startswith("*"):
                out.append(("method", name))
    for m in re.finditer(r"@(Invoker|Accessor)\s*(?:\(\s*(?:value\s*=\s*)?\"([^\"]+)\"[^)]*\))?\s*(?:public\s+|static\s+|abstract\s+)*[\w<>\[\],.? ]+?\s+(\w+)\s*\(", text):
        kind, explicit, jname = m.groups()
        name = explicit
        if not name:
            mm = re.match(r"(?:invoke|call|get|set|is)(\w+)", jname)
            name = (mm.group(1)[0].lower() + mm.group(1)[1:]) if mm else jname
        out.append((kind.lower(), name))
    return out


def check_deep(ctx, targets, jar):
    javap = find_javap()
    if not javap:
        ctx.warn("mixin-member", "javap not found (set JAVA_HOME): --deep member checks skipped")
        return
    classes = set()
    for name, (p, text, tg) in targets.items():
        for cls in tg:
            if cls.startswith("com.simibubi.create"):
                classes.add(cls)
    known = javap_members(javap, jar, classes)
    for _ in range(4):  # follow Create ancestors a few levels
        more = {a for _, anc in known.values() for a in anc if a.startswith("com.simibubi.create") and a not in known}
        if not more:
            break
        known.update(javap_members(javap, jar, more))

    def all_members(cls, depth=0):
        """(names, complete): complete is False when an ancestor lives outside the Create jar."""
        if cls not in known:
            return set(), False
        names, anc = known[cls]
        names, complete = set(names), True
        for a in anc:
            n2, c2 = all_members(a, depth + 1)
            names |= n2
            complete = complete and c2
        return names, complete

    for name, (p, text, tg) in sorted(targets.items()):
        create_targets = [t for t in tg if t.startswith("com.simibubi.create") and t in known]
        if not create_targets or len(create_targets) != len(tg):
            continue  # unresolved or foreign target: nothing to compare against
        pooled, complete = set(), True
        for t in create_targets:
            n, c = all_members(t)
            pooled |= n
            complete = complete and c
        for kind, member in member_names(text):
            if member not in pooled and member != "<init>" and complete:
                ctx.error("mixin-member", "%s: %s '%s' not found on %s (javap)" % (name, kind, member, ", ".join(create_targets)), file=p)


def check_registrations(ctx):
    """Literal-id registrations on ITEMS / BLOCKS DeferredRegisters, and duplicates per register field."""
    pat = re.compile(r'\b([A-Za-z_][\w.]*)\.(register\w*)\(\s*"([a-z0-9_]+)"\s*[,)]')
    seen = {}
    first_file = {}  # (field, ident) -> the first file that registered it
    produced = set()
    for path, text in ctx.java_files().items():
        for m in pat.finditer(text):
            receiver, method, ident = m.groups()
            field = receiver.split(".")[-1]
            key = (path, field, ident)
            if key in seen and field.isupper():
                ctx.error("reg-duplicate", "%s registered twice on %s in this file" % (ident, field), file=path)
            seen.setdefault(key, path)
            if field.isupper() and (field, ident) not in first_file:
                first_file[(field, ident)] = path
            elif field.isupper() and first_file[(field, ident)] != path:
                ctx.error("reg-duplicate", "%s is registered on %s here and in %s" % (ident, field, Path(first_file[(field, ident)]).name), file=path)
            produced.add(ident)
            if field.endswith("ITEMS") and ident not in REG_SKIP and "Component" not in method:
                if ident not in ctx.item_models():
                    ctx.error("reg-assets", "item %s is registered but has no models/item/%s.json" % (ident, ident), file=path)
            elif field.endswith("BLOCKS") and ident not in REG_SKIP:
                if ident not in ctx.blockstates():
                    ctx.error("reg-assets", "block %s is registered but has no blockstates/%s.json" % (ident, ident), file=path)
    for ident, path in ctx.kit_blocks().items():
        produced.add(ident)
        for field in ("BLOCKS", "ITEMS"):
            if (field, ident) in first_file:
                ctx.error("reg-duplicate", "%s is a BlockKit block and is registered on %s in %s" % (
                    ident, field, Path(first_file[(field, ident)]).name), file=path)
        if ident not in ctx.blockstates() or ident not in ctx.item_models():
            ctx.error("reg-assets", "BlockKit block %s has no blockstate or item model" % ident, file=path)
    return produced


def run(ctx, deep=None):
    deep = ("--deep" in sys.argv) if deep is None else deep
    jar = create_jar()
    jar_classes = None
    if jar:
        with zipfile.ZipFile(jar) as z:
            jar_classes = set(z.namelist())
    else:
        ctx.error("mixin-target", "Create jar not found in the Gradle cache: target checks skipped (run ./gradlew compileJava)")
    targets = check_mixin_config(ctx, jar_classes)
    if deep and jar:
        check_deep(ctx, targets, jar)
    check_registrations(ctx)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
