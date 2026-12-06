#!/usr/bin/env python3
"""Generates the Blast Furnace line's textures, models, blockstates and loot tables (Foundry stage F5).

Usage (from the repo root): python3 tools/foundry/gen_blast_furnace.py

Blocks: blast_furnace_controller, compressed_blast_furnace_controller, blast_furnace_tuyere, blast_furnace_tap.
Textures (textures/block/): the firebrick shell look in two sizes (blast_furnace_brick, compressed_blast_furnace_brick;
vanilla bricks through the Foundry's firebrick ramp, with its own mortar colour), the controller's cast iron (graphite)
door in three states (unformed, formed, lit) per size, the Tuyere's bronze nozzle and the Tap's cast iron spout.
Models/blockstates/item models/loot tables: the controllers are cubes with the door on the north face (facing, formed
and lit select the texture); the Tuyere and Tap are a firebrick cube with a nozzle / spout sticking out of the north face,
rotated for the 6 facings. The recipes (recipe/blast_smelting/, recipe/crafting/foundry/) are hand-written.
Needs Pillow (textures only).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, BRONZE, MOD, ROOT, box, luminance, minecraft_texture, ramp_colour, save_texture,
                             write_model, recolour)

DATA = ROOT / "src/main/resources/data" / MOD
BLOCKSTATES = ASSETS / "blockstates"
LOOT = DATA / "loot_table/blocks"

# The Foundry's palettes (guide/systems/foundry.md, "Contract").
FIREBRICK = [(0.0, (0x8C, 0x6A, 0x45)), (0.34, (0xB8, 0x93, 0x5F)), (0.67, (0xD9, 0xBE, 0x8A)), (1.0, (0xEB, 0xD9, 0xAE))]
MORTAR = (0x6E, 0x5A, 0x44)
GRAPHITE = [(0.0, (0x1E, 0x1F, 0x22)), (0.34, (0x3B, 0x3D, 0x42)), (0.67, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))]

CONTROLLERS = ["blast_furnace_controller", "compressed_blast_furnace_controller"]
ALL_BLOCKS = CONTROLLERS + ["blast_furnace_tuyere", "blast_furnace_tap"]


# ---- Textures -----------------------------------------------------------------------------------------------------

def firebrick(compressed):
    """Vanilla bricks: the mortar (grey pixels) in the mortar colour, the bricks through the firebrick ramp."""
    src = minecraft_texture("block/bricks")
    from PIL import Image
    out = Image.new("RGBA", src.size)
    sp, op = src.load(), out.load()
    body = [luminance(sp[x, y]) for y in range(16) for x in range(16) if max(sp[x, y][:3]) - min(sp[x, y][:3]) > 28]
    lo, hi = min(body), max(body)
    for y in range(16):
        for x in range(16):
            p = sp[x, y]
            if max(p[:3]) - min(p[:3]) <= 28:
                shade = 0.9 + 0.2 * luminance(p)
                op[x, y] = tuple(min(255, round(c * shade)) for c in MORTAR) + (255,)
            else:
                op[x, y] = ramp_colour(FIREBRICK, (luminance(p) - lo) / ((hi - lo) or 1.0)) + (255,)
    if compressed:
        # Cast iron bands along the top and bottom edge and rivets in the corners and the middle.
        for x in range(16):
            for y, shade in ((0, 0.55), (1, 0.8), (14, 0.8), (15, 0.55)):
                op[x, y] = ramp_colour(GRAPHITE, shade) + (255,)
        for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (7, 7), (8, 8)):
            op[x, y] = ramp_colour(GRAPHITE, 1.0) + (255,)
    return out


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = colour + (255,)


def door(compressed, state):
    """The controller's front: firebrick with a cast iron door, a window slit and a grate; state is unformed/formed/lit."""
    img = firebrick(compressed).copy()
    px = img.load()
    frame = ramp_colour(GRAPHITE, 0.62)
    frame_dark = ramp_colour(GRAPHITE, 0.2)
    frame_light = ramp_colour(GRAPHITE, 0.95)
    rect(px, 3, 2, 12, 14, frame)
    rect(px, 3, 2, 12, 2, frame_light)
    rect(px, 3, 2, 3, 14, frame_light)
    rect(px, 4, 3, 11, 14, frame_dark)
    if state == "unformed":
        slit, glow = (22, 20, 22), None
    elif state == "formed":
        slit, glow = (112, 38, 18), None
    else:
        slit, glow = (255, 190, 64), (255, 244, 160)
    rect(px, 5, 4, 10, 6, (14, 12, 14))
    rect(px, 5, 5, 10, 5, slit)
    if glow:
        rect(px, 6, 5, 9, 5, glow)
    for i, y in enumerate(range(8, 13)):
        if i % 2 == 0:
            rect(px, 5, y, 10, y, ramp_colour(GRAPHITE, 0.45))
        elif state == "lit":
            rect(px, 5, y, 10, y, (236, 120, 28))
        elif state == "formed":
            rect(px, 5, y, 10, y, (74, 28, 16))
        else:
            rect(px, 5, y, 10, y, (22, 20, 22))
    px[11, 9] = (196, 160, 96, 255)
    px[11, 10] = (150, 118, 66, 255)
    if compressed:
        for x, y in ((3, 2), (12, 2), (3, 14), (12, 14)):
            px[x, y] = ramp_colour(GRAPHITE, 1.0) + (255,)
    return img


