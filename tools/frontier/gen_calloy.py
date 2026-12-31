#!/usr/bin/env python3
"""Frontier FR22: textures, models, blockstates, item models and loot tables of Calloy materials and casing.

Usage (from the repo root, needs Pillow; Create's jar and the client jar in the Gradle cache):

    python3 tools/frontier/gen_calloy.py

Warm gunmetal ramp: #383430 -> #5E5852 -> #8C837A -> #BDB3A8 -> #E6DDD2.
A rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE))
from workshop_common import (ASSETS, TEXTURES, create_texture, luminance, minecraft_texture, ramp_colour,  # noqa: E402
                             recolour, save_texture, write_model)
from gen_materials import evenly, gear  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

# Warm gunmetal ramp (between Galvanized steel-blue and Brass gold)
CALLOY = evenly("#383430", "#5E5852", "#8C837A", "#BDB3A8", "#E6DDD2")


def tex(name):
    return "%s:block/%s" % (MOD, name)


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def recolour_stretched(img, ramp=CALLOY):
    img = img.convert("RGBA")
    src = img.load()
    lums = [luminance(src[x, y]) for y in range(img.height) for x in range(img.width) if src[x, y][3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            t = (luminance(p) - lo) / span
            px[x, y] = ramp_colour(ramp, t) + (p[3],)
    return out


def textures():
    save_texture("item/calloy_ingot", recolour_stretched(Image.open(TEXTURES / "item/cast_iron_ingot.png")))
    save_texture("item/calloy_nugget", recolour_stretched(Image.open(TEXTURES / "item/cast_iron_nugget.png")))
    save_texture("item/calloy_sheet", recolour_stretched(Image.open(TEXTURES / "item/cast_iron_sheet.png")))
    save_texture("item/calloy_rod", recolour_stretched(Image.open(TEXTURES / "item/steel_rod.png")))
    save_texture("item/calloy_gear", recolour_stretched(Image.open(TEXTURES / "item/steel_gear.png")))

    mech = recolour(create_texture("item/precision_mechanism"), CALLOY)
    gear(mech.load(), 6, 7)
    save_texture("item/calloy_mechanism", mech)
    save_texture("item/incomplete_calloy_mechanism", recolour(create_texture("item/incomplete_precision_mechanism"), CALLOY))

    save_texture("block/calloy_block", recolour_stretched(minecraft_texture("block/iron_block")))
    save_texture("block/calloy_sheet_block", recolour_stretched(Image.open(TEXTURES / "block/iron_sheet_block.png")))

    for name in ("casing", "casing_connected", "casing_end", "casing_opening",
                 "encased_cogwheel_side", "encased_cogwheel_side_connected"):
        save_texture("block/calloy_" + name, recolour_stretched(Image.open(TEXTURES / ("block/steel_%s.png" % name))))


def item_model(name, obj):
    write_json(ASSETS / "models/item" / (name + ".json"), obj)


def item_block_parent(name, model=None):
    item_model(name, {"parent": "%s:block/%s" % (MOD, model or name)})


def bs(name, obj):
    write_json(ASSETS / "blockstates" / (name + ".json"), obj)


def loot(block_id, drop=None):
    entry = {"type": "minecraft:item", "name": drop or "%s:%s" % (MOD, block_id)}
    pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}
    return {"type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)}


def models_and_loot():
    for item_id in ("calloy_ingot", "calloy_nugget", "calloy_sheet", "calloy_rod", "calloy_gear",
                    "calloy_mechanism", "incomplete_calloy_mechanism"):
        item_model(item_id, {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (MOD, item_id)}})

    for block_id in ("calloy_block", "calloy_sheet_block", "calloy_casing"):
        write_model("block/" + block_id, {"parent": "minecraft:block/cube_all", "textures": {"all": tex(block_id)}})
        bs(block_id, {"variants": {"": {"model": tex(block_id)}}})
        item_block_parent(block_id)
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))

    cast = lambda n: "%s:block/calloy_%s" % (MOD, n)  # noqa: E731
    shaft_tex = {"casing": cast("casing"), "opening": cast("casing_opening")}
    write_model("block/calloy_encased_shaft", {"parent": "create:block/encased_shaft/block", "textures": shaft_tex})
    item_model("calloy_encased_shaft", {"parent": "create:block/encased_shaft/item", "textures": shaft_tex})
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}
    bs("calloy_encased_shaft", {"variants": {
        "axis=%s" % a: {"model": tex("calloy_encased_shaft"), "uvlock": True, **r} for a, r in rot.items()}})
    write_json(DATA / "loot_table/blocks/calloy_encased_shaft.json", loot("calloy_encased_shaft", "create:shaft"))

    for kind, big in (("cogwheel", False), ("large_cogwheel", True)):
        base = "encased_large_cogwheel" if big else "encased_cogwheel"
        side = cast("encased_cogwheel_side_connected" if big else "encased_cogwheel_side")
        textures_map = {"1": cast("casing_end"), "4": cast("casing_opening"), "casing": cast("casing"),
                        "particle": cast("casing"), "side": side}
        suffixes = {(False, False): "", (False, True): "_top", (True, False): "_bottom", (True, True): "_top_bottom"}
        parents = {"": "block", "_top": "block_top", "_bottom": "block_bottom", "_top_bottom": "block_top_bottom"}
        for suffix, parent in parents.items():
            write_model("block/calloy_encased_%s%s" % (kind, suffix),
                        {"parent": "create:block/%s/%s" % (base, parent), "textures": textures_map})
        item_model("calloy_encased_" + kind, {"parent": "create:block/%s/item" % base, "textures": {
            "1": cast("casing_end"), "casing": cast("casing"), "particle": cast("casing"), "side": side}})
        variants = {}
        for axis, r in {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}.items():
            for (bottom, top), suffix in suffixes.items():
                variants["axis=%s,bottom_shaft=%s,top_shaft=%s" % (axis, str(bottom).lower(), str(top).lower())] = {
                    "model": tex("calloy_encased_%s%s" % (kind, suffix)), **r}
        bs("calloy_encased_" + kind, {"variants": variants})
        write_json(DATA / "loot_table/blocks" / ("calloy_encased_" + kind + ".json"),
                   loot("calloy_encased_" + kind, "create:" + kind))


def main():
    textures()
    models_and_loot()
    print("wrote calloy material assets")


if __name__ == "__main__":
    main()
