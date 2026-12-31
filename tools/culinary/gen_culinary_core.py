#!/usr/bin/env python3
"""Culinary chat 1: crops, Tea Bush, Grape Trellis, spices, Spice Rack, Well Fed (assets, loot, recipes, tags, lang).
Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/culinary/gen_culinary_core.py

Writes, all under src/main/resources/ and deterministic (a rerun leaves git status clean):
  assets/.../textures/block/culinary/<plant>_stage0..3.png, textures/item/culinary/<item>.png, textures/mob_effect/well_fed.png
  assets/.../models/block/culinary/<plant>_stage0..3.json, spice_rack.json; models/item/<id>.json; blockstates/<id>.json
  data/.../loot_table/blocks/<plant>.json, spice_rack.json
  data/.../recipe/crafting/culinary/spice_rack.json, recipe/milling/culinary/*.json, recipe/mixing/culinary/*.json
  data/.../tags/item/{culinary_foods,culinary_spices,culinary_seeds,well_fed_ignored}.json (whole files)
  data/.../loot_modifiers/culinary_seeds.json; data/neoforge/loot_modifiers/global_loot_modifiers.json,
  data/neoforge/data_maps/item/compostables.json, minecraft:crops / maintains_farmland / mineable/axe (appended)
  lang (one contiguous block of new keys)
The Java tables are culinary/crops/CulinaryCrops.java and culinary/spices/Spices.java; tools/check_food.py compares them.
"""

import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, item_tag, mod, write_json,  # noqa: E402
                             write_lang)
from culinary_table import CROPS, PERENNIALS, SPICES, dish_ids, edible_ids, seed_ids, title  # noqa: E402
from culinary2_table import spice_tag_ids2  # noqa: E402
from workshop_common import box, save_texture, write_model  # noqa: E402

BTEX = "block/culinary"
ITEX = "item/culinary"


# ---- Colours --------------------------------------------------------------------------------------------------------

def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c[:3])


def lighten(c, f=1.3):
    return tuple(min(255, round(v * f + 12)) for v in c[:3])


def new_image(size=16):
    from PIL import Image
    return Image.new("RGBA", (size, size), (0, 0, 0, 0))


def put(img, x, y, colour):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), tuple(colour[:3]) + ((colour[3],) if len(colour) == 4 else (255,)))


def paint(rows, palette):
    img = new_image()
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != ".":
                put(img, x, y, palette[ch])
    return img


def circle(img, cx, cy, r, fill, outline=None):
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r:
                put(img, x, y, fill)
            elif outline and d <= r + 0.9:
                put(img, x, y, outline)


# ---- Item templates -------------------------------------------------------------------------------------------------

ROUND = [
    "................", ".......SS.......", "......SSS.S.....", ".....SSSSS......", "....OOOOOOO.....", "...OFFFFFFFO....",
    "..OFHHFFFFFFO...", "..OFHFFFFFFFO...", "..OFFFFFFFFFO...", "..OFFFFFFFFDO...", "..OFFFFFFFDDO...", "...OFFFFFDDO....",
    "....OOFFDDO.....", ".....OOOOO......", "................", "................"]
LONG = [
    "................", "............SS..", "...........SOO..", "..........OFFO..", ".........OFHFO..", "........OFHFFO..",
    ".......OFHFFO...", "......OFHFFO....", ".....OFHFFO.....", "....OFFFFO......", "...OFFFFO.......", "..OFFFFO........",
    "..OFFFO.........", "...OOO..........", "................", "................"]
BULB = [
    "................", ".......S........", "......SS........", ".......S........", "......SOO.......", ".....OFFFO......",
    "....OFHFFFO.....", "...OFHFFFFFO....", "...OFHFFFFDO....", "...OFFFFFFDO....", "...OFFFFFDDO....", "....OFFFDDO.....",
    ".....OOODO......", "......RRR.......", "................", "................"]
LEAF = [
    "................", "................", "....OOO..OOO....", "...OFFFOOFFFO...", "..OFHFFFFFFFFO..", "..OFHFFFFFFFDO..",
    ".OFFHFFFFFFFFDO.", ".OFFFFHFFFFFFDO.", ".OFFFFFFFFFFDDO.", "..OFFFFFFFFDDO..", "..OFFFFFFFDDO...", "...OFFFFFDDO....",
    "....OFFFDDO.....", ".....OOOOO......", "................", "................"]
