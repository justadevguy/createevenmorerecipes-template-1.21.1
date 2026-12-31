#!/usr/bin/env python3
"""Bits & Bobs chat 3: icons, textures, models, blockstates and loot of everything that is not a metal part (Pillow).

Run from the repo root:  python3 tools/smallparts/gen_smallparts_extras.py   (a rerun changes nothing; run after
`gen_smallparts_textures.py`: the keg labels are shrunk from the part icons).
  soft parts      textures/item/<soft>.png + models/item/<soft>.json (O-Ring, Grommet, Nylon Washer, Cable Tie)
  packs           textures/item/<pack>.png + models (eight packs: kind colour on the strap, grade colour on the contents)
  kegs            textures/block/bitsbobs/kegs/<id>.png (+ three tops), models/block/bitsbobs/kegs/<id>.json, models/item,
                  blockstates, loot tables (48 kegs: 22 forms x iron / steel, and the four soft parts)
  Parts Hopper    textures/block/bitsbobs/parts_hopper_{top,side,inside}.png, item icon, models (vanilla hopper parents), blockstate
  Parts Cabinet   textures/block/bitsbobs/parts_cabinet_{front,side,top}.png, models (`orientable`), blockstate, item model
Machines (Micro Moulder, Kitting Bench, Plating Barrel) are in `gen_smallparts_assets.py`.
"""
import io
import json
import math
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import forms  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
ITEM_TEX = ASSETS / "textures/item"
BLOCK_TEX = ASSETS / "textures/block/bitsbobs"

OUTLINE = (24, 22, 24)
RUBBER = [(14, 14, 16), (36, 36, 40), (60, 60, 66), (96, 96, 106), (150, 150, 162)]
CREAM = [(120, 114, 98), (176, 170, 150), (218, 212, 192), (238, 234, 218), (252, 250, 240)]
CARDBOARD = [(66, 44, 24), (118, 84, 46), (156, 116, 66), (186, 146, 88), (214, 176, 116)]
WOOD = [(52, 34, 18), (84, 56, 30), (112, 78, 42), (140, 100, 56), (166, 124, 74)]
KIND_COLOUR = {"fastener": (222, 138, 40), "bearing": (66, 134, 214), "seal": (70, 170, 92), "drive": (200, 64, 64)}


def png(im):
    buf = io.BytesIO()
    im.save(buf, format="PNG", optimize=True)
    return buf.getvalue()


def write_bytes(path, data):
    if path.exists() and path.read_bytes() == data:
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)


def write_json(path, data):
    write_bytes(path, (json.dumps(data, indent=2) + "\n").encode())


def put(im, x, y, rgb):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), tuple(rgb) + (255,))


def new(w=16, h=16):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


# ---------------------------------------------------------------- soft parts
def ring(r_out, r_in, ramp, cx=7.5, cy=7.5):
    im = new()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if r_in < d <= r_out:
                if d > r_out - 1.0 or d <= r_in + 0.9:
                    put(im, x, y, ramp[0])
                elif x + y < 14 and (x - cx) + (y - cy) < -2:
                    put(im, x, y, ramp[3])
                elif x + y > 17:
                    put(im, x, y, ramp[1])
                else:
                    put(im, x, y, ramp[2])
    return im


def o_ring():
    im = ring(6.9, 2.8, RUBBER)
    for x, y in ((4, 3), (5, 3), (3, 4), (3, 5)):
        put(im, x, y, RUBBER[4])
    return im


def grommet():
    im = ring(6.9, 2.3, RUBBER)
    for y in range(16):                                   # the groove round the waist
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 4.4 < d <= 5.3:
                put(im, x, y, RUBBER[1] if x + y > 14 else RUBBER[0])
    for x, y in ((3, 4), (4, 3), (5, 2)):
        put(im, x, y, RUBBER[4])
    return im


def nylon_washer():
    im = ring(6.4, 2.6, CREAM)
    for x, y in ((4, 3), (3, 4), (5, 3), (3, 5)):
        put(im, x, y, CREAM[4])
    return im


