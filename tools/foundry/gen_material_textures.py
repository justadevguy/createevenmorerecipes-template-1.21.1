#!/usr/bin/env python3
"""Generates the Foundry update's F1 material textures: Cast Iron (graphite) and Firebrick (buff).

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_material_textures.py [path/to/minecraft_client.jar]

The Minecraft client jar is found in the Gradle cache (or passed as the first argument). Recolouring maps each opaque
pixel's luminance (stretched to the source's own min/max) onto a ramp, so the source's shading survives. Everything
else is drawn by hand from a hash (no random), so a rerun leaves git status clean.

Cast Iron (ramp #1E1F22 > #3B3D42 > #55585E > #7A7E86), recoloured from this mod's steel / iron textures:
  item/cast_iron_ingot, cast_iron_sheet, cast_iron_gear, cast_iron_offcuts, block/cast_iron_sheet_block
  item/cast_iron_nugget   (vanilla iron nugget)
  item/cast_iron_flange   (drawn: a ring with 4 bolt holes)
Firebrick (ramp #8C6A45 > #B8935F > #D9BE8A > #EBD9AE, mortar #6E5A44):
  block/firebricks        (vanilla bricks; bricks and mortar recoloured separately)
  block/compressed_firebricks (drawn: denser bricks in a steel-grey frame)
  item/firebrick          (vanilla brick), item/fireclay_ball (vanilla clay ball)
  item/refractory_lining  (drawn: an arc of buff bricks on a graphite strip)
  item/casting_sand       (vanilla sand, as a mound), item/basic_slag (this mod's slag, lighter and greyer)
"""

import io
import math
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"


def hexc(s):
    s = s.lstrip("#")
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def evenly(*colours):
    n = len(colours) - 1
    return [(i / n, hexc(c)) for i, c in enumerate(colours)]


GRAPHITE = evenly("#1E1F22", "#3B3D42", "#55585E", "#7A7E86")
BUFF = evenly("#8C6A45", "#B8935F", "#D9BE8A", "#EBD9AE")
MORTAR = hexc("#6E5A44")
FRAME = hexc("#5A5E66")
FIRECLAY = evenly("#8C7A58", "#B09A72", "#C9B48C", "#DCCBA4")
SAND = evenly("#7E6A44", "#B39B6A", "#C5AE7C")
SLAG = evenly("#4A4440", "#6A625A", "#8A8076")


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def noise(x, y, salt=0):
    """A repeatable 0..1 value per pixel."""
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def recolour(img, ramp, pick=None, lo=None, hi=None):
    """Luminance onto a ramp. `pick(p)` limits it to some pixels (the rest are left alone, returned as-is)."""
    img = img.convert("RGBA")
    src = img.load()
    lums = [luminance(src[x, y]) for y in range(img.height) for x in range(img.width)
            if src[x, y][3] > 0 and (pick is None or pick(src[x, y]))]
    lo = min(lums) if lo is None else lo
    hi = max(lums) if hi is None else hi
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            if pick is not None and not pick(p):
                px[x, y] = p
                continue
            px[x, y] = ramp_colour(ramp, (luminance(p) - lo) / ((hi - lo) or 1.0)) + (p[3],)
    return out


def blank():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def put(px, x, y, rgb):
    px[x, y] = tuple(rgb) + (255,)


def save(img, rel):
    path = TEX / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    print("wrote", rel)


# ---------------------------------------------------------------------------------------------------------------
# Cast Iron
# ---------------------------------------------------------------------------------------------------------------

def flange():
    """A flat ring: a 12 px disc, a 4 px hole, a dark rim, and four dark bolt holes on the ring."""
    img = blank()
    px = img.load()
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d > 6.2:
                continue
            if d > 5.2:
                put(px, x, y, ramp_colour(GRAPHITE, 0.0))          # rim
            elif d < 2.1:
                continue                                            # centre hole
            elif d < 2.8:
                put(px, x, y, ramp_colour(GRAPHITE, 0.15))         # inner lip
            else:
                # face lit from the top-left, a little grain
                t = 0.78 + 0.05 * ((cx - x) + (cy - y)) / 6.0 + (noise(x, y, 7) - 0.5) * 0.1
                put(px, x, y, ramp_colour(GRAPHITE, t))
    for bx, by in ((7, 4), (8, 11), (4, 8), (11, 7)):
        put(px, bx, by, ramp_colour(GRAPHITE, 0.0))                 # the four bolt holes
    return img


# ---------------------------------------------------------------------------------------------------------------
# Firebrick
# ---------------------------------------------------------------------------------------------------------------

def is_brick(p):
    """Vanilla bricks: the red bricks run red over blue by 60+, the grey mortar by about 30."""
    return p[0] - p[2] >= 50


def firebricks(src):
    """Vanilla bricks with the red recoloured to the buff ramp and the grey mortar to the mortar colour."""
    img = recolour(src, BUFF, pick=is_brick)
    px = img.load()
    s = src.convert("RGBA").load()
    for y in range(16):
        for x in range(16):
            if not is_brick(s[x, y]):
                # mortar: the dark mortar colour with a little speckle from the source's own shading
                t = 0.85 + 0.35 * (luminance(s[x, y]) - 0.45)
                px[x, y] = tuple(min(255, round(c * t)) for c in MORTAR) + (255,)
    return img


