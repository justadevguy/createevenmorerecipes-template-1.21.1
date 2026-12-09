#!/usr/bin/env python3
"""Generates Fluid Expansion F11c salt decor: Salt Block, Salt Bricks (+ slab, stairs, wall), Salt Lamp.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_salt_decor.py

Owns (a rerun leaves git status clean):
  textures/block/fluid_expansion/salt/*.png, models/block/fluid_expansion/salt/*, models/item/<id>.json,
  blockstates/<id>.json, loot_table/blocks/<id>.json (6 blocks + slab / stairs / wall states)
  recipe/crafting/salt/, recipe/stonecutting/salt/
  mineable/pickaxe, slabs, stairs, walls tag entries and the lang entries
Stairs / wall blockstates are written in vanilla's shape with our model names.
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from decor_common import *  # noqa: E402,F401,F403

SALT = evenly("#C9C2BC", "#E4DED8", "#F6F2EE", "#FFFFFF")
LAMP = evenly("#C9604A", "#E88A74", "#F7B49C", "#FFE0CC")
RP = "block/fluid_expansion/salt/"
RECIPES = DATA / "recipe"


def salt_block():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.55 + (noise(x, y, 31) - 0.5) * 0.5
            c = ramp_colour(SALT, t)
            if noise(x, y, 33) > 0.93:
                c = (240, 200, 195)
            put(px, x, y, c)
    return img


def salt_bricks():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        row = y // 4
        off = 0 if row % 2 == 0 else 4
        for x in range(16):
            mortar = y % 4 == 3 or (x + off) % 8 == 7
            t = 0.1 + noise(x, y, 41) * 0.12 if mortar else 0.55 + (noise(x, y, 43) - 0.5) * 0.4
            put(px, x, y, ramp_colour(SALT, t))
    return img


def lamp_crystal():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, 15 - x)
            t = 0.5 + (noise(x, y, 51) - 0.5) * 0.3 + (0.15 if 4 < x < 11 and y % 5 < 2 else 0)
            put(px, x, y, ramp_colour(LAMP, t - 0.12 * (edge == 0)))
    return img


def lamp_base():
    ramp = evenly("#3A2A1C", "#5A4230", "#7A5C42")
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            put(px, x, y, ramp_colour(ramp, 0.4 + (noise(x, y, 61) - 0.5) * 0.5))
    return img


def cube(name, tex):
    write_json(ASSETS / ("models/block/fluid_expansion/salt/%s.json" % name),
               {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:%s%s" % (MOD, RP, tex)}})


def m(name):
    return "%s:block/fluid_expansion/salt/%s" % (MOD, name)


def state(bid, obj):
    write_json(ASSETS / ("blockstates/%s.json" % bid), obj)


def main():
    save_tex(salt_block(), RP + "salt_block.png")
    save_tex(salt_bricks(), RP + "salt_bricks.png")
    save_tex(lamp_crystal(), RP + "salt_lamp.png")
    save_tex(lamp_base(), RP + "salt_lamp_base.png")

    cube("salt_block", "salt_block")
    cube("salt_bricks", "salt_bricks")
    state("salt_block", {"variants": {"": {"model": m("salt_block")}}})
    state("salt_bricks", {"variants": {"": {"model": m("salt_bricks")}}})
    item_model("salt_block", m("salt_block"))
    item_model("salt_bricks", m("salt_bricks"))

    # slab / stairs / wall: vanilla parents, our texture
    t = {"bottom": "%s:%ssalt_bricks" % (MOD, RP), "top": "%s:%ssalt_bricks" % (MOD, RP),
         "side": "%s:%ssalt_bricks" % (MOD, RP)}
    write_json(ASSETS / "models/block/fluid_expansion/salt/salt_brick_slab.json", {"parent": "minecraft:block/slab", "textures": t})
    write_json(ASSETS / "models/block/fluid_expansion/salt/salt_brick_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": t})
    state("salt_brick_slab", {"variants": {
        "type=bottom": {"model": m("salt_brick_slab")}, "type=top": {"model": m("salt_brick_slab_top")},
        "type=double": {"model": m("salt_bricks")}}})
    item_model("salt_brick_slab", m("salt_brick_slab"))
    for n, parent in (("stairs", "stairs"), ("stairs_inner", "inner_stairs"), ("stairs_outer", "outer_stairs")):
        write_json(ASSETS / ("models/block/fluid_expansion/salt/salt_brick_%s.json" % n),
                   {"parent": "minecraft:block/" + parent, "textures": t})
    variants = {}
    for facing, y in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
        for half, xrot in (("bottom", 0), ("top", 180)):
            for shape in ("straight", "outer_right", "outer_left", "inner_right", "inner_left"):
                base = {"straight": "stairs", "outer_right": "stairs_outer", "outer_left": "stairs_outer",
                        "inner_right": "stairs_inner", "inner_left": "stairs_inner"}[shape]
                off = {"straight": 0, "outer_right": 0, "outer_left": -90, "inner_right": 0, "inner_left": -90}[shape]
                if half == "top":
                    off = {"straight": 0, "outer_right": 90, "outer_left": 0, "inner_right": 90, "inner_left": 0}[shape]
                v = {"model": m("salt_brick_" + base)}
                if xrot:
                    v["x"] = xrot
                yy = (y + off) % 360
                if yy:
                    v["y"] = yy
                if xrot or yy:
                    v["uvlock"] = True
                variants["facing=%s,half=%s,shape=%s" % (facing, half, shape)] = v
    state("salt_brick_stairs", {"variants": variants})
    item_model("salt_brick_stairs", m("salt_brick_stairs"))

    wt = {"wall": "%s:%ssalt_bricks" % (MOD, RP)}
    for n, parent in (("post", "template_wall_post"), ("side", "template_wall_side"),
                      ("side_tall", "template_wall_side_tall")):
        write_json(ASSETS / ("models/block/fluid_expansion/salt/salt_brick_wall_%s.json" % n),
                   {"parent": "minecraft:block/" + parent, "textures": wt})
    write_json(ASSETS / "models/block/fluid_expansion/salt/salt_brick_wall_inventory.json",
               {"parent": "minecraft:block/wall_inventory", "textures": wt})
    state("salt_brick_wall", {"multipart": [
        {"when": {"up": "true"}, "apply": {"model": m("salt_brick_wall_post")}},
        {"when": {"north": "low"}, "apply": {"model": m("salt_brick_wall_side"), "uvlock": True}},
        {"when": {"east": "low"}, "apply": {"model": m("salt_brick_wall_side"), "y": 90, "uvlock": True}},
        {"when": {"south": "low"}, "apply": {"model": m("salt_brick_wall_side"), "y": 180, "uvlock": True}},
        {"when": {"west": "low"}, "apply": {"model": m("salt_brick_wall_side"), "y": 270, "uvlock": True}},
        {"when": {"north": "tall"}, "apply": {"model": m("salt_brick_wall_side_tall"), "uvlock": True}},
        {"when": {"east": "tall"}, "apply": {"model": m("salt_brick_wall_side_tall"), "y": 90, "uvlock": True}},
        {"when": {"south": "tall"}, "apply": {"model": m("salt_brick_wall_side_tall"), "y": 180, "uvlock": True}},
        {"when": {"west": "tall"}, "apply": {"model": m("salt_brick_wall_side_tall"), "y": 270, "uvlock": True}}]})
    item_model("salt_brick_wall", m("salt_brick_wall_inventory"))

    # lamp: base plate + crystal, cutout
    lt, bt = "%s:%ssalt_lamp" % (MOD, RP), "%s:%ssalt_lamp_base" % (MOD, RP)
    def el(frm, to, tex):
        return {"from": frm, "to": to, "faces": {d: {"texture": tex} for d in ("down", "up", "north", "south", "east", "west")}}
    write_json(ASSETS / "models/block/fluid_expansion/salt/salt_lamp.json", {
        "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"crystal": lt, "base": bt, "particle": lt},
        "elements": [el([4, 0, 4], [12, 2, 12], "#base"), el([5, 2, 5], [11, 11, 11], "#crystal"),
                     el([6, 11, 6], [10, 12, 10], "#crystal")]})
    state("salt_lamp", {"variants": {"": {"model": m("salt_lamp")}}})
    item_model("salt_lamp", m("salt_lamp"))

    for b in ("salt_block", "salt_bricks", "salt_brick_stairs", "salt_brick_wall", "salt_lamp"):
        loot(b)
    loot("salt_brick_slab", "slab")

    c, s = RECIPES / "crafting/salt", RECIPES / "stonecutting/salt"
    shaped(c / "salt_block.json", ["SS", "SS"], {"S": "salt"}, "salt_block", 1, "misc")
    shapeless(c / "salt_from_salt_block.json", ["salt_block"], "salt", 4, "misc")
    shaped(c / "salt_bricks.json", ["BB", "BB"], {"B": "salt_block"}, "salt_bricks", 4)
    shaped(c / "salt_brick_slab.json", ["###"], {"#": "salt_bricks"}, "salt_brick_slab", 6)
    shaped(c / "salt_brick_stairs.json", ["#  ", "## ", "###"], {"#": "salt_bricks"}, "salt_brick_stairs", 4)
    shaped(c / "salt_brick_wall.json", ["###", "###"], {"#": "salt_bricks"}, "salt_brick_wall", 6)
    shapeless(c / "salt_lamp.json", ["salt_block", "minecraft:torch"], "salt_lamp", 1, "misc")
    cutting(s / "salt_bricks_from_salt_block.json", "salt_block", "salt_bricks", 1)
    cutting(s / "salt_brick_slab_from_salt_bricks.json", "salt_bricks", "salt_brick_slab", 2)
    cutting(s / "salt_brick_stairs_from_salt_bricks.json", "salt_bricks", "salt_brick_stairs", 1)
    cutting(s / "salt_brick_wall_from_salt_bricks.json", "salt_bricks", "salt_brick_wall", 1)

    ids = ["salt_block", "salt_bricks", "salt_brick_slab", "salt_brick_stairs", "salt_brick_wall", "salt_lamp"]
    tag_append(MC_TAGS / "mineable/pickaxe.json", ["%s:%s" % (MOD, i) for i in ids])
    tag_append(MC_TAGS / "slabs.json", ["%s:salt_brick_slab" % MOD])
    tag_append(MC_TAGS / "stairs.json", ["%s:salt_brick_stairs" % MOD])
    tag_append(MC_TAGS / "walls.json", ["%s:salt_brick_wall" % MOD])
    lang({"salt_block": "Salt Block", "salt_bricks": "Salt Bricks", "salt_brick_slab": "Salt Brick Slab",
          "salt_brick_stairs": "Salt Brick Stairs", "salt_brick_wall": "Salt Brick Wall", "salt_lamp": "Salt Lamp"})


if __name__ == "__main__":
    main()
