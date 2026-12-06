#!/usr/bin/env python3
"""Generates the Frontier update's FR19 Copper Tool assets (needs Pillow; the client jar in the Gradle cache).

Usage (from the repo root):

    python3 tools/frontier/gen_copper_tools.py

Writes, for each of sword, pickaxe, axe, shovel and hoe:
  textures/item/copper_<tool>{,_exposed,_weathered,_oxidized}.png   the vanilla iron tool's metal pixels recoloured onto a
        copper ramp (the wooden handle is kept); the three oxidised stages move to vanilla copper's exposed (tan),
        weathered (green) and oxidized (teal) colours, with a fixed pattern of patches already one stage further along
  models/item/copper_<tool>.json                                   handheld model with overrides on the
        createevenmorerecipes:oxidation item property (1, 2, 3 = the three oxidised models)
  models/item/copper_tools/<tool>_{exposed,weathered,oxidized}.json

The metal of a vanilla iron tool is grey (saturation < 0.3), the handle brown (saturation about 0.7), which is how the two
are told apart. Deterministic; a rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import MODELS, MOD, minecraft_texture, ramp_colour, save_texture  # noqa: E402

from PIL import Image  # noqa: E402

TOOLS = ["sword", "pickaxe", "axe", "shovel", "hoe"]
STAGES = ["exposed", "weathered", "oxidized"]

# Ramps over the iron texture's grey value (24 outline .. 255 highlight).
COPPER = [(0.0, (58, 26, 18)), (0.3, (122, 58, 38)), (0.6, (190, 100, 64)), (0.85, (226, 134, 92)), (1.0, (250, 190, 150))]
EXPOSED = [(0.0, (58, 40, 30)), (0.3, (112, 80, 62)), (0.6, (165, 120, 92)), (0.85, (200, 160, 125)), (1.0, (235, 205, 170))]
WEATHERED = [(0.0, (30, 50, 38)), (0.3, (66, 102, 74)), (0.6, (104, 148, 106)), (0.85, (140, 184, 130)), (1.0, (205, 230, 185))]
OXIDIZED = [(0.0, (22, 52, 48)), (0.3, (44, 104, 92)), (0.6, (72, 158, 128)), (0.85, (110, 200, 164)), (1.0, (190, 240, 215))]
# For each stage: its ramp, the next stage's ramp, and how often (of 5 pixel classes) a pixel is already the next stage.
STAGE_RAMPS = {
    "exposed": (EXPOSED, WEATHERED, 1),
    "weathered": (WEATHERED, OXIDIZED, 2),
    "oxidized": (OXIDIZED, OXIDIZED, 0),
}


def is_metal(p):
    mx, mn = max(p[:3]), min(p[:3])
    return p[3] > 0 and (mx - mn) / max(1, mx) < 0.3


def patch(x, y):
    """A fixed 0..4 pattern value for pixel (x, y); lower values are the ones that turn to the next stage first."""
    return (x * 7 + y * 13 + x * y * 3) % 5


def tint(img, ramp, nxt=None, share=0):
    out = img.copy()
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = px[x, y]
            if not is_metal(p):
                continue
            use = nxt if nxt is not None and patch(x, y) < share else ramp
            px[x, y] = ramp_colour(use, max(p[:3]) / 255.0) + (p[3],)
    return out


def model(parent_textures, overrides=None):
    data = {"parent": "minecraft:item/handheld", "textures": {"layer0": parent_textures}}
    if overrides:
        data["overrides"] = overrides
    return json.dumps(data, indent=2) + "\n"


def main():
    n_tex = 0
    (MODELS / "item" / "copper_tools").mkdir(parents=True, exist_ok=True)
    for tool in TOOLS:
        base = minecraft_texture("item/iron_" + tool)
        save_texture("item/copper_" + tool, tint(base, COPPER))
        n_tex += 1
        for stage in STAGES:
            ramp, nxt, share = STAGE_RAMPS[stage]
            save_texture("item/copper_%s_%s" % (tool, stage), tint(base, ramp, nxt, share))
            n_tex += 1
        overrides = [
            {"predicate": {MOD + ":oxidation": i + 1}, "model": "%s:item/copper_tools/%s_%s" % (MOD, tool, stage)}
            for i, stage in enumerate(STAGES)
        ]
        (MODELS / "item" / ("copper_" + tool + ".json")).write_text(
            model("%s:item/copper_%s" % (MOD, tool), overrides))
        for stage in STAGES:
            (MODELS / "item" / "copper_tools" / ("%s_%s.json" % (tool, stage))).write_text(
                model("%s:item/copper_%s_%s" % (MOD, tool, stage)))
    print("wrote %d textures and %d models" % (n_tex, len(TOOLS) * 4))


if __name__ == "__main__":
    main()
