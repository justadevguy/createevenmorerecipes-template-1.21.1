#!/usr/bin/env python3
"""Generates the Fluid Expansion F5c assets (Fluid Loading Arm, Rail Tank, Compressed Rail Tank). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_steel_c.py

Owns (under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluids/{loading_arm_*,rail_tank_*,compressed_rail_tank_*}.png
  assets/createevenmorerecipes/models/block/fluids/fluid_loading_arm_{bottom,bottom_load,bottom_unload,top,boom}.json,
      rail_tank.json, compressed_rail_tank.json
  assets/createevenmorerecipes/models/item/{fluid_loading_arm,rail_tank,compressed_rail_tank}.json
  assets/createevenmorerecipes/blockstates/{fluid_loading_arm,rail_tank,compressed_rail_tank}.json
  data/createevenmorerecipes/loot_table/blocks/{fluid_loading_arm,rail_tank,compressed_rail_tank}.json

The boom model points SOUTH from a pivot at (8, 8, 8) of its block (the renderer turns and pitches it). The rail tank body is an
octagonal prism along Z (flat to flat 14 px) built from four overlapping boxes (two axis aligned, two rotated 45 degrees); the
blockstate turns it for axis=x. Steel greys for the plain tank; the Compressed one gets Blazesteel orange hoops and hatch.
No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
TEX = ASSETS / "textures/block/fluids"
MODELS = ASSETS / "models/block/fluids"

S0 = (0x20, 0x22, 0x26)
S1 = (0x35, 0x39, 0x3F)
S2 = (0x45, 0x4A, 0x52)
S3 = (0x83, 0x8D, 0x9C)
S4 = (0x9A, 0xA6, 0xB8)
B0 = (0x4A, 0x27, 0x1E)
B1 = (0x8C, 0x45, 0x24)
B2 = (0xF4, 0x8F, 0x32)
B3 = (0xFF, 0xD0, 0x70)
GREEN = (0x5B, 0xD9, 0x6A)
AMBER = (0xF2, 0xB1, 0x3A)


def noise(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()[0] / 255.0


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def brushed(name, lo=S2, hi=S3, strength=0.35):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for x in range(16):
        for y in range(16):
            t = (noise(name, "row", y) * 0.6 + noise(name, x, y) * 0.4) * strength
            img.putpixel((x, y), mix(lo, hi, t) + (255,))
    return img


def rivet(img, x, y):
    img.putpixel((x, y), S4 + (255,))
    img.putpixel((x + 1, y), S3 + (255,))
    img.putpixel((x, y + 1), S3 + (255,))
    img.putpixel((x + 1, y + 1), S0 + (255,))


def frame_edge(img, dark=S0, light=S3):
    for i in range(16):
        for e in (0, 15):
            img.putpixel((i, e), dark + (255,))
            img.putpixel((e, i), dark + (255,))
        img.putpixel((i, 1), light + (255,))
        img.putpixel((1, i), light + (255,))


def disc(img, cx, cy, r, colour):
    for x in range(16):
        for y in range(16):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                img.putpixel((x, y), colour + (255,))


def save(img, name):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / f"{name}.png")


# ---------- textures ----------

def loading_arm_textures():
    body = brushed("arm_body")
    frame_edge(body)
    for x, y in ((3, 3), (11, 3), (3, 11), (11, 11)):
        rivet(body, x, y)
    save(body, "loading_arm_body")

    top = brushed("arm_top", S1, S2)
    frame_edge(top)
    disc(top, 8, 8, 5.4, S0)
    disc(top, 8, 8, 4.4, S3)
    disc(top, 8, 8, 3.0, S2)
    disc(top, 8, 8, 1.2, S1)
    save(top, "loading_arm_top")

    for mode, colour in (("load", GREEN), ("unload", AMBER)):
        lamp = brushed("arm_lamp", S1, S2)
        frame_edge(lamp)
        for x in range(3, 13):
            for y in range(4, 12):
                lamp.putpixel((x, y), S0 + (255,))
        for x in range(4, 12):
            for y in range(5, 11):
                lamp.putpixel((x, y), mix(colour, (255, 255, 255), 0.15 if y < 7 else 0.0) + (255,))
        # an arrow: down for LOAD (fluid goes out), up for UNLOAD
        arrow = S0
        for i in range(-2, 3):
            lamp.putpixel((8, 8 + i), arrow + (255,))
        for d in (1, 2):
            if mode == "load":
                lamp.putpixel((8 - d, 8 + 3 - d), arrow + (255,))
                lamp.putpixel((8 + d, 8 + 3 - d), arrow + (255,))
            else:
                lamp.putpixel((8 - d, 8 - 3 + d), arrow + (255,))
                lamp.putpixel((8 + d, 8 - 3 + d), arrow + (255,))
        save(lamp, f"loading_arm_lamp_{mode}")

    boom = brushed("arm_boom", S2, S3, 0.25)
    for y in range(16):
        for x in range(16):
            if y % 8 in (0, 1):  # hose clamps
                boom.putpixel((x, y), (S0 if y % 8 == 0 else S1) + (255,))
    save(boom, "loading_arm_boom")


def rail_tank_textures(prefix, compressed):
    hoop = (B1, B2, B0) if compressed else (S1, S3, S0)
    side = brushed(prefix + "side", S2, S3, 0.3)
    for x in range(16):
        side.putpixel((x, 0), S0 + (255,))
        side.putpixel((x, 15), S0 + (255,))
    for x, y in ((3, 4), (11, 4), (3, 10), (11, 10)):
        rivet(side, x, y)
    save(side, prefix + "side")

    end = brushed(prefix + "end", S1, S2, 0.4)
    frame_edge(end, S0, S3)
    disc(end, 8, 8, 4.6, S1)
    disc(end, 8, 8, 3.6, S2)
    disc(end, 8, 8, 1.6, hoop[0] if not compressed else B2)
    save(end, prefix + "end")

    ring = Image.new("RGBA", (16, 16), hoop[0] + (255,))
    for x in range(16):
        for y in range(16):
            ring.putpixel((x, y), mix(hoop[0], hoop[1], noise(prefix + "ring", x // 2, y) * 0.5) + (255,))
        ring.putpixel((x, 0), hoop[2] + (255,))
        ring.putpixel((x, 15), hoop[2] + (255,))
    save(ring, prefix + "hoop")

    hatch = brushed(prefix + "hatch", S1, S2, 0.3)
    frame_edge(hatch, S0, S3)
    disc(hatch, 8, 8, 5.6, S0)
    disc(hatch, 8, 8, 4.8, hoop[1] if compressed else S3)
    disc(hatch, 8, 8, 3.4, S2)
    for i in range(-3, 4):
        hatch.putpixel((8 + i, 8), S4 + (255,))
        hatch.putpixel((8, 8 + i), S4 + (255,))
    disc(hatch, 8, 8, 1.2, S1)
    save(hatch, prefix + "hatch")

    frame = brushed(prefix + "frame", S0, S1, 0.5)
    for x in range(16):
        frame.putpixel((x, 0), (0x15, 0x16, 0x19, 255))
    save(frame, prefix + "frame")


# ---------- models ----------

def box(f, t, tex, faces="nsewud", rotation=None):
    names = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    el = {"from": list(f), "to": list(t),
          "faces": {names[c]: {"texture": "#" + tex} for c in faces}}
    if rotation:
        el["rotation"] = {"origin": [8, 8, 8], "axis": "z", "angle": rotation}
    return el


def octagon(zfrom, zto, flat, tex, ends=True, end_inset=0.04):
    """An octagonal prism along Z, `flat` px flat to flat, built from four overlapping boxes. The 45 degree boxes sit 
    end_inset px inside the ends so their end faces never share a plane with the axis aligned boxes' ones."""
    half = flat / 2
    s = flat * 0.41421356 / 2  # half the side length: flat * tan(22.5 deg) / 2
    c = 8
    sides = "ewud"
    ends_a = "ns" if ends else ""
    return [
        box((c - half, c - s, zfrom), (c + half, c + s, zto), tex, sides + ends_a),
        box((c - s, c - half, zfrom), (c + s, c + half, zto), tex, sides + ends_a),
        box((c - half, c - s, zfrom + end_inset), (c + half, c + s, zto - end_inset), tex, sides + ends_a, rotation=45),
        box((c - half, c - s, zfrom + end_inset), (c + half, c + s, zto - end_inset), tex, sides + ends_a, rotation=-45),
    ]


