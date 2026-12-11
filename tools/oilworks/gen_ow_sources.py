#!/usr/bin/env python3
"""Oil Works S2 (sources and logistics): assets, data, recipes and lang. Never hand-edit what it writes; rerun it.

Usage (from the repo root, needs Pillow): python3 tools/oilworks/gen_ow_sources.py

Blocks: gas_wellhead, offshore_wellhead, tar_sand, platform_riser, platform_deck, oil_boom, oil_skimmer.
Writes (idempotent, a rerun leaves git status clean):
  assets: textures/block/oilworks/*.png, models/block/oilworks/*.json, blockstates/<id>.json, models/item/<id>.json
  data:   loot_table/blocks/<id>.json, the blocks' entries in minecraft tags mineable/{pickaxe,shovel} and needs_iron_tool
          (appended once), worldgen/{configured,placed}_feature/tar_sand_patch.json, neoforge/biome_modifier/tar_sands.json,
          tags/worldgen/biome/tar_sand_biomes.json, recipe/crafting/oilworks_sources/*.json, recipe/mixing/oilworks_sources/*.json
  lang:   one contiguous block at the end of en_us.json (setdefault), plus three in-place edits of existing Surveyor / Pumpjack
          texts (legend, Surveyor and Pumpjack info) that quote the deposit markers.
"""

import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/workshop"))
sys.path.insert(0, str(ROOT / "tools/fluids"))
from workshop_common import box  # noqa: E402
import gen_oil_blocks as oil  # noqa: E402  (plate, band, grille, disc and the palettes)

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"

BLOCKS = ["gas_wellhead", "offshore_wellhead", "tar_sand", "platform_riser", "platform_deck", "oil_boom", "oil_skimmer"]
ORANGE = [(0x5A, 0x2A, 0x08), (0xC8, 0x5A, 0x10), (0xE8, 0x7A, 0x1C), (0xF8, 0xA0, 0x48)]


def save(path, img):
    out = ASSETS / path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- textures -------------------------------------------------------------------------------------------------------

def lattice(ramp, seed):
    """Steel lattice (riser): plate with an X brace in every 8x8 cell."""
    img = oil.plate(ramp, seed, rivets=False)
    px = img.load()
    for y in range(16):
        for x in range(16):
            lx, ly = x % 8, y % 8
            if lx == ly or lx + ly == 7:
                px[x, y] = ramp[3] + (255,)
            elif lx in (0, 7) or ly in (0, 7):
                px[x, y] = ramp[0] + (255,)
    return img


def deck_top(ramp, seed):
    """Grating plate: a grid of dark slots."""
    img = oil.plate(ramp, seed)
    px = img.load()
    for y in range(2, 14, 4):
        for x in range(2, 14, 4):
            for dy in range(2):
                for dx in range(2):
                    px[x + dx, y + dy] = ramp[0] + (255,)
    return img


