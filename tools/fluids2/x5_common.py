"""Shared helpers of the Fluid Expansion II X5 generators (gen_x5_*.py): json writers, recipe and loot builders, small
Pillow item-texture drawing, tag appends and the appended lang block. Not run by itself."""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, TEXTURES, box, child_model, create_texture, recolour,  # noqa: E402,F401
                             save_texture, write_model)

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
MODID_DATA = DATA / MOD
LANG = ASSETS / "lang/en_us.json"

STEEL_CASING = "%s:block/steel_casing" % MOD
STEEL_SHEET = "%s:block/steel_sheet_block" % MOD
CAST_CASING = "%s:block/cast_iron_casing" % MOD
CAST_SHEET = "%s:block/cast_iron_sheet_block" % MOD
TEXDIR = "block/fluids2"

PLATES_STEEL = {"tag": "createevenmorerecipes:gated/plates/steel"}
PLATES_CAST = {"tag": "createevenmorerecipes:gated/plates/cast_iron"}
THERMAL = {"item": "%s:thermal_mechanism" % MOD}
CHEMICAL = {"item": "%s:chemical_mechanism" % MOD}

STEEL_BLUE = [(0.0, (16, 30, 48)), (0.5, (60, 104, 140)), (1.0, (156, 200, 226))]
GREEN = [(0.0, (14, 34, 18)), (0.5, (60, 120, 66)), (1.0, (160, 216, 150))]
RUST = [(0.0, (40, 16, 8)), (0.5, (140, 70, 36)), (1.0, (214, 140, 90))]
VIOLET = [(0.0, (26, 12, 44)), (0.5, (96, 60, 150)), (1.0, (186, 150, 230))]
TEAL = [(0.0, (8, 30, 34)), (0.5, (40, 120, 130)), (1.0, (140, 220, 224))]
WHITE = [(0.0, (60, 64, 70)), (0.5, (170, 176, 184)), (1.0, (244, 248, 252))]
DARK = [(0.0, (14, 10, 8)), (0.5, (44, 30, 22)), (1.0, (86, 60, 40))]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def asset(path, data):
    write_json(ASSETS / path, data)


def mod(path):
    return "%s:%s" % (MOD, path)


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def shaped(result, pattern, key, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(result)}}


def shapeless(result, ingredients, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"count": count, "id": mod(result)}}


def fluid_in(fluid, amount):
    return {"type": "neoforge:single", "fluid": fluid, "amount": amount}


def fluid_out(fluid, amount):
    return {"id": mod(fluid), "amount": amount}


def item_out(item_id, count=1):
    return {"id": item_id, "count": count}


def repeat(i, n):
    return [item(i)] * n


def loot(block_id, conditions=None):
    entry = {"type": "minecraft:item", "name": mod(block_id)}
    if conditions:
        entry["conditions"] = conditions
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/%s" % block_id),
    }


def write_loot(block_id, conditions=None):
    write_json(MODID_DATA / ("loot_table/blocks/%s.json" % block_id), loot(block_id, conditions))


def write_recipes(type_id, folder, rows, heated=False):
    """rows: (name, processing_time, ingredients, results)."""
    for name, time, ing, results in rows:
        data = {"type": mod(type_id), "processing_time": time, "ingredients": ing, "results": results}
        if heated:
            data["heat_requirement"] = "heated"
        write_json(MODID_DATA / ("recipe/%s/fluids2/%s.json" % (folder, name)), data)


def write_crafting(recipes):
    for name, recipe in recipes.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/%s.json" % name), recipe)


def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8"))
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    write_json(path, data)


def append_pickaxe(blocks):
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in blocks])


def append_non_movable(blocks):
    append_tag(DATA / "create/tags/block/non_movable.json", [mod(b) for b in blocks])


def write_lang(entries):
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in entries.items():
        data.setdefault(k, v)
    write_json(LANG, data)


class Lang(dict):
    """The lang entries of one generator, with the block / item name and tooltip helpers."""

    def block(self, bid, name):
        self["block.%s.%s" % (MOD, bid)] = name

    def item(self, iid, name):
        self["item.%s.%s" % (MOD, iid)] = name

    def tip(self, kind, iid, summary, *pairs):
        k = "%s.%s.%s.tooltip." % (kind, MOD, iid)
        self[k + "summary"] = summary
        for i, (cond, beh) in enumerate(pairs, 1):
            self[k + "condition%d" % i] = cond
            self[k + "behaviour%d" % i] = beh

    def info(self, iid, text):
        self["createevenmorerecipes.info.fluids2." + iid] = text


# ---- Item textures (16x16, drawn) -----------------------------------------------------------------------------------

def new_icon():
    from PIL import Image
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def rect(img, x1, y1, x2, y2, colour):
    """Fills x1..x2 and y1..y2 inclusive."""
    px = img.load()
    for y in range(y1, y2 + 1):
        for x in range(x1, x2 + 1):
            px[x, y] = colour + (255,) if len(colour) == 3 else colour


def dots(img, points, colour):
    px = img.load()
    for x, y in points:
        px[x, y] = colour + (255,)


def save_item(name, img):
    save_texture("item/fluids2/%s" % name, img)
    asset("models/item/%s.json" % name, {"parent": "minecraft:item/generated",
                                          "textures": {"layer0": mod("item/fluids2/%s" % name)}})
