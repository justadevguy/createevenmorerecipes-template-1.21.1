#!/usr/bin/env python3
"""Millworks stage M7b (Conveyance): textures, models, blockstates, item models, loot tables and recipes of the Steel Chute,
Bucket Elevator, Compressed Bucket Elevator, Roller Conveyor, Powered Roller Conveyor and Item Counter.

    python3 tools/millworks/gen_conveyance.py

Deterministic: a rerun leaves `git status` clean. Needs Pillow and Create's jar in the Gradle cache.
The shared tag files and the lang file are not written here (they are hand-listed).
"""

import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, CREATE_JARS, MOD, MODELS, ROOT, TEXTURES, box, create_texture, recolour,  # noqa: E402
                             save_texture, write_model)
from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data" / MOD
STEEL = [(0.0, (32, 34, 38)), (0.25, (53, 57, 63)), (0.5, (69, 74, 82)), (0.75, (131, 141, 156)), (1.0, (154, 166, 184))]
BLAZE = [(0.0, (36, 22, 26)), (0.25, (73, 39, 34)), (0.5, (107, 50, 36)), (0.75, (244, 143, 50)), (1.0, (255, 208, 112))]
CAST = [(0.0, (30, 31, 34)), (0.33, (59, 61, 66)), (0.66, (85, 88, 94)), (1.0, (122, 126, 134))]


def pal(ramp):
    """Five colours of a ramp: darkest, dark, mid, light, lightest."""
    from workshop_common import ramp_colour
    return [ramp_colour(ramp, t) + (255,) for t in (0.0, 0.25, 0.5, 0.75, 1.0)]


def tex(name):
    return "%s:block/millworks/%s" % (MOD, name)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- textures -------------------------------------------------------------------------------------------------------

def plate(ramp, ribs=False, rivets=True):
    d, dk, mid, lt, lt2 = pal(ramp)
    im = Image.new("RGBA", (16, 16), mid)
    px = im.load()
    for i in range(16):
        px[i, 0] = lt
        px[0, i] = lt
        px[i, 15] = dk
        px[15, i] = dk
    px[0, 15] = px[15, 0] = mid
    if ribs:
        for y in (4, 8, 12):
            for x in range(1, 15):
                px[x, y] = dk
                px[x, y + 1] = lt if x % 2 == 0 else mid
    if rivets:
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            px[x, y] = lt2
            px[x + (1 if x < 8 else -1), y] = d if False else dk
    return im


def inside(ramp):
    d, dk, mid, lt, lt2 = pal(ramp)
    im = Image.new("RGBA", (16, 16), d)
    px = im.load()
    for y in range(0, 16, 4):
        for x in range(16):
            px[x, y] = dk
    for x in range(0, 16, 8):
        for y in range(16):
            px[x, y] = dk
    return im


def lid(ramp):
    d, dk, mid, lt, lt2 = pal(ramp)
    im = plate(ramp, rivets=True)
    px = im.load()
    for y in (5, 7, 9, 11):
        for x in range(4, 12):
            px[x, y] = dk
    return im


def bucket_chain(ramp):
    d, dk, mid, lt, lt2 = pal(ramp)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for x in (2, 13):
        for y in range(16):
            px[x, y] = lt if y % 2 == 0 else dk
    for y0 in (1, 9):
        for x in range(3, 13):
            px[x, y0] = lt2
        for y in range(y0 + 1, y0 + 4):
            for x in range(4, 12):
                px[x, y] = mid
            px[4, y] = lt
            px[11, y] = dk
        for x in range(4, 12):
            px[x, y0 + 4] = dk
        px[3, y0 + 1] = px[12, y0 + 1] = dk
    return im


def roller_drum(ramp):
    d, dk, mid, lt, lt2 = pal(ramp)
    im = Image.new("RGBA", (16, 16), mid)
    px = im.load()
    for x in range(16):
        px[x, 0] = lt
        px[x, 1] = lt
        px[x, 2] = mid
        px[x, 5] = dk
        px[x, 6] = dk
        px[x, 7] = mid
    for y in range(16):
        for x in (0, 15):
            px[x, y] = dk
        if y % 4 == 0:
            for x in range(2, 14, 4):
                px[x, y] = lt2
    return im