def rail_tank_model(prefix):
    els = []
    # body: sides use the side texture, the end faces use the end texture (a separate plate in front of each end)
    body = octagon(0, 16, 14, "side", ends=False)
    els += body
    els += octagon(0, 0.5, 13.2, "end")
    els += octagon(15.5, 16, 13.2, "end")
    # two hoops
    els += octagon(3, 4.5, 14.8, "hoop", ends=False)
    els += octagon(11.5, 13, 14.8, "hoop", ends=False)
    # manway hatch on top, underframe and bolsters
    els.append(box((5.5, 15, 5.5), (10.5, 16, 10.5), "hatch", "nsewu"))
    els.append(box((5, 0, 0), (11, 1, 16), "frame"))
    els.append(box((2.5, 0, 1.5), (13.5, 1.6, 3), "frame"))
    els.append(box((2.5, 0, 13), (13.5, 1.6, 14.5), "frame"))
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": f"{MOD}:block/fluids/{prefix}side",
            "side": f"{MOD}:block/fluids/{prefix}side",
            "end": f"{MOD}:block/fluids/{prefix}end",
            "hoop": f"{MOD}:block/fluids/{prefix}hoop",
            "hatch": f"{MOD}:block/fluids/{prefix}hatch",
            "frame": f"{MOD}:block/fluids/{prefix}frame",
        },
        "elements": els,
    }


