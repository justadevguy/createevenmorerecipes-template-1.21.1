#!/usr/bin/env python3
"""Fluid Expansion F11b: Poured Concrete (16 colours), Reinforced Concrete and the Concrete Barrier. Never hand-edit.

Usage (from the repo root, needs Pillow and the client jar in the Gradle cache):

    python3 tools/fluids/gen_concrete.py

Blocks: 17 families x4 (16 poured colours + reinforced_concrete; block, stairs, slab, wall) = 68, plus
concrete_barrier and concrete_barrier_striped = 70 blocks.
Writes: textures/block/concrete/, models, blockstates, item models, loot tables, tag appends (mineable/pickaxe, walls,
stairs, slabs), tags/item/poured_concrete.json, the Formwork lang keys (updated in place) and the new block names
(appended as one block), recipes in recipe/crafting/concrete/ and recipe/stonecutting/concrete/.
The Java mirror is fluids/decor/ConcreteDecor.java. Deterministic (hash noise); a rerun leaves git status clean.
"""

import hashlib
import json
import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import ASSETS, CLIENT_JAR, ROOT, box, minecraft_texture, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MOD = "createevenmorerecipes"
DATA = ROOT / "src/main/resources/data" / MOD
RECIPES = DATA / "recipe"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"

COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
           "blue", "brown", "green", "red", "black"]
SUFFIX = ("", "_stairs", "_slab", "_wall")
POURED = ["%s_poured_concrete" % c for c in COLOURS]
FAMILIES = POURED + ["reinforced_concrete"]
BARRIERS = ["concrete_barrier", "concrete_barrier_striped"]
ALL_IDS = [f + s for f in FAMILIES for s in SUFFIX] + BARRIERS


def title(c):
    return " ".join(w.capitalize() for w in c.split("_"))


NAMES = {}
for f in FAMILIES:
    stem = "Reinforced Concrete" if f == "reinforced_concrete" else title(f.replace("_poured_concrete", "")) + " Poured Concrete"
    NAMES[f], NAMES[f + "_stairs"], NAMES[f + "_slab"], NAMES[f + "_wall"] = stem, stem + " Stairs", stem + " Slab", stem + " Wall"
NAMES["concrete_barrier"] = "Concrete Barrier"
NAMES["concrete_barrier_striped"] = "Hazard Concrete Barrier"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def noise(x, y, seed):
    return hashlib.sha256(("%d|%d|%s" % (x, y, seed)).encode()).digest()[0] / 255.0


def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c[:3]) + (255,)


def tex(name):
    return "%s:block/concrete/%s" % (MOD, name)


# ---- Textures ---------------------------------------------------------------------------------------------------------

def poured(colour):
    """Vanilla concrete pulled toward its mean (smoother), with formwork board seams and two tie holes."""
    src = minecraft_texture("block/%s_concrete" % colour).convert("RGBA")
    px = src.load()
    pix = [px[x, y][:3] for y in range(16) for x in range(16)]
    mean = tuple(sum(p[i] for p in pix) / len(pix) for i in range(3))
    out = Image.new("RGBA", (16, 16))
    o = out.load()
    for y in range(16):
        for x in range(16):
            c = tuple(mean[i] * 0.78 + px[x, y][i] * 0.22 for i in range(3))
            f = 1.0 + (noise(x, y, colour) - 0.5) * 0.03
            if y % 8 == 0:
                f *= 0.93
            elif y % 8 == 1:
                f *= 1.03
            if x == 0:
                f *= 0.96
            if (x, y) in ((4, 4), (12, 12)):
                f *= 0.8
            elif (x, y) in ((3, 4), (5, 4), (4, 3), (4, 5), (11, 12), (13, 12), (12, 11), (12, 13)):
                f *= 0.95
            o[x, y] = shade(c, f)
    return out


def reinforced():
    out = Image.new("RGBA", (16, 16))
    o = out.load()
    base = (126, 127, 124)
    for y in range(16):
        for x in range(16):
            f = 1.0 + (noise(x, y, "rc") - 0.5) * 0.08
            if y % 8 == 0:
                f *= 0.94
            if x == 0:
                f *= 0.96
            o[x, y] = shade(base, f)
    for cx, cy in ((3, 3), (11, 3), (3, 11), (11, 11)):
        for dx in range(2):
            for dy in range(2):
                o[cx + dx, cy + dy] = (74, 52, 44, 255)
        o[cx, cy] = (150, 96, 70, 255)
        o[cx - 1, cy + 1] = shade(base, 0.82)
        o[cx + 2, cy] = shade(base, 0.82)
    return out


