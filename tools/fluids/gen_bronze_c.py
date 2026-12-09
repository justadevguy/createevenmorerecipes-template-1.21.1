#!/usr/bin/env python3
"""Generates the Fluid Expansion F3c assets: Hose Reel + Hose, Bottling Machine, Lye Leacher, Condensing Coil.

Usage (from the repo root): python3 tools/fluids/gen_bronze_c.py

Writes (deterministic; a rerun leaves git status clean):
- textures/block/fluids/{hose_reel_hose,condensing_coil}.png and textures/item/hose.png
- models/block/<id>/..., blockstates/<id>.json, models/item/<id>.json and loot_table/blocks/<id>.json for
  hose_reel (six `facing` variants), bottling_machine (static body + a `carousel` partial for the spinning part),
  lye_leacher and condensing_coil.
The shared lists (`mineable/pickaxe`, `create:non_movable`) and lang are edited by hand, not here.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model  # noqa: E402

DATA = ROOT / "src/main/resources/data" / MOD

CASING = "%s:block/infrastructure/bronze_casing" % MOD
SHEET = "%s:block/bronze_sheet_block" % MOD
HOSE_TEX = "%s:block/fluids/hose_reel_hose" % MOD
COIL_TEX = "%s:block/fluids/condensing_coil" % MOD
COPPER = "minecraft:block/copper_block"
AXIS = "create:block/axis"
AXIS_TOP = "create:block/axis_top"


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


# ---- Textures ------------------------------------------------------------------------------------------------------

def hose_texture():
    """Black ribbed rubber hose, 16x16."""
    from PIL import Image
    rng = random.Random(11)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            base = 28 if y % 4 in (0, 1) else 18
            base += rng.randint(-3, 3) + (6 if y % 4 == 1 else 0)
            px[x, y] = (base, base, base + 2, 255)
    return img


def coil_texture():
    """Copper tube windings: bright ridge, mid body, dark groove."""
    from PIL import Image
    rng = random.Random(5)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    ramp = [(92, 48, 28), (150, 82, 48), (196, 112, 66), (226, 150, 100)]
    for y in range(16):
        for x in range(16):
            band = y % 4
            shade = {0: 0, 1: 2, 2: 3, 3: 1}[band]
            r, g, b = ramp[shade]
            j = rng.randint(-5, 5)
            px[x, y] = (max(0, min(255, r + j)), max(0, min(255, g + j)), max(0, min(255, b + j)), 255)
    return img


def hose_item_texture():
    """A coil of black hose with a bronze fitting on a free end."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    dark, mid, lite = (22, 22, 24), (40, 40, 44), (66, 66, 72)
    # Two concentric rings (the coil), lit from the top left.
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.0, y - 8.0
            d = (dx * dx + dy * dy) ** 0.5
            if 3.0 <= d <= 7.0:
                shade = lite if (dx + dy) < -3 and d > 5 else mid
                if 4.6 <= d <= 5.4:
                    shade = dark
                px[x, y] = shade + (255,)
    # Outline.
    for y in range(16):
        for x in range(16):
            if px[x, y][3] == 0:
                for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                    if 0 <= nx < 16 and 0 <= ny < 16 and px[nx, ny][3] > 0 and px[nx, ny] != dark + (255,):
                        px[x, y] = (10, 10, 12, 255)
                        break
    # Bronze fitting hanging out at the bottom right.
    bronze = [(120, 70, 22), (176, 104, 36), (224, 170, 100)]
    for (x, y), c in {(11, 11): 1, (12, 11): 2, (12, 12): 1, (13, 12): 2, (13, 13): 1, (14, 13): 0, (12, 13): 0, (13, 14): 0,
                      (14, 12): 0}.items():
        px[x, y] = bronze[c] + (255,)
    return img


# ---- Models --------------------------------------------------------------------------------------------------------

def octagon(y0, y1, inset, tex, name, axis_dir="z"):
    """An octagonal prism along z (north-south): crossing boxes and a middle one; x/y span the 16x16 face."""
    i, j = inset, inset + 2
    return [
        box([i, j, y0], [16 - i, 16 - j, y1], tex, name=name + "_x"),
        box([j, i, y0], [16 - j, 16 - i, y1], tex, name=name + "_y"),
        box([i + 1, i + 1, y0], [15 - i, 15 - i, y1], tex, name=name + "_mid"),
    ]


def reel_model():
    """North-facing: the plate is on the north (z 0) side where the handler is; the drum extends south."""
    e = [box([1, 1, 0], [15, 15, 2], "#plate", name="plate")]
    e += octagon(2, 3, 2, "#plate", "flange_back")
    e += octagon(3, 9, 3, "#hose", "drum")
    e += octagon(9, 10, 2, "#plate", "flange_front")
    e.append(box([6, 6, 10], [10, 10, 12], "#plate", name="hub"))
    e.append(box([7, 7, 12], [9, 9, 13], "#hose", name="nipple"))
    return {"parent": "minecraft:block/block",
            "textures": {"plate": SHEET, "hose": HOSE_TEX, "particle": SHEET},
            "elements": e}


