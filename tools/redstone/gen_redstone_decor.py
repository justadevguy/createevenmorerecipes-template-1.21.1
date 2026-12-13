#!/usr/bin/env python3
"""Redstone Synthesis R10: textures, models, blockstates, item models, loot tables, tags, lang and recipes of the decor.

Usage (from the repo root, needs Pillow; the client jar and Create's jar must be in the Gradle cache):

    python3 tools/redstone/gen_redstone_decor.py

Blocks: cinnabar_block, polished_cinnabar (+ _stairs / _slab / _wall), vermilion_bricks and red_silt_bricks (+
vermilion_brick_* / red_silt_brick_* stairs / slab / wall), sulfur_block, charged_redstone_lamp_<material> for
andesite, copper, brass, bronze, cast_iron, steel.
Writes: textures/block/redstone/, models, blockstates, item models, loot tables, the mineable / walls / stairs / slabs
tags and redstone_synthesis_items.json entries (idempotent appends), the lang block, and the recipes in
recipe/crafting/redstone/decor/, recipe/crafting/redstone_decor/ (the two storage pairs, allowed by
gen_redstone_recipes.py) and recipe/stonecutting/redstone_decor/. A rerun leaves git status clean.
"""

import json
import sys
import functools
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import (ASSETS, CLIENT_JAR, CREATE_JARS, ROOT, TEXTURES, luminance, minecraft_texture,  # noqa: E402
                             ramp_colour, recolour, save_texture, write_model)

from PIL import Image  # noqa: E402

MOD = "createevenmorerecipes"
DATA = ROOT / "src/main/resources/data" / MOD
RECIPES = DATA / "recipe"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"
ITEM_TAG = DATA / "tags/item/redstone_synthesis_items.json"
SCALE = 6


def hexc(v):
    return ((v >> 16) & 255, (v >> 8) & 255, v & 255)


def ramp(mid, dark=0.55, light=1.35):
    """Dark / mid / light ramp around a mid colour."""
    d = tuple(round(c * dark) for c in mid)
    l = tuple(min(255, round(c * light + 14)) for c in mid)
    return [(0.0, d), (0.5, mid), (1.0, l)]


# ---- Palettes -------------------------------------------------------------------------------------------------------
CINNABAR = ramp(hexc(0xC2343F), 0.4, 1.3)
VERMILION = ramp(hexc(0xE34234), 0.55, 1.15)
SILT = ramp(hexc(0xA65A45), 0.55, 1.2)
SULFUR = ramp(hexc(0xE8D23A), 0.62, 1.2)
METALS = {
    "andesite": [(0.0, (43, 54, 53)), (0.3, (74, 84, 81)), (0.6, (130, 151, 137)), (0.85, (201, 202, 186)), (1.0, (230, 230, 219))],
    "copper": [(0.0, (60, 26, 12)), (0.5, (176, 96, 56)), (1.0, (240, 160, 110))],
    "brass": [(0.0, (88, 58, 20)), (0.5, (176, 130, 48)), (1.0, (240, 214, 120))],
    "bronze": [(0.0, (70, 38, 12)), (0.35, (117, 65, 18)), (0.65, (164, 89, 22)), (1.0, (222, 170, 112))],
    "cast_iron": [(0.0, (0x1E, 0x1F, 0x22)), (1 / 3, (0x3B, 0x3D, 0x42)), (2 / 3, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))],
    "steel": [(0.0, (30, 34, 42)), (0.5, (98, 106, 120)), (1.0, (192, 201, 213))],
}
MATERIAL_NAMES = {"andesite": "Andesite", "copper": "Copper", "brass": "Brass", "bronze": "Bronze",
                  "cast_iron": "Cast Iron", "steel": "Steel"}
PLATE = {"andesite": {"item": "create:andesite_alloy"}, "copper": {"tag": "c:plates/copper"},
         "brass": {"tag": "c:plates/brass"}, "bronze": {"tag": "createevenmorerecipes:gated/plates/bronze"},
         "cast_iron": {"tag": "createevenmorerecipes:gated/plates/cast_iron"}, "steel": {"tag": "createevenmorerecipes:gated/plates/steel"}}

# (base id, stairs, slab, wall) of the three families
FAMILIES = [("polished_cinnabar", "polished_cinnabar_stairs", "polished_cinnabar_slab", "polished_cinnabar_wall"),
            ("vermilion_bricks", "vermilion_brick_stairs", "vermilion_brick_slab", "vermilion_brick_wall"),
            ("red_silt_bricks", "red_silt_brick_stairs", "red_silt_brick_slab", "red_silt_brick_wall")]
FULL = ["cinnabar_block", "polished_cinnabar", "vermilion_bricks", "red_silt_bricks", "sulfur_block"]
LAMPS = ["charged_redstone_lamp_" + t for t in METALS]

