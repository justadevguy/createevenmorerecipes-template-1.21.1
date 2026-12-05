#!/usr/bin/env python3
"""Generates the Industry stage 1 block models, blockstates and item models (standard library only).

Usage (from the repo root): python3 tools/gen_industry_stage1_models.py

  steel_crucible / compressed_steel_crucible   an open-top riveted vessel: foot plate, a floor, four walls and a rim
                                               lip, sooty inside faces. The Compressed one is a child that only swaps
                                               textures. The fluid pool is drawn by the block entity renderer.
  heat_exchanger                               a finned full block in three states (cold, Heated on lava, Superheated
                                               on Molten Blaze), picked by Create's `blaze` heat level property.
  flare_stack                                  a flange, a banded stack, a burner cage and (lit model) two crossed
                                               animated flame planes.

Textures: tools/gen_industry_textures.py (the stage 1 section).
"""

from gen_centrifuge_models import MOD, ROOT, MODELS, box, write

ASSETS = ROOT / "src/main/resources/assets" / MOD
FACES = ("north", "east", "south", "west", "up", "down")


def faces_with(default, **overrides):
    return {f: overrides.get(f, default) for f in FACES}


def crucible():
    base, body, inside = "#base", "#body", "#inside"
    e = [
        box([0, 0, 0], [16, 2, 16], base, name="foot"),
        # Floor of the cavity; the top face is the sooty inside.
        box([1, 2, 1], [15, 5, 15], faces_with(body, up=inside), name="floor"),
        # Walls: the face looking into the vessel is the inside texture.
        box([1, 5, 1], [15, 13, 3], faces_with(body, south=inside), name="wall_n"),
        box([1, 5, 13], [15, 13, 15], faces_with(body, north=inside), name="wall_s"),
        box([1, 5, 3], [3, 13, 13], faces_with(body, east=inside), name="wall_w"),
        box([13, 5, 3], [15, 13, 13], faces_with(body, west=inside), name="wall_e"),
        # Rim lip, slightly wider than the walls.
        box([0, 13, 0], [16, 15, 3], faces_with(base, south=inside), name="rim_n"),
        box([0, 13, 13], [16, 15, 16], faces_with(base, north=inside), name="rim_s"),
        box([0, 13, 3], [3, 15, 13], faces_with(base, east=inside), name="rim_w"),
        box([13, 13, 3], [16, 15, 13], faces_with(base, west=inside), name="rim_e"),
        # A pouring spout on the north side and lifting lugs on the east and west.
        box([6, 10, -1], [10, 13, 1], base, name="spout"),
        box([15, 7, 6], [16, 11, 10], base, name="lug_e"),
        box([0, 7, 6], [1, 11, 10], base, name="lug_w"),
    ]
    return e


def stack_elements(lit):
    base, pipe, tip = "#base", "#pipe", "#tip"
    e = [
        box([2, 0, 2], [14, 2, 14], base, name="flange"),
        box([5, 2, 5], [11, 11, 11], pipe, name="stack"),
        box([4, 4, 4], [12, 5, 12], base, name="band_low"),
        box([4, 8, 4], [12, 9, 12], base, name="band_high"),
        box([3, 11, 3], [13, 12, 13], faces_with(base, up=tip), name="burner_plate"),
    ]
    # The cage round the flame: four corner bars.
    for i, (x, z) in enumerate([(3, 3), (12, 3), (3, 12), (12, 12)]):
        e.append(box([x, 12, z], [x + 1, 16, z + 1], base, name="bar%d" % i))
    if lit:
        flame = {"texture": "#flame", "uv": [0, 0, 16, 16]}
        e.append({"name": "flame_ns", "from": [3, 12, 8], "to": [13, 16, 8], "faces": {"north": flame, "south": flame}})
        e.append({"name": "flame_ew", "from": [8, 12, 3], "to": [8, 16, 13], "faces": {"east": flame, "west": flame}})
    return e


def main():
    # ---- Steel Crucible ----
    tex = {n: MOD + ":block/steel_crucible/" + n for n in ("base", "body", "inside")}
    write(MODELS / "steel_crucible/block.json", {
        "parent": "minecraft:block/block",
        "textures": {**tex, "particle": tex["body"]},
        "elements": crucible(),
    })
    ctex = {n: MOD + ":block/compressed_steel_crucible/" + n for n in ("base", "body", "inside")}
    write(MODELS / "compressed_steel_crucible/block.json", {
        "parent": MOD + ":block/steel_crucible/block",
        "textures": {**ctex, "particle": ctex["body"]},
    })
    for name in ("steel_crucible", "compressed_steel_crucible"):
        write(ASSETS / "blockstates" / (name + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, name)}}})
        write(ASSETS / "models/item" / (name + ".json"), {"parent": "%s:block/%s/block" % (MOD, name)})

    # ---- Heat Exchanger ----
    models = {"": "heat_exchanger", "_heated": "heat_exchanger_heated", "_superheated": "heat_exchanger_superheated"}
    for suffix, model in models.items():
        t = MOD + ":block/heat_exchanger_%s" + suffix
        write(MODELS / (model + ".json"), {
            "parent": "minecraft:block/cube",
            "textures": {
                "particle": t % "side",
                "down": MOD + ":block/steel_sheet_block",
                "up": t % "top",
                "north": t % "side", "south": t % "side", "east": t % "side", "west": t % "side",
            },
        })
    state = {"none": "", "smouldering": "", "fading": "_heated", "kindled": "_heated", "seething": "_superheated"}
    write(ASSETS / "blockstates/heat_exchanger.json", {"variants": {
        "blaze=" + level: {"model": "%s:block/%s" % (MOD, models[suffix])} for level, suffix in state.items()}})
    write(ASSETS / "models/item/heat_exchanger.json", {"parent": MOD + ":block/heat_exchanger"})

    # ---- Flare Stack ----
    ftex = {n: MOD + ":block/flare_stack/" + n for n in ("base", "pipe", "tip")}
    write(MODELS / "flare_stack/block.json", {
        "parent": "minecraft:block/block",
        "textures": {**ftex, "particle": ftex["pipe"]},
        "elements": stack_elements(False),
    })
    write(MODELS / "flare_stack/lit.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {**ftex, "flame": MOD + ":block/flare_stack/flame", "particle": ftex["pipe"]},
        "elements": stack_elements(True),
    })
    write(ASSETS / "blockstates/flare_stack.json", {"variants": {
        "lit=false": {"model": MOD + ":block/flare_stack/block"},
        "lit=true": {"model": MOD + ":block/flare_stack/lit"},
    }})
    write(ASSETS / "models/item/flare_stack.json", {"parent": MOD + ":block/flare_stack/block"})


if __name__ == "__main__":
    main()
