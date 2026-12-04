#!/usr/bin/env python3
"""Generates the ore refinery textures (16x16 PNGs) by recolouring vanilla textures.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_refinery_textures.py [path/to/minecraft_client.jar]

The vanilla client jar is found in the Gradle cache (neoformruntime/artifacts/minecraft_1.21.1_client.jar) unless a
path is given. Each texture is a Texture(...) entry in TEXTURES: a vanilla source, a luminance ramp and an output
path. Recolouring maps each opaque pixel's luminance (stretched to the source's own min/max) onto the ramp, so the
source's shading and pixel pattern survive and only the colour changes. Transparent pixels stay transparent.

Later stages extend this by adding entries (and ramps) to TEXTURES. The output PNGs are committed.
"""

import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"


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


class Texture:
    """One output: `source` (jar path), the ramp to map onto, and the path under assets/.../textures/.

    speckle: amplitude of a deterministic per-pixel brightness variation, for flat sources such as concrete.
    """

    def __init__(self, out, source, ramp, speckle=0):
        self.out = out
        self.source = source
        self.ramp = ramp
        self.speckle = speckle


TEXTURES = [
    Texture("item/brimstone.png", "assets/minecraft/textures/item/glowstone_dust.png", SULFUR),
    Texture("block/slag_gravel.png", "assets/minecraft/textures/block/gravel.png", SLAG_DARK),
    Texture("block/smooth_slag.png", "assets/minecraft/textures/block/smooth_stone.png", SLAG_STONE),
    Texture("block/slag_bricks.png", "assets/minecraft/textures/block/stone_bricks.png", SLAG_BRICK),
    Texture("block/slag_concrete.png", "assets/minecraft/textures/block/gray_concrete.png", SLAG_CONCRETE, speckle=0.12),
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


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    if not jar.exists():
        sys.exit("Minecraft client jar not found: %s (pass its path as the first argument)" % jar)
    with zipfile.ZipFile(jar) as z:
        for t in TEXTURES:
            img = Image.open(io.BytesIO(z.read(t.source)))
            dest = ASSETS / t.out
            dest.parent.mkdir(parents=True, exist_ok=True)
            recolour(img, t.ramp, t.speckle).save(dest)
            print("wrote", dest.relative_to(ROOT))


if __name__ == "__main__":
    main()
