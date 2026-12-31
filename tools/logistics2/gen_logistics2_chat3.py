#!/usr/bin/env python3
"""Generates Logistics II chat 3's assets and data (never hand-edit them): Fluid Packager, Tank Port, Tank Level Gauge
and the `liquid_logistics` advancement.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/logistics2/gen_logistics2_chat3.py

Writes, for the two tank packagers: the Compressed Packager's nine textures recoloured (`textures/block/<id>/`), six block
models (Create's packager models with those textures, like the Production Port), the blockstate (facing x linked x
powered), item model and loot table; for the gauge: textures (a glass level tube on the front, lit red when low), block
model (+ `_powered`), blockstate, item model, loot table; `recipe/crafting/logistics2/<id>.json`;
`advancement/kinetic/liquid_logistics.json`. Deterministic, so a rerun leaves `git status` clean. Lang keys are not
written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, jar_image, loot, lerp, recolour, save,  # noqa: E402
                                  write_json)

PACKAGER_TEXTURES = ["details", "frame", "horizontal_linked", "horizontal_powered", "horizontal_unpowered", "particle",
                     "vertical_linked", "vertical_powered", "vertical_unpowered"]

# id -> two-colour ramp the Compressed Packager's textures are recoloured onto
PACKAGERS = {
    "fluid_packager": {"dark": (8, 30, 58), "light": (120, 200, 250)},
    "tank_port": {"dark": (54, 26, 8), "light": (245, 170, 96)},
}


def gen_packager(name, spec):
    src = ASSETS / "textures/block/compressed_packager"
    for tex in PACKAGER_TEXTURES:
        img = Image.open(src / ("%s.png" % tex)).convert("RGBA")
        save(recolour(img, spec["dark"], spec["light"]), ASSETS / "textures/block" / name / ("%s.png" % tex))

    def model(suffix, front, key):
        # Create's packager has one parent per state; the front texture is "2" (horizontal) or "5" (vertical).
        write_json(ASSETS / "models/block" / name / ("%s.json" % suffix), {
            "parent": "create:block/packager/%s" % suffix,
            "render_type": "minecraft:cutout_mipped",
            "textures": {
                "0": "%s:block/%s/frame" % (MOD, name),
                "1": "%s:block/%s/details" % (MOD, name),
                "particle": "%s:block/%s/particle" % (MOD, name),
                key: "%s:block/%s/%s" % (MOD, name, front),
            },
        })

    for vertical in (False, True):
        base = "block_vertical" if vertical else "block"
        orient = "vertical" if vertical else "horizontal"
        key = "5" if vertical else "2"
        model(base, "%s_unpowered" % orient, key)
        model(base + "_powered", "%s_powered" % orient, key)
        model(base + "_linked", "%s_linked" % orient, key)

    variants = {}
    for facing, y in (("down", None), ("east", 270), ("north", 180), ("south", None), ("up", None), ("west", 90)):
        vertical = facing in ("up", "down")
        base = "block_vertical" if vertical else "block"
        for linked in ("false", "true"):
            for powered in ("false", "true"):
                suffix = "_linked" if linked == "true" else "_powered" if powered == "true" else ""
                entry = {"model": "%s:block/%s/%s%s" % (MOD, name, base, suffix)}
                if y:
                    entry["y"] = y
                variants["facing=%s,linked=%s,powered=%s" % (facing, linked, powered)] = entry
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": variants})
    write_json(ASSETS / "models/item" / ("%s.json" % name), {
        "parent": "create:block/packager/item",
        "textures": {
            "0": "%s:block/%s/frame" % (MOD, name),
            "1": "%s:block/%s/details" % (MOD, name),
            "particle": "%s:block/%s/particle" % (MOD, name),
            "2": "%s:block/%s/horizontal_unpowered" % (MOD, name),
            "3": "create:block/packager_iris_closed",
        },
    })
    loot(name)


def px_rect(img, x0, y0, x1, y1, colour):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = colour + (255,)


def gen_gauge():
    name = "tank_level_gauge"
    copper = jar_image("assets/create/textures/block/copper_casing.png")
    side = recolour(copper, (40, 22, 12), (226, 150, 102))
    tex = ASSETS / "textures/block"
    save(side, tex / ("%s_side.png" % name))
    top = side.copy()
    px_rect(top, 4, 4, 11, 11, (60, 34, 20))          # slot plate for the slip
    px_rect(top, 5, 5, 10, 10, (214, 196, 160))
    save(top, tex / ("%s_top.png" % name))

    for suffix, lamp in (("", (70, 24, 20)), ("_powered", (255, 70, 50))):
        front = side.copy()
        px_rect(front, 5, 1, 10, 14, (52, 30, 18))     # tube frame
        px_rect(front, 6, 2, 9, 13, (30, 46, 60))      # glass, empty part
        for y in range(7, 14):                         # liquid, lower half, lighter at the top
            px_rect(front, 6, y, 9, y, lerp((40, 110, 200), (120, 200, 250), (13 - y) / 6))
        for y in (4, 7, 10):                           # scale marks
            px_rect(front, 11, y, 12, y, (250, 230, 190))
        px_rect(front, 2, 2, 3, 3, lamp)               # low lamp
        save(front, tex / ("%s_front%s.png" % (name, suffix)))
        write_json(ASSETS / "models/block" / ("%s%s.json" % (name, suffix)), {
            "parent": "minecraft:block/block",
            "textures": {
                "side": "%s:block/%s_side" % (MOD, name),
                "top": "%s:block/%s_top" % (MOD, name),
                "front": "%s:block/%s_front%s" % (MOD, name, suffix),
                "particle": "%s:block/%s_side" % (MOD, name),
            },
            "elements": [{
                "from": [0, 0, 0], "to": [16, 16, 16],
                "faces": {
                    "north": {"uv": [0, 0, 16, 16], "texture": "#front", "cullface": "north"},
                    "south": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "south"},
                    "east": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "east"},
                    "west": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "west"},
                    "up": {"uv": [0, 0, 16, 16], "texture": "#top", "cullface": "up"},
                    "down": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "down"},
                },
            }],
        })
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for powered in ("false", "true"):
            entry = {"model": "%s:block/%s%s" % (MOD, name, "_powered" if powered == "true" else "")}
            if y:
                entry["y"] = y
            variants["facing=%s,powered=%s" % (facing, powered)] = entry
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": variants})
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
    loot(name)


def lg(name):
    return "%s:%s" % (MOD, name)


RECIPES = {
    # A Compressed Packager that fills: a Fluid Tank, a Spout and a Logistics Mechanism.
    "fluid_packager": {"type": "minecraft:crafting_shapeless", "category": "misc",
                       "ingredients": [item(lg("compressed_packager")), item("create:fluid_tank"), item("create:spout"),
                                       item(lg("logistics_mechanism"))],
                       "result": {"count": 1, "id": lg("fluid_packager")}},
    # The receiving end: a Packager that empties (Item Drain) into a tank (Fluid Pipe).
    "tank_port": {"type": "minecraft:crafting_shapeless", "category": "misc",
                  "ingredients": [item("create:packager"), item("create:item_drain"), item("create:fluid_pipe"),
                                  item(lg("logistics_mechanism"))],
                  "result": {"count": 1, "id": lg("tank_port")}},
    "tank_level_gauge": {"type": "minecraft:crafting_shapeless", "category": "misc",
                         "ingredients": [item("create:stock_link"), item("minecraft:comparator"), item("create:fluid_valve"),
                                         item("create:copper_casing")],
                         "result": {"count": 1, "id": lg("tank_level_gauge")}},
}


def advancement():
    items = ["fluid_packager", "tank_port", "tank_level_gauge"]
    write_json(DATA / "advancement/kinetic/liquid_logistics.json", {
        "display": {
            "icon": {"id": lg("fluid_packager")},
            "title": {"translate": "advancements.%s.kinetic.liquid_logistics.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.liquid_logistics.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/parcel_service"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    for name, spec in PACKAGERS.items():
        gen_packager(name, spec)
    gen_gauge()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/logistics2" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Logistics II chat 3 assets and data.")


if __name__ == "__main__":
    main()