PILE = [
    "................", "................", "................", "................", "................", "......OOOO......",
    "....OOFHFFOO....", "...OFFFFFFFFO...", "..OFHFFFHFFFFO..", "..OFFFFFFFFDFO..", ".OFFHFFFFFFFFDO.", ".OFFFFFFHFFDFFO.",
    ".OFFFFFFFFFFDDO.", "..OODDDDDDDDOO..", "....OOOOOOOO....", "................"]
POUCH = [
    "................", "................", "....OOOOOOOO....", "....OPPPPPPO....", "....OPPPPPPO....", "....OOOOOOOO....",
    "...OPPPPPPPPO...", "...OPSPPPSPPO...", "...OPPPSPPPPO...", "...OPSPPPSPPO...", "...OPPPPPPPPO...", "...OPPAPAPPPO...",
    "...OPPPPPPPPO...", "....OOOOOOOO....", "................", "................"]
JAR = [
    "................", "................", "......OOOO......", "......OCCO......", ".....OOOOOO.....", "....OGGGGGGO....",
    "....OGFFFFGO....", "....OGFHFFGO....", "....OGFFFFGO....", "....OGFFFDGO....", "....OGFFDDGO....", "....OGGGGGGO....",
    ".....OOOOOO.....", "................", "................", "................"]
STICK = [
    "................", "..........OO....", ".........OBBO...", "........OBHBO...", ".......OBHBBO...", "......OBHBBO....",
    ".....OBHBBO.....", "....OBHBBO......", "...OBHBBO.......", "..OBHBBO........", "..OBBBO.........", "...OOO..........",
    "................", "................", "................", "................"]
BOTTLE = [
    "................", "......OCCO......", "......OCCO......", ".......GG.......", "......OGGO......", ".....OFFFFO.....",
    "....OFHFFFFO....", "....OFHFFFFO....", "....OFFFFFDO....", "....OFFFFFDO....", "....OFFFFDDO....", ".....OOOOOO.....",
    "................", "................", "................", "................"]
CUTTING = [
    "................", "...........OO...", "..........OFFO..", "....OO...OFFO...", "...OFFO.OFFO....", "..OFFO..OOO.....",
    "..OOO...SS......", "........SS......", ".......SS.......", "......SS........", "......SS........", ".....SS.........",
    ".....SS.........", "................", "................", "................"]


def item_palette(c, **extra):
    p = {"O": shade(c, 0.45), "F": c, "H": lighten(c), "D": shade(c, 0.75), "S": (62, 122, 52), "R": (200, 180, 140),
         "P": (206, 178, 130), "B": c, "A": shade(c, 0.5), "G": (196, 214, 224, 150), "C": (150, 108, 66)}
    p.update(extra)
    return p


def grapes_texture(fill):
    img = new_image()
    for x, y in ((8, 2), (8, 3), (9, 3), (10, 4)):
        put(img, x, y, (62, 122, 52))
    for cx, cy in ((5, 7), (8, 7), (11, 7), (6, 10), (10, 10), (8, 13)):
        circle(img, cx, cy, 1.8, fill, shade(fill, 0.5))
        put(img, cx - 1, cy - 1, lighten(fill, 1.5))
    return img


def effect_icon():
    img = new_image(18)
    plate = (236, 226, 204)
    circle(img, 8.5, 9.5, 7.2, plate, (150, 140, 120))
    circle(img, 8.5, 9.5, 4.6, (214, 186, 118), (170, 140, 80))
    for dx, dy in ((-2, -1), (1, -2), (2, 1), (-1, 2)):
        put(img, 8 + dx, 9 + dy, (232, 84, 52))
    put(img, 6, 8, (120, 180, 70))
    put(img, 11, 11, (120, 180, 70))
    return img


# ---- Block textures -------------------------------------------------------------------------------------------------

def stage_height(top, stage):
    return max(2, round(top * (stage + 1) / 4.0))


