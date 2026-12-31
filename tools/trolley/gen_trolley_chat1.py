#!/usr/bin/env python3
"""Overhead Trolleys chat 1: textures, models, blockstates, item models, loot tables, recipes and the `overhead_line`
advancement of the Overhead Rail, Rail Switch, Trolley Depot, Loading Station, Drive Wheel and the Trolley item
(never hand-edit them; guide/systems/trolley.md).

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_chat1.py

Writes `textures/block/trolley/*.png` and `textures/item/trolley/*.png` (procedural, seeded), `models/block/trolley/`,
`blockstates/<id>.json`, `models/item/<id>.json`, `loot_table/blocks/<id>.json`, `recipe/crafting/trolley/<id>.json`
and `advancement/kinetic/overhead_line.json`. Block models are written for every direction (no blockstate
rotations), from the Millworks pneumatic geometry helpers. Deterministic: a rerun leaves `git status` clean. Lang keys
are not written here (tools/lang_add.py once, then hand-edited).
"""

import random
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "logistics2"))
sys.path.insert(0, str(HERE.parent / "millworks"))
from gen_logistics2_chat1 import ASSETS, DATA, MOD, item, loot, save, tag, write_json  # noqa: E402
from gen_pneumatic import DIRS, box, model, part, write_model  # noqa: E402

TEX_BLOCK = ASSETS / "textures/block/trolley"
TEX_ITEM = ASSETS / "textures/item/trolley"
B = "%s:block/trolley/" % MOD
I = "%s:item/trolley/" % MOD
MILL = "%s:block/millworks/" % MOD


# ---- Textures ---------------------------------------------------------------------------------------------------------

def panel(dark, light, seed, border=None, rivets=False, stripes=0):
    """A 16x16 metal tile: noise between two colours, an optional darker border, rivets and horizontal grooves."""
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = rng.random() * 0.45 + (0.25 if (x + y) % 5 == 0 else 0.0)
            px[x, y] = tuple(int(dark[i] + (light[i] - dark[i]) * t) for i in range(3)) + (255,)
    if stripes:
        for y in range(stripes, 16, stripes):
            for x in range(16):
                px[x, y] = tuple(int(c * 0.72) for c in dark) + (255,)
    if border:
        for i in range(16):
            for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
                px[x, y] = border + (255,)
    if rivets:
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            px[x, y] = tuple(min(255, int(c * 1.5)) for c in light) + (255,)
    return img


def arrow(img, colour, up=True):
    px = img.load()
    rows = [(7, 8), (6, 9), (5, 10), (4, 11)] if up else [(4, 11), (5, 10), (6, 9), (7, 8)]
    for k, (a, b) in enumerate(rows):
        for x in range(a, b + 1):
            px[x, 4 + k] = colour + (255,)
    for y in range(8, 12):
        for x in (7, 8):
            px[x, y if up else 15 - y] = colour + (255,)
    return img


IRON = ((58, 62, 68), (150, 156, 164))
BRASS = ((120, 84, 28), (222, 176, 76))


