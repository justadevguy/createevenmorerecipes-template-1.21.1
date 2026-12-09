#!/usr/bin/env python3
"""Generates the Millworks M9 (Instruments) textures, models, blockstates, loot tables and crafting recipes. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/millworks/gen_instruments.py

Blocks: tower_clock, engine_order_telegraph, weather_vane, anemometer, barometer, feeding_trough, bronze_handwheel.
Output:
    assets/createevenmorerecipes/textures/block/millworks/instruments/*.png
    assets/createevenmorerecipes/models/block/millworks/instruments/*.json   (static models and the moving partials)
    assets/createevenmorerecipes/models/item/<id>.json, blockstates/<id>.json
    data/createevenmorerecipes/loot_table/blocks/<id>.json, recipe/crafting/millworks/instruments/<id>.json

Models face NORTH (wall blocks: the back sits at z 16). The moving parts (hands, lever, rooster, needle, rotor, wheel) are
separate partial models drawn by the block entity renderers; the item models show them in their resting pose.
"""

import json
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block/millworks/instruments"
MODELS = ASSETS / "models/block/millworks/instruments"
MOD = "createevenmorerecipes"
T = MOD + ":block/millworks/instruments/"

BRONZE = [(0x5D, 0x33, 0x0F), (0x75, 0x41, 0x12), (0xA4, 0x59, 0x16), (0xD6, 0x94, 0x5A), (0xD5, 0xB0, 0x8F)]
IRON = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
CREAM = (0xD9, 0xCE, 0xAC)
CREAM_SHADE = (0xC4, 0xB8, 0x94)
INK = (0x2A, 0x24, 0x1E)


def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def save(name, img):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


# ---- Textures -------------------------------------------------------------------------------------------------------

def tile(palette, weights, seed):
    img = Image.new("RGBA", (16, 16))
    rng = random.Random(seed)
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choices(palette, weights)[0] + (255,)
    return img


def disc(img, cx, cy, r, colour):
    px = img.load()
    for y in range(16):
        for x in range(16):
            if math.hypot(x + .5 - cx, y + .5 - cy) <= r:
                px[x, y] = colour + (255,)


def put(img, x, y, colour):
    if 0 <= x < 16 and 0 <= y < 16:
        img.load()[x, y] = colour + (255,)


def clock_face():
    img = tile(IRON, [0, 70, 30, 0], 11)
    px = img.load()
    for i in range(16):  # bevel
        px[i, 0] = IRON[3] + (255,)
        px[0, i] = IRON[3] + (255,)
        px[i, 15] = IRON[0] + (255,)
        px[15, i] = IRON[0] + (255,)
    disc(img, 8, 8, 6.4, IRON[3])
    disc(img, 8, 8, 5.7, CREAM)
    for h in range(12):
        a = math.radians(h * 30)
        long_tick = h % 3 == 0
        for r in ([4.1, 4.8, 5.4] if long_tick else [5.0, 5.5]):
            put(img, int(math.floor(8 + math.sin(a) * r)), int(math.floor(8 - math.cos(a) * r)), INK)
    return img


def barometer_face():
    img = tile(BRONZE, [0, 55, 40, 5, 0], 12)
    px = img.load()
    for i in range(16):
        px[i, 0] = BRONZE[3] + (255,)
        px[0, i] = BRONZE[3] + (255,)
        px[i, 15] = BRONZE[0] + (255,)
        px[15, i] = BRONZE[0] + (255,)
    disc(img, 8, 8, 6.8, BRONZE[0])
    disc(img, 8, 8, 6.1, CREAM)
    # coloured arc, calm (green) to stormy (red), sweeping like the needle: -135 to +135 degrees clockwise from up
    stops = [(0.0, (0x3A, 0xA8, 0x4A)), (0.5, (0xF2, 0xD0, 0x2E)), (1.0, (0xC8, 0x2A, 0x20))]
    for y in range(16):
        for x in range(16):
            dx, dy = x + .5 - 8, y + .5 - 8
            d = math.hypot(dx, dy)
            if 4.0 <= d < 5.4:
                ang = math.degrees(math.atan2(dx, -dy))  # 0 = up, clockwise positive
                if -135 <= ang <= 135:
                    f = (ang + 135) / 270
                    col = lerp(stops[0][1], stops[1][1], f * 2) if f < .5 else lerp(stops[1][1], stops[2][1], (f - .5) * 2)
                    px[x, y] = col + (255,)
    return img