def crop_texture(spec, stage):
    cid, _, _, _, _, _, top, kind, stem, leaves, ripe, unripe = spec
    img = new_image()
    h = stage_height(top, stage)
    fruit = ripe if stage == 3 else unripe
    rnd = random.Random("%s%d" % (cid, stage))

    def leaf(x, y):
        put(img, x, y, leaves[rnd.randrange(3)])

    if kind == "vine":
        for cx in (4, 11):
            for y in range(16 - h, 16):
                put(img, cx, y, stem)
            for i, y in enumerate(range(16 - h + 1, 15, 3)):
                side = -1 if i % 2 == 0 else 1
                for dx in range(1, 3 if stage > 0 else 2):
                    leaf(cx + side * dx, y)
                    if stage > 1:
                        leaf(cx + side * dx, y + 1)
            for dx in (-1, 0, 1):
                leaf(cx + dx, 16 - h)
            if stage >= 2:
                for y in range(16 - h + 4, 15, 4):
                    for x in (cx - 2, cx + 2):
                        put(img, x, y, fruit)
                        put(img, x, y + 1, shade(fruit, 0.78))
    elif kind == "grass":
        for i, cx in enumerate((1, 4, 7, 10, 13)):
            blade = max(2, h - (i % 2) * 2)
            for y in range(16 - blade, 16):
                put(img, cx, y, leaves[(y + i) % 3] if stage < 3 else shade(leaves[1], 1.1))
                put(img, cx + 1, y, leaves[(y + i + 1) % 3]) if stage > 0 and y > 16 - blade + 2 else None
            if stage >= 2:
                for k in range(3 if stage == 3 else 2):
                    put(img, cx, 16 - blade + k, fruit)
                    put(img, cx + 1, 16 - blade + k + 1, shade(fruit, 0.8))
    elif kind == "tall":
        for cx in (4, 11):
            for y in range(16 - h, 16):
                put(img, cx, y, stem)
                put(img, cx + 1, y, shade(stem, 0.8))
            for i, y in enumerate(range(16 - h + 3, 15, 4)):
                side = -1 if i % 2 == 0 else 1
                for dx in range(1, 4 if stage > 0 else 2):
                    leaf(cx + side * dx + (1 if side > 0 else 0), y + (dx // 2))
            if stage >= 2:
                cy = 16 - h + 6
                for y in range(cy, cy + 4):
                    put(img, cx + 2, y, fruit)
                    put(img, cx + 3, y, shade(fruit, 0.8))
                put(img, cx + 2, cy - 1, leaves[1])
                put(img, cx + 3, cy - 1, leaves[0])
            put(img, cx, 16 - h - 1, leaves[2]) if stage == 3 else None
    elif kind == "bulb":
        for i, cx in enumerate((3, 6, 9, 12)):
            blade = max(2, h - (i % 2))
            for y in range(16 - blade, 16):
                put(img, cx, y, leaves[(y + i) % 3])
            if stage > 1:
                put(img, cx + 1, 16 - blade + 1, leaves[(i + 1) % 3])
        if stage >= 2:
            for cx in (4, 8, 12):
                circle(img, cx, 14, 1.5 if stage == 3 else 1.0, fruit, shade(fruit, 0.7))
    elif kind == "rosette":
        rows = 2 + stage * 2
        for r in range(rows):
            y = 15 - r
            half = min(7, 2 + stage * 2 + (rows - r) // 2) if r < rows - 1 else 2 + stage
            for x in range(8 - half, 8 + half):
                leaf(x, y)
        if stage >= 2:
            circle(img, 8, 15 - rows + 2, 1.6 + 0.4 * (stage - 2), fruit)
    else:  # orchid / vanilla vine on a stake
        for y in range(16 - h, 16):
            put(img, 8, y, (118, 82, 50))
            put(img, 7 + (y % 2) * 2, y, stem)
        for i, y in enumerate(range(16 - h + 1, 15, 3)):
            side = -1 if i % 2 == 0 else 1
            for dx in range(1, 4 if stage > 0 else 2):
                leaf(8 + side * dx, y)
                leaf(8 + side * dx, y + 1) if stage > 1 else None
        if stage >= 2:
            for x in (5, 11):
                for y in range(16 - h + 4, 16 - h + 4 + (5 if stage == 3 else 3)):
                    put(img, x, y, fruit)
    return img


def bush_texture(bid, stage):
    img = new_image()
    h = [5, 8, 11, 14][stage]
    rnd = random.Random("%s%d" % (bid, stage))
    if bid == "tea_bush":
        greens = [(36, 88, 40), (52, 112, 50), (74, 140, 62)]
        for y in range(16 - h, 16):
            span = 3 + int((y - (16 - h)) * (6.5 / max(h, 1)))
            for x in range(8 - span, 8 + span):
                put(img, x, y, greens[rnd.randrange(3)])
        if stage == 3:
            for x in range(3, 14, 2):
                put(img, x, 16 - h, (156, 204, 96))
                put(img, x + 1, 16 - h + 1, (156, 204, 96))
        elif stage == 2:
            for x in range(4, 13, 3):
                put(img, x, 16 - h, (112, 168, 76))
    elif bid == "cardamom_bush":
        greens = [(58, 116, 52), (84, 146, 66), (116, 176, 84)]
        for x in range(2, 14, 2):
            tall = h - rnd.randrange(3)
            for y in range(16 - tall, 16):
                put(img, x + (1 if y < 16 - tall // 2 and x > 7 else 0), y, greens[rnd.randrange(3)])
                if y % 3 == 0:
                    put(img, x + 1, y, greens[rnd.randrange(3)])
        if stage >= 2:
            pod = (186, 204, 108) if stage == 3 else (132, 168, 80)
            for cx in (4, 8, 11):
                circle(img, cx, 13, 1.3, pod, shade(pod, 0.6))
    else:
        wood = (110, 78, 46)
        for x in (1, 14):
            for y in range(1, 16):
                put(img, x, y, wood)
        for x in range(1, 15):
            put(img, x, 2, shade(wood, 0.8))
        greens = [(44, 100, 44), (62, 128, 54), (86, 152, 68)]
        top = 16 - h
        for y in range(top, 16):
            for x in range(2, 14):
                if rnd.random() < 0.28 + 0.1 * stage:
                    put(img, x, y, greens[rnd.randrange(3)])
        if stage >= 2:
            fruit = (96, 40, 120) if stage == 3 else (150, 176, 70)
            for cx in (4, 8, 12):
                circle(img, cx, top + 5, 1.4, fruit, shade(fruit, 0.6))
                circle(img, cx + 1, top + 8, 1.2, fruit, shade(fruit, 0.6))
    return img


def spice_rack_texture():
    img = new_image()
    wood = [(122, 84, 48), (136, 96, 56), (110, 76, 42)]
    rnd = random.Random("spice_rack")
    for y in range(16):
        for x in range(16):
            put(img, x, y, wood[(rnd.randrange(3) + (1 if y % 4 == 0 else 0)) % 3])
    return img


def jars_texture():
    img = new_image()
    bands = [(196, 52, 34), (214, 160, 38), (84, 140, 56), (96, 60, 34), (226, 214, 176)]
    for i, c in enumerate(bands):
        x0 = [0, 3, 6, 9, 12][i]
        for x in range(x0, min(16, x0 + 3 + (1 if i == 4 else 0))):
            for y in range(16):
                if y < 3:
                    put(img, x, y, (150, 108, 66))
                elif y == 3 or y == 12:
                    put(img, x, y, shade(c, 0.6))
                elif 4 <= y < 12:
                    put(img, x, y, lighten(c, 1.2) if x == x0 else c)
    return img


# ---- Textures -------------------------------------------------------------------------------------------------------

def textures():
    for spec in CROPS:
        for stage in range(4):
            save_texture("%s/%s_plant_stage%d" % (BTEX, spec[0], stage), crop_texture(spec, stage))
    for bid, *_ in PERENNIALS:
        for stage in range(4):
            save_texture("%s/%s_stage%d" % (BTEX, bid, stage), bush_texture(bid, stage))
    save_texture("%s/spice_rack" % BTEX, spice_rack_texture())
    save_texture("%s/spice_rack_jars" % BTEX, jars_texture())
    save_texture("mob_effect/well_fed", effect_icon())

    template = {"round": ROUND, "long": LONG, "bulb": BULB, "leaf": LEAF, "pile": PILE}
    produce_shape = {"tomato": "round", "rice": "pile", "corn_cob": "long", "onion": "bulb", "chili_pepper": "long",
                     "lettuce": "leaf", "garlic": "bulb", "cucumber": "long", "vanilla_pod": "long", "peppercorns": "pile"}
    produce_colour = {"rice": (232, 224, 196), "peppercorns": (60, 54, 50), "vanilla_pod": (62, 40, 26), "onion": (206, 150, 96)}
    for spec in CROPS:
        cid, seed, produce = spec[0], spec[1], spec[2]
        colour = produce_colour.get(produce, spec[10])
        rows = template[produce_shape[produce]]
        extra = {"S": (62, 122, 52)}
        if produce == "corn_cob":
            extra = {"S": (96, 150, 60), "H": lighten(colour, 1.1)}
        if produce == "garlic":
            extra["R"] = (214, 200, 170)
        if produce == "onion":
            extra["S"] = (100, 150, 60)
        if produce == "peppercorns":
            extra["H"] = (176, 40, 36)
        save_texture("%s/%s" % (ITEX, produce), paint(rows, item_palette(colour, **extra)))
        if seed != produce:
            save_texture("%s/%s" % (ITEX, seed), paint(POUCH, item_palette(spec[10], S=spec[10], A=shade(spec[10], 0.5))))
    for bid, cuttings, produce, edible in PERENNIALS:
        leaf = (56, 118, 54) if bid == "tea_bush" else (84, 150, 66)
        save_texture("%s/%s" % (ITEX, cuttings), paint(CUTTING, item_palette(leaf, S=(118, 82, 50))))
        if produce == "tea_leaves":
            save_texture("%s/%s" % (ITEX, produce), paint(LEAF, item_palette((74, 128, 56))))
        elif produce == "cardamom":
            save_texture("%s/%s" % (ITEX, produce), paint(PILE, item_palette((160, 188, 96))))
        else:
            save_texture("%s/%s" % (ITEX, produce), grapes_texture((96, 40, 120)))
    for sid, colour, _ in SPICES:
        if sid == "cinnamon_stick":
            save_texture("%s/%s" % (ITEX, sid), paint(STICK, item_palette(colour, B=colour)))
        elif sid == "vanilla_extract":
            save_texture("%s/%s" % (ITEX, sid), paint(BOTTLE, item_palette(colour)))
        else:
            save_texture("%s/%s" % (ITEX, sid), paint(JAR, item_palette(colour)))


# ---- Models, blockstates ---------------------------------------------------------------------------------------------

def item_model(item_id, texture):
    asset("models/item/%s.json" % item_id, {"parent": "minecraft:item/generated", "textures": {"layer0": mod(texture)}})


def models():
    plants = ["%s_plant" % c[0] for c in CROPS] + [p[0] for p in PERENNIALS]
    for plant in plants:
        for stage in range(4):
            write_model("block/culinary/%s_stage%d" % (plant, stage), {
                "parent": "minecraft:block/crop", "render_type": "minecraft:cutout",
                "textures": {"crop": mod("%s/%s_stage%d" % (BTEX, plant, stage))}})
        asset("blockstates/%s.json" % plant, {"variants": {
            "age=%d" % i: {"model": mod("block/culinary/%s_stage%d" % (plant, i))} for i in range(4)}})
    for spec in CROPS:
        item_model(spec[2], "%s/%s" % (ITEX, spec[2]))
        if spec[1] != spec[2]:
            item_model(spec[1], "%s/%s" % (ITEX, spec[1]))
    for bid, cuttings, produce, _ in PERENNIALS:
        item_model(cuttings, "%s/%s" % (ITEX, cuttings))
        item_model(produce, "%s/%s" % (ITEX, produce))
    for sid, _, _ in SPICES:
        item_model(sid, "%s/%s" % (ITEX, sid))

    # Spice Rack: a wall shelf (back at +z, facing north); two boards, two posts and eight jars.
    wood, jars = "#wood", "#jars"
    elements = [
        box((0, 2, 14), (16, 14, 16), wood, name="back"),
        box((0, 2, 11), (1, 14, 16), wood, name="post_west"),
        box((15, 2, 11), (16, 14, 16), wood, name="post_east"),
        box((1, 2, 11), (15, 3, 16), wood, name="board_bottom"),
        box((1, 7, 11), (15, 8, 16), wood, name="board_middle"),
        box((1, 13, 11), (15, 14, 16), wood, name="board_top"),
    ]
    xs = [2, 5.5, 9, 12.5]
    for row, y in enumerate((3, 8)):
        for i, x in enumerate(xs):
            band = (i + row * 2) % 5
            u0 = [0, 3, 6, 9, 12][band]
            side = [u0, 4, u0 + 3, 9]
            elements.append(box((x, y, 11.5), (x + 3, y + 4, 14.5), jars,
                                uv={"north": side, "south": side, "east": side, "west": side, "up": [u0, 0, u0 + 3, 3],
                                    "down": [u0, 0, u0 + 3, 3]}, name="jar_%d_%d" % (row, i)))
    write_model("block/culinary/spice_rack", {
        "parent": "minecraft:block/block",
        "textures": {"wood": mod("%s/spice_rack" % BTEX), "jars": mod("%s/spice_rack_jars" % BTEX),
                     "particle": mod("%s/spice_rack" % BTEX)},
        "elements": elements})
    asset("blockstates/spice_rack.json", {"variants": {
        "facing=%s" % f: ({"model": mod("block/culinary/spice_rack")} if y == 0 else
                          {"model": mod("block/culinary/spice_rack"), "y": y})
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    asset("models/item/spice_rack.json", {"parent": mod("block/culinary/spice_rack")})


# ---- Loot ----------------------------------------------------------------------------------------------------------

def survives():
    return [{"condition": "minecraft:survives_explosion"}]


def age_is(block, age):
    return {"condition": "minecraft:block_state_property", "block": mod(block), "properties": {"age": str(age)}}


def uniform(lo, hi):
    return {"function": "minecraft:set_count", "add": False, "count": {"type": "minecraft:uniform", "min": float(lo), "max": float(hi)}}


def loot(block, pools):
    return {"type": "minecraft:block", "pools": pools, "random_sequence": mod("blocks/%s" % block)}


def loot_tables(crops=CROPS, perennials=PERENNIALS, rack=True):
    for spec in crops:
        cid, seed, produce = spec[0], spec[1], spec[2]
        plant = "%s_plant" % cid
        if seed == produce:
            pools = [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": survives(), "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": mod(produce), "conditions": [age_is(plant, 3)], "functions": [uniform(2, 4)]},
                {"type": "minecraft:item", "name": mod(produce)}]}]}]
        else:
            pools = [
                {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [age_is(plant, 3)] + survives(),
                 "entries": [{"type": "minecraft:item", "name": mod(produce), "functions": [uniform(1, 3)]}]},
                {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": survives(), "entries": [{"type": "minecraft:alternatives", "children": [
                    {"type": "minecraft:item", "name": mod(seed), "conditions": [age_is(plant, 3)], "functions": [uniform(1, 2)]},
                    {"type": "minecraft:item", "name": mod(seed)}]}]}]
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % plant), loot(plant, pools))
    for bid, cuttings, produce, _ in perennials:
        pools = [
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": survives(), "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": mod(produce), "conditions": [age_is(bid, 3)], "functions": [uniform(2, 3)]},
                {"type": "minecraft:item", "name": mod(produce), "conditions": [age_is(bid, 2)], "functions": [uniform(1, 2)]},
                {"type": "minecraft:item", "name": mod(cuttings)}]}]},
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [
                {"condition": "minecraft:any_of", "terms": [age_is(bid, 2), age_is(bid, 3)]},
                {"condition": "minecraft:random_chance", "chance": 0.25}] + survives(),
             "entries": [{"type": "minecraft:item", "name": mod(cuttings)}]}]
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % bid), loot(bid, pools))
    if not rack:
        return
    write_json(MODID_DATA / "loot_table/blocks/spice_rack.json", loot("spice_rack", [
        {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": survives(), "entries": [{"type": "minecraft:item", "name": mod("spice_rack")}]}]))


# ---- Recipes -------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i if ":" in i else mod(i)}


def recipes():
    write_json(MODID_DATA / "recipe/crafting/culinary/spice_rack.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PPP", "BBB", "PPP"],
        "key": {"P": {"tag": "minecraft:planks"}, "B": {"item": "minecraft:glass_bottle"}},
        "result": {"count": 1, "id": mod("spice_rack")}})
    for src, out, count in (("peppercorns", "black_pepper", 2), ("chili_pepper", "chili_powder", 2), ("garlic", "garlic_powder", 2)):
        write_json(MODID_DATA / ("recipe/milling/culinary/%s.json" % out), {
            "type": "create:milling", "ingredients": [item(src)], "processing_time": 100,
            "results": [{"id": mod(out), "count": count}]})
    write_json(MODID_DATA / "recipe/mixing/culinary/vanilla_extract.json", {
        "type": "create:mixing", "ingredients": [item("vanilla_pod"), item("vanilla_pod"), item("minecraft:sugar")],
        "results": [{"id": mod("vanilla_extract"), "count": 2}]})
    write_json(MODID_DATA / "recipe/mixing/culinary/curry_powder.json", {
        "type": "create:mixing", "ingredients": [item("chili_powder"), item("chili_powder"), item("garlic_powder"),
                                                 item("black_pepper"), item("cinnamon_stick"), item("minecraft:dandelion")],
        "results": [{"id": mod("curry_powder"), "count": 4}]})


# ---- Tags, loot modifier, compost -----------------------------------------------------------------------------------

IGNORED = ["rotten_flesh", "spider_eye", "poisonous_potato", "pufferfish", "chorus_fruit", "suspicious_stew"]


def tags():
    item_tag("culinary_foods", [mod(i) for i in edible_ids() + dish_ids()])  # later chats' dishes live in culinary_table too
    item_tag("culinary_spices", [mod(s[0]) for s in SPICES] + [mod("salt")] + [mod(i) for i in spice_tag_ids2()])  # + Culinary II spices, herbs
    item_tag("culinary_seeds", [mod(i) for i in seed_ids()])
    item_tag("well_fed_ignored", ["minecraft:" + i for i in IGNORED])
    plants = [mod("%s_plant" % c[0]) for c in CROPS]
    append_tag(DATA / "minecraft/tags/block/crops.json", plants + [mod(p[0]) for p in PERENNIALS])
    append_tag(DATA / "minecraft/tags/block/maintains_farmland.json", plants)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("spice_rack")])

    tables = ["minecraft:blocks/short_grass", "minecraft:blocks/tall_grass", "minecraft:blocks/fern", "minecraft:blocks/large_fern"]
    write_json(MODID_DATA / "loot_modifiers/culinary_seeds.json", {
        "type": mod("culinary_seeds"), "chance": 0.04,
        "conditions": [{"condition": "minecraft:any_of", "terms": [
            {"condition": "neoforge:loot_table_id", "loot_table_id": t} for t in tables]}]})
    append_tag_values(DATA / "neoforge/loot_modifiers/global_loot_modifiers.json", "entries", [mod("culinary_seeds")])

    chances = {}
    for spec in CROPS:
        chances[mod(spec[1])] = 0.3
        chances[mod(spec[2])] = 0.5 if spec[3] else 0.4
    for _, cuttings, produce, edible in PERENNIALS:
        chances[mod(cuttings)] = 0.3
        chances[mod(produce)] = 0.5
    path = DATA / "neoforge/data_maps/item/compostables.json"
    import json
    data = json.loads(path.read_text(encoding="utf-8"))
    for k, v in chances.items():
        data["values"].setdefault(k, {"chance": v})
    write_json(path, data)


