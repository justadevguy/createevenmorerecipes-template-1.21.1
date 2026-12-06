#!/usr/bin/env python3
"""Generates the Coil Winder tiers' models and block textures (stdlib + Pillow): Coil Winder, Compressed, Parallel, Routed.

Usage (from the repo root): python3 tools/hardware/gen_coil_winder.py

models/block/<id>/ for coil_winder and compressed_coil_winder:
  block.json  the static frame: a footing ring round the shaft hole, a casing body, four corner posts and a back wall
              with a feed eye.
  spool.json  the partial that spins with the shaft: a Create shaft from below and a wire spool (two flanges and a wire
              core). Drawn by SpinningPartRenderer.
  item.json   frame and spool together (the block item model; models/item/<id>.json parents it).
The Parallel and Routed Coil Winders (and their side lanes, which use the same models) are the same frame with the
  Parallel / Routed tiers' casing (a copy of parallel_kinetics / routed_parallel_kinetics andesite_casing).
textures/block/<id>/: casing (bronze sheet block recoloured; dark copper for the Compressed one), panel, wire (copper
  wire windings; opaque, so no render type is needed).
Blockstates, item models, loot tables, lang and tags are written by hand elsewhere.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import BRONZE, DARK_COPPER, MOD, TEXTURES, box, recolour, save_texture, write_model  # noqa: E402

SIDES = ("north", "east", "south", "west")
COPPER = [(0.0, (60, 26, 12)), (0.5, (176, 96, 56)), (1.0, (240, 160, 110))]
DARK_WIRE = [(0.0, (40, 26, 20)), (0.5, (120, 74, 50)), (1.0, (196, 130, 92))]
PANEL = [(0.0, (22, 18, 16)), (0.5, (62, 52, 46)), (1.0, (120, 104, 92))]


def keys(name):
    return {k: "%s:block/%s/%s" % (MOD, name, k) for k in ("casing", "panel", "wire")}


def frame():
    e = [
        box([0, 0, 0], [16, 3, 6], "#casing", faces=("north", "east", "west", "up", "down"), name="footing_n"),
        box([0, 0, 10], [16, 3, 16], "#casing", faces=("east", "south", "west", "up", "down"), name="footing_s"),
        box([0, 0, 6], [6, 3, 10], "#casing", faces=("north", "south", "west", "up", "down"), name="footing_w"),
        box([10, 0, 6], [16, 3, 10], "#casing", faces=("north", "south", "east", "up", "down"), name="footing_e"),
        box([2, 3, 2], [14, 7, 14], "#casing", faces=SIDES + ("up",), name="body"),
        box([3, 7, 13], [13, 14, 16], "#panel", name="back_wall"),
        box([7, 10, 12], [9, 12, 13], "#wire", name="feed_eye"),
    ]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        e.append(box([x, 3, z], [x + 3, 7, z + 3], "#casing", name="post%d" % i))
    return e


def spool():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [
        box([6, 0, 6], [10, 8, 10], {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        box([2, 7, 2], [14, 8, 14], "#casing", name="flange_low"),
        box([5, 8, 5], [11, 13, 11], "#wire", name="windings"),
        box([2, 13, 2], [14, 14, 14], "#casing", name="flange_high"),
    ]


def model(elements, extra):
    return {"parent": "minecraft:block/block", "textures": extra | {"particle": extra["casing"]}, "elements": elements}


def textures(name, casing_ramp, wire_ramp, casing_src=None):
    from PIL import Image
    from workshop_common import create_texture
    sheet = Image.open(TEXTURES / "block/bronze_sheet_block.png").convert("RGBA")
    if casing_src:
        save_texture("block/%s/casing" % name, Image.open(TEXTURES / casing_src).convert("RGBA"))
    else:
        save_texture("block/%s/casing" % name, recolour(sheet, casing_ramp))
    panel = recolour(sheet, PANEL)
    px = panel.load()
    for y in range(2, 7):  # a row of wire-end eyelets
        for x in range(3, 13):
            px[x, y] = (10, 8, 8, 255) if (x + y) % 3 else wire_ramp[1][1] + (255,)
    for x in range(2, 14):
        px[x, 9] = wire_ramp[2][1] + (255,)
        px[x, 13] = wire_ramp[0][1] + (255,)
    save_texture("block/%s/panel" % name, panel)
    wire = Image.new("RGBA", (16, 16))
    wp = wire.load()
    for y in range(16):
        for x in range(16):
            band = (y % 3)  # horizontal windings: lit, mid, shadow
            t = (0.9, 0.55, 0.15)[band]
            if (x // 4 + y // 3) % 5 == 0:
                t -= 0.08
            c = tuple(round(a + (b - a) * min(1, max(0, t)) * (1 if t > 0.5 else 1)) for a, b in zip(wire_ramp[0][1], wire_ramp[2][1]))
            wp[x, y] = c + (255,)
    save_texture("block/%s/wire" % name, wire)


def main():
    tiers = (
        ("coil_winder", BRONZE, COPPER, None),
        ("compressed_coil_winder", DARK_COPPER, DARK_WIRE, None),
        ("parallel_coil_winder", None, COPPER, "block/parallel_kinetics/andesite_casing.png"),
        ("routed_coil_winder", None, COPPER, "block/routed_parallel_kinetics/andesite_casing.png"),
    )
    for name, ramp, wire, casing_src in tiers:
        k = keys(name)
        axis = {"axis": "create:block/axis", "axis_top": "create:block/axis_top"}
        write_model("block/%s/block" % name, model(frame(), k))
        write_model("block/%s/spool" % name, model(spool(), k | axis))
        write_model("block/%s/item" % name, model(frame() + spool(), k | axis))
        textures(name, ramp, wire, casing_src)
    print("Wrote the Coil Winder models and textures.")


if __name__ == "__main__":
    main()
