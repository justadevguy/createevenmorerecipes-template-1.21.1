#!/usr/bin/env python3
"""Frontier FR11: textures, models, blockstates, item models and loot tables of the Galvanized Casing and Decor.

Usage (from the repo root, needs Pillow; the client jar must be in the Gradle cache):

    python3 tools/frontier/gen_galvanized_decor.py

Blocks: galvanized_casing, galvanized_encased_shaft / _cogwheel / _large_cogwheel, galvanized_iron_bars,
galvanized_chain, corrugated_galvanized_roofing (+ _stairs, _slab), galvanized_gutter, galvanized_duct,
galvanized_lamp. All drop themselves, except the encased blocks (they drop the plain Shaft / Cogwheel / Large Cogwheel,
the casing is lost, as with every Create casing) and the double slab (2 slabs).

Textures (Galvanized ramp #4F5862 > #7D8792 > #A9B3BC > #D3DAE0 with the crystalline grain spangle of
gen_materials.py, here fainter):
  block/galvanized_casing(_connected / _end / _opening), block/galvanized_encased_cogwheel_side(_connected)
                                  every texture of the Steel Casing, recoloured (the 128x128 connected sheet wraps the
                                  spangle per 16 px tile so every tile matches)
  block/galvanized_iron_bars      two 2 px bars on transparency (columns 7-8, the only ones the vanilla models show)
  block/galvanized_chain          vanilla chain, recoloured; item/galvanized_chain the item sprite
  block/corrugated_galvanized_roofing   vertical ridges, 4 px period (lit, lit, shadow, shadow), rivets at the top
  block/galvanized_gutter         a plain plate with a rolled lip line and a seam
  block/galvanized_duct / _duct_end / _duct_flange   riveted sheet-metal duct, dark opening, flange collar
  block/galvanized_lamp_cage / galvanized_lamp / galvanized_lamp_on   the cage lattice (transparent windows), the bulb
Models: vanilla iron bars / chain / stairs / slab models with our textures; the gutter, duct and lamp are element
models. Every texture with transparency uses a cutout render type. A rerun leaves git status clean.
"""

import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE.parent / "foundry"))
sys.path.insert(0, str(HERE))
from workshop_common import (ASSETS, CLIENT_JAR, TEXTURES, box, luminance, minecraft_texture, ramp_colour,  # noqa: E402
                             save_texture, write_model)
from gen_materials import GALVANIZED, grain_shift  # noqa: E402
from gen_material_textures import noise  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
SPANGLE = 0.6          # fraction of the full-strength grain shift of the sheet textures


def tex(name):
    return "%s:block/%s" % (MOD, name)


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def g(t, x=0, y=0, spangle=True):
    """A ramp colour at brightness t, with the grain shift of pixel (x, y) on mid and light tones."""
    if spangle and t > 0.3:
        t += grain_shift(x % 16, y % 16, wrap=True) * SPANGLE
    return ramp_colour(GALVANIZED, t) + (255,)


# ---------------------------------------------------------------------------------------------------------------
# Textures
# ---------------------------------------------------------------------------------------------------------------

