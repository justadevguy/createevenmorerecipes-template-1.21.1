#!/usr/bin/env python3
"""Plain processing machines from one entry each. Add an entry to MACHINES in machines_table.py (format there), run, done.

    python3 tools/tables/gen_machines.py             (needs Pillow)
    python3 tools/tables/gen_machines.py --art OUT   (a picture of the textures, nothing else)

Writes the registration (workshop/machine/kit/GeneratedMachines.java) and for the plain and Compressed machine textures, models,
blockstates, loot, crafting, processing recipes (recipe/<type>/machines/), tags and lang. When an entry changed it also runs
gen_supercompressed.py (the Supercompressed machine) and gen_machine_ponder.py (the Ponder scenes). A deleted entry removes
everything it wrote (machines_manifest.json).
"""

import json
import re
import subprocess
import sys

from PIL import Image

from tables_common import HERE, Owned, dishes, g, inputs, names, one, parse, results, shown, title, write_text
from machines_table import MACHINES
from pathlib import Path

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MANIFEST = HERE / "machines_manifest.json"
JAVA = g.JAVA / "workshop/machine/kit/GeneratedMachines.java"
TEX = "block/machines/"


def block(owned, name, shape, metal, accent, compressed):
    tex = {"side": g.casing(g.METALS[metal], accent, compressed), "drum": g.ribbed(g.METALS[metal], accent, compressed)}
    for part, img in tex.items():
        g.save_texture("%s%s_%s" % (TEX, name, part), img)
        owned.file(g.ASSETS / ("textures/%s%s_%s.png" % (TEX, name, part)))
    ref = {part: "%s:%s%s_%s" % (g.MOD, TEX, name, part) for part in tex}
    g.write_model("block/%s/block" % name, {
        "parent": "minecraft:block/block", "textures": {**ref, "particle": ref["side"]},
        "elements": [g.box(*b) for b in g.MACHINE_SHAPES[shape]]})
    g.block_item(name)
    g.loot(name)
    g.cube_blockstate(name)
    owned.file(g.ASSETS / ("models/block/%s/block.json" % name), g.ASSETS / ("models/item/%s.json" % name),
               g.ASSETS / ("blockstates/%s.json" % name), g.DATA / ("loot_table/blocks/%s.json" % name))
    owned.tag("minecraft:block/mineable/pickaxe", name)


def crafting(owned, m):
    uid, metal = m["id"], m["metal"]
    mechanism = m.get("mechanism", g.metal_mechanism(metal))
    plate, gear = "#%s:gated/plates/%s" % (g.MOD, metal), g.metal_gear(metal)
    first, second = m["craft"]
    if isinstance(first, list):
        pattern, key = first, {k: one(v) for k, v in second.items()}
    else:
        pattern = ["CTC", "PMP", "CKC"]
        key = {"C": plate, "T": one(first), "P": one(second), "M": one(mechanism), "K": "create:shaft"}
    g.shaped("crafting/machines/" + uid, pattern, key, uid)
    g.shaped("crafting/machines/compressed_" + uid, ["GMG", "SBS", "GSG"],
             {"G": gear, "M": one(mechanism), "S": metal + "_sheet_block", "B": uid}, "compressed_" + uid)
    owned.file(*(g.RECIPES / ("crafting/machines/%s%s.json" % (p, uid)) for p in ("", "compressed_")))


# Row versions ("rows": True): id prefix, shown prefix, casing accent (None: the machine's own), Compressed look
ROWS = (("parallel_", "Parallel ", (190, 60, 50), False), ("routed_", "Routed ", (185, 60, 160), False),
        ("compressed_parallel_", "Compressed Parallel ", (120, 30, 50), True))


