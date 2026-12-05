#!/usr/bin/env python3
"""Generates the Cryo Chiller's models (stdlib only; textures come from gen_industry_textures.py).

Usage (from the repo root): python3 tools/gen_cryo_chiller_models.py

models/block/cryo_chiller/: block.json is the static frame (steel plinth, frosted vessel with an open top, corner
posts, a top ring), impeller.json the partial that spins with the shaft (a Create shaft with two crossed blades low in
the vessel), item.json both together.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "workshop"))
from workshop_common import MOD, box, write_model

TEXTURES = {
    "casing": "%s:block/cryo_chiller/casing" % MOD,
    "vessel": "%s:block/cryo_chiller/vessel" % MOD,
    "blade": "%s:block/cryo_chiller/blade" % MOD,
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    e += [
        box([1, 4, 1], [15, 11, 2], "#vessel", name="vessel_n"),
        box([1, 4, 14], [15, 11, 15], "#vessel", name="vessel_s"),
        box([1, 4, 2], [2, 11, 14], "#vessel", name="vessel_w"),
        box([14, 4, 2], [15, 11, 14], "#vessel", name="vessel_e"),
    ]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    e += [
        box([0, 14, 0], [16, 16, 2], "#casing", name="ring_n"),
        box([0, 14, 14], [16, 16, 16], "#casing", name="ring_s"),
        box([0, 14, 2], [2, 16, 14], "#casing", name="ring_w"),
        box([14, 14, 2], [16, 16, 14], "#casing", name="ring_e"),
        box([2, 14, 6], [14, 15.5, 10], "#casing", name="beam"),
    ]
    return e


def impeller():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [
        box([6, 4, 6], [10, 16, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        box([2, 6, 7], [14, 7.5, 9], "#blade", name="blade_x"),
        box([7, 6, 2], [9, 7.5, 7], "#blade", name="blade_z_n"),
        box([7, 6, 9], [9, 7.5, 14], "#blade", name="blade_z_s"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["casing"]},
        "elements": elements,
    }


def main():
    frame_keys = ("casing", "vessel")
    imp_keys = ("axis", "axis_top", "blade")
    write_model("block/cryo_chiller/block", model(frame(), frame_keys))
    write_model("block/cryo_chiller/impeller", model(impeller(), imp_keys))
    write_model("block/cryo_chiller/item", model(frame() + impeller(), frame_keys + imp_keys))
    print("Wrote the Cryo Chiller models.")


if __name__ == "__main__":
    main()