def boom_texture():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = ORANGE[2] if (x // 4) % 2 == 0 else (0x28, 0x28, 0x28)
            if y in (0, 15):
                c = ORANGE[0] if (x // 4) % 2 == 0 else (0x10, 0x10, 0x10)
            elif y == 1:
                c = ORANGE[3] if (x // 4) % 2 == 0 else (0x44, 0x44, 0x44)
            px[x, y] = c + (255,)
    return img


def tar_sand_texture():
    import random
    rng = random.Random(77)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [(0x2E, 0x24, 0x18), (0x38, 0x2C, 0x1C), (0x22, 0x1A, 0x12), (0x46, 0x38, 0x24)]
    for y in range(16):
        for x in range(16):
            r = rng.random()
            c = base[0] if r < 0.5 else base[1] if r < 0.8 else base[2] if r < 0.93 else base[3]
            px[x, y] = c + (255,)
    return img


def textures():
    g, s = oil.GRAPHITE, oil.STEEL
    save("textures/block/oilworks/gas_ring.png", oil.band(oil.plate(g, 71), 3, 13, (0x4A, 0x9A, 0x8C), (0x2A, 0x5A, 0x52)))
    save("textures/block/oilworks/gas_vent.png", oil.grille(g, 72))
    save("textures/block/oilworks/offshore_ring.png", oil.band(oil.plate(s, 81), 4, 12, ORANGE[2], ORANGE[0]))
    save("textures/block/oilworks/offshore_plate.png", oil.plate(s, 82))
    save("textures/block/oilworks/riser.png", lattice(g, 91))
    save("textures/block/oilworks/deck_top.png", deck_top(g, 92))
    save("textures/block/oilworks/deck_side.png", oil.band(oil.plate(g, 93), 0, 3, oil.HAZARD[0], oil.HAZARD[1]))
    save("textures/block/oilworks/deck_bottom.png", oil.plate(g, 94, rivets=False))
    save("textures/block/oilworks/boom.png", boom_texture())
    save("textures/block/oilworks/skimmer_hull.png", oil.band(oil.plate(g, 95), 6, 10, ORANGE[2], ORANGE[0]))
    save("textures/block/oilworks/skimmer_tank.png", oil.band(oil.plate(s, 96), 3, 13, (0x2A, 0x20, 0x16), (0x14, 0x10, 0x0C)))
    save("textures/block/oilworks/skimmer_top.png", oil.disc(s, 97, (0x1C, 0x16, 0x10)))
    save("textures/block/oilworks/tar_sand.png", tar_sand_texture())


# ---- models, blockstates, items, loot ---------------------------------------------------------------------------------

def tex(name):
    return "%s:block/oilworks/%s" % (MOD, name)


def otex(name):
    return "%s:block/oil/%s" % (MOD, name)


def model(textures_, elements, particle):
    return {"textures": {**textures_, "particle": particle}, "elements": elements}


def models():
    out = ASSETS / "models/block/oilworks"
    plate = otex("wellhead_top")
    write_json(out / "gas_wellhead.json", model(
        {"plate": plate, "ring": tex("gas_ring"), "vent": tex("gas_vent")},
        [box((0, 0, 0), (16, 3, 16), "#plate"),
         box((2, 3, 2), (14, 9, 14), "#ring"),
         box((5, 9, 5), (11, 14, 11), "#vent"),
         box((3, 14, 3), (13, 16, 13), "#plate")], plate))
    write_json(out / "offshore_wellhead.json", model(
        {"plate": tex("offshore_plate"), "ring": tex("offshore_ring")},
        [box((0, 0, 0), (16, 3, 16), "#plate"),
         box((2, 3, 2), (14, 13, 14), "#ring"),
         box((0, 13, 0), (16, 16, 16), "#plate")], tex("offshore_plate")))
    write_json(out / "platform_riser.json", model(
        {"lattice": tex("riser")},
        [box((4, 0, 4), (12, 16, 12), "#lattice"),
         box((3, 3, 3), (13, 5, 13), "#lattice"),
         box((3, 11, 3), (13, 13, 13), "#lattice")], tex("riser")))
    write_json(out / "platform_deck.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": tex("deck_top"), "side": tex("deck_side"), "bottom": tex("deck_bottom"),
                     "particle": tex("deck_side")}})
    write_json(out / "oil_boom.json", model(
        {"boom": tex("boom")},
        [box((0, 0, 1), (16, 4, 7), "#boom"),
         box((0, 0, 9), (16, 4, 15), "#boom"),
         box((6, 1, 7), (10, 3, 9), "#boom")], tex("boom")))
    write_json(out / "oil_skimmer.json", model(
        {"hull": tex("skimmer_hull"), "tank": tex("skimmer_tank"), "top": tex("skimmer_top"), "plate": otex("plate")},
        [box((0, 0, 0), (16, 4, 16), "#hull"),
         box((2, 4, 2), (14, 12, 14), {"north": "#tank", "east": "#tank", "south": "#tank", "west": "#tank",
                                       "up": "#top", "down": "#plate"}),
         box((4, 4, 0), (12, 8, 2), "#plate")], tex("skimmer_hull")))
    write_json(out / "tar_sand.json", {"parent": "minecraft:block/cube_all", "textures": {"all": tex("tar_sand")}})


def blockstates():
    bs = ASSETS / "blockstates"
    m = lambda n: "%s:block/oilworks/%s" % (MOD, n)
    for name in ("gas_wellhead", "offshore_wellhead", "platform_deck", "oil_boom", "tar_sand"):
        write_json(bs / (name + ".json"), {"variants": {"": {"model": m(name)}}})
    write_json(bs / "platform_riser.json", {"variants": {"waterlogged=false": {"model": m("platform_riser")},
                                                         "waterlogged=true": {"model": m("platform_riser")}}})
    write_json(bs / "oil_skimmer.json", {"variants": {
        "facing=%s" % f: ({"model": m("oil_skimmer")} if y == 0 else {"model": m("oil_skimmer"), "y": y})
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})


def items_and_loot():
    for block in BLOCKS:
        write_json(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/oilworks/%s" % (MOD, block)})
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
    append_tag(MC_TAGS / "mineable/pickaxe.json", ["gas_wellhead", "offshore_wellhead", "platform_riser", "platform_deck", "oil_skimmer"])
    append_tag(MC_TAGS / "mineable/axe.json", ["oil_boom"])
    append_tag(MC_TAGS / "mineable/shovel.json", ["tar_sand"])
    append_tag(MC_TAGS / "needs_iron_tool.json", ["gas_wellhead", "offshore_wellhead", "platform_riser", "platform_deck"])
    write_json(DATA / "tags/worldgen/biome/tar_sand_biomes.json", {"values": ["#minecraft:is_badlands", "minecraft:desert"]})


# ---- worldgen -------------------------------------------------------------------------------------------------------

def worldgen():
    state = {"Name": "%s:tar_sand" % MOD}
    write_json(DATA / "worldgen/configured_feature/tar_sand_patch.json", {
        "type": "minecraft:ore",
        "config": {
            "discard_chance_on_air_exposure": 0.0,
            "size": 30,
            "targets": [
                {"state": state, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:sand"}},
                {"state": state, "target": {"predicate_type": "minecraft:block_match", "block": "minecraft:sandstone"}},
                {"state": state, "target": {"predicate_type": "minecraft:block_match", "block": "minecraft:red_sandstone"}}]}})
    write_json(DATA / "worldgen/placed_feature/tar_sand_patch.json", {
        "feature": "%s:tar_sand_patch" % MOD,
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 15},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
            {"type": "minecraft:random_offset", "xz_spread": 0,
             "y_spread": {"type": "minecraft:uniform", "min_inclusive": -6, "max_inclusive": -2}},
            {"type": "minecraft:biome"}]})
    write_json(DATA / "neoforge/biome_modifier/tar_sands.json", {
        "type": "neoforge:add_features",
        "biomes": "#%s:tar_sand_biomes" % MOD,
        "features": "%s:tar_sand_patch" % MOD,
        "step": "underground_ores"})


# ---- recipes --------------------------------------------------------------------------------------------------------

CAST = {"tag": "createevenmorerecipes:gated/plates/cast_iron"}
STEEL = {"tag": "createevenmorerecipes:gated/plates/steel"}


def item(i):
    return {"item": i}


def shapeless(name, ingredients, result, count=1):
    write_json(DATA / ("recipe/crafting/oilworks_sources/%s.json" % name), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
        "result": {"id": "%s:%s" % (MOD, result), "count": count}})


def shaped(name, pattern, key, result, count=1):
    write_json(DATA / ("recipe/crafting/oilworks_sources/%s.json" % name), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"id": "%s:%s" % (MOD, result), "count": count}})