def counter_front(ramp, lit):
    d, dk, mid, lt, lt2 = pal(ramp)
    im = plate(ramp)
    px = im.load()
    for y in range(4, 12):
        for x in range(4, 12):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 14:
                px[x, y] = dk
    for y in range(5, 11):
        for x in range(5, 11):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 6:
                px[x, y] = (255, 70, 40, 255) if lit else (96, 24, 20, 255)
    px[6, 6] = (255, 255, 255, 255) if lit else (150, 60, 50, 255)
    return im


def make_textures():
    chute = {"chute": "steel_chute", "chute_large": "steel_chute_large", "chute_hole": "steel_chute_hole"}
    for src, dst in chute.items():
        save_texture("block/millworks/" + dst, recolour(create_texture("block/" + src), STEEL))
    for prefix, ramp in (("", STEEL), ("compressed_", BLAZE)):
        save_texture("block/millworks/%sbucket_elevator_frame" % prefix, plate(ramp, rivets=True))
        save_texture("block/millworks/%sbucket_elevator_side" % prefix, plate(ramp, ribs=True, rivets=False))
        save_texture("block/millworks/%sbucket_elevator_inside" % prefix, inside(ramp))
        save_texture("block/millworks/%sbucket_elevator_lid" % prefix, lid(ramp))
        save_texture("block/millworks/%sbucket_chain" % prefix, bucket_chain(ramp))
    save_texture("block/millworks/roller_conveyor_plate", plate(CAST, rivets=True))
    save_texture("block/millworks/roller_conveyor_rail", plate(CAST, ribs=True, rivets=False))
    save_texture("block/millworks/roller_drum", roller_drum(STEEL))
    save_texture("block/millworks/item_counter_side", plate(STEEL, rivets=True))
    save_texture("block/millworks/item_counter_front", counter_front(STEEL, False))
    save_texture("block/millworks/item_counter_front_active", counter_front(STEEL, True))
    # The chain sprites are used by a renderer, not a model: add them to the block atlas.
    write_json(ASSETS.parent / "minecraft/atlases/blocks.json", {"sources": [
        {"type": "minecraft:single", "resource": tex("bucket_chain")},
        {"type": "minecraft:single", "resource": tex("compressed_bucket_chain")},
    ]})


# ---- models ---------------------------------------------------------------------------------------------------------

def jar_json(member):
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return json.loads(z.read(member))


CHUTE_MODELS = ["block", "block_intersection", "block_windowed", "block_diagonal", "block_diagonal_intersection",
                "block_diagonal_encased"]
CHUTE_MAP = {"create:block/chute": tex("steel_chute"), "create:block/chute_large": tex("steel_chute_large"),
             "create:block/chute_hole": tex("steel_chute_hole"),
             "create:block/industrial_iron_block": "%s:block/steel_sheet_block" % MOD,
             "create:block/industrial_iron_block_top": "%s:block/steel_sheet_block" % MOD}


def make_chute():
    for name in CHUTE_MODELS:
        parent = jar_json("assets/create/models/block/chute/%s.json" % name)
        textures = {k: CHUTE_MAP[v] for k, v in parent["textures"].items()}
        write_model("block/millworks/steel_chute/" + name,
                    {"parent": "create:block/chute/" + name, "render_type": "minecraft:cutout_mipped", "textures": textures})
    state = json.dumps(jar_json("assets/create/blockstates/chute.json"))
    state = state.replace("create:block/chute/", "%s:block/millworks/steel_chute/" % MOD)
    write_json(ASSETS / "blockstates/steel_chute.json", json.loads(state))
    write_json(MODELS / "item/steel_chute.json", {"parent": "%s:block/millworks/steel_chute/block" % MOD})


