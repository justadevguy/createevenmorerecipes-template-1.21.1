#!/usr/bin/env python3
"""Generates the Heavy Steel textures, models, blockstates and loot tables (Infrastructure stage I6). Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_heavy.py

Blast Door: a 48x48 steel door face (two halves with a centre seam, rivets, a hazard band, hand wheels) cut into the nine
16x16 part textures (front and back), plus the 24x16 half strips the renderer slides. The door is a slab 4 px thick (z 6..10
of the model, which faces NORTH). Each of the nine parts (index = column * 3 + row, column 0 = the viewer's left, row 0 =
bottom) has a closed model (the panel piece) and an open model (a bare frame: jambs, lintel, threshold); while the door
moves every part uses the empty model and the controller's renderer draws the halves.
Steel Scaffolding: stable and unstable (bottom) models. Weighbridge: a plate top 1 px below the block top.
Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/infrastructure/{blast_door_*,steel_scaffolding_*,weighbridge_*}.png, textures/item/infrastructure/blast_door.png
    models/block/blast_door/*.json, models/block/{steel_scaffolding_stable,steel_scaffolding_unstable,weighbridge}.json
    models/item/{blast_door,steel_scaffolding,weighbridge}.json, blockstates/{blast_door,steel_scaffolding,weighbridge}.json
    loot_table/blocks/{blast_door,steel_scaffolding,weighbridge}.json
"""

import json
import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block/infrastructure"
MOD = "createevenmorerecipes"

# Steel ramp (sample steel_sheet_block.png, steel_casing.png)
S0 = (0x20, 0x22, 0x26)
S1 = (0x35, 0x39, 0x3F)
S2 = (0x45, 0x4A, 0x52)
S3 = (0x83, 0x8D, 0x9C)
S4 = (0x9A, 0xA6, 0xB8)
HAZ_Y = (0xD6, 0xA8, 0x2A)
HAZ_K = (0x2A, 0x2A, 0x2E)


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def noise(img, box, base, spread, rng):
    """Fills box with base, jittered by up to spread per channel."""
    d = img.load()
    for y in range(box[1], box[3]):
        for x in range(box[0], box[2]):
            j = rng.randint(-spread, spread)
            d[x, y] = tuple(max(0, min(255, c + j)) for c in base) + (255,)


def bevel(draw, box, light, dark):
    x0, y0, x1, y1 = box
    draw.line([(x0, y0), (x1, y0)], fill=light)
    draw.line([(x0, y0), (x0, y1)], fill=light)
    draw.line([(x0, y1), (x1, y1)], fill=dark)
    draw.line([(x1, y0), (x1, y1)], fill=dark)


def door_face():
    """The 48x48 front of the door, seen from the front, left half at x 0..23, right half at x 24..47."""
    rng = random.Random(6001)
    img = Image.new("RGBA", (48, 48), S2 + (255,))
    noise(img, (0, 0, 48, 48), S2, 4, rng)
    d = ImageDraw.Draw(img)
    # outer border
    for i in range(3):
        d.rectangle([i, i, 47 - i, 47 - i], outline=S0 if i == 0 else S1)
    # two half panels with a bevel
    for x0, x1 in ((4, 21), (26, 43)):
        d.rectangle([x0, 4, x1, 43], outline=S1)
        bevel(d, (x0 + 1, 5, x1 - 1, 42), S3, S0)
        # rivets down the outer edge of the panel
        for y in range(8, 42, 6):
            for rx in (x0 + 3, x1 - 3):
                d.point((rx, y), fill=S4)
                d.point((rx + 1, y), fill=S1)
    # centre seam
    d.rectangle([22, 0, 25, 47], fill=S0)
    d.line([(23, 3), (23, 44)], fill=S1)
    d.line([(24, 3), (24, 44)], fill=S1)
    # hazard band
    for y in range(34, 41):
        for x in range(6, 42):
            if 22 <= x <= 25:
                continue
            img.putpixel((x, y), HAZ_Y + (255,) if ((x + y) // 3) % 2 == 0 else HAZ_K + (255,))
    # hand wheels either side of the seam
    for cx in (15, 32):
        cy = 20
        d.ellipse([cx - 5, cy - 5, cx + 5, cy + 5], outline=S0, fill=S1)
        d.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], outline=S3)
        d.line([(cx - 4, cy), (cx + 4, cy)], fill=S3)
        d.line([(cx, cy - 4), (cx, cy + 4)], fill=S3)
        d.ellipse([cx - 1, cy - 1, cx + 1, cy + 1], fill=S4)
    return img