def cable_tie():
    im = new()
    pts = []
    for i in range(14):                                    # a loose arc from the head (lower left) to the tip (upper right)
        t = i / 13
        pts.append((2 + round(11 * t), 12 - round(9 * math.sin(t * math.pi * 0.62))))
    for i, (x, y) in enumerate(pts):
        put(im, x, y, CREAM[2] if i % 2 else CREAM[3])
        put(im, x, y + 1, CREAM[1])
        put(im, x, y - 1, CREAM[4] if i % 2 else CREAM[3]) if i > 2 else None
    for x in range(1, 5):                                  # the square head
        for y in range(11, 15):
            put(im, x, y, OUTLINE if x in (1, 4) or y in (11, 14) else CREAM[1])
    put(im, 2, 12, CREAM[0])
    put(im, 3, 12, CREAM[4])
    return im


SOFT_DRAW = {"o_ring": o_ring, "grommet": grommet, "nylon_washer": nylon_washer, "cable_tie": cable_tie}


# ---------------------------------------------------------------- packs
GRADE_METAL = {"standard": "iron", "heavy": "steel"}


def pack_icon(pack):
    metal = forms.metal_by_id(GRADE_METAL[pack["grade"]])
    ramp = metal["ramp"]
    band = KIND_COLOUR[pack["kind"]]
    im = new()
    for y in range(6, 14):                                 # the box
        for x in range(2, 14):
            edge = x in (2, 13) or y in (6, 13)
            put(im, x, y, OUTLINE if edge else CARDBOARD[1] if x > 9 or y > 11 else CARDBOARD[3] if y == 7 else CARDBOARD[2])
    for x in range(1, 15):                                 # the lid lip
        put(im, x, 5, OUTLINE)
    for x in range(2, 14):
        put(im, x, 6, CARDBOARD[4] if 2 < x < 13 else OUTLINE)
    for i, x in enumerate((3, 5, 7, 9, 11)):               # parts sticking out of the top, in the grade's metal
        top = 2 + (i * 3) % 4
        for y in range(top, 5):
            put(im, x, y, ramp[2] if y > top else ramp[4])
            put(im, x + 1, y, ramp[1])
    for y in range(6, 14):                                 # the strap in the kind's colour
        for x in (6, 7, 8):
            put(im, x, y, OUTLINE if y in (6, 13) else tuple(min(255, int(c * (1.15 if x == 6 else 0.8 if x == 8 else 1))) for c in band))
    if pack["grade"] == "heavy":                           # a second rivet-studded strap marks the heavy grade
        for y in (8, 10, 12):
            put(im, 4, y, ramp[4])
            put(im, 11, y, ramp[4])
    return im


