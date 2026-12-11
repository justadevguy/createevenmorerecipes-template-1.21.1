#!/usr/bin/env python3
"""Generates the Foundry update's F4 decor assets: textures, models, blockstates, item models and loot tables.

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_foundry_decor.py [path/to/minecraft_client.jar]

Blocks (all drop themselves): cast_iron_bars, cast_iron_fence, cast_iron_lamp_post, cast_iron_manhole_cover,
cast_iron_wall_radiator, slag_wool. Item: cast_iron_skillet.

Textures (graphite ramp #1E1F22 > #3B3D42 > #55585E > #7A7E86 from gen_material_textures.py):
  block/cast_iron_bars          two 2 px bars on transparency (columns 7-8, which is all the vanilla models show)
  block/cast_iron_fence         riveted graphite plate
  block/cast_iron_lamp_post     shaft and base plate, banded
  block/cast_iron_lamp_post_lamp warm yellow glowing lamp panes
  block/cast_iron_manhole_cover a round cover with a ring groove and cross ribs
  block/cast_iron_wall_radiator      vertical fins
  block/slag_wool               vanilla white wool's luminance on the slag ramp #5A524C > #9A9088
  item/cast_iron_skillet        a pan with its handle to the lower left

Models reuse the vanilla iron bars, fence and trapdoor models with our textures, so the blockstates are vanilla's
multipart / variant patterns. The lamp post (blockstate `part`: single / bottom / middle / top) and the radiator
(`facing`) have their own element models. Everything is deterministic: a rerun leaves git status clean.
"""

import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_material_textures as gm  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
TEX = gm.TEX
MOD = "createevenmorerecipes"

GRAPHITE = gm.GRAPHITE
SLAG_WOOL = gm.evenly("#5A524C", "#7A716A", "#9A9088")
LAMP = gm.evenly("#C98A1E", "#F2B63A", "#FFE27A", "#FFF5C2")

ramp_colour, noise, blank, put = gm.ramp_colour, gm.noise, gm.blank, gm.put


def g(t):
    return ramp_colour(GRAPHITE, t)


def save_tex(img, rel):
    path = TEX / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def write_json(rel, obj):
    path = ASSETS / rel if not rel.startswith("data/") else DATA / rel[len("data/"):]
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


# ---------------------------------------------------------------------------------------------------------------
# Textures
# ---------------------------------------------------------------------------------------------------------------

def bars():
    """Two bars, columns 7 (lit) and 8 (shadow), with rivet rows and darker ends."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in (7, 8):
            t = 0.62 if x == 7 else 0.28
            t += (noise(x, y, 11) - 0.5) * 0.14
            if y in (3, 12):
                t += 0.22
            if y in (0, 15):
                t -= 0.12
            put(px, x, y, g(t))
    return img


def fence():
    """A riveted plate: bevelled edge (lit top/left, dark bottom/right), rivets, a faint horizontal seam."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.42 + (noise(x, y, 21) - 0.5) * 0.12
            if x == 0 or y == 0:
                t = 0.72
            elif x == 15 or y == 15:
                t = 0.1
            elif y in (7, 8):
                t = 0.3 if y == 7 else 0.55
            if (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12), (7, 3), (8, 12)):
                t = 0.8
            put(px, x, y, g(t))
    return img


def lamp_post():
    """Shaft and plates: cylindrical shading across x (lit left of centre), rings at rows 0, 7-8 and 15."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            u = abs(x - 6.0) / 8.0
            t = 0.7 - 0.5 * min(1.0, u) if x < 6 else 0.7 - 0.55 * min(1.0, (x - 6) / 9.0)
            t += (noise(x, y, 31) - 0.5) * 0.1
            if y in (0, 15):
                t -= 0.2
            elif y in (7, 8):
                t += 0.12 if y == 7 else -0.12
            put(px, x, y, g(t))
    return img


def lamp():
    """Glowing panes: a hot centre fading to amber at the edges, four panes divided by an amber frame."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5
            t = 1.0 - d * 0.75 + (noise(x, y, 41) - 0.5) * 0.08
            if x in (7, 8) or y in (7, 8):
                t -= 0.28
            if x in (0, 15) or y in (0, 15):
                t = 0.05
            put(px, x, y, ramp_colour(LAMP, t))
    return img


