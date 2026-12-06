#!/usr/bin/env python3
"""Generates the Gear Hobber's models, block textures and the four Hob item textures (stdlib + Pillow).

Usage (from the repo root): python3 tools/fabrication/gen_gear_hobber.py

models/block/gear_hobber/:
  block.json   the static frame: a footing ring around the shaft hole, four corner posts, a work table, a control back wall
               with a gauge panel, a Coolant reservoir on the front, and an open top ring so the cutter shows.
  hob.json     the partial that spins with the shaft: a Create shaft from below through the table, and the hob, a core with
               four 9x9 flutes stacked at turning angles so it reads as a helical cutter. Drawn by SpinningPartRenderer.
  item.json    frame and cutter together (the block item model; models/item/gear_hobber.json parents it).
textures/block/gear_hobber/: casing, panel, tank, hob (all opaque, so no render type is needed), recoloured from this mod's
  steel sheet block texture in a steel-grey palette.
textures/item/{iron,bronze,steel,blazesteel}_hob.png: one cutter drawn here (a vertical hob with a thread winding round it
  and axle stubs), recoloured per metal with the palettes of the metal's other items.
Blockstates, item models, loot tables, lang and tags of the block and items are written by hand elsewhere.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import MOD, TEXTURES, box, recolour, save_texture, write_model  # noqa: E402

TEX = {
    "casing": "%s:block/gear_hobber/casing" % MOD,
    "panel": "%s:block/gear_hobber/panel" % MOD,
    "tank": "%s:block/gear_hobber/tank" % MOD,
    "hob": "%s:block/gear_hobber/hob" % MOD,
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}
SIDES = ("north", "east", "south", "west")


def model(elements, keys):
    return {"parent": "minecraft:block/block",
            "textures": {k: TEX[k] for k in keys} | {"particle": TEX["casing"]},
            "elements": elements}


def frame():
    e = []
    # Footing: a ring around the 4x4 hole the shaft passes through (the hole-facing sides are left out).
    e += [
        box([0, 0, 0], [16, 3, 6], "#casing", faces=SIDES[:1] + SIDES[1:2] + SIDES[3:] + ("up", "down"), name="footing_n"),
        box([0, 0, 10], [16, 3, 16], "#casing", faces=("east", "south", "west", "up", "down"), name="footing_s"),
        box([0, 0, 6], [6, 3, 10], "#casing", faces=("north", "south", "west", "up", "down"), name="footing_w"),
        box([10, 0, 6], [16, 3, 10], "#casing", faces=("north", "south", "east", "up", "down"), name="footing_e"),
    ]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        e.append(box([x, 3, z], [x + 3, 13, z + 3], "#casing", name="post%d" % i))
    e += [
        box([3, 3, 3], [13, 5, 13], "#casing", faces=("north", "east", "south", "west", "up"), name="table"),
        box([3, 3, 0], [13, 13, 2], "#panel", name="back_wall"),
        box([3, 3, 14], [13, 9, 16], "#tank", name="reservoir"),
        box([0, 13, 0], [16, 16, 3], "#casing", name="ring_n"),
        box([0, 13, 13], [16, 16, 16], "#casing", name="ring_s"),
        box([0, 13, 3], [3, 16, 13], "#casing", name="ring_w"),
        box([13, 13, 3], [16, 16, 13], "#casing", name="ring_e"),
    ]
    return e


def cutter():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    e = [box([6, 0, 6], [10, 14, 10], {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"},
             uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
         box([5, 5, 5], [11, 13, 11], "#hob", name="core")]
    # Four flutes, each turned a little more than the one below: a helical hob.
    for i, (y, angle) in enumerate([(5.5, 0), (7.5, 22.5), (9.5, 45), (11.5, -22.5)]):
        flute = box([3.5, y, 3.5], [12.5, y + 1.5, 12.5], "#hob", name="flute%d" % i)
        if angle:
            flute["rotation"] = {"origin": [8, y, 8], "axis": "y", "angle": angle}
        e.append(flute)
    return e


# ---- Block textures ---------------------------------------------------------------------------------------------------

STEEL = [(0.0, (30, 34, 42)), (0.5, (98, 106, 120)), (1.0, (192, 201, 213))]
DARK_STEEL = [(0.0, (14, 17, 22)), (0.5, (48, 54, 64)), (1.0, (104, 114, 128))]
BRIGHT_STEEL = [(0.0, (56, 62, 74)), (0.5, (150, 160, 174)), (1.0, (236, 240, 246))]
COOLANT = (92, 224, 240)


def noise(x, y, salt=0):
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def block_textures():
    from PIL import Image
    sheet = Image.open(TEXTURES / "block/steel_sheet_block.png").convert("RGBA")
    save_texture("block/gear_hobber/casing", recolour(sheet, STEEL))
    save_texture("block/gear_hobber/hob", recolour(sheet, BRIGHT_STEEL))

    # Control wall: dark steel, a cyan gauge window and two rows of rivets.
    panel = recolour(sheet, DARK_STEEL)
    px = panel.load()
    for y in range(2, 6):
        for x in range(3, 13):
            px[x, y] = (8, 16, 20, 255) if (x + y) % 6 else COOLANT + (255,)
    for x in range(3, 13):
        px[x, 1] = BRIGHT_STEEL[1][1] + (255,)
        px[x, 6] = BRIGHT_STEEL[0][1] + (255,)
    for y in (9, 13):
        for x in (3, 7, 11):
            px[x, y] = (200, 208, 220, 255)
            px[x + 1, y] = (60, 66, 78, 255)
    save_texture("block/gear_hobber/panel", panel)

    # Reservoir: steel frame round a window that shows the Coolant (a light band across the top of the liquid).
    tank = recolour(sheet, STEEL)
    px = tank.load()
    for y in range(2, 14):
        for x in range(2, 14):
            t = (y - 2) / 11
            base = tuple(round(c * (0.55 + 0.45 * (1 - t))) for c in COOLANT)
            px[x, y] = base + (255,)
    for x in range(2, 14):
        px[x, 2] = (200, 246, 252, 255)
    save_texture("block/gear_hobber/tank", tank)


# ---- Hob item textures ------------------------------------------------------------------------------------------------

IRON = [(0.0, (46, 46, 50)), (0.45, (128, 128, 134)), (1.0, (236, 236, 236))]
BRONZE = [(0.0, (70, 38, 12)), (0.35, (117, 65, 18)), (0.65, (164, 89, 22)), (1.0, (222, 170, 112))]
BLAZESTEEL = [(0.0, (24, 10, 10)), (0.4, (120, 40, 18)), (0.75, (214, 98, 28)), (1.0, (255, 200, 96))]
HOB_ITEMS = {"iron": IRON, "bronze": BRONZE, "steel": STEEL, "blazesteel": BLAZESTEEL}


def hob_item_grey():
    """The one design, in greys (luminance carries the shading): a cylinder 8 wide with a thread winding round it."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    profile = [0.35, 0.62, 0.86, 1.0, 0.92, 0.7, 0.5, 0.3]  # left to right: lit from the left
    for y in range(3, 13):
        for x in range(4, 12):
            shade = profile[x - 4]
            if (x * 2 + y * 3) % 7 < 2:  # the thread
                shade *= 0.45
            g = round(40 + 200 * shade)
            px[x, y] = (g, g, g, 255)
    for x in range(4, 12):  # end faces
        px[x, 2] = (150, 150, 150, 255)
        px[x, 13] = (28, 28, 28, 255)
    for y in range(3, 13):  # outline
        px[3, y] = (14, 14, 14, 255)
        px[12, y] = (14, 14, 14, 255)
    for x in range(3, 13):
        px[x, 1] = (14, 14, 14, 255)
        px[x, 14] = (14, 14, 14, 255)
    for y in (0, 15):  # axle stubs
        for x in (7, 8):
            px[x, y] = (178, 178, 178, 255) if x == 7 else (90, 90, 90, 255)
    for y in (1, 14):
        for x in (7, 8):
            px[x, y] = (160, 160, 160, 255) if x == 7 else (70, 70, 70, 255)
    return img


def item_textures():
    grey = hob_item_grey()
    for metal, ramp in HOB_ITEMS.items():
        save_texture("item/%s_hob" % metal, recolour(grey, ramp))


def main():
    keys_frame = ("casing", "panel", "tank")
    keys_cutter = ("axis", "axis_top", "hob", "casing")
    write_model("block/gear_hobber/block", model(frame(), keys_frame))
    write_model("block/gear_hobber/hob", model(cutter(), keys_cutter))
    write_model("block/gear_hobber/item", model(frame() + cutter(), keys_frame + keys_cutter[:3]))
    block_textures()
    item_textures()
    print("Wrote the Gear Hobber models, block textures and the four Hob textures.")


if __name__ == "__main__":
    main()
