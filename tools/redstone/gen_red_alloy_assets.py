#!/usr/bin/env python3
"""Generates the Red Alloy textures and item models (R8, see guide/systems/redstone.md): red_alloy_ingot, red_alloy_sheet,
red_alloy_wire. Usage (repo root, needs Pillow): python3 tools/redstone/gen_red_alloy_assets.py [path/to/minecraft_client.jar]

Each texture is a source texture (vanilla copper ingot, this mod's Bronze Sheet and Steel Wire) mapped by luminance onto a
deep red-copper ramp (0xB3302A with copper highlights). Deterministic.
"""
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/item"
MODELS = ASSETS / "models/item"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"

RAMP = [(0.0, (0x4A, 0x12, 0x14)), (0.45, (0xB3, 0x30, 0x2A)), (0.8, (0xD2, 0x5A, 0x3C)), (1.0, (0xF0, 0xA0, 0x6C))]


def sample(t):
    for (p0, c0), (p1, c1) in zip(RAMP, RAMP[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0)
            return tuple(int(round(c0[i] + (c1[i] - c0[i]) * f)) for i in range(3))
    return RAMP[-1][1]


def recolor(img):
    img = img.convert("RGBA")
    px = img.load()
    lum = lambda p: 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]
    ls = [lum(px[x, y]) for x in range(16) for y in range(16) if px[x, y][3] > 0]
    lo, hi = min(ls), max(ls)
    for x in range(16):
        for y in range(16):
            p = px[x, y]
            if p[3]:
                px[x, y] = sample((lum(p) - lo) / (hi - lo) if hi > lo else 0.5) + (p[3],)
    return img


def main():
    vanilla = Image.open(io.BytesIO(zipfile.ZipFile(JAR).read("assets/minecraft/textures/item/copper_ingot.png")))
    sources = {
        "red_alloy_ingot": vanilla,
        "red_alloy_sheet": Image.open(TEX / "bronze_sheet.png"),
        "red_alloy_wire": Image.open(TEX / "steel_wire.png"),
    }
    MODELS.mkdir(parents=True, exist_ok=True)
    for name, src in sources.items():
        recolor(src).save(TEX / f"{name}.png")
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"createevenmorerecipes:item/{name}"}}
        (MODELS / f"{name}.json").write_text(json.dumps(model, indent=2) + "\n")


if __name__ == "__main__":
    main()