def arm_bottom_elements(dy=0):
    def sh(a):
        return (a[0], a[1] + dy, a[2])
    return [
        box(sh((2, 0, 2)), sh((14, 16, 14)), "body"),
        box(sh((1.5, 3, 1.5)), sh((14.5, 5, 14.5)), "frame"),
        box(sh((1.5, 11, 1.5)), sh((14.5, 13, 14.5)), "frame"),
        box(sh((5, 6, 1)), sh((11, 10, 2)), "lamp", "nsewu"),
        box(sh((6, 0, 6)), sh((10, 1, 10)), "frame", "d"),
    ]


def arm_top_elements(dy=0):
    def sh(a):
        return (a[0], a[1] + dy, a[2])
    return [
        box(sh((5, 0, 5)), sh((11, 6, 11)), "body"),
        box(sh((4, 6, 4)), sh((12, 12, 12)), "top"),
        box(sh((6, 6, 0)), sh((10, 10, 4)), "body"),
    ]


def boom_elements(dy=0):
    def sh(a):
        return (a[0], a[1] + dy, a[2])
    return [
        box(sh((6, 6, 6)), sh((10, 10, 10)), "boom"),
        box(sh((6.5, 6.5, 10)), sh((9.5, 9.5, 29)), "boom"),
        box(sh((5.5, 5.5, 27)), sh((10.5, 10.5, 31.5)), "boom"),
    ]


ARM_TEXTURES = {
    "body": f"{MOD}:block/fluids/loading_arm_body",
    "frame": f"{MOD}:block/fluids/rail_tank_frame",
    "top": f"{MOD}:block/fluids/loading_arm_top",
    "boom": f"{MOD}:block/fluids/loading_arm_boom",
}


