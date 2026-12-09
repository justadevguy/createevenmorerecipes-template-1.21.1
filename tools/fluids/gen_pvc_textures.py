#!/usr/bin/env python3
"""Fluid Expansion F5p: assets of the PVC fluid tier (tank, pipe, encased pipe, glass pipe, pump, smart pipe, valve).

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_pvc_textures.py

Textures: every texture of the Steel fluid tank and pipe sets (`block/steel_{fluid_tank,fluid_pipe}/`) is recoloured
onto the white / light grey plastic ramp (`#8E8E88` shadow, `#B4B4AE`, `#D8D8D2`, `#F2F2EE` highlight): the luminance of
every GREY pixel (channel spread of at most 40) is stretched over the 1st to 99th percentile of all grey pixels of the
set (so the connected-texture sheets keep their relative brightness) and mapped onto the ramp. Pixels with colour (the
smart pipe's and valve's coloured parts) and alpha are kept. PVC has no steam engine, so no engine textures.
Models, blockstates, item models and loot tables are the Galvanized ones with `galvanized_` -> `pvc_` (the steam engine
and the compressed / canister / decor files are not copied). Sources are committed files of this mod, so a rerun is
deterministic and leaves `git status` clean.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEXTURES = ASSETS / "textures"
FOLDERS = ("fluid_tank", "fluid_pipe")
BLOCKS = ("encased_fluid_pipe", "fluid_pipe", "fluid_tank", "fluid_valve", "glass_fluid_pipe", "mechanical_pump",
          "smart_fluid_pipe")
ITEMS = ("fluid_pipe", "fluid_tank", "fluid_valve", "mechanical_pump", "smart_fluid_pipe")
MODEL_DIRS = ("encased_fluid_pipe", "fluid_pipe", "fluid_tank", "fluid_valve", "mechanical_pump", "smart_fluid_pipe")
GREY_SPREAD = 40
RAMP = [(0.0, (0x8E, 0x8E, 0x88)), (1 / 3, (0xB4, 0xB4, 0xAE)), (2 / 3, (0xD8, 0xD8, 0xD2)), (1.0, (0xF2, 0xF2, 0xEE))]


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def is_grey(p):
    return max(p[:3]) - min(p[:3]) <= GREY_SPREAD


def ramp_colour(t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(RAMP, RAMP[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0)
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return RAMP[-1][1]


def recolour_set(pairs):
    images = [(Image.open(src).convert("RGBA"), dst) for src, dst in pairs]
    lums = sorted(luminance(p) for img, _ in images for p in img.getdata() if p[3] > 0 and is_grey(p))
    lo = lums[int(len(lums) * 0.01)]
    hi = lums[min(len(lums) - 1, int(len(lums) * 0.99))]
    span = (hi - lo) or 1.0
    for img, dst in images:
        out = Image.new("RGBA", img.size)
        src_px, px = img.load(), out.load()
        for y in range(img.height):
            for x in range(img.width):
                p = src_px[x, y]
                if p[3] > 0 and is_grey(p):
                    px[x, y] = ramp_colour((luminance(p) - lo) / span) + (p[3],)
                else:
                    px[x, y] = p
        dst.parent.mkdir(parents=True, exist_ok=True)
        out.save(dst)


def copy_text(src, dst):
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(src.read_text().replace("galvanized_", "pvc_"))


def main():
    pairs = []
    for folder in FOLDERS:
        for src in sorted((TEXTURES / "block" / ("steel_" + folder)).glob("*.png")):
            pairs.append((src, TEXTURES / "block" / ("pvc_" + folder) / src.name))
    recolour_set(pairs)

    n = 0
    for b in BLOCKS:
        copy_text(ASSETS / "blockstates" / ("galvanized_%s.json" % b), ASSETS / "blockstates" / ("pvc_%s.json" % b))
        copy_text(DATA / "loot_table/blocks" / ("galvanized_%s.json" % b), DATA / "loot_table/blocks" / ("pvc_%s.json" % b))
        n += 2
    for i in ITEMS:
        copy_text(ASSETS / "models/item" / ("galvanized_%s.json" % i), ASSETS / "models/item" / ("pvc_%s.json" % i))
        n += 1
    for d in MODEL_DIRS:
        for src in sorted((ASSETS / "models/block" / ("galvanized_" + d)).rglob("*.json")):
            rel = src.relative_to(ASSETS / "models/block" / ("galvanized_" + d))
            copy_text(src, ASSETS / "models/block" / ("pvc_" + d) / rel)
            n += 1
    print("wrote %d textures and %d json files" % (len(pairs), n))


if __name__ == "__main__":
    main()
