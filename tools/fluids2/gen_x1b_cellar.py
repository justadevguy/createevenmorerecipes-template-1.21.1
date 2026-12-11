#!/usr/bin/env python3
"""Fluid Expansion II X1b: the Cellar (casks, Beverage Tap, drinks, Coffee Bush, bar decor). Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x1b_cellar.py

Writes, all under src/main/resources/ and deterministic (a rerun leaves git status clean):
  assets/.../textures/block/fluids2/{cask_hoop,coffee_bush_stage0..3}.png, textures/item/fluids2/<drink items, mug, coffee_*>.png
  assets/.../models/block/fluids2/{<wood>_cask,large_cask,beverage_tap,<wood>_bar_counter,<wood>_bar_stool,bottle_rack,
                                    coffee_bush_stage0..3}.json
  assets/.../blockstates/<id>.json, models/item/<id>.json, data/.../loot_table/blocks/<id>.json
  data/.../recipe/crafting/fluids2/<id>.json                    crafting recipes (casks, Large Cask, tap, mug, decor)
  data/.../recipe/aging/fluids2/*.json                          the eight aging recipes (new type createevenmorerecipes:aging)
  data/.../recipe/brewing/fluids2/coffee*.json                  coffee and cold brew coffee (Brewing Kettle)
  data/.../recipe/{campfire_cooking,smoking}/fluids2/coffee_beans.json
  mineable/axe + pickaxe, minecraft:crops, minecraft:maintains_farmland (appended); lang (one contiguous block of new keys)
Drinks: tools/fluids2/fe2_drinks.py (DRINK_ITEMS); the Java table is fluids2/drinks/Fluids2Drinks.java and is checked here.
"""

import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (ASSETS, MOD, TEXTURES, box, child_model, minecraft_texture, recolour,  # noqa: E402
                             save_texture, write_model)
from fe2_drinks import DRINK_ITEMS  # noqa: E402
from fe2_fluids import FLUIDS  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
MODID_DATA = DATA / MOD
LANG = ASSETS / "lang/en_us.json"
DRINKS_JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/fluids2/drinks/Fluids2Drinks.java"

WOODS = ["oak", "spruce", "dark_oak", "cherry", "acacia"]
TEXDIR = "block/fluids2"
ITEMTEX = "item/fluids2"
MECHANISM = {"item": "createevenmorerecipes:andesite_mechanism"}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def asset(path, data):
    write_json(ASSETS / path, data)


def mod(path):
    return "%s:%s" % (MOD, path)


def title(wood):
    return wood.replace("_", " ").title()


TINT = {f[0]: tuple(int(f[2][i:i + 2], 16) for i in (0, 2, 4)) for f in FLUIDS}


# ---- Textures -------------------------------------------------------------------------------------------------------

def paint(rows, palette):
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), palette[ch] + (255,) if len(palette[ch]) == 3 else palette[ch])
    return img


def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


BOTTLE = [
    "................",
    "................",
    "......OCCCO.....",
    "......OCCCO.....",
    "......OGGGO.....",
    "......OGGGO.....",
    ".....OFFFFFO....",
    "....OFHFFFFDO...",
    "...OFHFFFFFFDO..",
    "...OFHFFFFFFDO..",
    "...OFHFFFFFFDO..",
    "...OFFFFFFFFDO..",
    "...OFFFFFFFDDO..",
    "...OFFFFFFFDDO..",
    "....OOOOOOOOO...",
    "................",
]
MUG = [
    "................",
    "................",
    "................",
    "..OOOOOOOOOO....",
    "..OFFFFFFFFO....",
    "..OBBBBBBBBOOO..",
    "..OBHBBBBBBO.O..",
    "..OBHBBBBBBO.O..",
    "..OBBBBBBBBO.O..",
    "..OBBBBBBBBOOO..",
    "..OBBBBBBDDO....",
    "..OBBBBBBDDO....",
    "..OOOOOOOOOO....",
    "................",
    "................",
    "................",
]
CLAY = (176, 122, 84)


def drink_texture(tint):
    return paint(BOTTLE, {"O": (96, 112, 124), "C": (150, 108, 66), "G": (196, 214, 224, 150),
                          "F": tint, "H": shade(tint, 1.3), "D": shade(tint, 0.72)})


