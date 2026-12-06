#!/usr/bin/env python3
"""Generates the Infrastructure update's I3 textures (Faucet, Sprinkler, Steel Sprinkler, Fire Hydrant).

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_water_devices.py

All 16x16 and drawn from scratch with a fixed hash for the grain, so a rerun is byte-identical:

  block/infrastructure/faucet.png            Bronze ramp
  block/infrastructure/sprinkler.png         Bronze ramp, with a drilled head band
  block/infrastructure/steel_sprinkler.png   Steel ramp, with a drilled head band
  block/infrastructure/fire_hydrant.png      painted red cast iron (the body)
  block/infrastructure/fire_hydrant_cap.png  Cast Iron graphite ramp (caps, outlets, bolts)
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
OUT = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block/infrastructure"

def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)

BRONZE = [hexc(c) for c in ("#5D330F", "#754112", "#A45916", "#D6945A", "#D5B08F")]
STEEL = [hexc(c) for c in ("#202226", "#35393F", "#454A52", "#838D9C", "#9AA6B8")]
GRAPHITE = [hexc(c) for c in ("#1E1F22", "#3B3D42", "#55585E", "#7A7E86")]
RED = [hexc(c) for c in ("#4A0C0C", "#7A1512", "#A81F18", "#CC3524", "#E2604A")]


def grain(x, y, seed):
    """A deterministic 0..3 value per pixel."""
    h = (x * 73856093) ^ (y * 19349663) ^ (seed * 83492791)
    h = (h ^ (h >> 13)) * 1274126177 & 0xFFFFFFFF
    return (h >> 16) & 3


def plate(ramp, seed):
    """A shaded plate: light from the top left, a one pixel dark frame, a little grain."""
    n = len(ramp)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            base = 2 if n == 5 else 1
            shade = base + (1 if (x + y) < 10 else 0) - (1 if (x + y) > 21 else 0)
            if grain(x, y, seed) == 0:
                shade -= 1
            elif grain(x, y, seed) == 3 and shade < n - 1:
                shade += 1
            if x in (0, 15) or y in (0, 15):
                shade = 0 if (x + y) > 15 else 1
            px[x, y] = ramp[max(0, min(n - 1, shade))]
    return img


def rivets(img, ramp, points):
    px = img.load()
    for x, y in points:
        px[x, y] = ramp[-1]
        px[x + 1, y + 1] = ramp[0]


def band(img, ramp, y0, y1):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(1, 15):
            px[x, y] = ramp[1] if y in (y0, y1) else ramp[2 if len(ramp) > 4 else 1]


def drilled(img, ramp, y0, y1):
    """A band of dark spray holes."""
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(2, 15, 3):
            px[x, y] = ramp[0]


def save(img, name):
    OUT.mkdir(parents=True, exist_ok=True)
    img.save(OUT / (name + ".png"))


def main():
    img = plate(BRONZE, 1)
    band(img, BRONZE, 7, 8)
    rivets(img, BRONZE, [(3, 3), (11, 3), (3, 11), (11, 11)])
    save(img, "faucet")

    img = plate(BRONZE, 2)
    band(img, BRONZE, 2, 3)
    drilled(img, BRONZE, 5, 5)
    drilled(img, BRONZE, 11, 11)
    rivets(img, BRONZE, [(3, 8), (11, 8)])
    save(img, "sprinkler")

    img = plate(STEEL, 3)
    band(img, STEEL, 2, 3)
    drilled(img, STEEL, 5, 5)
    drilled(img, STEEL, 11, 11)
    rivets(img, STEEL, [(3, 8), (11, 8)])
    save(img, "steel_sprinkler")

    img = plate(RED, 4)
    band(img, RED, 3, 3)
    band(img, RED, 12, 12)
    rivets(img, RED, [(3, 7), (11, 7)])
    save(img, "fire_hydrant")

    img = plate(GRAPHITE, 5)
    rivets(img, GRAPHITE, [(3, 3), (11, 3), (3, 11), (11, 11), (7, 7)])
    save(img, "fire_hydrant_cap")


if __name__ == "__main__":
    main()