def barrier(striped):
    out = Image.new("RGBA", (16, 16))
    o = out.load()
    base = (132, 133, 130)
    for y in range(16):
        for x in range(16):
            f = 1.0 + (noise(x, y, "cb%d" % striped) - 0.5) * 0.06
            c = base
            if striped:
                c = (232, 190, 28) if ((x + y) // 4) % 2 == 0 else (34, 34, 36)
            o[x, y] = shade(c, f)
    return out


def textures():
    for c in COLOURS:
        save_texture("block/concrete/%s_poured_concrete" % c, poured(c))
    save_texture("block/concrete/reinforced_concrete", reinforced())
    save_texture("block/concrete/concrete_barrier", barrier(False))
    save_texture("block/concrete/concrete_barrier_striped", barrier(True))


# ---- Models, blockstates, items, loot ---------------------------------------------------------------------------------

def bs(name, obj):
    write_json(ASSETS / "blockstates" / (name + ".json"), obj)


def item_model(name, parent):
    write_json(ASSETS / "models/item" / (name + ".json"), {"parent": parent})


def loot(block_id, double_slab=False):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}
    pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry]}
    if double_slab:
        entry["functions"] = [
            {"function": "minecraft:set_count", "add": False, "count": 2.0, "conditions": [{
                "condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block_id),
                "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    else:
        pool["conditions"] = [{"condition": "minecraft:survives_explosion"}]
    write_json(DATA / "loot_table/blocks" / (block_id + ".json"),
               {"type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)})


def vanilla_state(name):
    with zipfile.ZipFile(CLIENT_JAR) as z:
        return json.loads(z.read("assets/minecraft/blockstates/%s.json" % name))


def retarget(node, old, new):
    if isinstance(node, dict):
        return {k: retarget(v, old, new) for k, v in node.items()}
    if isinstance(node, list):
        return [retarget(v, old, new) for v in node]
    if isinstance(node, str):
        return node.replace("minecraft:block/" + old, "%s:block/%s" % (MOD, new))
    return node


def models():
    stairs_vs, wall_bs = vanilla_state("oak_stairs"), vanilla_state("cobblestone_wall")
    for base in FAMILIES:
        st, sl, wl = base + "_stairs", base + "_slab", base + "_wall"
        t = tex(base)
        write_model("block/" + base, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
        bs(base, {"variants": {"": {"model": "%s:block/%s" % (MOD, base)}}})
        item_model(base, "%s:block/%s" % (MOD, base))
        loot(base)
        side = {"bottom": t, "top": t, "side": t}
        for name, suffixes in ((st, (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs"))),
                               (sl, (("", "slab"), ("_top", "slab_top")))):
            for suffix, parent in suffixes:
                write_model("block/" + name + suffix, {"parent": "minecraft:block/" + parent, "textures": side})
        bs(st, retarget(stairs_vs, "oak_stairs", st))
        item_model(st, "%s:block/%s" % (MOD, st))
        loot(st)
        bs(sl, {"variants": {"type=bottom": {"model": "%s:block/%s" % (MOD, sl)},
                             "type=top": {"model": "%s:block/%s_top" % (MOD, sl)},
                             "type=double": {"model": "%s:block/%s" % (MOD, base)}}})
        item_model(sl, "%s:block/%s" % (MOD, sl))
        loot(sl, double_slab=True)
        for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                               ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
            write_model("block/" + wl + suffix, {"parent": "minecraft:block/" + parent, "textures": {"wall": t}})
        bs(wl, retarget(wall_bs, "cobblestone_wall", wl))
        item_model(wl, "%s:block/%s_inventory" % (MOD, wl))
        loot(wl)
    # Jersey barrier along the z axis (facing north / south); east / west rotate it
    for b in BARRIERS:
        write_model("block/" + b, {"textures": {"all": tex(b), "particle": tex(b)}, "elements": [
            box((2, 0, 0), (14, 4, 16), "#all"), box((4, 4, 0), (12, 8, 16), "#all"),
            box((5, 8, 0), (11, 14, 16), "#all")]})
        bs(b, {"variants": {"facing=north": {"model": "%s:block/%s" % (MOD, b)},
                            "facing=south": {"model": "%s:block/%s" % (MOD, b)},
                            "facing=east": {"model": "%s:block/%s" % (MOD, b), "y": 90},
                            "facing=west": {"model": "%s:block/%s" % (MOD, b), "y": 90}}})
        item_model(b, "%s:block/%s" % (MOD, b))
        loot(b)


# ---- Tags and lang ----------------------------------------------------------------------------------------------------

def tag_append(path, ids):
    obj = json.loads(path.read_text())
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def tags():
    m = lambda i: "%s:%s" % (MOD, i)
    tag_append(MC_TAGS / "mineable/pickaxe.json", [m(i) for i in ALL_IDS])
    tag_append(MC_TAGS / "walls.json", [m(f + "_wall") for f in FAMILIES])
    tag_append(MC_TAGS / "stairs.json", [m(f + "_stairs") for f in FAMILIES])
    tag_append(MC_TAGS / "slabs.json", [m(f + "_slab") for f in FAMILIES])
    write_json(DATA / "tags/item/poured_concrete.json", {"values": [m(i) for i in POURED]})


FORMWORK = {
    "block.%s.formwork.tooltip.summary" % MOD: "A wooden mould. Fill it with _250 mB of Liquid Concrete_ and it sets into Poured Concrete after 600 ticks.",
    "block.%s.formwork.tooltip.condition1" % MOD: "Dye in its slot",
    "block.%s.formwork.tooltip.behaviour1" % MOD: "The concrete takes the dye's colour and the dye is used up. Without a dye you get light gray Poured Concrete. Right-click with a dye to load it, with an empty hand to take it back.",
    "block.%s.formwork.tooltip.condition2" % MOD: "Steel Rod or Rebar in its slot",
    "block.%s.formwork.tooltip.behaviour2" % MOD: "The pour becomes Reinforced Concrete and the rod is used up; the dye is ignored. Right-click with a Steel Rod or Rebar to load it.",
    "%s.formwork.no_dye" % MOD: "No dye: light gray",
    "%s.formwork.no_rebar" % MOD: "No rebar",
    "%s.formwork.rebar" % MOD: "Rebar: %s (Reinforced Concrete)",
    "%s.info.fluids.formwork" % MOD: "Fill a Formwork with 250 mB of Liquid Concrete from a Concrete Mixer (pipe, Spout or a fluid container). After 600 ticks it turns into light gray Poured Concrete, or into the colour of the dye in its slot (the dye is used up). A Steel Rod or a Rebar (Industry IV Rebar Mill, 4 per Steel Ingot) in the rebar slot makes Reinforced Concrete instead (it is used up, blast resistance 1200). Right-click with a dye, rod or rebar to load it, empty-handed to take both back. A funnel or Mechanical Arm can load them.",
}


def lang():
    """Existing keys are updated in place; missing keys (new Formwork keys, block names) are appended as one block."""
    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    wanted = {}
    for k, v in FORMWORK.items():
        wanted['"%s"' % k] = '  "%s": %s' % (k, json.dumps(v, ensure_ascii=False))
    for i in ALL_IDS:
        wanted['"block.%s.%s"' % (MOD, i)] = '  "block.%s.%s": "%s"' % (MOD, i, NAMES[i])
    body, seen = [], set()
    for l in lines[:-1]:
        key = l.split(":")[0].strip()
        if key in wanted:
            seen.add(key)
            l = wanted[key] + ("," if l.rstrip().endswith(",") else "")
        body.append(l)
    missing = [line for key, line in wanted.items() if key not in seen]
    if missing:
        body[-1] = body[-1].rstrip(",") + ","
        body += [m + ("," if n < len(missing) - 1 else "") for n, m in enumerate(missing)]
    LANG.write_text("\n".join(body + ["}"]) + "\n")


# ---- Recipes ----------------------------------------------------------------------------------------------------------

def m(i):
    return "%s:%s" % (MOD, i)


def shaped(pattern, key, result, count):
    return {"type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
            "key": {k: ({"item": v} if isinstance(v, str) else v) for k, v in key.items()},
            "result": {"count": count, "id": result}}


def cut(src, result, count):
    return {"type": "minecraft:stonecutting", "ingredient": {"item": src}, "result": {"id": result, "count": count}}


def recipes():
    cr, sc = RECIPES / "crafting/concrete", RECIPES / "stonecutting/concrete"
    for d in (cr, sc):
        for f in d.glob("*.json") if d.exists() else []:
            f.unlink()
    for base in FAMILIES:
        k = {"B": m(base)}
        write_json(cr / (base + "_stairs.json"), shaped(["B  ", "BB ", "BBB"], k, m(base + "_stairs"), 4))
        write_json(cr / (base + "_slab.json"), shaped(["BBB"], k, m(base + "_slab"), 6))
        write_json(cr / (base + "_wall.json"), shaped(["BBB", "BBB"], k, m(base + "_wall"), 6))
        for suffix, count in (("_stairs", 1), ("_slab", 2), ("_wall", 1)):
            write_json(sc / (base + suffix + "_from_" + base + ".json"), cut(m(base), m(base + suffix), count))
    poured = {"tag": "%s:poured_concrete" % MOD}
    write_json(cr / "concrete_barrier.json", shaped(["PPP"], {"P": poured}, m("concrete_barrier"), 2))
    write_json(cr / "concrete_barrier_striped.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [poured, poured, poured, {"item": "minecraft:yellow_dye"}],
        "result": {"count": 2, "id": m("concrete_barrier_striped")}})


def main():
    textures()
    models()
    tags()
    lang()
    recipes()


if __name__ == "__main__":
    main()