def brick_pattern(row_h, brick_w, seed):
    """A running-bond pattern: rows of `row_h` px (the bottom one is the mortar line), bricks `brick_w` wide."""
    img = blank()
    px = img.load()
    for y in range(16):
        row = y // row_h
        for x in range(16):
            mortar_row = (y % row_h) == row_h - 1
            offset = (brick_w // 2) if row % 2 else 0
            mortar_col = ((x + offset) % brick_w) == brick_w - 1
            if mortar_row or mortar_col:
                put(px, x, y, tuple(round(c * (0.92 + 0.16 * noise(x, y, seed))) for c in MORTAR))
                continue
            brick = ((x + offset) // brick_w, row)
            base = 0.30 + 0.55 * noise(brick[0], brick[1], seed + 3)         # per-brick shade
            t = base + 0.22 * (noise(x, y, seed) - 0.5)                       # grain
            if y % row_h == 0:
                t += 0.15                                                     # lit top edge
            if y % row_h == row_h - 2:
                t -= 0.10                                                     # shaded bottom edge
            put(px, x, y, ramp_colour(BUFF, t))
    return img


def compressed_firebricks():
    """Denser bricks (2 px bricks rows of 4 px: 3 px brick + 1 px mortar, 4 px wide bricks) in a steel-grey frame."""
    img = brick_pattern(4, 4, 21)
    px = img.load()
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            put(px, x, y, FRAME)
    # steel-grey cross straps join the frame, like the Compressed machines' plates
    for i in range(1, 15):
        for x, y in ((i, 1), (1, i), (i, 14), (14, i)):
            c = px[x, y][:3]
            px[x, y] = tuple(round(a * 0.7 + b * 0.3) for a, b in zip(c, FRAME)) + (255,)
    return img


def firebrick_item(src):
    """Vanilla brick item in buff."""
    return recolour(src, BUFF)


def refractory_lining():
    """A curved panel: an arc band of 4 buff bricks (a quarter ring) with a graphite cast iron backing strip."""
    img = blank()
    px = img.load()
    cx, cy = 1.0, 15.0                      # the arc's centre, in the bottom left corner
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            ang = math.degrees(math.atan2(cy - y, x - cx))      # 0 (right) .. 90 (up)
            if not 0 <= ang <= 90 or d < 5.5 or d >= 13.5:
                continue
            if d < 6.5:
                # thin graphite inner rail
                put(px, x, y, ramp_colour(GRAPHITE, 0.55 + 0.3 * (noise(x, y, 35) - 0.5)))
            elif d < 10.5:
                idx = min(3, int(ang / 22.5))
                if idx > 0 and abs(ang - idx * 22.5) < 2.4 * 8.5 / d * 1.2 - 0.0 and abs(ang - idx * 22.5) < 3.4:
                    put(px, x, y, MORTAR)                       # the seam between two bricks
                    continue
                t = 0.35 + 0.16 * idx + (noise(x, y, 31) - 0.5) * 0.2
                if d < 7.5:
                    t += 0.18                                   # inner edge lit
                if d >= 9.5:
                    t -= 0.14                                   # outer edge shaded
                put(px, x, y, ramp_colour(BUFF, t))
            else:
                # the graphite backing strip around the outside of the arc
                t = 0.35 + 0.4 * (13.5 - d) / 3.0 + (noise(x, y, 33) - 0.5) * 0.12
                put(px, x, y, ramp_colour(GRAPHITE, t))
    return img


def casting_sand(src):
    """A damp sand mound: vanilla sand in tan, cut into a rounded heap with darker speckles."""
    img = blank()
    px = img.load()
    s = src.convert("RGBA").load()
    for y in range(16):
        for x in range(16):
            # mound: a half-ellipse resting on row 13
            if y > 13:
                continue
            h = 9.0 * max(0.0, 1.0 - ((x - 7.5) / 7.0) ** 2) ** 0.7
            if 13 - y > h:
                continue
            t = (luminance(s[x, y]) - 0.70) / 0.25 * 0.6 + 0.35
            t += 0.12 * (7.5 - x) / 7.5 * 0.5 + 0.08 * (y - 8) / 6.0      # lit from the top left, damp darker base
            if noise(x, y, 41) > 0.82:
                t -= 0.35                                                    # dark speckle
            put(px, x, y, ramp_colour(SAND, t))
    return img


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    with zipfile.ZipFile(jar) as z:
        def vanilla(rel):
            return Image.open(io.BytesIO(z.read("assets/minecraft/textures/" + rel))).convert("RGBA")
        nugget = vanilla("item/iron_nugget.png")
        bricks = vanilla("block/bricks.png")
        brick = vanilla("item/brick.png")
        clay = vanilla("item/clay_ball.png")
        sand = vanilla("block/sand.png")

    def mine(rel):
        return Image.open(TEX / rel).convert("RGBA")

    # Cast Iron
    save(recolour(mine("item/steel_ingot.png"), GRAPHITE), "item/cast_iron_ingot.png")
    save(recolour(nugget, GRAPHITE), "item/cast_iron_nugget.png")
    save(recolour(mine("item/steel_sheet.png"), GRAPHITE), "item/cast_iron_sheet.png")
    save(recolour(mine("item/steel_gear.png"), GRAPHITE), "item/cast_iron_gear.png")
    save(recolour(mine("block/steel_sheet_block.png"), GRAPHITE), "block/cast_iron_sheet_block.png")
    save(flange(), "item/cast_iron_flange.png")
    save(recolour(mine("item/iron_offcuts.png"), GRAPHITE), "item/cast_iron_offcuts.png")

    # Firebrick
    save(firebricks(bricks), "block/firebricks.png")
    save(compressed_firebricks(), "block/compressed_firebricks.png")
    save(firebrick_item(brick), "item/firebrick.png")
    save(recolour(clay, FIRECLAY), "item/fireclay_ball.png")
    save(refractory_lining(), "item/refractory_lining.png")
    save(casting_sand(sand), "item/casting_sand.png")
    save(recolour(mine("item/slag.png"), SLAG), "item/basic_slag.png")


if __name__ == "__main__":
    main()
