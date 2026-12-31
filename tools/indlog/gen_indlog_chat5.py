#!/usr/bin/env python3
"""Generates Industrial Logistics chat 5's assets and data (never hand-edit them): the Compressed and Supercompressed
twins of the Line Feeder, the Container Packager and the Pumping Station, their crafting recipes and the `logistics_twins`
advancement.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/indlog/gen_indlog_chat5.py

Writes: for the four packager twins the Compressed Packager's textures recoloured, models, blockstate, item model and loot
table (helper of Logistics II chat 3); for the two pump twins three textures, the model, blockstate, item model and loot
table (the plain pump's shape, recoloured via chat 3's `plain`); `recipe/crafting/indlog/<id>.json`;
`advancement/kinetic/logistics_twins.json`. Compressed recipe: the plain machine in the middle, four Steel Sheet Blocks and
a Thermal Mechanism (Steel-graded, so `check_supercompressed.py` asks for a sibling); Supercompressed: the Compressed twin in
the middle, four Blazesteel Sheet Blocks and the same mechanism. Deterministic. Lang keys: tools/lang_add.py.
"""

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "logistics2"))
sys.path.insert(0, str(HERE))
from gen_logistics2_chat1 import ASSETS, DATA, MOD, item, loot, save, write_json  # noqa: E402
from gen_logistics2_chat3 import gen_packager  # noqa: E402
from gen_indlog_chat3 import plain  # noqa: E402

BLOCK_TEX = ASSETS / "textures/block/indlog"

# (dark, light) of the recoloured Compressed Packager: blue and magenta for the Feeder, gold and ember for the Container Packager.
PACKAGERS = {
    "compressed_line_feeder": {"dark": (22, 24, 78), "light": (140, 160, 255)},
    "supercompressed_line_feeder": {"dark": (74, 12, 80), "light": (255, 120, 224)},
    "compressed_container_packager": {"dark": (84, 52, 0), "light": (255, 214, 90)},
    "supercompressed_container_packager": {"dark": (96, 18, 8), "light": (255, 110, 70)},
}

# Pump bodies: (base, light edge, dark edge) of the plate.
PUMPS = {
    "compressed_pumping_station": ((60, 96, 150, 255), (112, 156, 216, 255), (28, 52, 92, 255)),
    "supercompressed_pumping_station": ((130, 60, 120, 255), (206, 124, 196, 255), (76, 28, 70, 255)),
}


def lg(name):
    return "%s:%s" % (MOD, name)


def gen_pump(name, colours):
    base, light, dark = colours
    save(plain(base, light, dark), BLOCK_TEX / ("%s_body.png" % name))
    top = plain(base, light, dark)
    d = ImageDraw.Draw(top)
    d.ellipse([4, 4, 11, 11], fill=dark)
    d.ellipse([6, 6, 9, 9], fill=light)
    save(top, BLOCK_TEX / ("%s_top.png" % name))
    port = Image.new("RGBA", (16, 16), (46, 54, 64, 255))
    d = ImageDraw.Draw(port)
    d.rectangle([0, 0, 15, 15], outline=dark)
    d.ellipse([3, 3, 12, 12], fill=(20, 24, 30, 255), outline=light)
    save(port, BLOCK_TEX / ("%s_port.png" % name))

    def face(tex, uv=(0, 0, 16, 16)):
        return {"uv": list(uv), "texture": "#" + tex}

    body = {"from": [2, 2, 2], "to": [14, 14, 14], "faces": {
        "north": face("body"), "south": face("body"), "east": face("body"), "west": face("body"),
        "up": face("top"), "down": face("top")}}
    side = lambda t: face("body", (5, 5, 11, 7))  # noqa: E731
    out = {"from": [5, 5, 0], "to": [11, 11, 2], "faces": {
        "north": face("port", (5, 5, 11, 11)), "east": side(0), "west": side(0), "up": side(0), "down": side(0)}}
    inlet = {"from": [5, 5, 14], "to": [11, 11, 16], "faces": {
        "south": face("port", (5, 5, 11, 11)), "east": side(0), "west": side(0), "up": side(0), "down": side(0)}}
    write_json(ASSETS / "models/block/indlog" / ("%s.json" % name), {
        "parent": "minecraft:block/block",
        "textures": {"particle": "%s:block/indlog/%s_body" % (MOD, name),
                     "body": "%s:block/indlog/%s_body" % (MOD, name),
                     "top": "%s:block/indlog/%s_top" % (MOD, name),
                     "port": "%s:block/indlog/%s_port" % (MOD, name)},
        "elements": [body, out, inlet]})
    model = "%s:block/indlog/%s" % (MOD, name)
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": {
        "facing=north": {"model": model}, "facing=east": {"model": model, "y": 90},
        "facing=south": {"model": model, "y": 180}, "facing=west": {"model": model, "y": 270}}})
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": model})
    loot(name)


def recipe(base, out, sheet):
    return {"type": "minecraft:crafting_shaped", "category": "misc",
            "pattern": ["STS", "SXS", " S "],
            "key": {"S": item(lg(sheet)), "T": item(lg("thermal_mechanism")), "X": item(lg(base))},
            "result": {"count": 1, "id": lg(out)}}


BASES = ("line_feeder", "container_packager", "pumping_station")
RECIPES = {}
for b in BASES:
    RECIPES["compressed_" + b] = recipe(b, "compressed_" + b, "steel_sheet_block")
    RECIPES["supercompressed_" + b] = recipe("compressed_" + b, "supercompressed_" + b, "blazesteel_sheet_block")


def advancement():
    items = list(RECIPES)
    write_json(DATA / "advancement/kinetic/logistics_twins.json", {
        "display": {
            "icon": {"id": lg("supercompressed_line_feeder")},
            "title": {"translate": "advancements.%s.kinetic.logistics_twins.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.logistics_twins.description" % MOD},
            "frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/factory_floor"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    for name, spec in PACKAGERS.items():
        gen_packager(name, spec)
    for name, colours in PUMPS.items():
        gen_pump(name, colours)
    for name, r in RECIPES.items():
        write_json(DATA / "recipe/crafting/indlog" / ("%s.json" % name), r)
    advancement()
    print("Wrote the Industrial Logistics chat 5 assets and data.")


if __name__ == "__main__":
    main()
