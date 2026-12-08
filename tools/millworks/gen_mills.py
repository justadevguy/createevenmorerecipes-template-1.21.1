#!/usr/bin/env python3
"""Millworks stage M4 (Mills): textures, models, blockstates, item models and loot tables of the Edge Runner Mill, Pug Mill,
Tumbler and Printing Press.

Usage (from the repo root): python3 tools/millworks/gen_mills.py

Per block (models/block/<id>/): block.json is the static frame the game draws, <partial>.json the moving part (a partial
model: wheels / blades / drum / platen + cam), item.json both together for the inventory. Textures: Cast Iron's own
casing and sheet block, vanilla stone, and three small ones written here (textures/block/millworks/mills_*.png).
A rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, recolour, save_texture, write_model  # noqa: E402

DATA = ROOT / "src/main/resources/data" / MOD
CASING = "%s:block/cast_iron_casing" % MOD
SHEET = "%s:block/cast_iron_sheet_block" % MOD
PAN = "%s:block/millworks/mills_pan" % MOD
GRATE = "%s:block/millworks/mills_grate" % MOD
INK = "%s:block/millworks/mills_ink" % MOD
STONE = "minecraft:block/smooth_stone"
WOOD = "minecraft:block/stripped_dark_oak_log"

DARK_GRAPHITE = [(0.0, (22, 23, 26)), (0.5, (45, 47, 52)), (1.0, (85, 88, 94))]


# ---- Textures -------------------------------------------------------------------------------------------------------

def make_textures():
    from PIL import Image
    sheet = Image.open(ASSETS / "textures/block/cast_iron_sheet_block.png").convert("RGBA")
    save_texture("block/millworks/mills_pan", recolour(sheet, DARK_GRAPHITE))

    grate = Image.new("RGBA", (16, 16), (59, 61, 66, 255))
    px = grate.load()
    for y in range(16):
        for x in range(16):
            if x % 4 in (1, 2) and y % 4 in (1, 2):
                px[x, y] = (18, 19, 21, 255)          # the holes
            elif x % 4 == 0 or y % 4 == 0:
                px[x, y] = (86, 89, 95, 255)          # the bars catch the light
    save_texture("block/millworks/mills_grate", grate)

    ink = Image.new("RGBA", (16, 16), (24, 24, 32, 255))
    px = ink.load()
    for y in range(16):
        for x in range(16):
            h = (x * 73 + y * 151 + x * y * 19) % 11
            if h == 0:
                px[x, y] = (46, 46, 60, 255)
            elif h == 1:
                px[x, y] = (14, 14, 20, 255)
    save_texture("block/millworks/mills_ink", ink)


# ---- Model helpers --------------------------------------------------------------------------------------------------

def rotated(element, axis, angle, origin):
    element["rotation"] = {"angle": angle, "axis": axis, "origin": origin}
    return element


def model(elements, textures, particle):
    return {"parent": "minecraft:block/block", "textures": dict(textures, particle=particle), "elements": elements}


def post_frame(top=16, ring=True):
    """Four corner posts from y=4 to `top`."""
    e = []
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, top, z + 2], "#casing", name="post%d" % i))
    return e


# ---- Edge Runner Mill -----------------------------------------------------------------------------------------------

def edge_runner():
    frame = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # The pan: floor and four low walls.
    frame += [
        box([1, 4, 1], [15, 5, 15], "#pan", name="pan_floor"),
        box([1, 5, 1], [15, 7, 2], "#pan", name="pan_n"), box([1, 5, 14], [15, 7, 15], "#pan", name="pan_s"),
        box([1, 5, 2], [2, 7, 14], "#pan", name="pan_w"), box([14, 5, 2], [15, 7, 14], "#pan", name="pan_e"),
    ]
    frame += post_frame()
    frame += [
        box([0, 14, 0], [16, 16, 2], "#casing", name="ring_n"), box([0, 14, 14], [16, 16, 16], "#casing", name="ring_s"),
        box([0, 14, 2], [2, 16, 14], "#casing", name="ring_w"), box([14, 14, 2], [16, 16, 14], "#casing", name="ring_e"),
        box([6, 5, 6], [10, 14, 10], "#sheet", name="column"),
    ]
    wheels = [box([2, 8, 7.5], [14, 9.5, 8.5], "#sheet", name="yoke")]
    for name, x0 in (("w", 2.5), ("e", 10.5)):
        disc = box([x0, 5.2, 4.8], [x0 + 3, 11.8, 11.2], "#stone", name="wheel_" + name)
        cross = rotated(box([x0, 5.2, 4.8], [x0 + 3, 11.8, 11.2], "#stone", name="wheel_%s_b" % name), "x", 45, [x0 + 1.5, 8.5, 8])
        wheels += [disc, cross]
    return frame, wheels, {"casing": CASING, "sheet": SHEET, "pan": PAN}, {"stone": STONE}


# ---- Pug Mill -------------------------------------------------------------------------------------------------------

def pug_mill():
    frame = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([1, 3, 1], [15, 5, 15], "#pan", name="trough_floor"),
        box([1, 5, 1], [3, 11, 15], "#sheet", name="wall_w"), box([13, 5, 1], [15, 11, 15], "#sheet", name="wall_e"),
        box([3, 5, 1], [13, 11, 2], "#sheet", name="wall_n"), box([3, 5, 14], [13, 11, 15], "#sheet", name="wall_s"),
        # Bands round the barrel, and the shaft housing on the floor.
        box([0.5, 9.5, 3], [15.5, 11, 4.5], "#casing", name="band_a"), box([0.5, 9.5, 11.5], [15.5, 11, 13], "#casing", name="band_b"),
        box([6, 3, 6], [10, 5.5, 10], "#casing", name="hub"),
        # Outlet spout in front.
        box([6, 3, 15], [10, 6, 16], "#casing", name="spout"),
    ]
    blades = [box([7, 5, 7], [9, 10.5, 9], "#sheet", name="shaft")]
    for i, y in enumerate((5.5, 7.5, 9)):
        if i % 2 == 0:
            blades.append(box([3, y, 7.5], [13, y + 1.2, 8.5], "#sheet", name="blade%d" % i))
        else:
            blades.append(box([7.5, y, 3], [8.5, y + 1.2, 13], "#sheet", name="blade%d" % i))
    return frame, blades, {"casing": CASING, "sheet": SHEET, "pan": PAN}, {}


# ---- Tumbler --------------------------------------------------------------------------------------------------------

def tumbler():
    frame = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([0, 3, 3], [2, 15, 13], "#casing", name="upright_w"), box([14, 3, 3], [16, 15, 13], "#casing", name="upright_e"),
        box([2, 3, 6], [14, 5, 10], "#sheet", name="cradle"),
        box([2, 14, 6], [14, 16, 10], "#sheet", name="top_bar"),
        # Water inlet on top and a motor housing at the back.
        box([6, 15, 6], [10, 16, 10], "#pan", name="inlet"),
        box([4, 3, 13], [12, 11, 16], "#pan", name="motor"),
    ]
    # The drum is built along X and turns about X (see TumblerRenderer / TumblerVisual): an octagonal grate.
    a = box([2, 4.8, 3.8], [14, 13.2, 12.2], "#grate", name="drum_a")
    b = rotated(box([2, 4.8, 3.8], [14, 13.2, 12.2], "#grate", name="drum_b"), "x", 45, [8, 9, 8])
    ribs = [box([2, 8.5, 3.2], [14, 9.5, 4.8], "#sheet", name="rib_n"), box([2, 8.5, 11.2], [14, 9.5, 12.8], "#sheet", name="rib_s")]
    return frame, [a, b] + ribs, {"casing": CASING, "sheet": SHEET, "pan": PAN}, {"grate": GRATE}


# ---- Printing Press -------------------------------------------------------------------------------------------------

def printing_press():
    frame = [box([0, 0, 0], [16, 2, 16], "#casing", name="plinth")]
    frame += [box([x, 2, z], [x + 2, 16, z + 2], "#casing", name="post%d" % i)
              for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)])]
    frame += [
        box([1, 4, 1], [15, 6, 15], "#pan", name="bed"),
        box([2, 6, 2], [14, 6.5, 14], "#ink", name="ink_pad"),
        box([0, 14, 0], [16, 16, 2], "#casing", name="beam_n"), box([0, 14, 14], [16, 16, 16], "#casing", name="beam_s"),
        box([0, 14, 2], [2, 16, 14], "#casing", name="beam_w"), box([14, 14, 2], [16, 16, 14], "#casing", name="beam_e"),
        box([5, 14, 5], [11, 16, 11], "#sheet", name="guide"),
    ]
    platen = [
        box([2, 9, 2], [14, 11, 14], "#sheet", faces=("north", "east", "south", "west", "up"), name="platen"),
        box([2, 8.5, 2], [14, 9, 14], "#ink", faces=("down",), name="platen_face"),
        box([7, 11, 7], [9, 17, 9], "#sheet", name="rod"),
    ]
    cam = [
        box([3, 2, 6], [13, 4, 10], "#sheet", name="cam_a"),
        box([6, 2, 3], [10, 4, 13], "#sheet", name="cam_b"),
    ]
    return frame, platen, cam, {"casing": CASING, "sheet": SHEET, "pan": PAN, "ink": INK}


# ---- Writing --------------------------------------------------------------------------------------------------------

def write_block(block_id, frame, partials, textures):
    """partials: dict name -> elements. Writes block.json, each partial, item.json, blockstate, item model, loot table."""
    particle = textures["casing"]
    write_model("block/%s/block" % block_id, model(frame, textures, particle))
    everything = list(frame)
    for name, elements in partials.items():
        write_model("block/%s/%s" % (block_id, name), model(elements, textures, particle))
        everything += elements
    write_model("block/%s/item" % block_id, model(everything, textures, particle))
    state = {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block_id)}}}
    write_json(ASSETS / "blockstates" / (block_id + ".json"), state)
    write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/item" % (MOD, block_id)})
    loot = {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }
    write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot)


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def main():
    make_textures()
    frame, wheels, tex, extra = edge_runner()
    write_block("edge_runner_mill", frame, {"wheels": wheels}, dict(tex, **extra))
    frame, blades, tex, extra = pug_mill()
    write_block("pug_mill", frame, {"blades": blades}, dict(tex, **extra))
    frame, drum, tex, extra = tumbler()
    write_block("tumbler", frame, {"drum": drum}, dict(tex, **extra))
    frame, platen, cam, tex = printing_press()
    write_block("printing_press", frame, {"platen": platen, "cam": cam}, tex)
    print("Wrote the Mills textures, models, blockstates and loot tables.")


if __name__ == "__main__":
    main()