def textures():
    save(panel(*IRON, 1, border=(36, 38, 42), stripes=4), TEX_BLOCK / "rail_beam.png")
    save(panel(*BRASS, 2, border=(78, 52, 14)), TEX_BLOCK / "rail_flange.png")
    save(panel(*IRON, 3, border=(36, 38, 42), rivets=True), TEX_BLOCK / "rail_core.png")
    save(panel((70, 62, 54), (170, 154, 136), 4, border=(40, 34, 28), rivets=True), TEX_BLOCK / "switch_hub.png")
    save(arrow(panel((196, 120, 20), (240, 176, 56), 5, border=(90, 52, 8)), (60, 30, 4)), TEX_BLOCK / "switch_output.png")
    save(arrow(panel((120, 20, 16), (220, 64, 52), 6, border=(60, 8, 6)), (40, 4, 4)), TEX_BLOCK / "switch_closed.png")
    save(panel((70, 76, 90), (150, 160, 180), 7, border=(36, 40, 50), rivets=True, stripes=5), TEX_BLOCK / "depot_manual.png")
    auto = panel((70, 76, 90), (150, 160, 180), 8, border=(36, 40, 50), rivets=True, stripes=5)
    for x in range(4, 12):
        auto.putpixel((x, 7), (70, 220, 90, 255))
        auto.putpixel((x, 8), (40, 150, 60, 255))
    save(auto, TEX_BLOCK / "depot_auto.png")
    save(panel((70, 62, 54), (170, 154, 136), 9, border=(40, 34, 28), rivets=True), TEX_BLOCK / "station_hub.png")
    save(arrow(panel((44, 110, 56), (110, 190, 120), 10, border=(20, 56, 28)), (14, 40, 18), up=False), TEX_BLOCK / "station_load.png")
    save(arrow(panel((130, 84, 36), (214, 160, 90), 11, border=(70, 42, 14)), (60, 34, 10), up=True), TEX_BLOCK / "station_unload.png")
    save(panel((52, 56, 62), (120, 126, 136), 12, border=(30, 32, 36), rivets=True, stripes=4), TEX_BLOCK / "wheel_body.png")
    save(panel((20, 20, 22), (64, 62, 60), 13, border=(10, 10, 12), stripes=2), TEX_BLOCK / "wheel_tyre.png")
    save(panel((70, 100, 124), (140, 176, 204), 14, border=(30, 48, 64), rivets=True), TEX_ITEM / "trolley_body.png")
    save(panel((196, 200, 206), (252, 252, 252), 15, border=(150, 154, 162), stripes=4), TEX_ITEM / "trolley_paint.png")
    save(panel(*BRASS, 15, border=(78, 52, 14), stripes=3), TEX_ITEM / "trolley_plate.png")
    save(panel(*IRON, 16, border=(30, 32, 36)), TEX_ITEM / "trolley_wheel.png")


# ---- Geometry ---------------------------------------------------------------------------------------------------------

def tex(**kw):
    return dict(kw)


def paint_band(lo, hi):
    """A thin band round a trolley's cargo body with tint index 0: `TrolleyClient` tints it with the trolley's paint (white = unpainted)."""
    band = box((lo[0] - 0.1, lo[1] + 2, lo[2] - 0.1), (hi[0] + 0.1, lo[1] + 4, hi[2] + 0.1), "#paint",
               faces=("north", "east", "south", "west"))
    for face in band["faces"].values():
        face["tintindex"] = 0
    return band


def bm(name, m):
    write_model("block/trolley/" + name, m)


def ref(name):
    return B + name


RAIL_TEX = tex(beam=B + "rail_beam", flange=B + "rail_flange", core=B + "rail_core")


def arm(d):
    """A 4-pixel rail beam from the core to the edge with a brass collar at the open end."""
    return [part(d, (6, 6, 0), (10, 10, 5), "#beam", skip=("south",)), part(d, (5, 5, 0), (11, 11, 1), "#flange", skip=("south",))]


def rail_core():
    return [box((5, 5, 5), (11, 11, 11), "#core")]


