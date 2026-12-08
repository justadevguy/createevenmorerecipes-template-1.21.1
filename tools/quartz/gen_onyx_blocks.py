#!/usr/bin/env python3
"""Generates the Quartz update's Q12 (Onyx) block assets: textures, models, blockstates, item models and loot tables
for `sound_dampener`, `onyx_ward` and `null_field_generator`. Never hand-edit them; edit this script and rerun it (a
rerun leaves git status clean).

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_onyx_blocks.py [path/to/minecraft_client.jar]

Sources: vanilla block/white_wool (the dampener's acoustic panel) and block/polished_blackstone (the ward), and this
mod's own textures/block/steel_casing.png (the generator). Recolouring maps each pixel's luminance onto the Black Onyx
ramp (dark, with a faint purple sheen), so the source shading survives. The inlays are drawn; nothing is random.

Writes under src/main/resources: assets/createevenmorerecipes/{textures/block/quartz_machines, models/block/quartz_machines,
models/item, blockstates} and data/createevenmorerecipes/loot_table/blocks. Lang, tags, recipes and the guide are
hand-written.
"""

import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"

# Black Onyx ramp, dark to light (type colour 0x2A2530 sits at the third step).
ONYX = [(14, 12, 18), (24, 20, 30), (42, 37, 48), (66, 57, 82), (104, 90, 130), (170, 150, 200)]
SILVER = [(60, 58, 66), (86, 84, 94), (116, 114, 126), (150, 148, 160)]

written = []


def lum(c):
    return (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255.0


def ramp(colours, t):
    t = max(0.0, min(1.0, t)) * (len(colours) - 1)
    i = min(int(t), len(colours) - 2)
    f = t - i
    return tuple(round(a + (b - a) * f) for a, b in zip(colours[i], colours[i + 1]))


def recolour(src, colours, lo=None, hi=None):
    """Maps the source's luminance (stretched to its own min/max unless given) onto the ramp."""
    src = src.convert("RGBA")
    values = [lum(p) for p in src.getdata()]
    lo = min(values) if lo is None else lo
    hi = max(values) if hi is None else hi
    span = max(hi - lo, 1e-6)
    out = Image.new("RGBA", src.size)
    out.putdata([ramp(colours, (v - lo) / span) + (p[3],) for v, p in zip(values, src.getdata())])
    return out


def put(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), tuple(c) + (255,))


def diamond(img, cx, cy, r, shades):
    """A faceted diamond: outline darkest, upper-left facets light, lower-right dark."""
    for dy in range(-r, r + 1):
        for dx in range(-r, r + 1):
            d = abs(dx) + abs(dy)
            if d > r:
                continue
            if d == r:
                c = shades[0]
            elif dx + dy < 0:
                c = shades[4] if d <= 1 else shades[3]
            elif dx + dy == 0:
                c = shades[2]
            else:
                c = shades[1]
            put(img, cx + dx, cy + dy, c)


def frame(img, x0, y0, x1, y1, c):
    for x in range(x0, x1 + 1):
        put(img, x, y0, c)
        put(img, x, y1, c)
    for y in range(y0, y1 + 1):
        put(img, x0, y, c)
        put(img, x1, y, c)


def load_sources(jar):
    with zipfile.ZipFile(jar) as z:
        def png(name):
            return Image.open(io.BytesIO(z.read("assets/minecraft/textures/" + name))).convert("RGBA")
        return png("block/white_wool.png"), png("block/polished_blackstone.png")


# --------------------------------------------------------------------------------------------------------------------
# Textures
# --------------------------------------------------------------------------------------------------------------------

def sound_dampener(wool):
    """An acoustic panel: dark-grey wool in an onyx frame, an onyx diamond in the middle, four rivets."""
    img = recolour(wool, SILVER[:3] + [SILVER[3]], lo=0.55, hi=1.0)
    frame(img, 0, 0, 15, 15, ONYX[0])
    frame(img, 1, 1, 14, 14, ONYX[2])
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(img, x, y, ONYX[4])
    diamond(img, 7, 7, 4, ONYX)
    # the wool shows through as ripples around the diamond
    for x, y in ((7, 1), (8, 1), (7, 14), (8, 14), (1, 7), (1, 8), (14, 7), (14, 8)):
        put(img, x, y, ONYX[3])
    return img


def ward_side(stone):
    img = recolour(stone, ONYX[:4], lo=None, hi=None)
    frame(img, 0, 0, 15, 15, ONYX[0])
    frame(img, 1, 1, 14, 14, ONYX[1])
    diamond(img, 7, 7, 5, ONYX)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        put(img, x, y, ONYX[3])
    return img


def ward_top(stone):
    img = recolour(stone, ONYX[:4])
    frame(img, 0, 0, 15, 15, ONYX[0])
    # concentric rings around an onyx eye
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if 3.5 < d < 4.5:
                put(img, x, y, ONYX[3])
            elif 5.5 < d < 6.5:
                put(img, x, y, ONYX[1])
    diamond(img, 7, 7, 3, ONYX)
    diamond(img, 8, 8, 2, ONYX)
    return img


