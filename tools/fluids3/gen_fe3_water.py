#!/usr/bin/env python3
"""Fluid Expansion III chat 1, Earth Fluids, water side: Rain Catcher, Atmospheric Water Generator, Spa Bath, Hot Spring.
Never hand-edit what it writes; rerun it (idempotent, a rerun leaves git status clean). Needs Pillow.

Usage (from the repo root): python3 tools/fluids3/gen_fe3_water.py

Writes: textures/block/fluids3/{rain_catcher,atmospheric_water_generator,spa_bath}_*.png, models/block/fluids3/*.json,
blockstates/<id>.json, models/item/<id>.json, loot_table/blocks/<id>.json, the three blocks in minecraft tag mineable/pickaxe
(appended once), recipe/crafting/fluids3/{rain_catcher,atmospheric_water_generator,spa_bath}.json, the hot spring worldgen
(configured_feature, placed_feature, neoforge/biome_modifier/hot_springs.json, tags/worldgen/biome/hot_spring_biomes.json)
and one block of lang keys at the end of en_us.json (the block names, tooltips, goggle texts and info pages).
Numbers quoted in the lang text come from RainCatcherBlockEntity, AtmosphericWaterGeneratorBlockEntity, SpaBathBlockEntity
and HotSpringFeature: change both together.
"""

import json
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/workshop"))
sys.path.insert(0, str(ROOT / "tools/fluids"))
from workshop_common import box  # noqa: E402
import gen_oil_blocks as oil  # noqa: E402  (plate, band, grille, disc)

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
BLOCKS = ["rain_catcher", "atmospheric_water_generator", "spa_bath"]

COPPER = [(0x4E, 0x26, 0x18), (0xA8, 0x58, 0x38), (0xC8, 0x78, 0x48), (0xE8, 0xA4, 0x70)]
BRASS = [(0x5C, 0x44, 0x16), (0xAA, 0x86, 0x30), (0xC8, 0xA2, 0x44), (0xEC, 0xD0, 0x6C)]
STONE = [(0x44, 0x44, 0x48), (0x78, 0x78, 0x7C), (0x8E, 0x8E, 0x92), (0xB0, 0xB0, 0xB4)]
WATER = [(0x3C, 0x9C, 0xB4), (0x5C, 0xC0, 0xD4), (0x6C, 0xC8, 0xD8), (0xB8, 0xEC, 0xF4)]
MUD = [(0x3E, 0x2C, 0x1C), (0x5E, 0x46, 0x30), (0x6B, 0x50, 0x38), (0x86, 0x68, 0x48)]


def save(path, img):
    out = ASSETS / path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- textures -------------------------------------------------------------------------------------------------------

def speckle(ramp, seed, edge=True):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            r = rng.random()
            c = ramp[1] if r < 0.6 else ramp[2] if r < 0.85 else ramp[0] if r < 0.95 else ramp[3]
            px[x, y] = c + (255,)
    return img


def bricks(ramp, seed):
    """Stone bricks: 4 rows of 8x4 bricks with dark mortar lines."""
    img = speckle(ramp, seed)
    px = img.load()
    for y in range(16):
        for x in range(16):
            row = y // 4
            offset = 4 if row % 2 else 0
            if y % 4 == 3 or (x + offset) % 8 == 7:
                px[x, y] = ramp[0] + (255,)
            elif y % 4 == 0:
                px[x, y] = ramp[3] + (255,)
    return img


def rain_top():
    img = oil.disc(COPPER, 201, (0x2A, 0x1C, 0x16))
    px = img.load()
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = (0x6C, 0xA8, 0xD8, 255)
    return img


def awg_top():
    img = oil.plate(BRASS, 211)
    px = img.load()
    for y in (3, 6, 9, 12):
        for x in range(2, 14):
            px[x, y] = COPPER[2] + (255,)
            px[x, y + 1] = COPPER[0] + (255,)
    return img


def awg_end():
    img = oil.plate(BRASS, 212)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 3.5:
                px[x, y] = (0x34, 0x28, 0x10, 255)
            elif d < 4.5:
                px[x, y] = BRASS[3] + (255,)
    return img