def elevator_elements(part):
    el = []
    F = "#frame"
    for x, z in ((0, 0), (14, 0), (0, 14), (14, 14)):
        el.append(box((x, 0, z), (x + 2, 16, z + 2), F))
    base = part in ("single", "bottom")
    capped = part in ("single", "top")
    # Side walls (along the shaft axis for facing north); the base block has a shaft hole in each.
    for x0, outer, inner in ((0, "west", "east"), (14, "east", "west")):
        faces = {outer: "#side", inner: "#inside", "north": "#inside", "south": "#inside", "up": "#inside", "down": "#inside"}
        if base:
            for (y0, y1, z0, z1) in ((0, 5, 2, 14), (11, 16, 2, 14), (5, 11, 2, 5), (5, 11, 11, 14)):
                el.append(box((x0, y0, z0), (x0 + 2, y1, z1), faces))
        else:
            el.append(box((x0, 0, 2), (x0 + 2, 16, 14), faces))
    el.append(box((2, 0, 14), (14, 16, 16), {"south": "#side", "north": "#inside", "east": "#inside", "west": "#inside",
                                             "up": "#inside", "down": "#inside"}))
    el.append(box((2, 0, 0), (14, 1, 2), F, faces=("north", "south", "up", "down")))
    el.append(box((2, 15, 0), (14, 16, 2), F, faces=("north", "south", "up", "down")))
    if base:
        el.append(box((2, 0, 2), (14, 2, 14), "#frame", faces=("up", "down")))
    if capped:
        el.append(box((0, 14, 0), (16, 16, 16), {"up": "#lid", "down": "#inside", "north": "#side", "south": "#side",
                                                 "east": "#side", "west": "#side"}))
        el.append(box((5, 5, -3), (11, 11, 2), F, faces=("north", "east", "west", "up", "down")))
    return el


def make_elevator():
    for prefix in ("", "compressed_"):
        for part in ("single", "bottom", "middle", "top"):
            write_model("block/millworks/%sbucket_elevator_%s" % (prefix, part), {
                "parent": "minecraft:block/block",
                "render_type": "minecraft:cutout",
                "textures": {"frame": tex(prefix + "bucket_elevator_frame"), "side": tex(prefix + "bucket_elevator_side"),
                             "inside": tex(prefix + "bucket_elevator_inside"), "lid": tex(prefix + "bucket_elevator_lid"),
                             "particle": tex(prefix + "bucket_elevator_side")},
                "elements": elevator_elements(part)})
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for part in ("single", "bottom", "middle", "top"):
                v = {"model": tex("%sbucket_elevator_%s" % (prefix, part)).replace("block/millworks", "block/millworks")}
                if y:
                    v["y"] = y
                variants["facing=%s,part=%s" % (facing, part)] = v
        write_json(ASSETS / ("blockstates/%sbucket_elevator.json" % prefix), {"variants": variants})
        write_json(MODELS / ("item/%sbucket_elevator.json" % prefix),
                   {"parent": "%s:block/millworks/%sbucket_elevator_single" % (MOD, prefix)})


def drum(z0, z1, cy=6, keep=True):
    """An octagonal roller along X: a box plus the same box turned 45 degrees."""
    cz = (z0 + z1) / 2
    h = (z1 - z0) / 2
    a = box((2, cy - h, z0), (14, cy + h, z1), "#drum")
    b = box((2, cy - h, z0), (14, cy + h, z1), "#drum")
    b["rotation"] = {"angle": 45, "axis": "x", "origin": [8, cy, cz]}
    return [a, b]


def conveyor_elements(powered):
    el = [box((0, 0, 0), (16, 2, 16), "#plate"),
          box((0, 2, 0), (2, 8, 16), {"west": "#rail", "east": "#rail", "north": "#rail", "south": "#rail", "up": "#plate",
                                      "down": "#plate"}),
          box((14, 2, 0), (16, 8, 16), {"west": "#rail", "east": "#rail", "north": "#rail", "south": "#rail", "up": "#plate",
                                        "down": "#plate"})]
    for z0, z1 in ((1, 5), (11, 15)) if powered else ((1, 5), (6, 10), (11, 15)):
        el += drum(z0, z1)
    if powered:
        # An axle block where the spinning roller (drawn by the renderer) sits, so the gap is never empty.
        el.append(box((2, 2, 6), (14, 4, 10), "#plate", faces=("north", "south", "up")))
    return el


