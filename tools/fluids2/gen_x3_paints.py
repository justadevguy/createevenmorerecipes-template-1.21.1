#!/usr/bin/env python3
"""Fluid Expansion II X3, Line 3 Paints and Finishes. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x3_paints.py

Writes (deterministic, a rerun leaves git status clean), under src/main/resources/:
  textures/block/fluids2/x3/*  (16 colours x Painted Plaster / Brick / Tile / Planks / Glossy Tile / Epoxy Floor, Spray Painter)
  models/block/fluids2/x3/*, blockstates, models/item, loot tables of the Spray Painter and every painted decor block
  data/createevenmorerecipes/paint_targets/*.json  (the families the Spray Painter paints: not a recipe type)
  recipe/crafting/fluids2/x3/, recipe/stonecutting/fluids2/x3/  (Spray Painter, slabs, stairs of the painted families)
  tags (appends to mineable/pickaxe, axe, slabs, stairs) and one contiguous lang block (keys that are missing)
The id lists must match fluids2/painter/PaintedDecor.java and Paints.java. Reuses the decor writers of gen_x2_polymers.py.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_x2_polymers as x2  # noqa: E402
from gen_x2_polymers import (ASSETS, MOD, MODID_DATA, DATA, TEXTURES, asset, btex, item, item_model, loot, mod,  # noqa: E402
                             pixels, ramp, ramp_colour, recolour, save_texture, shaped, state, tag, write_json,
                             write_model, child_model, append_tag, lerp, noise)

from PIL import Image  # noqa: E402

x2.BT = "block/fluids2/x3"
BT = x2.BT

# Dye colours, in DyeColor order, with the paint fluid's RGB (Fluids2.java).
COLOURS = [
    ("white", "F9FFFE"), ("orange", "F9801D"), ("magenta", "C74EBD"), ("light_blue", "3AB3DA"), ("yellow", "FED83D"),
    ("lime", "80C71F"), ("pink", "F38BAA"), ("gray", "474F52"), ("light_gray", "9D9D97"), ("cyan", "169C9C"),
    ("purple", "8932B8"), ("blue", "3C44AA"), ("brown", "835432"), ("green", "5E7C16"), ("red", "B02E26"),
    ("black", "1D1D21"),
]
FAMILIES = ["painted_plaster", "painted_brick", "painted_tile", "painted_planks", "glossy_tile"]
WOODS = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped"]
LANG = ASSETS / "lang/en_us.json"


def rgb(hexstr):
    return tuple(int(hexstr[i:i + 2], 16) for i in (0, 2, 4))


def title(i):
    return " ".join(w.capitalize() for w in i.split("_"))


def colour_ramp(c):
    lo = tuple(max(10, round(v * 0.55)) for v in c)
    return ramp(lo, c, lerp(c, (255, 255, 255), 0.38))


# ---- Textures -------------------------------------------------------------------------------------------------------

def t_plaster(x, y):
    return 0.55 + (noise(x, y, 31) - 0.5) * 0.25 + (noise(x // 5, y, 32) - 0.5) * 0.25


def t_brick(x, y):
    offset = 4 if (y // 4) % 2 else 0
    if y % 4 == 3 or (x + offset) % 8 == 7:
        return 0.12 + noise(x, y, 33) * 0.08
    return 0.58 + (noise(x, y, 34) - 0.5) * 0.3 + 0.12 * (((x + offset) // 8 + y // 4) % 3 == 0)


def t_tile(x, y):
    if x % 8 == 7 or y % 8 == 7:
        return 0.15 + noise(x, y, 35) * 0.06
    return 0.62 + (noise(x, y, 36) - 0.5) * 0.1


def t_planks(x, y):
    if y % 4 == 3:
        return 0.15
    seam = (x + (y // 4) * 5) % 16 == 0
    return 0.3 if seam else 0.55 + (noise(x // 3, y, 37) - 0.5) * 0.3 + (noise(x, y, 38) - 0.5) * 0.08


def t_glossy(x, y):
    if x % 8 == 7 or y % 8 == 7:
        return 0.15 + noise(x, y, 39) * 0.06
    shine = 0.28 if (x + y) % 16 in (3, 4, 5) else 0.0
    return 0.7 + (noise(x, y, 40) - 0.5) * 0.06 + shine - 0.0125 * (x % 8 + y % 8)


def t_epoxy(x, y):
    if x in (0, 15) or y in (0, 15):
        return 0.12
    return 0.6 + (noise(x, y, 41) - 0.5) * 0.15 + 0.22 * (x + y in (9, 10))


PATTERNS = {"painted_plaster": t_plaster, "painted_brick": t_brick, "painted_tile": t_tile, "painted_planks": t_planks,
            "glossy_tile": t_glossy, "epoxy_floor": t_epoxy}

PAINTER_RAMP = [(0.0, (46, 26, 14)), (0.5, (176, 100, 44)), (1.0, (240, 184, 108))]


def textures():
    for name, hexstr in COLOURS:
        r = ramp_colour_fn(colour_ramp(rgb(hexstr)))
        for family, fn in PATTERNS.items():
            save_texture("%s/%s_%s" % (BT, name, family), pixels(lambda x, y, fn=fn, r=r: r(fn(x, y))))
    uses = TEXTURES / "block/fluid_expansion/uses"
    for n in ("side", "front"):
        img = recolour(Image.open(uses / ("sprayer_%s.png" % n)).convert("RGBA"), PAINTER_RAMP)
        if n == "front":
            px = img.load()
            for (x, y), c in zip(((4, 5), (10, 5), (5, 10), (10, 10)), ((176, 46, 38), (58, 70, 170), (94, 124, 22), (254, 216, 61))):
                for dx in (0, 1):
                    for dy in (0, 1):
                        px[x + dx, y + dy] = c + (255,)
        save_texture("%s/spray_painter_%s" % (BT, n), img)


def ramp_colour_fn(rmp):
    return lambda t: ramp_colour(rmp, max(0.0, min(1.0, t)))


# ---- Models, blockstates, loot --------------------------------------------------------------------------------------

def decor():
    for name, _hex in COLOURS:
        for family in FAMILIES:
            full = "%s_%s" % (name, family)
            x2.cube_family(full, full + "_slab", full + "_stairs", None, full, False)
        x2.cube_block("%s_epoxy_floor" % name)
    # Spray Painter: the Liquid Sprayer's rotations with our model.
    src = json.loads((ASSETS / "blockstates/liquid_sprayer.json").read_text())
    model = mod("%s/spray_painter" % BT)
    state("spray_painter", {"variants": {k: {**v, "model": model} for k, v in src["variants"].items()}})
    write_model("%s/spray_painter" % BT, child_model(mod("block/fluid_expansion/uses/liquid_sprayer"), {
        "side": btex("spray_painter_side"), "front": btex("spray_painter_front"), "back": btex("spray_painter_side"),
        "particle": btex("spray_painter_side")}))
    item_model("spray_painter", model)
    loot("spray_painter")


def all_blocks():
    out = []
    for name, _hex in COLOURS:
        for family in FAMILIES:
            full = "%s_%s" % (name, family)
            out += [full, full + "_slab", full + "_stairs"]
        out.append("%s_epoxy_floor" % name)
    return out


# ---- Paint target families (data) -----------------------------------------------------------------------------------

def mc(path):
    return "minecraft:" + path


def target_files():
    names = [c for c, _ in COLOURS]

    def fam(fid, colours, base=(), sealed=None):
        data = {"family": fid, "base": list(base), "colours": colours}
        if sealed:
            data["sealed"] = sealed
        write_json(MODID_DATA / ("paint_targets/%s.json" % fid), data)

    def each(pattern, owner=mc):
        return {n: owner(pattern % n) for n in names}

    fam("wool", each("%s_wool"))
    fam("carpet", each("%s_carpet"))
    fam("concrete", each("%s_concrete"))
    fam("concrete_powder", each("%s_concrete_powder"))
    fam("terracotta", each("%s_terracotta"), [mc("terracotta")], each("%s_glazed_terracotta"))
    fam("glazed_terracotta", each("%s_glazed_terracotta"))
    fam("stained_glass", each("%s_stained_glass"), [mc("glass")])
    fam("stained_glass_pane", each("%s_stained_glass_pane"), [mc("glass_pane")])
    fam("candle", each("%s_candle"), [mc("candle")])
    fam("bed", each("%s_bed"))
    fam("banner", each("%s_banner"))
    fam("wall_banner", each("%s_wall_banner"))
    fam("shulker_box", each("%s_shulker_box"), [mc("shulker_box")])
    for suffix in ("", "_slab", "_stairs"):
        fam("painted_steel_plating" + suffix, each("%s_painted_steel_plating" + suffix, lambda p: mod(p)),
            [mod("steel_plating" + suffix)])
    bases = {
        "painted_plaster": {"": ["plaster_block"], "_slab": ["plaster_slab"], "_stairs": ["plaster_stairs"]},
        "painted_brick": {"": ["minecraft:bricks", "minecraft:stone_bricks"],
                          "_slab": ["minecraft:brick_slab", "minecraft:stone_brick_slab"],
                          "_stairs": ["minecraft:brick_stairs", "minecraft:stone_brick_stairs"]},
        "painted_tile": {"": ["minecraft:smooth_stone", "minecraft:polished_andesite"],
                         "_slab": ["minecraft:smooth_stone_slab", "minecraft:polished_andesite_slab"],
                         "_stairs": ["minecraft:polished_andesite_stairs"]},
        "painted_planks": {"": ["minecraft:%s_planks" % w for w in WOODS],
                           "_slab": ["minecraft:%s_slab" % w for w in WOODS],
                           "_stairs": ["minecraft:%s_stairs" % w for w in WOODS]},
    }
    for family, shapes in bases.items():
        for suffix, base in shapes.items():
            base = [b if ":" in b else mod(b) for b in base]
            sealed = each("%%s_glossy_tile%s" % suffix, mod) if family == "painted_tile" else None
            fam(family + suffix, {n: mod("%s_%s%s" % (n, family, suffix)) for n in names}, base, sealed)
    fam("epoxy_floor", {n: mod("%s_epoxy_floor" % n) for n in names}, [mod("epoxy_floor")])


# ---- Recipes ---------------------------------------------------------------------------------------------------------

def recipes():
    out = {"spray_painter": shaped("spray_painter", ["SMS", "PXP", "S S"], {
        "S": tag(mod("gated/plates/bronze")), "M": item(mod("thermal_mechanism")), "P": item("create:fluid_pipe"),
        "X": item(mod("liquid_sprayer"))})}
    for name, _hex in COLOURS:
        for family in FAMILIES:
            full = "%s_%s" % (name, family)
            out[full + "_slab"] = shaped(full + "_slab", ["###"], {"#": item(mod(full))}, 6, "building")
            out[full + "_stairs"] = shaped(full + "_stairs", ["#  ", "## ", "###"], {"#": item(mod(full))}, 4, "building")
            if family != "painted_planks":
                for res, count in ((full + "_slab", 2), (full + "_stairs", 1)):
                    write_json(MODID_DATA / ("recipe/stonecutting/fluids2/x3/%s_from_%s.json" % (res, full)), {
                        "type": "minecraft:stonecutting", "ingredient": item(mod(full)),
                        "result": {"count": count, "id": mod(res)}})
    for key, recipe in out.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/x3/%s.json" % key), recipe)


# ---- Tags and lang ---------------------------------------------------------------------------------------------------

def tags():
    blocks = all_blocks()
    wooden = [b for b in blocks if "_painted_planks" in b]
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in blocks if b not in wooden] + [mod("spray_painter")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(b) for b in wooden])
    for kind, suffix in (("slabs", "_slab"), ("stairs", "_stairs")):
        ids = [mod(b) for b in blocks if b.endswith(suffix)]
        append_tag(DATA / ("minecraft/tags/block/%s.json" % kind), ids)
        append_tag(DATA / ("minecraft/tags/item/%s.json" % kind), ids)


def lang_entries():
    L = {"block.%s.spray_painter" % MOD: "Spray Painter"}
    for name, _hex in COLOURS:
        cn = title(name)
        for family in FAMILIES:
            full = "%s_%s" % (name, family)
            L["block.%s.%s" % (MOD, full)] = "%s %s" % (cn, title(family))
            L["block.%s.%s_slab" % (MOD, full)] = "%s %s Slab" % (cn, title(family))
            L["block.%s.%s_stairs" % (MOD, full)] = "%s %s Stairs" % (cn, title(family))
        L["block.%s.%s_epoxy_floor" % (MOD, name)] = "%s Epoxy Floor" % cn
    k = "block.%s.spray_painter.tooltip." % MOD
    L[k + "summary"] = ("Recolours the blocks in front of it with _paint_ from its tank: wool, concrete, terracotta, glass, "
                        "candles, beds, banners, shulker boxes and more. _Clear Lacquer_ seals the block.")
    L[k + "condition1"] = "When filled with paint or Clear Lacquer"
    L[k + "behaviour1"] = "paints a _1x1_, _3x3_ or _5x5_ square (empty hand to change), 50 mB per block that changes, once a second."
    L[k + "condition2"] = "When on a contraption"
    L[k + "behaviour2"] = "paints the square in front of it at every new block position, from a contraption tank."
    L["createevenmorerecipes.painter.area"] = "Area: %sx%s"
    info = "createevenmorerecipes.info.fluids2."
    L[info + "spray_painter"] = ("Fill it with one of the 16 paints (or Clear Lacquer) and it recolours the blocks in front: wool, "
                                 "carpet, concrete, powder, terracotta, glazed terracotta, stained glass and panes, candles, beds, "
                                 "banners, shulker boxes (items kept), Painted Steel Plating, Painted Plaster, Brick, Tile, Planks "
                                 "and Epoxy Floor. 50 mB per block that changes, 4000 mB tank, 1x1, 3x3 or 5x5 square (empty "
                                 "hand). Clear Lacquer makes Terracotta glazed and Painted Tile Glossy Tile; a different paint "
                                 "repaints. Unpainted Glass, Terracotta, Candles, Shulker Boxes, Bricks, Smooth Stone, Planks "
                                 "and Plaster take paint too. A redstone signal stops it; it works on contraptions. Families "
                                 "are data: data/createevenmorerecipes/paint_targets.")
    L[info + "painted_blocks"] = ("Painted Plaster, Brick, Tile, Planks, Glossy Tile (Clear Lacquer on Painted Tile) and Epoxy "
                                  "Floor in the 16 dye colours, each with slab and stairs (Epoxy Floor is a block). Made only "
                                  "with the Spray Painter.")
    return L


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in lang_entries().items():
        data.setdefault(k, v)
    write_json(LANG, data)


def main():
    textures()
    decor()
    target_files()
    recipes()
    tags()
    lang()
    print("X3 Paints: %d decor blocks + the Spray Painter, %d paint families" % (len(all_blocks()), len(list((MODID_DATA / "paint_targets").glob("*.json")))))


if __name__ == "__main__":
    main()
