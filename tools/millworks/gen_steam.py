#!/usr/bin/env python3
"""Generates the Millworks M1 Steam textures, models and blockstates. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/millworks/gen_steam.py

Blocks: vertical_boiler (Cast Iron, 1x2), steam_hammer (Cast Iron), compressed_steam_hammer (Blazesteel),
steam_turbine (Steel), compressed_steam_turbine (Blazesteel).
Output (assets/createevenmorerecipes):
    textures/block/millworks/<id>/*.png
    models/block/millworks/... (block models, and the partials the renderers draw: hammer arm/head/piston, turbine rotor)
    models/item/<id>.json, blockstates/<id>.json
Partial model ids are block/<id>/{arm,head,piston,rotor} (see SteamWorksClient); the hammer partials are written for a
hammer whose head hangs to the south.
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEXTURES = ASSETS / "textures/block"
MOD = "createevenmorerecipes"

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def palette_of(name, n=4):
    """n colours (dark to light) sampled from an existing texture of the mod."""
    img = Image.open(TEXTURES / name).convert("RGBA")
    colours = sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=lum)
    return [colours[round(i * (len(colours) - 1) / (n - 1))] for i in range(n)]


PALETTES = {
    "cast": GRAPHITE,
    "steel": palette_of("steel_casing.png"),
    "blaze": palette_of("blazesteel_sheet_block.png"),
}

ACCENT = {"cast": (0x8A, 0x4B, 0x2A), "steel": (0x4F, 0x7F, 0xA8), "blaze": (0xE0, 0x8A, 0x1E)}


# ---- Texture helpers ----------------------------------------------------------------------------------------------

def new(fill=None):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    if fill:
        img.paste(fill + (255,), (0, 0, 16, 16))
    return img


def bevel(img, pal, x0=0, y0=0, x1=16, y1=16):
    """Light top/left edge and dark bottom/right edge of a rectangle."""
    px = img.load()
    for x in range(x0, x1):
        px[x, y0] = pal[3] + (255,)
        px[x, y1 - 1] = pal[0] + (255,)
    for y in range(y0, y1):
        px[x0, y] = pal[3] + (255,)
        px[x1 - 1, y] = pal[0] + (255,)
    px[x0, y1 - 1] = pal[1] + (255,)
    px[x1 - 1, y0] = pal[1] + (255,)


def rivets(img, pal, points):
    px = img.load()
    for x, y in points:
        px[x, y] = pal[3] + (255,)
        px[x + 1, y] = pal[0] + (255,)
        px[x, y + 1] = pal[0] + (255,)


def noise(img, pal, seed, amount=3):
    """A little speckle so flat plates are not dead flat (deterministic)."""
    rng = random.Random(seed)
    px = img.load()
    for _ in range(amount * 10):
        x, y = rng.randrange(1, 15), rng.randrange(1, 15)
        if px[x, y][:3] == pal[1]:
            px[x, y] = pal[2] + (255,)


def plate(pal, seed, seams=(8,)):
    img = new(pal[1])
    noise(img, pal, seed)
    px = img.load()
    for y in seams:
        for x in range(16):
            px[x, y] = pal[0] + (255,)
            px[x, min(15, y + 1)] = pal[2] + (255,)
    bevel(img, pal)
    rivets(img, pal, [(2, 2), (12, 2), (2, 12), (12, 12)])
    return img


def save(path, img):
    out = TEXTURES / "millworks" / path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out, optimize=False)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tex(path):
    return "%s:block/millworks/%s" % (MOD, path)


# ---- Model helpers ------------------------------------------------------------------------------------------------

def box(frm, to, faces):
    """A cuboid; faces maps face -> texture key (without #); block-aligned UVs."""
    x1, y1, z1 = frm
    x2, y2, z2 = to
    auto = {
        "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
        "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
        "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1],
    }
    out = {"from": list(frm), "to": list(to), "faces": {}}
    for face, key in faces.items():
        # UVs are clamped into the 16x16 texture (elements may reach outside the block)
        uv = [min(16, max(0, round(v, 3))) for v in auto[face]]
        if uv[0] == uv[2]:
            uv = [0, uv[1], 16, uv[3]]
        if uv[1] == uv[3]:
            uv = [uv[0], 0, uv[2], 16]
        out["faces"][face] = {"uv": uv, "texture": "#" + key}
    return out


def all_faces(key, **override):
    faces = {f: key for f in ("north", "east", "south", "west", "up", "down")}
    faces.update(override)
    return faces


def block_model(textures, elements, display=None):
    model = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if display:
        model["display"] = display
    return model


def partial_model(textures, elements):
    return {"textures": textures, "elements": elements}


# ---- Vertical Boiler ----------------------------------------------------------------------------------------------

def boiler():
    pal = PALETTES["cast"]
    d = "vertical_boiler"
    # side: plate with three bands and a pressure gauge dot
    side = plate(pal, 1, seams=(5, 10))
    save(d + "/side.png", side)
    # top: the lid, with a ring where the chimney sits
    top = plate(pal, 2, seams=())
    px = top.load()
    for x in range(4, 12):
        for y in range(4, 12):
            ring = (x in (4, 11)) or (y in (4, 11))
            px[x, y] = (pal[0] if ring else pal[2]) + (255,)
    save(d + "/top.png", top)
    # chimney: vertical riveted cast iron
    chim = new(pal[1])
    px = chim.load()
    for y in range(16):
        for x in range(16):
            if x % 5 == 0:
                px[x, y] = pal[0] + (255,)
            elif x % 5 == 1:
                px[x, y] = pal[3] + (255,)
    for y in (3, 8, 13):
        for x in range(16):
            px[x, y] = pal[2] + (255,)
    save(d + "/chimney.png", chim)
    # front: fire door with a grate, unlit and lit
    for suffix, glow in (("", ((0x12, 0x10, 0x0F), (0x24, 0x1B, 0x16))), ("_lit", ((0xFF, 0x7A, 0x1A), (0xFF, 0xC8, 0x55)))):
        img = plate(pal, 3, seams=())
        px = img.load()
        for y in range(3, 12):
            for x in range(3, 13):
                px[x, y] = pal[1] + (255,)
        bevel(img, pal, 3, 3, 13, 12)
        for y in range(5, 10):
            for x in range(5, 11):
                t = (y - 5) / 4
                col = tuple(round(glow[0][i] + (glow[1][i] - glow[0][i]) * t) for i in range(3))
                px[x, y] = pal[2] + (255,) if x in (7, 9) else col + (255,)
        for x in range(4, 12, 2):  # ash vent slits
            px[x, 13] = pal[0] + (255,)
        px[11, 7] = pal[3] + (255,)  # handle
        px[11, 8] = pal[3] + (255,)
        save(d + "/front%s.png" % suffix, img)

    tx = {"particle": tex(d + "/side"), "side": tex(d + "/side"), "top": tex(d + "/top"), "chimney": tex(d + "/chimney")}
    for suffix in ("", "_lit"):
        t = dict(tx, front=tex(d + "/front" + suffix))
        faces = all_faces("side", north="front", up="top")
        if suffix:
            pass
        el = box((0, 0, 0), (16, 16, 16), faces)
        if suffix:
            el["faces"]["north"]["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        write_json(ASSETS / ("models/block/millworks/%s_lower%s.json" % (d, suffix)), block_model(t, [el]))
    upper = [box((2, 0, 2), (14, 4, 14), all_faces("side", up="top")),
             box((4, 4, 4), (12, 16, 12), all_faces("chimney", up="top", down="top")),
             box((3, 14, 3), (13, 16, 13), all_faces("chimney", up="top", down="top"))]
    write_json(ASSETS / ("models/block/millworks/%s_upper.json" % d), block_model(tx, upper))
    # inventory: both halves stacked, scaled to fit
    t = dict(tx, front=tex(d + "/front"))
    item_elements = [box((0, 0, 0), (16, 16, 16), all_faces("side", north="front", up="top"))]
    for el in upper:
        e = json.loads(json.dumps(el))
        e["from"][1] += 16
        e["to"][1] += 16
        item_elements.append(e)
    write_json(ASSETS / ("models/item/%s.json" % d), block_model(t, item_elements, {
        "gui": {"rotation": [30, 225, 0], "translation": [0, -2, 0], "scale": [0.36, 0.36, 0.36]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, -2, 0], "scale": [0.3, 0.3, 0.3]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.25, 0.25, 0.25]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.3, 0.3, 0.3]},
    }))
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for half in ("lower", "upper"):
            for lit in ("false", "true"):
                name = "%s_%s%s" % (d, half, "_lit" if lit == "true" and half == "lower" else "")
                v = {"model": "%s:block/millworks/%s" % (MOD, name)}
                if y:
                    v["y"] = y
                variants["facing=%s,half=%s,lit=%s" % (facing, half, lit)] = v
    write_json(ASSETS / ("blockstates/%s.json" % d), {"variants": variants})