def door_back(front):
    """The back is a plainer plate: the front without wheels and hazard band, mirrored."""
    rng = random.Random(6002)
    img = Image.new("RGBA", (48, 48), S2 + (255,))
    noise(img, (0, 0, 48, 48), S2, 4, rng)
    d = ImageDraw.Draw(img)
    for i in range(3):
        d.rectangle([i, i, 47 - i, 47 - i], outline=S0 if i == 0 else S1)
    for x0, x1 in ((4, 21), (26, 43)):
        d.rectangle([x0, 4, x1, 43], outline=S1)
        bevel(d, (x0 + 1, 5, x1 - 1, 42), S3, S0)
        for y in range(8, 42, 6):
            for rx in (x0 + 3, x1 - 3):
                d.point((rx, y), fill=S4)
    d.rectangle([22, 0, 25, 47], fill=S0)
    d.line([(23, 3), (23, 44)], fill=S1)
    d.line([(24, 3), (24, 44)], fill=S1)
    # a bar handle either side of the seam
    for cx in (17, 30):
        d.rectangle([cx, 14, cx + 1, 28], fill=S3, outline=S0)
    return img.transpose(Image.FLIP_LEFT_RIGHT)


def edge_texture():
    rng = random.Random(6003)
    img = Image.new("RGBA", (16, 16), S1 + (255,))
    noise(img, (0, 0, 16, 16), S1, 3, rng)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=S0)
    d.line([(1, 1), (14, 1)], fill=S3)
    return img


def frame_texture():
    rng = random.Random(6004)
    img = Image.new("RGBA", (16, 16), S1 + (255,))
    noise(img, (0, 0, 16, 16), S1, 4, rng)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=S0)
    for p in ((3, 3), (12, 3), (3, 12), (12, 12)):
        d.point(p, fill=S4)
    for y in range(0, 16, 4):
        d.line([(1, y), (14, y)], fill=S2)
    return img


def door_item(front):
    """The 16x16 item icon: the door face scaled down."""
    return front.resize((16, 16), Image.NEAREST)


def scaffold_top():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=S1, fill=None)
    d.rectangle([1, 1, 14, 14], outline=S3)
    # lattice with holes
    for i in (5, 10):
        d.line([(1, i), (14, i)], fill=S2)
        d.line([(i, 1), (i, 14)], fill=S2)
    d.line([(0, 0), (15, 15)], fill=S1)
    for p in ((1, 1), (14, 1), (1, 14), (14, 14)):
        d.point(p, fill=S4)
    return img


def scaffold_side():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # two posts, a top and bottom bar and a cross brace
    d.rectangle([0, 0, 1, 15], fill=S2)
    d.rectangle([14, 0, 15, 15], fill=S2)
    d.line([(0, 0), (0, 15)], fill=S3)
    d.line([(14, 0), (14, 15)], fill=S3)
    d.rectangle([0, 0, 15, 1], fill=S2)
    d.rectangle([0, 14, 15, 15], fill=S2)
    d.line([(2, 2), (13, 13)], fill=S1)
    d.line([(13, 2), (2, 13)], fill=S1)
    return img


def weigh_top():
    rng = random.Random(6005)
    img = Image.new("RGBA", (16, 16), S2 + (255,))
    noise(img, (0, 0, 16, 16), S2, 3, rng)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=S0)
    bevel(d, (1, 1, 14, 14), S3, S1)
    # tread lines
    for y in range(3, 14, 3):
        d.line([(3, y), (12, y)], fill=S1)
        d.line([(3, y + 1), (12, y + 1)], fill=S3)
    for p in ((2, 2), (13, 2), (2, 13), (13, 13)):
        d.point(p, fill=S4)
    return img