def display(scale, rot=(30, 225, 0), trans=(0, 0, 0)):
    return {
        "gui": {"rotation": list(rot), "translation": list(trans), "scale": [scale] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [scale * 0.7] * 3},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [scale] * 3},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [scale * 0.7] * 3},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [scale * 0.7] * 3},
    }


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def loot(item_id, copy_fluid=False, part_bottom=False):
    entry = {"type": "minecraft:item", "name": f"{MOD}:{item_id}"}
    if copy_fluid:
        entry["functions"] = [{"function": "minecraft:copy_components", "source": "block_entity",
                               "include": [f"{MOD}:fluid_content"]}]
    conditions = [{"condition": "minecraft:survives_explosion"}]
    if part_bottom:
        conditions.append({"condition": "minecraft:block_state_property", "block": f"{MOD}:{item_id}",
                           "properties": {"part": "bottom"}})
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [entry], "conditions": conditions}]}


def main():
    loading_arm_textures()
    rail_tank_textures("rail_tank_", False)
    rail_tank_textures("compressed_rail_tank_", True)

    # Fluid Loading Arm
    for mode in ("load", "unload"):
        write_json(MODELS / f"fluid_loading_arm_bottom_{mode}.json", {
            "parent": f"{MOD}:block/fluids/fluid_loading_arm_bottom",
            "textures": {"lamp": f"{MOD}:block/fluids/loading_arm_lamp_{mode}"}})
    write_json(MODELS / "fluid_loading_arm_bottom.json", {
        "parent": "minecraft:block/block",
        "textures": {**ARM_TEXTURES, "particle": ARM_TEXTURES["body"]},
        "elements": arm_bottom_elements()})
    write_json(MODELS / "fluid_loading_arm_top.json", {
        "parent": "minecraft:block/block",
        "textures": {**ARM_TEXTURES, "particle": ARM_TEXTURES["body"]},
        "elements": arm_top_elements()})
    write_json(MODELS / "fluid_loading_arm_boom.json", {
        "textures": {**ARM_TEXTURES, "particle": ARM_TEXTURES["boom"]},
        "elements": boom_elements()})
    write_json(ASSETS / "models/item/fluid_loading_arm.json", {
        "parent": "minecraft:block/block",
        "textures": {**ARM_TEXTURES, "particle": ARM_TEXTURES["body"],
                     "lamp": f"{MOD}:block/fluids/loading_arm_lamp_load"},
        "elements": arm_bottom_elements() + arm_top_elements(16) + boom_elements(16),
        "display": display(0.34, trans=(0, -3, 0))})
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for mode in ("load", "unload"):
            for part, model in (("bottom", f"fluid_loading_arm_bottom_{mode}"), ("top", "fluid_loading_arm_top")):
                v = {"model": f"{MOD}:block/fluids/{model}"}
                if y:
                    v["y"] = y
                variants[f"facing={facing},mode={mode},part={part}"] = v
    write_json(ASSETS / "blockstates/fluid_loading_arm.json", {"variants": variants})
    write_json(DATA / "loot_table/blocks/fluid_loading_arm.json", loot("fluid_loading_arm", part_bottom=True))

    # Rail Tanks
    for block_id, prefix in (("rail_tank", "rail_tank_"), ("compressed_rail_tank", "compressed_rail_tank_")):
        write_json(MODELS / f"{block_id}.json", rail_tank_model(prefix))
        write_json(ASSETS / f"models/item/{block_id}.json", {"parent": f"{MOD}:block/fluids/{block_id}"})
        write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": {
            "axis=z": {"model": f"{MOD}:block/fluids/{block_id}"},
            "axis=x": {"model": f"{MOD}:block/fluids/{block_id}", "y": 90}}})
        write_json(DATA / f"loot_table/blocks/{block_id}.json", loot(block_id, copy_fluid=True))


if __name__ == "__main__":
    main()
