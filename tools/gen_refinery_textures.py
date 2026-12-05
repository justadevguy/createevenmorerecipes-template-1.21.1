#!/usr/bin/env python3
"""Generates the ore refinery textures (16x16 PNGs) by recolouring vanilla textures.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_refinery_textures.py [path/to/minecraft_client.jar]

The vanilla client jar is found in the Gradle cache (neoformruntime/artifacts/minecraft_1.21.1_client.jar) unless a
path is given. Each texture is a Texture(...) entry in TEXTURES: a vanilla source, a luminance ramp and an output
path. Recolouring maps each opaque pixel's luminance (stretched to the source's own min/max) onto the ramp, so the
source's shading and pixel pattern survive and only the colour changes. Transparent pixels stay transparent.

Later stages extend this by adding entries (and ramps) to TEXTURES. The output PNGs are committed.

Pure and Flawless Crystals are derived from each metal's existing item/<metal>_crystal.png by
pure_crystal / flawless_crystal below, not from a vanilla source.
"""

import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
CREATE_JARS = sorted((Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar"))


# --------------------------------------------------------------------------------------------------------------------
# Ramps: (position 0..1, (r, g, b)) stops, interpolated linearly
# --------------------------------------------------------------------------------------------------------------------

# Slag is a very dark brown (see textures/item/slag.png); the blocks run lighter so they stay readable.
SLAG_DARK = [(0.0, (16, 9, 7)), (0.5, (40, 25, 19)), (1.0, (72, 46, 35))]
SLAG_STONE = [(0.0, (26, 17, 14)), (0.5, (58, 40, 31)), (1.0, (98, 71, 55))]
SLAG_BRICK = [(0.0, (22, 14, 11)), (0.5, (66, 44, 34)), (1.0, (112, 80, 62))]
SLAG_CONCRETE = [(0.0, (74, 62, 57)), (1.0, (92, 78, 71))]
# Sulfur: a deep ochre shadow up to a bright lemon highlight.
SULFUR = [(0.0, (112, 98, 10)), (0.45, (200, 190, 34)), (1.0, (250, 248, 120))]
# Compressed Centrifuge frame: Create's casings in dark copper and crimson, like the other compressed machines.
DARK_COPPER = [(0.0, (30, 15, 10)), (0.5, (86, 46, 28)), (1.0, (140, 88, 60))]
CRIMSON_COPPER = [(0.0, (58, 20, 18)), (0.5, (120, 45, 36)), (1.0, (176, 84, 66))]
# Centrifuge drums, shaded by the stripe pattern in draw_drum / draw_drum_top.
DRUM_COPPER = [(0.0, (104, 48, 26)), (0.5, (184, 104, 64)), (1.0, (236, 164, 116))]
DRUM_CRIMSON = [(0.0, (52, 14, 16)), (0.5, (112, 32, 30)), (1.0, (172, 70, 58))]
# Flotation Cell froth: a cream foam, pinker on the Compressed cell.
FROTH_CREAM = [(0.0, (150, 144, 112)), (0.5, (222, 216, 190)), (1.0, (255, 254, 244))]
FROTH_PINK = [(0.0, (140, 86, 80)), (0.5, (208, 160, 150)), (1.0, (250, 230, 222))]

# Autoclave: dark steel plates with riveted seams, a porthole glowing ember orange and a pressure gauge. The Compressed
# Autoclave runs the same drawings through Blazesteel's colours (its sheet block: ember browns and a gold glow).
# Shade values are fixed by the draw functions (0 outline, 0.12 plate, 0.22 ring, 0.26 rivet, 0.5-1 glass or dial face),
# so the stops are where each colour sits, not a gradient.
CASING_STEEL = [(0.0, (20, 22, 26)), (0.3, (38, 41, 47)), (0.55, (72, 78, 88)), (0.8, (120, 130, 146)), (1.0, (170, 182, 200))]
CASING_EMBER = [(0.0, (22, 14, 16)), (0.3, (46, 26, 28)), (0.55, (73, 39, 34)), (0.8, (107, 50, 36)), (1.0, (255, 170, 60))]
PORTHOLE_STEEL = [(0.0, (14, 15, 18)), (0.12, (58, 63, 72)), (0.22, (112, 122, 138)), (0.26, (170, 182, 200)),
                  (0.5, (110, 36, 10)), (0.75, (232, 104, 24)), (1.0, (255, 216, 120))]
PORTHOLE_EMBER = [(0.0, (22, 12, 14)), (0.12, (66, 36, 34)), (0.22, (122, 62, 44)), (0.26, (244, 143, 50)),
                  (0.5, (150, 34, 8)), (0.75, (255, 120, 28)), (1.0, (255, 238, 160))]
GAUGE_STEEL = [(0.0, (14, 15, 18)), (0.12, (58, 63, 72)), (0.22, (112, 122, 138)), (0.6, (214, 208, 190)), (1.0, (214, 60, 40))]
GAUGE_EMBER = [(0.0, (22, 12, 14)), (0.12, (66, 36, 34)), (0.22, (122, 62, 44)), (0.6, (236, 214, 170)), (1.0, (255, 120, 28))]


class Texture:
    """One output: `source` (jar path), the ramp to map onto, and the path under assets/.../textures/.

    speckle: amplitude of a deterministic per-pixel brightness variation, for flat sources such as concrete.
    """

    def __init__(self, out, source, ramp, speckle=0):
        self.out = out
        self.source = source
        self.ramp = ramp
        self.speckle = speckle


class Drawn:
    """One output drawn by a function (`draw(x, y)` returns a 0..1 shade, or None for a transparent pixel)."""

    def __init__(self, out, draw, ramp):
        self.out = out
        self.draw = draw
        self.ramp = ramp


def draw_drum(x, y):
    """Side of the drum: vertical stripes (so rotation reads) between two dark rims."""
    if y in (0, 15):
        return 0.0
    if y in (1, 14):
        return 0.25
    return (0.35, 0.75, 1.0, 0.75)[x % 4]


def draw_drum_top(x, y):
    """Top and bottom of the drum: a hub with four spokes and a rim, so a spinning drum is visible from above."""
    dx, dy = min(x, 15 - x), min(y, 15 - y)
    if min(dx, dy) == 0:
        return 0.0
    if min(dx, dy) == 1:
        return 0.3
    if 6 <= x <= 9 and 6 <= y <= 9:
        return 1.0
    if 7 <= x <= 8 or 7 <= y <= 8:
        return 0.8
    return 0.45


# Bubble centres and radii of the Flotation Cell froth.
FROTH_BUBBLES = [(3, 3, 3), (10, 2, 2), (13, 6, 2), (6, 8, 3), (1, 11, 2), (11, 12, 3), (6, 14, 2), (14, 14, 1)]


def draw_froth(x, y):
    """Foam: a mottled surface with round bubbles, each a dark rim round a bright middle."""
    for cx, cy, r in FROTH_BUBBLES:
        d2 = (x - cx) ** 2 + (y - cy) ** 2
        if d2 <= (r - 1) ** 2 + 1:
            return 1.0 if (x + y) % 2 == 0 or d2 < 2 else 0.9
        if d2 <= r * r + 1:
            return 0.2
    return 0.55 + 0.2 * (((x * 73856093) ^ (y * 19349663)) % 7) / 6.0


def _noise(x, y, salt=0):
    return ((x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)) % 1000 / 1000.0


def draw_autoclave_casing(x, y):
    """Riveted steel plate: two horizontal weld seams, rivet rows with a shadow under each, darker side edges."""
    if y == 5 or y == 10:
        return 0.12
    if y == 6 or y == 11:
        return 0.78
    if y in (3, 8, 13) and x in (2, 6, 10, 14):
        return 1.0
    if y in (4, 9, 14) and x in (2, 6, 10, 14):
        return 0.28
    if x in (0, 15):
        return 0.38
    return 0.52 + 0.1 * _noise(x, y)


def draw_autoclave_base(x, y):
    """Flange plate: bolts in the corners and along the edges, a dark rim (rows 14 and 15 are its side face)."""
    if y == 15 or x in (0, 15) or y == 0:
        return 0.25
    if y == 14:
        return 0.45
    if (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13), (8, 2), (8, 13), (2, 8), (13, 8)):
        return 1.0
    if (x - 1, y - 1) in ((2, 2), (13, 2), (2, 13), (13, 13), (8, 2), (8, 13), (2, 8), (13, 8)):
        return 0.2
    return 0.5 + 0.08 * _noise(x, y, 1)


def draw_porthole(x, y):
    """An 8x8 plate (pixels 4 to 11): a round glass lit from inside, ring, rivets in the corners. Rest is plain."""
    if not (4 <= x <= 11 and 4 <= y <= 11):
        return 0.12
    d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
    if d <= 2.6:
        if d > 2.1:
            return 0.5
        if (x, y) in ((5, 6), (6, 5), (5, 5)):
            return 1.0  # glint on the glass
        return 0.6 + 0.4 * (1 - d / 2.1)
    if d <= 3.7:
        return 0.22 if (x + y) <= 15 else 0.12
    if d > 4.6:
        return 0.26  # corner rivets
    return 0.12


def draw_gauge(x, y):
    """An 8x8 plate (pixels 4 to 11): a cream dial in a dark rim, one diagonal needle from the centre to the upper
    right and a red danger arc down the right edge. No other dark pixels, so it never reads as a face."""
    if not (4 <= x <= 11 and 4 <= y <= 11):
        return 0.12
    d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
    if d > 4.6:
        return 0.12
    if d > 3.5:
        return 0.05  # dark rim
    if (x, y) in ((10, 7), (10, 8), (10, 9), (9, 10)):
        return 1.0  # danger arc
    if (x, y) in ((7, 8), (8, 7), (9, 6)):
        return 0.0  # needle
    return 0.6


DRAWN = [
    Drawn("block/flotation_cell/froth.png", draw_froth, FROTH_CREAM),
    Drawn("block/compressed_flotation_cell/froth.png", draw_froth, FROTH_PINK),
    Drawn("block/centrifuge/drum.png", draw_drum, DRUM_COPPER),
    Drawn("block/centrifuge/drum_top.png", draw_drum_top, DRUM_COPPER),
    Drawn("block/compressed_centrifuge/drum.png", draw_drum, DRUM_CRIMSON),
    Drawn("block/compressed_centrifuge/drum_top.png", draw_drum_top, DRUM_CRIMSON),
    Drawn("block/autoclave/casing.png", draw_autoclave_casing, CASING_STEEL),
    Drawn("block/autoclave/base.png", draw_autoclave_base, CASING_STEEL),
    Drawn("block/autoclave/porthole.png", draw_porthole, PORTHOLE_STEEL),
    Drawn("block/autoclave/gauge.png", draw_gauge, GAUGE_STEEL),
    Drawn("block/compressed_autoclave/casing.png", draw_autoclave_casing, CASING_EMBER),
    Drawn("block/compressed_autoclave/base.png", draw_autoclave_base, CASING_EMBER),
    Drawn("block/compressed_autoclave/porthole.png", draw_porthole, PORTHOLE_EMBER),
    Drawn("block/compressed_autoclave/gauge.png", draw_gauge, GAUGE_EMBER),
]

# Sources starting with "create:" come from Create's jar (assets/create/...), the rest from the Minecraft client jar.
TEXTURES = [
    Texture("item/brimstone.png", "assets/minecraft/textures/item/glowstone_dust.png", SULFUR),
    Texture("block/slag_gravel.png", "assets/minecraft/textures/block/gravel.png", SLAG_DARK),
    Texture("block/smooth_slag.png", "assets/minecraft/textures/block/smooth_stone.png", SLAG_STONE),
    Texture("block/slag_bricks.png", "assets/minecraft/textures/block/stone_bricks.png", SLAG_BRICK),
    Texture("block/slag_concrete.png", "assets/minecraft/textures/block/gray_concrete.png", SLAG_CONCRETE, speckle=0.12),
    Texture("block/compressed_centrifuge/base.png", "create:assets/create/textures/block/andesite_casing.png", DARK_COPPER),
    Texture("block/compressed_centrifuge/casing.png", "create:assets/create/textures/block/brass_casing.png", CRIMSON_COPPER),
    Texture("block/compressed_flotation_cell/base.png", "create:assets/create/textures/block/brass_casing.png", DARK_COPPER),
    Texture("block/compressed_flotation_cell/casing.png", "create:assets/create/textures/block/copper_casing.png", CRIMSON_COPPER),
]


# --------------------------------------------------------------------------------------------------------------------
# Recolouring
# --------------------------------------------------------------------------------------------------------------------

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


def recolour(img, ramp, speckle=0):
    """Map each opaque pixel's luminance (stretched over the image's own range) onto the ramp."""
    img = img.convert("RGBA")
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    px = out.load()
    src = img.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                px[x, y] = (0, 0, 0, 0)
                continue
            t = (luminance(p) - lo) / span
            if speckle:
                # A fixed hash of the position, so the output never changes between runs.
                t += speckle * (((x * 73856093) ^ (y * 19349663)) % 1000 / 1000.0 - 0.5)
            px[x, y] = ramp_colour(ramp, t) + (p[3],)
    return out


def render(draw, ramp):
    out = Image.new("RGBA", (16, 16))
    px = out.load()
    for y in range(16):
        for x in range(16):
            shade = draw(x, y)
            px[x, y] = (0, 0, 0, 0) if shade is None else ramp_colour(ramp, shade) + (255,)
    return out


# --------------------------------------------------------------------------------------------------------------------
# Pure and Flawless Crystals
# --------------------------------------------------------------------------------------------------------------------

CRYSTAL_METALS = ("iron", "copper", "gold", "zinc", "tin", "lead", "silver", "nickel", "aluminum", "uranium",
                  "osmium", "netherite")


def _lift(c, toward_white, contrast):
    """Raise contrast around mid grey, then blend toward white."""
    out = []
    for v in c[:3]:
        v = 128 + (v - 128) * contrast
        v = v + (255 - v) * toward_white
        out.append(max(0, min(255, round(v))))
    return tuple(out)


def _glint_spots(img):
    """Opaque pixels brighter than most, in a fixed order (top-left first), for glints and sparkles."""
    px = img.load()
    spots = [(luminance(px[x, y]), y, x) for y in range(img.height) for x in range(img.width)
             if px[x, y][3] > 0 and luminance(px[x, y]) > 0.75]
    return [(x, y) for _, y, x in sorted(spots, key=lambda t: (t[1], t[2]))]


def pure_crystal(img):
    """Brighter, higher contrast, the dark outline kept (but lifted a touch) and two white glint pixels."""
    img = img.convert("RGBA")
    out = img.copy()
    px, src = out.load(), img.load()
    for y in range(16):
        for x in range(16):
            p = src[x, y]
            if p[3]:
                px[x, y] = _lift(p, 0.12, 1.35) + (p[3],)
    spots = _glint_spots(img)
    # Two glints, spread apart: the first bright spot and the last one that is at least 4 pixels away.
    if spots:
        picks = [spots[0]]
        for s in reversed(spots):
            if abs(s[0] - picks[0][0]) + abs(s[1] - picks[0][1]) >= 4:
                picks.append(s)
                break
        for x, y in picks[:2]:
            px[x, y] = (255, 255, 255, 255)
    return out


def flawless_crystal(img):
    """The brightest: near-white body highlights, four white sparkles and a faint pale glow around the outline."""
    img = img.convert("RGBA")
    pure = pure_crystal(img)
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px, src = out.load(), pure.load()
    base = img.load()
    for y in range(16):
        for x in range(16):
            p = src[x, y]
            if p[3]:
                # The dark outline keeps its colour so the crystal stays crisp inside its glow.
                px[x, y] = (p[:3] if luminance(p) < 0.22 else _lift(p, 0.25, 1.1)) + (255,)
    # Glow: transparent pixels next to the crystal become a translucent pale halo tinted by the crystal's light.
    solid = [[base[x, y][3] > 0 for x in range(16)] for y in range(16)]
    for y in range(16):
        for x in range(16):
            if solid[y][x]:
                continue
            near = sum(1 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
                       if 0 <= x + dx < 16 and 0 <= y + dy < 16 and solid[y + dy][x + dx])
            if near:
                px[x, y] = (255, 250, 235, 36 + 22 * min(near, 2))
    spots = _glint_spots(img)
    for x, y in spots[::max(1, len(spots) // 4)][:4]:
        px[x, y] = (255, 255, 255, 255)
    return out


# --------------------------------------------------------------------------------------------------------------------
# Casting molds: a dark slag tray with the shape pressed into it
# --------------------------------------------------------------------------------------------------------------------

MOLD_RAMP = [(0.0, (14, 8, 6)), (0.3, (38, 24, 18)), (0.75, (88, 62, 48)), (1.0, (128, 94, 74))]


def _rect(x0, y0, x1, y1):
    return lambda x, y: x0 <= x <= x1 and y0 <= y <= y1


# name -> (tray rectangle, imprint mask). Tray rectangles are (x0, y0, x1, y1), inclusive.
MOLDS = {
    "ingot_mold": ((1, 4, 14, 11), lambda x, y: (4 <= x <= 11 and 6 <= y <= 9) and not (
        (y == 6 and x in (4, 11)) or (y == 9 and x in (4, 11)))),
    "nugget_mold": ((3, 4, 12, 11), lambda x, y: (6 <= x <= 9 and 6 <= y <= 9) and not (
        (x in (6, 9)) and (y in (6, 9)))),
    "sheet_mold": ((1, 3, 14, 12), lambda x, y: 3 <= x <= 12 and 6 <= y <= 9),
    "block_mold": ((1, 1, 14, 14), lambda x, y: 3 <= x <= 12 and 3 <= y <= 12),
}


def mold_shade(tray, mask):
    x0, y0, x1, y1 = tray

    def draw(x, y):
        if not (x0 <= x <= x1 and y0 <= y <= y1):
            return None
        if x in (x0, x1) or y in (y0, y1):
            return 0.0  # outline
        if mask(x, y):
            # Shadow along the top and left edges of the imprint, a flat dark floor elsewhere.
            return 0.0 if not mask(x, y - 1) or not mask(x - 1, y) else 0.06 + 0.012 * y
        if mask(x, y - 1) or mask(x - 1, y):
            return 1.0  # lit lip along the bottom and right of the imprint
        if x in (x0 + 1,) or y in (y0 + 1,):
            return 0.85  # lit rim, top-left
        if x == x1 - 1 or y == y1 - 1:
            return 0.4  # shaded rim, bottom-right
        return 0.55
    return draw


def write_molds():
    for name, (tray, mask) in MOLDS.items():
        dest = ASSETS / "item" / (name + ".png")
        render(mold_shade(tray, mask), MOLD_RAMP).save(dest)
        print("wrote", dest.relative_to(ROOT))


# --------------------------------------------------------------------------------------------------------------------
# Molten metal fluid textures: vanilla lava as bright grayscale, so a tint reads as glowing metal
# --------------------------------------------------------------------------------------------------------------------

MOLTEN = [("block/lava_still", "block/fluid/molten_still"), ("block/lava_flow", "block/fluid/molten_flow")]


def glow_grayscale(img):
    """Luminance stretched over the whole sheet and mapped to 0.72..1.0 grey (never dark, so tints stay vivid)."""
    img = img.convert("RGBA")
    lums = [luminance(p) for p in img.getdata()]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    out.putdata([(lambda g: (g, g, g, p[3]))(round(255 * (0.72 + 0.28 * (luminance(p) - lo) / span)))
                 for p in img.getdata()])
    return out


def write_molten(mc):
    for src, out in MOLTEN:
        base = "assets/minecraft/textures/" + src + ".png"
        dest = ASSETS / (out + ".png")
        dest.parent.mkdir(parents=True, exist_ok=True)
        glow_grayscale(Image.open(io.BytesIO(mc.read(base)))).save(dest)
        # Same animation as lava.
        (ASSETS / (out + ".png.mcmeta")).write_bytes(mc.read(base + ".mcmeta"))
        print("wrote", dest.relative_to(ROOT))


def write_crystal_tiers():
    for m in CRYSTAL_METALS:
        src = Image.open(ASSETS / "item" / (m + "_crystal.png"))
        for name, fn in (("pure_", pure_crystal), ("flawless_", flawless_crystal)):
            dest = ASSETS / "item" / (name + m + "_crystal.png")
            fn(src).save(dest)
            print("wrote", dest.relative_to(ROOT))


# --------------------------------------------------------------------------------------------------------------------
# Alloy Crystals: iron_crystal.png recoloured through a dark-outline / base / highlight ramp per alloy
# --------------------------------------------------------------------------------------------------------------------

def _alloy_ramp(base):
    dark = tuple(round(v * 0.22) for v in base)
    light = tuple(round(v + (255 - v) * 0.6) for v in base)
    return [(0.0, dark), (0.5, base), (1.0, light)]


ALLOY_CRYSTALS = {
    "bronze": _alloy_ramp((201, 138, 75)),
    "steel": _alloy_ramp((140, 147, 156)),
    "electrum": _alloy_ramp((230, 210, 122)),
    # Dark ember, like blazesteel_ingot.png.
    "blazesteel": [(0.0, (36, 22, 26)), (0.5, (132, 56, 33)), (1.0, (255, 208, 112))],
}


def write_alloy_crystals():
    src = Image.open(ASSETS / "item/iron_crystal.png")
    for name, ramp in ALLOY_CRYSTALS.items():
        dest = ASSETS / "item" / (name + "_crystal.png")
        recolour(src, ramp).save(dest)
        print("wrote", dest.relative_to(ROOT))


# --------------------------------------------------------------------------------------------------------------------
# Metallic Sludge: a dark grey-brown lump with metallic flecks
# --------------------------------------------------------------------------------------------------------------------

SLUDGE_RAMP = [(0.0, (22, 19, 16)), (0.5, (62, 55, 46)), (1.0, (104, 94, 80))]
# Row -> (first, last) opaque x of the lump, an irregular blob in the middle of the tile.
SLUDGE_ROWS = {3: (6, 9), 4: (4, 11), 5: (3, 12), 6: (2, 13), 7: (2, 13), 8: (2, 13), 9: (3, 13), 10: (3, 12),
               11: (4, 11), 12: (6, 10)}
# (x, y) -> fleck colour: iron grey, copper, gold, pale steel.
SLUDGE_FLECKS = {(5, 5): (176, 180, 188), (9, 4): (190, 118, 70), (11, 7): (222, 188, 82), (4, 8): (150, 156, 166),
                 (8, 8): (190, 118, 70), (6, 10): (176, 180, 188), (11, 10): (222, 188, 82), (7, 6): (224, 228, 236)}


def sludge_shade(x, y):
    """Lit from the top-left: a light top-left edge, a dark bottom-right edge, and a bit of speckle between."""
    if y not in SLUDGE_ROWS or not SLUDGE_ROWS[y][0] <= x <= SLUDGE_ROWS[y][1]:
        return None
    x0, x1 = SLUDGE_ROWS[y]
    shade = 0.5 + 0.1 * (((x * 7 + y * 13) % 5) - 2) / 2
    if y == min(SLUDGE_ROWS) or x == x0 and y < 8:
        shade += 0.3
    if y == max(SLUDGE_ROWS) or x == x1 or y + 1 not in SLUDGE_ROWS or x > SLUDGE_ROWS[y + 1][1]:
        shade -= 0.35
    return max(0.0, min(1.0, shade))


def write_sludge():
    img = render(sludge_shade, SLUDGE_RAMP)
    px = img.load()
    for (x, y), colour in SLUDGE_FLECKS.items():
        if px[x, y][3]:
            px[x, y] = colour + (255,)
    dest = ASSETS / "item/metallic_sludge.png"
    img.save(dest)
    print("wrote", dest.relative_to(ROOT))


# --------------------------------------------------------------------------------------------------------------------
# Gem line: ore chunks, grit, rough gems and flawless rough gems
# --------------------------------------------------------------------------------------------------------------------

# gem id -> (vanilla item texture, fleck/grit colour, chunk stone ramp)
STONE_CHUNK = [(0.0, (26, 26, 28)), (0.5, (104, 104, 108)), (1.0, (158, 158, 162))]
NETHERRACK_CHUNK = [(0.0, (46, 16, 16)), (0.5, (108, 46, 44)), (1.0, (156, 80, 74))]
CALCITE_CHUNK = [(0.0, (38, 30, 46)), (0.5, (92, 78, 108)), (1.0, (140, 124, 156))]
GEM_TEXTURES = {
    "diamond": ("diamond", (74, 237, 217), STONE_CHUNK),
    "emerald": ("emerald", (23, 221, 98), STONE_CHUNK),
    "lapis": ("lapis_lazuli", (52, 94, 195), STONE_CHUNK),
    "redstone": ("redstone", (208, 24, 24), STONE_CHUNK),
    "quartz": ("quartz", (232, 226, 212), NETHERRACK_CHUNK),
    "amethyst": ("amethyst_shard", (156, 111, 214), CALCITE_CHUNK),
}
# Row -> (first, last) opaque x of the chunk, a chunky lump slightly different from the sludge's.
CHUNK_ROWS = {2: (7, 10), 3: (5, 11), 4: (3, 12), 5: (2, 13), 6: (2, 13), 7: (1, 13), 8: (2, 14), 9: (2, 14),
              10: (3, 13), 11: (3, 12), 12: (4, 11), 13: (6, 9)}


def _hash(x, y, salt=0):
    return ((x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)) % 1000


def chunk_image(stone_ramp, fleck):
    """A stone lump lit from the top-left with flecks of the gem's colour (dark, base and light variants)."""
    def shade(x, y):
        if y not in CHUNK_ROWS or not CHUNK_ROWS[y][0] <= x <= CHUNK_ROWS[y][1]:
            return None
        x0, x1 = CHUNK_ROWS[y]
        v = 0.5 + 0.22 * (_hash(x, y) / 1000.0 - 0.5)
        if y == min(CHUNK_ROWS) or (x == x0 and y < 9):
            v += 0.3
        if y == max(CHUNK_ROWS) or x == x1 or y + 1 not in CHUNK_ROWS or x > CHUNK_ROWS[y + 1][1]:
            v -= 0.38
        return max(0.0, min(1.0, v))
    img = render(shade, stone_ramp)
    px = img.load()
    dark = tuple(round(v * 0.55) for v in fleck)
    light = tuple(round(v + (255 - v) * 0.55) for v in fleck)
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and 3 <= y <= 12 and 3 <= x <= 12 and _hash(x, y, 5) % 5 == 0:
                px[x, y] = (light if _hash(x, y, 9) % 3 == 0 else fleck if _hash(x, y, 9) % 3 == 1 else dark) + (255,)
    return img


def grit_image(src, fleck):
    """Our ore dust's pile and speckle pattern in the gem's colour."""
    return recolour(src, _alloy_ramp(fleck))


def _desaturate(c, amount, grey_blend=0.0, contrast=1.0):
    lum = round(0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2])
    out = []
    for v in c[:3]:
        v = v + (lum - v) * amount
        v = 128 + (v - 128) * contrast
        v = v + (178 - v) * grey_blend
        out.append(max(0, min(255, round(v))))
    return tuple(out)


def _edge_pixels(img):
    px = img.load()
    edge = []
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and any(not (0 <= x + dx < 16 and 0 <= y + dy < 16) or px[x + dx, y + dy][3] == 0
                                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edge.append((x, y))
    return edge


def rough_gem(img):
    """The gem uncut: washed out, clouded with grey patches and chipped around the edge."""
    img = img.convert("RGBA")
    out = img.copy()
    px = out.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3]:
                grey = 0.28 if _hash(x, y, 3) % 4 == 0 else 0.1
                px[x, y] = _desaturate(p, 0.5, grey, 0.8) + (p[3],)
    for x, y in _edge_pixels(img):
        if _hash(x, y, 7) < 260:
            px[x, y] = (0, 0, 0, 0)
    return out


def flawless_rough_gem(img):
    """Cleaner and brighter than the rough gem, barely chipped, with white sparkles."""
    img = img.convert("RGBA")
    out = img.copy()
    px = out.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3]:
                px[x, y] = _desaturate(p, 0.2, 0.0, 1.05) + (p[3],)
                px[x, y] = _lift(px[x, y], 0.14, 1.0) + (p[3],)
    for x, y in _edge_pixels(img):
        if _hash(x, y, 7) < 90:
            px[x, y] = (0, 0, 0, 0)
    # Sparkles on the brightest pixels, spread apart.
    lit = sorted(((luminance(px[x, y]), y, x) for y in range(16) for x in range(16) if px[x, y][3]), reverse=True)
    picks = []
    for _, y, x in lit:
        if all(abs(x - a) + abs(y - b) >= 4 for a, b in picks):
            picks.append((x, y))
        if len(picks) == 3:
            break
    for x, y in picks:
        px[x, y] = (255, 255, 255, 255)
    return out


def write_gems(mc):
    ore_dust = Image.open(ASSETS / "item/iron_ore_dust.png")
    for gem, (source, fleck, stone) in GEM_TEXTURES.items():
        base = Image.open(io.BytesIO(mc.read("assets/minecraft/textures/item/" + source + ".png")))
        outs = {gem + "_ore_chunk": chunk_image(stone, fleck), gem + "_grit": grit_image(ore_dust, fleck),
                "rough_" + gem: rough_gem(base), "flawless_rough_" + gem: flawless_rough_gem(base)}
        for name, img in outs.items():
            dest = ASSETS / "item" / (name + ".png")
            img.save(dest)
            print("wrote", dest.relative_to(ROOT))


# --------------------------------------------------------------------------------------------------------------------
# Ore Concentrates: the metal's Ore Dust (or the gem's grit) after froth flotation, a denser, darker, wetter heap
# --------------------------------------------------------------------------------------------------------------------

CONCENTRATE_METALS = CRYSTAL_METALS
CONCENTRATE_GEMS = ("diamond", "emerald", "lapis", "redstone", "quartz", "amethyst")
FROTH = (238, 248, 255)


def concentrate(img):
    """A smaller, darker, more saturated heap than the dust: the heap is trimmed by a pixel on each side and on top,
    the body is darkened and saturated (the dust's pale highlights become mid tones), the lit top edge gets a wet
    sheen and a few near-white froth bubbles are dotted over it."""
    img = img.convert("RGBA")
    src = img.load()
    rows = {}
    for y in range(16):
        xs = [x for x in range(16) if src[x, y][3]]
        if xs:
            rows[y] = (min(xs), max(xs))
    top = min(rows)
    out = Image.new("RGBA", img.size)
    px = out.load()
    body = []
    for y, (x0, x1) in rows.items():
        if y == top:
            continue
        if x1 - x0 + 1 >= 10:
            x0, x1 = x0 + 1, x1 - 1
        for x in range(x0, x1 + 1):
            p = src[x, y]
            lum = luminance(p)
            if lum < 0.2:
                # The outline and the shaded base stay dark.
                px[x, y] = tuple(round(v * 0.8) for v in p[:3]) + (255,)
                continue
            grey = 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]
            c = [grey + (v - grey) * 1.35 for v in p[:3]]
            c = [max(0, min(255, round(v * 0.62))) for v in c]
            px[x, y] = tuple(c) + (255,)
            body.append((x, y))
    first_body = min(y for _, y in body)
    for x, y in body:
        below_edge = (x, y - 1) not in body
        if below_edge and y == first_body:
            # Wet sheen along the top of the heap.
            px[x, y] = _lift(px[x, y], 0.45, 1.1) + (255,)
    # Froth bubbles on fixed pseudo-random spots, kept apart so they read as separate highlights.
    picks = []
    for x, y in sorted(body, key=lambda t: _hash(t[0], t[1], 11)):
        if all(abs(x - a) + abs(y - b) >= 4 for a, b in picks):
            picks.append((x, y))
        if len(picks) == 4:
            break
    for i, (x, y) in enumerate(picks):
        px[x, y] = FROTH + (255,)
    return out