def append_tag_values(path, key, entries):
    import json
    data = json.loads(path.read_text(encoding="utf-8"))
    for e in entries:
        if e not in data[key]:
            data[key].append(e)
    write_json(path, data)


# ---- Lang ----------------------------------------------------------------------------------------------------------

def crop_lang(L, crops, perennials):
    """Lang keys of crops and bushes (also used by Culinary II's farm generator)."""
    for spec in crops:
        cid, seed, produce = spec[0], spec[1], spec[2]
        L["block.%s.%s_plant" % (MOD, cid)] = "%s Plant" % title(cid)
        L["item.%s.%s" % (MOD, produce)] = title(produce)
        if seed != produce:
            L["item.%s.%s" % (MOD, seed)] = title(seed)
        k = "item.%s.%s.tooltip." % (MOD, seed)
        if seed != produce:
            L[k + "summary"] = "Plant on _farmland_ (or Loam) to grow %s. A Crop Planter can sow it." % title(produce)
        else:
            L[k + "summary"] = "Plant it on _farmland_ (or Loam) to grow more. A Crop Planter can sow it."
        L[k + "condition1"] = "When harvested"
        L[k + "behaviour1"] = ("A ripe plant gives _%s_ and %s. A Crop Harvester keeps one for the next sowing."
                               % ("2 to 4" if seed == produce else "1 to 3 " + title(produce),
                                  "no extra seeds" if seed == produce else "_1 to 2_ seeds"))
    for bid, cuttings, produce, edible in perennials:
        L["block.%s.%s" % (MOD, bid)] = title(bid)
        L["item.%s.%s" % (MOD, cuttings)] = title(cuttings)
        L["item.%s.%s" % (MOD, produce)] = title(produce)
        k = "item.%s.%s.tooltip." % (MOD, cuttings)
        L[k + "summary"] = "Plant on _farmland_ or dirt to grow a %s that bears again and again." % title(bid)
        L[k + "condition1"] = "When ripe"
        L[k + "behaviour1"] = ("Right click it for _2 to 3_ %s; it grows back from stage 1. A Crop Harvester picks it too without "
                               "uprooting it." % title(produce))


