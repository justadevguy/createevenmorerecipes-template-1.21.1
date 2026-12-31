#!/usr/bin/env python3
"""Steel Variants, chat 6: White Iron. The two White Iron Ball Mills, the Jaw Crusher, Shot Blaster, Bulk Chute and the
textures of the cobbled and ribbed decor.

    python3 tools/steelvariants/gen_white_iron.py && python3 tools/decor/gen_decor.py     (after gen_steel_variants.py)

Owns: their textures, models, blockstates, item models, loot, crafting and `shot_blasting` recipes, advancements and lang
keys. Java: `steelvariants/WhiteIron`; guide: `guide/systems/steel-variants.md`.
"""
import json
import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

sys.path.append(str(g.TOOLS / "frontier"))
import gen_tanning as tan  # noqa: E402

M = g.MOD
BLOCK = g.ASSETS / "textures/block"
MODELS = g.ASSETS / "models"
CASING, SHEET = M + ":block/white_iron_casing", M + ":block/white_iron_sheet_block"
LIGHT = (214, 218, 222)

MACHINES = ["white_iron_ball_mill", "compressed_white_iron_ball_mill", "white_iron_jaw_crusher", "shot_blaster"]


def read(path):
    return json.loads(path.read_text())


def whiten(src, dst):
    """A pale, slightly blue-white copy of a texture that keeps its shading."""
    img = Image.open(BLOCK / (src + ".png")).convert("RGBA")
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, gr, b, a = px[x, y]
            lum = (r * 3 + gr * 6 + b) / 10
            px[x, y] = tuple(min(255, int(c * (0.35 + lum / 190))) for c in LIGHT) + (a,)
    (BLOCK / dst).parent.mkdir(parents=True, exist_ok=True)
    img.save(BLOCK / (dst + ".png"))
    return M + ":block/" + dst


def speckle(name, shade):
    rng = random.Random(name)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = shade(x, y) + rng.randint(-8, 8)
            px[x, y] = tuple(max(0, min(255, c + v)) for c in (190, 194, 198)) + (255,)
    img.save(BLOCK / "steel_variants" / (name + ".png"))


def decor_textures():
    def cobble(x, y):
        row = y // 5
        cx = (x + row * 3) % 7
        return -55 if y % 5 == 4 or cx == 6 else 18 if y % 5 == 0 or cx == 0 else 0

    speckle("cobbled_white_iron", cobble)
    speckle("ribbed_white_iron", lambda x, y: (28, 8, -18, -38)[y % 4])


def ball_mills():
    for prefix, block in (("", "white_iron_ball_mill"), ("compressed_", "compressed_white_iron_ball_mill")):
        textures = {side: whiten("revolution/%sball_mill_%s" % (prefix, side), "steel_variants/%s_%s" % (block, side))
                    for side in ("top", "side", "bottom")}
        g.write_json(MODELS / ("block/%s.json" % block), {"parent": "minecraft:block/cube_bottom_top", "textures": textures})
        states = read(g.ASSETS / "blockstates/ball_mill.json")
        for variant in states["variants"].values():
            variant["model"] = M + ":block/" + block
        g.write_json(g.ASSETS / ("blockstates/%s.json" % block), states)
        g.block_item(block, "%s:block/%s" % (M, block))


def jaw_crusher():
    block = "white_iron_jaw_crusher"
    swap = {"create:block/andesite_casing": CASING, "create:block/andesite_block": SHEET,
            "minecraft:block/polished_andesite": SHEET, "minecraft:block/stripped_spruce_log": CASING}
    for part in ("block", "item", "rotor"):
        model = read(MODELS / ("block/jaw_crusher/%s.json" % part))
        model["textures"] = {k: swap.get(v, v) for k, v in model.get("textures", {}).items()}
        g.write_json(MODELS / ("block/%s/%s.json" % (block, part)), model)
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s/block" % (M, block)}}})
    g.write_json(MODELS / ("item/%s.json" % block), {"parent": "%s:block/%s/item" % (M, block)})