def recipes():
    shapeless("gas_wellhead", [item("%s:wellhead" % MOD), CAST, CAST, item("create:fluid_valve"), item("create:fluid_tank")],
              "gas_wellhead")
    shaped("platform_riser", ["P", "B", "P"], {"P": CAST, "B": item("minecraft:iron_bars")}, "platform_riser", 4)
    shaped("platform_deck", ["PB", "BP"], {"P": CAST, "B": item("minecraft:iron_bars")}, "platform_deck", 2)
    shapeless("offshore_wellhead", [item("%s:wellhead" % MOD), STEEL, STEEL, item("%s:thermal_mechanism" % MOD),
                                    item("%s:platform_riser" % MOD), item("%s:platform_riser" % MOD), item("create:fluid_valve")],
              "offshore_wellhead")
    shaped("oil_boom", ["RWR"], {"R": item("%s:rubber" % MOD), "W": item("minecraft:orange_wool")}, "oil_boom", 2)
    shapeless("oil_skimmer", [item("create:mechanical_pump"), item("create:fluid_tank"), CAST, CAST, item("create:propeller"),
                              item("%s:oil_boom" % MOD)], "oil_skimmer")
    # Tar Sand + water, heated: Heavy Crude. (The Centrifuge's recipe type takes a single fluid and no items, so the Mixer does it.)
    write_json(DATA / "recipe/mixing/oilworks_sources/tar_sand.json", {
        "type": "create:mixing", "heat_requirement": "heated",
        "ingredients": [item("%s:tar_sand" % MOD),
                        {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 500}],
        "results": [{"id": "%s:heavy_crude" % MOD, "amount": 250}, {"id": "minecraft:sand"}]})


