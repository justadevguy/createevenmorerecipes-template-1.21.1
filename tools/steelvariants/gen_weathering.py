#!/usr/bin/env python3
"""Steel Variants, chat 5: Weathering Steel. Patina sheeting (four stages + waxed, with slabs and stairs), girder and truss,
belt canopy, Rail Freight Buffer, sculptures and planters, and the textures of the two facades in `tools/decor/gen_decor.py`.

    python3 tools/steelvariants/gen_weathering.py     (after gen_steel_variants.py; then tools/decor/gen_decor.py)

Owns: their textures, models, blockstates, item models, loot, crafting and stonecutting recipes, the `oxidizables` /
`waxables` data maps of the sheeting, advancement and lang keys. Java: `steelvariants/`; guide: `guide/systems/steel-variants.md`.
"""
import json
import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

sys.path.append(str(g.TOOLS / "decor"))
import gen_decor  # noqa: E402

M = g.MOD
TEX = g.ASSETS / "textures/block/steel_variants"
PLATE, ROD = "#%s:gated/plates/weathering_steel" % M, "#%s:gated/rods/weathering_steel" % M
CASE, CLADDING = "weathering_steel_casing", "weathering_cladding_sheet"

# prefix, name, base colour, patina speckle colour, speckle share
STAGES = [("", "", (142, 134, 130), (170, 112, 76), 0.06),
          ("exposed_", "Exposed ", (146, 112, 92), (184, 104, 52), 0.35),
          ("weathered_", "Weathered ", (150, 84, 48), (110, 58, 40), 0.35),
          ("oxidized_", "Oxidized ", (92, 54, 44), (64, 40, 44), 0.40)]
SHAPES = [("", ""), ("_slab", " Slab"), ("_stairs", " Stairs")]


def t(name):
    return "%s:block/steel_variants/%s" % (M, name)


def paint(name, base, spot, share, shade, alpha=lambda x, y: True):
    """A 16x16 texture: `base` speckled with `spot`, lit by `shade(x, y)`."""
    rng = random.Random(name)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            if not alpha(x, y):
                continue
            colour = spot if rng.random() < share else base
            light = shade(x, y) + rng.randrange(-7, 8)
            img.putpixel((x, y), tuple(max(0, min(255, c + light)) for c in colour) + (255,))
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def textures():
    seam = lambda x, y: -30 if y in (0, 15) else 22 if x % 8 == 2 else -16 if x % 8 == 5 else 0
    for prefix, _, base, spot, share in STAGES:
        paint(prefix + "weathering_sheeting", base, spot, share, seam)
    rust, dark = (150, 84, 48), (104, 56, 40)
    paint("corrugated_facade", rust, dark, 0.2, lambda x, y: (24, 10, -12, -28)[x % 4])
    paint("riveted_facade", rust, dark, 0.2,
          lambda x, y: 45 if (x % 8, y % 8) == (2, 2) else -35 if (x % 8, y % 8) == (3, 3) else -25 if 0 in (x % 8, y % 8) else 0)
    paint("weathering_girder", rust, dark, 0.3, lambda x, y: 35 if (x % 4, y % 4) == (1, 1) else 0)
    paint("weathering_truss", rust, dark, 0.3, lambda x, y: 0,
          alpha=lambda x, y: x < 2 or x > 13 or y < 2 or y > 13 or abs(x - y) < 2 or abs(x + y - 15) < 2)


def item(block, model=None):
    g.block_item(block, model or t(block))


def model(name, textures_, elements, cutout=False):
    body = {"parent": "minecraft:block/block"}
    if cutout:
        body["render_type"] = "minecraft:cutout"
    body.update({"textures": textures_, "elements": elements})
    g.write_json(g.ASSETS / ("models/block/%s/block.json" % name), body)
    g.block_item(name)


def el(name, a, b, tex):
    return g.box(a, b, "#" + tex, name=name)


