#!/usr/bin/env python3
"""Deep static verification of Mixin targets, @Shadow members, descriptors, and @At(target=...) refs via javap.

Complements tools/check_registry.py (which checks mixin config hygiene and Create target names) by resolving
all cached dependency jars (Create, Ponder, Flywheel, Registrate, TaCZ, JEI, Sable, NeoForge/Minecraft) from
the Gradle cache / build/moddev and checking:

Errors:
  mix-target     @Mixin target class not found in the resolved dependency jars (or Sable optional jar if cached)
  mix-member     @Shadow / @Invoker / @Accessor / method="..." name or JVM descriptor missing on target or ancestors
  mix-at-target  @At(target = "L...;name(desc)ret" or "L...;field:type") owner, member, or descriptor not found
  mix-jar        a dependency jar (or javap) needed for verification was not found, so mixins went unchecked (run ./gradlew compileJava)
Warnings:
  mix-remap      a @Mixin targeting a non-Minecraft mod class without `remap = false` (risks runtime refmap failures)

Usage (repo root, standard library only):
    python3 tools/check_mixins.py [--only s] [--changed] [--no-warn]
"""

import glob
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

from _check_common import JAVA, ROOT, cli, rel

NAME = "check_mixins"
PREFIXES = ("mix-",)
MIXIN_DIR = JAVA / "com/more_recipes/even_more_recipes/mixin"

PRIMITIVES = {
    "void": "V", "boolean": "Z", "byte": "B", "short": "S", "char": "C",
    "int": "I", "long": "J", "float": "F", "double": "D",
}


def find_javap():
    exe = shutil.which("javap")
    if exe:
        return exe
    for base in ([os.environ.get("JAVA_HOME")]
                 + glob.glob(os.path.expanduser("~/.gradle/jdks/*/Contents/Home"))
                 + glob.glob(os.path.expanduser("~/.gradle/jdks/*"))):
        if base and Path(base, "bin/javap").exists():
            return str(Path(base, "bin/javap"))
    return None


def find_jars():
    """Return {label: jar_path} for all available dependency jars in Gradle caches / build/moddev."""
    props = (ROOT / "gradle.properties").read_text(encoding="utf-8")

    def prop(k, default="*"):
        m = re.search(rf"^{re.escape(k)}=(\S+)", props, re.M)
        return m.group(1) if m else default

    cache = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1")
    jars = {}

    def pick(label, *patterns):
        for pat in patterns:
            hits = [h for h in glob.glob(pat) if not h.endswith(("-sources.jar", "-javadoc.jar", "-resources.jar"))]
            if hits:
                jars[label] = hits[0]
                return

    cv = prop("create_version")
    nv = prop("neo_version")
    jv = prop("jei_version")
    tv = prop("tacz_file_id")
    sv = prop("sable_version")
    scv = prop("sable_companion_version")

    pick("create", f"{cache}/com.simibubi.create/create-1.21.1/{cv}/*/create-1.21.1-{cv}.jar",
         f"{cache}/com.simibubi.create/create-1.21.1/*/*/create-1.21.1-*.jar")
    pick("ponder", f"{cache}/net.createmod.ponder/ponder-neoforge/*/*/ponder-neoforge-*.jar")
    pick("flywheel", f"{cache}/dev.engine-room.flywheel/flywheel-neoforge-1.21.1/*/*/flywheel-neoforge-1.21.1-*.jar")
    pick("flywheel-api", f"{cache}/dev.engine-room.flywheel/flywheel-neoforge-api-1.21.1/*/*/flywheel-neoforge-api-1.21.1-*.jar")
    pick("registrate", f"{cache}/com.tterrag.registrate/Registrate/*/*/Registrate-*.jar")
    pick("tacz", f"{cache}/curse.maven/timeless-and-classics-zero-*/{tv}/*/timeless-and-classics-zero-*.jar",
         f"{cache}/curse.maven/timeless-and-classics-zero-*/*/*/timeless-and-classics-zero-*.jar")
    pick("jei-common", f"{cache}/mezz.jei/jei-1.21.1-common/{jv}/*/jei-1.21.1-common-{jv}.jar")
    pick("jei-neoforge", f"{cache}/mezz.jei/jei-1.21.1-neoforge/{jv}/*/jei-1.21.1-neoforge-{jv}.jar")
    pick("sable", f"{cache}/dev.ryanhcode.sable/sable-neoforge-1.21.1/{sv}/*/sable-neoforge-1.21.1-{sv}.jar")
    pick("sable-companion", f"{cache}/dev.ryanhcode.sable-companion/sable-companion-common-1.21.1/{scv}/*/sable-companion-common-1.21.1-{scv}.jar")
    pick("neoforge",
         str(ROOT / f"build/moddev/artifacts/neoforge-{nv}.jar"),
         *(glob.glob(str(ROOT / "build/moddev/artifacts/neoforge-*.jar"))),
         os.path.expanduser("~/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"))
    return jars


