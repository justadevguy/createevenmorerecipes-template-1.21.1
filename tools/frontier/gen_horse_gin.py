#!/usr/bin/env python3
"""Generates the Horse Gin (FR5) assets.

Usage (from the repo root): python3 tools/frontier/gen_horse_gin.py

Models (models/block/horse_gin/): block.json is the static frame drawn by the game (an andesite base plate and a
spruce post), arm.json the partial that spins with the shaft (Create's shaft through the post, a spruce collar and a
cross of sweep beams: the long one reaches 1.4 blocks to each side, the model limit being -16 to 32), item.json both
together with display transforms that shrink the 3 block wide arm for the inventory. All textures are Create's and
vanilla's own, so no PNGs are written. Also writes the blockstate, the item model and the loot table.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, write_model

BLOCK = "horse_gin"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEXTURES = {
    "casing": "create:block/andesite_casing",
    "log": "minecraft:block/stripped_spruce_log",
    "log_top": "minecraft:block/stripped_spruce_log_top",
    "planks": "minecraft:block/spruce_planks",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "particle": "create:block/andesite_casing",
}
FACES = ("north", "east", "south", "west", "up", "down")


def frame():
    sides = ("north", "east", "south", "west", "up")  # no underside: the shaft shows through the bottom
    return [
        box([1, 0, 1], [15, 3, 15], "#casing", faces=sides, name="base"),
        box([4, 3, 4], [12, 10, 12], {"north": "#log", "east": "#log", "south": "#log", "west": "#log",
                                       "up": "#log_top", "down": "#log_top"}, name="post"),
    ]


def beam_x(x0, x1, y0, y1, z0, z1, name):
    """A beam along X, split in pieces of at most 16 so every piece keeps a whole texture."""
    out, x, i = [], x0, 0
    while x < x1:
        end = min(x1, x + 16)
        w = end - x
        uv = {"north": [0, 6, w, 8], "south": [0, 6, w, 8], "up": [0, 7, w, 9], "down": [0, 7, w, 9],
              "east": [7, 6, 9, 8], "west": [7, 6, 9, 8]}
        out.append(box([x, y0, z0], [end, y1, z1], "#planks", uv=uv, name="%s_%d" % (name, i)))
        x, i = end, i + 1
    return out


def beam_z(z0, z1, y0, y1, x0, x1, name):
    out, z, i = [], z0, 0
    while z < z1:
        end = min(z1, z + 16)
        w = end - z
        uv = {"east": [0, 6, w, 8], "west": [0, 6, w, 8], "up": [0, 7, w, 9], "down": [0, 7, w, 9],
              "north": [7, 6, 9, 8], "south": [7, 6, 9, 8]}
        out.append(box([x0, y0, z], [x1, y1, end], "#planks", uv=uv, name="%s_%d" % (name, i)))
        z, i = end, i + 1
    return out


def arm():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    e = [
        # Shaft through base and post, out of the top.
        box([6, 0, 6], [10, 16, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        # Collar on top of the post.
        box([4, 10, 4], [12, 13, 12], {"north": "#log", "east": "#log", "south": "#log", "west": "#log",
                                        "up": "#log_top", "down": "#log_top"}, name="collar"),
    ]
    # The long sweep beam (x) and a shorter cross beam (z), with a hanging yoke at each long end.
    e += beam_x(-15, 31, 10.5, 12.5, 7, 9, "beam_x")
    e += beam_z(-7, 23, 10, 12, 7, 9, "beam_z")
    e += [
        box([-15, 8.5, 6.5], [-13, 12.5, 9.5], "#planks", uv=[0, 6, 3, 10], name="yoke_w"),
        box([29, 8.5, 6.5], [31, 12.5, 9.5], "#planks", uv=[0, 6, 3, 10], name="yoke_e"),
    ]
    return e


def model(elements, keys, display=None):
    out = {"parent": "minecraft:block/block", "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]}}
    if display:
        out["display"] = display
    out["elements"] = elements
    return out


def display(gui, hand, ground, fixed):
    def t(scale, rot=(0, 0, 0), trans=(0, 0, 0)):
        return {"rotation": list(rot), "translation": list(trans), "scale": [scale] * 3}
    return {
        "gui": t(gui, (30, 225, 0)),
        "thirdperson_righthand": t(hand, (75, 45, 0), (0, 2.5, 0)),
        "thirdperson_lefthand": t(hand, (75, 45, 0), (0, 2.5, 0)),
        "firstperson_righthand": t(hand * 1.4, (0, 45, 0)),
        "firstperson_lefthand": t(hand * 1.4, (0, 225, 0)),
        "ground": t(ground, (0, 0, 0), (0, 3, 0)),
        "fixed": t(fixed, (0, 180, 0)),
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    frame_keys = ("casing", "log", "log_top")
    arm_keys = ("axis", "axis_top", "planks", "log", "log_top")
    write_model("block/%s/block" % BLOCK, model(frame(), frame_keys))
    write_model("block/%s/arm" % BLOCK, model(arm(), arm_keys))
    write_model("block/%s/item" % BLOCK, model(frame() + arm(), frame_keys + ("axis", "axis_top", "planks"),
                                                display(0.4, 0.22, 0.22, 0.3)))
    write_json(ASSETS / "blockstates" / (BLOCK + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, BLOCK)}}})
    write_json(ASSETS / "models/item" / (BLOCK + ".json"), {"parent": "%s:block/%s/item" % (MOD, BLOCK)})
    write_json(DATA / "loot_table/blocks" / (BLOCK + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, BLOCK)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, BLOCK),
    })
    print("Wrote the Horse Gin models, blockstate, item model and loot table.")


if __name__ == "__main__":
    main()
