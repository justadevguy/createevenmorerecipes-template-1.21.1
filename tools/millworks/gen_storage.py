#!/usr/bin/env python3
"""Millworks M8 Storage: textures, models, blockstates, item models, loot tables and recipes of the Strongbox, the
Shipping Container (bare + 16 painted colours), the Pallet Rack and the Postbox. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/millworks/gen_storage.py

Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/millworks/{strongbox,shipping_container,<colour>_shipping_container}_{front,side,top}.png,
    textures/block/millworks/pallet_rack.png, postbox_{body,front,cap}.png
    models/block/millworks/<id>.json, models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json
    recipe/crafting/millworks/{strongbox,shipping_container,pallet_rack,postbox}.json,
    recipe/crafting/millworks/container/<colour>_shipping_container.json,
    recipe/splashing/millworks/<colour>_shipping_container.json
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block/millworks"
MOD = "createevenmorerecipes"

# Steel ramp (the Industry steel palette) and Cast Iron graphite.
S0, S1, S2, S3, S4 = (0x20, 0x22, 0x26), (0x35, 0x39, 0x3F), (0x45, 0x4A, 0x52), (0x83, 0x8D, 0x9C), (0x9A, 0xA6, 0xB8)
C0, C1, C2, C3 = (0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)
STEEL_BODY = (0x6E, 0x78, 0x88)

COLOURS = {
    "white": (0xF9, 0xFF, 0xFE), "orange": (0xF9, 0x80, 0x1D), "magenta": (0xC7, 0x4E, 0xBD),
    "light_blue": (0x3A, 0xB3, 0xDA), "yellow": (0xFE, 0xD8, 0x3D), "lime": (0x80, 0xC7, 0x1F),
    "pink": (0xF3, 0x8B, 0xAA), "gray": (0x47, 0x4F, 0x52), "light_gray": (0x9D, 0x9D, 0x97),
    "cyan": (0x16, 0x9C, 0x9C), "purple": (0x89, 0x32, 0xB8), "blue": (0x3C, 0x44, 0xAA),
    "brown": (0x83, 0x54, 0x32), "green": (0x5E, 0x7C, 0x16), "red": (0xB0, 0x2E, 0x26), "black": (0x1D, 0x1D, 0x21),
}
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}


def mix(a, b, t):
    return tuple(max(0, min(255, round(a[i] + (b[i] - a[i]) * t))) for i in range(3))


def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


def save(img, name):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def frame(img, edge, hi, lo):
    """A 1px frame with a light top/left and a dark bottom/right edge."""
    for i in range(16):
        img.putpixel((i, 0), hi)
        img.putpixel((0, i), hi)
        img.putpixel((i, 15), lo)
        img.putpixel((15, i), lo)
    for i in range(1, 15):
        img.putpixel((i, 1), edge)
        img.putpixel((i, 14), edge)
        img.putpixel((1, i), edge)
        img.putpixel((14, i), edge)


def rivets(img, pts, col, dark):
    for x, y in pts:
        img.putpixel((x, y), col)
        img.putpixel((x + 1, y + 1), dark)


# ---- Shipping Container -----------------------------------------------------------------------------------------

CORR = [1.14, 1.0, 0.82, 1.0]


def container_textures(prefix, body):
    rng = random.Random(sum(map(ord, prefix)))
    rim, hi, lo = S2, S3, S1

    def corrugated(horizontal=False):
        img = Image.new("RGB", (16, 16))
        for x in range(16):
            for y in range(16):
                k = (y if horizontal else x) % 4
                n = 1 + (rng.random() - 0.5) * 0.06
                img.putpixel((x, y), shade(body, CORR[k] * n))
        return img

    side = corrugated()
    frame(side, rim, hi, lo)
    rivets(side, [(2, 2), (12, 2), (2, 12), (12, 12)], S4, S0)
    save(side, prefix + "_side")

    top = corrugated(True)
    frame(top, rim, hi, lo)
    save(top, prefix + "_top")

    front = corrugated()
    frame(front, rim, hi, lo)
    # Door seam and the two locking rods with handles.
    for y in range(2, 14):
        front.putpixel((7, y), shade(body, 0.55))
        front.putpixel((8, y), shade(body, 0.55))
        for x in (3, 12):
            front.putpixel((x, y), S3)
            front.putpixel((x + 1, y), S1)
    for x, y in ((3, 6), (3, 9), (12, 6), (12, 9)):
        front.putpixel((x, y), S4)
        front.putpixel((x + 1, y), S0)
    front.putpixel((6, 8), S4)
    front.putpixel((9, 8), S4)
    save(front, prefix + "_front")


# ---- Strongbox ----------------------------------------------------------------------------------------------------

def strongbox_textures():
    rng = random.Random(11)

    def plate():
        img = Image.new("RGB", (16, 16))
        for x in range(16):
            for y in range(16):
                img.putpixel((x, y), mix(C1, C2, rng.random() * 0.45))
        frame(img, C1, C3, C0)
        return img

    side = plate()
    rivets(side, [(2, 2), (12, 2), (2, 12), (12, 12)], C3, C0)
    save(side, "strongbox_side")
    top = plate()
    for i in range(3, 13):
        top.putpixel((i, 3), C0)
        top.putpixel((i, 12), C0)
        top.putpixel((3, i), C0)
        top.putpixel((12, i), C0)
    save(top, "strongbox_top")
    front = plate()
    # Combination dial, a keyhole under it and two hinges on the left.
    cx, cy, r = 8, 6, 3
    for x in range(16):
        for y in range(16):
            d2 = (x - cx) ** 2 + (y - cy) ** 2
            if d2 <= r * r:
                front.putpixel((x, y), C3 if d2 > 4 else C2)
    front.putpixel((cx, cy - 2), C0)
    front.putpixel((cx + 1, cy), C0)
    front.putpixel((8, 10), C0)
    front.putpixel((8, 11), C0)
    front.putpixel((7, 10), C0)
    front.putpixel((9, 10), C0)
    for y in (3, 11):
        for x in (2, 3):
            front.putpixel((x, y), C0)
            front.putpixel((x, y + 1), C3)
    rivets(front, [(12, 2), (12, 12)], C3, C0)
    save(front, "strongbox_front")


# ---- Pallet Rack, Postbox -----------------------------------------------------------------------------------------

def rack_texture():
    rng = random.Random(23)
    img = Image.new("RGB", (16, 16))
    for x in range(16):
        streak = rng.random()
        for y in range(16):
            img.putpixel((x, y), mix(S2, S3, streak * 0.4 + rng.random() * 0.12))
    frame(img, S2, S4, S1)
    save(img, "pallet_rack")


def postbox_textures():
    red, red_hi, red_lo = (0xB3, 0x1B, 0x1B), (0xD2, 0x2F, 0x2A), (0x80, 0x10, 0x14)
    for name in ("body", "front"):
        img = Image.new("RGB", (16, 16))
        for x in range(16):
            band = 0.12 * (1 if x % 8 < 3 else (-1 if x % 8 > 5 else 0))
            for y in range(16):
                img.putpixel((x, y), shade(red, 1 + band))
        for y in range(16):
            img.putpixel((0, y), red_hi)
            img.putpixel((15, y), red_lo)
        if name == "front":
            for x in range(3, 13):  # the letter slot
                img.putpixel((x, 4), (0x10, 0x08, 0x08))
                img.putpixel((x, 5), (0x10, 0x08, 0x08))
                img.putpixel((x, 6), red_lo)
            for x in range(4, 12):  # a plaque
                img.putpixel((x, 10), C3)
                img.putpixel((x, 11), C2)
                img.putpixel((x, 12), C2)
                img.putpixel((x, 13), C1)
        save(img, "postbox_" + name)
    rng = random.Random(31)
    cap = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            cap.putpixel((x, y), mix(C1, C2, rng.random() * 0.4))
    frame(cap, C1, C3, C0)
    save(cap, "postbox_cap")


# ---- Models, blockstates, loot, recipes --------------------------------------------------------------------------

def wjson(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def box(frm, to, tex, faces=("north", "east", "south", "west", "up", "down")):
    x1, y1, z1 = frm
    x2, y2, z2 = to
    auto = {
        "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
        "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
        "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1],
    }
    out = {"from": list(frm), "to": list(to), "faces": {}}
    for f in faces:
        t = tex[f] if isinstance(tex, dict) else tex
        out["faces"][f] = {"uv": auto[f], "texture": t}
    return out


def blockstate(bid):
    wjson(ASSETS / "blockstates" / (bid + ".json"), {"variants": {
        "facing=%s" % f: ({"model": "%s:block/millworks/%s" % (MOD, bid)} if y == 0 else
                          {"model": "%s:block/millworks/%s" % (MOD, bid), "y": y}) for f, y in FACINGS.items()}})


def item_model(bid):
    wjson(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:block/millworks/%s" % (MOD, bid)})


def loot(bid, include=None):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}
    if include:
        entry["functions"] = [{"function": "minecraft:copy_components", "source": "block_entity", "include": include}]
    wjson(DATA / "loot_table/blocks" / (bid + ".json"), {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def orientable(bid, prefix):
    wjson(ASSETS / "models/block/millworks" / (bid + ".json"), {
        "parent": "minecraft:block/orientable",
        "textures": {"top": "%s:block/millworks/%s_top" % (MOD, prefix), "front": "%s:block/millworks/%s_front" % (MOD, prefix),
                     "side": "%s:block/millworks/%s_side" % (MOD, prefix)}})
    blockstate(bid)
    item_model(bid)


def shaped(path, pattern, key, result, count=1):
    wjson(DATA / "recipe" / path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
                                     "result": {"count": count, "id": "%s:%s" % (MOD, result)} if count > 1 else
                                     {"id": "%s:%s" % (MOD, result)}})


def main():
    strongbox_textures()
    container_textures("shipping_container", STEEL_BODY)
    for c, rgb in COLOURS.items():
        container_textures(c + "_shipping_container", mix(shade(rgb, 0.92), STEEL_BODY, 0.08))
    rack_texture()
    postbox_textures()

    # Strongbox and containers: orientable cubes.
    orientable("strongbox", "strongbox")
    loot("strongbox", ["minecraft:container", "minecraft:custom_data"])
    orientable("shipping_container", "shipping_container")
    loot("shipping_container")
    for c in COLOURS:
        bid = c + "_shipping_container"
        orientable(bid, bid)
        loot(bid)

    # Pallet Rack: four posts and three boards.
    t = "#0"
    elems = [box((0, 0, 0), (16, 1, 16), t), box((0, 7, 0), (16, 8, 16), t), box((0, 15, 0), (16, 16, 16), t)]
    for x, z in ((0, 0), (15, 0), (0, 15), (15, 15)):
        elems.append(box((x, 1, z), (x + 1, 15, z + 1), t))
    wjson(ASSETS / "models/block/millworks/pallet_rack.json", {
        "textures": {"0": "%s:block/millworks/pallet_rack" % MOD, "particle": "%s:block/millworks/pallet_rack" % MOD},
        "elements": elems})
    blockstate("pallet_rack")
    item_model("pallet_rack")
    loot("pallet_rack")

    # Postbox: a stout red pillar with a Cast Iron cap and base.
    body = {f: "#body" for f in ("north", "east", "south", "west", "up", "down")}
    body["north"] = "#front"
    wjson(ASSETS / "models/block/millworks/postbox.json", {
        "textures": {"body": "%s:block/millworks/postbox_body" % MOD, "front": "%s:block/millworks/postbox_front" % MOD,
                     "cap": "%s:block/millworks/postbox_cap" % MOD, "particle": "%s:block/millworks/postbox_body" % MOD},
        "elements": [box((3, 2, 3), (13, 12, 13), body), box((2, 0, 2), (14, 2, 14), "#cap"),
                     box((2, 12, 2), (14, 14, 14), "#cap"), box((4, 14, 4), (12, 16, 12), "#cap")]})
    blockstate("postbox")
    item_model("postbox")
    loot("postbox", ["minecraft:custom_name"])

    # Recipes.
    shaped("crafting/millworks/strongbox.json", ["CCC", "CHC", "CTC"], {
        "C": {"tag": "createevenmorerecipes:gated/plates/cast_iron"}, "H": {"item": "minecraft:chest"}, "T": {"item": "minecraft:tripwire_hook"}}, "strongbox")
    shaped("crafting/millworks/shipping_container.json", ["SSS", "SBS", "SSS"], {
        "S": {"tag": "createevenmorerecipes:gated/plates/steel"}, "B": {"item": "minecraft:barrel"}}, "shipping_container")
    shaped("crafting/millworks/pallet_rack.json", ["S S", "SPS", "S S"], {
        "S": {"tag": "createevenmorerecipes:gated/plates/steel"}, "P": {"tag": "minecraft:wooden_slabs"}}, "pallet_rack", 2)
    shaped("crafting/millworks/postbox.json", ["CCC", "CHC", "CRC"], {
        "C": {"tag": "createevenmorerecipes:gated/plates/cast_iron"}, "H": {"item": "minecraft:chest"}, "R": {"item": "minecraft:red_dye"}}, "postbox")
    for c in COLOURS:
        bid = c + "_shipping_container"
        wjson(DATA / "recipe/crafting/millworks/container" / (bid + ".json"), {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [{"item": "%s:shipping_container" % MOD}, {"tag": "c:dyes/" + c}],
            "result": {"id": "%s:%s" % (MOD, bid)}})
        wjson(DATA / "recipe/splashing/millworks" / (bid + ".json"), {
            "type": "create:splashing", "ingredients": [{"item": "%s:%s" % (MOD, bid)}],
            "results": [{"id": "%s:shipping_container" % MOD}]})


if __name__ == "__main__":
    main()