def telegraph_dial():
    img = tile(BRONZE, [0, 55, 40, 5, 0], 13)
    px = img.load()
    # a cream half-disc plate in rows 0..7 (face y 16..8.5), pivot (8, 6.5)
    for y in range(0, 8):
        for x in range(3, 13):
            px[x, y] = (CREAM if (x + y) % 7 else CREAM_SHADE) + (255,)
    for x in range(3, 13):
        px[x, 0] = BRONZE[0] + (255,)
    for y in range(0, 8):
        px[3, y] = BRONZE[0] + (255,)
        px[12, y] = BRONZE[0] + (255,)
    colours = [(0xC8, 0x2A, 0x20), (0xE0, 0x6A, 0x20), (0xF2, 0xD0, 0x2E), INK, (0xA8, 0xD0, 0x40), (0x58, 0xB0, 0x3A), (0x20, 0x90, 0x3A)]
    for i, col in enumerate(colours):
        a = math.radians((i - 3) * 20)
        for r in (4.4, 5.0, 5.6):
            put(img, int(math.floor(8 + math.sin(a) * r)), int(math.floor(6.5 - math.cos(a) * r)), col)
    put(img, 7, 6, INK)
    put(img, 8, 6, INK)
    return img


def trough_inside():
    img = tile([(0x3A, 0x2A, 0x1A), (0x4A, 0x36, 0x20), (0xB8, 0x9A, 0x4A)], [55, 35, 10], 14)
    return img


def make_textures():
    save("cast_iron", tile(IRON, [4, 70, 24, 2], 1))
    save("bronze", tile(BRONZE, [0, 55, 40, 5, 0], 2))
    save("bronze_dark", tile(BRONZE, [60, 40, 0, 0, 0], 3))
    save("hand", tile([IRON[0], (0x2A, 0x2B, 0x2F)], [60, 40], 4))
    save("clock_face", clock_face())
    save("barometer_face", barometer_face())
    save("telegraph_dial", telegraph_dial())
    save("trough_inside", trough_inside())


# ---- Models ---------------------------------------------------------------------------------------------------------

def box(frm, to, tex, faces=("north", "east", "south", "west", "up", "down"), uv=None):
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
        face_uv = uv[f] if isinstance(uv, dict) and f in uv else auto[f]
        out["faces"][f] = {"uv": [round(v, 4) for v in face_uv], "texture": t}
    return out


def faced(frm, to, side, front_tex, front_uv, other="#iron"):
    """A box whose NORTH face uses front_tex (uv given) and every other face `other`."""
    tex = {f: other for f in ("north", "east", "south", "west", "up", "down")}
    tex["north"] = front_tex
    return box(frm, to, tex, uv={"north": front_uv})


TEXTURE_KEYS = {
    "iron": T + "cast_iron", "bronze": T + "bronze", "dark": T + "bronze_dark", "hand": T + "hand",
    "face": T + "clock_face", "baro": T + "barometer_face", "dial": T + "telegraph_dial", "inside": T + "trough_inside",
}


def model(elements, keys, particle):
    return {"parent": "minecraft:block/block",
            "textures": {"particle": TEXTURE_KEYS[particle], **{k: TEXTURE_KEYS[k] for k in keys}},
            "elements": elements}


def partial(elements, keys):
    return {"textures": {"particle": TEXTURE_KEYS[keys[0]], **{k: TEXTURE_KEYS[k] for k in keys}}, "elements": elements}


def item_model(static, moving, keys, particle, display=None):
    m = model(static + moving, keys, particle)
    if display:
        m["display"] = display
    return m