def make_roller():
    textures = {"plate": tex("roller_conveyor_plate"), "rail": tex("roller_conveyor_rail"), "drum": tex("roller_drum"),
                "particle": tex("roller_conveyor_plate")}
    for name, powered in (("roller_conveyor", False), ("powered_roller_conveyor", True)):
        write_model("block/millworks/" + name, {"parent": "minecraft:block/block", "textures": textures,
                                                "elements": conveyor_elements(powered)})
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            v = {"model": tex(name)}
            if y:
                v["y"] = y
            variants["facing=" + facing] = v
        write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": variants})
        write_json(MODELS / ("item/%s.json" % name), {"parent": "%s:block/millworks/%s" % (MOD, name)})
    # The spinning roller: an octagon about the block's centre; the renderer lowers it to the roller row.
    write_model("block/millworks/roller_drum", {
        "parent": "minecraft:block/block", "textures": {"drum": tex("roller_drum"), "particle": tex("roller_drum")},
        "elements": drum(6, 10, cy=8)})


def make_counter():
    for name, front in (("item_counter", "item_counter_front"), ("item_counter_active", "item_counter_front_active")):
        side = "#side"
        write_model("block/millworks/" + name, {
            "parent": "minecraft:block/cube", "textures": {
                "side": tex("item_counter_side"), "front": tex(front), "particle": tex("item_counter_side"),
                "up": "#side", "down": "#side", "east": "#side", "west": "#side", "south": "#side", "north": "#front"}})
    variants = {}
    rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    for facing, r in rot.items():
        for powered in ("false", "true"):
            v = {"model": tex("item_counter_active" if powered == "true" else "item_counter")}
            v.update(r)
            variants["facing=%s,powered=%s" % (facing, powered)] = v
    write_json(ASSETS / "blockstates/item_counter.json", {"variants": variants})
    write_json(MODELS / "item/item_counter.json", {"parent": "%s:block/millworks/item_counter" % MOD})


# ---- loot tables and recipes ---------------------------------------------------------------------------------------------

IDS = ["steel_chute", "bucket_elevator", "compressed_bucket_elevator", "roller_conveyor", "powered_roller_conveyor",
       "item_counter"]


def make_loot():
    for i in IDS:
        write_json(DATA / ("loot_table/blocks/%s.json" % i), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, i)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def shaped(pattern, key, result, count):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": result}}


def make_recipes():
    d = DATA / "recipe/crafting/millworks"
    plate_steel = tag("createevenmorerecipes:gated/plates/steel")
    write_json(d / "steel_chute.json", shaped(["S", "S"], {"S": plate_steel}, MOD + ":steel_chute", 4))
    write_json(d / "bucket_elevator.json", shaped(
        ["SBS", "SLS", "SBS"], {"S": plate_steel, "B": item("minecraft:bucket"), "L": item("create:belt_connector")},
        MOD + ":bucket_elevator", 4))
    write_json(d / "compressed_bucket_elevator.json", {
        "type": "create:mechanical_crafting", "accept_mirrored": False, "category": "misc",
        "key": {"B": item(MOD + ":blazesteel_sheet_block"), "E": item(MOD + ":bucket_elevator"),
                "T": item(MOD + ":thermal_mechanism")},
        "pattern": ["BEB", "BTB", "BEB"], "result": {"count": 4, "id": MOD + ":compressed_bucket_elevator"},
        "show_notification": False})
    write_json(d / "roller_conveyor.json", shaped(["RRR", "C C"], {"R": item("create:shaft"), "C": tag("createevenmorerecipes:gated/plates/cast_iron")},
                                                  MOD + ":roller_conveyor", 6))
    write_json(d / "powered_roller_conveyor.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [item(MOD + ":roller_conveyor"), item("create:cogwheel")],
        "result": {"count": 1, "id": MOD + ":powered_roller_conveyor"}})
    write_json(d / "item_counter.json", shaped([" O ", "SCS"], {"O": item("create:stockpile_switch"), "S": plate_steel,
                                                                "C": item("create:electron_tube")},
                                               MOD + ":item_counter", 1))


if __name__ == "__main__":
    make_textures()
    make_chute()
    make_elevator()
    make_roller()
    make_counter()
    make_loot()
    make_recipes()
    print("Conveyance assets written.")