def models():
    for d in DIRS:
        bm("rail_arm_" + d, model(arm(d), RAIL_TEX, "#beam"))
    bm("rail_core", model(rail_core(), RAIL_TEX, "#core"))
    bm("rail_item", model(rail_core() + arm("east") + arm("west"), RAIL_TEX, "#core"))
    # Switch: a hub with the output marker (amber, red when powered = every trolley takes it).
    stex = dict(RAIL_TEX, hub=B + "switch_hub", mark=B + "switch_output", closed=B + "switch_closed")
    bm("switch_core", model([box((3, 3, 3), (13, 13, 13), "#hub")], stex, "#hub"))
    for d in DIRS:
        bm("switch_output_" + d, model([part(d, (5, 5, 2.5), (11, 11, 3), "#mark", skip=("south",))], stex, "#mark"))
        bm("switch_forced_" + d, model([part(d, (5, 5, 2.5), (11, 11, 3), "#closed", skip=("south",))], stex, "#closed"))
    bm("switch_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("north") + arm("south")
                            + [part("east", (5, 5, 2.5), (11, 11, 3), "#mark", skip=("south",))], stex, "#hub"))
    # Depot: a big box, a green stripe when automatic.
    for name in ("manual", "auto"):
        dtex = dict(RAIL_TEX, body=B + "depot_" + name)
        bm("depot_" + name, model([box((2, 2, 2), (14, 14, 14), "#body")], dtex, "#body"))
    dtex = dict(RAIL_TEX, body=B + "depot_manual")
    bm("depot_item", model([box((2, 2, 2), (14, 14, 14), "#body")] + arm("east") + arm("west"), dtex, "#body"))
    # Loading Station: hub, neck and a wide flange on the inventory side, per facing and mode.
    for mode in ("load", "unload"):
        ltex = dict(RAIL_TEX, hub=B + "station_hub", flange_mode=B + "station_" + mode)
        for d in DIRS:
            elements = [box((3, 3, 3), (13, 13, 13), "#hub"), part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                        part(d, (2, 2, 0), (14, 14, 2), "#flange_mode")]
            bm("station_%s_%s" % (mode, d), model(elements, ltex, "#flange_mode"))
    ltex = dict(RAIL_TEX, hub=B + "station_hub", flange_mode=B + "station_load")
    bm("station_item", model([box((3, 3, 3), (13, 13, 13), "#hub"), part("down", (4, 4, 2), (12, 12, 3), "#beam"),
                              part("down", (2, 2, 0), (14, 14, 2), "#flange_mode")] + arm("up"), ltex, "#flange_mode"))
    # Drive Wheel: a body with a tyre disc on the front (against the rail) and a shaft on the back.
    wtex = dict(RAIL_TEX, body=B + "wheel_body", tyre=B + "wheel_tyre", shaft=MILL + "air_compressor_shaft")
    for d in DIRS:
        elements = [
            part(d, (2, 2, 3), (14, 14, 12), "#body"),
            part(d, (3, 3, 0), (13, 13, 3), {"north": "#tyre", "south": "#tyre", "east": "#tyre", "west": "#tyre", "up": "#tyre",
                                             "down": "#tyre"}),
            part(d, (6, 6, 12), (10, 10, 16), "#shaft"),
        ]
        bm("wheel_" + d, model(elements, wtex, "#body"))
    # Trolley: two clamp plates either side of the rail, wheels on top, a cargo body hanging below.
    ttex = {"body": I + "trolley_body", "plate": I + "trolley_plate", "wheel": I + "trolley_wheel", "particle": I + "trolley_body",
            "paint": I + "trolley_paint"}
    elements = [
        box((4, 4, 3), (12, 10, 13), "#body"),
        paint_band((4, 4, 3), (12, 10, 13)),
        box((4.5, 9, 4), (6, 15, 12), "#plate"),
        box((10, 9, 4), (11.5, 15, 12), "#plate"),
        box((3.5, 12, 4.5), (4.5, 15, 7), "#wheel"),
        box((3.5, 12, 9), (4.5, 15, 11.5), "#wheel"),
        box((11.5, 12, 4.5), (12.5, 15, 7), "#wheel"),
        box((11.5, 12, 9), (12.5, 15, 11.5), "#wheel"),
    ]
    display = {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [0.8, 0.8, 0.8]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
        "fixed": {"rotation": [0, 90, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 3, 0], "scale": [0.55, 0.55, 0.55]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 3, 0], "scale": [0.55, 0.55, 0.55]},
    }
    write_json(ASSETS / "models/item/trolley.json",
               {"parent": "minecraft:block/block", "textures": ttex, "elements": elements, "display": display})


# ---- Blockstates, item models, loot ---------------------------------------------------------------------------------