def write_concentrates():
    for m in CONCENTRATE_METALS:
        dest = ASSETS / "item" / (m + "_concentrate.png")
        concentrate(Image.open(ASSETS / "item" / (m + "_ore_dust.png"))).save(dest)
        print("wrote", dest.relative_to(ROOT))
    for g in CONCENTRATE_GEMS:
        dest = ASSETS / "item" / (g + "_concentrate.png")
        concentrate(Image.open(ASSETS / "item" / (g + "_grit.png"))).save(dest)
        print("wrote", dest.relative_to(ROOT))


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    if not jar.exists():
        sys.exit("Minecraft client jar not found: %s (pass its path as the first argument)" % jar)
    if not CREATE_JARS:
        sys.exit("Create's jar not found in the Gradle cache (run ./gradlew build once)")
    with zipfile.ZipFile(jar) as mc, zipfile.ZipFile(CREATE_JARS[-1]) as create:
        for t in TEXTURES:
            if t.source.startswith("create:"):
                img = Image.open(io.BytesIO(create.read(t.source[len("create:"):])))
            else:
                img = Image.open(io.BytesIO(mc.read(t.source)))
            dest = ASSETS / t.out
            dest.parent.mkdir(parents=True, exist_ok=True)
            recolour(img, t.ramp, t.speckle).save(dest)
            print("wrote", dest.relative_to(ROOT))
        write_molten(mc)
        write_gems(mc)
    for d in DRAWN:
        dest = ASSETS / d.out
        dest.parent.mkdir(parents=True, exist_ok=True)
        render(d.draw, d.ramp).save(dest)
        print("wrote", dest.relative_to(ROOT))
    write_crystal_tiers()
    write_alloy_crystals()
    write_molds()
    write_sludge()
    write_concentrates()


if __name__ == "__main__":
    main()
