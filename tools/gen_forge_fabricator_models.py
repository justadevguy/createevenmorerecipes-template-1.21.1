#!/usr/bin/env python3
"""Generates the Pressure Forge's and the Mechanism Fabricator's models (stdlib only; textures come from
gen_industry_textures.py, stage5_textures).

Usage (from the repo root): python3 tools/gen_forge_fabricator_models.py

models/block/pressure_forge/: block.json is the static frame (footing, anvil, four corner posts with a gap to see the
hammer strike, side lintels, a top plate), hammer.json the partial that strokes down while it runs (a head and two
piston rods that rise out of the top plate), item.json all of it plus the half shaft stub on top. The shaft itself is
Create's half shaft drawn by the renderer.
models/block/mechanism_fabricator/: block.json is the frame (plinth, posts, a ceiling ring, a control back wall),
arm.json the partial that spins with the shaft (a column, an arm and a tool head), item.json both together.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "workshop"))
from workshop_common import MOD, box, write_model

FORGE = {
    "casing": "%s:block/pressure_forge/casing" % MOD,
    "stripe": "%s:block/pressure_forge/stripe" % MOD,
    "anvil": "%s:block/pressure_forge/anvil" % MOD,
    "hammer": "%s:block/pressure_forge/hammer" % MOD,
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}
FAB = {
    "casing": "%s:block/mechanism_fabricator/casing" % MOD,
    "panel": "%s:block/mechanism_fabricator/panel" % MOD,
    "arm": "%s:block/mechanism_fabricator/arm" % MOD,
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}


def model(textures, elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: textures[k] for k in keys} | {"particle": textures["casing"]},
        "elements": elements,
    }


# ---- Pressure Forge -------------------------------------------------------------------------------------------------

def forge_frame():
    e = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        box([3, 3, 3], [13, 5, 13], "#anvil", name="anvil"),
    ]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        e.append(box([x, 3, z], [x + 3, 12, z + 3], "#casing", name="post%d" % i))
    e += [
        box([3, 9, 0], [13, 12, 2], "#stripe", name="lintel_n"),
        box([3, 9, 14], [13, 12, 16], "#stripe", name="lintel_s"),
        box([0, 9, 3], [2, 12, 13], "#stripe", name="lintel_w"),
        box([14, 9, 3], [16, 12, 13], "#stripe", name="lintel_e"),
        box([0, 12, 0], [16, 14, 16], "#casing", name="plate"),
    ]
    return e


def forge_hammer():
    return [
        box([4, 9, 4], [12, 12, 12], "#hammer", name="head"),
        box([7, 12, 4], [9, 17, 6], "#hammer", name="rod_n"),
        box([7, 12, 10], [9, 17, 12], "#hammer", name="rod_s"),
    ]


def forge_shaft():
    # The half shaft the renderer draws on top, for the item model: 4x4, from the plate to the top face.
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    return [box([6, 14, 6], [10, 16, 10],
                {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


# ---- Mechanism Fabricator ---------------------------------------------------------------------------------------------

def fab_frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    e += [
        box([2, 4, 0], [14, 14, 2], "#panel", name="back_wall"),
        box([0, 14, 0], [16, 16, 2], "#casing", name="ring_n"),
        box([0, 14, 14], [16, 16, 16], "#casing", name="ring_s"),
        box([0, 14, 2], [2, 16, 14], "#casing", name="ring_w"),
        box([14, 14, 2], [16, 16, 14], "#casing", name="ring_e"),
        box([2, 4, 14], [14, 5, 16], "#casing", name="sill"),
    ]
    return e


def fab_arm():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [
        box([6, 4, 6], [10, 14, 10],
            {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="column"),
        box([2, 10, 7], [14, 12, 9], "#arm", name="arm"),
        box([2, 6, 7], [4, 10, 9], "#arm", name="tool_a"),
        box([12, 8, 7], [14, 10, 9], "#arm", name="tool_b"),
        box([1.5, 5, 6.5], [4.5, 6, 9.5], "#arm", name="tip"),
    ]


def main():
    forge_keys = ("casing", "stripe", "anvil")
    write_model("block/pressure_forge/block", model(FORGE, forge_frame(), forge_keys))
    write_model("block/pressure_forge/hammer", model(FORGE, forge_hammer(), ("hammer", "casing")))
    write_model("block/pressure_forge/item", model(FORGE, forge_frame() + forge_hammer() + forge_shaft(),
                                                   forge_keys + ("hammer", "axis", "axis_top")))
    fab_keys = ("casing", "panel")
    write_model("block/mechanism_fabricator/block", model(FAB, fab_frame(), fab_keys))
    write_model("block/mechanism_fabricator/arm", model(FAB, fab_arm(), ("arm", "axis", "axis_top", "casing")))
    write_model("block/mechanism_fabricator/item", model(FAB, fab_frame() + fab_arm(),
                                                         fab_keys + ("arm", "axis", "axis_top")))
    print("Wrote the Pressure Forge and Mechanism Fabricator models.")


if __name__ == "__main__":
    main()
