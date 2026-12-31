#!/usr/bin/env python3
"""Generates item textures, models, item tag entries, and lang keys for Fluid Expansion food items."""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import food_art_owns, minecraft_texture, recolour  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
ITEM_TEX = ASSETS / "textures/item/fluid_expansion"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"


def hexc(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def ramp(*cols):
    n = len(cols) - 1
    return [(i / n, hexc(c)) for i, c in enumerate(cols)]


def mc(name):
    return minecraft_texture("item/" + name)


def mod_item(name):
    return Image.open(ASSETS / ("textures/item/%s.png" % name)).convert("RGBA")


def overlay_dots(img, coords, colour):
    img = img.copy()
    px = img.load()
    for x, y in coords:
        if 0 <= x < 16 and 0 <= y < 16 and px[x, y][3] > 0:
            px[x, y] = (*colour, 255)
    return img


def make_pancakes():
    base = recolour(mc("pumpkin_pie"), ramp("6A3C18", "9E622B", "D08D42", "F0B864"))
    # Maple glaze drip and butter pat on top
    px = base.load()
    for y in range(4, 10):
        for x in range(5, 11):
            if px[x, y][3] > 0 and (x + y) % 3 != 0:
                px[x, y] = (160, 78, 22, 255)
    for y in range(5, 8):
        for x in range(7, 10):
            px[x, y] = (248, 220, 110, 255)
    return base


def write_item(name, img):
    ITEM_TEX.mkdir(parents=True, exist_ok=True)
    if not food_art_owns("item/fluid_expansion/" + name):
        img.save(ITEM_TEX / (name + ".png"))
    model = ASSETS / ("models/item/%s.json" % name)
    model.write_text(json.dumps({
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "%s:item/fluid_expansion/%s" % (MOD, name)}
    }, indent=2) + "\n")


def append_tag(path, ids):
    obj = json.loads(path.read_text())
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def update_lang(entries):
    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    existing = {}
    for idx, line in enumerate(lines):
        if '": "' in line:
            k = line.split('"', 2)[1]
            existing[k] = idx
    add = []
    for k, v in entries.items():
        if k in existing:
            comma = "," if lines[existing[k]].rstrip().endswith(",") else ""
            lines[existing[k]] = '  "%s": "%s"%s' % (k, v, comma)
        else:
            add.append((k, v))
    if add:
        if not lines[-2].rstrip().endswith(","):
            lines[-2] = lines[-2] + ","
        for i, (k, v) in enumerate(add):
            comma = "," if i < len(add) - 1 else ""
            lines.insert(-1, '  "%s": "%s"%s' % (k, v, comma))
    LANG.write_text("\n".join(lines) + "\n")


def main():
    foods = {
        "buttered_bread": overlay_dots(
            mc("bread"), [(6, 6), (7, 6), (8, 6), (7, 7), (8, 7), (9, 7)], (248, 222, 112)),
        "buttered_potato": overlay_dots(
            mc("baked_potato"), [(6, 6), (7, 6), (8, 6), (7, 7), (8, 7)], (248, 224, 118)),
        "maple_glazed_apple": recolour(mc("apple"), ramp("58280E", "9C4C18", "CE7628", "F2AA4A")),
        "maple_pancakes": make_pancakes(),
        "pickled_kelp": recolour(mc("dried_kelp"), ramp("243B1B", "3E642C", "638C3D", "94B85A")),
        "pickled_beetroot": recolour(mc("beetroot"), ramp("4C1022", "7B1C38", "A82D50", "D85478")),
        "pickled_egg": recolour(mc("egg"), ramp("948064", "C4B08C", "E4D8B4", "F8F0DC")),
    }
    for name, img in foods.items():
        write_item(name, img)

    append_tag(DATA / "tags/item/fluid_expansion_items.json", ["%s:%s" % (MOD, k) for k in foods])
    update_lang({
        "item.createevenmorerecipes.buttered_bread": "Buttered Bread",
        "item.createevenmorerecipes.buttered_potato": "Buttered Baked Potato",
        "item.createevenmorerecipes.maple_glazed_apple": "Maple-Glazed Apple",
        "item.createevenmorerecipes.maple_pancakes": "Maple Pancakes",
        "item.createevenmorerecipes.pickled_kelp": "Pickled Kelp",
        "item.createevenmorerecipes.pickled_beetroot": "Pickled Beetroot",
        "item.createevenmorerecipes.pickled_egg": "Pickled Egg",
    })
    print("Wrote %d food textures and models." % len(foods))


if __name__ == "__main__":
    main()