def split_annotation(text, start):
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


def strip_comments(text):
    text = re.sub(r"/\*.*?\*/", " ", text, flags=re.S)
    return re.sub(r"//[^\n]*", "", text)


def parse_imports(text):
    imports = {}
    star = []
    for m in re.finditer(r"^import\s+(?:static\s+)?([\w.]+)\.(\w+|\*);", text, re.M):
        if m.group(2) == "*":
            star.append(m.group(1))
        else:
            imports[m.group(2)] = m.group(1) + "." + m.group(2)
    return imports, star


def resolve_class_ref(cls, imports, pkg, star, class_index):
    parts = cls.split(".")
    if parts[0] in imports:
        return imports[parts[0]] + "".join("$" + p for p in parts[1:])
    if "." in cls:
        # Could be Outer.Inner in same package or already FQN
        cand = pkg + "." + cls.replace(".", "$")
        if cand.replace(".", "/") + ".class" in class_index:
            return cand
        # Or FQN with nested class (e.g., foo.Bar.Baz)
        return cls
    # Simple name: check java.lang, same package, or wildcard imports
    for base in [pkg] + star + ["java.lang"]:
        cand = base + "." + cls
        if cand.replace(".", "/") + ".class" in class_index:
            return cand
    return pkg + "." + cls


def mixin_info(text, class_index):
    m_pkg = re.search(r"^package\s+([\w.]+);", text, re.M)
    pkg = m_pkg.group(1) if m_pkg else ""
    imports, star = parse_imports(text)
    m = re.search(r"@Mixin\s*\(", text)
    if not m:
        return None
    body = split_annotation(text, m.end() - 1)
    has_remap_false = bool(re.search(r"\bremap\s*=\s*false\b", body))
    targets = []
    for cls in re.findall(r"([\w.]+)\.class", body):
        targets.append(resolve_class_ref(cls, imports, pkg, star, class_index))
    for t in re.findall(r'"([\w.$]+)"', re.sub(r"remap\s*=\s*\w+", "", body)):
        targets.append(t)
    return targets, has_remap_false


JAVAP_CACHE = ROOT / "build" / "check_mixins_javap.json"


def _javap_cache(classpath):
    """{class: (methods, fields, ancestors)} parsed on an earlier run, valid while no jar changed (path, size, mtime)."""
    sig = hashlib.md5("|".join("%s:%d:%d" % (j, os.stat(j).st_size, os.stat(j).st_mtime_ns)
                               for j in classpath.split(os.pathsep) if os.path.exists(j)).encode()).hexdigest()
    try:
        data = json.loads(JAVAP_CACHE.read_text())
        if data.get("sig") == sig:
            return sig, {c: ({m: set(d) for m, d in v[0].items()}, {f: set(d) for f, d in v[1].items()}, v[2])
                         for c, v in data["classes"].items()}
    except (OSError, ValueError, KeyError, IndexError):
        pass
    return sig, {}


def parse_javap(javap, classpath, classes):
    """`javap -p -s` of `classes` -> {cls: (methods_by_name, fields_by_name, ancestors)}. javap costs a JVM start-up per call
    and the jars hardly change, so parsed classes are kept in build/check_mixins_javap.json (dropped when a jar changes)."""
    if not classes:
        return {}
    sig, cache = _javap_cache(classpath)
    missing = {c for c in classes if c not in cache}
    fresh = {}
    if missing:
        fresh = _run_javap(javap, classpath, missing)
        if fresh:
            cache.update(fresh)
            try:
                JAVAP_CACHE.parent.mkdir(parents=True, exist_ok=True)
                JAVAP_CACHE.write_text(json.dumps({"sig": sig, "classes": {
                    c: [{m: sorted(d) for m, d in v[0].items()}, {f: sorted(d) for f, d in v[1].items()}, v[2]]
                    for c, v in cache.items()}}))
            except OSError:
                pass
    return {**{c: cache[c] for c in classes if c in cache}, **fresh}