def shot_blaster():
    tex = {"casing": CASING, "sheet": SHEET, "dark": "minecraft:block/deepslate_bricks",
           "stone": "minecraft:block/smooth_stone", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
           "particle": SHEET}
    box = tan.box
    frame = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth"),
             *[box([x, 4, z], [x + 2, 14, z + 2], "#sheet", name="post%d" % i)
               for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)])],
             box([3, 4, 3], [13, 6, 13], "#stone", name="table"),
             box([0, 14, 0], [16, 16, 2], "#casing", name="hood_n"), box([0, 14, 14], [16, 16, 16], "#casing", name="hood_s"),
             box([0, 6, 2], [1, 14, 14], "#dark", name="curtain_w"), box([15, 6, 2], [16, 14, 14], "#dark", name="curtain_e")]
    wheel = [tan.shaft([7, 6, 7], [9, 12, 9]), box([4, 10, 7], [12, 12, 9], "#sheet", name="vane_x"),
             box([7, 10, 4], [9, 12, 12], "#sheet", name="vane_z")]

    def keys(elements):
        return tuple(dict.fromkeys(["casing", *(f["texture"].lstrip("#") for e in elements for f in e["faces"].values())]))

    tan.machine("shot_blaster", tex, frame, keys(frame), "wheel", wheel, keys(wheel))


def bulk_chute():
    block = "white_iron_bulk_chute"
    textures = {"millworks/steel_chute": whiten("millworks/steel_chute", "steel_variants/white_iron_bulk_chute"),
                "millworks/steel_chute_hole": whiten("millworks/steel_chute_hole", "steel_variants/white_iron_bulk_chute_hole"),
                "millworks/steel_chute_large": whiten("millworks/steel_chute_large", "steel_variants/white_iron_bulk_chute_large")}
    swap = {M + ":block/" + old: new for old, new in textures.items()}
    swap[M + ":block/steel_sheet_block"] = SHEET
    for source in sorted((MODELS / "block/millworks/steel_chute").glob("*.json")):
        model = read(source)
        model["textures"] = {k: swap.get(v, v) for k, v in model["textures"].items()}
        model["render_type"] = "minecraft:cutout_mipped"  # the chute holes; the Steel Chute gets its layer in TransportClient
        g.write_json(MODELS / ("block/%s/%s" % (block, source.name)), model)
    states = (g.ASSETS / "blockstates/steel_chute.json").read_text().replace("millworks/steel_chute/", block + "/")
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), json.loads(states))
    g.write_json(MODELS / ("item/%s.json" % block), {"parent": "%s:block/%s/block" % (M, block)})


PLATE, GEAR = "#%s:gated/plates/white_iron" % M, "#%s:gated/gears/white_iron" % M
MECH, BALL, CASE = "thermal_mechanism", "white_iron_grinding_ball", "white_iron_casing"

CRAFTING = {
    "white_iron_ball_mill": (["PBP", "GUG", "PMP"], {"P": PLATE, "B": BALL, "G": GEAR, "U": "ball_mill", "M": MECH}, 1),
    "compressed_white_iron_ball_mill": (["BBB", "GUG", " M "], {"B": "white_iron_sheet_block", "G": GEAR,
                                                               "U": "white_iron_ball_mill", "M": MECH}, 1),
    "white_iron_jaw_crusher": (["PMP", "GXG", "PCP"], {"P": PLATE, "M": MECH, "G": GEAR, "X": "jaw_crusher", "C": CASE}, 1),
    "shot_blaster": (["PMP", "SBS", "PCP"], {"P": PLATE, "M": MECH, "S": "create:shaft", "B": BALL, "C": CASE}, 1),
    "white_iron_bulk_chute": (["P", "C", "P"], {"P": PLATE, "C": "steel_chute"}, 1),
}

# input -> finish
BLASTING = {
    "minecraft:stone": "minecraft:smooth_stone", "minecraft:sandstone": "minecraft:smooth_sandstone",
    "minecraft:red_sandstone": "minecraft:smooth_red_sandstone", "minecraft:quartz_block": "minecraft:smooth_quartz",
    "minecraft:basalt": "minecraft:smooth_basalt", "minecraft:andesite": "minecraft:polished_andesite",
    "minecraft:diorite": "minecraft:polished_diorite", "minecraft:granite": "minecraft:polished_granite",
    "minecraft:blackstone": "minecraft:polished_blackstone", "minecraft:tuff": "minecraft:polished_tuff",
    "minecraft:cobbled_deepslate": "minecraft:polished_deepslate",
    **{"%s_weathering_steel_sheeting%s" % (stage, shape): "weathering_steel_sheeting" + shape
       for stage in ("exposed", "weathered", "oxidized") for shape in ("", "_slab", "_stairs")},
}