NAMES = {
    "cinnabar_block": "Block of Cinnabar", "polished_cinnabar": "Polished Cinnabar",
    "vermilion_bricks": "Vermilion Bricks", "red_silt_bricks": "Red Silt Bricks", "sulfur_block": "Block of Sulfur",
}
for base, st, sl, wl in FAMILIES:
    stem = NAMES[base][:-1] if base.endswith("bricks") else NAMES[base]
    NAMES[st], NAMES[sl], NAMES[wl] = stem + " Stairs", stem + " Slab", stem + " Wall"
for t in METALS:
    NAMES["charged_redstone_lamp_" + t] = "Charged Redstone Lamp (%s)" % MATERIAL_NAMES[t]
ALL_IDS = (FULL + [i for f in FAMILIES for i in f[1:]] + LAMPS)


def mix(a, b):
    return b[:3] + (255,)


@functools.lru_cache(maxsize=None)
def _zip(jar):
    return zipfile.ZipFile(jar)


def jar_png(jar, member):
    with _zip(jar).open(member) as f:
        im = Image.open(f)
        im.load()
        return im.convert("RGBA")


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def tex(name):
    return "%s:block/redstone/%s" % (MOD, name)


# ---- Textures -------------------------------------------------------------------------------------------------------

def noise(x, y, seed):
    h = (x * 374761393 + y * 668265263 + seed * 2147483647) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 255) / 255.0


def lamp_texture(material, on):
    base = minecraft_texture("block/redstone_lamp_on" if on else "block/redstone_lamp")
    metal = METALS[material]
    out = base.copy()
    px = out.load()
    for y in range(16):
        for x in range(16):
            ring = min(x, y, 15 - x, 15 - y)
            if ring >= 3:
                continue
            if ring == 2:
                t = 0.1
            elif ring == 1:
                t = 0.62 + (noise(x, y, 7) - 0.5) * 0.12
            else:
                lit_side = (y == ring and x <= 15 - ring) or (x == ring and y <= 15 - ring)
                t = (0.9 if lit_side else 0.38) + (noise(x, y, 3) - 0.5) * 0.12
            px[x, y] = ramp_colour(metal, t) + (255,)
    return out


