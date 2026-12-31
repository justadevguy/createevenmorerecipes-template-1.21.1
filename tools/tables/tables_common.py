"""Shared by the one-line-each tables in tools/tables/ and tools/multiblocks/multiblocks_table.py.

Specs, the same in every table (a bare id is ours, "ns:id" is kept):
  item input    "plastic_sheet", "4x minecraft:sand", "#c:ingots/iron", "2x #gated/plates/steel" (a bare tag is ours)
  item result   "slag", "4x plastic_bottle", "25% slag", "2x 50% slag"
  fluid         ("minecraft:water", 250) as an input or a result; an input may be a tag: ("#c:creosote", 100)
"""

import hashlib
import importlib.util
import json
import os
import re
import subprocess
import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE.parent)]
import genlib as g  # noqa: E402
import tag_add  # noqa: E402

LANG = g.ASSETS / "lang/en_us.json"
SPEC = re.compile(r"(?:(\d+)x )?(?:(\d+(?:\.\d+)?)% )?(#?[a-z0-9_:/.\-]+)$")
SMALL_WORDS = ("of", "and", "the", "with", "in", "on")


def parse(spec):
    """(count, chance or None, id) of an item spec."""
    m = SPEC.match(spec)
    if not m:
        sys.exit("bad item spec %r (see tools/tables/tables_common.py)" % (spec,))
    name = m.group(3)
    if name.startswith("#") and ":" not in name:
        name = "#%s:%s" % (g.MOD, name[1:])
    return int(m.group(1) or 1), float(m.group(2)) / 100 if m.group(2) else None, name


def one(spec):
    """The ingredient of a crafting key (no count)."""
    count, chance, name = parse(spec)
    if count != 1 or chance is not None:
        sys.exit("%r: a crafting key takes one item or tag, without a count" % spec)
    return name


def inputs(specs):
    out = []
    for spec in specs:
        if isinstance(spec, tuple):
            out.append(g.fluid(*spec))
            continue
        count, chance, name = parse(spec)
        if chance is not None:
            sys.exit("%r: an input has no chance" % spec)
        out += [g.ing(name)] * count
    return out


def results(specs):
    out = []
    for spec in specs:
        if isinstance(spec, tuple):
            out.append(g.fluid_out(*spec))
        else:
            count, chance, name = parse(spec)
            out.append(g.out(name, count, chance))
    return out


def title(name):
    words = name.split(":")[-1].split("/")[-1].split("_")
    return " ".join(w if n and w in SMALL_WORDS else w.capitalize() for n, w in enumerate(words))


def shown(spec, names):
    """A spec in words for a text: "2 Plastic Sheet", "250 mB Water", "Slag (25%)"."""
    if isinstance(spec, tuple):
        name, amount = spec
        path = name.lstrip("#")
        key = "fluid_type.%s.%s" % (g.MOD, path.split(":")[-1])
        return "%s mB %s" % (format(amount, ","), names.get(key) if ":" not in path or path.startswith(g.MOD) else title(path))
    count, chance, name = parse(spec)
    path = name.lstrip("#").split(":")[-1]
    if name.startswith("#"):
        parts = path.split("/")
        word = title(parts[-1])
        if len(parts) > 1:
            word += " " + title(parts[-2][:-1] if parts[-2].endswith("s") else parts[-2])
    else:
        ours = g.ref(name).startswith(g.MOD + ":")
        word = ours and (names.get("item.%s.%s" % (g.MOD, path)) or names.get("block.%s.%s" % (g.MOD, path))) or title(path)
    return ("%d " % count if count > 1 else "") + word + (" (%g%%%%)" % (chance * 100) if chance is not None else "")


def names():
    return json.loads(LANG.read_text(encoding="utf-8"))


