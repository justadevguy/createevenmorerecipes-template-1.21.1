#!/usr/bin/env python3
"""Culinary chat 5, Compressed twins: assets, recipes and lang of the 26 Compressed kitchen machines (the seven of chat 5: Brick Oven, Deep Fryer,
Noodle Press, Confectionery Kettle, Ice Cream Churn, Tea Press, Coffee Roaster, plus the 13 Culinary II stations of chat 6). Mirrors `culinary/twins/CulinaryTwins.java`
(STATIONS) and the machine rows of `culinary_table.py`; `tools/check_food.py` (`food-twins`) compares them.

It READS the plain machines' blockstate, models and textures (written by gen_culinary_kitchen.py / _larder.py / _drinks.py) and writes
a Compressed copy of each: gold-framed textures (`textures/block/culinary/compressed_<id>_<face>.png`, the frame the Supercompressed
generator recolours to Titanium or Blazesteel), the models under `models/block/compressed_<id>/`, the blockstate, item model, loot
table, pickaxe entry, `recipe/crafting/culinary/twins/compressed_<id>.json` and the lang block. Run it AFTER the other culinary
generators and BEFORE tools/supercompressed/gen_supercompressed.py. Needs Pillow. A rerun leaves git status clean.

The numbers in the lang come from the Java: speed x2 (CompressedMachine.SPEED_MULTIPLIER), stress x8 (CompressedMachine.STRESS_MULTIPLIER),
tanks x8 and up to 16 runs per cycle, output slots x2 (MachineLayout.compressed()). Change them together.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import ASSETS, MOD, MODID_DATA, ROOT, append_tag, write_json, write_lang  # noqa: E402
from culinary_table import ALL_STATIONS  # noqa: E402

TEX = ASSETS / "textures/block/culinary"
PICKAXE = ROOT / "src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json"

LIGHT = (0xF2, 0xCC, 0x6A, 255)
DARK = (0x8E, 0x62, 0x18, 255)
RIVET = (0xFF, 0xEE, 0xA0, 255)

# station id -> sheet block of the recipe: bronze (Bronze-graded, upgrades with Titanium) or steel (Steel-graded, Blazesteel)
TWINS = {
    "brick_oven": "bronze", "deep_fryer": "steel", "noodle_press": "bronze", "confectionery_kettle": "bronze",
    "ice_cream_churn": "steel", "tea_press": "bronze", "coffee_roaster": "steel",
    # Culinary II chat 6: the thirteen stations of chats 2-4 (the unheated and the Frontier-light ones Bronze, the heated hot line Steel)
    "cold_press": "bronze", "culturing_crock": "bronze", "butchers_block": "bronze", "sausage_stuffer": "bronze",
    "tortilla_press": "bronze", "sushi_counter": "bronze", "sandwich_station": "bronze",
    "bbq_smoker": "steel", "wok_station": "steel", "soup_pot": "steel", "griddle": "steel", "tandoor_oven": "steel", "steamer": "steel",
    # Bakery chat 5: the six Bakery machines (none is heated: all Bronze)
    "decorating_station": "bronze", "pastry_sheeter": "bronze", "glazing_rack": "bronze", "sourdough_crock": "bronze",
    "cooling_rack": "bronze", "chocolate_fountain": "bronze",
    "syrup_vat": "steel",
    # Dessert Expansion chat 1: bean to bar
    "cocoa_conche": "bronze", "tempering_table": "steel", "chocolate_moulder": "bronze",
    "enrober": "bronze",
    # Dessert Expansion chat 3: the frozen parlour
    "gelato_freezer": "steel", "soft_serve_machine": "steel", "cone_iron": "steel", "ice_shaver": "bronze",
    # Dessert Expansion chat 6
    "custard_pot": "steel",
    # Dessert Expansion chat 7
    "waffle_iron": "steel", "crepe_griddle": "steel", "mochi_mortar": "bronze",
    # Dessert Expansion chat 5: the candy works
    "cotton_candy_spinner": "steel", "taffy_puller": "bronze", "rock_candy_crystallizer": "bronze", "jawbreaker_drum": "bronze",
}
COLD = {"ice_cream_churn", "gelato_freezer", "soft_serve_machine", "ice_shaver"}
FACES = ("front", "side", "top")


def frame(src):
    """A gold frame (light top/left, dark bottom/right) and rivets in the corners, only over opaque pixels."""
    img = src.convert("RGBA")
    w, h = img.size
    px, base = img.load(), src.convert("RGBA").load()

    def put(x, y, colour):
        if 0 <= x < w and 0 <= y < h and base[x, y][3] > 0:
            px[x, y] = colour

    for x in range(w):
        put(x, 0, LIGHT)
        put(x, h - 1, DARK)
    for y in range(h):
        put(0, y, LIGHT)
        put(w - 1, y, DARK)
    for x, y in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        put(x, y, RIVET)
    return img


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def twin_textures(base):
    for face in FACES:
        out = TEX / ("compressed_%s_%s.png" % (base, face))
        out.parent.mkdir(parents=True, exist_ok=True)
        frame(Image.open(TEX / ("%s_%s.png" % (base, face)))).save(out)


def swap(node, base):
    """A model / blockstate value with the plain machine's textures and models renamed to the twin's."""
    if isinstance(node, dict):
        return {k: swap(v, base) for k, v in node.items()}
    if isinstance(node, list):
        return [swap(v, base) for v in node]
    if isinstance(node, str):
        return (node.replace("block/culinary/%s_" % base, "block/culinary/compressed_%s_" % base)
                .replace("block/%s/" % base, "block/compressed_%s/" % base))
    return node


def build_assets(base):
    new = "compressed_" + base
    twin_textures(base)
    for f in sorted((ASSETS / "models/block" / base).glob("*.json")):
        write_json(ASSETS / "models/block" / new / f.name, swap(load(f), base))
    write_json(ASSETS / "blockstates" / (new + ".json"), swap(load(ASSETS / "blockstates" / (base + ".json")), base))
    write_json(ASSETS / "models/item" / (new + ".json"), swap(load(ASSETS / "models/item" / (base + ".json")), base))
    write_json(MODID_DATA / ("loot_table/blocks/%s.json" % new), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, new)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def recipe(base):
    new = "compressed_" + base
    sheet = "%s:%s_sheet_block" % (MOD, TWINS[base])
    write_json(MODID_DATA / ("recipe/crafting/culinary/twins/%s.json" % new), {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["SMS", " X ", "S S"],
        "key": {"S": {"item": sheet}, "M": {"item": MOD + ":thermal_mechanism"}, "X": {"item": "%s:%s" % (MOD, base)}},
        "result": {"count": 1, "id": "%s:%s" % (MOD, new)}})


def lang(rows):
    entries = {}
    for sid, name, heated, stress, ins, outs, tank, _ in rows:
        if sid not in TWINS:
            continue
        parts = ["works at _2x_ speed", "finishes up to _16_ runs per cycle"]
        if outs:
            parts.append("has _%d_ output slots" % (outs * 2))
        if tank:
            parts.append("holds _%s mB_ in each tank" % format(tank * 8, ","))
        parts.append("and costs _8x_ the stress (_%d SU_ per RPM)" % (stress * 8))
        same = "the same recipes and the same Cold Plate" if sid in COLD else (
            "the same recipes and the same heat" if heated else "the same recipes")
        key = "block.%s.compressed_%s" % (MOD, sid)
        entries[key] = "Compressed " + name
        entries[key + ".tooltip.summary"] = "The _Compressed_ %s: %s. It takes %s." % (name, ", ".join(parts[:-1]) + ", " + parts[-1], same)
        entries[key + ".tooltip.condition1"] = "Crafted from the plain machine"
        entries[key + ".tooltip.behaviour1"] = (
            "A Thermal Mechanism and four %s Sheet Blocks around the %s. Works like the plain machine otherwise; upgrade it again "
            "with %s Sheet Blocks." % (TWINS[sid].title(), name, "Titanium" if TWINS[sid] == "bronze" else "Blazesteel"))
    entries["createevenmorerecipes.info.culinary.twins"] = (
        "A Compressed twin of a kitchen machine (the Brick Oven, Deep Fryer, Noodle Press, Confectionery Kettle, Ice Cream Churn, Tea Press, "
        "Coffee Roaster and the thirteen Culinary II stations: Cold Press, Culturing Crock, Butcher's Block, Sausage Stuffer, BBQ Smoker, Wok "
        "Station, Soup Pot, Griddle, Tortilla Press, Tandoor Oven, Sushi Counter, Sandwich Station and Steamer, and the six Bakery machines: "
        "Decorating Station, Pastry Sheeter, Glazing Rack, Sourdough Crock, Cooling Rack and Chocolate Fountain, plus the Syrup Vat, the bean to bar, the frozen parlour and the candy works machines): the plain machine with a "
        "Thermal Mechanism and four Sheet Blocks (Bronze or Steel, as the machine's tooltip says). It works at 2x speed, finishes up to 16 "
        "runs per cycle, has 2x the output slots and 8x the tanks, for 8x the stress. The recipes, heat and Cold Plate are the plain "
        "machine's. It upgrades again to a Supercompressed twin (Titanium or Blazesteel Sheet Blocks).")
    write_lang(entries)


def main():
    rows = [r for r in ALL_STATIONS if r[0] in TWINS]
    assert len(rows) == len(TWINS)
    for base in TWINS:
        build_assets(base)
        recipe(base)
    append_tag(PICKAXE, ["%s:compressed_%s" % (MOD, b) for b in TWINS])
    lang(rows)
    print("ok: %d Compressed kitchen twins" % len(TWINS))


if __name__ == "__main__":
    main()
