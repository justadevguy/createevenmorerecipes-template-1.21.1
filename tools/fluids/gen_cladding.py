#!/usr/bin/env python3
"""Fluid Expansion F11a: Insulated Pipe Cladding (aluminium-foil look), plain and banded, an axis block.

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_cladding.py

Owns: textures/block/fluids_decor/insulated_pipe_cladding{,_banded,_end}.png, models, blockstates (axis x / y / z),
item models, loot tables, recipe/crafting/fluids_decor/insulated_pipe_cladding{,_banded}.json, tags and lang names.
Purely decorative. A rerun leaves git status clean.
"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from fluids_decor_common import *  # noqa: E402,F401,F403

FOIL = [(0x7C, 0x82, 0x8A), (0xA8, 0xAE, 0xB6), (0xCF, 0xD4, 0xDA), (0xEE, 0xF1, 0xF4)]
BAND = [(0x2A, 0x30, 0x38), (0x3E, 0x46, 0x50)]


def side(banded):
    rng = random.Random(21)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = FOIL[(x // 2 + (1 if rng.random() < 0.25 else 0) + (y % 5 == 0)) % 4]
            if banded and y in (0, 1, 7, 8, 14, 15):
                c = BAND[1] if y in (0, 7, 14) else BAND[0]
            px[x, y] = c + (255,)
    return img


def end():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            c = FOIL[0] if d > 6.5 else FOIL[3] if d > 5.5 else FOIL[2] if d > 2.5 else FOIL[1]
            px[x, y] = c + (255,)
    return img


def main():
    save_tex(side(False), "block/fluids_decor/insulated_pipe_cladding.png")
    save_tex(side(True), "block/fluids_decor/insulated_pipe_cladding_banded.png")
    save_tex(end(), "block/fluids_decor/insulated_pipe_cladding_end.png")
    m = lambda n: "%s:block/fluids_decor/%s" % (MOD, n)
    for bid in ("insulated_pipe_cladding", "insulated_pipe_cladding_banded"):
        asset("models/block/fluids_decor/%s.json" % bid, {"parent": "minecraft:block/cube_column", "textures": {
            "end": m("insulated_pipe_cladding_end"), "side": m(bid)}})
        asset("blockstates/%s.json" % bid, {"variants": {
            "axis=y": {"model": m(bid)}, "axis=x": {"model": m(bid), "x": 90, "y": 90},
            "axis=z": {"model": m(bid), "x": 90}}})
        block_item(bid, m(bid))
        loot(bid)
    c = RECIPES / "crafting/fluids_decor"
    write_json(c / "insulated_pipe_cladding.json", shaped(["IPI", "IWI", "IPI"], {
        "I": {"tag": "c:plates/iron"}, "P": "minecraft:paper", "W": {"tag": "minecraft:wool"}},
        "%s:insulated_pipe_cladding" % MOD, 6))
    write_json(c / "insulated_pipe_cladding_banded.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [{"item": "%s:insulated_pipe_cladding" % MOD}, {"item": "minecraft:iron_nugget"}],
        "result": {"count": 1, "id": "%s:insulated_pipe_cladding_banded" % MOD}})
    write_json(c / "insulated_pipe_cladding_from_banded.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [{"item": "%s:insulated_pipe_cladding_banded" % MOD}],
        "result": {"count": 1, "id": "%s:insulated_pipe_cladding" % MOD}})
    tag_append(MC_TAGS / "block/mineable/pickaxe.json", ["%s:insulated_pipe_cladding" % MOD, "%s:insulated_pipe_cladding_banded" % MOD])
    lang_block({"block.%s.insulated_pipe_cladding" % MOD: "Insulated Pipe Cladding",
                "block.%s.insulated_pipe_cladding_banded" % MOD: "Banded Insulated Pipe Cladding"})


if __name__ == "__main__":
    main()
