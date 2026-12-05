#!/usr/bin/env python3
"""Generates the Salvager, Compressed Salvager and Enchantment Extractor models (stdlib only; textures come from
gen_industry_textures.py, `stage4_textures`).

Usage (from the repo root): python3 tools/gen_industry_stage4_models.py

models/block/salvager/: block.json is the static frame (steel plinth, riveted vessel open on top with a hazard-striped
rim and corner posts), blade.json the partial that spins with the shaft (a Create shaft with two crossed toothed saw
bars low in the vessel), item.json both together. compressed_salvager/ holds children that swap in the ember textures.

models/block/enchantment_extractor/: block.json is the frame (plinth, four legs, a lectern top with a runic plate),
runes.json the partial that spins (a post with crossed arms and four floating crystals), item.json both together.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "workshop"))
from workshop_common import MOD, box, child_model, write_model

AXIS = {"axis": "create:block/axis", "axis_top": "create:block/axis_top"}


def tex(path):
    return "%s:block/%s" % (MOD, path)


def shaft(top):
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return box([6, 4, 6], [10, top, 10],
               {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
               uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")


def model(elements, textures):
    return {"parent": "minecraft:block/block", "textures": textures | {"particle": textures["casing"]}, "elements": elements}


# ---- Salvager ---------------------------------------------------------------------------------------------------------

def salvager_frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    e += [
        box([1, 4, 1], [15, 12, 2], "#vessel", name="vessel_n"),
        box([1, 4, 14], [15, 12, 15], "#vessel", name="vessel_s"),
        box([1, 4, 2], [2, 12, 14], "#vessel", name="vessel_w"),
        box([14, 4, 2], [15, 12, 14], "#vessel", name="vessel_e"),
    ]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    e += [
        box([2, 12, 0], [14, 14, 2], "#stripe", name="rim_n"),
        box([2, 12, 14], [14, 14, 16], "#stripe", name="rim_s"),
        box([0, 12, 2], [2, 14, 14], "#stripe", name="rim_w"),
        box([14, 12, 2], [16, 14, 14], "#stripe", name="rim_e"),
    ]
    return e


def salvager_blade():
    e = [shaft(9)]
    e += [
        box([2.5, 8.5, 6.5], [13.5, 9.5, 9.5], "#blade", name="bar_x"),
        box([6.5, 8.5, 2.5], [9.5, 9.5, 6.5], "#blade", name="bar_z_n"),
        box([6.5, 8.5, 9.5], [9.5, 9.5, 13.5], "#blade", name="bar_z_s"),
    ]
    # Teeth on the tips of the bars.
    for i, (a, b) in enumerate([([2.5, 8, 7], [3.5, 10, 9]), ([12.5, 8, 7], [13.5, 10, 9]),
                                ([7, 8, 2.5], [9, 10, 3.5]), ([7, 8, 12.5], [9, 10, 13.5])]):
        e.append(box(a, b, "#blade", name="tooth%d" % i))
    return e


# ---- Enchantment Extractor ----------------------------------------------------------------------------------------------

def extractor_frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0.5, 0.5), (12.5, 0.5), (0.5, 12.5), (12.5, 12.5)]):
        e.append(box([x, 3, z], [x + 3, 9, z + 3], "#casing", name="leg%d" % i))
    e.append(box([5, 3, 5], [11, 9, 11], "#casing", name="pedestal"))
    faces = {f: "#casing" for f in ("north", "east", "south", "west", "down")} | {"up": "#plate"}
    e.append(box([1, 9, 1], [15, 12, 15], faces, uv={"up": [0, 0, 16, 16]}, name="top"))
    return e


def extractor_runes():
    e = [shaft(12)]
    e += [
        box([5, 12, 7.5], [11, 12.75, 8.5], "#casing", name="arm_x"),
        box([7.5, 12, 5], [8.5, 12.75, 11], "#casing", name="arm_z"),
        box([7, 12.75, 7], [9, 14, 9], "#runes", name="core"),
    ]
    for i, (a, b) in enumerate([([3.5, 12.5, 7], [5.5, 15, 9]), ([10.5, 12.5, 7], [12.5, 15, 9]),
                                ([7, 12.5, 3.5], [9, 15, 5.5]), ([7, 12.5, 10.5], [9, 15, 12.5])]):
        e.append(box(a, b, "#runes", name="crystal%d" % i))
    return e


def main():
    axis = AXIS
    sal = {"casing": tex("salvager/casing"), "vessel": tex("salvager/vessel"), "stripe": tex("salvager/stripe"),
           "blade": tex("salvager/blade")}
    write_model("block/salvager/block", model(salvager_frame(), sal))
    write_model("block/salvager/blade", model(salvager_blade(), axis | {"blade": sal["blade"], "casing": sal["casing"]}))
    write_model("block/salvager/item", model(salvager_frame() + salvager_blade(), axis | sal))
    comp = {k: tex("compressed_salvager/" + k) for k in ("casing", "vessel", "stripe", "blade")}
    for part in ("block", "blade", "item"):
        write_model("block/compressed_salvager/" + part,
                    child_model("%s:block/salvager/%s" % (MOD, part), comp | {"particle": comp["casing"]}))

    ext = {"casing": tex("enchantment_extractor/casing"), "plate": tex("enchantment_extractor/plate"),
           "runes": tex("enchantment_extractor/runes")}
    write_model("block/enchantment_extractor/block", model(extractor_frame(), ext))
    write_model("block/enchantment_extractor/runes", model(extractor_runes(), axis | {"casing": ext["casing"], "runes": ext["runes"]}))
    write_model("block/enchantment_extractor/item", model(extractor_frame() + extractor_runes(), axis | ext))
    print("Wrote the Salvager and Enchantment Extractor models.")


if __name__ == "__main__":
    main()