def textures():
    d = "block/redstone/"
    save_texture(d + "polished_cinnabar", recolour(minecraft_texture("block/polished_andesite"), CINNABAR))
    save_texture(d + "vermilion_bricks", recolour(minecraft_texture("block/bricks"), VERMILION))
    save_texture(d + "red_silt_bricks", recolour(minecraft_texture("block/bricks"), SILT))
    # sulfur: glowstone's crystal facets, flecked with a few lighter grains of sand
    sul = recolour(minecraft_texture("block/glowstone"), SULFUR)
    sand = recolour(minecraft_texture("block/sand"), SULFUR)
    sp, sdp = sul.load(), sand.load()
    for y in range(16):
        for x in range(16):
            if noise(x, y, 11) > 0.8:
                sp[x, y] = sdp[x, y]
    save_texture(d + "sulfur_block", sul)
    crim = jar_png(CREATE_JARS[-1], "assets/create/textures/block/palettes/stone_types/natural/crimsite_0.png")
    save_texture(d + "cinnabar_block", recolour(crim, CINNABAR))
    for t in METALS:
        save_texture(d + "charged_redstone_lamp_" + t, lamp_texture(t, False))
        save_texture(d + "charged_redstone_lamp_" + t + "_on", lamp_texture(t, True))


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
    for b in FULL:
        t = tex(b)
        write_model("block/" + b, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
        bs(b, {"variants": {"": {"model": "%s:block/%s" % (MOD, b)}}})
        item_model(b, "%s:block/%s" % (MOD, b))
        loot(b)
    stairs_vs, wall_bs = vanilla_state("oak_stairs"), vanilla_state("cobblestone_wall")
    for base, st, sl, wl in FAMILIES:
        t = tex(base)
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
    for lamp in LAMPS:
        write_model("block/" + lamp, {"parent": "minecraft:block/cube_all", "textures": {"all": tex(lamp)}})
        write_model("block/" + lamp + "_on", {"parent": "minecraft:block/cube_all", "textures": {"all": tex(lamp + "_on")}})
        bs(lamp, {"variants": {"lit=false": {"model": "%s:block/%s" % (MOD, lamp)},
                               "lit=true": {"model": "%s:block/%s_on" % (MOD, lamp)}}})
        item_model(lamp, "%s:block/%s" % (MOD, lamp))
        loot(lamp)


# ---- Tags and lang ----------------------------------------------------------------------------------------------------

def tag_append(path, ids):
    obj = json.loads(path.read_text())
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def tags():
    full = ["%s:%s" % (MOD, i) for i in ALL_IDS]
    tag_append(MC_TAGS / "mineable/pickaxe.json", full)
    tag_append(MC_TAGS / "walls.json", ["%s:%s" % (MOD, f[3]) for f in FAMILIES])
    tag_append(MC_TAGS / "stairs.json", ["%s:%s" % (MOD, f[1]) for f in FAMILIES])
    tag_append(MC_TAGS / "slabs.json", ["%s:%s" % (MOD, f[2]) for f in FAMILIES])
    tag_append(ITEM_TAG, full)


def lang():
    """Keys already in the file are updated in place (so other generators that move their own block to the end of
    the file, like gen_ponder_lang.py, never fight this one); missing keys are appended at the end."""
    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    wanted = {'"block.%s.%s"' % (MOD, i): '  "block.%s.%s": "%s"' % (MOD, i, NAMES[i]) for i in ALL_IDS}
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


def shaped(pattern, key, result, count, category="building"):
    return {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
            "key": {k: ({"item": v} if isinstance(v, str) else v) for k, v in key.items()},
            "result": {"count": count, "id": result}}


def cut(src, result, count):
    return {"type": "minecraft:stonecutting", "ingredient": {"item": src}, "result": {"id": result, "count": count}}


def recipes():
    dec, store, sc = RECIPES / "crafting/redstone/decor", RECIPES / "crafting/redstone_decor", \
        RECIPES / "stonecutting/redstone_decor"
    for d in (dec, store, sc):
        for f in d.glob("*.json") if d.exists() else []:
            f.unlink()
    # storage pairs (ge-neutral; allowed under redstone_decor by gen_redstone_recipes.py)
    for block, item in (("cinnabar_block", "purified_cinnabar"), ("sulfur_block", "sulfur")):
        write_json(store / (block + ".json"), shaped(["III", "III", "III"], {"I": m(item)}, m(block), 1, "misc"))
        write_json(store / (item + "_from_" + block + ".json"),
                   {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [{"item": m(block)}],
                    "result": {"count": 9, "id": m(item)}})
    # polished cinnabar by stonecutting
    for block, count in (("polished_cinnabar", 1), ("polished_cinnabar_stairs", 1), ("polished_cinnabar_slab", 2),
                         ("polished_cinnabar_wall", 1)):
        write_json(sc / (block + "_from_cinnabar_block.json"), cut(m("cinnabar_block"), m(block), count))
        if block != "polished_cinnabar":
            write_json(sc / (block + "_from_polished_cinnabar.json"), cut(m("polished_cinnabar"), m(block), count))
    # bricks
    write_json(dec / "vermilion_bricks.json", shaped([" B ", "BVB", " B "],
               {"B": "minecraft:bricks", "V": m("vermilion_powder")}, m("vermilion_bricks"), 4))
    write_json(dec / "red_silt_bricks.json", shaped(["SS", "SS"], {"S": m("red_silt_brick")}, m("red_silt_bricks"), 1))
    for base, st, sl, wl in FAMILIES:
        if base == "polished_cinnabar":
            continue
        k = {"B": m(base)}
        write_json(dec / (st + ".json"), shaped(["B  ", "BB ", "BBB"], k, m(st), 4))
        write_json(dec / (sl + ".json"), shaped(["BBB"], k, m(sl), 6))
        write_json(dec / (wl + ".json"), shaped(["BBB", "BBB"], k, m(wl), 6))
        for res, count in ((st, 1), (sl, 2), (wl, 1)):
            write_json(sc / (res + "_from_" + base + ".json"), cut(m(base), m(res), count))
    # lamps
    for t in METALS:
        write_json(dec / ("charged_redstone_lamp_%s.json" % t), shaped(
            [" P ", "PLP", " P "], {"P": PLATE[t], "L": m("charged_redstone_lattice")}, m("charged_redstone_lamp_" + t), 4,
            "redstone"))


# ---- Contact sheet (optional: pass a path) -----------------------------------------------------------------------------

def contact_sheet(path):
    names = FULL[:1] + ["polished_cinnabar", "vermilion_bricks", "red_silt_bricks", "sulfur_block"] + \
        [l for t in METALS for l in ("charged_redstone_lamp_" + t, "charged_redstone_lamp_" + t + "_on")]
    names = list(dict.fromkeys(names))
    cols = 6
    rows = (len(names) + cols - 1) // cols
    cell = 16 * SCALE + 8
    sheet = Image.new("RGBA", (cols * cell + 8, rows * cell + 8), (40, 40, 48, 255))
    for n, name in enumerate(names):
        im = Image.open(TEXTURES / "block/redstone" / (name + ".png")).convert("RGBA").resize((16 * SCALE,) * 2, Image.NEAREST)
        sheet.paste(im, (8 + (n % cols) * cell, 8 + (n // cols) * cell), im)
    Path(path).parent.mkdir(parents=True, exist_ok=True)
    sheet.save(path)


def main():
    textures()
    models()
    tags()
    lang()
    recipes()
    if len(sys.argv) > 1:
        contact_sheet(sys.argv[1])


if __name__ == "__main__":
    main()