def manhole():
    """A round cover: dark corners, a groove ring, cross ribs, a hash of noise; four rivets."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            d = (dx * dx + dy * dy) ** 0.5
            t = 0.45 + (noise(x, y, 51) - 0.5) * 0.1
            if d > 7.6:
                t = 0.12
            elif d > 6.6:
                t = 0.7 if (dx + dy) < 0 else 0.2          # bevelled rim, lit top-left
            elif 5.4 < d <= 6.2:
                t = 0.18                                    # groove
            elif abs(dx) < 1.0 or abs(dy) < 1.0:
                t = 0.62 if (dx < 0 or dy < 0) else 0.32    # cross ribs
            elif (x + y) % 4 == 0:
                t -= 0.08
            if (abs(dx), abs(dy)) in ((3.5, 3.5),):
                t = 0.85
            put(px, x, y, g(t))
    return img


def radiator():
    """Vertical fins, 2 px wide with a 1 px gap from x=1 (lit px, shaded px, dark gap); ends dark."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            k = x % 3
            t = 0.72 if k == 1 else 0.45 if k == 2 else 0.12
            t += (noise(x, y, 61) - 0.5) * 0.1
            if y in (0, 15):
                t -= 0.15
            elif y in (1, 14):
                t += 0.1
            put(px, x, y, g(t))
    return img


def slag_wool(wool):
    return gm.recolour(wool, SLAG_WOOL)


def skillet():
    """A pan: a 9 px disc at the top right (dark cooking surface, lit rim), a 2 px handle running to the lower left."""
    img = blank()
    px = img.load()
    cx, cy = 10.0, 5.5
    # handle: segment from (7.0, 8.5) to (1.5, 14.5)
    ax, ay, bx, by = 7.0, 8.5, 1.5, 14.5
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            d = (dx * dx + dy * dy) ** 0.5
            if d <= 5.0:
                if d > 4.0:
                    t = 0.78 if (dx + dy) < 0 else 0.42       # rim: lit top-left
                else:
                    t = 0.16 + (noise(x, y, 71) - 0.5) * 0.1  # the dark inside
                    if (dx + dy) < -3:
                        t += 0.08
                put(px, x, y, g(t))
                continue
            # distance to the handle segment
            vx, vy = bx - ax, by - ay
            s = max(0.0, min(1.0, ((x - ax) * vx + (y - ay) * vy) / (vx * vx + vy * vy)))
            px_, py_ = ax + vx * s, ay + vy * s
            hd = ((x - px_) ** 2 + (y - py_) ** 2) ** 0.5
            if hd <= 1.15:
                t = 0.62 if (x - px_) + (y - py_) < 0 else 0.3
                t += (noise(x, y, 72) - 0.5) * 0.1
                if (x, y) == (2, 14):
                    t = 0.05                                      # the hanging hole
                put(px, x, y, g(t))
    return img


# ---------------------------------------------------------------------------------------------------------------
# Models, blockstates, item models, loot tables
# ---------------------------------------------------------------------------------------------------------------

def tex(name):
    return "%s:block/%s" % (MOD, name)


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def box(frm, to, texture="#post", faces=None):
    return {"from": frm, "to": to,
            "faces": {f: {"texture": texture} for f in (faces or ("down", "up", "north", "south", "west", "east"))}}