def tuyere_texture():
    """Bronze with a round dark bore and a darker rim in the middle 8x8 (the nozzle's front face uses that part)."""
    img = recolour(minecraft_texture("block/iron_block"), BRONZE)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 2.3:
                px[x, y] = (18, 12, 10, 255)
            elif d <= 3.0:
                px[x, y] = ramp_colour(BRONZE, 0.1) + (255,)
            elif d <= 3.9:
                px[x, y] = ramp_colour(BRONZE, 0.95 if x + y < 15 else 0.55) + (255,)
    return img


def tap_texture():
    """Cast iron with a round bore in the middle."""
    img = recolour(minecraft_texture("block/iron_block"), GRAPHITE)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 1.9:
                px[x, y] = (10, 10, 12, 255)
            elif d <= 2.6:
                px[x, y] = ramp_colour(GRAPHITE, 0.1) + (255,)
    return img


def textures():
    for compressed in (False, True):
        prefix = "compressed_" if compressed else ""
        save_texture("block/%sblast_furnace_brick" % prefix, firebrick(compressed))
        for state in ("unformed", "formed", "lit"):
            save_texture("block/%sblast_furnace_controller_%s" % (prefix, state), door(compressed, state))
    save_texture("block/blast_furnace_tuyere", tuyere_texture())
    save_texture("block/blast_furnace_tap", tap_texture())


# ---- Models, blockstates, loot ------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def loot(block):
    write_json(LOOT / (block + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block)})


def controller(compressed):
    prefix = "compressed_" if compressed else ""
    block = prefix + "blast_furnace_controller"
    brick = "%s:block/%sblast_furnace_brick" % (MOD, prefix)
    for state in ("unformed", "formed", "lit"):
        write_model("block/%s_%s" % (block, state), {
            "parent": "minecraft:block/cube",
            "textures": {"particle": brick, "down": brick, "up": brick, "east": brick, "south": brick, "west": brick,
                         "north": "%s:block/%s_%s" % (MOD, block, state)}})
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for formed in ("false", "true"):
            for lit in ("false", "true"):
                state = "lit" if lit == "true" else "formed" if formed == "true" else "unformed"
                v = {"model": "%s:block/%s_%s" % (MOD, block, state)}
                if y:
                    v["y"] = y
                variants["facing=%s,formed=%s,lit=%s" % (facing, formed, lit)] = v
    write_json(BLOCKSTATES / (block + ".json"), {"variants": variants})
    write_json(ASSETS / "models/item" / (block + ".json"), {"parent": "%s:block/%s_formed" % (MOD, block)})
    loot(block)