def _run_javap(javap, classpath, classes):
    """Run `javap -p -s` on `classes` and return {cls: (methods_by_name, fields_by_name, ancestors)}."""
    result = {}
    batch = sorted(classes)
    # Chunk to avoid command-line length overflow
    chunks = [batch[i:i + 80] for i in range(0, len(batch), 80)]
    # Each javap call pays a JVM start-up: run the chunks side by side, then parse them in order.
    with ThreadPoolExecutor(min(len(chunks), os.cpu_count() or 4)) as pool:
        outputs = list(pool.map(lambda chunk: subprocess.run([javap, "-p", "-s", "-cp", classpath] + chunk,
                                                              capture_output=True, text=True), chunks))
    for proc in outputs:
        current = None
        last_kind = None
        last_name = None
        for line in proc.stdout.splitlines():
            m = re.match(
                r'^(?:Compiled from.*|)\s*(?:public |protected |private |abstract |final |static )*'
                r'(?:class|interface|enum|record)\s+([\w.$]+)'
                r'(?:<.*?>)?(?:\s+extends\s+([\w.$<>,? ]+?))?(?:\s+implements\s+([\w.$<>,? ]+?))?\s*\{',
                line,
            )
            if m:
                current = m.group(1)
                ancestors = []
                for grp in (m.group(2), m.group(3)):
                    if grp:
                        for a in re.split(r",\s*(?![^<]*>)", re.sub(r"<.*?>", "", grp)):
                            ancestors.append(a.strip())
                result[current] = ({}, {}, ancestors)
                last_kind = last_name = None
                continue
            if current is None:
                continue
            sm = re.match(r"^\s+descriptor:\s*(\S+)", line)
            if sm and last_name is not None:
                desc = sm.group(1)
                methods, fields, _ = result[current]
                if last_kind == "method":
                    methods.setdefault(last_name, set()).add(desc)
                elif last_kind == "field":
                    fields.setdefault(last_name, set()).add(desc)
                last_kind = last_name = None
                continue
            mm = re.match(r"^\s+(?:[\w<>\[\],.$?@& ]+\s+)?([\w$]+|<init>)\s*\(", line)
            if mm:
                last_kind = "method"
                last_name = mm.group(1)
                result[current][0].setdefault(last_name, set())
                continue
            # Constructors appear as `  public com.foo.Bar(...);` -> matched above? Check without return type
            cm = re.match(r"^\s+(?:public |protected |private )?([\w.$]+)\s*\(", line)
            if cm and cm.group(1) == current:
                last_kind = "method"
                last_name = "<init>"
                result[current][0].setdefault("<init>", set())
                continue
            fm = re.match(r"^\s+[\w<>\[\],.$?@ ]+\s+([\w$]+)\s*(?:=.*)?;\s*$", line)
            if fm:
                last_kind = "field"
                last_name = fm.group(1)
                result[current][1].setdefault(last_name, set())
                continue
            last_kind = last_name = None
    return result


def extract_at_targets(text):
    """Yield (kind, owner_dot_name, member, desc_or_none) for @At(..., target = "...")."""
    for m in re.finditer(r'\btarget\s*=\s*"([^"]+)"', text):
        raw = m.group(1).strip()
        # JVM format: Lpkg/Cls;method(args)ret  or  Lpkg/Cls;field:type
        mm = re.fullmatch(r"L([\w/$]+);(<init>|<clinit>|[\w$]+)(\([^)]*\)\S+)", raw)
        if mm:
            yield "method", mm.group(1).replace("/", "."), mm.group(2), mm.group(3)
            continue
        mf = re.fullmatch(r"L([\w/$]+);([\w$]+):(\S+)", raw)
        if mf:
            yield "field", mf.group(1).replace("/", "."), mf.group(2), mf.group(3)
            continue
        # Soft/partial format without leading L...; (rare)
        mm2 = re.fullmatch(r"([\w.$]+);([\w$]+)(\([^)]*\)\S+)", raw)
        if mm2:
            yield "method", mm2.group(1), mm2.group(2), mm2.group(3)


