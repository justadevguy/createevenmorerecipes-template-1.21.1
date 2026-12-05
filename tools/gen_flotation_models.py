#!/usr/bin/env python3
"""Generates the Flotation Cell and Compressed Flotation Cell block models (standard library only).

Usage (from the repo root): python3 tools/gen_flotation_models.py

Writes models/block/{flotation_cell,compressed_flotation_cell}/block.json, the blockstates and the item models. The
cell is a vat: a base plate, four corner posts, a rim round an open top with a layer of froth under it, and glass
panes on the four sides (the fluid is drawn between them by the block entity renderer). The Compressed cell is a
child model that only swaps textures. Textures: tools/gen_refinery_textures.py.
"""

from gen_centrifuge_models import MOD, MODELS, ROOT, box, write

FULL = [0, 0, 16, 16]


def frame():
    base, casing, froth = "#base", "#casing", "#froth"
    elements = [
        box([0, 0, 0], [16, 2, 16], base, name="base"),
        box([0, 2, 0], [16, 3, 16], base, name="floor"),
    ]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        elements.append(box([x, 3, z], [x + 3, 14, z + 3], casing, name="post%d" % i))
    # Rim round the open top.
    elements += [
        box([3, 14, 0], [13, 16, 3], casing, name="rim_n"),
        box([3, 14, 13], [13, 16, 16], casing, name="rim_s"),
        box([0, 14, 3], [3, 16, 13], casing, name="rim_w"),
        box([13, 14, 3], [16, 16, 13], casing, name="rim_e"),
        box([0, 14, 0], [3, 16, 3], casing, name="rim_nw"),
        box([13, 14, 0], [16, 16, 3], casing, name="rim_ne"),
        box([0, 14, 13], [3, 16, 16], casing, name="rim_sw"),
        box([13, 14, 13], [16, 16, 16], casing, name="rim_se"),
    ]
    # The froth layer on top of the fluid (the fluid is drawn up to y = 12).
    elements.append(box([3, 12, 3], [13, 13, 13], froth, faces=("north", "east", "south", "west", "up"),
                        uv={"north": [3, 3, 13, 4], "east": [3, 3, 13, 4], "south": [3, 3, 13, 4],
                            "west": [3, 3, 13, 4], "up": [3, 3, 13, 13]}, name="froth"))
    # Glass panes, one thin pane per side.
    elements.append(box([3, 3, 1], [13, 14, 2], "#glass", faces=("north", "south"), uv=FULL, name="glass_n"))
    elements.append(box([3, 3, 14], [13, 14, 15], "#glass", faces=("north", "south"), uv=FULL, name="glass_s"))
    elements.append(box([1, 3, 3], [2, 14, 13], "#glass", faces=("east", "west"), uv=FULL, name="glass_w"))
    elements.append(box([14, 3, 3], [15, 14, 13], "#glass", faces=("east", "west"), uv=FULL, name="glass_e"))
    return elements


def main():
    d = MODELS / "flotation_cell"
    write(d / "block.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {
            "base": "create:block/brass_casing",
            "casing": "create:block/copper_casing",
            "froth": MOD + ":block/flotation_cell/froth",
            "glass": "minecraft:block/glass",
            "particle": "create:block/copper_casing",
        },
        "elements": frame(),
    })
    c = MODELS / "compressed_flotation_cell"
    tex = {"base": MOD + ":block/compressed_flotation_cell/base",
           "casing": MOD + ":block/compressed_flotation_cell/casing",
           "froth": MOD + ":block/compressed_flotation_cell/froth"}
    write(c / "block.json", {"parent": MOD + ":block/flotation_cell/block",
                             "textures": {**tex, "particle": tex["casing"]}})

    assets = ROOT / "src/main/resources/assets" / MOD
    for name in ("flotation_cell", "compressed_flotation_cell"):
        write(assets / "blockstates" / (name + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, name)}}})
        write(assets / "models/item" / (name + ".json"), {"parent": "%s:block/%s/block" % (MOD, name)})


if __name__ == "__main__":
    main()
