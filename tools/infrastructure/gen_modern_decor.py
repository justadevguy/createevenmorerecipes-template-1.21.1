#!/usr/bin/env python3
"""Generates Infrastructure stage I10 (Modern Decor: Steel and paint): textures, models, blockstates, item models,
loot tables and the crafting / stonecutting recipes. Hand-written: the Java (infrastructure/decor/modern), lang, tags.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_modern_decor.py

Blocks (62): steel_plating (+ _slab, _stairs, _wall), steel_bars, steel_chain, steel_door, steel_trapdoor,
steel_shutter, steel_i_beam, hazard_plating (+ _slab, _stairs; blockstate `facing` turns the stripes), pipe_rack and
<color>_painted_steel_plating (+ _slab, _stairs) for the 16 dye colours.

Textures (steel ramp #202226 > #35393F > #454A52 > #838D9C > #9AA6B8): the painted plating is the same panel map
as the steel plating pushed through a ramp of the dye colour, so the panel seams stay dark.
Everything is deterministic: a rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "foundry"))
import gen_material_textures as gm  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
TEX = ASSETS / "textures"
MOD = "createevenmorerecipes"
DIR = "infrastructure"

STEEL = gm.evenly("#202226", "#35393F", "#454A52", "#838D9C", "#9AA6B8")
ramp_colour, noise, blank, put = gm.ramp_colour, gm.noise, gm.blank, gm.put

DYES = {
    "white": "#F9FFFE", "orange": "#F9801D", "magenta": "#C74EBD", "light_blue": "#3AB3DA", "yellow": "#FED83D",
    "lime": "#80C71F", "pink": "#F38BAA", "gray": "#474F52", "light_gray": "#9D9D97", "cyan": "#169C9C",
    "purple": "#8932B8", "blue": "#3C44AA", "brown": "#835432", "green": "#5E7C16", "red": "#B02E26",
    "black": "#1D1D21",
}
NAMES = {c: c.replace("_", " ").title() for c in DYES}


def dye_ramp(colour):
    r, g, b = gm.hexc(colour)
    # lift very dark dyes a little so the panels stay readable
    r, g, b = (round(v * 0.85 + 0x40 * 0.15) for v in (r, g, b))

    def scale(f):
        return "#%02X%02X%02X" % tuple(min(255, round(v * f)) for v in (r, g, b))

    def toward_white(f):
        return "#%02X%02X%02X" % tuple(round(v + (255 - v) * f) for v in (r, g, b))

    return gm.evenly(scale(0.28), scale(0.55), scale(0.8), scale(1.0), toward_white(0.35))


def st(t, ramp=STEEL):
    return ramp_colour(ramp, t)


# ---------------------------------------------------------------------------------------------------------------
# Textures
# ---------------------------------------------------------------------------------------------------------------

def save_tex(img, rel):
    path = TEX / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def write_json(rel, obj):
    path = ASSETS / rel if not rel.startswith("data/") else DATA / rel[len("data/"):]
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def plating(ramp):
    """Four 8x8 panels: lit top/left edge, dark seam bottom/right, two bolts per panel."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            lx, ly = x % 8, y % 8
            t = 0.5 + (noise(x, y, 101) - 0.5) * 0.1
            if lx == 7 or ly == 7:
                t = 0.1
            elif lx == 0 or ly == 0:
                t = 0.74
            if (lx, ly) in ((2, 2), (5, 5)):
                t = 0.92
            elif (lx, ly) in ((3, 3), (6, 6)):
                t = 0.18
            put(px, x, y, st(t, ramp))
    return img


def bars():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in (7, 8):
            t = 0.7 if x == 7 else 0.3
            t += (noise(x, y, 111) - 0.5) * 0.12
            if y in (4, 11):
                t += 0.2
            if y in (0, 15):
                t -= 0.12
            put(px, x, y, st(t))
    return img


def chain():
    """Vanilla chain layout: columns 0-2 and 3-5 are the two crossed faces. Links alternate between flat and edge."""
    img = blank()
    px = img.load()
    for y in range(16):
        flat_first = (y // 8) % 2 == 0
        ph = y % 8
        for face, x0 in ((0, 0), (1, 3)):
            flat = flat_first if face == 0 else not flat_first
            if flat:
                cols = (0, 1, 2) if ph in (0, 7) else (0, 2)
            else:
                cols = (1,)
            for c in cols:
                t = 0.62 if c < 2 else 0.3
                t += (noise(x0 + c, y, 121) - 0.5) * 0.14
                put(px, x0 + c, y, st(t))
    return img


def chain_item():
    img = blank()
    px = img.load()
    for i, y in enumerate(range(1, 15, 3)):
        x = 14 - y
        flat = i % 2 == 0
        pts = [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1), (x - 1, y + 2), (x, y + 2), (x + 1, y - 1)]
        for dx, dy in pts if flat else pts[:4]:
            if 0 <= dx < 16 and 0 <= dy < 16:
                put(px, dx, dy, st(0.8 if (dx + dy) % 2 == 0 else 0.35))
    return img