def water_surface(ramp, seed, bubbles=False):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = ramp[1] if (x + y * 2) % 7 else ramp[2]
            if rng.random() < 0.12:
                c = ramp[3] if bubbles else ramp[0]
            px[x, y] = c + (255,)
    return img


def textures():
    p = "textures/block/fluids3/"
    save(p + "rain_catcher_side.png", oil.band(oil.plate(COPPER, 200), 6, 8, COPPER[3], COPPER[0]))
    save(p + "rain_catcher_top.png", rain_top())
    save(p + "atmospheric_water_generator_side.png", oil.grille(BRASS, 210))
    save(p + "atmospheric_water_generator_top.png", awg_top())
    save(p + "atmospheric_water_generator_end.png", awg_end())
    save(p + "spa_bath_wall.png", bricks(STONE, 220))
    save(p + "spa_bath_rim.png", oil.plate(STONE, 221, rivets=False))
    save(p + "spa_bath_floor.png", speckle([STONE[0], STONE[0], STONE[1], STONE[1]], 222))
    save(p + "spa_bath_water.png", water_surface(WATER, 223))
    save(p + "spa_bath_mud.png", water_surface(MUD, 224, bubbles=True))


# ---- models, blockstates, items, loot ---------------------------------------------------------------------------------

def tex(name):
    return "%s:block/fluids3/%s" % (MOD, name)


def model(textures_, elements, particle):
    return {"textures": {**textures_, "particle": particle}, "elements": elements}


def models():
    out = ASSETS / "models/block/fluids3"
    write_json(out / "rain_catcher.json", model(
        {"side": tex("rain_catcher_side"), "top": tex("rain_catcher_top")},
        [box((3, 0, 3), (13, 12, 13), "#side"),
         box((1, 12, 1), (15, 14, 15), {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                         "up": "#top", "down": "#side"}),
         box((0, 14, 0), (16, 16, 16), {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                         "up": "#top", "down": "#side"}),
         box((1, 0, 1), (4, 3, 4), "#side"), box((12, 0, 1), (15, 3, 4), "#side"),
         box((1, 0, 12), (4, 3, 15), "#side"), box((12, 0, 12), (15, 3, 15), "#side")], tex("rain_catcher_side")))
    side, top, end = tex("atmospheric_water_generator_side"), tex("atmospheric_water_generator_top"), tex("atmospheric_water_generator_end")
    write_json(out / "atmospheric_water_generator.json", model(
        {"side": side, "top": top, "end": end},
        [box((0, 0, 2), (16, 16, 14), {"north": "#end", "south": "#end", "east": "#side", "west": "#side",
                                        "up": "#top", "down": "#side"})], side))
    base = {"wall": tex("spa_bath_wall"), "rim": tex("spa_bath_rim"), "floor": tex("spa_bath_floor"),
            "water": tex("spa_bath_water"), "mud": tex("spa_bath_mud")}
    tub = [box((0, 0, 0), (16, 2, 16), {"north": "#wall", "east": "#wall", "south": "#wall", "west": "#wall",
                                         "up": "#floor", "down": "#floor"}),
           box((0, 2, 0), (16, 8, 2), {"north": "#wall", "east": "#wall", "south": "#wall", "west": "#wall", "up": "#rim", "down": "#wall"}),
           box((0, 2, 14), (16, 8, 16), {"north": "#wall", "east": "#wall", "south": "#wall", "west": "#wall", "up": "#rim", "down": "#wall"}),
           box((0, 2, 2), (2, 8, 14), {"north": "#wall", "east": "#wall", "south": "#wall", "west": "#wall", "up": "#rim", "down": "#wall"}),
           box((14, 2, 2), (16, 8, 14), {"north": "#wall", "east": "#wall", "south": "#wall", "west": "#wall", "up": "#rim", "down": "#wall"})]
    write_json(out / "spa_bath_empty.json", model(base, tub, tex("spa_bath_wall")))
    for name, key in (("water", "#water"), ("mud", "#mud")):
        write_json(out / ("spa_bath_%s.json" % name), model(
            base, tub + [box((2, 2, 2), (14, 6, 14), key, faces=("up",))], tex("spa_bath_wall")))