# ---- Steam Hammer -------------------------------------------------------------------------------------------------

def hammer(bid, kind):
    pal = PALETTES[kind]
    accent = ACCENT[kind]
    d = bid
    casing = plate(pal, 11 if kind == "cast" else 12, seams=(7,))
    save(d + "/casing.png", casing)
    # head: heavy block with a hazard-coloured band
    head = new(pal[2])
    px = head.load()
    for y in range(16):
        for x in range(16):
            if 5 <= y <= 9 and (x + y) % 4 < 2:
                px[x, y] = accent + (255,)
    bevel(head, pal)
    save(d + "/head.png", head)
    rod = new(pal[3])
    px = rod.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = pal[3 if x % 4 < 2 else 2] + (255,)
    save(d + "/rod.png", rod)

    tx = {"particle": tex(d + "/casing"), "casing": tex(d + "/casing"), "head": tex(d + "/head"), "rod": tex(d + "/rod")}
    # block: housing against the tank (support on the south for facing north) and the arm base reaching out
    elements = [box((2, 1, 8), (14, 15, 16), all_faces("casing")), box((5, 11, 0), (11, 16, 8), all_faces("casing")),
                box((4, 4, 5), (12, 12, 8), all_faces("casing"))]
    write_json(ASSETS / ("models/block/millworks/%s.json" % d), block_model(tx, elements))
    # partials (head to the south): arm over the head's block, head plate, piston rod
    write_json(ASSETS / ("models/block/%s/arm.json" % d), partial_model(tx, [box((5, 12, 16), (11, 16, 28), all_faces("casing"))]))
    write_json(ASSETS / ("models/block/%s/head.json" % d), partial_model(tx, [
        box((4, 8, 20), (12, 12, 28), all_faces("head")), box((6, 12, 22), (10, 13, 26), all_faces("rod"))]))
    write_json(ASSETS / ("models/block/%s/piston.json" % d), partial_model(tx, [box((7, 0, 23), (9, 16, 25), all_faces("rod"))]))
    # inventory: the block plus the arm and head to its north
    item = elements + [box((5, 12, -12), (11, 16, 0), all_faces("casing")), box((4, 8, -12), (12, 12, -4), all_faces("head")),
                       box((7, 12, -9), (9, 13, -7), all_faces("rod"))]
    write_json(ASSETS / ("models/item/%s.json" % d), block_model(tx, item, {
        "gui": {"rotation": [30, 135, 0], "translation": [0, 0, 0], "scale": [0.55, 0.55, 0.55]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.35, 0.35, 0.35]},
        "fixed": {"rotation": [0, 90, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    }))
    variants = {}
    # walls only (the block cannot be placed any other way), but every FACE value maps somewhere
    for face in ("wall", "floor", "ceiling"):
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            v = {"model": "%s:block/millworks/%s" % (MOD, d)}
            if y:
                v["y"] = y
            variants["face=%s,facing=%s" % (face, facing)] = v
    write_json(ASSETS / ("blockstates/%s.json" % d), {"variants": variants})


# ---- Steam Turbine ------------------------------------------------------------------------------------------------

def turbine(bid, kind):
    pal = PALETTES[kind]
    accent = ACCENT[kind]
    d = bid
    side = plate(pal, 21 if kind == "steel" else 22, seams=(7,))
    save(d + "/casing.png", side)
    # housing: ribbed drum
    housing = new(pal[2])
    px = housing.load()
    for y in range(16):
        for x in range(16):
            if y % 4 == 0:
                px[x, y] = pal[0] + (255,)
            elif y % 4 == 1:
                px[x, y] = pal[3] + (255,)
    save(d + "/housing.png", housing)
    # rotor: blades with a lit leading edge and the accent on the hub
    rotor = new(pal[2])
    px = rotor.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = pal[2 if (x + y) % 6 < 3 else 1] + (255,)
    for x in range(16):
        px[x, 0] = pal[3] + (255,)
        px[x, 15] = pal[0] + (255,)
    for y in range(6, 10):
        for x in range(6, 10):
            px[x, y] = accent + (255,)
    save(d + "/rotor.png", rotor)

    tx = {"particle": tex(d + "/casing"), "casing": tex(d + "/casing"), "housing": tex(d + "/housing"), "rotor": tex(d + "/rotor")}
    # block (shaft pointing up, mounted on the bottom)
    body = [box((1, 0, 1), (15, 8, 15), all_faces("casing")), box((3, 8, 3), (13, 12, 13), all_faces("housing", down="casing", up="casing"))]
    write_json(ASSETS / ("models/block/millworks/%s.json" % d), block_model(tx, body))
    # rotor partial (Y-aligned, spun by Create's rotating visual): hub/shaft stub and two crossed blades above the housing
    rot = [box((6, 12, 6), (10, 16, 10), all_faces("rotor")), box((3, 12.5, 7.5), (13, 14.5, 8.5), all_faces("rotor")),
           box((7.5, 12.5, 3), (8.5, 14.5, 13), all_faces("rotor"))]
    write_json(ASSETS / ("models/block/%s/rotor.json" % d), partial_model(tx, rot))
    write_json(ASSETS / ("models/item/%s.json" % d), block_model(tx, body + rot, {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]},
    }))
    variants = {}
    for facing, fy in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        variants["face=floor,facing=%s" % facing] = {"model": "%s:block/millworks/%s" % (MOD, d), **({"y": fy} if fy else {})}
        variants["face=wall,facing=%s" % facing] = {"model": "%s:block/millworks/%s" % (MOD, d), "x": 90, **({"y": fy} if fy else {})}
    for facing, cy in (("north", 180), ("east", 270), ("south", 0), ("west", 90)):
        variants["face=ceiling,facing=%s" % facing] = {"model": "%s:block/millworks/%s" % (MOD, d), "x": 180, **({"y": cy} if cy else {})}
    write_json(ASSETS / ("blockstates/%s.json" % d), {"variants": variants})


def main():
    boiler()
    hammer("steam_hammer", "cast")
    hammer("compressed_steam_hammer", "blaze")
    turbine("steam_turbine", "steel")
    turbine("compressed_steam_turbine", "blaze")


if __name__ == "__main__":
    main()