def mug_texture(tint):
    fill = (62, 42, 30) if tint is None else tint
    return paint(MUG, {"O": (84, 52, 32), "F": fill, "B": CLAY, "H": shade(CLAY, 1.2), "D": shade(CLAY, 0.78)})


GREEN = [(38, 92, 40), (56, 124, 50), (82, 152, 64)]
STEM = (86, 62, 36)


def bush_texture(stage):
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    height = [4, 8, 12, 15][stage]
    for cx in (4, 11):
        for y in range(16 - height, 16):
            img.putpixel((cx, y), STEM + (255,))
        for i, y in enumerate(range(16 - height, 15, 3)):
            side = -1 if i % 2 == 0 else 1
            for dx in range(1, 3 if stage > 0 else 2):
                x = cx + side * dx
                if 0 <= x < 16:
                    img.putpixel((x, y), GREEN[(i + dx) % 3] + (255,))
                    if stage > 1 and y + 1 < 16:
                        img.putpixel((x, y + 1), GREEN[(i + dx + 1) % 3] + (255,))
        for dx in (-1, 0, 1):
            img.putpixel((cx + dx, 16 - height), GREEN[(dx + 1) % 3] + (255,))
        if stage >= 2:
            colour = (205, 48, 40) if stage == 3 else (150, 160, 56)
            for y in range(16 - height + 3, 15, 4):
                for x in (cx - 2, cx + 2):
                    if 0 <= x < 16:
                        img.putpixel((x, y), colour + (255,))
                        img.putpixel((x, y + 1), shade(colour, 0.78) + (255,))
    return img


def cherries_texture():
    return paint([
        "................", "................", "......GG........", ".......G.G......", "....RR..GRR.....",
        "...RRRR.RRRR....", "...RHRR.RHRR....", "...RRDR.RRDR....", "....DD...DD.....", "......RR........",
        ".....RRRR.......", ".....RHRR.......", ".....RRDR.......", "......DD........", "................",
        "................"],
        {"G": (56, 124, 50), "R": (196, 44, 40), "H": (236, 110, 96), "D": (130, 24, 28)})


def beans_texture():
    return paint([
        "................", "................", "................", "....BB....BB....", "...BHBB..BHBB...",
        "...BDBB..BDBB...", "....BB....BB....", ".......BB.......", "......BHBB......", "......BDBB......",
        ".......BB.......", "..BB........BB..", ".BHBB......BHBB.", ".BDBB......BDBB.", "..BB........BB..",
        "................"],
        {"B": (92, 56, 34), "H": (140, 92, 60), "D": (52, 30, 20)})


def textures():
    iron = [(0.0, (30, 28, 26)), (0.5, (74, 70, 66)), (1.0, (130, 122, 114))]
    save_texture("%s/cask_hoop" % TEXDIR, recolour(minecraft_texture("block/polished_andesite"), iron))
    for stage in range(4):
        save_texture("%s/coffee_bush_stage%d" % (TEXDIR, stage), bush_texture(stage))
    save_texture("%s/coffee_cherries" % ITEMTEX, cherries_texture())
    save_texture("%s/coffee_beans" % ITEMTEX, beans_texture())
    save_texture("%s/mug" % ITEMTEX, mug_texture(None))
    for fluid, (item, container) in DRINK_ITEMS.items():
        img = mug_texture(TINT[fluid]) if container.endswith("mug") else drink_texture(TINT[fluid])
        save_texture("%s/%s" % (ITEMTEX, item), img)


# ---- Models ---------------------------------------------------------------------------------------------------------

