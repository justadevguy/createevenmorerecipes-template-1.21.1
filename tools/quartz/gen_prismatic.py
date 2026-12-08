#!/usr/bin/env python3
"""Generates the Quartz update's Q13 (Prismatic) assets: textures, models, blockstate and loot table. Never hand-edit.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_prismatic.py [path/to/minecraft_client.jar]

  prism                         drawn: a glass triangle with a rainbow ray leaving it
  prism_lamp / prism_lamp_on    vanilla block/redstone_lamp and redstone_lamp_on as greyscale; the lit texture is
                                tinted per colour by a block colour handler (tint index 0, see PrismaticClient), so
                                one lit model serves all seven colours
  prismatic_mechanism and incomplete_prismatic_mechanism
                                the Network Mechanism's textures with the hue cycled along the image diagonal

The blockstate is multipart on `lit` (the `color` property only changes the tint). No random: a rerun leaves
git status clean. Writes under src/main/resources: assets/createevenmorerecipes/{textures/item/quartz,
textures/block/quartz, models/item, models/block, blockstates} and data/createevenmorerecipes/loot_table/blocks.
"""

import colorsys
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

written = []


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")
    written.append(path)


def write_png(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    written.append(path)


def grey(img, lo, hi):
    """Greyscale copy with the luminance stretched onto lo..hi (0-255)."""
    img = img.convert("RGBA")
    lums = [0.299 * r + 0.587 * g + 0.114 * b for r, g, b, a in img.getdata()]
    mn, mx = min(lums), max(lums)
    out = Image.new("RGBA", img.size)
    px = []
    for (r, g, b, a), l in zip(img.getdata(), lums):
        v = round(lo + (l - mn) / (mx - mn or 1) * (hi - lo))
        px.append((v, v, v, a))
    out.putdata(px)
    return out


def lamps(jar):
    z = zipfile.ZipFile(jar)
    off = Image.open(io.BytesIO(z.read("assets/minecraft/textures/block/redstone_lamp.png")))
    on = Image.open(io.BytesIO(z.read("assets/minecraft/textures/block/redstone_lamp_on.png")))
    # Unlit: a dim glass-grey with a faint violet sheen. Lit: near-white so every tint stays bright.
    dim = grey(off, 70, 150)
    dim.putdata([(min(255, r + 6), r, min(255, r + 14), a) for r, g, b, a in dim.getdata()])
    write_png(dim, ASSETS / "textures/block/quartz/prism_lamp.png")
    write_png(grey(on, 190, 255), ASSETS / "textures/block/quartz/prism_lamp_on.png")


def prism():
    """A 16x16 glass triangle (apex up) with a rainbow ray leaving its right side."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    outline = (70, 100, 120, 255)
    for y in range(2, 14):
        half = (y - 2) * 0.5 + 0.5
        for x in range(16):
            d = abs(x - 7.5)
            if d <= half:
                edge = half - d < 1.0 or y == 13
                if edge:
                    px[x, y] = outline
                else:
                    shade = 215 + round(30 * (1 - (x - (7.5 - half)) / (2 * half + 0.01)))
                    px[x, y] = (min(255, shade - 25), min(255, shade), 255, 255)
    # inner highlight along the left side
    for y in range(5, 12):
        px[round(7.5 - (y - 2) * 0.5 + 1.5), y] = (255, 255, 255, 255)
    # white ray in from the left, rainbow out to the right
    for x in range(0, 4):
        px[x, 9 - x // 2] = (255, 255, 255, 255)
    for i in range(7):
        r, g, b = colorsys.hsv_to_rgb(i / 7 * 0.83, 0.9, 1.0)
        x, y = 9 + i // 2 + 1, 7 + i
        if y < 16 and x < 16:
            px[x, y] = (round(r * 255), round(g * 255), round(b * 255), 255)
            if x + 1 < 16:
                px[x + 1, y] = (round(r * 255), round(g * 255), round(b * 255), 255)
    write_png(img, ASSETS / "textures/item/quartz/prism.png")


def hue_cycle(src, dst):
    """The source's pixels with the hue set by position along the diagonal; value kept, saturation lifted."""
    img = Image.open(src).convert("RGBA")
    out = Image.new("RGBA", img.size)
    px = []
    w, h = img.size
    for i, (r, g, b, a) in enumerate(img.getdata()):
        x, y = i % w, i // w
        _, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
        hue = ((x + y) / (w + h - 2)) % 1.0
        nr, ng, nb = colorsys.hsv_to_rgb(hue, max(s, 0.55), min(1.0, v * 1.05 + 0.06))
        px.append((round(nr * 255), round(ng * 255), round(nb * 255), a))
    out.putdata(px)
    write_png(out, dst)


def models():
    item = ASSETS / "models/item"
    for name, tex in (("prism", "prism"), ("prismatic_mechanism", "prismatic_mechanism"),
                      ("incomplete_prismatic_mechanism", "incomplete_prismatic_mechanism")):
        write_json(item / (name + ".json"),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/quartz/%s" % (MOD, tex)}})
    write_json(item / "prism_lamp.json", {"parent": "%s:block/prism_lamp" % MOD})

    def cube(texture, tint):
        face = {"texture": "#all"}
        if tint:
            face["tintindex"] = 0
        return {"textures": {"all": texture, "particle": texture},
                "elements": [{"from": [0, 0, 0], "to": [16, 16, 16],
                              "faces": {d: dict(face) for d in ("down", "up", "north", "south", "west", "east")}}]}

    block = ASSETS / "models/block"
    write_json(block / "prism_lamp.json", cube("%s:block/quartz/prism_lamp" % MOD, False))
    write_json(block / "prism_lamp_on.json", cube("%s:block/quartz/prism_lamp_on" % MOD, True))
    write_json(ASSETS / "blockstates/prism_lamp.json", {"multipart": [
        {"when": {"lit": "false"}, "apply": {"model": "%s:block/prism_lamp" % MOD}},
        {"when": {"lit": "true"}, "apply": {"model": "%s:block/prism_lamp_on" % MOD}}]})
    write_json(DATA / "loot_table/blocks/prism_lamp.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:prism_lamp" % MOD}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/prism_lamp" % MOD})


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    lamps(jar)
    prism()
    for name in ("prismatic_mechanism", "incomplete_prismatic_mechanism"):
        hue_cycle(ASSETS / "textures/item" / (name.replace("prismatic", "network") + ".png"),
                  ASSETS / "textures/item/quartz" / (name + ".png"))
    models()
    print("wrote %d files" % len(written))


if __name__ == "__main__":
    main()