def blockstates():
    bs = ASSETS / "blockstates"
    m = lambda n: "%s:block/fluids3/%s" % (MOD, n)
    write_json(bs / "rain_catcher.json", {"variants": {"": {"model": m("rain_catcher")}}})
    write_json(bs / "spa_bath.json", {"variants": {
        "fill=0": {"model": m("spa_bath_empty")}, "fill=1": {"model": m("spa_bath_water")},
        "fill=2": {"model": m("spa_bath_mud")}}})
    write_json(bs / "atmospheric_water_generator.json", {"variants": {
        "facing=%s" % f: ({"model": m("atmospheric_water_generator")} if y == 0
                          else {"model": m("atmospheric_water_generator"), "y": y})
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})


def items_and_loot():
    for block in BLOCKS:
        parent = "spa_bath_empty" if block == "spa_bath" else block
        write_json(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/fluids3/%s" % (MOD, parent)})
        write_json(DATA / ("loot_table/blocks/%s.json" % block), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def append_tag(path, ids):
    doc = json.loads(path.read_text())
    changed = False
    for bid in ids:
        full = "%s:%s" % (MOD, bid)
        if full not in doc["values"]:
            doc["values"].append(full)
            changed = True
    if changed:
        path.write_text(json.dumps(doc, indent=2) + "\n")


def tags():
    append_tag(MC_TAGS / "mineable/pickaxe.json", BLOCKS)
    write_json(DATA / "tags/worldgen/biome/hot_spring_biomes.json", {"values": [
        "#minecraft:is_taiga", "#minecraft:is_mountain", "#minecraft:is_badlands", "minecraft:snowy_plains",
        "minecraft:ice_spikes", "minecraft:swamp"]})


# ---- worldgen -------------------------------------------------------------------------------------------------------

def worldgen():
    write_json(DATA / "worldgen/configured_feature/hot_spring.json", {"type": "%s:hot_spring" % MOD, "config": {}})
    write_json(DATA / "worldgen/placed_feature/hot_spring.json", {
        "feature": "%s:hot_spring" % MOD,
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 60},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
            {"type": "minecraft:biome"}]})
    write_json(DATA / "neoforge/biome_modifier/hot_springs.json", {
        "type": "neoforge:add_features",
        "biomes": "#%s:hot_spring_biomes" % MOD,
        "features": "%s:hot_spring" % MOD,
        "step": "lakes"})


# ---- recipes --------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def shaped(name, pattern, key):
    write_json(DATA / ("recipe/crafting/fluids3/%s.json" % name), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"id": "%s:%s" % (MOD, name), "count": 1}})


def recipes():
    shaped("rain_catcher", ["S S", "SCS", " P "],
           {"S": item("create:copper_sheet"), "C": item("minecraft:cauldron"), "P": item("create:fluid_pipe")})
    shaped("atmospheric_water_generator", ["BPB", "TMT", "BCB"],
           {"B": item("create:brass_sheet"), "P": item("create:propeller"), "T": item("create:fluid_pipe"),
            "M": item("create:precision_mechanism"), "C": item("create:brass_casing")})
    shaped("spa_bath", ["B B", "BCB", "BBB"], {"B": item("minecraft:stone_bricks"), "C": item("create:copper_casing")})


# ---- lang -----------------------------------------------------------------------------------------------------------