def cask_model():
    e = [
        box([2, 0, 2], [14, 3, 14], "#side", name="foot"),
        box([1, 3, 1], [15, 13, 15], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                      "up": "#side", "down": "#side"}, name="belly"),
        box([2, 13, 2], [14, 16, 14], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                       "up": "#top", "down": "#side"}, name="head"),
        box([0.6, 2.5, 0.6], [15.4, 4.5, 15.4], "#hoop", faces=("north", "east", "south", "west"), name="hoop_low"),
        box([0.6, 11.5, 0.6], [15.4, 13.5, 15.4], "#hoop", faces=("north", "east", "south", "west"), name="hoop_high"),
        box([7, 6, -1], [9, 8, 1], "#hoop", name="spigot"),
        box([7.5, 4.5, -1], [8.5, 8, 0], "#hoop", name="spout"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"side": "minecraft:block/oak_planks", "top": "minecraft:block/stripped_oak_log_top",
                         "hoop": mod("%s/cask_hoop" % TEXDIR), "particle": "minecraft:block/oak_planks"},
            "elements": e}


def large_cask_model():
    e = [
        box([0, 0, 0], [16, 16, 16], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                      "up": "#top", "down": "#top"}, name="staves"),
        box([-0.05, 2, -0.05], [16.05, 4, 16.05], "#hoop", faces=("north", "east", "south", "west"), name="hoop_low"),
        box([-0.05, 12, -0.05], [16.05, 14, 16.05], "#hoop", faces=("north", "east", "south", "west"), name="hoop_high"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"side": "minecraft:block/oak_planks", "top": "minecraft:block/stripped_oak_log_top",
                         "hoop": mod("%s/cask_hoop" % TEXDIR), "particle": "minecraft:block/oak_planks"},
            "elements": e}


def tap_model():
    """Facing north: the plate sits on the south edge of the block (against the tank), the spout points north."""
    e = [
        box([5, 3, 15], [11, 12, 16], "#fit", name="plate"),
        box([6.5, 6, 8], [9.5, 9, 15], "#fit", name="body"),
        box([7, 3.5, 6], [9, 6.5, 9], "#fit", name="spout"),
        box([7, 9, 10], [9, 12, 12], "#handle", name="handle"),
        box([7.5, 6.5, 5], [8.5, 8, 8], "#fit", name="nozzle"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"fit": "minecraft:block/copper_block", "handle": "minecraft:block/dark_oak_planks",
                         "particle": "minecraft:block/copper_block"},
            "elements": e}


def counter_model():
    e = [
        box([0, 13, 0], [16, 16, 16], {"north": "#body", "east": "#body", "south": "#body", "west": "#body",
                                       "up": "#top", "down": "#body"}, name="top"),
        box([1, 0, 1], [15, 13, 15], "#body", name="body"),
        box([0.5, 0.5, 0.5], [15.5, 3, 15.5], "#body", faces=("north", "east", "south", "west"), name="kick"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"top": "minecraft:block/oak_planks", "body": "minecraft:block/stripped_oak_log",
                         "particle": "minecraft:block/oak_planks"},
            "elements": e}


def stool_model():
    e = [
        box([3, 10, 3], [13, 13, 13], {"north": "#post", "east": "#post", "south": "#post", "west": "#post",
                                       "up": "#top", "down": "#post"}, name="seat"),
        box([7, 1, 7], [9, 10, 9], "#post", name="post"),
        box([4, 0, 4], [12, 1, 12], "#post", name="foot"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"top": "minecraft:block/oak_planks", "post": "minecraft:block/stripped_oak_log",
                         "particle": "minecraft:block/oak_planks"},
            "elements": e}


def rack_model():
    e = [
        box([0, 14, 1], [16, 16, 15], "#wood", name="top"),
        box([0, 0, 1], [16, 2, 15], "#wood", name="bottom"),
        box([0, 7, 1], [16, 9, 15], "#wood", name="shelf"),
        box([0, 2, 1], [2, 14, 15], "#wood", name="side_w"),
        box([14, 2, 1], [16, 14, 15], "#wood", name="side_e"),
        box([2, 2, 13], [14, 14, 15], "#back", name="back"),
        box([3, 2, 4], [6, 6, 11], "#glass", name="bottle_a"),
        box([7, 2, 4], [10, 6, 11], "#glass", name="bottle_b"),
        box([11, 2, 4], [13, 6, 11], "#wine", name="bottle_c"),
        box([3, 9, 4], [6, 13, 11], "#wine", name="bottle_d"),
        box([7, 9, 4], [10, 13, 11], "#glass", name="bottle_e"),
        box([11, 9, 4], [13, 13, 11], "#glass", name="bottle_f"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"wood": "minecraft:block/oak_planks", "back": "minecraft:block/dark_oak_planks",
                         "glass": "minecraft:block/green_concrete", "wine": "minecraft:block/brown_concrete",
                         "particle": "minecraft:block/oak_planks"},
            "elements": e}