def sheeting():
    oxidizables, waxables = {}, {}
    for waxed in ("", "waxed_"):
        for stage, (prefix, *_rest) in enumerate(STAGES):
            full = waxed + prefix + "weathering_steel_sheeting"
            tex = t(prefix + "weathering_sheeting")
            sides = {"bottom": tex, "side": tex, "top": tex}

            def put(name, parent, textures_):
                g.write_json(g.ASSETS / ("models/block/%s.json" % name),
                             {"parent": "minecraft:block/" + parent, "textures": textures_})

            ref = lambda name: "%s:block/%s" % (M, name)
            put(full, "cube_all", {"all": tex})
            g.write_json(g.ASSETS / ("blockstates/%s.json" % full), {"variants": {"": {"model": ref(full)}}})
            slab, stairs = full + "_slab", full + "_stairs"
            put(slab, "slab", sides)
            put(slab + "_top", "slab_top", sides)
            g.write_json(g.ASSETS / ("blockstates/%s.json" % slab), gen_decor.vanilla_state(
                "slab", [("stone_brick_slab", ref(slab)), ("stone_bricks", ref(full))]))
            for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
                put(stairs + suffix, parent, sides)
            g.write_json(g.ASSETS / ("blockstates/%s.json" % stairs),
                         gen_decor.vanilla_state("stairs", [("stone_brick_stairs", ref(stairs))]))
            for suffix, _ in SHAPES:
                name = full + suffix
                g.block_item(name, ref(name))
                g.loot(name, "slab" if suffix == "_slab" else "self")
                if waxed:
                    unwaxed = prefix + "weathering_steel_sheeting" + suffix
                    waxables[g.ref(unwaxed)] = {"waxed": g.ref(name)}
                    g.shapeless("crafting/steel_variants/" + name, [unwaxed, "minecraft:honeycomb"], name)
                elif stage < 3:
                    oxidizables[g.ref(name)] = {
                        "next_oxidation_stage": g.ref(STAGES[stage + 1][0] + "weathering_steel_sheeting" + suffix)}
            g.stonecutting("stonecutting/steel_variants/" + slab, full, slab, 2)
            g.stonecutting("stonecutting/steel_variants/" + stairs, full, stairs)
    full = "weathering_steel_sheeting"
    g.shaped("crafting/steel_variants/" + full, ["CC", "CC"], {"C": CLADDING}, full, 8)
    g.shaped("crafting/steel_variants/" + full + "_slab", ["SSS"], {"S": full}, full + "_slab", 6)
    g.shaped("crafting/steel_variants/" + full + "_stairs", ["S  ", "SS ", "SSS"], {"S": full}, full + "_stairs", 4)
    for name, values in (("oxidizables", oxidizables), ("waxables", waxables)):
        path = g.RES_DATA / ("neoforge/data_maps/block/%s.json" % name)
        merged = json.loads(path.read_text())["values"] if path.exists() else {}
        merged.update(values)
        g.write_json(path, {"values": merged})