# ---------------------------------------------------------------- kegs
def keg_side(keg):
    metal = keg["metal"] or forms.metal_by_id("iron")
    mr = metal["ramp"]
    im = new()
    for y in range(16):
        for x in range(16):
            shade = 2 if (x // 3) % 2 == 0 else 1
            if x % 3 == 2:
                shade = 0 if (x + y) % 5 else 1
            put(im, x, y, WOOD[shade + (1 if y % 7 == 3 and x % 3 == 0 else 0)])
    for y in (1, 2, 13, 14):                               # the two metal hoops
        for x in range(16):
            put(im, x, y, mr[3] if y in (1, 13) else mr[1])
    for y in range(4, 12):                                 # the paper label
        for x in range(3, 13):
            put(im, x, y, CREAM[2] if x > 3 and y > 4 else CREAM[1])
    for x in range(3, 13):
        put(im, x, 4, CREAM[3])
        put(im, x, 11, CREAM[0])
    icon_path = ITEM_TEX / (keg["part"] + ".png")
    if icon_path.exists():
        icon = Image.open(icon_path).convert("RGBA").resize((8, 8), Image.BOX)
        for y in range(8):
            for x in range(8):
                r, g, b, a = icon.getpixel((x, y))
                if a > 100:
                    put(im, 4 + x, 4 + y, (r, g, b))
    return im


def keg_top(ramp):
    im = new()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 7:
                put(im, x, y, WOOD[0])
            elif math.hypot(x - 7.5, y - 7.5) > 6.8:
                put(im, x, y, ramp[2])
            elif math.hypot(x - 7.5, y - 7.5) > 5.6:
                put(im, x, y, ramp[1])
            else:
                put(im, x, y, WOOD[2] if (x + y) % 4 else WOOD[3])
    return im


# ---------------------------------------------------------------- hopper and cabinet
STEEL = forms.metal_by_id("steel")["ramp"]
BRASS = forms.metal_by_id("brass")["ramp"]


def hopper_side():
    im = new()
    for y in range(16):
        for x in range(16):
            band = y in (0, 15) or (y in (7, 8))
            put(im, x, y, BRASS[3] if y in (7, 8) else STEEL[1] if band else STEEL[2] if x % 4 else STEEL[3])
    for x in (2, 13):
        for y in (3, 11):
            put(im, x, y, BRASS[4])
    return im


def hopper_top():
    im = new()
    for y in range(16):
        for x in range(16):
            rim = x in (0, 15) or y in (0, 15) or x in (1, 14) or y in (1, 14)
            put(im, x, y, STEEL[3] if x in (0, 15) or y in (0, 15) else STEEL[2] if rim else (22, 24, 28))
    return im


def hopper_inside():
    im = new()
    for y in range(16):
        for x in range(16):
            put(im, x, y, (30, 32, 38) if (x + y) % 3 else (22, 24, 28))
    return im


def hopper_icon():
    im = new()
    for y in range(3, 13):                                 # a funnel body narrowing to a spout
        half = 6 - (y - 3) * 0.45 if y < 10 else 2
        for x in range(16):
            if abs(x - 7.5) <= half:
                edge = abs(x - 7.5) > half - 1 or y in (3, 12)
                put(im, x, y, OUTLINE if edge else STEEL[3] if x < 7 else STEEL[2])
    for x in range(2, 14):
        put(im, x, 3, BRASS[3])
        put(im, x, 4, BRASS[2])
    for y in range(12, 15):                                # the spout
        for x in (6, 7, 8, 9):
            put(im, x, y, OUTLINE if x in (6, 9) else STEEL[2])
    return im


def cabinet_front():
    im = new()
    for y in range(16):
        for x in range(16):
            put(im, x, y, STEEL[1] if x in (0, 15) or y in (0, 15) else STEEL[2])
    for row in range(3):                                   # three drawers, each with a label slot and a handle
        y0 = 1 + row * 5
        for y in range(y0, y0 + 4):
            for x in range(2, 14):
                put(im, x, y, STEEL[0] if y in (y0, y0 + 3) or x in (2, 13) else STEEL[3] if y == y0 + 1 else STEEL[2])
        for x in range(6, 10):
            put(im, x, y0 + 2, BRASS[3])
        put(im, 3, y0 + 1, CREAM[3])
        put(im, 4, y0 + 1, CREAM[3])
    return im


def cabinet_side():
    im = new()
    for y in range(16):
        for x in range(16):
            put(im, x, y, STEEL[1] if x in (0, 15) or y in (0, 15) else STEEL[2] if x % 5 else STEEL[3])
    return im


def cabinet_top():
    im = new()
    for y in range(16):
        for x in range(16):
            put(im, x, y, STEEL[3] if x in (0, 15) or y in (0, 15) else STEEL[2])
    return im


# ---------------------------------------------------------------- main
def self_drop(block_id):
    return {"type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, block_id)}


def item_model(item_id):
    write_json(ASSETS / "models/item" / (item_id + ".json"),
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (MOD, item_id)}})