def row_machines(owned, m, label):
    """The Parallel, Routed and Compressed Parallel versions: art, lane blocks, crafting, lang (RowKit registers them)."""
    uid, metal = m["id"], m["metal"]
    shape = m["look"][0]
    for prefix, shown_prefix, accent, compressed in ROWS:
        name, lane = prefix + uid, prefix + uid + "_lane"
        block(owned, name, shape, metal, accent, compressed)
        g.write_json(g.ASSETS / ("blockstates/%s.json" % lane), {"variants": {"": {"model": "%s:block/%s/block" % (g.MOD, name)}}})
        owned.file(g.ASSETS / ("blockstates/%s.json" % lane))
        owned.tag("minecraft:block/mineable/pickaxe", lane)
        owned.tag("create:block/non_movable", name)
        owned.tag("create:block/non_movable", lane)
        text = shown_prefix + label
        summary = "Three _%ss_ in one row: each lane has its _own inventory_, and the middle block takes the shaft." % label
        if prefix != "parallel_":
            summary += " Wrench a lane to give it a package route."
        owned.lang({"block.%s.%s" % (g.MOD, name): text, "block.%s.%s" % (g.MOD, lane): text,
                    "block.%s.%s.tooltip.summary" % (g.MOD, name): summary,
                    "%s.info.machine.%s" % (g.MOD, name): "%s works three lanes side by side at %g SU/RPM. Each lane is a whole %s with its "
                    "own slots and tanks%s.%s" % (text, m["stress"] * 3 * {"parallel_": 1, "routed_": 1.5, "compressed_parallel_": 8}[prefix],
                                                  label, ", heated from below" if heated(m) else "",
                                                  "" if prefix == "parallel_" else " A package addressed by a lane's route is opened, "
                                                  "worked and packed again; only recipes without fluids are used for packages.")})
    plate = "#%s:gated/plates/%s" % (g.MOD, metal)
    g.shaped("crafting/machines/parallel_" + uid, ["HHH", "SMS", " C "],
             {"H": uid, "S": plate, "M": "parallel_mechanism", "C": "create:andesite_casing"}, "parallel_" + uid)
    g.shapeless("crafting/machines/routed_" + uid,
                inputs(["parallel_" + uid, "logistics_node", "logistics_mechanism"]), "routed_" + uid)
    g.shaped("crafting/machines/compressed_parallel_" + uid, [" C ", "SXS", " S "],
             {"C": "compressed_" + uid, "S": g.SUPER_LINE[metal] + "_sheet_block", "X": "routed_" + uid}, "compressed_parallel_" + uid)
    owned.file(*(g.RECIPES / ("crafting/machines/%s%s.json" % (row[0], uid)) for row in ROWS))


def heated(m):
    return ".withHeat()" in m["layout"]


def cooled(m):
    return ".withCold()" in m["layout"]


def info(m, known):
    """The JEI text: numbers and recipes come from the entry, so they cannot drift from the code."""
    text = "%s Kinetic (%g SU/RPM, shaft %s)." % (m["info"], m["stress"], "on top, heat from the block below" if heated(m) else "below")
    if cooled(m):
        text = text[:-2] + ", cold from a Cold Plate on any side)."
    lines = m["recipes"] + dishes(m["type"][0])
    if len(lines) <= 6:
        text += " Recipes: %s." % "; ".join("%s into %s" % (" and ".join(shown(i, known) for i in line[1]),
                                                             " and ".join(shown(r, known) for r in line[2]))
                                             for line in lines)
    return text


def java(machines):
    rows = ['    public static final MachineKit.Tiers %s =\n        MachineKit.machine("%s", "%s", MachineLayout.%s, %s, MapColor.%s);'
            % (m["id"].upper(), m["id"], m["type"][0], m["layout"], m["stress"], m.get("map", "METAL")) for m in machines]
    rows += ['    public static final RowKit.Rows %s_ROWS = RowKit.rows(%s, MapColor.%s);'
             % (m["id"].upper(), m["id"].upper(), m.get("map", "METAL")) for m in machines if m.get("rows")]
    imports = """import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.world.level.material.MapColor;

""" if machines else ""
    return """package com.more_recipes.even_more_recipes.workshop.machine.kit;

%s/** Generated by tools/tables/gen_machines.py: never edit by hand, add an entry to tools/tables/machines_table.py instead. */
public final class GeneratedMachines {

%s    private GeneratedMachines() {}

    /** Loading the class registers everything above. */
    public static void init() {}
}
""" % (imports, "".join(r + "\n\n" for r in rows))


def check(m):
    uid = m["id"]
    missing = {"type", "layout", "stress", "look", "metal", "craft", "recipes", "info"} - set(m)
    extra = set(m) - {"id", "type", "layout", "stress", "look", "metal", "craft", "recipes", "info", "name", "mechanism", "map",
                      "advancement", "ponder", "rows", "gate"}
    if missing or extra:
        sys.exit("%s: missing %s, unknown %s" % (uid, sorted(missing), sorted(extra)))
    if m["look"][0] not in g.MACHINE_SHAPES or m["metal"] not in g.METALS:
        sys.exit("%s: shapes are %s; metals %s" % (uid, " ".join(g.MACHINE_SHAPES), " ".join(g.METALS)))
    if not re.match(r"items\(\d+, \d+\)", m["layout"]):
        sys.exit("%s: the layout starts with items(in, out)" % uid)
    fluids = (".withInputTank(" in m["layout"]) + (".withSecondTank(" in m["layout"])
    if re.search(r"SecondTank.*InputTank", m["layout"]):
        sys.exit("%s: .withSecondTank() comes after .withInputTank()" % uid)
    for name, ins, outs, *extra in m["recipes"]:
        extra = extra[0] if extra else {}
        if set(extra) - {"time", "heat", "cold"} or extra.get("heat") not in (None, "heated", "superheated", "ultra") \
                or extra.get("cold") not in (None, "chilled", "frozen", "cryogenic", "absolute"):
            sys.exit("%s/%s: extra has \"time\", \"heat\" (heated superheated ultra) and \"cold\" (chilled frozen cryogenic absolute)" % (uid, name))
        if extra.get("cold") and not cooled(m):
            sys.exit("%s/%s: a recipe with cold needs .withCold() in the layout" % (uid, name))
        if extra.get("heat") and not heated(m):
            sys.exit("%s/%s: a recipe with heat needs .withHeat() in the layout" % (uid, name))
        solid = sum(not isinstance(o, tuple) for o in outs)
        if solid > 4 or len(outs) > 6 or solid > int(re.match(r"items\(\d+, (\d+)", m["layout"]).group(1)):
            sys.exit("%s/%s: at most 4 item results (and no more than output slots), 6 with the fluids" % (uid, name))
        if sum(isinstance(i, tuple) for i in ins) > fluids:
            sys.exit("%s/%s: more fluids than input tanks (.withInputTank(mb), .withSecondTank(mb))" % (uid, name))
    if not m["recipes"] and not dishes(m["type"][0]):
        sys.exit("%s: a machine needs at least one recipe (here, or a dish in foods_table.py)" % uid)