def structures():
    steel, sheet = t("weathering_girder"), "%s:block/weathering_steel_sheet_block" % M
    soil = "minecraft:block/coarse_dirt"
    # An I-beam along z: two flanges and a web. The y axis stands it up.
    model("weathering_steel_girder", {"steel": steel, "particle": steel},
          [el("bottom", [4, 2, 0], [12, 4, 16], "steel"), el("top", [4, 12, 0], [12, 14, 16], "steel"),
           el("web", [7, 4, 0], [9, 12, 16], "steel")])
    block = "%s:block/weathering_steel_girder/block" % M
    g.write_json(g.ASSETS / "blockstates/weathering_steel_girder.json", {"variants": {
        "axis=x": {"model": block, "y": 90}, "axis=y": {"model": block, "x": 90}, "axis=z": {"model": block}}})

    truss = "weathering_steel_truss"
    g.write_json(g.ASSETS / ("models/block/%s/block.json" % truss), {
        "parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout", "textures": {"all": t("weathering_truss")}})
    g.cube_blockstate(truss)
    g.block_item(truss)

    canopy = "weathering_belt_canopy"
    model(canopy, {"steel": steel, "sheet": t("corrugated_facade"), "particle": steel},
          [*[el("post%d" % i, [x, 0, z], [x + 1, 10, z + 1], "steel")
             for i, (x, z) in enumerate([(0, 0), (15, 0), (0, 15), (15, 15)])],
           el("eave_w", [0, 10, 0], [5, 11, 16], "sheet"), el("eave_e", [11, 10, 0], [16, 11, 16], "sheet"),
           el("ridge", [5, 11, 0], [11, 12, 16], "sheet")])
    g.facing_blockstate(canopy)

    buffer = "rail_freight_buffer"
    # The front is north: two sprung buffers on a beam, the store behind them.
    model(buffer, {"case": "%s:block/%s" % (M, CASE), "beam": steel, "dark": "minecraft:block/deepslate_bricks",
                   "particle": steel},
          [el("store", [0, 0, 4], [16, 16, 16], "case"), el("beam", [0, 5, 2], [16, 11, 4], "beam"),
           el("rod_l", [3, 7, 1], [5, 9, 2], "dark"), el("rod_r", [11, 7, 1], [13, 9, 2], "dark"),
           el("pad_l", [2, 6, 0], [6, 10, 1], "dark"), el("pad_r", [10, 6, 0], [14, 10, 1], "dark")])
    g.facing_blockstate(buffer)

    sculptures = {
        "weathering_steel_monolith": [el("foot", [3, 0, 6], [13, 2, 10], "sheet"), el("lower", [4, 2, 7], [10, 8, 9], "steel"),
                                      el("middle", [6, 8, 7], [12, 12, 9], "steel"), el("upper", [5, 12, 7], [9, 16, 9], "steel")],
        "weathering_steel_ring": [el("bottom", [4, 0, 6], [12, 3, 10], "sheet"), el("left", [1, 3, 7], [4, 13, 9], "steel"),
                                  el("right", [12, 3, 7], [15, 13, 9], "steel"), el("top", [4, 13, 7], [12, 16, 9], "steel")],
    }
    for name, elements in sculptures.items():
        model(name, {"steel": steel, "sheet": sheet, "particle": steel}, elements)
        block = "%s:block/%s/block" % (M, name)
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
            "axis=x": {"model": block, "y": 90}, "axis=y": {"model": block}, "axis=z": {"model": block}}})

    for name, inset in (("weathering_steel_planter", 2), ("weathering_steel_trough_planter", 0)):
        a, b = inset, 16 - inset
        model(name, {"steel": t("weathering_sheeting"), "soil": soil, "particle": t("weathering_sheeting")},
              [el("floor", [a + 1, 0, a + 1], [b - 1, 1, b - 1], "steel"),
               el("north", [a, 0, a], [b, 16, a + 1], "steel"), el("south", [a, 0, b - 1], [b, 16, b], "steel"),
               el("west", [a, 0, a + 1], [a + 1, 16, b - 1], "steel"), el("east", [b - 1, 0, a + 1], [b, 16, b - 1], "steel"),
               el("soil", [a + 1, 1, a + 1], [b - 1, 15, b - 1], "soil")])
        g.cube_blockstate(name)


