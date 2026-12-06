#!/usr/bin/env python3
"""Generates the Extension Nozzle / Pressurized Nozzle vent textures. Never hand-edit the PNGs; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_nozzle_textures.py

Reads Create's andesite_casing.png from its jar in the Gradle cache. Its brown panel is replaced by a vent: open is a
dark grille (dark openings between grey bars, like the Encased Fan's opening), closed is solid slats. The Pressurized
Nozzle's pair is the same two recoloured onto the bronze/orange ramp of thermal_fan_extension/casing.png.
Output: textures/block/{extension_nozzle,pressurized_nozzle}/vent_{open,closed}.png
"""

import io
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"
CREATE_JARS = [p for p in sorted((Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar")) if not p.name.endswith("-sources.jar")]

DARK = [(14, 15, 15), (24, 26, 25), (36, 39, 38)]
BAR = [(143, 150, 145), (112, 117, 112), (88, 91, 88)]


def luminance(rgb):
    return (0.299 * rgb[0] + 0.587 * rgb[1] + 0.114 * rgb[2]) / 255.0


def is_grey(p):
    return abs(p[0] - p[2]) < 14 and p[3] > 0


def frame():
    z = zipfile.ZipFile(CREATE_JARS[0])
    src = Image.open(io.BytesIO(z.read("assets/create/textures/block/andesite_casing.png"))).convert("RGBA")
    out = src.copy()
    px = out.load()
    # keep the outer 2px grey frame, wipe the brown panel inside
    for y in range(16):
        for x in range(16):
            if 2 <= x <= 13 and 2 <= y <= 13 or not is_grey(src.getpixel((x, y))):
                px[x, y] = (*BAR[1], 255)
    return out


def vent(open_):
    img = frame()
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            slat = (y - 3) % 3 == 2  # every third row is a bar
            if open_:
                px[x, y] = (*(BAR[2] if slat else DARK[(x + y) % 2 if y > 5 else 0]), 255)
            else:
                shade = BAR[0] if (y - 3) % 3 == 0 else BAR[1] if (y - 3) % 3 == 1 else BAR[2]
                px[x, y] = (*shade, 255)
    # inner shadow line on the top and left of the vent recess
    for i in range(2, 14):
        px[i, 2] = (*BAR[2], 255)
        px[2, i] = (*BAR[2], 255)
    return img


def bronze_ramp():
    img = Image.open(ASSETS / "thermal_fan_extension/casing.png").convert("RGBA")
    cols = sorted({p[:3] for p in img.getdata()}, key=luminance)
    return [(i / (len(cols) - 1), c) for i, c in enumerate(cols)]


def recolour(img, ramp):
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3] == 0:
                continue
            t = (luminance(p) - lo) / (hi - lo or 1)
            for (t0, c0), (t1, c1) in zip(ramp, ramp[1:]):
                if t <= t1:
                    f = (t - t0) / (t1 - t0 or 1)
                    px[x, y] = tuple(round(c0[i] + (c1[i] - c0[i]) * f) for i in range(3)) + (255,)
                    break
    return out


def main():
    ramp = bronze_ramp()
    for name, open_ in (("vent_open", True), ("vent_closed", False)):
        img = vent(open_)
        for folder, tex in (("extension_nozzle", img), ("pressurized_nozzle", recolour(img, ramp))):
            path = ASSETS / folder / f"{name}.png"
            path.parent.mkdir(parents=True, exist_ok=True)
            tex.save(path)
            print("wrote", path.relative_to(ROOT))


if __name__ == "__main__":
    main()