def weigh_side():
    rng = random.Random(6006)
    img = Image.new("RGBA", (16, 16), S1 + (255,))
    noise(img, (0, 0, 16, 16), S1, 3, rng)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=S0)
    # plate edge (the top 1 px is open air) and a gauge window
    d.line([(1, 1), (14, 1)], fill=S3)
    d.rectangle([5, 6, 10, 10], fill=(0xD9, 0xCE, 0xAC), outline=S0)
    d.line([(7, 9), (9, 7)], fill=(0xB3, 0x1B, 0x1B))
    for p in ((2, 13), (13, 13)):
        d.point(p, fill=S4)
    return img


def weigh_bottom():
    rng = random.Random(6007)
    img = Image.new("RGBA", (16, 16), S1 + (255,))
    noise(img, (0, 0, 16, 16), S1, 3, rng)
    ImageDraw.Draw(img).rectangle([0, 0, 15, 15], outline=S0)
    return img


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def tex(name):
    return "%s:block/infrastructure/%s" % (MOD, name)


def blast_door_assets():
    front = door_face()
    back = door_back(front)
    save(edge_texture(), TEX / "blast_door_edge.png")
    save(frame_texture(), TEX / "blast_door_frame.png")
    save(door_item(front), ASSETS / "textures/item/infrastructure/blast_door.png")
    # part textures (column c from the viewer's left, row r from the bottom)
    for c in range(3):
        for r in range(3):
            p = c * 3 + r
            top = (2 - r) * 16
            save(front.crop((c * 16, top, c * 16 + 16, top + 16)), TEX / ("blast_door_front_p%d.png" % p))
            bc = 2 - c  # seen from behind the columns are mirrored
            save(back.crop((bc * 16, top, bc * 16 + 16, top + 16)), TEX / ("blast_door_back_p%d.png" % p))
    # half strips for the renderer: left half (viewer's left, x 0..23 of the face) and right half
    for r in range(3):
        top = (2 - r) * 16
        save(front.crop((0, top, 24, top + 16)), TEX / ("blast_door_half_l_front_r%d.png" % r))
        save(front.crop((24, top, 48, top + 16)), TEX / ("blast_door_half_r_front_r%d.png" % r))
        save(back.crop((24, top, 48, top + 16)), TEX / ("blast_door_half_l_back_r%d.png" % r))
        save(back.crop((0, top, 24, top + 16)), TEX / ("blast_door_half_r_back_r%d.png" % r))

    mdir = ASSETS / "models/block/blast_door"
    empty = {"textures": {"particle": tex("blast_door_edge")}, "elements": []}
    write_json(mdir / "empty.json", empty)
    for c in range(3):
        for r in range(3):
            p = c * 3 + r
            # closed: a piece of the 4 px panel; edge faces only on the outside of the 3x3
            faces = {
                "north": {"uv": [0, 0, 16, 16], "texture": "#front"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#back"},
            }
            if r == 2:
                faces["up"] = {"uv": [0, 6, 16, 10], "texture": "#edge"}
            if r == 0:
                faces["down"] = {"uv": [0, 6, 16, 10], "texture": "#edge"}
            if c == 0:
                faces["east"] = {"uv": [6, 0, 10, 16], "texture": "#edge"}
            if c == 2:
                faces["west"] = {"uv": [6, 0, 10, 16], "texture": "#edge"}
            write_json(mdir / ("closed_p%d.json" % p), {
                "textures": {"front": tex("blast_door_front_p%d" % p), "back": tex("blast_door_back_p%d" % p),
                             "edge": tex("blast_door_edge"), "particle": tex("blast_door_edge")},
                "elements": [{"from": [0, 0, 6], "to": [16, 16, 10], "faces": faces}]})
            # open: a bare frame (jambs on the outside columns, lintel on the top row, threshold on the bottom row)
            elements = []
            x0, x1 = 0, 16
            if c == 0:
                elements.append({"from": [14, 0, 5], "to": [16, 16, 11], "faces": {f: {"texture": "#frame"} for f in
                                 ("north", "south", "east", "west", "up", "down")}})
                x1 = 14
            if c == 2:
                elements.append({"from": [0, 0, 5], "to": [2, 16, 11], "faces": {f: {"texture": "#frame"} for f in
                                 ("north", "south", "east", "west", "up", "down")}})
                x0 = 2
            if r == 2:
                elements.append({"from": [x0, 14, 5], "to": [x1, 16, 11], "faces": {f: {"texture": "#frame"} for f in
                                 ("north", "south", "up", "down", "east", "west")}})
            if r == 0:
                elements.append({"from": [x0, 0, 5], "to": [x1, 2, 11], "faces": {f: {"texture": "#frame"} for f in
                                 ("north", "south", "up", "down", "east", "west")}})
            write_json(mdir / ("open_p%d.json" % p), {
                "textures": {"frame": tex("blast_door_frame"), "particle": tex("blast_door_frame")},
                "elements": elements})
    # the sliding halves: 24 x 16 strips (row models are translated up by the renderer)
    for side, (x0, x1) in (("l", (8, 32)), ("r", (-16, 8))):
        for r in range(3):
            write_json(mdir / ("half_%s_r%d.json" % (side, r)), {
                "textures": {"front": tex("blast_door_half_%s_front_r%d" % (side, r)),
                             "back": tex("blast_door_half_%s_back_r%d" % (side, r)),
                             "edge": tex("blast_door_edge"), "particle": tex("blast_door_edge")},
                "elements": [{"from": [x0, 0, 6], "to": [x1, 16, 10], "faces": {
                    "north": {"uv": [0, 0, 16, 16], "texture": "#front"},
                    "south": {"uv": [0, 0, 16, 16], "texture": "#back"},
                    "up": {"uv": [0, 6, 16, 10], "texture": "#edge"},
                    "down": {"uv": [0, 6, 16, 10], "texture": "#edge"},
                    "east": {"uv": [6, 0, 10, 16], "texture": "#edge"},
                    "west": {"uv": [6, 0, 10, 16], "texture": "#edge"}}}]})
    # blockstate: part x facing x open x moving
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing in ("north", "east", "south", "west"):
        for moving in ("false", "true"):
            for opened in ("false", "true"):
                for p in range(9):
                    if moving == "true":
                        name = "empty"
                    else:
                        name = ("open_p%d" if opened == "true" else "closed_p%d") % p
                    v = {"model": "%s:block/blast_door/%s" % (MOD, name)}
                    if rot[facing]:
                        v["y"] = rot[facing]
                    variants["facing=%s,moving=%s,open=%s,part=%d" % (facing, moving, opened, p)] = v
    write_json(ASSETS / "blockstates/blast_door.json", {"variants": variants})
    write_json(ASSETS / "models/item/blast_door.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/infrastructure/blast_door" % MOD}})
    # loot: only the controller part (part 3) drops the door
    write_json(DATA / "loot_table/blocks/blast_door.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:blast_door" % MOD}],
                   "conditions": [
                       {"condition": "minecraft:block_state_property", "block": "%s:blast_door" % MOD,
                        "properties": {"part": "3"}},
                       {"condition": "minecraft:survives_explosion"}]}]})


