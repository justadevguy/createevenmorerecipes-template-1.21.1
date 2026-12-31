#!/usr/bin/env python3
"""Oil Works S4 (materials and decor): textures, models, blockstates, item models, loot tables, tags, recipes and lang of
Petroleum Coke (+ block), Carbon Black, Graphite Electrode, Synthetic Fibre / Fabric, Parachute, Tar Paper, Asphalt
Shingles (+ slab, stairs), Road Markings (white, yellow), Tyre Stack and the Paraffin Candle. Never hand-edit what it
writes.

Usage (from the repo root, needs Pillow and the Gradle caches of the vanilla client jar): python3 tools/oilworks/gen_ow_materials.py

Owns: textures/item/oilworks/, textures/block/oilworks/, models/{item,block}/oilworks..., blockstates and loot tables of
the ids below, recipe/{crafting,stonecutting,filling,item_application,reacting,polymerizing,vulcanizing,pyrolysis,
kiln_firing}/.../oilworks/ (or oilworks_* files), tag entries (mineable/pickaxe, slabs, stairs, candles, the
electrolyzer_electrodes and oilworks_items item tags) and one contiguous lang block (setdefault, so a rerun is clean).
Noise comes from hashes, so a rerun leaves git status clean.
"""

import json
import math
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids"))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from decor_common import *  # noqa: E402,F401,F403
from workshop_common import minecraft_texture  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

RECIPES = DATA / "recipe"
TEX = ASSETS / "textures"
BLK = "block/oilworks/"
ITM = "item/oilworks/"
MC_ITEM_TAGS = RES / "data/minecraft/tags/item"


def rgb(s):
    return hexc(s)


def ramp(*cols):
    return evenly(*cols)


def mod_tex(rel):
    return Image.open(TEX / rel).convert("RGBA")


def grain(img, salt, amount):
    """Hash noise on the luminance of every opaque pixel."""
    img = img.copy()
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            p = px[x, y]
            if p[3]:
                d = int((noise(x, y, salt) - 0.5) * 2 * amount)
                px[x, y] = tuple(max(0, min(255, c + d)) for c in p[:3]) + (p[3],)
    return img


def art(rows, pal):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = rgb(pal[ch]) + (255,)
    return img


def line(px, x0, y0, x1, y1, col):
    steps = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(steps + 1):
        x = round(x0 + (x1 - x0) * i / steps)
        y = round(y0 + (y1 - y0) * i / steps)
        if 0 <= x < 16 and 0 <= y < 16:
            px[x, y] = tuple(col) + (255,)


# ---- Palettes ---------------------------------------------------------------------------------------------------

COKE = ramp("#100D12", "#221C26", "#3A3042", "#5C4F6A")
WAX = ramp("#8A8470", "#C4BEA8", "#E8E4D2", "#FBF9EE")
SHINGLE = [rgb(c) for c in ("#3E434C", "#484E58", "#535A66", "#444A52")]
RUBBER_RAMP = ramp("#08080A", "#141416", "#232327", "#3A3A40")


def rubber(t):
    return ramp_colour(RUBBER_RAMP, t)


# ---- Item textures ----------------------------------------------------------------------------------------------

def petroleum_coke():
    src = mod_tex("item/coke.png")
    img = gm.recolour(src, COKE)
    img = grain(img, 101, 9)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and noise(x, y, 103) > 0.93:        # the oily blue-violet sheen of cracked coke
                px[x, y] = (86, 78, 128, 255)
    return img


def carbon_black():
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".......KK.......",
        "......KkkK......",
        ".....KkhkkK.....",
        "....KkkkkkkK....",
        "...KkkhkkkkkK...",
        "..KkkkkkkhkkkK..",
        ".KkkhkkkkkkkkkK.",
        ".KkkkkkkhkkkkkK.",
        "..KKKKKKKKKKKK..",
        "................",
    ]
    img = art(rows, {"K": "060608", "k": "141418", "h": "2A2A32"})
    img = grain(img, 105, 5)
    px = img.load()
    for (x, y) in ((8, 8), (6, 11), (10, 10), (4, 12), (11, 12)):
        px[x, y] = (74, 74, 88, 255)
    return img


def graphite_electrode():
    src = mod_tex("item/fluid_expansion/copper_electrode.png")
    img = gm.recolour(src, ramp("#232428", "#43464D", "#70747E", "#B2B7C0"))
    return grain(img, 107, 6)