def data():
    for result, (pattern, key, count) in CRAFTING.items():
        g.shaped("crafting/steel_variants/" + result, pattern, key, result, count)
    for source, result in BLASTING.items():
        g.processing("shot_blasting", "shot_blasting/" + source.split(":")[-1], [source], [result], time=60)
    blocks = MACHINES + ["white_iron_bulk_chute"]
    for block in blocks:
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", blocks)
    g.tag("minecraft:block/needs_iron_tool", blocks)


ADVANCEMENTS = {
    "white_iron_ball_mill": ("white_iron_ball_mill", "Ground Fine", "Place a White Iron Ball Mill"),
    "shot_blaster": ("shot_blaster", "Good as New", "Place a Shot Blaster"),
}


def advancements():
    lang = {}
    for name, (icon, title, description) in ADVANCEMENTS.items():
        key = "advancements.%s.steel_variants.%s" % (M, name)
        lang[key + ".title"], lang[key + ".description"] = title, description
        g.write_json(g.DATA / ("advancement/steel_variants/%s.json" % name), {
            "display": {"icon": {"id": g.ref(icon)}, "title": {"translate": key + ".title"},
                        "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "criteria": {"done": {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": g.ref(icon)}]}}},
            "requirements": [["done"]], "parent": M + ":steel_variants/white_iron"})
    return lang


def lang():
    entries = advancements()
    names = {"white_iron_ball_mill": "White Iron Ball Mill",
             "compressed_white_iron_ball_mill": "Compressed White Iron Ball Mill",
             "white_iron_jaw_crusher": "White Iron Jaw Crusher", "shot_blaster": "Shot Blaster",
             "white_iron_bulk_chute": "White Iron Bulk Chute"}
    for block, name in names.items():
        entries["block.%s.%s" % (M, block)] = name

    def tip(id_, summary, *pairs):
        entries.update(g.tooltip("block.%s.%s" % (M, id_), summary, *pairs))

    tip("white_iron_ball_mill", "A Ball Mill lined with _White Iron_.",
        ("With White Iron Grinding Balls", "Grinds _2.5x_ as fast. Balls wear away slowly."))
    tip("compressed_white_iron_ball_mill", "A Ball Mill that grinds a whole _batch_ at once.",
        ("With White Iron Grinding Balls", "Up to _16 items_ per cycle, at 2.5x speed."))
    tip("white_iron_jaw_crusher", "A Jaw Crusher with _wear-proof_ jaws.",
        ("When powered from below", "Crushes twice as fast as the Jaw Crusher."))
    tip("shot_blaster", "Peens _stone_ smooth and strips _patina_.",
        ("When powered from below", "Takes one block at a time."))
    tip("white_iron_bulk_chute", "A chute that moves _whole stacks_.",
        ("Joins Steel Chutes", "Takes up to 64 items at a time."))
    entries.update({
        "%s.recipe.shot_blasting" % M: "Shot Blasting",
        "%s.info.steel_variants.white_iron_ball_mill" % M:
            "The White Iron Ball Mill runs crushing and milling recipes. Right-click it with balls: a charge of White Iron "
            "Grinding Balls grinds at 2.5x and loses one ball in every 64 items on average (Cast Iron and Steel balls work "
            "too). Yields never change. The Compressed mill grinds up to 16 items per cycle for 8x the stress.",
        "%s.info.steel_variants.white_iron_jaw_crusher" % M:
            "The White Iron Jaw Crusher (shaft below, 8 SU per RPM) runs Jaw Crushing recipes at twice the Jaw Crusher's speed.",
        "%s.info.steel_variants.shot_blaster" % M:
            "The Shot Blaster (shaft below, 6 SU per RPM) peens stone, sandstone, quartz and other rock to their smooth or "
            "polished forms, and blasts exposed, weathered or oxidised Weathering Steel Sheeting bright again.",
        "%s.info.steel_variants.bulk_chute" % M:
            "The White Iron Bulk Chute takes up to 64 items per extraction. It connects to Steel Chutes and to other "
            "White Iron Bulk Chutes.",
    })
    g.lang(entries)


if __name__ == "__main__":
    decor_textures()
    ball_mills()
    jaw_crusher()
    shot_blaster()
    bulk_chute()
    data()
    lang()
