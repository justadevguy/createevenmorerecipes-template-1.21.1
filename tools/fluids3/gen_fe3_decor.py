#!/usr/bin/env python3
"""Fluid Expansion III chat 4, decor: PTFE Sheet Block, PTFE Tiles (+ slab, stairs) and the Valve Wheel (a lever), plus the lang of
the generic fluid-machine Display Source. Never hand-edit what it writes; rerun it (a rerun leaves git status clean). Needs Pillow
and the Minecraft client jar (the stairs blockstate is copied from vanilla, like gen_varnished_wood.py).

Usage (from the repo root): python3 tools/fluids3/gen_fe3_decor.py

Writes: textures/block/fluids3/decor/*.png, models/block/fluids3/decor/, blockstates, item models, loot tables,
recipe/crafting/fluids3/decor/, mineable/pickaxe, slabs, stairs tags and a block of lang keys. The Java side is fluids3/decor/Fe3Decor.
"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids"))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from fluids_decor_common import *  # noqa: E402,F401,F403
from workshop_common import box  # noqa: E402

PTFE = [(0xC4, 0xC8, 0xCC), (0xD8, 0xDC, 0xE0), (0xEA, 0xEC, 0xEF), (0xF8, 0xF8, 0xFA)]
BRASS = [(0x6A, 0x3E, 0x14), (0xA8, 0x62, 0x24), (0xD8, 0x8C, 0x3C), (0xF4, 0xC0, 0x78)]
D = "block/fluids3/decor/"


def t(name):
    return "%s:%s%s" % (MOD, D, name)


def sheet_block():
    rng = random.Random(31)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = PTFE[2 if rng.random() > 0.15 else 1] + (255,)
    for i in range(16):  # a soft bevel
        px[i, 0] = px[0, i] = PTFE[3] + (255,)
        px[i, 15] = px[15, i] = PTFE[0] + (255,)
    return img


def tiles():
    rng = random.Random(32)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = PTFE[2 if rng.random() > 0.2 else 3]
            if x % 8 == 0 or y % 8 == 0:
                c = PTFE[0]
            elif x % 8 == 1 or y % 8 == 1:
                c = PTFE[3]
            px[x, y] = c + (255,)
    return img


def wheel_tex():
    rng = random.Random(33)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = BRASS[1 + (1 if rng.random() > 0.5 else 0)] + (255,)
    for i in range(16):
        px[i, 0] = BRASS[3] + (255,)
        px[i, 15] = BRASS[0] + (255,)
    return img


def wheel_model(on):
    angle = 45 if on else 0

    def bar(frm, to):
        e = box(frm, to, "#metal")
        if on:
            e["rotation"] = {"origin": [8, 5.5, 8], "axis": "y", "angle": angle}
        return e

    return {"textures": {"metal": t("valve_wheel"), "particle": t("valve_wheel")},
            "elements": [box((5, 0, 5), (11, 1, 11), "#metal"), box((7, 1, 7), (9, 5, 9), "#metal"),
                         bar((4, 5, 7), (12, 6, 9)), bar((7, 5, 4), (9, 6, 12)), box((6, 6, 6), (10, 7, 10), "#metal")]}


def wheel_state():
    on = lambda p: "%s:block/fluids3/decor/valve_wheel%s" % (MOD, "_on" if p else "")
    floor = {"east": 90, "north": 0, "south": 180, "west": 270}
    wall = {"east": (90, 90), "north": (90, 0), "south": (90, 180), "west": (90, 270)}
    ceil = {"east": (180, 270), "north": (180, 180), "south": (180, 0), "west": (180, 90)}
    variants = {}
    for powered in (False, True):
        for facing in ("north", "east", "south", "west"):
            for face, (x, y) in (("floor", (0, floor[facing])), ("wall", wall[facing]), ("ceiling", ceil[facing])):
                v = {"model": on(powered)}
                if x:
                    v["x"] = x
                if y:
                    v["y"] = y
                variants["face=%s,facing=%s,powered=%s" % (face, facing, str(powered).lower())] = v
    return {"variants": variants}


def main():
    save_tex(sheet_block(), D + "ptfe_sheet_block.png")
    save_tex(tiles(), D + "ptfe_tiles.png")
    save_tex(wheel_tex(), D + "valve_wheel.png")
    mdl = lambda n: "%s:block/fluids3/decor/%s" % (MOD, n)
    for name in ("ptfe_sheet_block", "ptfe_tiles"):
        asset("models/block/fluids3/decor/%s.json" % name, {"parent": "minecraft:block/cube_all", "textures": {"all": t(name)}})
        asset("blockstates/%s.json" % name, {"variants": {"": {"model": mdl(name)}}})
        block_item(name, mdl(name))
        loot(name)
    sides = {"bottom": t("ptfe_tiles"), "top": t("ptfe_tiles"), "side": t("ptfe_tiles")}
    asset("models/block/fluids3/decor/ptfe_tile_slab.json", {"parent": "minecraft:block/slab", "textures": sides})
    asset("models/block/fluids3/decor/ptfe_tile_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": sides})
    asset("blockstates/ptfe_tile_slab.json", {"variants": {"type=bottom": {"model": mdl("ptfe_tile_slab")},
        "type=double": {"model": mdl("ptfe_tiles")}, "type=top": {"model": mdl("ptfe_tile_slab_top")}}})
    block_item("ptfe_tile_slab", mdl("ptfe_tile_slab"))
    loot("ptfe_tile_slab", "slab")
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        asset("models/block/fluids3/decor/ptfe_tile_stairs%s.json" % suffix, {"parent": "minecraft:block/" + parent, "textures": sides})
    asset("blockstates/ptfe_tile_stairs.json", vanilla_state(CLIENT_JAR, "stone_stairs", [
        ("minecraft:block/stone_stairs", mdl("ptfe_tile_stairs")), ("minecraft:block/inner_stone_stairs", mdl("ptfe_tile_stairs_inner")),
        ("minecraft:block/outer_stone_stairs", mdl("ptfe_tile_stairs_outer"))]))
    block_item("ptfe_tile_stairs", mdl("ptfe_tile_stairs"))
    loot("ptfe_tile_stairs")
    asset("models/block/fluids3/decor/valve_wheel.json", wheel_model(False))
    asset("models/block/fluids3/decor/valve_wheel_on.json", wheel_model(True))
    asset("blockstates/valve_wheel.json", wheel_state())
    asset("models/item/valve_wheel.json", {"parent": "minecraft:item/generated", "textures": {"layer0": t("valve_wheel_item")}})
    save_tex(wheel_item(), D + "valve_wheel_item.png")
    loot("valve_wheel")

    sheet, lang_i = "%s:ptfe_sheet" % MOD, lambda n: "%s:%s" % (MOD, n)
    c = RECIPES / "crafting/fluids3/decor"
    write_json(c / "ptfe_sheet_block.json", shaped(["PP", "PP"], {"P": sheet}, lang_i("ptfe_sheet_block"), 1))
    write_json(c / "ptfe_tiles.json", shaped(["BB", "BB"], {"B": lang_i("ptfe_sheet_block")}, lang_i("ptfe_tiles"), 4))
    write_json(c / "ptfe_tile_slab.json", shaped(["TTT"], {"T": lang_i("ptfe_tiles")}, lang_i("ptfe_tile_slab"), 6))
    write_json(c / "ptfe_tile_stairs.json", shaped(["T  ", "TT ", "TTT"], {"T": lang_i("ptfe_tiles")}, lang_i("ptfe_tile_stairs"), 4))
    write_json(c / "valve_wheel.json", shaped([" P ", "BLB"], {"P": sheet, "B": "create:brass_sheet", "L": "minecraft:lever"},
                                              lang_i("valve_wheel"), 1, "redstone"))
    ids = [lang_i(n) for n in ("ptfe_sheet_block", "ptfe_tiles", "ptfe_tile_slab", "ptfe_tile_stairs", "valve_wheel")]
    tag_append(MC_TAGS / "block/mineable/pickaxe.json", ids)
    json_sorted(MC_TAGS / "block/mineable/pickaxe.json")
    tag_append(MC_TAGS / "block/slabs.json", [ids[2]])
    tag_append(MC_TAGS / "item/slabs.json", [ids[2]])
    tag_append(MC_TAGS / "block/stairs.json", [ids[3]])
    tag_append(MC_TAGS / "item/stairs.json", [ids[3]])
    K = "createevenmorerecipes."
    lang_block({
        "block.%s.ptfe_sheet_block" % MOD: "PTFE Sheet Block",
        "block.%s.ptfe_tiles" % MOD: "PTFE Tiles",
        "block.%s.ptfe_tile_slab" % MOD: "PTFE Tile Slab",
        "block.%s.ptfe_tile_stairs" % MOD: "PTFE Tile Stairs",
        "block.%s.valve_wheel" % MOD: "Valve Wheel",
        "block.%s.valve_wheel.tooltip.summary" % MOD: "A pipe valve's _hand wheel_: it works like a _Lever_ (right-click to turn it, one signal to the block it is fixed to).",
        "block.%s.valve_wheel.tooltip.condition1" % MOD: "Fixed next to a Fluid Valve's redstone input or a Smart Pump",
        "block.%s.valve_wheel.tooltip.behaviour1" % MOD: "Turn it to open or shut the line by hand: a redstone signal while turned.",
        K + "info.fluids3.valve_wheel": "A hand wheel for pipework: turn it (right-click) and it gives a redstone signal like a Lever. Fix it on the side of a controller that opens a Fluid Valve or stops a pump.",
        K + "info.fluids3.ptfe_decor": "White PTFE (Teflon) decor: PTFE Sheet Blocks from four PTFE Sheets, four Tiles from four Sheet Blocks, then slabs and stairs.",
        K + "display_source.fluid_machine": "Fluid machine tanks",
        K + "display_source.fluid_machine.empty": "Tank %1$s: empty",
        K + "display_source.fluid_machine.tank": "Tank %1$s: %2$s %3$s / %4$s mB",
    })


def wheel_item():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if 3.2 <= d <= 6.2 or abs(x - 7) <= 0 or abs(y - 7) <= 0 or (x in (7, 8) and 2 <= y <= 13) or (y in (7, 8) and 2 <= x <= 13):
                px[x, y] = BRASS[2 if d > 4.5 else 1] + (255,)
            if d < 1.6:
                px[x, y] = BRASS[3] + (255,)
    return img


def json_sorted(path):
    obj = json.loads(path.read_text())
    obj["values"] = sorted(obj["values"])
    write_json(path, obj)


if __name__ == "__main__":
    main()
    print("ok")
