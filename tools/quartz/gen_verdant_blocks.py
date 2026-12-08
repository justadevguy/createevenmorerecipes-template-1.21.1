#!/usr/bin/env python3
"""Generates the Quartz Q10 (Verdant) assets: Growth Crystal, Verdant Nozzle and Greenhouse Controller.

Usage (from the repo root; needs Pillow): python3 tools/quartz/gen_verdant_blocks.py

Writes (a rerun leaves git status clean; nothing here is random):
- textures/block/quartz/greenhouse_front.png: Create's brass casing recoloured with the Verdant ramp, with a dark
  window holding a sprout.
- textures/item/quartz/verdant_nozzle.png (+ models/item/verdant_nozzle.json): a drawn copper nozzle with a
  Verdant crystal tip.
- models/block/quartz/growth_crystal.json (a bone block base under two crossed quads of the existing large Verdant
  bud texture, cutout), models/block/quartz/greenhouse_controller.json (a brass casing cube with the front on the
  south face), their blockstates, item models and loot tables.
"""

import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as g  # noqa: E402  (its main() only runs when it is executed itself)
from PIL import Image  # noqa: E402

MOD = g.MOD
GREEN = g.hexc("#6DBE45")


def brass_casing():
    with zipfile.ZipFile(sorted(g.CREATE_JARS)[-1]) as z, z.open("assets/create/textures/block/brass_casing.png") as f:
        img = Image.open(f)
        img.load()
        return img.convert("RGBA")


def front_texture():
    ramp = g.make_ramp(GREEN, lift=0.05)
    img = g.recolour(brass_casing(), lambda x, y: ramp)
    px = img.load()
    # A dark window (x 3..12, y 3..12) with a lighter frame line and a sprout inside.
    for y in range(3, 13):
        for x in range(3, 13):
            edge = x in (3, 12) or y in (3, 12)
            px[x, y] = (30, 60, 25, 255) if edge else (16, 34, 14, 255)
    stem, leaf, light = (70, 150, 50, 255), (109, 190, 69, 255), (180, 235, 140, 255)
    for y in range(7, 12):
        px[7, y] = stem
        px[8, y] = stem
    for x, y in ((5, 7), (6, 6), (6, 7), (9, 6), (10, 6), (9, 7), (10, 5), (5, 6)):
        px[x, y] = leaf
    for x, y in ((6, 5), (9, 5), (10, 4), (5, 5)):
        px[x, y] = light
    return img


def nozzle_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    shadow, mid, light, dark = (120, 70, 35, 255), (184, 115, 51, 255), (226, 158, 96, 255), (74, 40, 18, 255)
    # Pipe, flared head, then the crystal tip with droplets below it.
    for y in range(1, 8):
        px[6, y], px[7, y], px[8, y], px[9, y] = shadow, light, mid, shadow
        px[5, y] = dark
        px[10, y] = dark
    for y in range(8, 11):
        for x in range(3, 13):
            px[x, y] = dark if x in (3, 12) or y == 10 else (light if x in (4, 5) else mid)
    crystal, crystal_light, crystal_dark = GREEN + (255,), g.mix(GREEN, g.WHITE, 0.6) + (255,), g.scale(GREEN, 0.5) + (255,)
    for y in range(11, 14):
        for x in range(6, 10):
            px[x, y] = crystal_dark if x == 9 else (crystal_light if x == 6 and y == 11 else crystal)
    px[7, 14], px[8, 14] = crystal, crystal_dark
    px[6, 15], px[9, 15] = crystal_light, crystal_light
    return img


def box(frm, to, tex):
    from_, to_ = frm, to
    x1, y1, z1 = from_
    x2, y2, z2 = to_
    uv = {"north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
          "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
          "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1]}
    return {"from": list(frm), "to": list(to),
            "faces": {f: {"uv": uv[f], "texture": tex[f]} for f in uv}}


def cross(angle):
    return {"from": [2, 2, 8], "to": [14, 14, 8],
            "rotation": {"angle": angle, "axis": "y", "origin": [8, 8, 8], "rescale": True},
            "shade": False,
            "faces": {"north": {"uv": [0, 0, 16, 16], "texture": "#crystal"},
                      "south": {"uv": [0, 0, 16, 16], "texture": "#crystal"}}}


def loot(block):
    return {"type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, block)}


def main():
    a = g.ASSETS
    g.write_png(front_texture(), a / "textures/block/quartz/greenhouse_front.png")
    g.write_png(nozzle_texture(), a / "textures/item/quartz/verdant_nozzle.png")
    g.write_json(a / "models/item/verdant_nozzle.json",
                 {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/quartz/verdant_nozzle"}})

    # Growth Crystal.
    bone = {f: "#side" for f in ("north", "east", "south", "west")} | {"up": "#top", "down": "#top"}
    g.write_json(a / "models/block/quartz/growth_crystal.json", {
        "render_type": "minecraft:cutout",
        "textures": {"crystal": MOD + ":block/quartz/large_verdant_quartz_bud", "side": "minecraft:block/bone_block_side",
                     "top": "minecraft:block/bone_block_top", "particle": "minecraft:block/bone_block_side"},
        "elements": [box([4, 0, 4], [12, 2, 12], bone), cross(45), cross(-45)]})
    g.write_json(a / "blockstates/growth_crystal.json",
                 {"variants": {"": {"model": MOD + ":block/quartz/growth_crystal"}}})
    g.write_json(a / "models/item/growth_crystal.json", {"parent": MOD + ":block/quartz/growth_crystal"})
    g.write_json(g.DATA / "loot_table/blocks/growth_crystal.json", loot("growth_crystal"))

    # Greenhouse Controller: front on the south face (facing=south is the unrotated model, like the Bellows).
    casing = {f: "#casing" for f in ("north", "east", "west", "up", "down")} | {"south": "#front"}
    g.write_json(a / "models/block/quartz/greenhouse_controller.json", {
        "textures": {"casing": "create:block/brass_casing", "front": MOD + ":block/quartz/greenhouse_front",
                     "particle": "create:block/brass_casing"},
        "elements": [box([0, 0, 0], [16, 16, 16], casing)]})
    model = MOD + ":block/quartz/greenhouse_controller"
    g.write_json(a / "blockstates/greenhouse_controller.json", {"variants": {
        "facing=south": {"model": model},
        "facing=west": {"model": model, "y": 90},
        "facing=north": {"model": model, "y": 180},
        "facing=east": {"model": model, "y": 270},
        "facing=up": {"model": model, "x": 90},
        "facing=down": {"model": model, "x": 270}}})
    g.write_json(a / "models/item/greenhouse_controller.json", {"parent": model})
    g.write_json(g.DATA / "loot_table/blocks/greenhouse_controller.json", loot("greenhouse_controller"))
    print("wrote %d files" % len(g.written))


if __name__ == "__main__":
    main()
