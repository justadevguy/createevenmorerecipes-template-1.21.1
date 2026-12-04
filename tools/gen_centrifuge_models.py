#!/usr/bin/env python3
"""Generates the Centrifuge and Compressed Centrifuge block models (standard library only).

Usage (from the repo root): python3 tools/gen_centrifuge_models.py

Writes models/block/{centrifuge,compressed_centrifuge}/{block,drum,item}.json. The frame (block.json) is drawn by the
game; the spinning drum (drum.json) is a partial model drawn by the renderer/visual; the item model (item.json) is
both together. The Compressed ones are children that only swap textures. Textures: tools/gen_refinery_textures.py.
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODELS = ROOT / "src/main/resources/assets/createevenmorerecipes/models/block"
MOD = "createevenmorerecipes"


def box(frm, to, tex, faces=("north", "east", "south", "west", "up", "down"), uv=None, name=None):
    """A cuboid whose faces use the texture, with block-aligned UVs (or the same explicit `uv` on every face)."""
    x1, y1, z1 = frm
    x2, y2, z2 = to
    auto = {
        "north": [x1, 16 - y2, x2, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
        "east": [z1, 16 - y2, z2, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
        "up": [x1, z1, x2, z2], "down": [x1, z1, x2, z2],
    }
    out = {"from": list(frm), "to": list(to), "faces": {}}
    if name:
        out = {"name": name, **out}
    for f in faces:
        t = tex[f] if isinstance(tex, dict) else tex
        out["faces"][f] = {"uv": (uv or {}).get(f, auto[f]) if isinstance(uv, dict) else (uv or auto[f]), "texture": t}
    return out


def frame():
    base, casing = "#base", "#casing"
    elements = [
        # Base: a ring around a shaft hole under a plate.
        box([0, 0, 0], [16, 2, 5], base, name="base_n"),
        box([0, 0, 11], [16, 2, 16], base, name="base_s"),
        box([0, 0, 5], [5, 2, 11], base, name="base_w"),
        box([11, 0, 5], [16, 2, 11], base, name="base_e"),
        box([0, 2, 0], [16, 3, 16], base, name="plate"),
        # Lid and corner posts.
        box([0, 14, 0], [16, 16, 16], casing, name="lid"),
    ]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        elements.append(box([x, 3, z], [x + 3, 14, z + 3], casing, name="post%d" % i))
    # Glass panels, one thin pane per side.
    full = [0, 0, 16, 16]
    elements.append(box([3, 3, 1], [13, 14, 2], "#glass", faces=("north", "south"), uv=full, name="glass_n"))
    elements.append(box([3, 3, 14], [13, 14, 15], "#glass", faces=("north", "south"), uv=full, name="glass_s"))
    elements.append(box([1, 3, 3], [2, 14, 13], "#glass", faces=("east", "west"), uv=full, name="glass_w"))
    elements.append(box([14, 3, 3], [15, 14, 13], "#glass", faces=("east", "west"), uv=full, name="glass_e"))
    return elements


def drum():
    """10x11x10 drum on a short shaft (the shaft stub runs through the hole in the base)."""
    sides = ("north", "east", "south", "west")
    return [
        box([3, 3, 3], [13, 14, 13], {"north": "#drum", "east": "#drum", "south": "#drum", "west": "#drum",
                                      "up": "#drum_top", "down": "#drum_top"},
            uv={"north": [0, 0, 10, 11], "east": [0, 0, 10, 11], "south": [0, 0, 10, 11], "west": [0, 0, 10, 11],
                "up": [3, 3, 13, 13], "down": [3, 3, 13, 13]}, name="drum"),
        box([6, 0, 6], [10, 3, 10], {"north": "#axis", "east": "#axis", "south": "#axis", "west": "#axis",
                                     "up": "#axis_top", "down": "#axis_top"},
            uv={"north": [0, 0, 4, 3], "east": [0, 0, 4, 3], "south": [0, 0, 4, 3], "west": [0, 0, 4, 3],
                "up": [0, 0, 4, 4], "down": [0, 0, 4, 4]}, name="shaft"),
    ]


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(obj, indent=2) + "\n")


def main():
    d = MODELS / "centrifuge"
    write(d / "block.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {
            "base": "create:block/andesite_casing",
            "casing": "create:block/brass_casing",
            "glass": "minecraft:block/glass",
            "particle": "create:block/brass_casing",
        },
        "elements": frame(),
    })
    drum_textures = {
        "drum": MOD + ":block/centrifuge/drum",
        "drum_top": MOD + ":block/centrifuge/drum_top",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "create:block/axis",
    }
    write(d / "drum.json", {"parent": "minecraft:block/block", "textures": drum_textures, "elements": drum()})
    write(d / "item.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {**drum_textures, "base": "create:block/andesite_casing", "casing": "create:block/brass_casing",
                     "glass": "minecraft:block/glass", "particle": "create:block/brass_casing"},
        "elements": frame() + drum(),
    })

    c = MODELS / "compressed_centrifuge"
    tex = {"base": MOD + ":block/compressed_centrifuge/base", "casing": MOD + ":block/compressed_centrifuge/casing"}
    write(c / "block.json", {"parent": MOD + ":block/centrifuge/block",
                             "textures": {**tex, "particle": tex["casing"]}})
    drum_c = {"drum": MOD + ":block/compressed_centrifuge/drum", "drum_top": MOD + ":block/compressed_centrifuge/drum_top"}
    write(c / "drum.json", {"parent": MOD + ":block/centrifuge/drum", "textures": drum_c})
    write(c / "item.json", {"parent": MOD + ":block/centrifuge/item",
                            "textures": {**tex, **drum_c, "particle": tex["casing"]}})

    # Blockstates and item models.
    states = ROOT / "src/main/resources/assets/createevenmorerecipes"
    for name in ("centrifuge", "compressed_centrifuge"):
        write(states / "blockstates" / (name + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, name)}}})
        write(states / "models/item" / (name + ".json"), {"parent": "%s:block/%s/item" % (MOD, name)})


if __name__ == "__main__":
    main()