def lamp_models():
    base = box([4, 0, 4], [12, 2, 12])
    plate = box([4, 10, 4], [12, 11, 12])
    lamp_box = box([4, 11, 4], [12, 15, 12], "#lamp")
    cap = box([3, 15, 3], [13, 16, 13])

    def shaft(y0, y1):
        return box([6, y0, 6], [10, y1, 10])

    parts = {
        "single": [base, shaft(2, 10), plate, lamp_box, cap],
        "bottom": [base, shaft(2, 16)],
        "middle": [shaft(0, 16)],
        "top": [shaft(0, 10), plate, lamp_box, cap],
    }
    for part, elements in parts.items():
        write_json("models/block/cast_iron_lamp_post_%s.json" % part, {
            "render_type": "minecraft:cutout",
            "textures": {"particle": tex("cast_iron_lamp_post"), "post": tex("cast_iron_lamp_post"),
                         "lamp": tex("cast_iron_lamp_post_lamp")},
            "elements": elements,
        })
    write_json("blockstates/cast_iron_lamp_post.json", {"variants": {
        "part=%s" % part: {"model": "%s:block/cast_iron_lamp_post_%s" % (MOD, part)} for part in parts}})
    write_json("models/item/cast_iron_lamp_post.json", {
        "parent": "%s:block/cast_iron_lamp_post_single" % MOD,
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.7, 0.7, 0.7]},
            "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.55, 0.55, 0.55]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
        },
    })


