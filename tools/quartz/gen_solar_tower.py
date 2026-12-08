#!/usr/bin/env python3
"""Generates the Solar Tower (Quartz Q7b) assets: Heliostat and Solar Receiver textures, models, blockstates, loot.

Usage (from the repo root, needs Pillow): python3 tools/quartz/gen_solar_tower.py

Textures (textures/block/heliostat/, textures/block/solar_receiver/):
  heliostat/mirror.png      vanilla iron_block recoloured onto a silver-blue ramp, a glass-edge rim and diagonal sheen
  solar_receiver/top_<s>.png   vanilla daylight_detector_top recoloured per heat state (off, kindled, seething)
  solar_receiver/side_<s>.png  this mod's steel_casing with three vent slits that glow with the heat state
Models: block/heliostat/{block,mirror,item}.json (the mirror is the BER partial; item.json shows it flat),
block/solar_receiver/{off,kindled,seething}.json, item models, blockstates (blaze = Create's HEAT_LEVEL) and loot tables.
No random: a rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, box, luminance, minecraft_texture, ramp_colour, recolour, save_texture,
                             write_model)

from PIL import Image

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

MIRROR_RAMP = [(0.0, (92, 112, 132)), (0.5, (170, 196, 214)), (1.0, (246, 252, 255))]
TOP_RAMPS = {
    "off": [(0.0, (14, 18, 30)), (0.5, (30, 44, 70)), (1.0, (66, 92, 128))],
    "kindled": [(0.0, (90, 28, 10)), (0.5, (214, 96, 24)), (1.0, (255, 190, 80))],
    "seething": [(0.0, (190, 96, 20)), (0.5, (255, 200, 90)), (1.0, (255, 250, 220))],
}
SLIT = {"off": (20, 22, 28), "kindled": (255, 120, 30), "seething": (255, 232, 150)}
STATES = ("off", "kindled", "seething")


def mirror_texture():
    base = recolour(minecraft_texture("block/iron_block"), MIRROR_RAMP)
    glass = minecraft_texture("block/glass")
    img = base.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = img.getpixel((x, y))
            # Diagonal sheen bands.
            d = (x + y) % 16
            if d in (3, 4):
                r, g, b = (min(255, v + 36) for v in (r, g, b))
            elif d == 10:
                r, g, b = (min(255, v + 18) for v in (r, g, b))
            # The glass edge (its opaque border pixels) lights the rim.
            if glass.getpixel((x, y))[3] > 200 or x in (0, 15) or y in (0, 15):
                r, g, b = (min(255, int(v * 0.8 + 50)) for v in (r, g, b))
            img.putpixel((x, y), (r, g, b, 255))
    return img


def top_texture(state):
    return recolour(minecraft_texture("block/daylight_detector_top"), TOP_RAMPS[state]).convert("RGBA")


def side_texture(state):
    casing = Image.open(ASSETS / "textures/block/steel_casing.png").convert("RGBA")
    img = casing.copy()
    slit = SLIT[state]
    for row in (4, 8, 12):
        for x in range(3, 13):
            edge = x in (3, 12)
            c = tuple(int(v * 0.45) for v in slit) if edge and state != "off" else slit
            img.putpixel((x, row), c + (255,))
            # A dark lip under each slit.
            img.putpixel((x, row + 1), (24, 26, 32, 255))
    return img


def heliostat_static():
    return [
        box([3, 0, 3], [13, 2, 13], "#casing", name="base"),
        box([7, 2, 7], [9, 10, 9], "#frame", name="post"),
        box([6, 10, 6], [10, 11, 10], "#frame", name="joint"),
    ]


def mirror_elements():
    return [
        box([2, 11, 2], [14, 12, 14], "#frame", name="frame"),
        box([3, 12, 3], [13, 12.5, 13], "#mirror", name="mirror"),
    ]


HELIOSTAT_TEX = {
    "casing": "create:block/andesite_casing",
    "frame": "%s:block/steel_polished" % MOD,
    "mirror": "%s:block/heliostat/mirror" % MOD,
    "particle": "%s:block/steel_polished" % MOD,
}
HELIOSTAT_TEX["casing"] = "%s:block/steel_casing" % MOD


def receiver_model(state):
    tex = {
        "casing": "%s:block/steel_casing" % MOD,
        "steel": "%s:block/steel_polished" % MOD,
        "side": "%s:block/solar_receiver/side_%s" % (MOD, state),
        "top": "%s:block/solar_receiver/top_%s" % (MOD, state),
        "particle": "%s:block/steel_casing" % MOD,
    }
    elements = [
        box([0, 0, 0], [16, 6, 16], "#casing", name="base"),
        box([2, 6, 2], [14, 13, 14], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                      "up": "#steel", "down": "#steel"}, name="body"),
        box([0, 13, 0], [16, 16, 16], {"north": "#steel", "east": "#steel", "south": "#steel", "west": "#steel",
                                       "up": "#top", "down": "#steel"}, name="absorber"),
    ]
    return {"parent": "minecraft:block/block", "textures": tex, "elements": elements}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block):
    write_json(DATA / "loot_table/blocks" / (block + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block),
    })


def main():
    # Heliostat
    save_texture("block/heliostat/mirror", mirror_texture())
    write_model("block/heliostat/block", {"parent": "minecraft:block/block", "textures": HELIOSTAT_TEX,
                                          "elements": heliostat_static()})
    write_model("block/heliostat/mirror", {"textures": HELIOSTAT_TEX, "elements": mirror_elements()})
    write_model("block/heliostat/item", {"parent": "minecraft:block/block", "textures": HELIOSTAT_TEX,
                                         "elements": heliostat_static() + mirror_elements()})
    write_json(ASSETS / "models/item/heliostat.json", {"parent": "%s:block/heliostat/item" % MOD})
    write_json(ASSETS / "blockstates/heliostat.json", {"variants": {"": {"model": "%s:block/heliostat/block" % MOD}}})
    loot("heliostat")

    # Solar Receiver (blaze = Create's HEAT_LEVEL: none, smouldering, fading, kindled, seething)
    for state in STATES:
        save_texture("block/solar_receiver/top_%s" % state, top_texture(state))
        save_texture("block/solar_receiver/side_%s" % state, side_texture(state))
        write_model("block/solar_receiver/%s" % state, receiver_model(state))
    write_json(ASSETS / "models/item/solar_receiver.json", {"parent": "%s:block/solar_receiver/off" % MOD})
    which = {"none": "off", "smouldering": "off", "fading": "kindled", "kindled": "kindled", "seething": "seething"}
    write_json(ASSETS / "blockstates/solar_receiver.json", {"variants": {
        "blaze=%s" % k: {"model": "%s:block/solar_receiver/%s" % (MOD, v)} for k, v in which.items()}})
    loot("solar_receiver")
    print("Wrote the Heliostat and Solar Receiver textures, models, blockstates and loot tables.")


if __name__ == "__main__":
    main()