def models():
    write_model("block/fluids2/oak_cask", cask_model())
    write_model("block/fluids2/large_cask", large_cask_model())
    write_model("block/fluids2/beverage_tap", tap_model())
    write_model("block/fluids2/oak_bar_counter", counter_model())
    write_model("block/fluids2/oak_bar_stool", stool_model())
    write_model("block/fluids2/bottle_rack", rack_model())
    for wood in WOODS[1:]:
        planks = "minecraft:block/%s_planks" % wood
        top = "minecraft:block/stripped_%s_log_top" % wood
        stripped = "minecraft:block/stripped_%s_log" % wood
        write_model("block/fluids2/%s_cask" % wood, child_model(
            mod("block/fluids2/oak_cask"), {"side": planks, "top": top, "particle": planks}))
        write_model("block/fluids2/%s_bar_counter" % wood, child_model(
            mod("block/fluids2/oak_bar_counter"), {"top": planks, "body": stripped, "particle": planks}))
        write_model("block/fluids2/%s_bar_stool" % wood, child_model(
            mod("block/fluids2/oak_bar_stool"), {"top": planks, "post": stripped, "particle": planks}))
    for stage in range(4):
        write_model("block/fluids2/coffee_bush_stage%d" % stage, {
            "parent": "minecraft:block/crop",
            "render_type": "minecraft:cutout",
            "textures": {"crop": mod("%s/coffee_bush_stage%d" % (TEXDIR, stage))}})


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": mod(block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/%s" % block_id),
    }


def bush_loot():
    ripe = {"condition": "minecraft:block_state_property", "block": mod("coffee_bush"), "properties": {"age": "3"}}
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:alternatives", "children": [
                       {"type": "minecraft:item", "name": mod("coffee_cherries"), "conditions": [ripe],
                        "functions": [{"function": "minecraft:set_count", "add": False,
                                       "count": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0}}]},
                       {"type": "minecraft:item", "name": mod("coffee_cherries")}]}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/coffee_bush"),
    }


PLAIN_BLOCKS = ["%s_cask" % w for w in WOODS] + ["large_cask", "bottle_rack"] \
    + ["%s_bar_counter" % w for w in WOODS] + ["%s_bar_stool" % w for w in WOODS]


def blockstates():
    for b in PLAIN_BLOCKS + ["beverage_tap"]:
        model = mod("block/fluids2/%s" % b)
        if b == "beverage_tap":
            states = {"facing=%s" % d: ({"model": model, "y": y} if y else {"model": model})
                      for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}
        else:
            states = {"": {"model": model}}
        asset("blockstates/%s.json" % b, {"variants": states})
        asset("models/item/%s.json" % b, {"parent": model})
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % b), loot(b))
    asset("blockstates/coffee_bush.json", {"variants": {
        "age=%d" % i: {"model": mod("block/fluids2/coffee_bush_stage%d" % i)} for i in range(4)}})
    write_json(MODID_DATA / "loot_table/blocks/coffee_bush.json", bush_loot())
    for item in ("mug", "coffee_cherries", "coffee_beans"):
        asset("models/item/%s.json" % item, {"parent": "minecraft:item/generated",
                                              "textures": {"layer0": mod("%s/%s" % (ITEMTEX, item))}})
    for item, _ in DRINK_ITEMS.values():
        asset("models/item/%s.json" % item, {"parent": "minecraft:item/generated",
                                              "textures": {"layer0": mod("%s/%s" % (ITEMTEX, item))}})


# ---- Crafting recipes -----------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def shaped(result, pattern, key, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(result)}}