def main():
    if len(sys.argv) == 3 and sys.argv[1] == "--art":
        sheet = Image.new("RGBA", (16 * 4 * len(g.METALS), 16))
        for n, (metal, colour) in enumerate(g.METALS.items()):
            for k, img in enumerate(f(colour, (70, 140, 190), c) for c in (False, True) for f in (g.casing, g.ribbed)):
                sheet.paste(img, (16 * (n * 4 + k), 0))
        sheet.resize((sheet.width * 8, sheet.height * 8), Image.NEAREST).save(sys.argv[2])
        return
    owned = Owned(MANIFEST, __file__, g.TOOLS / "art.py")
    for m in MACHINES:
        check(m)
    labels = {"block.%s.%s" % (g.MOD, m["id"]): m.get("name", title(m["id"])) for m in MACHINES}
    known = {**names(), **labels}
    for m in MACHINES:
        uid, (kind, kind_title), key = m["id"], m["type"], "block.%s.%s" % (g.MOD, m["id"])
        owned.new(uid, m, key)
        shape, accent = m["look"]
        for name, compressed in ((uid, False), ("compressed_" + uid, True)):
            block(owned, name, shape, m["metal"], accent, compressed)
        crafting(owned, m)
        if m.get("rows"):
            row_machines(owned, m, labels[key])
        for name, ins, outs, *extra in m["recipes"]:
            path = "%s/machines/%s" % (kind, name)
            extra = extra[0] if extra else {}
            g.processing(kind, path, inputs(ins), results(outs), time=extra.get("time", 100), heat=None if extra.get("heat") == "ultra" else extra.get("heat"))
            more = {**({"ultra": True} if extra.get("heat") == "ultra" else {}), **({"cold": extra["cold"]} if extra.get("cold") else {})}
            if more:
                file = g.RECIPES / (path + ".json")
                g.write_json(file, {**json.loads(file.read_text()), **more})
            owned.file(g.RECIPES / (path + ".json"))
        owned.lang({key: labels[key], "block.%s.compressed_%s" % (g.MOD, uid): "Compressed " + labels[key],
                    "%s.recipe.%s" % (g.MOD, kind): kind_title, "%s.info.machine.%s" % (g.MOD, uid): info(m, known)})
        if "advancement" in m:
            path, parent, head, text, *frame = m["advancement"]
            owned.lang(g.advancement(path, uid, parent, head, text, frame=frame[0] if frame else "task"))
            owned.file(g.DATA / ("advancement/%s.json" % path))
        # gen_supercompressed.py writes these but never deletes: owned here so that they go with the entry
        sup = "supercompressed_" + uid
        metal = g.SUPER_LINE[m["metal"]]
        owned.file(g.ASSETS / ("models/block/%s/block.json" % sup), g.ASSETS / ("models/item/%s.json" % sup),
                   g.ASSETS / ("blockstates/%s.json" % sup), g.DATA / ("loot_table/blocks/%s.json" % sup),
                   g.RECIPES / ("crafting/%s.json" % sup),
                   *(g.ASSETS / ("textures/block/supercompressed/%s/machines_compressed_%s_%s.png" % (metal, uid, part))
                     for part in ("side", "drum")))
        owned.current["tags"].append(["minecraft:block/mineable/pickaxe", g.ref(sup)])
        owned.current["lang"] += ["block.%s.%s" % (g.MOD, sup), "block.%s.%s.tooltip.summary" % (g.MOD, sup),
                                  "%s.info.supercompressed.%s" % (g.MOD, sup)]
    write_text(JAVA, java(MACHINES))
    changed = owned.changed()
    kept = {k for e in owned.new_entries.values() for k in e["lang"]}
    owned.lang_entries.update({k: v for k, v in known.items() if k in kept and k not in owned.lang_entries})
    gone = owned.finish()
    if changed:
        for script in ("supercompressed/gen_supercompressed.py", "tables/gen_machine_ponder.py"):
            subprocess.run([sys.executable, str(g.TOOLS / script)], check=True)
    print("%d machines, %d removed" % (len(MACHINES), gone))


if __name__ == "__main__":
    main()