def recolour_tiles(img):
    """The Steel Casing's texture on the Galvanized ramp (luminance stretched over the image), spangle per 16 px tile."""
    img = img.convert("RGBA")
    src = img.load()
    lums = [luminance(src[x, y]) for y in range(img.height) for x in range(img.width) if src[x, y][3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            px[x, y] = g((luminance(p) - lo) / span, x, y)[:3] + (p[3],)
    return out


CASING_NAMES = ["casing", "casing_connected", "casing_end", "casing_opening",
                "encased_cogwheel_side", "encased_cogwheel_side_connected"]


def casing_textures():
    for name in CASING_NAMES:
        save_texture("block/galvanized_" + name, recolour_tiles(Image.open(TEXTURES / ("block/steel_%s.png" % name))))


def blank():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def bars():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in (7, 8):
            t = 0.7 if x == 7 else 0.34
            t += (noise(x, y, 5) - 0.5) * 0.1
            if y in (3, 12):
                t += 0.18
            if y in (0, 15):
                t -= 0.12
            px[x, y] = g(t, x, y)
    return img


def chain_textures():
    steel = None
    for path in ("block/chain", "item/chain"):
        src = minecraft_texture(path)
        lums = [luminance(p) for p in src.getdata() if p[3] > 0]
        lo, hi = min(lums), max(lums)
        out = Image.new("RGBA", src.size, (0, 0, 0, 0))
        sp, px = src.load(), out.load()
        for y in range(src.height):
            for x in range(src.width):
                p = sp[x, y]
                if p[3] > 0:
                    px[x, y] = ramp_colour(GALVANIZED, 0.05 + 0.95 * (luminance(p) - lo) / ((hi - lo) or 1.0)) + (p[3],)
        save_texture(path.replace("chain", "galvanized_chain"), out)


def roofing():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            k = x % 4
            t = (0.80, 0.68, 0.30, 0.46)[k] + (noise(x, y, 11) - 0.5) * 0.05
            if y == 0:
                t += 0.08
            if y == 15:
                t -= 0.12
            if y in (1, 8, 14) and k in (0, 1) and x % 8 < 2:
                t = 0.95 if y == 1 else t      # a pair of rivets on the ridge tops, top row only
            px[x, y] = g(t, x, y)
    return img


def gutter():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.55 + (noise(x, y, 21) - 0.5) * 0.08
            if y == 0:
                t = 0.88                       # lit rolled lip
            elif y == 1:
                t = 0.30
            elif y == 15:
                t = 0.18
            if x in (0, 15):
                t -= 0.1
            px[x, y] = g(t, x, y)
    return img


def duct():
    """Riveted sheet metal: seam rows at 0 and 8, rivets near the seams, a lit edge column."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.58 + (noise(x, y, 31) - 0.5) * 0.08
            if y in (0, 8):
                t = 0.86
            elif y in (1, 9):
                t = 0.26
            if x == 2:
                t += 0.1
            if x == 13:
                t -= 0.12
            if y in (3, 11) and x in (4, 11):
                t = 0.95
            px[x, y] = g(t, x, y)
    return img


def duct_end():
    """The open end: a rim, then a dark interior with faint ribs."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge <= 2:
                t = 0.72 if (x + y) < 16 else 0.42
            elif edge == 3:
                t = 0.12
            else:
                t = 0.02 + 0.05 * ((x + y) % 3 == 0) + (noise(x, y, 41) - 0.5) * 0.03
            px[x, y] = g(t, x, y, spangle=edge <= 2)
    return img


def duct_flange():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.7 + (noise(x, y, 51) - 0.5) * 0.08
            if (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13), (7, 1), (8, 14), (1, 7), (14, 8)):
                t = 0.97
            elif min(x, y, 15 - x, 15 - y) == 0:
                t = 0.3
            px[x, y] = g(t, x, y)
    return img


def lamp_cage():
    """A 2 px frame, a centre mullion and diagonal braces on transparency (the bulb shows through the windows)."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge <= 1:
                t = 0.8 if edge == 0 else 0.42
            elif x in (7, 8) or y in (7, 8):
                t = 0.72 if x == 7 or y == 7 else 0.36
            else:
                continue
            px[x, y] = g(t + (noise(x, y, 61) - 0.5) * 0.06, x, y)
    return img


def lamp(on):
    """The bulb: four glass panes divided by a cross; unlit is dull grey-blue glass, lit a hot yellow-white."""
    ramp = ([(0.0, (0xB8, 0x86, 0x28)), (0.5, (0xF6, 0xC8, 0x4C)), (1.0, (0xFF, 0xF2, 0xB8))] if on else
            [(0.0, (0x32, 0x38, 0x3E)), (0.5, (0x4F, 0x58, 0x62)), (1.0, (0x7D, 0x87, 0x92))])
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5
            t = (1.0 - d * 0.7 if on else 0.55 - d * 0.35) + (noise(x, y, 71 + on) - 0.5) * 0.08
            if x in (7, 8) or y in (7, 8):
                t -= 0.25
            px[x, y] = ramp_colour(ramp, t) + (255,)
    return img


def textures():
    casing_textures()
    save_texture("block/galvanized_iron_bars", bars())
    chain_textures()
    save_texture("block/corrugated_galvanized_roofing", roofing())
    save_texture("block/galvanized_gutter", gutter())
    save_texture("block/galvanized_duct", duct())
    save_texture("block/galvanized_duct_end", duct_end())
    save_texture("block/galvanized_duct_flange", duct_flange())
    save_texture("block/galvanized_lamp_cage", lamp_cage())
    save_texture("block/galvanized_lamp", lamp(False))
    save_texture("block/galvanized_lamp_on", lamp(True))


# ---------------------------------------------------------------------------------------------------------------
# Loot tables
# ---------------------------------------------------------------------------------------------------------------

def loot(block_id, drop=None, double_slab=False):
    entry = {"type": "minecraft:item", "name": drop or "%s:%s" % (MOD, block_id)}
    pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry]}
    if double_slab:
        entry["functions"] = [
            {"function": "minecraft:set_count", "add": False, "count": 2.0, "conditions": [{
                "condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block_id),
                "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    else:
        pool["conditions"] = [{"condition": "minecraft:survives_explosion"}]
    return {"type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)}


def loot_tables():
    drops = {
        "galvanized_casing": None, "galvanized_iron_bars": None, "galvanized_chain": None,
        "corrugated_galvanized_roofing": None, "corrugated_galvanized_roofing_stairs": None,
        "galvanized_gutter": None, "galvanized_duct": None, "galvanized_lamp": None,
        "galvanized_encased_shaft": "create:shaft", "galvanized_encased_cogwheel": "create:cogwheel",
        "galvanized_encased_large_cogwheel": "create:large_cogwheel",
    }
    for block_id, drop in drops.items():
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id, drop))
    write_json(DATA / "loot_table/blocks/corrugated_galvanized_roofing_slab.json",
               loot("corrugated_galvanized_roofing_slab", double_slab=True))


# ---------------------------------------------------------------------------------------------------------------
# Models and blockstates
# ---------------------------------------------------------------------------------------------------------------

def bs(name, obj):
    write_json(ASSETS / "blockstates" / (name + ".json"), obj)


def item_model(name, obj):
    write_json(ASSETS / "models/item" / (name + ".json"), obj)


def item_block_parent(name, model=None):
    item_model(name, {"parent": "%s:block/%s" % (MOD, model or name)})


def casing_models():
    cast = lambda n: "createevenmorerecipes:block/galvanized_" + n  # noqa: E731
    write_model("block/galvanized_casing", {"parent": "minecraft:block/cube_all", "textures": {"all": cast("casing")}})
    bs("galvanized_casing", {"variants": {"": {"model": tex("galvanized_casing")}}})
    item_block_parent("galvanized_casing")

    shaft_tex = {"casing": cast("casing"), "opening": cast("casing_opening")}
    write_model("block/galvanized_encased_shaft", {"parent": "create:block/encased_shaft/block", "textures": shaft_tex})
    item_model("galvanized_encased_shaft", {"parent": "create:block/encased_shaft/item", "textures": shaft_tex})
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}
    bs("galvanized_encased_shaft", {"variants": {
        "axis=%s" % a: {"model": tex("galvanized_encased_shaft"), "uvlock": True, **r} for a, r in rot.items()}})

    for kind, big in (("cogwheel", False), ("large_cogwheel", True)):
        base = "encased_large_cogwheel" if big else "encased_cogwheel"
        side = cast("encased_cogwheel_side_connected" if big else "encased_cogwheel_side")
        textures = {"1": cast("casing_end"), "4": cast("casing_opening"), "casing": cast("casing"),
                    "particle": cast("casing"), "side": side}
        suffixes = {(False, False): "", (False, True): "_top", (True, False): "_bottom", (True, True): "_top_bottom"}
        parents = {"": "block", "_top": "block_top", "_bottom": "block_bottom", "_top_bottom": "block_top_bottom"}
        for suffix, parent in parents.items():
            write_model("block/galvanized_encased_%s%s" % (kind, suffix),
                        {"parent": "create:block/%s/%s" % (base, parent), "textures": textures})
        item_model("galvanized_encased_" + kind, {"parent": "create:block/%s/item" % base, "textures": {
            "1": cast("casing_end"), "casing": cast("casing"), "particle": cast("casing"), "side": side}})
        variants = {}
        for axis, r in {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}.items():
            for (bottom, top), suffix in suffixes.items():
                variants["axis=%s,bottom_shaft=%s,top_shaft=%s" % (axis, str(bottom).lower(), str(top).lower())] = {
                    "model": tex("galvanized_encased_%s%s" % (kind, suffix)), **r}
        bs("galvanized_encased_" + kind, {"variants": variants})


def bars_models():
    t = tex("galvanized_iron_bars")
    for m in ("post", "post_ends", "side", "side_alt", "cap", "cap_alt"):
        write_model("block/galvanized_iron_bars_" + m, {
            "parent": "minecraft:block/iron_bars_" + m, "render_type": "minecraft:cutout_mipped",
            "textures": {"particle": t, "bars": t, "edge": t}})

    def part(model, when=None, y=0):
        apply = {"model": tex("galvanized_iron_bars_" + model)}
        if y:
            apply["y"] = y
        return {"apply": apply, **({"when": when} if when else {})}

    n, e, s, w = "north", "east", "south", "west"
    bs("galvanized_iron_bars", {"multipart": [
        part("post_ends"),
        part("post", {e: "false", n: "false", s: "false", w: "false"}),
        part("cap", {e: "false", n: "true", s: "false", w: "false"}),
        part("cap", {e: "true", n: "false", s: "false", w: "false"}, 90),
        part("cap_alt", {e: "false", n: "false", s: "true", w: "false"}),
        part("cap_alt", {e: "false", n: "false", s: "false", w: "true"}, 90),
        part("side", {n: "true"}),
        part("side", {e: "true"}, 90),
        part("side_alt", {s: "true"}),
        part("side_alt", {w: "true"}, 90)]})
    item_model("galvanized_iron_bars", {"parent": "minecraft:item/generated", "textures": {"layer0": t}})


def chain_models():
    t = tex("galvanized_chain")
    write_model("block/galvanized_chain", {
        "parent": "minecraft:block/chain", "render_type": "minecraft:cutout",
        "textures": {"particle": t, "all": t}})
    bs("galvanized_chain", {"variants": {
        "axis=x": {"model": tex("galvanized_chain"), "x": 90, "y": 90},
        "axis=y": {"model": tex("galvanized_chain")},
        "axis=z": {"model": tex("galvanized_chain"), "x": 90}}})
    item_model("galvanized_chain", {"parent": "minecraft:item/generated",
                                    "textures": {"layer0": "%s:item/galvanized_chain" % MOD}})


def roofing_models():
    t = tex("corrugated_galvanized_roofing")
    side = {"bottom": t, "top": t, "side": t}
    write_model("block/corrugated_galvanized_roofing", {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
    for suffix, parent in (("_stairs", "stairs"), ("_stairs_inner", "inner_stairs"), ("_stairs_outer", "outer_stairs"),
                           ("_slab", "slab"), ("_slab_top", "slab_top")):
        write_model("block/corrugated_galvanized_roofing" + suffix, {"parent": "minecraft:block/" + parent, "textures": side})
    bs("corrugated_galvanized_roofing", {"variants": {"": {"model": t}}})
    # stairs: vanilla's blockstate (rotations, uvlock) with our models
    with zipfile.ZipFile(CLIENT_JAR) as z:
        vanilla = json.loads(z.read("assets/minecraft/blockstates/oak_stairs.json"))["variants"]
    stairs = {}
    for key, entry in vanilla.items():
        entry = dict(entry)
        entry["model"] = entry["model"].replace("minecraft:block/oak_stairs", "%s:block/corrugated_galvanized_roofing_stairs" % MOD)
        stairs[key] = entry
    bs("corrugated_galvanized_roofing_stairs", {"variants": stairs})
    item_block_parent("corrugated_galvanized_roofing_stairs", "corrugated_galvanized_roofing_stairs")
    bs("corrugated_galvanized_roofing_slab", {"variants": {
        "type=bottom": {"model": tex("corrugated_galvanized_roofing_slab")},
        "type=top": {"model": tex("corrugated_galvanized_roofing_slab_top")},
        "type=double": {"model": t}}})
    item_block_parent("corrugated_galvanized_roofing_slab", "corrugated_galvanized_roofing_slab")
    item_block_parent("corrugated_galvanized_roofing")


def gutter_models():
    """North-facing: a trough 5 px deep on the north edge at the top of the block, running along x. `left` / `right`
    are the ends (west / east for north); an end with no neighbouring gutter gets a cap."""
    t = "#t"
    textures = {"particle": tex("galvanized_gutter"), "t": tex("galvanized_gutter")}
    base = [box([0, 10, 0], [16, 11, 5], t), box([0, 10, 0], [16, 16, 1], t), box([0, 10, 4], [16, 14, 5], t)]
    write_model("block/galvanized_gutter", {"textures": textures, "elements": base})
    write_model("block/galvanized_gutter_cap_left", {"textures": textures, "elements": [box([0, 10, 1], [1, 15, 4], t)]})
    write_model("block/galvanized_gutter_cap_right", {"textures": textures, "elements": [box([15, 10, 1], [16, 15, 4], t)]})
    parts = []
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        rot = {"y": y} if y else {}
        parts.append({"when": {"facing": facing}, "apply": {"model": tex("galvanized_gutter"), **rot}})
        parts.append({"when": {"facing": facing, "left": "false"}, "apply": {"model": tex("galvanized_gutter_cap_left"), **rot}})
        parts.append({"when": {"facing": facing, "right": "false"}, "apply": {"model": tex("galvanized_gutter_cap_right"), **rot}})
    bs("galvanized_gutter", {"multipart": parts})
    item_model("galvanized_gutter", {"parent": tex("galvanized_gutter"), "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [0, -2, 0], "scale": [0.8, 0.8, 0.8]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, -2, 0], "scale": [0.8, 0.8, 0.8]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]}}})


def duct_models():
    """Vertical model; the body is 12x12 (2-14). `top` / `bottom` flanges are a 1 px collar around the end."""
    textures = {"particle": tex("galvanized_duct"), "duct": tex("galvanized_duct"),
                "end": tex("galvanized_duct_end"), "flange": tex("galvanized_duct_flange")}
    body = box([2, 0, 2], [14, 16, 14], {"north": "#duct", "south": "#duct", "east": "#duct", "west": "#duct",
                                         "up": "#end", "down": "#end"})

    def collar(y0, y1):
        faces_ud = ("up", "down")
        return [
            box([1, y0, 1], [15, y1, 2], "#flange", ("north", "east", "west", "up", "down")),
            box([1, y0, 14], [15, y1, 15], "#flange", ("south", "east", "west", "up", "down")),
            box([1, y0, 2], [2, y1, 14], "#flange", ("west",) + faces_ud),
            box([14, y0, 2], [15, y1, 14], "#flange", ("east",) + faces_ud),
        ]

    variants = {}
    for name, top, bottom in (("duct", False, False), ("duct_top", True, False), ("duct_bottom", False, True),
                              ("duct_both", True, True)):
        elements = [body] + (collar(14, 16) if top else []) + (collar(0, 2) if bottom else [])
        write_model("block/galvanized_" + name, {"textures": textures, "elements": elements})
        variants[(top, bottom)] = "galvanized_" + name
    # Which end of the model faces the block's positive side: y axis up; x axis (x=90, y=90) east; z axis (x=90) north,
    # i.e. the NEGATIVE side. `neg` / `pos` = connected on that side; a flange shows on an unconnected end.
    states = {}
    for axis, rot, top_is_pos in (("x", {"x": 90, "y": 90}, True), ("y", {}, True), ("z", {"x": 90}, False)):
        for neg in (True, False):
            for pos in (True, False):
                top_conn = pos if top_is_pos else neg
                bottom_conn = neg if top_is_pos else pos
                model = variants[(not top_conn, not bottom_conn)]
                states["axis=%s,neg=%s,pos=%s" % (axis, str(neg).lower(), str(pos).lower())] = {
                    "model": tex(model), **rot}
    bs("galvanized_duct", {"variants": states})
    item_model("galvanized_duct", {"parent": tex("galvanized_duct_both")})


def lamp_models():
    cage = tex("galvanized_lamp_cage")
    for lit in (False, True):
        bulb = tex("galvanized_lamp_on" if lit else "galvanized_lamp")
        faces = {f: {"texture": "#bulb", **({"light_emission": 15} if lit else {})}
                 for f in ("north", "east", "south", "west", "up", "down")}
        write_model("block/galvanized_lamp" + ("_on" if lit else ""), {
            "render_type": "minecraft:cutout",
            "textures": {"particle": bulb, "bulb": bulb, "cage": cage},
            "elements": [{"from": [2, 2, 2], "to": [14, 14, 14], "faces": faces},
                         box([0, 0, 0], [16, 16, 16], "#cage")]})
    bs("galvanized_lamp", {"variants": {
        "lit=false": {"model": tex("galvanized_lamp")}, "lit=true": {"model": tex("galvanized_lamp_on")}}})
    item_block_parent("galvanized_lamp")


def main():
    textures()
    casing_models()
    bars_models()
    chain_models()
    roofing_models()
    gutter_models()
    duct_models()
    lamp_models()
    loot_tables()
    print("wrote the Galvanized Casing and Decor assets")


if __name__ == "__main__":
    main()
