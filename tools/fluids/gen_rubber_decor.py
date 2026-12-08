#!/usr/bin/env python3
"""Fluid Expansion F11a: Rubber Flooring (block + slab) and Checkered Rubber Mat (carpet).

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_rubber_decor.py

Owns: textures/block/fluids_decor/{rubber_flooring,checkered_rubber_mat}.png, their models, blockstates, item models,
loot tables, recipe/crafting/fluids_decor/{rubber_flooring,rubber_flooring_slab,checkered_rubber_mat}.json, tags
(mineable pickaxe / hoe, slabs, wool_carpets) and lang names. A rerun leaves git status clean.
"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from fluids_decor_common import *  # noqa: E402,F401,F403

RUBBER = "%s:rubber" % MOD
IDS = ["rubber_flooring", "rubber_flooring_slab", "checkered_rubber_mat"]
INK = [(0x12, 0x12, 0x14), (0x1C, 0x1C, 0x1F), (0x27, 0x27, 0x2B), (0x38, 0x38, 0x3D)]


def flooring():
    rng = random.Random(11)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            row = y % 4
            c = INK[3] if row == 0 else INK[2] if row == 1 else INK[1] if row == 2 else INK[0]
            if rng.random() < 0.08:
                c = INK[min(3, INK.index(c) + 1)]
            px[x, y] = c + (255,)
    return img


def mat():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(12)
    for y in range(16):
        for x in range(16):
            c = INK[2] if ((x // 4) + (y // 4)) % 2 == 0 else INK[0]
            if x % 4 == 0 or y % 4 == 0:
                c = INK[3] if c == INK[2] else INK[1]
            if rng.random() < 0.06:
                c = INK[1]
            px[x, y] = c + (255,)
    return img


def main():
    save_tex(flooring(), "block/fluids_decor/rubber_flooring.png")
    save_tex(mat(), "block/fluids_decor/checkered_rubber_mat.png")
    t = lambda n: "%s:block/fluids_decor/%s" % (MOD, n)
    m = lambda n: "%s:block/fluids_decor/%s" % (MOD, n)
    asset("models/block/fluids_decor/rubber_flooring.json", {"parent": "minecraft:block/cube_all", "textures": {"all": t("rubber_flooring")}})
    asset("blockstates/rubber_flooring.json", {"variants": {"": {"model": m("rubber_flooring")}}})
    block_item("rubber_flooring", m("rubber_flooring"))
    loot("rubber_flooring")
    sides = {"bottom": t("rubber_flooring"), "top": t("rubber_flooring"), "side": t("rubber_flooring")}
    asset("models/block/fluids_decor/rubber_flooring_slab.json", {"parent": "minecraft:block/slab", "textures": sides})
    asset("models/block/fluids_decor/rubber_flooring_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": sides})
    asset("blockstates/rubber_flooring_slab.json", {"variants": {
        "type=bottom": {"model": m("rubber_flooring_slab")}, "type=double": {"model": m("rubber_flooring")},
        "type=top": {"model": m("rubber_flooring_slab_top")}}})
    block_item("rubber_flooring_slab", m("rubber_flooring_slab"))
    loot("rubber_flooring_slab", "slab")
    asset("models/block/fluids_decor/checkered_rubber_mat.json", {"parent": "minecraft:block/carpet", "textures": {"wool": t("checkered_rubber_mat")}})
    asset("blockstates/checkered_rubber_mat.json", {"variants": {"": {"model": m("checkered_rubber_mat")}}})
    block_item("checkered_rubber_mat", m("checkered_rubber_mat"))
    loot("checkered_rubber_mat")

    c = RECIPES / "crafting/fluids_decor"
    write_json(c / "rubber_flooring.json", shaped(["RR", "RR"], {"R": RUBBER}, "%s:rubber_flooring" % MOD, 4))
    write_json(c / "rubber_flooring_slab.json", shaped(["FFF"], {"F": "%s:rubber_flooring" % MOD}, "%s:rubber_flooring_slab" % MOD, 6))
    write_json(c / "checkered_rubber_mat.json", shaped(["RR"], {"R": RUBBER}, "%s:checkered_rubber_mat" % MOD, 3))

    full = ["%s:%s" % (MOD, i) for i in IDS]
    tag_append(MC_TAGS / "block/mineable/pickaxe.json", full[:2])
    tag_append(MC_TAGS / "block/mineable/hoe.json", full[2:])
    tag_append(MC_TAGS / "block/slabs.json", full[1:2])
    tag_append(MC_TAGS / "item/slabs.json", full[1:2])
    lang_block({"block.%s.rubber_flooring" % MOD: "Rubber Flooring",
                "block.%s.rubber_flooring_slab" % MOD: "Rubber Flooring Slab",
                "block.%s.checkered_rubber_mat" % MOD: "Checkered Rubber Mat"})


if __name__ == "__main__":
    main()
