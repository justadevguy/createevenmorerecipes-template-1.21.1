#!/usr/bin/env python3
"""Nature update, stage 1 (Foundation): textures, models, blockstate and loot table of Loam, and the four fertilizer
item textures and item models (basic_fertilizer, nitrate_fertilizer, phosphate_fertilizer, guano).

Writes textures/block/loam.png, textures/item/<fertilizer>.png, models/block/loam.json, models/item/{loam,<fert>}.json,
blockstates/loam.json and data loot_table/blocks/loam.json. Rerun after editing; a run leaves git status clean.
Recipes, tags and lang for these are hand-written (not owned by this script).
Needs Pillow and the cached Minecraft client jar (see tools/workshop/workshop_common.py).
"""
import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, minecraft_texture, recolour, save_texture  # noqa: E402

from PIL import Image  # noqa: E402

LOAM = [(0.0, (58, 40, 26)), (0.5, (112, 82, 52)), (1.0, (158, 122, 84))]
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

# item id -> (dark, mid, light, fleck) palette of the little sack of pellets / crumbs
FERTILIZERS = {
    "basic_fertilizer": ((58, 44, 28), (96, 74, 46), (138, 108, 70), (110, 150, 70)),
    "nitrate_fertilizer": ((176, 176, 170), (214, 214, 206), (246, 246, 240), (120, 170, 230)),
    "phosphate_fertilizer": ((120, 70, 52), (170, 110, 80), (214, 160, 120), (240, 230, 200)),
    "guano": ((84, 80, 72), (150, 146, 134), (214, 210, 196), (60, 56, 50)),
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loam_texture():
    img = recolour(minecraft_texture("block/dirt"), LOAM)
    px = img.load()
    rnd = random.Random(21)
    for _ in range(18):
        px[rnd.randrange(16), rnd.randrange(16)] = rnd.choice([(196, 176, 130), (84, 104, 58), (176, 150, 108)]) + (255,)
    return img


def fertilizer_texture(seed, palette):
    """A rounded sack-shaped heap of pellets: dark rim, mid body, light highlight, a few flecks."""
    dark, mid, light, fleck = palette
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(3, 14):
        half = 3 + int((y - 3) * 0.45) if y < 9 else 8 - int((y - 9) * 0.6)
        for x in range(8 - half, 8 + half):
            t = rnd.random()
            px[x, y] = (light if (y < 7 and t > 0.6) else mid if t > 0.25 else dark) + (255,)
    for y in range(3, 14):                       # a darker outline
        row = [x for x in range(16) if px[x, y][3]]
        if row:
            px[row[0], y] = dark + (255,)
            px[row[-1], y] = dark + (255,)
    for x in range(5, 11):                       # a tied neck at the top
        px[x, 3] = dark + (255,)
    for _ in range(6):
        x, y = rnd.randrange(4, 12), rnd.randrange(6, 12)
        if px[x, y][3]:
            px[x, y] = fleck + (255,)
    return img


def main():
    save_texture("block/loam", loam_texture())
    write_json(ASSETS / "models/block/loam.json", {"parent": "minecraft:block/cube_all",
                                                   "textures": {"all": "%s:block/loam" % MOD}})
    write_json(ASSETS / "models/item/loam.json", {"parent": "%s:block/loam" % MOD})
    write_json(ASSETS / "blockstates/loam.json", {"variants": {"": {"model": "%s:block/loam" % MOD}}})
    write_json(DATA / "loot_table/blocks/loam.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:loam" % MOD}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/loam" % MOD})
    for i, (name, palette) in enumerate(FERTILIZERS.items()):
        save_texture("item/" + name, fertilizer_texture(100 + i, palette))
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "minecraft:item/generated",
                                                              "textures": {"layer0": "%s:item/%s" % (MOD, name)}})


if __name__ == "__main__":
    main()