def ward_bottom(stone):
    img = recolour(stone, ONYX[:3])
    frame(img, 0, 0, 15, 15, ONYX[0])
    return img


def generator_side(casing):
    """Steel casing tinted onyx, with a silver band, rivets and a drawn null sigil."""
    img = recolour(casing, ONYX[:4])
    frame(img, 0, 0, 15, 15, ONYX[0])
    for y in (5, 6, 9, 10):
        for x in range(1, 15):
            put(img, x, y, SILVER[1] if y in (5, 9) else SILVER[0])
    for x in range(1, 15):
        put(img, x, 7, ONYX[0])
        put(img, x, 8, ONYX[1])
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(img, x, y, SILVER[2])
    diamond(img, 7, 7, 2, ONYX)
    put(img, 8, 7, ONYX[4])
    put(img, 7, 8, ONYX[1])
    return img


def generator_end(casing):
    """The shaft face: dark plate, an onyx ring around the 4x4 shaft hole."""
    img = recolour(casing, ONYX[:3])
    frame(img, 0, 0, 15, 15, ONYX[0])
    frame(img, 1, 1, 14, 14, SILVER[0])
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if 2.5 < d < 3.5:
                put(img, x, y, ONYX[4])
            elif d <= 2.5:
                put(img, x, y, ONYX[0])
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        put(img, x, y, SILVER[2])
    return img


# --------------------------------------------------------------------------------------------------------------------
# Writers
# --------------------------------------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")
    written.append(path)


def write_png(img, name):
    path = ASSETS / "textures/block/quartz_machines" / (name + ".png")
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    written.append(path)


def tex(name):
    return MOD + ":block/quartz_machines/" + name


def block_model(name, obj):
    write_json(ASSETS / "models/block/quartz_machines" / (name + ".json"), obj)


def item_model(name):
    write_json(ASSETS / "models/item" / (name + ".json"), {"parent": MOD + ":block/quartz_machines/" + name})


def blockstate(name, obj):
    write_json(ASSETS / "blockstates" / (name + ".json"), obj)


def loot(name):
    write_json(DATA / "loot_table/blocks" / (name + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": MOD + ":" + name}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": MOD + ":blocks/" + name,
    })


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    wool, stone = load_sources(jar)
    casing = Image.open(ASSETS / "textures/block/steel_casing.png").convert("RGBA")

    write_png(sound_dampener(wool), "sound_dampener")
    write_png(ward_side(stone), "onyx_ward_side")
    write_png(ward_top(stone), "onyx_ward_top")
    write_png(ward_bottom(stone), "onyx_ward_bottom")
    write_png(generator_side(casing), "null_field_generator_side")
    write_png(generator_end(casing), "null_field_generator_end")

    # Sound Dampener: a plain cube.
    block_model("sound_dampener", {"parent": "minecraft:block/cube_all", "textures": {"all": tex("sound_dampener")}})
    blockstate("sound_dampener", {"variants": {"": {"model": tex("sound_dampener")}}})

    # Onyx Ward: side / top / bottom.
    block_model("onyx_ward", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "side": tex("onyx_ward_side"), "top": tex("onyx_ward_top"), "bottom": tex("onyx_ward_bottom")}})
    blockstate("onyx_ward", {"variants": {"": {"model": tex("onyx_ward")}}})

    # Null Field Generator: a slab-like body along the shaft (the shaft itself is a block entity renderer / visual).
    # Modelled for axis=y; the blockstate turns it for x and z like a vanilla pillar.
    side, end = "#side", "#end"
    block_model("null_field_generator", {
        "parent": "minecraft:block/block",
        "textures": {"side": tex("null_field_generator_side"), "end": tex("null_field_generator_end"),
                     "particle": tex("null_field_generator_side")},
        "elements": [{
            "from": [1, 3, 1], "to": [15, 13, 15],
            "faces": {
                "down": {"uv": [1, 1, 15, 15], "texture": end},
                "up": {"uv": [1, 1, 15, 15], "texture": end},
                "north": {"uv": [1, 3, 15, 13], "texture": side},
                "south": {"uv": [1, 3, 15, 13], "texture": side},
                "west": {"uv": [1, 3, 15, 13], "texture": side},
                "east": {"uv": [1, 3, 15, 13], "texture": side},
            },
        }],
    })
    model = tex("null_field_generator")
    blockstate("null_field_generator", {"variants": {
        "axis=y": {"model": model},
        "axis=z": {"model": model, "x": 90},
        "axis=x": {"model": model, "x": 90, "y": 90},
    }})

    for name in ("sound_dampener", "onyx_ward", "null_field_generator"):
        item_model(name)
        loot(name)

    for path in written:
        print(path.relative_to(ROOT))


if __name__ == "__main__":
    main()
