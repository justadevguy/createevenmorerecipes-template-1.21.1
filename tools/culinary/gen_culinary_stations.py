#!/usr/bin/env python3
"""Culinary III: the turning parts of the Rotisserie and the Skewer Grill (partial models and their textures; everything else of
those machines is tools/tables/gen_machines.py's). Both are centred on the block: the renderer lifts them and spins them about
the X axis (culinary/client/CulinaryStationClient.java). All three tiers share them. Run: python3 tools/culinary/gen_culinary_stations.py"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
import genlib as g  # noqa: E402

TEX = "block/culinary/"
COLOURS = {"spit_rod": (150, 154, 160), "roast_meat": (176, 94, 40), "skewer_meat": (132, 66, 40), "skewer_veg": (108, 150, 52)}


def texture(name, base):
    rnd = random.Random(name)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            d = rnd.choice((-18, -8, 0, 0, 8, 14))
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (255,))
    g.save_texture(TEX + name, img)


def checker(name, light, dark):
    """The Checkered Diner Tile's face (decor block of tools/decor/gen_decor.py): a 4x4 board with a grout shade on each tile."""
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            base = dark if (x // 4 + y // 4) % 2 else light
            d = -14 if x % 4 == 3 or y % 4 == 3 else 0
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (255,))
    g.save_texture(TEX + name, img)


def model(path, keys, elements):
    tex = {k: "%s:%s%s" % (g.MOD, TEX, k) for k in keys}
    g.write_model(path, {"textures": {**tex, "particle": tex[keys[0]]}, "elements": elements})


def main():
    for name, colour in COLOURS.items():
        texture(name, colour)
    checker("checkered_diner_tile", (232, 230, 224), (52, 52, 58))
    # The spit: a rod from post to post with a roast either side of the shaft in the middle.
    model("block/rotisserie/spit", ["spit_rod", "roast_meat"], [
        g.box((2, 7.5, 7.5), (14, 8.5, 8.5), "#spit_rod"),
        g.box((2.5, 5.5, 5.5), (5.5, 10.5, 10.5), "#roast_meat"),
        g.box((10.5, 5.5, 5.5), (13.5, 10.5, 10.5), "#roast_meat")])
    # One skewer: the renderer draws it in front of and behind the shaft.
    pieces = [g.box((2, 7.75, 7.75), (14, 8.25, 8.25), "#spit_rod")]
    for n, x in enumerate((3, 5.5, 8, 10.5)):
        pieces.append(g.box((x, 6.9, 6.9), (x + 2, 9.1, 9.1), "#skewer_veg" if n % 2 else "#skewer_meat"))
    model("block/skewer_grill/skewer", ["spit_rod", "skewer_meat", "skewer_veg"], pieces)
    print("Rotisserie spit and Skewer Grill skewer written")


if __name__ == "__main__":
    main()