FACINGS = (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
           ("up", {"x": 270}), ("down", {"x": 90}))


def part(block, elements, textures):
    write_model("block/" + block, {"parent": "minecraft:block/block", "textures": textures, "elements": elements})
    variants = {}
    for facing, rotation in FACINGS:
        variants["facing=" + facing] = {"model": "%s:block/%s" % (MOD, block), **rotation}
    write_json(BLOCKSTATES / (block + ".json"), {"variants": variants})
    write_json(ASSETS / "models/item" / (block + ".json"), {"parent": "%s:block/%s" % (MOD, block)})
    loot(block)


def body():
    element = box((0, 0, 0), (16, 16, 16), "#brick")
    for name, face in element["faces"].items():
        face["cullface"] = name
    return element


def tuyere():
    plain = {"north": [0, 0, 4, 4], "south": [0, 0, 4, 4], "east": [0, 0, 1, 10], "west": [0, 0, 1, 10],
             "up": [0, 0, 10, 1], "down": [0, 0, 10, 1]}
    nozzle_uv = {"north": [5, 5, 11, 11], "south": [0, 0, 2, 2], "east": [0, 0, 2, 6], "west": [0, 0, 2, 6],
                 "up": [0, 0, 6, 2], "down": [0, 0, 6, 2]}
    part("blast_furnace_tuyere", [
        body(),
        box((3, 3, -1), (13, 13, 0), "#nozzle", uv=plain, name="flange"),
        box((5, 5, -3), (11, 11, -1), "#nozzle", uv=nozzle_uv, name="nozzle"),
    ], {"particle": "%s:block/blast_furnace_brick" % MOD, "brick": "%s:block/blast_furnace_brick" % MOD,
        "nozzle": "%s:block/blast_furnace_tuyere" % MOD})


def tap():
    plain = {"north": [0, 0, 4, 4], "south": [0, 0, 4, 4], "east": [0, 0, 1, 10], "west": [0, 0, 1, 10],
             "up": [0, 0, 10, 1], "down": [0, 0, 10, 1]}
    spout_uv = {"north": [6, 6, 10, 10], "south": [0, 0, 2, 2], "east": [0, 0, 3, 4], "west": [0, 0, 3, 4],
                "up": [0, 0, 4, 3], "down": [0, 0, 4, 3]}
    lip_uv = {"north": [0, 0, 4, 2], "south": [0, 0, 4, 2], "east": [0, 0, 4, 2], "west": [0, 0, 4, 2],
              "up": [0, 0, 4, 4], "down": [0, 0, 4, 4]}
    part("blast_furnace_tap", [
        body(),
        box((3, 3, -1), (13, 13, 0), "#tap", uv=plain, name="collar"),
        box((6, 6, -4), (10, 10, -1), "#tap", uv=spout_uv, name="spout"),
        box((6, 4, -4), (10, 6, -1), "#tap", uv=lip_uv, name="lip"),
    ], {"particle": "%s:block/blast_furnace_brick" % MOD, "brick": "%s:block/blast_furnace_brick" % MOD,
        "tap": "%s:block/blast_furnace_tap" % MOD})


def models():
    controller(False)
    controller(True)
    tuyere()
    tap()


def tags():
    """mineable/pickaxe and foundry_items: add our entries once, leave the rest of the files alone."""
    for path, key in ((ROOT / "src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json", "block"),
                      (DATA / "tags/item/foundry_items.json", "item")):
        values = json.loads(path.read_text())["values"] if path.exists() else []
        for block in ALL_BLOCKS:
            entry = "%s:%s" % (MOD, block)
            if entry not in values:
                values.append(entry)
        write_json(path, {"values": values})


def main():
    textures()
    models()
    tags()
    print("Blast Furnace assets written.")


if __name__ == "__main__":
    main()