def write_text(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    if not path.exists() or path.read_text(encoding="utf-8") != text:
        path.write_text(text, encoding="utf-8")


def ponder():
    """Rewrites the Ponder scenes: a new, changed or removed table line has its scene at once (ponder_tables.py)."""
    subprocess.run([sys.executable, str(HERE / "gen_machine_ponder.py")], check=True)


def fill_marks(path, *blocks):
    """Writes each list of lines between the next `// <table>` and `// </table>` of a Java file."""
    text, left = path.read_text(encoding="utf-8"), iter(blocks)
    text, n = re.subn(r"( *// <table>\n).*?( *// </table>\n)", lambda m: m.group(1) + "".join(r + "\n" for r in next(left)) + m.group(2),
                      text, flags=re.S)
    if n != len(blocks):
        sys.exit("%s needs %d pairs of // <table> ... // </table> marks" % (path.name, len(blocks)))
    write_text(path, text)


# Casing colours of the small table blocks, and how a model facing north turns to each side
METALS = g.METALS
TURN = {"north": {}, "south": {"y": 180}, "east": {"y": 90}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}


def fluid_id(name):
    """The full id of a fluid or "#tag"; a bare one is ours."""
    return "#" + g.ref(name[1:]) if name.startswith("#") else g.ref(name)


def said(name, known):
    """An id or tag in words."""
    ns, path = fluid_id(name).lstrip("#").split(":")
    return next((known[k] for k in ("%s.%s.%s" % (kind, ns, path) for kind in ("block", "fluid_type", "item")) if k in known),
                title(path.split("/")[-1]))


def dishes(kind):
    """The foods of culinary/foods_table.py cooked by a machine of recipe type `kind`, as machine table recipe lines. A dish is
    written there once; gen_foods writes its recipe file, the machine only names it (JEI text, Ponder scene)."""
    sys.path.insert(0, str(g.TOOLS / "culinary"))
    from foods_table import FOODS  # noqa: PLC0415
    out = []
    for name, _, _, recipe, *rest in FOODS:
        made = rest[0].get("block", name) if rest else name
        for n, (which, ins, count, *extra) in enumerate(recipe if isinstance(recipe, list) else [recipe]):
            if which == kind:
                out.append(("%s_%d" % (name, n), ins, ["%dx %s" % (count, made) if count > 1 else made], extra[0] if extra else {}))
    return out


def check_fluid(uid, spec):
    """Stops on a fluid tag nothing fills: the game does not mind one, the block or item would just never take a fluid. Knows our own
    tags and those in the NeoForge and Create jars (no jars yet: no check). `spec`: "ns:id" or "#ns:tag"."""
    if not spec.startswith("#"):
        return
    ns, path = spec[1:].split(":")
    if (g.RES_DATA / ns / "tags/fluid" / (path + ".json")).exists():
        return
    home = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"
    jars = [j for d in ("net.neoforged/neoforge", "com.simibubi.create") for j in home.glob(d + "/**/*.jar") if "sources" not in j.name]
    name = "data/%s/tags/fluid/%s.json" % (ns, path)
    if jars and not any(name in zipfile.ZipFile(j).namelist() for j in jars):
        sys.exit("%s: no fluid is in the tag %s; name the fluid, or a tag that exists (tools/tag_find.py)" % (uid, spec))


TRADERS = ("armorer butcher cartographer cleric farmer fisherman fletcher leatherworker librarian mason shepherd toolsmith weaponsmith "
           "wanderer").split()


def check_trades(uid, trades):
    """The "trades" list of a crop or find: ("farmer", level 1-5, "sells" or "buys", how many, emeralds)."""
    for trade in trades:
        if len(trade) != 5 or trade[0] not in TRADERS or not 1 <= trade[1] <= (2 if trade[0] == "wanderer" else 5) or \
                trade[2] not in ("sells", "buys") or trade[0] == "wanderer" and trade[2] == "buys":
            sys.exit('%s: a trade is ("farmer", level, "sells" or "buys", count, emeralds), or ("wanderer", 1 or 2, "sells", count, emeralds)' % uid)
    return trades


def trade_code(trades, sold, bought):
    """Java lines: `sold` is the item they sell, `bought` the one they buy."""
    return ['        TradeKit.%s("%s", %d, "%s", %d, %d);' % (
        what, who if who == "wanderer" else "minecraft:" + who, level, g.ref(sold if what == "sells" else bought), count, emeralds)
        for who, level, what, count, emeralds in trades]


def trade_words(trades):
    return " ".join("%s %s %d for %d emerald%s." % (
        "The Wandering Trader" if who == "wanderer" else "A level %d %s" % (level, title(who)), what, count, emeralds, "" if emeralds == 1 else "s")
        for who, level, what, count, emeralds in trades)


DOES = {"cure": 1, "omen": 1, "damage": 1, "heal": 1, "burn": 1, "push": 1, "pull": 1, "douse": 0, "effect": 3, "snow": 0, "freeze": 0, "thaw": 0, "warm": 0, "chill": 1, "convert": 3, "fangs": 1, "ward": 1, "guards": 2, "bane": 1, "sense": 1, "lamp": 1, "crush": 1, "air": 0}  # a GearAction and how many numbers it takes


def check_actions(uid, does):
    """The "does" list of a gear item or area device as tuples."""
    does = [d if isinstance(d, tuple) else (d,) for d in does]
    for name, *args in does:
        if DOES.get(name) != len(args):
            sys.exit('%s: bad entry %r in "does" (tools/tables/gear_table.py lists them)' % (uid, (name, *args)))
    return does


def action_code(does):
    code = ""
    for name, *args in does:
        if name == "omen":  # not a GearAction: area devices write it themselves
            sys.exit('"omen" is for area devices')
        if name == "cure":
            args = ['"%s"' % args[0]]
        elif name == "effect":
            args = ['"%s"' % args[0], str(args[1]), str(args[2] - 1)]
        elif name == "convert":
            args = ['"%s"' % args[0], '"%s"' % args[1], "%sf" % args[2]]
        elif name in ("damage", "heal", "bane", "crush"):
            args = ["%sf" % args[0]]
        code += "\n                .does(GearAction.%s(%s))" % (name, ", ".join(map(str, args)))
    return code


def action_words(does, known):
    def one_of(name, *args):
        if name == "cure":
            return "takes off %s" % known.get("effect.%s" % args[0].replace(":", "."), title(args[0].split(":")[-1]))
        if name == "omen":
            return "gives players Bad Omen for %d minutes, of the level of the omen extract in it" % (args[0] // 60)
        if name == "effect":
            what = known.get("effect.%s" % fluid_id(args[0]).replace(":", "."), title(args[0].split(":")[-1]))
            return "gives %s%s for %d seconds" % (what, " " + ("II", "III", "IV", "V")[args[2] - 2] if 1 < args[2] <= 5 else "", args[1])
        if name == "convert":
            return "turns %s into %s" % tuple(said(a, known) for a in args[:2])
        if name in ("fangs", "ward", "bane"):
            return {"fangs": "sends a line of fangs %s blocks long", "ward": "throws back everything within %s blocks and wards you",
                    "bane": "deals %s extra damage to the Court, casters and vexes"}[name] % args[0]
        if name in ("sense", "lamp", "crush"):
            return {"sense": "points out hostile mobs moving within %s blocks, through rock",
                    "lamp": "outlines hostile mobs standing in the dark within %s blocks",
                    "crush": "deals %s extra damage to war machines"}[name] % args[0]
        if name == "guards":
            return "lets out %d bound %s that fight%s for you for %d seconds" % (args[0], "vexes" if args[0] > 1 else "vex", "" if args[0] > 1 else "s", args[1])
        return {"snow": "lays snow", "freeze": "freezes water", "thaw": "melts snow and ice", "warm": "takes the frost off anyone freezing", "air": "fills the lungs with air",
                "damage": "deals %s damage", "chill": "freezes solid for %s seconds", "heal": "heals %s health", "burn": "sets on fire for %s seconds", "push": "pushes away",
                "pull": "pulls closer", "douse": "puts out fires"}[name] % (tuple(args) if name in ("damage", "heal", "burn", "chill") else ())
    return listed([one_of(*d) for d in does])


def listed(parts):
    return ", ".join(parts[:-1]) + " and " + parts[-1] if len(parts) > 1 else "".join(parts)


def colours(ramp):
    """("2E3A34", ...) as RGB tuples."""
    if len(ramp) < 2 or not all(re.fullmatch("[0-9A-Fa-f]{6}", c) for c in ramp):
        sys.exit("%r: a ramp is 2 or more RRGGBB colours, dark to light" % (ramp,))
    return [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in ramp]


def stops(ramp):
    """[(0.0, rgb), ..., (1.0, rgb)], the form the older recolouring functions take."""
    rgb = colours(ramp)
    return [(n / (len(rgb) - 1), c) for n, c in enumerate(rgb)]


def load(rel):
    """An older generator as a module, to reuse its functions (its main() does not run)."""
    spec = importlib.util.spec_from_file_location(Path(rel).stem + "_reused", g.TOOLS / rel)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def files_named(pattern):
    """Every asset and data file with a file or folder name that fully matches the regex (extension left out)."""
    out, name = [], re.compile(pattern)
    for root in (g.ASSETS, g.DATA):
        for folder, dirs, files in os.walk(root):
            for d in [d for d in dirs if name.fullmatch(d)]:
                out += [p for p in sorted((Path(folder) / d).rglob("*")) if p.is_file()]
                dirs.remove(d)
            out += [Path(folder) / f for f in files if name.fullmatch(f.split(".")[0])]
    return sorted(out)


def check_keys(entry, needed, optional):
    if needed - set(entry) or set(entry) - needed - optional - {"gate"}:  # "gate": check_gates reads it
        sys.exit("%s: missing %s, unknown %s" % (entry.get("id"), sorted(needed - set(entry)), sorted(set(entry) - needed - optional)))


def own_super(owned, uid, metal, textures):
    """gen_supercompressed.py writes the Supercompressed files of `compressed_<uid>` but never deletes: a table line owns them, so
    that they go with it. `textures`: the file names it writes under textures/block/supercompressed/<line>/."""
    sup = "supercompressed_" + uid
    line = g.SUPER_LINE[metal]
    owned.file(g.ASSETS / ("models/block/%s/block.json" % sup), g.ASSETS / ("models/item/%s.json" % sup),
               g.ASSETS / ("blockstates/%s.json" % sup), g.DATA / ("loot_table/blocks/%s.json" % sup),
               g.RECIPES / ("crafting/%s.json" % sup),
               *(g.ASSETS / ("textures/block/supercompressed/%s/%s.png" % (line, t)) for t in textures))
    owned.tag("minecraft:block/mineable/pickaxe", sup)
    keys = ["block.%s.%s" % (g.MOD, sup), "block.%s.%s.tooltip.summary" % (g.MOD, sup), "%s.info.supercompressed.%s" % (g.MOD, sup)]
    owned.current["lang"] += keys
    known = names()
    owned.lang_entries.update({k: known[k] for k in keys if k in known})  # an unchanged run keeps what that generator wrote


def frozen(x):
    """A manifest value as something hashable."""
    return tuple(map(frozen, x)) if isinstance(x, list) else x


class Owned:
    """What each line of a table wrote, kept in a manifest beside it, so a deleted or renamed line takes its files, tag entries
    and lang keys along. Use: new(id, line) per line, then file() / tag() / lang(), then finish()."""

    def __init__(self, manifest, *sources):
        self.manifest = manifest
        self.old = json.loads(manifest.read_text()) if manifest.exists() else {}
        self.sources = b"".join(Path(s).read_bytes() for s in (__file__, *sources))
        self.new_entries, self.lang_entries, self.current = {}, {}, None
        self.paths = set()  # recipes written so far (recipe_lines.py)

    def new(self, name, line, key):
        """Starts a line. `key`: its lang key, which must not exist yet when the line is new (None: it has no name)."""
        if not re.fullmatch(r"[a-z][a-z0-9_]*", name):
            sys.exit("%r: ids are lowercase with underscores" % name)
        if name in self.new_entries:
            sys.exit("%s is listed twice" % name)
        if name not in self.old and key in names():
            sys.exit("%s already exists in the mod (%s); pick another id" % (name, key))
        digest = hashlib.sha1(repr(line).encode() + self.sources).hexdigest()[:12]
        self.current = self.new_entries[name] = {"hash": digest, "files": [], "tags": [], "lang": []}

    def file(self, *paths):
        self.current["files"] += [str(Path(p).relative_to(g.ROOT)) for p in paths]

    def tag(self, path, name):
        self.current["tags"].append([path, g.ref(name)])

    def json(self, path, container, name, value=None):
        """One entry of a shared JSON file: `name` in the list `container`, or `name: value` in the dict. Goes when the line goes."""
        data = json.loads(path.read_text(encoding="utf-8"))
        if isinstance(data[container], list):
            if name not in data[container]:
                data[container].append(name)
        else:
            data[container][name] = value
        g.write_json(path, data)
        self.current.setdefault("json", []).append([str(path.relative_to(g.ROOT)), container, name])

    def lang(self, entries):
        entries = {k: re.sub(r"(?<!%)%(?![%sd0-9])", "%%", v) for k, v in entries.items()}  # the game formats them: a percent sign is %%
        self.current["lang"] += list(entries)
        self.lang_entries.update(entries)

    def changed(self):
        """True when a line was added, edited or removed since the last run (or the generator itself changed)."""
        return {k: v["hash"] for k, v in self.old.items()} != {k: v["hash"] for k, v in self.new_entries.items()}

    def finish(self):
        def every(entries, field):
            return {frozen(x) for e in entries.values() for x in e.get(field, ())}
        for f in every(self.old, "files") - every(self.new_entries, "files"):
            path = g.ROOT / f
            path.unlink(missing_ok=True)
            folder = path.parent
            while folder.is_dir() and not any(folder.iterdir()):
                folder.rmdir()
                folder = folder.parent
        for path, container, name in every(self.old, "json") - every(self.new_entries, "json"):
            data = json.loads((g.ROOT / path).read_text(encoding="utf-8"))
            if isinstance(data[container], list):
                data[container] = [n for n in data[container] if frozen(n) != name]
            else:
                data[container].pop(name, None)
            g.write_json(g.ROOT / path, data)
        wanted = every(self.new_entries, "tags")
        for path, name in sorted(every(self.old, "tags") - wanted):
            target = g._tag_path(path)
            tag_add.main(["--rm", str(target), name])
            if not json.loads(target.read_text(encoding="utf-8"))["values"]:
                target.unlink()
        for path in sorted({p for p, _ in wanted}):
            g.tag(path, sorted(n for p, n in wanted if p == path))
        g.lang(self.lang_entries, remove=sorted(every(self.old, "lang") - set(self.lang_entries)))
        gone = len(set(self.old) - set(self.new_entries))
        if self.new_entries:
            self.manifest.write_text(json.dumps(self.new_entries, indent=1) + "\n")
        else:
            self.manifest.unlink(missing_ok=True)
        return gone