K = "createevenmorerecipes."
W = K + "fluids3.water."
LANG_BLOCK = {
    "block.%s.rain_catcher" % MOD: "Rain Catcher",
    "block.%s.rain_catcher.tooltip.summary" % MOD: "A copper funnel that collects _Rain Water_ into a _4000 mB_ tank that pipes and buckets drain. Adds _20 mB_ every second while it rains on it, _40 mB_ in a thunderstorm.",
    "block.%s.rain_catcher.tooltip.condition1" % MOD: "Open to the sky",
    "block.%s.rain_catcher.tooltip.behaviour1" % MOD: "Needs rain to fall on the block above it: no roof, and not in a biome where rain turns to snow or never falls.",
    "block.%s.atmospheric_water_generator" % MOD: "Atmospheric Water Generator",
    "block.%s.atmospheric_water_generator.tooltip.summary" % MOD: "A kinetic condenser that wrings _Atmospheric Water_ out of the air into a _4000 mB_ tank that pipes drain. Needs _16 RPM_. Makes _10 mB x RPM / 32_ a second, times the humidity of its biome.",
    "block.%s.atmospheric_water_generator.tooltip.condition1" % MOD: "Humid biomes and rain",
    "block.%s.atmospheric_water_generator.tooltip.behaviour1" % MOD: "Humidity is the biome's downfall (at least _0.25_), _1.5x_ while it rains on the machine. A Cold Plate beside it boosts the output (Chilled _1.5x_, Frozen _2.5x_, Cryogenic _3x_) and drains its fluid while the generator runs.",
    "block.%s.spa_bath" % MOD: "Spa Bath",
    "block.%s.spa_bath.tooltip.summary" % MOD: "A stone tub for _1000 mB_ of Hot Spring Water, Warm Water or Thermal Mud, filled by bucket or pipe. Click it with an empty hand to soak for _100 mB_.",
    "block.%s.spa_bath.tooltip.condition1" % MOD: "Soak (empty hand)",
    "block.%s.spa_bath.tooltip.behaviour1" % MOD: "Water: _Regeneration II_ for 10 s and cures Poison. Mud: _Resistance_ for 60 s, _Regeneration_ for 10 s and cures Slowness. Once every _10 s_ per player.",
    # Goggles
    W + "rain.blocked": "Blocked from the sky",
    W + "rain.dry": "Not raining",
    W + "rain.raining": "Raining: %s mB/s",
    W + "rain.storm": "Thunderstorm: %s mB/s",
    W + "awg.slow": "Too slow: needs %s RPM",
    W + "awg.full": "Tank full",
    W + "awg.rate": "Condensing %s mB/s",
    W + "awg.humidity": "Humidity: %s%%",
    W + "awg.cold.none": "Cold: none",
    W + "awg.cold.chilled": "Cold: chilled (1.5x)",
    W + "awg.cold.frozen": "Cold: frozen (2.5x)",
    W + "awg.cold.cryogenic": "Cold: cryogenic (3x)",
    W + "awg.cold.absolute": "Cold: absolute (3x)",
    W + "soak.water": "You soak in the warm water and feel refreshed.",
    W + "soak.mud": "You coat yourself in thermal mud and feel hardy.",
    W + "soak.empty": "The bath needs at least %s mB.",
    W + "soak.cooldown": "You are still warm: soak again in %s s.",
    # JEI info pages
    K + "info.fluids3.rain_catcher": "Every second, with the sky open above it and rain falling on it, a Rain Catcher adds 20 mB of Rain Water to its 4000 mB tank (40 mB in a thunderstorm). It never fills when it is dry, under a roof, or where rain turns to snow. Pipes and buckets can drain the tank, nothing can fill it.",
    K + "info.fluids3.atmospheric_water_generator": "Needs 16 RPM (8 SU per RPM). Every second it makes 10 mB x RPM / 32 x humidity of Atmospheric Water into a 4000 mB tank that pipes drain. Humidity is the biome's downfall (at least 0.25), times 1.5 while it rains on the machine. A Cold Plate on any side multiplies the output: Chilled 1.5x, Frozen 2.5x, Cryogenic 3x, and the plate spends its fluid only while the generator runs with room in its tank.",
    K + "info.fluids3.spa_bath": "Holds 1000 mB of Hot Spring Water, Warm Water or Thermal Mud, filled by bucket or by pipe (it cannot be drained). An empty-handed click soaks for 100 mB, once every 10 seconds per player. Water gives Regeneration II for 10 s and cures Poison. Mud gives Resistance for 60 s and Regeneration for 10 s, and cures Slowness. Hot springs form in taiga, mountain, badlands, snowy plains, ice spike and swamp biomes, about one chunk in 60, with a mud pot beside one spring in four.",
}


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for key, value in LANG_BLOCK.items():
        data[key] = value
    LANG.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    textures()
    models()
    blockstates()
    items_and_loot()
    tags()
    worldgen()
    recipes()
    lang()
    print("ok")