# id -> (name, pattern, key, count, tooltip summary, condition, behaviour)
BLOCKS = {
    "weathering_steel_girder": ("Weathering Steel Girder", ["PPP", " R ", "PPP"], {"P": PLATE, "R": ROD}, 8,
                                "A rusted _I-beam_ for bridges.", "When placed", "Runs along the face you click."),
    "weathering_steel_truss": ("Weathering Steel Truss", ["RRR", "R R", "RRR"], {"R": ROD}, 8,
                               "An open _cross-braced_ frame.", "When stacked", "Builds bridge sides and towers."),
    "weathering_belt_canopy": ("Weathering Belt Canopy", ["PPP", "R R"], {"P": PLATE, "R": ROD}, 4,
                               "A _rain roof_ for an outdoor belt.", "Placed above a belt, looking along it",
                               "Nothing can be _grabbed by hand_ or _dropped onto the belt_ there."),
    "rail_freight_buffer": ("Rail Freight Buffer", ["PCP", "BCB", "PMP"],
                            {"P": PLATE, "C": CASE, "B": "minecraft:barrel", "M": "thermal_mechanism"}, 1,
                            "A buffer stop with a _54 slot store_.", "With a chest or hopper minecart at its face",
                            "Takes _one stack_ every 8 ticks. Redstone pauses it."),
    "weathering_steel_monolith": ("Weathering Steel Monolith", [" P ", "PP ", " PP"], {"P": PLATE}, 2,
                                  "A leaning _steel sculpture_.", "Placed against a side", "Turns a quarter."),
    "weathering_steel_ring": ("Weathering Steel Ring", [" P ", "P P", " P "], {"P": PLATE}, 2,
                              "A square-cut _ring sculpture_.", "Placed against a side", "Turns a quarter."),
    "weathering_steel_planter": ("Weathering Steel Planter", ["P P", "PDP", "PPP"], {"P": PLATE, "D": "minecraft:dirt"}, 4,
                                 "A tall _planter_ filled with soil.", "On top", "Flowers and saplings grow in it."),
    "weathering_steel_trough_planter": ("Weathering Steel Trough Planter", ["PDP", "PPP"],
                                        {"P": PLATE, "D": "minecraft:dirt"}, 4,
                                        "A full-width _planter_ for rows.", "On top", "Flowers and saplings grow in it."),
}


def data():
    for block, (_, pattern, key, count, *_rest) in BLOCKS.items():
        g.shaped("crafting/steel_variants/" + block, pattern, key, block, count)
        g.loot(block)
    ids = list(BLOCKS) + [waxed + prefix + "weathering_steel_sheeting" + suffix
                          for waxed in ("", "waxed_") for prefix, *_rest in STAGES for suffix, _ in SHAPES]
    g.tag("minecraft:block/mineable/pickaxe", ids)
    g.tag("minecraft:block/needs_iron_tool", ids)
    g.tag("minecraft:block/slabs", [i for i in ids if i.endswith("_slab")])
    g.tag("minecraft:block/stairs", [i for i in ids if i.endswith("_stairs")])


def lang():
    key = "advancements.%s.steel_variants.freight_buffer" % M
    g.write_json(g.DATA / "advancement/steel_variants/freight_buffer.json", {
        "display": {"icon": {"id": g.ref("rail_freight_buffer")}, "title": {"translate": key + ".title"},
                    "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "criteria": {"done": {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:block_state_property", "block": g.ref("rail_freight_buffer")}]}}},
        "parent": M + ":steel_variants/weathering_steel"})
    entries = {key + ".title": "End of the Line", key + ".description": "Place a Rail Freight Buffer"}
    for block, (name, _, _, _, summary, condition, behaviour) in BLOCKS.items():
        entries["block.%s.%s" % (M, block)] = name
        entries.update(g.tooltip("block.%s.%s" % (M, block), summary, (condition, behaviour)))
    for waxed, waxed_name in (("", ""), ("waxed_", "Waxed ")):
        for prefix, stage_name, *_rest in STAGES:
            for suffix, shape_name in SHAPES:
                entries["block.%s.%s%sweathering_steel_sheeting%s" % (M, waxed, prefix, suffix)] = (
                    waxed_name + stage_name + "Weathering Steel Sheeting" + shape_name)
    entries["%s.info.steel_variants.patina" % M] = (
        "Weathering Steel Sheeting, made from Weathering Cladding Sheets, rusts in four stages like copper. Honeycomb keeps a "
        "stage for good; an axe scrapes wax or a stage off.")
    entries["%s.info.steel_variants.freight_buffer" % M] = (
        "A 54 slot store with a buffer beam. A chest or hopper minecart stopped against its face is emptied into it, one stack "
        "every 8 ticks. Redstone pauses that. Hoppers, funnels and comparators work on it.")
    g.lang(entries)


if __name__ == "__main__":
    textures()
    sheeting()
    structures()
    data()
    lang()