def crafting():
    out = {}
    for wood in WOODS:
        out["%s_cask" % wood] = shaped("%s_cask" % wood, ["PMP", " B ", "PPP"], {
            "P": item("minecraft:%s_planks" % wood), "M": MECHANISM, "B": item("minecraft:barrel")})
        out["%s_bar_counter" % wood] = shaped("%s_bar_counter" % wood, ["SSS", "PPP"], {
            "S": item("minecraft:%s_slab" % wood), "P": item("minecraft:%s_planks" % wood)}, 2)
        out["%s_bar_stool" % wood] = shaped("%s_bar_stool" % wood, ["S", "T", "S"], {
            "S": item("minecraft:%s_slab" % wood), "T": item("minecraft:stick")}, 2)
    # Large Cask: four Oak Casks, four Barrels and one Andesite Mechanism.
    out["large_cask"] = shaped("large_cask", ["CBC", "BMB", "CBC"], {
        "C": item(mod("oak_cask")), "B": item("minecraft:barrel"), "M": MECHANISM})
    out["beverage_tap"] = shaped("beverage_tap", ["CMC", " T "], {
        "C": item("minecraft:copper_ingot"), "M": MECHANISM, "T": item("minecraft:tripwire_hook")})
    out["mug"] = shaped("mug", ["B B", "BBB"], {"B": item("minecraft:brick")}, 2)
    out["bottle_rack"] = shaped("bottle_rack", ["SPS", "PSP", "SPS"], {
        "S": item("minecraft:stick"), "P": {"tag": "minecraft:planks"}})
    for name, recipe in out.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/%s.json" % name), recipe)


# ---- Machine recipes ------------------------------------------------------------------------------------------------

def fluid_in(fluid, amount):
    return {"type": "neoforge:single", "fluid": fluid, "amount": amount}


def fluid_out(fluid, amount):
    return {"id": mod(fluid), "amount": amount}


def repeat(i, n):
    return [item(i)] * n


# name, ticks, woods (empty = any cask), ingredients, (result, amount). 24000 ticks = one Minecraft day.
AGING = [
    ("ale", 12000, ["spruce"], [*repeat("minecraft:sweet_berries", 4), fluid_in(mod("beer"), 1000)], ("ale", 1000)),
    ("stout", 12000, ["dark_oak"], [*repeat(mod("coffee_beans"), 2), fluid_in(mod("beer"), 1000)], ("stout", 1000)),
    ("berry_wine", 24000, ["cherry"], [*repeat("minecraft:sugar", 2), fluid_in(mod("berry_juice"), 1000)],
     ("berry_wine", 800)),
    ("glow_wine", 24000, ["cherry"], [*repeat("minecraft:sugar", 2), fluid_in(mod("glow_berry_juice"), 1000)],
     ("glow_wine", 800)),
    ("dandelion_wine", 18000, ["acacia"], [*repeat("minecraft:dandelion", 8), *repeat("minecraft:sugar", 2),
                                           fluid_in("minecraft:water", 1000)], ("dandelion_wine", 800)),
    ("whiskey", 72000, ["oak"], [fluid_in(mod("ethanol"), 250), fluid_in(mod("beer"), 750)], ("whiskey", 1000)),
    ("rum", 48000, ["dark_oak"], [fluid_in(mod("ethanol"), 500), fluid_in(mod("molasses"), 500)], ("rum", 1000)),
    ("vodka", 6000, [], [fluid_in(mod("ethanol"), 500), fluid_in("minecraft:water", 500)], ("vodka", 1000)),
]


def machine_recipes():
    for name, ticks, woods, ing, (res, amt) in AGING:
        data = {"type": mod("aging"), "processing_time": ticks}
        if woods:
            data["woods"] = woods
        data["ingredients"] = ing
        data["results"] = [fluid_out(res, amt)]
        write_json(MODID_DATA / ("recipe/aging/fluids2/%s.json" % name), data)
    beans = [*repeat(mod("coffee_beans"), 3), fluid_in("minecraft:water", 1000)]
    write_json(MODID_DATA / "recipe/brewing/fluids2/coffee.json", {
        "type": mod("brewing"), "heat_requirement": "heated", "processing_time": 300,
        "ingredients": beans, "results": [fluid_out("coffee", 1000)]})
    write_json(MODID_DATA / "recipe/brewing/fluids2/coffee_cold_brew.json", {
        "type": mod("brewing"), "processing_time": 300,
        "ingredients": beans, "results": [fluid_out("coffee", 800)]})
    for kind, time, xp in (("campfire_cooking", 600, 0.1), ("smoking", 100, 0.1)):
        write_json(MODID_DATA / ("recipe/%s/fluids2/coffee_beans.json" % kind), {
            "type": "minecraft:" + kind, "category": "food", "cookingtime": time, "experience": xp,
            "ingredient": item(mod("coffee_cherries")), "result": {"id": mod("coffee_beans")}})