def radiator_models():
    t = "#texture"
    elements = [
        {"from": [1, 1, 14], "to": [15, 15, 16], "faces": {f: {"texture": t} for f in ("down", "up", "north", "south", "west", "east")}},
        # header pipes along the top and bottom
        {"from": [1, 13, 9], "to": [15, 15, 14], "faces": {f: {"texture": t} for f in ("down", "up", "north", "south", "west", "east")}},
        {"from": [1, 1, 9], "to": [15, 3, 14], "faces": {f: {"texture": t} for f in ("down", "up", "north", "south", "west", "east")}},
    ]
    for x in (1, 4, 7, 10, 13):
        elements.append({"from": [x, 3, 9], "to": [x + 2, 13, 14],
                         "faces": {f: {"texture": t} for f in ("up", "down", "north", "south", "west", "east")}})
    write_json("models/block/cast_iron_wall_radiator.json", {
        "render_type": "minecraft:cutout",
        "textures": {"particle": tex("cast_iron_wall_radiator"), "texture": tex("cast_iron_wall_radiator")},
        "elements": elements,
    })
    write_json("blockstates/cast_iron_wall_radiator.json", {"variants": {
        "facing=%s" % f: ({"model": "%s:block/cast_iron_wall_radiator" % MOD} | ({"y": y} if y else {}))
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write_json("models/item/cast_iron_wall_radiator.json", {
        "parent": "%s:block/cast_iron_wall_radiator" % MOD,
        "display": {
            "gui": {"rotation": [30, 45, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
        },
    })


def bars_models():
    mods = ("post", "post_ends", "side", "side_alt", "cap", "cap_alt")
    t = tex("cast_iron_bars")
    for m in mods:
        write_json("models/block/cast_iron_bars_%s.json" % m, {
            "parent": "minecraft:block/iron_bars_%s" % m,
            "render_type": "minecraft:cutout_mipped",
            "textures": {"particle": t, "bars": t, "edge": t},
        })

    def part(model, when=None, y=0):
        apply = {"model": "%s:block/cast_iron_bars_%s" % (MOD, model)}
        if y:
            apply["y"] = y
        entry = {"apply": apply}
        if when:
            entry["when"] = when
        return entry

    n, e, s, w = "north", "east", "south", "west"
    multipart = [
        part("post_ends"),
        part("post", {e: "false", n: "false", s: "false", w: "false"}),
        part("cap", {e: "false", n: "true", s: "false", w: "false"}),
        part("cap", {e: "true", n: "false", s: "false", w: "false"}, 90),
        part("cap_alt", {e: "false", n: "false", s: "true", w: "false"}),
        part("cap_alt", {e: "false", n: "false", s: "false", w: "true"}, 90),
        part("side", {n: "true"}),
        part("side", {e: "true"}, 90),
        part("side_alt", {s: "true"}),
        part("side_alt", {w: "true"}, 90),
    ]
    write_json("blockstates/cast_iron_bars.json", {"multipart": multipart})
    write_json("models/item/cast_iron_bars.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": t}})


def fence_models():
    t = tex("cast_iron_fence")
    for m in ("post", "side", "inventory"):
        write_json("models/block/cast_iron_fence_%s.json" % m, {
            "parent": "minecraft:block/fence_%s" % m, "textures": {"texture": t}})
    multipart = [{"apply": {"model": "%s:block/cast_iron_fence_post" % MOD}}]
    for key, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        apply = {"model": "%s:block/cast_iron_fence_side" % MOD, "uvlock": True}
        if y:
            apply["y"] = y
        multipart.append({"apply": apply, "when": {key: "true"}})
    write_json("blockstates/cast_iron_fence.json", {"multipart": multipart})
    write_json("models/item/cast_iron_fence.json", {"parent": "%s:block/cast_iron_fence_inventory" % MOD})


def manhole_models():
    t = tex("cast_iron_manhole_cover")
    for m in ("bottom", "top", "open"):
        write_json("models/block/cast_iron_manhole_cover_%s.json" % m, {
            "parent": "minecraft:block/template_trapdoor_%s" % m, "textures": {"texture": t}})
    variants = {}
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for facing, y in rot.items():
        for half in ("bottom", "top"):
            variants["facing=%s,half=%s,open=false" % (facing, half)] = {
                "model": "%s:block/cast_iron_manhole_cover_%s" % (MOD, half)}
            opened = {"model": "%s:block/cast_iron_manhole_cover_open" % MOD}
            if y:
                opened["y"] = y
            variants["facing=%s,half=%s,open=true" % (facing, half)] = opened
    write_json("blockstates/cast_iron_manhole_cover.json", {"variants": variants})
    write_json("models/item/cast_iron_manhole_cover.json", {
        "parent": "%s:block/cast_iron_manhole_cover_bottom" % MOD})


def slag_wool_models():
    t = tex("slag_wool")
    write_json("models/block/slag_wool.json", {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
    write_json("blockstates/slag_wool.json", {"variants": {"": {"model": "%s:block/slag_wool" % MOD}}})
    write_json("models/item/slag_wool.json", {"parent": "%s:block/slag_wool" % MOD})


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else gm.CLIENT_JAR
    with zipfile.ZipFile(jar) as z:
        wool = Image.open(io.BytesIO(z.read("assets/minecraft/textures/block/white_wool.png"))).convert("RGBA")

    save_tex(bars(), "block/cast_iron_bars.png")
    save_tex(fence(), "block/cast_iron_fence.png")
    save_tex(lamp_post(), "block/cast_iron_lamp_post.png")
    save_tex(lamp(), "block/cast_iron_lamp_post_lamp.png")
    save_tex(manhole(), "block/cast_iron_manhole_cover.png")
    save_tex(radiator(), "block/cast_iron_wall_radiator.png")
    save_tex(slag_wool(wool), "block/slag_wool.png")
    save_tex(skillet(), "item/cast_iron_skillet.png")

    bars_models()
    fence_models()
    lamp_models()
    manhole_models()
    radiator_models()
    slag_wool_models()
    write_json("models/item/cast_iron_skillet.json", {
        "parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/cast_iron_skillet" % MOD}})
    for block_id in ("cast_iron_bars", "cast_iron_fence", "cast_iron_lamp_post", "cast_iron_manhole_cover",
                     "cast_iron_wall_radiator", "slag_wool"):
        write_json("data/loot_table/blocks/%s.json" % block_id, loot(block_id))


if __name__ == "__main__":
    main()