# Tower Clock: 16x16x4 plate on the wall (back at z 16), hands in front of the face.
CLOCK_STATIC = [faced([0, 0, 12], [16, 16, 16], "north", "#face", [0, 0, 16, 16])]
CLOCK_HOUR = [box([7.2, 7.2, 11.5], [8.8, 12.2, 12], "#hand")]
CLOCK_MINUTE = [box([7.5, 7, 11], [8.5, 14.6, 11.5], "#hand")]

# Engine Order Telegraph: a base, a body with the cream dial plate in its top half, a lever on the dial.
TELEGRAPH_STATIC = [
    box([2, 0, 2], [14, 2, 14], "#bronze"),
    box([3, 2, 4], [13, 8.5, 12], "#bronze"),
    faced([3, 8.5, 4], [13, 16, 12], "north", "#dial", [3, 0, 13, 7.5], other="#bronze"),
]
TELEGRAPH_LEVER = [
    box([7.3, 9, 3.2], [8.7, 15.2, 4], "#dark"),
    box([6.4, 14.2, 2.8], [9.6, 16, 4], "#bronze"),
    box([6.6, 8.7, 3.2], [9.4, 10.3, 4], "#bronze"),
]

# Weather Vane: a base, a rod, compass arms; the rooster turns on top.
VANE_STATIC = [
    box([5, 0, 5], [11, 2, 11], "#bronze"),
    box([7.3, 2, 7.3], [8.7, 14, 8.7], "#dark"),
    box([3, 9, 7.5], [13, 9.8, 8.5], "#bronze"),
    box([7.5, 9, 3], [8.5, 9.8, 13], "#bronze"),
]
VANE_ROOSTER = [
    box([7.6, 13, 1], [8.4, 14, 14], "#dark"),
    box([7.3, 12.6, 0.4], [8.7, 14.4, 2.6], "#bronze"),
    box([6.9, 13.2, 6.2], [9.1, 15.6, 10.6], "#bronze"),
    box([7.2, 14.6, 5], [8.8, 16.6, 7.2], "#bronze"),
    box([7.6, 16.4, 4.6], [8.4, 17.4, 6.4], "#dark"),
    box([7.5, 13, 11], [8.5, 17, 15], "#dark"),
]

# Barometer: a 3 pixel plate with the dial; needle in front.
BARO_STATIC = [faced([0, 0, 13], [16, 16, 16], "north", "#baro", [0, 0, 16, 16], other="#bronze")]
BARO_NEEDLE = [box([7.5, 6.5, 12.2], [8.5, 13.2, 13], "#hand"), box([7, 7, 12], [9, 9, 12.4], "#dark")]

# Anemometer: a plinth; the rotor (shaft and four pinwheel cups) spins about the block's vertical axis.
ANEMO_STATIC = [box([5, 0, 5], [11, 3, 11], "#bronze")]
ANEMO_ROTOR = [
    box([6.5, 0, 6.5], [9.5, 12, 9.5], "#bronze"),
    box([9.5, 10.5, 7.2], [13.5, 11.5, 8.8], "#dark"), box([12.5, 9, 5], [15, 12.6, 8.4], "#bronze"),
    box([7.2, 10.5, 2.5], [8.8, 11.5, 6.5], "#dark"), box([7.6, 9, 1], [11, 12.6, 3.5], "#bronze"),
    box([2.5, 10.5, 7.2], [6.5, 11.5, 8.8], "#dark"), box([1, 9, 7.6], [3.5, 12.6, 11], "#bronze"),
    box([7.2, 10.5, 9.5], [8.8, 11.5, 13.5], "#dark"), box([5, 9, 12.5], [8.4, 12.6, 15], "#bronze"),
]

# Feeding Trough: half height, hollow, with feed on the bottom.
TROUGH = [
    box([0, 0, 0], [16, 2, 16], {"north": "#iron", "east": "#iron", "south": "#iron", "west": "#iron", "up": "#inside", "down": "#iron"}),
    box([0, 2, 0], [16, 8, 2], "#iron"), box([0, 2, 14], [16, 8, 16], "#iron"),
    box([0, 2, 2], [2, 8, 14], "#iron"), box([14, 2, 2], [16, 8, 14], "#iron"),
]