def lang():
    L = {}
    crop_lang(L, CROPS, PERENNIALS)
    L["block.%s.spice_rack" % MOD] = "Spice Rack"
    for sid, _, how in SPICES:
        L["item.%s.%s" % (MOD, sid)] = title(sid)
        L["item.%s.%s.tooltip.summary" % (MOD, sid)] = "A spice for the kitchen. " + how
    k = "block.%s.spice_rack.tooltip." % MOD
    L[k + "summary"] = "A wall shelf for _spices_ (nine slots, spices and salt only)."
    L[k + "condition1"] = "When used"
    L[k + "behaviour1"] = ("Right click with spices to put them in, with an empty hand to list them, sneak with an empty hand to "
                           "take the last stack. Hoppers, chutes and belts can fill and empty it.")
    L["effect.%s.well_fed" % MOD] = "Well Fed"
    L["createevenmorerecipes.food_tier.snack"] = "Snack"
    L["createevenmorerecipes.food_tier.meal"] = "Meal"
    L["createevenmorerecipes.food_tier.feast"] = "Feast"
    L["createevenmorerecipes.food_tier.hint"] = " (eat varied foods for Well Fed)"
    L["createevenmorerecipes.well_fed.gain"] = "Well Fed %s: %s different foods in your last %s"
    L["createevenmorerecipes.spice_rack.contents"] = "Spice Rack: %s"
    L["createevenmorerecipes.spice_rack.empty"] = "The Spice Rack is empty"
    info = "createevenmorerecipes.info.culinary."
    L[info + "seeds"] = ("Culinary seeds sprout on farmland or Loam like wheat. Find the first one as a rare drop from breaking "
                         "grass or ferns by hand or tool (about one break in 25), or buy them from Farmers and the Wandering Trader. A Crop Planter "
                         "sows them and a Crop Harvester replants them. Vanilla, Pepper and Corn grow more slowly.")
    L[info + "food"] = ("Foods are a Snack (1 to 3 hunger), a Meal (4 to 9) or a Feast (10 or more). Eat different foods in a row "
                        "to earn Well Fed: 3 different foods out of your last 8 give level I, 5 level II, 7 level III, and a "
                        "Feast adds one level (up to IV). Each level is one extra heart; it lasts 1 minute for a Snack, 5 "
                        "minutes for a Meal and 10 minutes for a Feast. A Snack only counts from 5 different foods on. Eating the same food over and "
                        "over earns nothing.")
    L[info + "tea_bush"] = ("The Tea Bush grows like a sweet berry bush and bears Tea Leaves again and again: right click a ripe "
                            "bush, or let a Crop Harvester cut it back to stage 1. Plant Tea Cuttings on farmland or dirt.")
    L[info + "cardamom_bush"] = ("The Cardamom Bush bears Cardamom again and again: right click a ripe plant, or let a Crop "
                                 "Harvester pick it. Cuttings drop from grass and are sold by Farmers and the Wandering Trader. "
                                 "Cardamom flavours Gulab Syrup and stuffed jamun.")
    L[info + "grape_trellis"] = ("The Grape Trellis bears Grapes again and again: right click a ripe vine, or let a Crop Harvester "
                                 "cut it back to stage 1. Plant Grape Cuttings on farmland or dirt.")
    L[info + "spices"] = ("Spices are made from the new crops: Black Pepper, Chili Powder and Garlic Powder in a Millstone, "
                          "Cinnamon from jungle logs in a Debarker, Vanilla Extract and Curry Powder in a Mixer. Keep them in "
                          "a Spice Rack.")
    L[info + "spice_rack"] = ("Holds nine stacks of spices and salt, and nothing else. Right click with a spice to store it, "
                              "with an empty hand to list the contents, sneak to take the last stack. Hoppers, chutes and "
                              "belts can fill and empty it.")
    write_lang(L)


def main():
    textures()
    models()
    loot_tables()
    recipes()
    tags()
    lang()
    print("Culinary core: %d crops, %d perennials, %d spices" % (len(CROPS), len(PERENNIALS), len(SPICES)))


if __name__ == "__main__":
    main()
