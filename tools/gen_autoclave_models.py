#!/usr/bin/env python3
"""Generates the Autoclave and Compressed Autoclave block models (standard library only).

Usage (from the repo root): python3 tools/gen_autoclave_models.py

Writes models/block/{autoclave,compressed_autoclave}/{block,item}.json, the blockstates and the item models. The vessel is a
bolted flange, an octagonal riveted body (three overlapping boxes), a lid with a ring round the shaft hole (Create's
half shaft is drawn there by the block entity renderer), a round porthole on the east and west sides and a pressure
gauge on the north and south sides. The Compressed Autoclave is a child model that only swaps textures. Textures:
tools/gen_refinery_textures.py.
"""

from gen_centrifuge_models import MOD, MODELS, ROOT, box, write

SIDES = ("north", "east", "south", "west")


def plate(frm, to, face, front_uv):
    """A thin plate whose outer `face` shows a texture (uv `front_uv`) and whose other faces are flange metal."""
    tex = {f: "#base" for f in ("north", "east", "south", "west", "up", "down")}
    tex[face] = "#porthole" if face in ("east", "west") else "#gauge"
    return box(frm, to, tex, uv={face: front_uv}, name=face + "_plate")


def vessel():
    base, casing = "#base", "#casing"
    elements = [
        box([0, 0, 0], [16, 2, 16], base, name="flange"),
        # Octagonal body: three boxes, each a different pair of cut corners.
        box([1, 2, 3], [15, 13, 13], casing, name="body_ew"),
        box([3, 2, 1], [13, 13, 15], casing, name="body_ns"),
        box([2, 2, 2], [14, 13, 14], casing, name="body_core"),
        # Lid and the ring round the shaft hole (a 6x6 hole, the shaft is 4x4).
        box([3, 13, 3], [13, 15, 13], casing, name="lid"),
        box([4, 15, 4], [12, 16, 5], base, name="ring_n"),
        box([4, 15, 11], [12, 16, 12], base, name="ring_s"),
        box([4, 15, 5], [5, 16, 11], base, name="ring_w"),
        box([11, 15, 5], [12, 16, 11], base, name="ring_e"),
        # Portholes on the sides, gauges on the front and back.
        plate([15, 4, 4], [16, 12, 12], "east", [4, 4, 12, 12]),
        plate([0, 4, 4], [1, 12, 12], "west", [4, 4, 12, 12]),
        plate([4, 4, 0], [12, 12, 1], "north", [4, 4, 12, 12]),
        plate([4, 4, 15], [12, 12, 16], "south", [4, 4, 12, 12]),
    ]
    return elements


def json_textures(path):
    import json
    with open(path, encoding="utf-8") as f:
        return json.load(f)["textures"]


def shaft():
    """The half shaft the block entity draws on top (only in the item model, which has no renderer)."""
    return box([6, 8, 6], [10, 16, 10], {"north": "#axis", "east": "#axis", "south": "#axis", "west": "#axis",
                                         "up": "#axis_top", "down": "#axis_top"},
               uv={"north": [6, 0, 10, 8], "east": [6, 0, 10, 8], "south": [6, 0, 10, 8], "west": [6, 0, 10, 8],
                   "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="shaft")


def main():
    a = MODELS / "autoclave"
    write(a / "block.json", {
        "parent": "minecraft:block/block",
        "textures": {
            "base": MOD + ":block/autoclave/base",
            "casing": MOD + ":block/autoclave/casing",
            "porthole": MOD + ":block/autoclave/porthole",
            "gauge": MOD + ":block/autoclave/gauge",
            "particle": MOD + ":block/autoclave/casing",
        },
        "elements": vessel(),
    })
    textures = json_textures(a / "block.json")
    write(a / "item.json", {"parent": "minecraft:block/block",
                            "textures": {**textures, "axis": "create:block/axis", "axis_top": "create:block/axis_top"},
                            "elements": vessel() + [shaft()]})
    c = MODELS / "compressed_autoclave"
    tex = {n: MOD + ":block/compressed_autoclave/" + n for n in ("base", "casing", "porthole", "gauge")}
    write(c / "block.json", {"parent": MOD + ":block/autoclave/block", "textures": {**tex, "particle": tex["casing"]}})

    write(c / "item.json", {"parent": MOD + ":block/autoclave/item",
                            "textures": {**tex, "particle": tex["casing"]}})

    assets = ROOT / "src/main/resources/assets" / MOD
    for name in ("autoclave", "compressed_autoclave"):
        write(assets / "blockstates" / (name + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, name)}}})
        write(assets / "models/item" / (name + ".json"), {"parent": "%s:block/%s/item" % (MOD, name)})


if __name__ == "__main__":
    main()