# Bronze Handwheel. Base: the shaft half and a collar (spins with the shaft, modelled like Create's hand crank: attached side at y 0).
WHEEL_BASE = [box([6, 0, 6], [10, 5, 10], "#bronze"), box([4, 0, 4], [12, 1.5, 12], "#dark")]
# Wheel: native orientation like Create's crank handle (shaft at the back, z 11-16; the wheel is turned about z through (8, 8)).
WHEEL = [
    box([6, 6, 11], [10, 10, 16], "#bronze"),
    box([5, 5, 11], [11, 11, 14], "#dark"),
    box([0, 7, 11], [16, 9, 13], "#bronze"), box([7, 0, 11.2], [9, 16, 12.8], "#bronze"),
    box([0, 7, 7], [2, 9, 11], "#dark"), box([14, 7, 7], [16, 9, 11], "#dark"),
    box([7, 0, 7], [9, 2, 11], "#dark"), box([7, 14, 7], [9, 16, 11], "#dark"),
]
WHEEL_ITEM_DISPLAY = {
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 180, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 180, 0], "scale": [0.4, 0.4, 0.4]},
    "ground": {"translation": [0, 1, 0], "scale": [0.25, 0.25, 0.25]},
    "gui": {"rotation": [30, 225, 0], "translation": [-0.5, -1.25, 0], "scale": [0.75, 0.75, 0.75]},
    "head": {"rotation": [90, 0, 0], "translation": [0, 14.5, 0]},
    "fixed": {"translation": [0, 0, -3.5], "scale": [0.5, 0.5, 0.5]},
}


def mref(name):
    return MOD + ":block/millworks/instruments/" + name


def horizontal_variants(model_id, extra=None):
    out = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        value = {"model": model_id}
        if y:
            value["y"] = y
        for props in (extra or [""]):
            key = "facing=%s%s" % (facing, ("," + props) if props else "")
            out[key] = dict(value)
    return out


def make_models():
    w = lambda name, data: write_json(MODELS / (name + ".json"), data)
    w("tower_clock", model(CLOCK_STATIC, ["iron", "face"], "iron"))
    w("tower_clock_hour", partial(CLOCK_HOUR, ["hand"]))
    w("tower_clock_minute", partial(CLOCK_MINUTE, ["hand"]))
    w("engine_order_telegraph", model(TELEGRAPH_STATIC, ["bronze", "dial"], "bronze"))
    w("engine_order_telegraph_lever", partial(TELEGRAPH_LEVER, ["bronze", "dark"]))
    w("weather_vane", model(VANE_STATIC, ["bronze", "dark"], "bronze"))
    w("weather_vane_rooster", partial(VANE_ROOSTER, ["bronze", "dark"]))
    w("barometer", model(BARO_STATIC, ["bronze", "baro"], "bronze"))
    w("barometer_needle", partial(BARO_NEEDLE, ["hand", "dark"]))
    w("anemometer", model(ANEMO_STATIC, ["bronze"], "bronze"))
    w("anemometer_rotor", partial(ANEMO_ROTOR, ["bronze", "dark"]))
    w("feeding_trough", model(TROUGH, ["iron", "inside"], "iron"))
    w("bronze_handwheel_base", model(WHEEL_BASE, ["bronze", "dark"], "bronze"))
    w("bronze_handwheel_wheel", partial(WHEEL, ["bronze", "dark"]))

    items = {
        "tower_clock": item_model(CLOCK_STATIC, CLOCK_HOUR + CLOCK_MINUTE, ["iron", "face", "hand"], "iron"),
        "engine_order_telegraph": item_model(TELEGRAPH_STATIC, TELEGRAPH_LEVER, ["bronze", "dark", "dial"], "bronze"),
        "weather_vane": item_model(VANE_STATIC, VANE_ROOSTER, ["bronze", "dark"], "bronze"),
        "barometer": item_model(BARO_STATIC, BARO_NEEDLE, ["bronze", "dark", "baro", "hand"], "bronze"),
        "anemometer": item_model(ANEMO_STATIC, ANEMO_ROTOR, ["bronze", "dark"], "bronze"),
        "feeding_trough": item_model(TROUGH, [], ["iron", "inside"], "iron"),
        "bronze_handwheel": item_model(WHEEL, [], ["bronze", "dark"], "bronze", WHEEL_ITEM_DISPLAY),
    }
    for name, data in items.items():
        write_json(ASSETS / "models/item" / (name + ".json"), data)