def synthetic_fibre():
    """A skein: three tilted loops of pale strands tied in the middle."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    cols = [rgb(c) for c in ("#9CD2DC", "#CDEEF2", "#F4FCFC")]
    tilt = math.radians(-35)
    for k, (rx, ry) in enumerate(((6.6, 3.6), (5.6, 2.8), (4.6, 2.0))):
        for i in range(90):
            a = i * math.tau / 90
            ex, ey = rx * math.cos(a), ry * math.sin(a)
            x = round(7.5 + ex * math.cos(tilt) - ey * math.sin(tilt))
            y = round(7.5 + ex * math.sin(tilt) + ey * math.cos(tilt))
            if 0 <= x < 16 and 0 <= y < 16:
                px[x, y] = cols[(k + (i // 6)) % 3] + (255,)
    for d in (-2, -1, 0, 1, 2):                             # the tie across the middle
        for e in (0, 1):
            x, y = 7 + d + e, 7 - d
            px[x, y] = rgb("#5E7F8A") + (255,)
    return img


def synthetic_fabric():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    a, b = rgb("#D4E2EE"), rgb("#B4C8DA")
    for y in range(2, 14):
        for x in range(2, 14):
            c = a if (x + y) % 2 == 0 else b
            if x in (2, 13) or y in (2, 13):                 # stitched hem
                c = rgb("#7E94AA") if (x + y) % 2 == 0 else rgb("#A2B6C8")
            if x - 2 + (13 - y) > 20:                        # a folded corner
                c = tuple(max(0, v - 30) for v in c)
            px[x, y] = c + (255,)
    return grain(img, 109, 4)


def parachute():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    red, white = rgb("#C83A32"), rgb("#EFEFEA")
    for y in range(1, 8):
        for x in range(16):
            dx, dy = (x - 7.5) / 7.6, (y - 7.5) / 6.8
            if dx * dx + dy * dy <= 1.0:
                base = red if (x // 3) % 2 == 0 else white
                shade = 1.1 - (y - 1) * 0.045
                px[x, y] = tuple(min(255, int(v * shade)) for v in base) + (255,)
    for x in range(0, 16, 3):                               # scalloped hem
        if px[x, 7][3]:
            px[x, 8] = rgb("#8E2A24") + (255,)
    cord = rgb("#6E6A60")
    for x in (1, 7, 14):
        line(px, x, 8, 8, 13, cord)
    for x in (4, 11):
        line(px, x, 8, 8, 13, cord)
    for y in (13, 14):
        for x in (7, 8, 9):
            px[x, y] = rgb("#5A3E24") + (255,)
    return img


def tar_paper():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(3, 14):
        for x in range(2, 14):
            n = noise(x, y, 111)
            c = (24 + int(n * 14), 22 + int(n * 12), 26 + int(n * 12))
            if x < 4:                                        # the unsoaked paper edge
                c = (214, 198, 160) if n > 0.3 else (194, 178, 142)
            elif x == 4 and n > 0.4:
                c = (110, 96, 76)
            elif noise(x, y, 113) > 0.88:
                c = (58, 54, 62)
            px[x, y] = c + (255,)
    return img


def paraffin_candle_item():
    return gm.recolour(minecraft_texture("item/candle"), WAX)


# ---- Block textures ---------------------------------------------------------------------------------------------

def petroleum_coke_block():
    img = gm.recolour(mod_tex("block/coke_block.png"), COKE)
    img = grain(img, 121, 8)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if noise(x, y, 123) > 0.95:
                px[x, y] = (88, 80, 130, 255)
    return img


def asphalt_shingles():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        row, ry = y // 4, y % 4
        off = 0 if row % 2 == 0 else 2
        for x in range(16):
            xx = (x + off) % 16
            tab, rx = xx // 4, xx % 4
            c = SHINGLE[int(noise(row, tab, 125) * 4) % 4]
            c = tuple(c[i] + int((noise(x, y, 127) - 0.5) * 14) for i in range(3))
            if ry == 3:                                       # shadow under the tab
                c = tuple(int(v * 0.55) for v in c)
            elif ry == 0:
                c = tuple(min(255, int(v * 1.12)) for v in c)
            if rx == 0 and ry != 3:                           # the gap between two tabs
                c = tuple(int(v * 0.62) for v in c)
            px[x, y] = tuple(max(0, min(255, v)) for v in c) + (255,)
    return img


def road_top(kind):
    img = mod_tex("block/asphalt.png")
    px = img.load()
    for y in range(16):
        for x in range(16):
            n = noise(x, y, 131)
            if kind == "white":
                on = x in (7, 8) and y <= 9                   # a dashed centre line, tiles into a road
                paint = (236, 236, 228) if n > 0.12 else (150, 150, 146)
            else:
                on = x in (5, 6, 9, 10)                       # a double yellow line
                paint = (232, 186, 36) if n > 0.1 else (150, 120, 30)
            if on and noise(x, y, 133) > 0.07:
                px[x, y] = paint + (255,)
    return img


def tyre_side():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        ry = y % 8
        for x in range(16):
            n = noise(x, y, 141)
            c = rubber(0.3 + n * 0.4) if ry not in (0, 7) else rubber(1.0 if ry == 0 else 0.0)
            if ry in (2, 3, 4, 5) and (x % 4) == 0:           # tread blocks
                c = rubber(0.0)
            if ry == 3 and 5 <= x <= 10 and x % 2 == 1:       # a bit of moulded lettering
                c = (96, 96, 104)
            px[x, y] = tuple(c) + (255,)
    return img


def tyre_top():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            n = noise(x, y, 143)
            if d < 2.6:
                c = (6, 6, 8)
            elif d < 4.4:
                c = (118, 118, 128) if d < 3.6 else (78, 78, 88)
            elif d > 8.0:
                c = (10, 10, 12)
            elif d > 7.0:
                c = (54, 54, 60)
            elif 5.4 < d < 6.2:
                c = (46, 46, 52)
            else:
                c = rubber(0.3 + n * 0.4)
            px[x, y] = tuple(c) + (255,)
    return img


def candle_tex(lit):
    src = minecraft_texture("block/candle_lit" if lit else "block/candle")
    return gm.recolour(src, WAX, pick=lambda p: not (p[0] > 190 and p[2] < 140 and p[0] - p[2] > 80))


# ---- Assets -----------------------------------------------------------------------------------------------------

def mb(name):
    return "%s:block/oilworks/%s" % (MOD, name)


def state(bid, obj):
    write_json(ASSETS / ("blockstates/%s.json" % bid), obj)


def bmodel(name, obj):
    write_json(ASSETS / ("models/block/oilworks/%s.json" % name), obj)


def item_gen(bid, tex):
    write_json(ASSETS / ("models/item/%s.json" % bid),
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:%s" % (MOD, tex)}})


def stairs_states(prefix):
    variants = {}
    for facing, y in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
        for half, xrot in (("bottom", 0), ("top", 180)):
            for shape in ("straight", "outer_right", "outer_left", "inner_right", "inner_left"):
                base = {"straight": "stairs", "outer_right": "stairs_outer", "outer_left": "stairs_outer",
                        "inner_right": "stairs_inner", "inner_left": "stairs_inner"}[shape]
                off = {"straight": 0, "outer_right": 0, "outer_left": -90, "inner_right": 0, "inner_left": -90}[shape]
                if half == "top":
                    off = {"straight": 0, "outer_right": 90, "outer_left": 0, "inner_right": 90, "inner_left": 0}[shape]
                v = {"model": mb(prefix + base)}
                if xrot:
                    v["x"] = xrot
                yy = (y + off) % 360
                if yy:
                    v["y"] = yy
                if xrot or yy:
                    v["uvlock"] = True
                variants["facing=%s,half=%s,shape=%s" % (facing, half, shape)] = v
    return {"variants": variants}


def candle_loot():
    fns = [{"function": "minecraft:set_count", "count": float(n), "add": False, "conditions": [{
        "condition": "minecraft:block_state_property", "block": "%s:paraffin_candle" % MOD,
        "properties": {"candles": str(n)}}]} for n in (2, 3, 4)]
    fns.append({"function": "minecraft:explosion_decay"})
    write_json(DATA / "loot_table/blocks/paraffin_candle.json", {
        "type": "minecraft:block", "random_sequence": "%s:blocks/paraffin_candle" % MOD,
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{
            "type": "minecraft:item", "name": "%s:paraffin_candle" % MOD, "functions": fns}]}]})


ITEMS = ["petroleum_coke", "carbon_black", "graphite_electrode", "synthetic_fibre", "synthetic_fabric", "parachute",
         "tar_paper"]
BLOCKS = ["petroleum_coke_block", "asphalt_shingles", "asphalt_shingles_slab", "asphalt_shingles_stairs",
          "road_marking_white", "road_marking_yellow", "tyre_stack", "paraffin_candle"]


def assets():
    for name, fn in (("petroleum_coke", petroleum_coke), ("carbon_black", carbon_black),
                     ("graphite_electrode", graphite_electrode), ("synthetic_fibre", synthetic_fibre),
                     ("synthetic_fabric", synthetic_fabric), ("parachute", parachute), ("tar_paper", tar_paper),
                     ("paraffin_candle", paraffin_candle_item)):
        save_tex(fn(), ITM + name + ".png")
    for i in ITEMS + ["paraffin_candle"]:
        item_gen(i, ITM + i)

    save_tex(petroleum_coke_block(), BLK + "petroleum_coke_block.png")
    save_tex(asphalt_shingles(), BLK + "asphalt_shingles.png")
    save_tex(road_top("white"), BLK + "road_marking_white_top.png")
    save_tex(road_top("yellow"), BLK + "road_marking_yellow_top.png")
    save_tex(tyre_side(), BLK + "tyre_stack_side.png")
    save_tex(tyre_top(), BLK + "tyre_stack_top.png")
    save_tex(candle_tex(False), BLK + "paraffin_candle.png")
    save_tex(candle_tex(True), BLK + "paraffin_candle_lit.png")

    # cubes
    for b in ("petroleum_coke_block", "asphalt_shingles"):
        bmodel(b, {"parent": "minecraft:block/cube_all", "textures": {"all": mb(b)}})
        state(b, {"variants": {"": {"model": mb(b)}}})
        item_model(b, mb(b))
        loot(b)

    # shingles slab and stairs
    t = {"bottom": mb("asphalt_shingles"), "top": mb("asphalt_shingles"), "side": mb("asphalt_shingles")}
    bmodel("asphalt_shingles_slab", {"parent": "minecraft:block/slab", "textures": t})
    bmodel("asphalt_shingles_slab_top", {"parent": "minecraft:block/slab_top", "textures": t})
    state("asphalt_shingles_slab", {"variants": {
        "type=bottom": {"model": mb("asphalt_shingles_slab")}, "type=top": {"model": mb("asphalt_shingles_slab_top")},
        "type=double": {"model": mb("asphalt_shingles")}}})
    item_model("asphalt_shingles_slab", mb("asphalt_shingles_slab"))
    loot("asphalt_shingles_slab", "slab")
    for n, parent in (("stairs", "stairs"), ("stairs_inner", "inner_stairs"), ("stairs_outer", "outer_stairs")):
        bmodel("asphalt_shingles_" + n, {"parent": "minecraft:block/" + parent, "textures": t})
    state("asphalt_shingles_stairs", stairs_states("asphalt_shingles_"))
    item_model("asphalt_shingles_stairs", mb("asphalt_shingles_stairs"))
    loot("asphalt_shingles_stairs")

    # road markings: the top has the line, the sides are Asphalt; the line runs along the facing axis
    asphalt = "%s:block/asphalt" % MOD
    for c in ("white", "yellow"):
        b = "road_marking_" + c
        bmodel(b, {"parent": "minecraft:block/cube", "textures": {
            "particle": asphalt, "down": asphalt, "up": mb(b + "_top"), "north": asphalt, "south": asphalt,
            "east": asphalt, "west": asphalt}})
        state(b, {"variants": {"facing=%s" % f: ({"model": mb(b), "y": y} if y else {"model": mb(b)})
                               for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        item_model(b, mb(b))
        loot(b)

    # tyre stack
    bmodel("tyre_stack", {"parent": "minecraft:block/cube_column",
                          "textures": {"end": mb("tyre_stack_top"), "side": mb("tyre_stack_side")}})
    state("tyre_stack", {"variants": {"": {"model": mb("tyre_stack")}}})
    item_model("tyre_stack", mb("tyre_stack"))
    loot("tyre_stack")

    # candle: vanilla templates, cutout
    for n, tmpl in ((1, "template_candle"), (2, "template_two_candles"), (3, "template_three_candles"),
                    (4, "template_four_candles")):
        for lit in (False, True):
            tex = mb("paraffin_candle_lit" if lit else "paraffin_candle")
            bmodel("paraffin_candle_%d%s" % (n, "_lit" if lit else ""), {
                "parent": "minecraft:block/" + tmpl, "render_type": "minecraft:cutout",
                "textures": {"all": tex, "particle": tex}})
    state("paraffin_candle", {"variants": {
        "candles=%d,lit=%s" % (n, str(lit).lower()): {"model": mb("paraffin_candle_%d%s" % (n, "_lit" if lit else ""))}
        for n in (1, 2, 3, 4) for lit in (False, True)}})
    candle_loot()


# ---- Recipes ----------------------------------------------------------------------------------------------------

def fluid(name, amount):
    return {"type": "neoforge:single", "fluid": "%s:%s" % (MOD, name), "amount": amount}


def item(spec):
    return ing(spec)


def out(item_id, count=None, amount=None):
    r = {"id": item_id if ":" in item_id else "%s:%s" % (MOD, item_id)}
    if count:
        r["count"] = count
    if amount:
        r["amount"] = amount
    return r


def recipes():
    C = RECIPES / "crafting/oilworks"
    # Petroleum Coke block
    shaped(C / "petroleum_coke_block.json", ["###", "###", "###"], {"#": "petroleum_coke"}, "petroleum_coke_block", 1)
    shapeless(C / "petroleum_coke_from_block.json", ["petroleum_coke_block"], "petroleum_coke", 9, "misc")
    # Synthetic fabric, Parachute
    shaped(C / "synthetic_fabric.json", ["##", "##"], {"#": "synthetic_fibre"}, "synthetic_fabric", 2, "misc")
    shaped(C / "parachute.json", ["FFF", "S S", " S "], {"F": "synthetic_fabric", "S": "minecraft:string"},
           "parachute", 1, "equipment")
    # Paraffin Candle: String over Paraffin Wax
    shaped(C / "paraffin_candle.json", ["S", "W"], {"S": "minecraft:string", "W": "paraffin_wax"}, "paraffin_candle", 4,
           "misc")
    # Shingles and their slab / stairs
    shaped(C / "asphalt_shingles.json", ["TG", "GT"], {"T": "tar_paper", "G": "minecraft:gravel"}, "asphalt_shingles", 4)
    shaped(C / "asphalt_shingles_slab.json", ["###"], {"#": "asphalt_shingles"}, "asphalt_shingles_slab", 6)
    shaped(C / "asphalt_shingles_stairs.json", ["#  ", "## ", "###"], {"#": "asphalt_shingles"},
           "asphalt_shingles_stairs", 4)
    S = RECIPES / "stonecutting/oilworks"
    cutting(S / "asphalt_shingles_slab_from_shingles.json", "asphalt_shingles", "asphalt_shingles_slab", 2)
    cutting(S / "asphalt_shingles_stairs_from_shingles.json", "asphalt_shingles", "asphalt_shingles_stairs", 1)
    # Tyre Stack: a ring of Rubber round Plastic Sheet and Carbon Black
    shaped(C / "tyre_stack.json", ["RPR", "RCR", "RPR"],
           {"R": "rubber", "P": "plastic_sheet", "C": "carbon_black"}, "tyre_stack", 2)

    # Spout: Tar Paper, the road markings
    F = RECIPES / "filling/oilworks"
    write_json(F / "tar_paper.json", {"type": "create:filling", "ingredients": [item("minecraft:paper"),
               fluid("bitumen", 250)], "results": [out("tar_paper")]})
    for c in ("white",):
        write_json(F / "road_marking_white.json", {"type": "create:filling", "ingredients": [
            item("createevenmorerecipes:asphalt"), fluid("road_paint", 125)], "results": [out("road_marking_white")]})
    # Yellow Dye turns a white marking yellow (right click, or a Deployer)
    write_json(RECIPES / "item_application/oilworks/road_marking_yellow.json", {
        "type": "create:item_application", "ingredients": [item("road_marking_white"), item("minecraft:yellow_dye")],
        "results": [out("road_marking_yellow")]})

    # Chemical Reactor (the Retort has no fluid input): thermal black from heavy oil, superheated
    R = RECIPES / "reacting/oilworks"
    write_json(R / "carbon_black_from_fuel_oil.json", {
        "type": "createevenmorerecipes:reacting", "heat_requirement": "superheated", "processing_time": 200,
        "ingredients": [fluid("fuel_oil", 500)], "results": [out("carbon_black", 3), out("fuel_gas", amount=200)]})
    write_json(R / "carbon_black_from_heavy_crude.json", {
        "type": "createevenmorerecipes:reacting", "heat_requirement": "superheated", "processing_time": 300,
        "ingredients": [fluid("heavy_crude", 1000)], "results": [out("carbon_black", 5), out("fuel_gas", amount=150)]})
    # Pyrolysis Retort: items only, so oil sludge is its soot source
    write_json(RECIPES / "pyrolysis/oilworks/oil_sludge_to_carbon_black.json", {
        "type": "createevenmorerecipes:pyrolysis", "heat_requirement": "heated", "processing_time": 200,
        "ingredients": [item("oil_sludge")] * 3, "results": [out("carbon_black"), out("fuel_gas", amount=100)]})

    # Polymerizer, Vulcanizer
    write_json(RECIPES / "polymerizing/oilworks/synthetic_fibre.json", {
        "type": "createevenmorerecipes:polymerizing", "heat_requirement": "heated", "processing_time": 200,
        "ingredients": [fluid("ethylene", 500), fluid("phenol", 250)], "results": [out("synthetic_fibre", 3)]})
    write_json(RECIPES / "vulcanizing/oilworks/rubber_from_latex_and_carbon_black.json", {
        "type": "createevenmorerecipes:vulcanizing", "heat_requirement": "heated", "processing_time": 200,
        "ingredients": [fluid("latex", 250), {"tag": "createevenmorerecipes:sulfur"}, item("carbon_black")],
        "results": [out("rubber", 3)]})

    # Pottery Kiln (no fluid input): 4 Petroleum Coke and a Rosin binder
    write_json(RECIPES / "kiln_firing/oilworks/graphite_electrode.json", {
        "type": "createevenmorerecipes:kiln_firing",
        "ingredients": [item("petroleum_coke")] * 4 + [item("rosin")],
        "results": [out("graphite_electrode")], "processing_time": 400})


# ---- Tags -------------------------------------------------------------------------------------------------------

def tag_file(path, ids):
    """Creates the tag if missing, then appends the missing ids."""
    if not path.exists():
        write_json(path, {"values": []})
    tag_append(path, ids)


def tags():
    mod = lambda ids: ["%s:%s" % (MOD, i) for i in ids]
    tag_append(MC_TAGS / "mineable/pickaxe.json", mod([
        "petroleum_coke_block", "asphalt_shingles", "asphalt_shingles_slab", "asphalt_shingles_stairs",
        "road_marking_white", "road_marking_yellow", "tyre_stack"]))
    tag_append(MC_TAGS / "slabs.json", mod(["asphalt_shingles_slab"]))
    tag_append(MC_TAGS / "stairs.json", mod(["asphalt_shingles_stairs"]))
    tag_append(MC_ITEM_TAGS / "slabs.json", mod(["asphalt_shingles_slab"]))
    tag_append(MC_ITEM_TAGS / "stairs.json", mod(["asphalt_shingles_stairs"]))
    # a candle can be lit with Flint and Steel only if its block is in the candles tag
    tag_file(MC_TAGS / "candles.json", mod(["paraffin_candle"]))
    tag_file(MC_ITEM_TAGS / "candles.json", mod(["paraffin_candle"]))
    tag_file(DATA / "tags/item/electrolyzer_electrodes.json", mod(["copper_electrode", "graphite_electrode"]))
    tag_file(DATA / "tags/item/oilworks_items.json", mod(ITEMS + [
        "petroleum_coke_block", "asphalt_shingles", "asphalt_shingles_slab", "asphalt_shingles_stairs",
        "road_marking_white", "road_marking_yellow", "tyre_stack", "paraffin_candle"]))


# ---- Lang -------------------------------------------------------------------------------------------------------

LANG_BLOCK = {
    "item.createevenmorerecipes.petroleum_coke": "Petroleum Coke",
    "item.createevenmorerecipes.petroleum_coke.tooltip.summary": "A dense, clean fuel left behind when heavy oil is cracked or coked. It burns for _4800 ticks_ (three Coal). It is _not_ coke for the _Blast Furnace_. It is baked into _Graphite Electrodes_.",
    "item.createevenmorerecipes.carbon_black": "Carbon Black",
    "item.createevenmorerecipes.carbon_black.tooltip.summary": "Fine soot from _superheated heavy oil_ in a _Chemical Reactor_ (or _Oil Sludge_ in a _Pyrolysis Retort_). It strengthens _Rubber_ in the _Vulcanizer_ and goes into _Tyre Stacks_.",
    "item.createevenmorerecipes.graphite_electrode": "Graphite Electrode",
    "item.createevenmorerecipes.graphite_electrode.tooltip.summary": "An electrode for the _Electrolyzer_ that lasts _4 times_ as long as a Copper Electrode (_512_ runs instead of 128). Baked from _Petroleum Coke_ in a _Pottery Kiln_.",
    "item.createevenmorerecipes.synthetic_fibre": "Synthetic Fibre",
    "item.createevenmorerecipes.synthetic_fibre.tooltip.summary": "Fibres spun from _Ethylene_ and _Phenol_ in a _Polymerizer_. Weaves into _Synthetic Fabric_.",
    "item.createevenmorerecipes.synthetic_fabric": "Synthetic Fabric",
    "item.createevenmorerecipes.synthetic_fabric.tooltip.summary": "A light, tough cloth: 4 _Synthetic Fibre_ make 2. Sews into a _Parachute_.",
    "item.createevenmorerecipes.parachute": "Parachute",
    "item.createevenmorerecipes.parachute.tooltip.summary": "Hold it in _either hand_ while falling to gain _Slow Falling_. It gives no flight, and does nothing while you stand, swim or glide.",
    "item.createevenmorerecipes.tar_paper": "Tar Paper",
    "item.createevenmorerecipes.tar_paper.tooltip.summary": "_Paper_ soaked in _Bitumen_ (_250 mB_, with a _Spout_). Makes _Asphalt Shingles_.",
    "block.createevenmorerecipes.petroleum_coke_block": "Block of Petroleum Coke",
    "block.createevenmorerecipes.petroleum_coke_block.tooltip.summary": "Nine _Petroleum Coke_ in a block. Burns for _43200 ticks_ (nine times as long as the coke).",
    "block.createevenmorerecipes.asphalt_shingles": "Asphalt Shingles",
    "block.createevenmorerecipes.asphalt_shingles.tooltip.summary": "Overlapping roof tiles of _Tar Paper_ and gravel.",
    "block.createevenmorerecipes.asphalt_shingles_slab": "Asphalt Shingles Slab",
    "block.createevenmorerecipes.asphalt_shingles_stairs": "Asphalt Shingles Stairs",
    "block.createevenmorerecipes.road_marking_white": "White Road Marking",
    "block.createevenmorerecipes.road_marking_white.tooltip.summary": "_Asphalt_ with a painted dashed line (a _Spout_ pours _125 mB_ of _Road Paint_ on an Asphalt block). Walking on it is _30%% faster_, like Asphalt. The line runs the way you face when you place it.",
    "block.createevenmorerecipes.road_marking_yellow": "Yellow Road Marking",
    "block.createevenmorerecipes.road_marking_yellow.tooltip.summary": "A White Road Marking with _Yellow Dye_ applied (right click, or a _Deployer_): a double yellow line. Walking on it is _30%% faster_.",
    "block.createevenmorerecipes.tyre_stack": "Tyre Stack",
    "block.createevenmorerecipes.tyre_stack.tooltip.summary": "A fall onto it costs only _40%%_ of the damage. It does not bounce you.",
    "block.createevenmorerecipes.paraffin_candle": "Paraffin Candle",
    "block.createevenmorerecipes.paraffin_candle.tooltip.summary": "A clean candle of _Paraffin Wax_. Light it with _Flint and Steel_; _four_ fit in one block, and the light grows with each.",
}


def lang_block():
    lang_path = ASSETS / "lang/en_us.json"
    data = json.loads(lang_path.read_text())
    for k, v in LANG_BLOCK.items():
        data[k] = v
    lang_path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    assets()
    recipes()
    tags()
    lang_block()


if __name__ == "__main__":
    main()
