#!/usr/bin/env python3
"""Nail Gun, Rivet Gun and Bolt Driver item textures (16x16 pistol shapes), recoloured from the metal sheets.

Deterministic: a rerun leaves git status clean.
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/item"

# L light, M mid, D dark, O outline, G grip (darker wood-ish from the dark ramp), A accent (muzzle / tip)
SHAPES = {
    "nail_gun": [
        "................",
        "................",
        "...OOOOOOOOO....",
        "..OLLLLMMMMMO...",
        "..OLMMMMMDDDOA..",
        "..OMDDDDDDDDOA..",
        "..OOOOOOMOOOO...",
        "......OMMO......",
        "......OGGO......",
        "......OGGO......",
        "......OGGO......",
        ".......OO.......",
        "................",
        "................",
        "................",
        "................",
    ],
    "rivet_gun": [
        "................",
        "................",
        "..OOOOOOOOOOO...",
        ".OLLLLLLMMMMMOO.",
        ".OLMMMMMMMMDDOAO",
        ".OMDDDDDDDDDDOAO",
        ".OMDDMDDMDDMOOO.",
        ".OOOOOOOMOOOO...",
        "......OMMO......",
        "......OGGO......",
        "......OGGO......",
        "......OGGO......",
        ".......OO.......",
        "................",
        "................",
        "................",
    ],
    "bolt_driver": [
        "................",
        "...OOOOOOOOOOO..",
        "..OLLLLLLLLMMMO.",
        ".OLMMMMMMMMMMMOO",
        ".OMLLLLLLLMMMDOA",
        ".OMMMMMMMMMDDDOA",
        ".OMDDDDDDDDDDDOO",
        ".OOOOOOMMOOOOOO.",
        "......OMMMO.....",
        "......OGGGO.....",
        "......OGGGO.....",
        "......OGGGO.....",
        "......OGGGO.....",
        ".......OOO......",
        "................",
        "................",
    ],
}

METALS = {"nail_gun": "iron", "rivet_gun": "bronze", "bolt_driver": "steel"}
SHEETS = {"iron": "iron_nails", "bronze": "bronze_sheet", "steel": "steel_sheet"}


def ramp(sheet):
    im = Image.open(TEX / f"{sheet}.png").convert("RGBA")
    cols = sorted({p[:3] for p in im.getdata() if p[3] > 0}, key=sum)
    return cols[0], cols[len(cols) // 3], cols[2 * len(cols) // 3], cols[-1]


def main():
    for name, rows in SHAPES.items():
        dark, mid, light, bright = ramp(SHEETS[METALS[name]])
        palette = {
            "O": tuple(max(0, c - 40) for c in dark),
            "D": dark,
            "M": mid,
            "L": light,
            "G": (96, 64, 40),
            "A": bright,
        }
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y, row in enumerate(rows):
            assert len(row) == 16, (name, y)
            for x, ch in enumerate(row):
                if ch != ".":
                    im.putpixel((x, y), palette[ch] + (255,))
        im.save(TEX / f"{name}.png")


if __name__ == "__main__":
    main()