def main():
    n = 0
    for soft in forms.SOFT:
        write_bytes(ITEM_TEX / (soft["id"] + ".png"), png(SOFT_DRAW[soft["id"]]()))
        item_model(soft["id"])
        n += 1
    for pack in forms.PACKS:
        write_bytes(ITEM_TEX / (pack["id"] + ".png"), png(pack_icon(pack)))
        item_model(pack["id"])
        n += 1
    print("gen_smallparts_extras: %d item icons" % n)

    # kegs
    tops = {"iron": forms.metal_by_id("iron")["ramp"], "steel": forms.metal_by_id("steel")["ramp"], "soft": RUBBER}
    for name, ramp in tops.items():
        write_bytes(BLOCK_TEX / "kegs" / ("top_%s.png" % name), png(keg_top(ramp)))
    kegs = forms.keg_ids()
    for keg in kegs:
        kid = keg["id"]
        write_bytes(BLOCK_TEX / "kegs" / (kid + ".png"), png(keg_side(keg)))
        top = keg["metal"]["id"] if keg["metal"] else "soft"
        tex = {"side": "%s:block/bitsbobs/kegs/%s" % (MOD, kid), "top": "%s:block/bitsbobs/kegs/top_%s" % (MOD, top),
               "bottom": "%s:block/bitsbobs/kegs/top_%s" % (MOD, top), "particle": "%s:block/bitsbobs/kegs/%s" % (MOD, kid)}
        write_json(ASSETS / "models/block/bitsbobs/kegs" / (kid + ".json"), {"parent": "minecraft:block/cube_bottom_top", "textures": tex})
        write_json(ASSETS / "models/item" / (kid + ".json"), {"parent": "%s:block/bitsbobs/kegs/%s" % (MOD, kid)})
        write_json(ASSETS / "blockstates" / (kid + ".json"), {"variants": {"": {"model": "%s:block/bitsbobs/kegs/%s" % (MOD, kid)}}})
        write_json(DATA / "loot_table/blocks" / (kid + ".json"), self_drop(kid))
    print("gen_smallparts_extras: %d kegs" % len(kegs))

    # Parts Hopper
    for name, im in (("top", hopper_top()), ("side", hopper_side()), ("inside", hopper_inside())):
        write_bytes(BLOCK_TEX / ("parts_hopper_%s.png" % name), png(im))
    write_bytes(ITEM_TEX / "parts_hopper.png", png(hopper_icon()))
    item_model("parts_hopper")
    tex = {"particle": "%s:block/bitsbobs/parts_hopper_side" % MOD, "top": "%s:block/bitsbobs/parts_hopper_top" % MOD,
           "side": "%s:block/bitsbobs/parts_hopper_side" % MOD, "inside": "%s:block/bitsbobs/parts_hopper_inside" % MOD}
    write_json(ASSETS / "models/block/bitsbobs/parts_hopper.json", {"parent": "minecraft:block/hopper", "textures": tex})
    write_json(ASSETS / "models/block/bitsbobs/parts_hopper_side.json", {"parent": "minecraft:block/hopper_side", "textures": tex})
    down = {"model": MOD + ":block/bitsbobs/parts_hopper"}
    side = MOD + ":block/bitsbobs/parts_hopper_side"
    write_json(ASSETS / "blockstates/parts_hopper.json", {"variants": {
        "facing=down": down, "facing=north": {"model": side}, "facing=east": {"model": side, "y": 90},
        "facing=south": {"model": side, "y": 180}, "facing=west": {"model": side, "y": 270}}})
    write_json(DATA / "loot_table/blocks/parts_hopper.json", self_drop("parts_hopper"))

    # Parts Cabinet
    for name, im in (("front", cabinet_front()), ("side", cabinet_side()), ("top", cabinet_top())):
        write_bytes(BLOCK_TEX / ("parts_cabinet_%s.png" % name), png(im))
    write_json(ASSETS / "models/block/bitsbobs/parts_cabinet.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"front": MOD + ":block/bitsbobs/parts_cabinet_front", "side": MOD + ":block/bitsbobs/parts_cabinet_side",
                     "top": MOD + ":block/bitsbobs/parts_cabinet_top", "particle": MOD + ":block/bitsbobs/parts_cabinet_side"}})
    write_json(ASSETS / "models/item/parts_cabinet.json", {"parent": MOD + ":block/bitsbobs/parts_cabinet"})
    cab = MOD + ":block/bitsbobs/parts_cabinet"
    write_json(ASSETS / "blockstates/parts_cabinet.json", {"variants": {
        "facing=north": {"model": cab}, "facing=east": {"model": cab, "y": 90},
        "facing=south": {"model": cab, "y": 180}, "facing=west": {"model": cab, "y": 270}}})
    write_json(DATA / "loot_table/blocks/parts_cabinet.json", self_drop("parts_cabinet"))
    print("gen_smallparts_extras: hopper and cabinet written")


if __name__ == "__main__":
    main()