def blockstates():
    states = ASSETS / "blockstates"

    def arms():
        return [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]

    write_json(states / "overhead_rail.json", {"multipart": [{"apply": {"model": ref("rail_core")}}] + arms()})
    switch = [{"apply": {"model": ref("switch_core")}}]
    for d in DIRS:
        switch.append({"when": {"output": d, "powered": "false"}, "apply": {"model": ref("switch_output_" + d)}})
        switch.append({"when": {"output": d, "powered": "true"}, "apply": {"model": ref("switch_forced_" + d)}})
    write_json(states / "rail_switch.json", {"multipart": switch + arms()})
    write_json(states / "trolley_depot.json", {"multipart": [
        {"when": {"auto": "false"}, "apply": {"model": ref("depot_manual")}},
        {"when": {"auto": "true"}, "apply": {"model": ref("depot_auto")}}] + arms()})
    station = []
    for mode in ("load", "unload"):
        for d in DIRS:
            station.append({"when": {"facing": d, "mode": mode}, "apply": {"model": ref("station_%s_%s" % (mode, d))}})
    write_json(states / "loading_station.json", {"multipart": station + arms()})
    write_json(states / "drive_wheel.json", {"variants": {"facing=" + d: {"model": ref("wheel_" + d)} for d in DIRS}})


BLOCK_IDS = {"overhead_rail": "rail_item", "rail_switch": "switch_item", "trolley_depot": "depot_item",
             "loading_station": "station_item", "drive_wheel": "wheel_north"}


def items_and_loot():
    for bid, item_model in BLOCK_IDS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


# ---- Recipes and advancement ----------------------------------------------------------------------------------------

def lg(name):
    return "%s:%s" % (MOD, name)


MECH = lg("andesite_mechanism")
RECIPES = {
    # Frontier tier: iron sheets, andesite alloy and the Andesite Mechanism; the Loading Station is Brass (Precision Mechanism).
    "overhead_rail": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["IAI", "AMA", "IAI"],
                      "key": {"I": item("create:iron_sheet"), "A": item("create:andesite_alloy"), "M": item(MECH)},
                      "result": {"count": 8, "id": lg("overhead_rail")}},
    "trolley": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["ASA", "ICI", "W W"],
                "key": {"A": item("create:andesite_alloy"), "S": item("create:shaft"), "I": item("create:iron_sheet"),
                        "C": item("minecraft:barrel"), "W": item("create:cogwheel")},
                "result": {"count": 1, "id": lg("trolley")}},
    "trolley_depot": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["IRI", "ACA", "AMA"],
                      "key": {"I": item("create:iron_sheet"), "R": item(lg("overhead_rail")),
                              "A": item("create:andesite_alloy"), "C": item("create:andesite_casing"), "M": item(MECH)},
                      "result": {"count": 1, "id": lg("trolley_depot")}},
    "rail_switch": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" R ", "RFR", " R "],
                    "key": {"R": item(lg("overhead_rail")), "F": item("create:andesite_funnel")},
                    "result": {"count": 1, "id": lg("rail_switch")}},
    "loading_station": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item(lg("overhead_rail")), item("create:brass_funnel"), item("create:precision_mechanism"),
                                        item("create:andesite_casing")],
                        "result": {"count": 1, "id": lg("loading_station")}},
    "drive_wheel": {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [item("create:andesite_casing"), item("create:large_cogwheel"), item(lg("overhead_rail")),
                                    item(MECH)],
                    "result": {"count": 1, "id": lg("drive_wheel")}},
}


def advancement():
    items = ["overhead_rail", "trolley", "trolley_depot", "loading_station", "rail_switch", "drive_wheel"]
    write_json(DATA / "advancement/kinetic/overhead_line.json", {
        "display": {
            "icon": {"id": lg("trolley")},
            "title": {"translate": "advancements.%s.kinetic.overhead_line.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.overhead_line.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/pneumatic_post"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Overhead Trolleys chat 1 assets and data.")


if __name__ == "__main__":
    main()