def scaffolding_assets():
    save(scaffold_top(), TEX / "steel_scaffolding_top.png")
    save(scaffold_side(), TEX / "steel_scaffolding_side.png")
    posts = []
    for x0, z0 in ((0, 0), (14, 0), (0, 14), (14, 14)):
        posts.append({"from": [x0, 0, z0], "to": [x0 + 2, 14, z0 + 2], "faces": {
            f: {"texture": "#side"} for f in ("north", "south", "east", "west")}})
    top = {"from": [0, 14, 0], "to": [16, 16, 16], "faces": {
        "up": {"texture": "#top"}, "down": {"texture": "#top"},
        "north": {"texture": "#side", "uv": [0, 0, 16, 2]}, "south": {"texture": "#side", "uv": [0, 0, 16, 2]},
        "east": {"texture": "#side", "uv": [0, 0, 16, 2]}, "west": {"texture": "#side", "uv": [0, 0, 16, 2]}}}
    braces = []
    for fn, frm, to in (("north", [0, 0, 1], [16, 14, 1]), ("south", [0, 0, 15], [16, 14, 15]),
                        ("east", [15, 0, 0], [15, 14, 16]), ("west", [1, 0, 0], [1, 14, 16])):
        braces.append({"from": frm, "to": to, "faces": {fn: {"texture": "#side", "uv": [0, 0, 16, 14]}}})
    textures = {"top": tex("steel_scaffolding_top"), "side": tex("steel_scaffolding_side"),
                "particle": tex("steel_scaffolding_side")}
    stable = {"render_type": "minecraft:cutout", "textures": textures, "elements": [top] + posts + braces}
    write_json(ASSETS / "models/block/steel_scaffolding_stable.json", stable)
    ring = []
    for frm, to in (([0, 0, 0], [2, 2, 16]), ([14, 0, 0], [16, 2, 16]), ([2, 0, 0], [14, 2, 2]), ([2, 0, 14], [14, 2, 16])):
        ring.append({"from": frm, "to": to, "faces": {
            f: {"texture": "#side"} for f in ("north", "south", "east", "west", "up", "down")}})
    write_json(ASSETS / "models/block/steel_scaffolding_unstable.json", {
        "render_type": "minecraft:cutout", "textures": textures, "elements": [top] + posts + braces + ring})
    write_json(ASSETS / "blockstates/steel_scaffolding.json", {"variants": {
        "bottom=false": {"model": "%s:block/steel_scaffolding_stable" % MOD},
        "bottom=true": {"model": "%s:block/steel_scaffolding_unstable" % MOD}}})
    write_json(ASSETS / "models/item/steel_scaffolding.json", {"parent": "%s:block/steel_scaffolding_stable" % MOD})
    write_json(DATA / "loot_table/blocks/steel_scaffolding.json", self_drop("steel_scaffolding"))