# ---- Tags -----------------------------------------------------------------------------------------------------------

def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8")) if path.exists() else {"values": []}
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    write_json(path, data)


def tags():
    wood = [mod(b) for b in PLAIN_BLOCKS]
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", wood)
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod("beverage_tap")])
    append_tag(DATA / "minecraft/tags/block/crops.json", [mod("coffee_bush")])
    append_tag(DATA / "minecraft/tags/block/maintains_farmland.json", [mod("coffee_bush")])


# ---- Lang -----------------------------------------------------------------------------------------------------------

DRINK_NAMES = {item: ("Mug of %s" if cont.endswith("mug") else "Bottle of %s") % title(fluid)
               for fluid, (item, cont) in DRINK_ITEMS.items()}


def lang_entries():
    L = {}
    for w in WOODS:
        L["block.%s.%s_cask" % (MOD, w)] = "%s Cask" % title(w)
        L["block.%s.%s_bar_counter" % (MOD, w)] = "%s Bar Counter" % title(w)
        L["block.%s.%s_bar_stool" % (MOD, w)] = "%s Bar Stool" % title(w)
    L["block.%s.large_cask" % MOD] = "Large Cask"
    L["block.%s.beverage_tap" % MOD] = "Beverage Tap"
    L["block.%s.bottle_rack" % MOD] = "Bottle Rack"
    L["block.%s.coffee_bush" % MOD] = "Coffee Bush"
    L["item.%s.coffee_cherries" % MOD] = "Coffee Cherries"
    L["item.%s.coffee_beans" % MOD] = "Coffee Beans"
    L["item.%s.mug" % MOD] = "Mug"
    for item, name in DRINK_NAMES.items():
        L["item.%s.%s" % (MOD, item)] = name

    # Item descriptions ("Hold [Shift]").
    for w in WOODS:
        k = "block.%s.%s_cask.tooltip." % (MOD, w)
        L[k + "summary"] = ("A wooden barrel that _ages drinks_: beer into ale, stout or whiskey, juice into wine, spirits into "
                            "vodka and rum. Each wood ages _its own_ drinks.")
        L[k + "condition1"] = "When it is filled"
        L[k + "behaviour1"] = ("Fill it with a _bucket_ or pipes (two _4 bucket_ input tanks, one _4 bucket_ output tank) and "
                               "click recipe items in. Aging takes days: a whole tankful ages as one batch.")
        L[k + "condition2"] = "When the drink is ready"
        L[k + "behaviour2"] = "Draw it with a bucket or a _Beverage Tap_ placed against the cask. Goggles show the time left."
    k = "block.%s.large_cask.tooltip." % MOD
    L[k + "summary"] = "Up to _3x3x3_ Large Casks join into one big oak cask: _36 buckets_ per tank, aging _25%% faster_."
    L[k + "condition1"] = "When it is built"
    L[k + "behaviour1"] = ("Place Large Casks next to each other; they merge on their own and the controller ages the "
                           "whole tank as one batch. A Wrench on its top or bottom splits it again.")
    k = "block.%s.beverage_tap.tooltip." % MOD
    L[k + "summary"] = "Fills a _Glass Bottle_ or a _Mug_ with a drink from the tank behind it."
    L[k + "condition1"] = "When placed against a cask or tank"
    L[k + "behaviour1"] = ("Right click with a Glass Bottle or a Mug: it draws _250 mB_ of a drink fluid and hands over "
                           "the filled bottle or mug.")
    k = "item.%s.coffee_cherries.tooltip." % MOD
    L[k + "summary"] = "Plant on _farmland_ to grow a _Coffee Bush_. Roast the cherries on a Campfire or in a Smoker for _Coffee Beans_."
    L["item.%s.coffee_beans.tooltip.summary" % MOD] = ("Brew _3 beans_ and a bucket of water in a Brewing Kettle into Coffee "
                                                         "(cold brew without a burner), or age them into _Stout_.")
    L["item.%s.mug.tooltip.summary" % MOD] = "Fill it at a _Beverage Tap_ with coffee or broth."

    # Goggles, Display Source, taps, drinks
    c = "createevenmorerecipes.cask."
    L[c + "aging"] = "Aging %s%%"
    L[c + "remaining"] = "Ready in %s"
    L[c + "batches"] = "Batch: %s x %s"
    L[c + "stalled"] = "Stalled: output full"
    L[c + "idle"] = "Idle"
    L[c + "time.days"] = "%s days %s h"
    L[c + "time.hours"] = "%s h %s min"
    L[c + "time.minutes"] = "%s min"
    ds = "createevenmorerecipes.display_source.cask"
    L[ds] = "Cask"
    L[ds + ".idle"] = "Idle"
    L[ds + ".remaining"] = "Ready in %s"
    L[ds + ".progress"] = "Aging %s%%"
    L[ds + ".mode"] = "Show"
    L[ds + ".mode.progress"] = "Progress"
    L[ds + ".mode.remaining"] = "Time left"
    L[ds + ".mode.contents"] = "Contents"
    L["createevenmorerecipes.beverage_tap.no_tank"] = "Nothing with a drink behind the tap"
    L["createevenmorerecipes.beverage_tap.no_drink"] = "Not enough drink behind the tap (250 mB)"
    L["createevenmorerecipes.drink.alcoholic"] = "Alcoholic: three in half a minute make you queasy"
    L["createevenmorerecipes.drink.clears_all"] = "Clears all effects"
    L["createevenmorerecipes.drink.clears_nausea"] = "Clears Nausea"

    # JEI
    L["createevenmorerecipes.recipe.aging"] = "Aging"
    L["createevenmorerecipes.jei.aging.count"] = "%s needed"
    L["createevenmorerecipes.jei.aging.time"] = "Ages for %s"
    L["createevenmorerecipes.jei.aging.woods"] = "Cask: %s"
    L["createevenmorerecipes.jei.aging.any_cask"] = "Any cask"
    info = "createevenmorerecipes.info.fluids2."
    L[info + "cask"] = ("A Wooden Cask ages drinks over days (24000 ticks = one day): Ale (spruce), Stout (dark oak), Berry "
                        "and Glow Wine (cherry), Dandelion Wine (acacia), Whiskey (oak), Rum (dark oak), Vodka (any). It "
                        "has two 4 bucket input tanks, a 4 bucket output tank and two item slots, and ages every full "
                        "batch in its tanks at once. Goggles show the time left.")
    L[info + "large_cask"] = ("Up to 3x3x3 Large Casks join: 36 buckets per tank, 25%% faster aging. Made from 4 Oak "
                              "Casks, 4 Barrels and an Andesite Mechanism. A lone block holds only 1.3 buckets per "
                              "tank; a Wrench on its top or bottom splits it.")
    L[info + "beverage_tap"] = ("Sits against a cask or tank. A right click with a Glass Bottle or a Mug takes 250 mB of "
                                "a drink fluid and gives the filled bottle or mug.")
    return L


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in lang_entries().items():
        data.setdefault(k, v)
    write_json(LANG, data)


def check_java():
    """The generator's drink table must name exactly the items and fluids the Java table registers."""
    src = DRINKS_JAVA.read_text(encoding="utf-8")
    found = dict(re.findall(r'add\("([a-z_]+)",\s*"([a-z_]+)"', src))
    want = {f: i for f, (i, _) in DRINK_ITEMS.items()}
    if found != want:
        raise SystemExit("Fluids2Drinks.java and fe2_drinks.py differ: %s" % (set(found.items()) ^ set(want.items())))


def main():
    check_java()
    textures()
    models()
    blockstates()
    crafting()
    machine_recipes()
    tags()
    lang()
    print("Cellar X1b: %d plain blocks, %d drinks, %d aging recipes" % (len(PLAIN_BLOCKS), len(DRINK_ITEMS), len(AGING)))


if __name__ == "__main__":
    main()