def door(top):
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.46 + (noise(x, y, 131 + top) - 0.5) * 0.1
            if x in (0, 15) or (y == 0 and top) or (y == 15 and not top):
                t = 0.15
            elif x in (1, 14) or (y == 1 and top) or (y == 14 and not top):
                t = 0.7 if x < 8 else 0.28
            elif top and y in (4, 6, 8) and 3 <= x <= 12:
                t = 0.08                                      # vent slits
            elif top and y in (5, 7, 9) and 3 <= x <= 12:
                t = 0.7
            put(px, x, y, st(t))
    if True:
        hy = (13, 14) if top else (1, 2)                      # lock plate and handle at the door's far edge
        for y in hy:
            for x in (11, 12, 13):
                put(px, x, y, st(0.95 if y == hy[0] else 0.4))
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        if (top and y == 3) or (not top and y == 12):
            put(px, x, y, st(0.9))
    return img


def door_item():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(4, 12):
            t = 0.48 + (noise(x, y, 141) - 0.5) * 0.1
            if x in (4, 11) or y in (0, 15):
                t = 0.15
            elif x == 5 or y == 1:
                t = 0.72
            elif y == 7:
                t = 0.2
            put(px, x, y, st(t))
    for (x, y) in ((9, 8), (9, 9)):
        put(px, x, y, st(0.95))
    return img