def bottler_static():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for ix, x in enumerate((0, 13)):
        for iz, z in enumerate((0, 13)):
            e.append(box([x, 4, z], [x + 3, 12, z + 3], "#casing", name="post_%d_%d" % (ix, iz)))
    e.append(box([0, 12, 0], [16, 16, 16], "#band", name="tank_housing"))
    e.append(box([2, 12, 2], [14, 13, 14], "#casing", name="tank_floor"))
    for i, (x, z) in enumerate(((4, 4), (10.5, 4), (4, 10.5), (10.5, 10.5))):
        e.append(box([x, 9.5, z], [x + 1.5, 12, z + 1.5], "#band", name="nozzle_%d" % i))
    e.append(box([3, 4, 3], [13, 5, 13], "#band", name="stage"))
    return e


def bottler_carousel():
    e = [box([6, 4, 6], [10, 9, 10], {"north": "#axis", "east": "#axis", "south": "#axis", "west": "#axis", "up": "#axis_top",
                                     "down": "#axis_top"}, name="shaft")]
    e.append(box([2, 5, 2], [14, 6.5, 14], "#band", name="disc"))
    for i, (x, z) in enumerate(((3, 3), (11, 3), (3, 11), (11, 11))):
        e.append(box([x, 6.5, z], [x + 2, 8, z + 2], "#casing", name="cup_%d" % i))
    return e


def bottler_textures():
    return {"casing": CASING, "band": SHEET, "axis": AXIS, "axis_top": AXIS_TOP, "particle": CASING}


def leacher_model():
    e = []
    # Hopper bowl: four walls and a floor with a dark pool in it.
    e.append(box([0, 10, 0], [16, 16, 2], "#metal", name="wall_n"))
    e.append(box([0, 10, 14], [16, 16, 16], "#metal", name="wall_s"))
    e.append(box([0, 10, 2], [2, 16, 14], "#metal", name="wall_w"))
    e.append(box([14, 10, 2], [16, 16, 14], "#metal", name="wall_e"))
    e.append(box([2, 10, 2], [14, 11, 14], "#casing", name="floor"))
    e.append(box([0, 15, 0], [16, 16, 16], "#casing", faces=("up",), name="rim"))
    e.append(box([4, 6, 4], [12, 10, 12], "#metal", name="funnel"))
    e.append(box([6, 3, 6], [10, 6, 10], "#casing", name="neck"))
    e.append(box([7, 0, 7], [9, 3, 9], "#casing", name="spout"))
    return {"parent": "minecraft:block/block",
            "textures": {"metal": SHEET, "casing": CASING, "particle": SHEET},
            "elements": e}


def coil_model():
    e = [box([1, 0, 1], [15, 1, 15], "#plate", name="plate")]
    e.append(box([6.5, 1, 6.5], [9.5, 14, 9.5], "#coil", name="core"))
    for i, y in enumerate((1, 4, 7, 10)):
        e.append(box([3, y, 4], [13, y + 2, 12], "#coil", name="ring_%d_x" % i))
        e.append(box([4, y, 3], [12, y + 2, 13], "#coil", name="ring_%d_z" % i))
    e.append(box([9, 11, 7], [16, 13, 9], "#coil", name="outlet"))
    return {"parent": "minecraft:block/block",
            "textures": {"plate": COPPER, "coil": COIL_TEX, "particle": COPPER},
            "elements": e}


FACING_ROT = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}


def main():
    save_texture("block/fluids/hose_reel_hose", hose_texture())
    save_texture("block/fluids/condensing_coil", coil_texture())
    save_texture("item/hose", hose_item_texture())
    write_json(ASSETS / "models/item/hose.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/hose" % MOD}})

    # Hose Reel
    write_model("block/hose_reel/block", reel_model())
    write_json(ASSETS / "blockstates/hose_reel.json", {"variants": {
        "facing=" + f: {"model": "%s:block/hose_reel/block" % MOD, **rot} for f, rot in FACING_ROT.items()}})
    write_json(ASSETS / "models/item/hose_reel.json", {"parent": "%s:block/hose_reel/block" % MOD})

    # Bottling Machine
    write_model("block/bottling_machine/block", {"parent": "minecraft:block/block", "textures": bottler_textures(),
                                                 "elements": bottler_static()})
    write_model("block/bottling_machine/carousel", {"parent": "minecraft:block/block", "textures": bottler_textures(),
                                                    "elements": bottler_carousel()})
    write_model("block/bottling_machine/item", {"parent": "minecraft:block/block", "textures": bottler_textures(),
                                                "elements": bottler_static() + bottler_carousel()})
    write_json(ASSETS / "blockstates/bottling_machine.json",
               {"variants": {"": {"model": "%s:block/bottling_machine/block" % MOD}}})
    write_json(ASSETS / "models/item/bottling_machine.json", {"parent": "%s:block/bottling_machine/item" % MOD})

    # Lye Leacher
    write_model("block/lye_leacher/block", leacher_model())
    write_json(ASSETS / "blockstates/lye_leacher.json", {"variants": {"": {"model": "%s:block/lye_leacher/block" % MOD}}})
    write_json(ASSETS / "models/item/lye_leacher.json", {"parent": "%s:block/lye_leacher/block" % MOD})

    # Condensing Coil
    write_model("block/condensing_coil/block", coil_model())
    write_json(ASSETS / "blockstates/condensing_coil.json",
               {"variants": {"": {"model": "%s:block/condensing_coil/block" % MOD}}})
    write_json(ASSETS / "models/item/condensing_coil.json", {"parent": "%s:block/condensing_coil/block" % MOD})

    for block_id in ("hose_reel", "bottling_machine", "lye_leacher", "condensing_coil"):
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))
    print("Wrote the Hose Reel, Hose, Bottling Machine, Lye Leacher and Condensing Coil assets.")


if __name__ == "__main__":
    main()