def extract_mixin_members(text):
    """Yield (kind, name, desc_or_none) for method=..., @Invoker, @Accessor, @Shadow."""
    cleaned = strip_comments(text)
    for m in re.finditer(r"\bmethod\s*=\s*(\{[^}]*\}|\"[^\"]*\")", cleaned):
        for s in re.findall(r'"([^"]*)"', m.group(1)):
            s = s.strip()
            if not s or s.startswith("*"):
                continue
            dm = re.fullmatch(r"([\w$]+|<init>|<clinit>)(\([^)]*\)\S+)", s)
            if dm:
                yield "method", dm.group(1), dm.group(2)
            else:
                name = re.split(r"[(;]", s)[0]
                if name not in ("<init>", "<clinit>"):
                    yield "method", name, None

    for m in re.finditer(
        r"@(Invoker|Accessor)\s*(?:\(\s*(?:value\s*=\s*)?\"([^\"]+)\"[^)]*\))?\s*"
        r"(?:public\s+|protected\s+|private\s+|static\s+|abstract\s+)*"
        r"[\w<>\[\],.?@ ]+?\s+(\w+)\s*\(",
        cleaned,
    ):
        kind, explicit, jname = m.groups()
        name = explicit
        if not name:
            mm = re.match(r"(?:invoke|call|get|set|is)(\w+)", jname)
            name = (mm.group(1)[0].lower() + mm.group(1)[1:]) if mm else jname
        yield kind.lower(), name, None

    # @Shadow fields and methods
    for m in re.finditer(r"@Shadow\b", cleaned):
        pos = m.end()
        # skip optional annotation args like @Shadow(remap = false)
        while pos < len(cleaned) and cleaned[pos].isspace():
            pos += 1
        if pos < len(cleaned) and cleaned[pos] == "(":
            sub = split_annotation(cleaned, pos)
            pos += len(sub) + 2
        # read up to ';' or '{'
        end = len(cleaned)
        for ch in (";", "{"):
            idx = cleaned.find(ch, pos)
            if idx != -1 and idx < end:
                end = idx
        decl = " ".join(cleaned[pos:end].split())
        # strip other annotations like @Final, @Mutable
        decl = re.sub(r"@\w+(?:\([^)]*\))?\s*", "", decl)
        mm = re.search(r"([\w$]+)\s*\([^)]*\)\s*$", decl)
        if mm:
            yield "shadow-method", mm.group(1), None
        else:
            # field: "... type name [= ...]"
            lhs = decl.split("=", 1)[0].strip()
            fm = re.search(r"([\w$]+)$", lhs)
            if fm:
                yield "shadow-field", fm.group(1), None