def make_blockstates():
    bs = lambda name, data: write_json(ASSETS / "blockstates" / (name + ".json"), {"variants": data})
    bs("tower_clock", horizontal_variants(mref("tower_clock"), ["powered=false", "powered=true"]))
    bs("engine_order_telegraph", horizontal_variants(mref("engine_order_telegraph")))
    bs("barometer", horizontal_variants(mref("barometer")))
    bs("weather_vane", {"": {"model": mref("weather_vane")}})
    bs("anemometer", {"": {"model": mref("anemometer")}})
    bs("feeding_trough", {"": {"model": mref("feeding_trough")}})
    rot = {"down": {"x": 180}, "east": {"x": 90, "y": 90}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
           "up": {}, "west": {"x": 90, "y": 270}}
    variants = {}
    for facing, r in rot.items():
        for water in ("false", "true"):
            variants["facing=%s,waterlogged=%s" % (facing, water)] = {"model": mref("bronze_handwheel_base"), **r}
    bs("bronze_handwheel", variants)


# ---- Loot tables and recipes ------------------------------------------------------------------------------------------

BLOCKS = ["tower_clock", "engine_order_telegraph", "weather_vane", "anemometer", "barometer", "feeding_trough", "bronze_handwheel"]


def make_loot():
    for b in BLOCKS:
        write_json(DATA / "loot_table/blocks" / (b + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": MOD + ":" + b}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        })


def key(item=None, tag=None):
    return {"tag": tag} if tag else {"item": item}


CI = key(tag="createevenmorerecipes:gated/plates/cast_iron")
BZ = key(tag="createevenmorerecipes:gated/plates/bronze")
BB = key(item=MOD + ":bronze_bushing")
ROD = key(item=MOD + ":bronze_rod")

RECIPES = {
    "tower_clock": ([" C ", "CKC", " C "], {"C": CI, "K": key(item="minecraft:clock")}),
    "engine_order_telegraph": ([" L ", "BRB", " S "], {"L": key(item="minecraft:lever"), "B": BZ,
                                                         "R": key(item="create:redstone_link"), "S": BB}),
    "weather_vane": ([" B ", " R ", " S "], {"B": BZ, "R": ROD, "S": BB}),
    "anemometer": (["CRC", " S ", " G "], {"C": key(item="minecraft:bowl"), "R": ROD, "S": BB, "G": key(item=MOD + ":bronze_gear")}),
    "barometer": ([" G ", "BCB", " B "], {"G": key(tag="c:glass_panes"), "B": BZ, "C": key(item="minecraft:compass")}),
    "feeding_trough": (["C C", "CCC"], {"C": CI}),
    "bronze_handwheel": (["BRB", "RSR", "BRB"], {"B": BZ, "R": ROD, "S": BB}),
}


def make_recipes():
    for name, (pattern, keys) in RECIPES.items():
        write_json(DATA / "recipe/crafting/millworks/instruments" / (name + ".json"), {
            "type": "minecraft:crafting_shaped", "category": "misc",
            "pattern": pattern, "key": keys,
            "result": {"count": 1, "id": MOD + ":" + name},
        })


if __name__ == "__main__":
    make_textures()
    make_models()
    make_blockstates()
    make_loot()
    make_recipes()
    print("Millworks instruments assets written.")