# ---- lang -----------------------------------------------------------------------------------------------------------

K = "createevenmorerecipes."
LANG_BLOCK = {
    "block.%s.gas_wellhead" % MOD: "Gas Wellhead",
    "block.%s.gas_wellhead.tooltip.summary" % MOD: "A passive well head over a gas pocket. Draws _100 mB/s_ times the richness of Natural Gas (Sour Gas from a sour deposit) into an _8000 mB_ tank that pipes drain. No Pumpjack needed.",
    "block.%s.gas_wellhead.tooltip.condition1" % MOD: "One active Gas Wellhead per chunk",
    "block.%s.gas_wellhead.tooltip.behaviour1" % MOD: "A chunk has a gas pocket in about _1 in 5_ deposits, and some chunks hold gas only. An empty pocket still gives _5%%_. The Seismic Surveyor marks pockets with a _g_.",
    "block.%s.offshore_wellhead" % MOD: "Offshore Wellhead",
    "block.%s.offshore_wellhead.tooltip.summary" % MOD: "A Wellhead for the sea. It stands on a _3x3_ of Platform Decks at or above sea level over a column of Platform Risers that reaches the seabed under at least _3_ blocks of water. A Pumpjack on top pumps at _2x_.",
    "block.%s.offshore_wellhead.tooltip.condition1" % MOD: "Without an Oil Boom within 4 blocks",
    "block.%s.offshore_wellhead.tooltip.behaviour1" % MOD: "A running well blows out with a _1%%_ chance per minute (see the config) and spills an Oil Slick. An Oil Skimmer collects it.",
    "block.%s.tar_sand" % MOD: "Tar Sand",
    "block.%s.tar_sand.tooltip.summary" % MOD: "Sand soaked in heavy oil. Falls like sand. Heated in a Mixer with _500 mB_ water it gives _250 mB_ Heavy Crude and sand.",
    "block.%s.platform_riser" % MOD: "Platform Riser",
    "block.%s.platform_riser.tooltip.summary" % MOD: "A lattice column for Offshore Platforms. It can be placed in water and waterlogs itself. A column of risers from a Platform Deck down to the seabed forms the platform.",
    "block.%s.platform_deck" % MOD: "Platform Deck",
    "block.%s.platform_deck.tooltip.summary" % MOD: "Grating for an Offshore Platform. Nine of them in a _3x3_ under an Offshore Wellhead, at or above sea level.",
    "block.%s.oil_boom" % MOD: "Oil Boom",
    "block.%s.oil_boom.tooltip.summary" % MOD: "A floating barrier. Oil Slick cannot spread into it, and a well with a Boom within _4_ blocks never blows out. Click the water to place it.",
    "block.%s.oil_skimmer" % MOD: "Oil Skimmer",
    "block.%s.oil_skimmer.tooltip.summary" % MOD: "A floating machine that scoops Oil Slick, Crude Oil, Bitumen and Heavy Crude sources off the water surface within _4_ blocks, one per _20 ticks_, into a _4000 mB_ tank that pipes drain. Needs _16 RPM_.",
    # Surveyor and wellhead goggles
    K + "fluids.surveyor.own_heavy": "Heavy oil: pumps at 0.7x as Heavy Crude",
    K + "fluids.surveyor.own_gas": "Gas pocket: %s B of Natural Gas",
    K + "fluids.surveyor.own_gas_sour": "Gas pocket: %s B of Sour Gas",
    K + "fluids.wellhead.heavy": "Heavy deposit: Heavy Crude at 0.7x",
    K + "fluids.wellhead.unformed": "Platform not formed",
    # Gas Wellhead goggles and Display Source
    K + "oilworks.gaswell.no_gas": "No gas pocket under this chunk",
    K + "oilworks.gaswell.other_well": "Another Gas Wellhead drains this chunk",
    K + "oilworks.gaswell.empty": "Pocket empty: trickling at 5%%",
    K + "oilworks.gaswell.pocket_sweet": "Gas pocket: %1$s B, richness %2$s",
    K + "oilworks.gaswell.pocket_sour": "Sour gas pocket: %1$s B, richness %2$s",
    K + "oilworks.gaswell.rate": "Drawing %s mB/s",
    K + "oilworks.gaswell.full": "Tank full or holds another gas",
    K + "display_source.gas_wellhead": "Gas Wellhead",
    K + "display_source.gas_wellhead.empty": "Empty",
    K + "display_source.gas_wellhead.tank": "%1$s: %2$s / %3$s mB",
    K + "display_source.gas_wellhead.rate": "Rate: %s mB/s",
    K + "display_source.gas_wellhead.pocket": "Pocket: %s B left",
    K + "display_source.gas_wellhead.depleted": "Pocket empty",
    K + "display_source.gas_wellhead.no_pocket": "No gas pocket",
    # Offshore platform and Skimmer
    K + "oilworks.offshore.formed": "Platform formed: %s blocks of water",
    K + "oilworks.offshore.unformed": "Platform not formed",
    K + "oilworks.offshore.no_boom": "No Oil Boom within 4 blocks: blowout risk",
    K + "oilworks.offshore.blowout": "Blowout! Oil Slick at %1$s %2$s %3$s",
    K + "oilworks.offshore.reason.1": "Needs a 3x3 of Platform Decks right under it",
    K + "oilworks.offshore.reason.2": "The deck must be at or above sea level",
    K + "oilworks.offshore.reason.3": "Needs a column of Platform Risers under a deck block",
    K + "oilworks.offshore.reason.4": "The risers must reach a solid seabed",
    K + "oilworks.offshore.reason.5": "Needs at least 3 risers in water",
    K + "oilworks.skimmer.slow": "Too slow: needs %s RPM",
    K + "oilworks.skimmer.full": "Tank full",
    # JEI info pages
    K + "info.oilworks.gas_wellhead": "About one deposit in five has a gas pocket of 100 to 1000 buckets, and 5%% of chunks hold gas only (Sour Gas from sour deposits, else Natural Gas). A Gas Wellhead draws 100 mB/s times the richness into an 8000 mB tank that pipes drain, with no Pumpjack. An empty pocket still gives 5%%. One active Gas Wellhead per chunk. The Seismic Surveyor shows pockets with a g.",
    K + "info.oilworks.offshore_wellhead": "Stand it on the middle of a 3x3 of Platform Decks at or above sea level, with a column of Platform Risers from any of the nine decks down to a solid seabed under at least 3 blocks of water. It then drains the chunk of the riser column's bottom and a Pumpjack on top pumps at 2x. Without an Oil Boom within 4 blocks a running well has a 1%% chance per minute (configurable) to blow out and spill an Oil Slick.",
    K + "info.oilworks.tar_sand": "Tar Sand forms patches near the surface in deserts and badlands (about one chunk in 15) and falls like sand. Heat it in a Mixer with 500 mB water: 250 mB Heavy Crude and a sand.",
    K + "info.oilworks.platform_riser": "A column of risers from a Platform Deck to the seabed forms an Offshore Platform. Placed in water it waterlogs itself.",
    K + "info.oilworks.platform_deck": "Nine decks in a 3x3, at or above sea level, carry an Offshore Wellhead on the middle one.",
    K + "info.oilworks.oil_boom": "Floats on the water surface. An Oil Slick cannot spread into it, so a ring of Booms contains a spill, and a well with a Boom within 4 blocks never blows out.",
    K + "info.oilworks.oil_skimmer": "Needs 16 RPM (4 SU per RPM). Every 20 ticks it removes one Oil Slick, Crude Oil, Bitumen or Heavy Crude source in a 9x9 on the water surface into a 4000 mB tank that pipes drain.",
}

# Existing texts that quote the deposit markers, edited in place: key -> (old, new)
LANG_EDITS = {
    K + "fluids.surveyor.legend": (None, "· none, s small, m medium, L large, H huge, * sour, h heavy, g gas pocket"),
    K + "info.fluids.seismic_surveyor": (
        "with a star for sour oil, plus",
        "with a star for sour oil, an h for a heavy deposit and a g for a gas pocket, plus"),
    K + "info.fluids.pumpjack": (
        "Sweet oil gives Crude Oil, sour oil gives Sour Crude, which needs a Hydrotreater.",
        "Sweet oil gives Crude Oil (a quarter of the sweet deposits are heavy and give Heavy Crude at 0.7x), sour oil gives Sour Crude, which needs a Hydrotreater."),
}


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for key, (old, new) in LANG_EDITS.items():
        current = data.get(key)
        if current is None:
            continue
        if old is None:
            data[key] = new
        elif old in current:
            data[key] = current.replace(old, new)
    for key, value in LANG_BLOCK.items():
        data.setdefault(key, value)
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
