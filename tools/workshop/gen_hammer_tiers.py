#!/usr/bin/env python3
"""Generates the Compressed, Parallel, Routed and Compressed Parallel Trip Hammers' blockstates, models and textures.

Usage (from the repo root): python3 tools/workshop/gen_hammer_tiers.py   (run gen_trip_hammer.py's models first)

Every model is a texture-swapping child of the Trip Hammer's (models/block/trip_hammer/{block,item,head}):
  compressed_trip_hammer/       dark steel recolours of Create's press textures and of the anvil head
                                (textures/block/compressed_trip_hammer/; needs Pillow).
  parallel_trip_hammer/         the Parallel Press's red textures (textures/block/parallel_kinetics/),
  routed_trip_hammer/           the Routed machines' magenta ones (routed_parallel_kinetics/),
  compressed_parallel_trip_hammer/  the Compressed Parallel crimson ones (compressed_parallel_kinetics/).
head.json is the dropping head partial (pole and collar in the tier's colours; the Parallel tiers keep the iron
anvil head, the Compressed hammer's is dark steel). Blockstates (4 facings, like the Trip Hammer's) and item models
are written too. Pass --models-only to skip the textures (no Pillow needed).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import ASSETS, MOD, MODELS, child_model, write_model

DARK_STEEL = [(0.0, (18, 20, 26)), (0.5, (64, 70, 82)), (1.0, (148, 156, 170))]

PARALLEL_TIERS = {
    "parallel_trip_hammer": "parallel_kinetics",
    "routed_trip_hammer": "routed_parallel_kinetics",
    "compressed_parallel_trip_hammer": "compressed_parallel_kinetics",
}


def tex(path):
    return "%s:block/%s" % (MOD, path)


def compressed_models():
    t = lambda name: tex("compressed_trip_hammer/" + name)
    write_model("block/compressed_trip_hammer/block", child_model(tex("trip_hammer/block"), {
        "4": t("side"), "particle": t("side"), "mechanical_press_top": t("top"), "mechanical_press_bottom": t("bottom"),
    }))
    write_model("block/compressed_trip_hammer/item", child_model(tex("trip_hammer/item"), {
        "8": t("side"), "particle": t("side"), "mechanical_press_top": t("top"), "mechanical_press_bottom": t("bottom"),
        "mechanical_press_pole": t("pole"), "mechanical_press_head": t("head"),
    }))
    write_model("block/compressed_trip_hammer/head", child_model(tex("trip_hammer/head"), {
        "pole": t("pole"), "collar": t("top"), "head": t("head"), "face": t("face"), "particle": t("head"),
    }))


def parallel_models():
    for block, folder in PARALLEL_TIERS.items():
        t = lambda name: tex(folder + "/" + name)
        frame = {
            "4": t("mechanical_press_side"), "particle": t("mechanical_press_side"),
            "gearbox_top": t("gearbox_top"), "gearbox": t("gearbox"),
            "mechanical_press_top": t("mechanical_press_top"), "mechanical_press_bottom": t("mechanical_press_bottom"),
        }
        write_model("block/%s/block" % block, child_model(tex("trip_hammer/block"), frame))
        item = dict(frame)
        item.pop("4")
        item.update({"0": t("axis"), "1": t("axis_top"), "8": t("mechanical_press_side"),
                     "mechanical_press_pole": t("mechanical_press_pole"), "mechanical_press_head": "minecraft:block/anvil"})
        write_model("block/%s/item" % block, child_model(tex("trip_hammer/item"), item))
        write_model("block/%s/head" % block, child_model(tex("trip_hammer/head"), {
            "pole": t("mechanical_press_pole"), "collar": t("mechanical_press_top"),
        }))


def blockstates_and_items():
    for block in ["compressed_trip_hammer"] + list(PARALLEL_TIERS):
        model = "%s:block/%s/block" % (MOD, block)
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            variants["facing=" + facing] = {"model": model, **({"y": y} if y else {})}
        out = ASSETS / "blockstates" / (block + ".json")
        out.write_text(json.dumps({"variants": variants}, indent=2) + "\n")
        out = MODELS / "item" / (block + ".json")
        out.write_text(json.dumps({"parent": "%s:block/%s/item" % (MOD, block)}, indent=2) + "\n")


def textures():
    from workshop_common import create_texture, minecraft_texture, recolour, save_texture
    for name in ("side", "top", "bottom", "pole"):
        save_texture("block/compressed_trip_hammer/" + name,
                     recolour(create_texture("block/mechanical_press_" + name), DARK_STEEL))
    save_texture("block/compressed_trip_hammer/head", recolour(minecraft_texture("block/anvil"), DARK_STEEL))
    save_texture("block/compressed_trip_hammer/face", recolour(minecraft_texture("block/iron_block"), DARK_STEEL))


if __name__ == "__main__":
    compressed_models()
    parallel_models()
    blockstates_and_items()
    if "--models-only" not in sys.argv:
        textures()
    print("Trip Hammer tier assets written.")