def trapdoor():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.44 + (noise(x, y, 151) - 0.5) * 0.1
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0:
                t = 0.14
            elif edge == 1:
                t = 0.74 if (x < 8 and y < 8) or x == 1 or y == 1 else 0.26
            elif x in (7, 8) or y in (7, 8):
                t = 0.22 if (x == 7 or y == 7) else 0.58
            if (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
                t = 0.92
            put(px, x, y, st(t))
    return img


def shutter():
    """Horizontal slats (3 px lit-to-dark) with a 1 px gap of transparency, a frame post on each side."""
    img = blank()
    px = img.load()
    for y in range(16):
        r = y % 4
        for x in range(16):
            if r == 3 and 2 <= x <= 13:
                continue
            t = (0.78, 0.55, 0.28, 0.12)[r] + (noise(x, y, 161) - 0.5) * 0.08
            if x in (0, 1, 14, 15):
                t = 0.62 if x in (0, 1) else 0.3
                t += (noise(x, y, 162) - 0.5) * 0.08
            put(px, x, y, st(t))
    return img


def i_beam():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.5 + (noise(x, y, 171) - 0.5) * 0.12 + (0.12 if x % 5 == 0 else 0)
            if y in (0, 15) or x in (0, 15):
                t = 0.2
            elif y in (1, 14):
                t = 0.78
            put(px, x, y, st(t))
    return img


def hazard():
    """Diagonal yellow / black stripes, period 8 so it tiles; a 1 px darker rim along the stripe edges."""
    yellow = gm.evenly("#8A6A00", "#C9A100", "#F2C800", "#FFE04A")
    black = gm.evenly("#0C0C0D", "#17171A", "#26262B", "#34343A")
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            band = ((x + y) // 4) % 2
            inner = (x + y) % 4
            t = 0.55 + (noise(x, y, 181) - 0.5) * 0.18
            if inner in (0, 3):
                t -= 0.22
            elif inner == 1:
                t += 0.2
            if x in (0, 15) or y in (0, 15):
                t -= 0.1
            put(px, x, y, ramp_colour(yellow if band == 0 else black, t))
    return img


def pipe_rack():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.48 + (noise(x, y, 191) - 0.5) * 0.12
            if x in (0, 15) or y in (0, 15):
                t = 0.14
            elif x in (1, 14) or y in (1, 14):
                t = 0.72 if (x == 1 or y == 1) else 0.28
            if (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)):
                t = 0.92
            put(px, x, y, st(t))
    return img


# ---------------------------------------------------------------------------------------------------------------
# Models, blockstates, loot
# ---------------------------------------------------------------------------------------------------------------

def tex(name):
    return "%s:block/%s/%s" % (MOD, DIR, name)


def mref(name):
    return "%s:block/%s/%s" % (MOD, DIR, name)


def model(name, obj):
    write_json("models/block/%s/%s.json" % (DIR, name), obj)


def item_model(block_id, parent=None, texture=None, handheld=False):
    if texture:
        write_json("models/item/%s.json" % block_id, {"parent": "minecraft:item/generated", "textures": {"layer0": texture}})
    else:
        write_json("models/item/%s.json" % block_id, {"parent": parent})


def loot(block_id, kind="plain"):
    name = "%s:%s" % (MOD, block_id)
    if kind == "slab":
        entry = {"type": "minecraft:item", "functions": [
            {"add": False, "conditions": [{"block": name, "condition": "minecraft:block_state_property",
                                           "properties": {"type": "double"}}],
             "count": 2.0, "function": "minecraft:set_count"},
            {"function": "minecraft:explosion_decay"}], "name": name}
        pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry]}
    elif kind == "door":
        pool = {"rolls": 1.0, "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": name}],
                "conditions": [{"block": name, "condition": "minecraft:block_state_property",
                                "properties": {"half": "lower"}},
                               {"condition": "minecraft:survives_explosion"}]}
    else:
        pool = {"rolls": 1.0, "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": name}],
                "conditions": [{"condition": "minecraft:survives_explosion"}]}
    write_json("data/loot_table/blocks/%s.json" % block_id, {
        "type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)})


ROT = {"east": 0, "south": 90, "west": 180, "north": 270}


def stairs_blockstate(block_id):
    variants = {}
    for facing, base in ROT.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                right = shape.endswith("right") or shape == "straight"
                if half == "bottom":
                    y = base if right else base - 90
                else:
                    y = base + 90 if shape.endswith("right") else base
                y %= 360
                mdl = {"straight": "", "inner": "_inner", "outer": "_outer"}[shape.split("_")[0]]
                entry = {"model": mref("%s_stairs%s" % (block_id, mdl))}
                if half == "top":
                    entry["x"] = 180
                if y:
                    entry["y"] = y
                if "x" in entry or "y" in entry:
                    entry["uvlock"] = True
                variants["facing=%s,half=%s,shape=%s" % (facing, half, shape)] = entry
    return {"variants": variants}


def wall_blockstate(block_id):
    parts = [{"when": {"up": "true"}, "apply": {"model": mref(block_id + "_post")}}]
    for key, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for height, suffix in (("low", "side"), ("tall", "side_tall")):
            apply = {"model": mref("%s_%s" % (block_id, suffix)), "uvlock": True}
            if y:
                apply["y"] = y
            parts.append({"when": {key: height}, "apply": apply})
    return {"multipart": parts}


def plating_set(block_id, texture, recipes, *, wall=False, full_model=None, full_stone=None):
    """Models and blockstates of a full block (unless `full_model` is given), slab, stairs and optional wall.

    `full_model`: the model the double slab uses (the full block is written by the caller)."""
    t = tex(texture)
    faces = {"bottom": t, "top": t, "side": t, "particle": t}
    if full_model is None:
        model(block_id, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
        write_json("blockstates/%s.json" % block_id, {"variants": {"": {"model": mref(block_id)}}})
        item_model(block_id, mref(block_id))
        full_model = mref(block_id)
    loot(block_id)
    # slab
    model(block_id + "_slab", {"parent": "minecraft:block/slab", "textures": faces})
    model(block_id + "_slab_top", {"parent": "minecraft:block/slab_top", "textures": faces})
    write_json("blockstates/%s_slab.json" % block_id, {"variants": {
        "type=bottom": {"model": mref(block_id + "_slab")}, "type=top": {"model": mref(block_id + "_slab_top")},
        "type=double": {"model": full_model}}})
    item_model(block_id + "_slab", mref(block_id + "_slab"))
    loot(block_id + "_slab", "slab")
    # stairs
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        model("%s_stairs%s" % (block_id, suffix), {"parent": "minecraft:block/" + parent, "textures": faces})
    write_json("blockstates/%s_stairs.json" % block_id, stairs_blockstate(block_id))
    item_model(block_id + "_stairs", mref(block_id + "_stairs"))
    loot(block_id + "_stairs")
    if wall:
        wt = {"wall": t, "particle": t}
        for suffix in ("post", "side", "side_tall", "inventory"):
            model("%s_wall_%s" % (block_id, suffix), {"parent": "minecraft:block/" + ("wall_inventory" if suffix == "inventory" else "template_wall_" + suffix), "textures": wt})
        write_json("blockstates/%s_wall.json" % block_id, wall_blockstate(block_id + "_wall"))
        item_model(block_id + "_wall", mref(block_id + "_wall_inventory"))
        loot(block_id + "_wall")


def recipe(path, obj):
    write_json("data/recipe/%s.json" % path, obj)


def craft_shaped(rid, pattern, key, result, count):
    recipe("crafting/%s/decor/modern/%s" % (DIR, rid), {
        "type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
        "key": {k: ({"tag": v[1:]} if v.startswith("#") else {"item": v}) for k, v in key.items()},
        "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def craft_shapeless(rid, ingredients, result, count):
    recipe("crafting/%s/decor/modern/%s" % (DIR, rid), {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [{"tag": i[1:]} if i.startswith("#") else {"item": i} for i in ingredients],
        "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def cut(rid, source, result, count):
    recipe("stonecutting/%s/decor/modern/%s" % (DIR, rid), {
        "type": "minecraft:stonecutting", "ingredient": {"item": "%s:%s" % (MOD, source)},
        "result": {"id": "%s:%s" % (MOD, result), "count": count}})


def derived_recipes(block_id, wall=False):
    me = "%s:%s" % (MOD, block_id)
    craft_shaped(block_id + "_slab", ["###"], {"#": me}, block_id + "_slab", 6)
    craft_shaped(block_id + "_stairs", ["#  ", "## ", "###"], {"#": me}, block_id + "_stairs", 4)
    cut("%s_slab_from_%s" % (block_id, block_id), block_id, block_id + "_slab", 2)
    cut("%s_stairs_from_%s" % (block_id, block_id), block_id, block_id + "_stairs", 1)
    if wall:
        craft_shaped(block_id + "_wall", ["###", "###"], {"#": me}, block_id + "_wall", 6)
        cut("%s_wall_from_%s" % (block_id, block_id), block_id, block_id + "_wall", 1)


# ---------------------------------------------------------------------------------------------------------------

def door_models():
    for half in ("bottom", "top"):
        for hinge in ("left", "right"):
            for opened in ("", "_open"):
                name = "steel_door_%s_%s%s" % (half, hinge, opened)
                model(name, {"parent": "minecraft:block/door_%s_%s%s" % (half, hinge, opened),
                             "render_type": "minecraft:cutout",
                             "textures": {"top": tex("steel_door_top"), "bottom": tex("steel_door_bottom")}})
    variants = {}
    for facing, base in ROT.items():
        for half in ("lower", "upper"):
            h = "bottom" if half == "lower" else "top"
            for hinge in ("left", "right"):
                for opened in ("false", "true"):
                    y = base + ((90 if hinge == "left" else -90) if opened == "true" else 0)
                    y %= 360
                    entry = {"model": mref("steel_door_%s_%s%s" % (h, hinge, "_open" if opened == "true" else ""))}
                    if y:
                        entry["y"] = y
                    variants["facing=%s,half=%s,hinge=%s,open=%s" % (facing, half, hinge, opened)] = entry
    write_json("blockstates/steel_door.json", {"variants": variants})
    write_json("models/item/steel_door.json", {"parent": "minecraft:item/generated",
                                               "textures": {"layer0": "%s:item/%s/steel_door" % (MOD, DIR)}})
    loot("steel_door", "door")


def trapdoor_models(block_id, texture):
    t = tex(texture)
    for m in ("bottom", "top", "open"):
        model("%s_%s" % (block_id, m), {"parent": "minecraft:block/template_trapdoor_" + m,
                                        "render_type": "minecraft:cutout", "textures": {"texture": t}})
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for half in ("bottom", "top"):
            variants["facing=%s,half=%s,open=false" % (facing, half)] = {"model": mref("%s_%s" % (block_id, half))}
            opened = {"model": mref(block_id + "_open")}
            if y:
                opened["y"] = y
            variants["facing=%s,half=%s,open=true" % (facing, half)] = opened
    write_json("blockstates/%s.json" % block_id, {"variants": variants})
    item_model(block_id, mref(block_id + "_bottom"))
    loot(block_id)


def bars_models():
    t = tex("steel_bars")
    for m in ("post", "post_ends", "side", "side_alt", "cap", "cap_alt"):
        model("steel_bars_" + m, {"parent": "minecraft:block/iron_bars_" + m, "render_type": "minecraft:cutout_mipped",
                                  "textures": {"particle": t, "bars": t, "edge": t}})

    def part(m, when=None, y=0):
        apply = {"model": mref("steel_bars_" + m)}
        if y:
            apply["y"] = y
        entry = {"apply": apply}
        if when:
            entry["when"] = when
        return entry

    n, e, s, w = "north", "east", "south", "west"
    write_json("blockstates/steel_bars.json", {"multipart": [
        part("post_ends"),
        part("post", {e: "false", n: "false", s: "false", w: "false"}),
        part("cap", {e: "false", n: "true", s: "false", w: "false"}),
        part("cap", {e: "true", n: "false", s: "false", w: "false"}, 90),
        part("cap_alt", {e: "false", n: "false", s: "true", w: "false"}),
        part("cap_alt", {e: "false", n: "false", s: "false", w: "true"}, 90),
        part("side", {n: "true"}), part("side", {e: "true"}, 90),
        part("side_alt", {s: "true"}), part("side_alt", {w: "true"}, 90)]})
    item_model("steel_bars", texture=t)
    loot("steel_bars")


def chain_models():
    model("steel_chain", {"parent": "minecraft:block/chain", "render_type": "minecraft:cutout",
                          "textures": {"all": tex("steel_chain"), "particle": tex("steel_chain")}})
    write_json("blockstates/steel_chain.json", {"variants": {
        "axis=y": {"model": mref("steel_chain")},
        "axis=z": {"model": mref("steel_chain"), "x": 90},
        "axis=x": {"model": mref("steel_chain"), "x": 90, "y": 90}}})
    write_json("models/item/steel_chain.json", {"parent": "minecraft:item/generated", "textures": {
        "layer0": "%s:item/%s/steel_chain" % (MOD, DIR)}})
    loot("steel_chain")


def box(frm, to, texture="#t", rot=0):
    return {"from": frm, "to": to, "faces": {f: {"texture": texture} for f in ("down", "up", "north", "south", "west", "east")}}


def i_beam_models():
    t = {"particle": tex("steel_i_beam"), "t": tex("steel_i_beam")}
    model("steel_i_beam_x", {"textures": t, "elements": [
        box([0, 13, 3], [16, 16, 13]), box([0, 3, 6], [16, 13, 10]), box([0, 0, 3], [16, 3, 13])]})
    model("steel_i_beam_y", {"textures": t, "elements": [
        box([3, 0, 0], [13, 16, 3]), box([6, 0, 3], [10, 16, 13]), box([3, 0, 13], [13, 16, 16])]})
    model("steel_i_beam_post_top", {"textures": t, "elements": [box([5, 13, 5], [11, 16, 11])]})
    model("steel_i_beam_post_bottom", {"textures": t, "elements": [box([5, 0, 5], [11, 3, 11])]})
    write_json("blockstates/steel_i_beam.json", {"multipart": [
        {"when": {"axis": "x"}, "apply": {"model": mref("steel_i_beam_x")}},
        {"when": {"axis": "z"}, "apply": {"model": mref("steel_i_beam_x"), "y": 90}},
        {"when": {"axis": "y"}, "apply": {"model": mref("steel_i_beam_y")}},
        {"when": {"top": "true"}, "apply": {"model": mref("steel_i_beam_post_top")}},
        {"when": {"bottom": "true"}, "apply": {"model": mref("steel_i_beam_post_bottom")}}]})
    item_model("steel_i_beam", mref("steel_i_beam_x"))
    loot("steel_i_beam")


def pipe_rack_models():
    t = {"particle": tex("pipe_rack"), "t": tex("pipe_rack")}
    els = []
    for e in (0, 14):
        els += [box([e, 0, 0], [e + 2, 2, 16]), box([e, 14, 0], [e + 2, 16, 16]),
                box([e, 2, 0], [e + 2, 14, 2]), box([e, 2, 14], [e + 2, 14, 16])]
    els += [box([2, 0, 0], [14, 2, 2]), box([2, 0, 14], [14, 2, 16]), box([2, 14, 0], [14, 16, 2]),
            box([2, 14, 14], [14, 16, 16])]
    model("pipe_rack", {"render_type": "minecraft:cutout", "textures": t, "elements": els})
    write_json("blockstates/pipe_rack.json", {"variants": {
        "axis=x": {"model": mref("pipe_rack")}, "axis=z": {"model": mref("pipe_rack"), "y": 90}}})
    item_model("pipe_rack", mref("pipe_rack"))
    loot("pipe_rack")


def hazard_models():
    t = tex("hazard_plating")
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        name = "hazard_plating_r%d" % rot
        model(name, {"textures": {"particle": t, "t": t}, "elements": [{
            "from": [0, 0, 0], "to": [16, 16, 16],
            "faces": {f: ({"texture": "#t", "cullface": f} | ({"rotation": rot} if rot else {}))
                      for f in ("down", "up", "north", "south", "west", "east")}}]})
        variants["facing=" + facing] = {"model": mref(name)}
    write_json("blockstates/hazard_plating.json", {"variants": variants})
    item_model("hazard_plating", mref("hazard_plating_r0"))


# ---------------------------------------------------------------------------------------------------------------

def main():
    steel_tex = plating(STEEL)
    save_tex(steel_tex, "block/%s/steel_plating.png" % DIR)
    for c, hexv in DYES.items():
        save_tex(plating(dye_ramp(hexv)), "block/%s/%s_painted_steel_plating.png" % (DIR, c))
    save_tex(bars(), "block/%s/steel_bars.png" % DIR)
    save_tex(chain(), "block/%s/steel_chain.png" % DIR)
    save_tex(chain_item(), "item/%s/steel_chain.png" % DIR)
    save_tex(door(False), "block/%s/steel_door_bottom.png" % DIR)
    save_tex(door(True), "block/%s/steel_door_top.png" % DIR)
    save_tex(door_item(), "item/%s/steel_door.png" % DIR)
    save_tex(trapdoor(), "block/%s/steel_trapdoor.png" % DIR)
    save_tex(shutter(), "block/%s/steel_shutter.png" % DIR)
    save_tex(i_beam(), "block/%s/steel_i_beam.png" % DIR)
    save_tex(hazard(), "block/%s/hazard_plating.png" % DIR)
    save_tex(pipe_rack(), "block/%s/pipe_rack.png" % DIR)

    plating_set("steel_plating", "steel_plating", None, wall=True)
    hazard_models()
    plating_set("hazard_plating", "hazard_plating", None, full_model=mref("hazard_plating_r0"))
    loot("hazard_plating")
    for c in DYES:
        plating_set("%s_painted_steel_plating" % c, "%s_painted_steel_plating" % c, None)
    bars_models()
    chain_models()
    door_models()
    trapdoor_models("steel_trapdoor", "steel_trapdoor")
    trapdoor_models("steel_shutter", "steel_shutter")
    i_beam_models()
    pipe_rack_models()

    P, I, R = "#createevenmorerecipes:gated/plates/steel", "#createevenmorerecipes:gated/ingots/steel", "#createevenmorerecipes:gated/rods/steel"
    bolts = "%s:steel_bolts" % MOD
    sp = "%s:steel_plating" % MOD
    craft_shaped("steel_plating", ["PB", "BP"], {"P": P, "B": bolts}, "steel_plating", 4)
    derived_recipes("steel_plating", wall=True)
    craft_shaped("steel_bars", ["###", "###"], {"#": I}, "steel_bars", 16)
    craft_shaped("steel_chain", ["R", "R"], {"R": R}, "steel_chain", 2)
    craft_shaped("steel_door", ["##", "##", "##"], {"#": P}, "steel_door", 3)
    craft_shaped("steel_trapdoor", ["##", "##"], {"#": P}, "steel_trapdoor", 1)
    craft_shaped("steel_shutter", ["PRP", "PRP"], {"P": P, "R": R}, "steel_shutter", 2)
    craft_shaped("steel_i_beam", ["PPP", " I ", "PPP"], {"P": P, "I": I}, "steel_i_beam", 6)
    craft_shaped("pipe_rack", ["R R", "PPP", "R R"], {"R": R, "P": P}, "pipe_rack", 4)
    craft_shapeless("hazard_plating", [sp] * 4 + ["minecraft:yellow_dye", "minecraft:black_dye"], "hazard_plating", 4)
    derived_recipes("hazard_plating")
    for c in DYES:
        pid = "%s_painted_steel_plating" % c
        dye = "minecraft:%s_dye" % c
        craft_shaped(pid, ["SSS", "SDS", "SSS"], {"S": sp, "D": dye}, pid, 8)
        # the file name differs from the result id: the re-dye recipe
        craft_shaped(pid + "_redye", ["SSS", "SDS", "SSS"],
                     {"S": "#%s:painted_steel_plating" % MOD, "D": dye}, pid, 8)
        derived_recipes(pid)


if __name__ == "__main__":
    main()