def self_drop(name):
    return {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def weighbridge_assets():
    save(weigh_top(), TEX / "weighbridge_top.png")
    save(weigh_side(), TEX / "weighbridge_side.png")
    save(weigh_bottom(), TEX / "weighbridge_bottom.png")
    write_json(ASSETS / "models/block/weighbridge.json", {
        "parent": "minecraft:block/block",
        "textures": {"top": tex("weighbridge_top"), "side": tex("weighbridge_side"),
                     "bottom": tex("weighbridge_bottom"), "particle": tex("weighbridge_side")},
        "elements": [{"from": [0, 0, 0], "to": [16, 15, 16], "faces": {
            "down": {"texture": "#bottom", "cullface": "down"},
            "up": {"texture": "#top"},
            "north": {"texture": "#side", "uv": [0, 1, 16, 16], "cullface": "north"},
            "south": {"texture": "#side", "uv": [0, 1, 16, 16], "cullface": "south"},
            "west": {"texture": "#side", "uv": [0, 1, 16, 16], "cullface": "west"},
            "east": {"texture": "#side", "uv": [0, 1, 16, 16], "cullface": "east"}}}]})
    write_json(ASSETS / "blockstates/weighbridge.json", {"variants": {"": {"model": "%s:block/weighbridge" % MOD}}})
    write_json(ASSETS / "models/item/weighbridge.json", {"parent": "%s:block/weighbridge" % MOD})
    write_json(DATA / "loot_table/blocks/weighbridge.json", self_drop("weighbridge"))


if __name__ == "__main__":
    blast_door_assets()
    scaffolding_assets()
    weighbridge_assets()