def run(ctx):
    if not MIXIN_DIR.exists():
        return
    javap = find_javap()
    jars = find_jars()
    for needed in ("create", "ponder", "flywheel", "tacz", "neoforge"):
        if needed not in jars:
            ctx.error("mix-jar", "%s jar not found in Gradle cache; mixins targeting it will not be deep-checked" % needed)

    class_index = {}  # internal name "a/b/C.class" -> jar label
    for label, jpath in jars.items():
        try:
            with zipfile.ZipFile(jpath) as z:
                for name in z.namelist():
                    if name.endswith(".class"):
                        class_index.setdefault(name, label)
        except (OSError, zipfile.BadZipFile):
            pass

    parsed = []
    needed_classes = set()
    for p in sorted(MIXIN_DIR.rglob("*.java")):
        rp = rel(p)
        text = ctx.java_files()[rp]
        info = mixin_info(text, class_index)
        if info is None:
            continue
        targets, has_remap_false = info
        at_refs = list(extract_at_targets(strip_comments(text)))
        members = list(extract_mixin_members(text))
        parsed.append((p, rp, targets, has_remap_false, at_refs, members))
        for t in targets:
            needed_classes.add(t)
        for _, owner, _, _ in at_refs:
            needed_classes.add(owner)

    # Check target existence and remap=false convention
    for p, rp, targets, has_remap_false, _, _ in parsed:
        non_mc = False
        for t in targets:
            if not t.startswith("net.minecraft."):
                non_mc = True
            cfile = t.replace(".", "/") + ".class"
            if class_index and cfile not in class_index:
                # Only report error if the target belongs to a mod whose jar we actually loaded
                prefix_ok = (
                    (t.startswith(("com.simibubi.create.", "net.createmod.")) and "create" in jars and "ponder" in jars)
                    or (t.startswith("dev.engine_room.flywheel.") and "flywheel" in jars)
                    or (t.startswith("com.tacz.") and "tacz" in jars)
                    or (t.startswith("dev.ryanhcode.sable.") and "sable" in jars)
                    or (t.startswith("mezz.jei.") and "jei-common" in jars)
                    or (t.startswith(("net.minecraft.", "net.neoforged.")) and "neoforge" in jars)
                )
                if prefix_ok:
                    ctx.error("mix-target", "mixin target %s not found in cached jars" % t, file=p)
        if non_mc and not has_remap_false and "remap" not in ctx.java_files()[rp]:
            ctx.warn("mix-remap", "%s targets non-Minecraft class without remap = false" % Path(rp).name, file=p)

    if not javap or not jars:
        if not javap:
            ctx.error("mix-jar", "javap not found; member/descriptor checks skipped")
        return

    classpath = os.pathsep.join(jars.values())
    resolvable = {c for c in needed_classes if c.replace(".", "/") + ".class" in class_index}
    known = parse_javap(javap, classpath, resolvable)

    # Expand superclasses/interfaces up to 6 hops (within loaded jars)
    for _ in range(6):
        more = {
            a for _, _, anc in known.values() for a in anc
            if a not in known and a.replace(".", "/") + ".class" in class_index
        }
        if not more:
            break
        known.update(parse_javap(javap, classpath, more))

    def collect_hierarchy(cls, seen=None):
        """Return (methods_dict, fields_dict, complete) across cls and its known ancestors."""
        if seen is None:
            seen = set()
        if cls in seen:
            return {}, {}, True
        seen.add(cls)
        if cls not in known:
            return {}, {}, False
        m, f, anc = known[cls]
        methods = {k: set(v) for k, v in m.items()}
        fields = {k: set(v) for k, v in f.items()}
        complete = True
        for a in anc:
            if a == "java.lang.Object":
                continue
            m2, f2, c2 = collect_hierarchy(a, seen)
            for k, v in m2.items():
                methods.setdefault(k, set()).update(v)
            for k, v in f2.items():
                fields.setdefault(k, set()).update(v)
            complete = complete and c2
        return methods, fields, complete

    for p, rp, targets, _, at_refs, members in parsed:
        # 1. Check @At(target=...) owner/member/descriptor
        for kind, owner, member, desc in at_refs:
            cfile = owner.replace(".", "/") + ".class"
            if cfile not in class_index:
                continue  # JDK or uncached jar (e.g. guava/fastutil)
            methods, fields, complete = collect_hierarchy(owner)
            if not owner in known:
                continue
            if kind == "method":
                if member not in methods:
                    if complete:
                        ctx.error("mix-at-target", "@At target method %s;%s%s not found" % (owner, member, desc), file=p)
                elif desc and methods[member] and desc not in methods[member]:
                    ctx.error("mix-at-target", "@At target descriptor %s;%s%s does not match %s"
                              % (owner, member, desc, sorted(methods[member])), file=p)
            else:
                if member not in fields:
                    if complete:
                        ctx.error("mix-at-target", "@At target field %s;%s:%s not found" % (owner, member, desc), file=p)
                elif desc and fields[member] and desc not in fields[member]:
                    ctx.error("mix-at-target", "@At target field descriptor %s;%s:%s does not match %s"
                              % (owner, member, desc, sorted(fields[member])), file=p)

        # 2. Check @Shadow / @Invoker / @Accessor / method=... on targets
        resolved_targets = [t for t in targets if t in known]
        if not resolved_targets or len(resolved_targets) != len(targets):
            continue
        pooled_methods, pooled_fields, complete = {}, {}, True
        for t in resolved_targets:
            m2, f2, c2 = collect_hierarchy(t)
            for k, v in m2.items():
                pooled_methods.setdefault(k, set()).update(v)
            for k, v in f2.items():
                pooled_fields.setdefault(k, set()).update(v)
            complete = complete and c2

        for kind, name, desc in members:
            if name in ("<init>", "<clinit>"):
                continue
            if kind in ("method", "invoker", "shadow-method"):
                if name not in pooled_methods:
                    if complete:
                        ctx.error("mix-member", "%s '%s' not found on %s" % (kind, name, ", ".join(resolved_targets)), file=p)
                elif desc and pooled_methods[name] and desc not in pooled_methods[name]:
                    ctx.error("mix-member", "descriptor '%s%s' not found on %s (found %s)"
                              % (name, desc, ", ".join(resolved_targets), sorted(pooled_methods[name])), file=p)
            elif kind in ("accessor", "shadow-field"):
                if name not in pooled_fields:
                    if complete:
                        ctx.error("mix-member", "%s '%s' not found on %s" % (kind, name, ", ".join(resolved_targets)), file=p)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
