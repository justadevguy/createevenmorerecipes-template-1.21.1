#!/usr/bin/env python3
"""Industry III: textures, models, blockstates, loot, crafting + frame_processing recipes, advancements, tags and lang
for the expandable framework multiblocks (java: industry3/frame/FrameMachine.ALL). Idempotent."""
import json
import re
import colorsys
import hashlib
import sys
from pathlib import Path
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from genlib import save_png  # noqa: E402  (leaves a picture alone when its pixels are the same)

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parents[2]
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD
MC_DATA = ROOT / "src/main/resources/data/minecraft"
LANG_PATH = ASSETS / "lang/en_us.json"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/industry3/frame/FrameMachine.java"

# Machines are read from the Java list so the two never drift.
MACHINES = [dict(zip(("id", "name", "shape", "body", "special", "info"), m)) for m in re.findall(
    r'new FrameMachine\("([^"]+)", "([^"]+)", FrameShape\.(\w+), "([^"]+)", "([^"]+)",\s*"([^"]+)"[,)]', JAVA.read_text())]
assert len(MACHINES) >= 36, len(MACHINES)   # more come from tools/tables/frames_table.py


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def accent(machine_id):
    h = int(hashlib.md5(machine_id.encode()).hexdigest()[:4], 16) / 65535
    r, g, b = colorsys.hsv_to_rgb(h, 0.55, 0.9)
    return (int(r * 255), int(g * 255), int(b * 255))


def shade(rgb, d):
    return tuple(max(0, min(255, c + d)) for c in rgb)


def texture(path, base, acc, kind, tier):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (*base, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(*shade(base, -35), 255))
    d.line([(1, 1), (14, 1)], fill=(*shade(base, 25), 255))
    d.line([(1, 1), (1, 14)], fill=(*shade(base, 25), 255))
    if tier == "compressed":  # Blazesteel rim
        d.rectangle([1, 1, 14, 14], outline=(0xE0, 0x7A, 0x20, 255))
    elif tier == "cast_iron":  # cold blue-grey double rim, rivets in the corners
        d.rectangle([1, 1, 14, 14], outline=(0x7F, 0xA6, 0xC9, 255))
        d.rectangle([2, 2, 13, 13], outline=(*shade(base, -20), 255))
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            d.point((x, y), fill=(0xC8, 0xD4, 0xE0, 255))
    elif tier == "titanium":  # pale violet rim, bolts at the edge midpoints
        d.rectangle([1, 1, 14, 14], outline=(0xB8, 0xA8, 0xE0, 255))
        for x, y in ((7, 2), (7, 13), (2, 7), (13, 7)):
            d.point((x, y), fill=(0xF0, 0xEC, 0xFF, 255))
    elif tier == "carbon_steel":  # blue-black base, cyan double rim, bright corner studs
        d.rectangle([1, 1, 14, 14], outline=(0x40, 0xC8, 0xE8, 255))
        d.rectangle([2, 2, 13, 13], outline=(0x20, 0x70, 0x90, 255))
        for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
            d.point((x, y), fill=(0xE8, 0xFC, 0xFF, 255))
    elif tier == "cryosteel":  # pale ice base, white-blue double rim, frost crystals at the edge midpoints
        d.rectangle([1, 1, 14, 14], outline=(0xE4, 0xF8, 0xFF, 255))
        d.rectangle([2, 2, 13, 13], outline=(0x78, 0xB4, 0xD8, 255))
        for x, y in ((7, 1), (7, 14), (1, 7), (14, 7)):
            d.point((x, y), fill=(0xFF, 0xFF, 0xFF, 255))
    if kind == "body":
        for y in (5, 8, 11):
            d.line([(3, y), (12, y)], fill=(*shade(base, -22), 255))
        d.rectangle([6, 6, 9, 9], fill=(*acc, 255))
    elif kind == "special":
        d.ellipse([4, 4, 11, 11], fill=(*acc, 255), outline=(*shade(base, -40), 255))
        d.rectangle([7, 7, 8, 8], fill=(255, 255, 255, 255))
    elif kind == "front":
        d.rectangle([3, 3, 12, 12], fill=(*shade(base, -45), 255), outline=(*acc, 255))
        d.rectangle([5, 5, 10, 10], fill=(*acc, 255))
    elif kind == "relief":
        for x in range(3, 14, 3):
            d.line([(x, 3), (x, 12)], fill=(*shade(base, -50), 255), width=1)
        d.rectangle([2, 2, 13, 13], outline=(0xFF, 0xA0, 0x30, 255))
    elif kind == "casing":
        for y in (3, 7, 11):
            d.line([(2, y), (13, y)], fill=(*shade(base, -25), 255))
        for x in (4, 8, 12):
            d.line([(x, 0), (x, 15)], fill=(*shade(base, 12), 255))
    elif kind == "glass":
        img = Image.new("RGBA", (16, 16), (0xB8, 0xE8, 0xF4, 90))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 15, 15], outline=(0x60, 0x70, 0x80, 255))
        d.line([(3, 12), (12, 3)], fill=(255, 255, 255, 170))
        d.line([(3, 8), (8, 3)], fill=(255, 255, 255, 120))
    elif kind == "console":
        d.rectangle([2, 3, 13, 8], fill=(0x10, 0x20, 0x30, 255), outline=(*acc, 255))
        for i, x in enumerate(range(3, 13, 3)):
            d.rectangle([x, 11, x + 1, 12], fill=(255, 60 + 40 * i, 60, 255))
    save_png(path, img)


ids = []   # (id, name, tooltip)


def block(block_id, name, tooltip, base, acc, kind, tier="steel", controller=False, translucent=False):
    ids.append((block_id, name, tooltip))
    texture(ASSETS / f"textures/block/{block_id}.png", base, acc, "side" if controller else kind, tier)
    if controller:
        texture(ASSETS / f"textures/block/{block_id}_front.png", base, acc, "front", "steel")
        write_json(ASSETS / f"models/block/{block_id}.json", {"parent": "minecraft:block/orientable", "textures": {
            "front": f"{MOD}:block/{block_id}_front", "side": f"{MOD}:block/{block_id}", "top": f"{MOD}:block/{block_id}"}})
        write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": {
            "facing=north": {"model": f"{MOD}:block/{block_id}"},
            "facing=east": {"model": f"{MOD}:block/{block_id}", "y": 90},
            "facing=south": {"model": f"{MOD}:block/{block_id}", "y": 180},
            "facing=west": {"model": f"{MOD}:block/{block_id}", "y": 270}}})
    else:
        model = {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{block_id}"}}
        if translucent:
            model["render_type"] = "minecraft:translucent"
        write_json(ASSETS / f"models/block/{block_id}.json", model)
        write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": {"": {"model": f"{MOD}:block/{block_id}"}}})
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": f"{MOD}:block/{block_id}"})
    write_json(DATA / f"loot_table/blocks/{block_id}.json", {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def gate(form, metal="steel"):
    return {"tag": f"{MOD}:gated/{form}/{metal}"}


def shaped(block_id, pattern, key, count=1):
    write_json(DATA / f"recipe/crafting/industry3/{block_id}.json", {"type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": pattern, "key": key, "result": {"id": f"{MOD}:{block_id}", "count": count}})


def shapeless(block_id, ingredients):
    write_json(DATA / f"recipe/crafting/industry3/{block_id}.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": ingredients, "result": {"id": f"{MOD}:{block_id}", "count": 1}})


MECH = {"item": f"{MOD}:thermal_mechanism"}
BLAZE = {"item": f"{MOD}:blazesteel_sheet_block"}
SHAPE_TEXT = {"TOWER": "Segments stack straight up on the controller.",
              "LINE": "Segments extend in a straight line behind the controller.",
              "HALL": "Segments spread over a flat layer around the controller."}
GOGGLES = {}

# (tier, id prefix, name prefix, base colour, weight, cap, special value, max runs): mirrors industry3/frame/FrameTier.java
TIERS = [("steel", "", "", (0x80, 0x88, 0x94), 1, 16, 1, 64),
         ("compressed", "compressed_", "Compressed ", (0x36, 0x3A, 0x42), 4, 32, 2, 64),
         ("cast_iron", "cast_iron_", "Cast Iron ", (0x4A, 0x44, 0x48), 8, 24, 3, 128),
         ("titanium", "titanium_", "Titanium ", (0x7C, 0x76, 0x92), 6, 24, 2, 96),
         ("carbon_steel", "carbon_steel_", "Carbon Steel ", (0x2C, 0x38, 0x52), 12, 20, 4, 192),
         ("cryosteel", "cryosteel_", "Cryosteel ", (0x6C, 0x9C, 0xB8), 16, 16, 5, 256)]
TIER_METAL = {"steel": "Steel", "compressed": "Blazesteel", "cast_iron": "Cast Iron", "titanium": "Titanium", "carbon_steel": "Carbon Steel",
              "cryosteel": "Cryosteel"}
CAST_SHEET = {"item": f"{MOD}:cast_iron_sheet_block"}
TITANIUM_SHEET = {"item": f"{MOD}:titanium_sheet_block"}
HEAVY_CASTING = {"item": f"{MOD}:heavy_carbon_steel_casting"}
ARMOR_PLATE = {"item": f"{MOD}:impact_bonded_armor_plate"}
CRYO_SHEET = {"item": f"{MOD}:cryosteel_sheet_block"}
CRYO_MECH = {"item": f"{MOD}:cryo_mechanism"}
FORGING = {"item": f"{MOD}:certified_titanium_forging"}
for m in MACHINES:
    acc = accent(m["id"])
    mid = m["id"]
    block(f"{mid}_controller", f"{m['name']} Controller",
          f"Controller of the {m['name']}. {m['info']} {SHAPE_TEXT[m['shape']]}", (0x6A, 0x72, 0x7E), acc, "front", controller=True)
    for tier, prefix, cname, base, weight, cap, special, runs in TIERS:
        block(f"{prefix}{mid}_body", f"{cname}{m['body']} Segment",
              f"Adds throughput to the {m['name']}: weight {weight} (more runs per cycle and bigger tanks). "
              f"{TIER_METAL[tier]} tier: at most {cap} per structure, up to {runs} runs per cycle.", base, acc, "body", tier)
        block(f"{prefix}{mid}_special", f"{cname}{m['special']} Segment",
              f"Unlocks the key recipes of the {m['name']} (counts {special} towards a recipe's special requirement).",
              base, acc, "special", tier)
    shaped(f"{mid}_controller", ["PMP", "BTB", "PIP"], {"P": gate("plates"), "M": MECH, "B": {"item": f"{MOD}:{mid}_body"},
           "T": {"item": "create:fluid_tank"}, "I": gate("ingots")})
    shaped(f"{mid}_body", ["PIP", "I I", "PIP"], {"P": gate("plates"), "I": gate("ingots")}, 2)
    shaped(f"{mid}_special", ["PMP", "PBP", "PMP"], {"P": gate("plates"), "M": MECH, "B": {"item": f"{MOD}:{mid}_body"}})
    shapeless(f"compressed_{mid}_body", [{"item": f"{MOD}:{mid}_body"}, BLAZE, gate("plates"), gate("plates")])
    shapeless(f"compressed_{mid}_special", [{"item": f"{MOD}:{mid}_special"}, BLAZE, gate("plates"), gate("plates")])
    for part in ("body", "special"):
        shapeless(f"cast_iron_{mid}_{part}", [{"item": f"{MOD}:compressed_{mid}_{part}"}, CAST_SHEET,
                                              gate("plates", "cast_iron"), gate("plates", "cast_iron")])
    # Industry IV: Titanium rides on the Steel segment, Carbon Steel on the Compressed one plus a heavy part
    shapeless(f"titanium_{mid}_body", [{"item": f"{MOD}:{mid}_body"}, TITANIUM_SHEET,
                                       gate("plates", "titanium"), gate("plates", "titanium")])
    shapeless(f"titanium_{mid}_special", [{"item": f"{MOD}:{mid}_special"}, FORGING,
                                          gate("plates", "titanium"), gate("plates", "titanium")])
    shapeless(f"carbon_steel_{mid}_body", [{"item": f"{MOD}:compressed_{mid}_body"}, HEAVY_CASTING,
                                           gate("plates", "carbon_steel"), gate("plates", "carbon_steel")])
    shapeless(f"carbon_steel_{mid}_special", [{"item": f"{MOD}:compressed_{mid}_special"}, ARMOR_PLATE,
                                              gate("plates", "carbon_steel"), gate("plates", "carbon_steel")])
    # Cryosteel chat 2: rides on the Carbon Steel segment (the heaviest); the special one takes the Cryo Mechanism (the gate item)
    shapeless(f"cryosteel_{mid}_body", [{"item": f"{MOD}:carbon_steel_{mid}_body"}, CRYO_SHEET,
                                        gate("plates", "cryosteel"), gate("plates", "cryosteel")])
    shapeless(f"cryosteel_{mid}_special", [{"item": f"{MOD}:carbon_steel_{mid}_special"}, CRYO_MECH,
                                           gate("plates", "cryosteel"), gate("plates", "cryosteel")])

block("relief_hatch", "Relief Hatch", "Joins any framework structure. When the machine stalls on full output for 10 seconds it vents its output fluids, so it never jams for good.",
      (0x8A, 0x78, 0x66), (0xFF, 0xA0, 0x30), "relief")
shaped("relief_hatch", ["PPP", "BVB", "PPP"], {"P": gate("plates"), "B": {"item": "minecraft:iron_bars"}, "V": {"item": "create:fluid_valve"}})
block("insulated_casing", "Insulated Casing", "Wraps a framework machine. Joins the structure like a segment but adds no weight and counts for nothing: cosmetic only (up to 64 per structure).",
      (0xA8, 0xA0, 0x94), (0xD0, 0xC0, 0xA0), "casing")
shaped("insulated_casing", ["PBP", "BIB", "PBP"], {"P": gate("plates"), "B": {"item": "minecraft:brick"}, "I": gate("ingots")}, 4)
block("glass_roof", "Glass Roof", "A see-through roof or wall for a framework machine. Joins the structure like a segment but adds no weight and counts for nothing: cosmetic only (up to 64 per structure).",
      (0xB8, 0xE8, 0xF4), (0xFF, 0xFF, 0xFF), "glass", translucent=True)
shaped("glass_roof", ["GGG", "P P"], {"G": {"item": "minecraft:glass"}, "P": gate("plates")}, 3)
block("control_console", "Control Console", "Place it against a controller: redstone signal 1-14 slows the machine, 15 pauses it.",
      (0x4A, 0x58, 0x6A), (0x40, 0xC0, 0xF0), "console")
shaped("control_console", ["PRP", "CMC", "PPP"], {"P": gate("plates"), "R": {"item": "minecraft:redstone"},
       "C": {"item": "minecraft:comparator"}, "M": MECH})

block("status_lamp", "Status Lamp", "Place it against a framework or Grand Multiblock controller: green when running, red when stalled or missing heat, structure, power or sun, blue when paused, dark when idle.",
      (0x3A, 0x44, 0x3A), (0x40, 0xE0, 0x60), "lamp")
shaped("status_lamp", ["PLP", "CMC", "PPP"], {"P": gate("plates"), "L": {"item": "minecraft:redstone_lamp"},
       "C": {"item": "minecraft:comparator"}, "M": MECH})
# four lamp states: off, green, red, blue (model per state; the block state is `status`)
for st, col in enumerate([(0x30, 0x34, 0x30), (0x40, 0xE0, 0x60), (0xE8, 0x38, 0x30), (0x40, 0x90, 0xF0)]):
    tex = ASSETS / f"textures/block/status_lamp_{st}.png"
    img = Image.new("RGBA", (16, 16), (0x3A, 0x44, 0x3A, 255))
    dr = ImageDraw.Draw(img)
    dr.rectangle([0, 0, 15, 15], outline=(0x20, 0x28, 0x20, 255))
    dr.rectangle([3, 3, 12, 12], fill=(*col, 255), outline=(0x20, 0x28, 0x20, 255))
    if st:
        dr.rectangle([5, 5, 7, 7], fill=(255, 255, 255, 200))
    save_png(tex, img)
    write_json(ASSETS / f"models/block/status_lamp_{st}.json", {"parent": "minecraft:block/cube_all",
               "textures": {"all": f"{MOD}:block/status_lamp_{st}"}})
write_json(ASSETS / "blockstates/status_lamp.json", {"variants": {f"status={st}": {"model": f"{MOD}:block/status_lamp_{st}"} for st in range(4)}})
write_json(ASSETS / "models/item/status_lamp.json", {"parent": f"{MOD}:block/status_lamp_1"})

# ---- frame_processing recipes -------------------------------------------------------------------------------------


def it(item, n=1):
    return [{"item": item}] * n


def tg(tag, n=1):
    return [{"tag": tag}] * n


def fl(fluid, amount):
    return {"type": "neoforge:single", "fluid": fluid, "amount": amount}


def out(item, n=1):
    return {"id": item, "count": n}


def fo(fluid, amount):
    return {"id": fluid, "amount": amount}


M = MOD + ":"
COKE = M + "coke"
SALT = M + "salt"
SODA = M + "soda_ash"
COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]
# (machine, name, items, fluid_in, results, heat, time, min_weight, special)
RECIPES = [
    ("coke_battery", "coal_to_coke", it("minecraft:coal", 4), None, [out(COKE, 4), fo(M + "tar", 100)], "heated", 400, 2, 0),
    ("coke_battery", "charcoal_to_coke", it("minecraft:charcoal", 4), None, [out(COKE, 3), fo(M + "fuel_gas", 150)], "heated", 400, 1, 0),
    ("coke_battery", "quenched_coke", it("minecraft:coal", 8), None, [out(COKE, 10), fo(M + "tar", 200)], "superheated", 600, 4, 1),
    ("cracking_tower", "fuel_oil_cracking", [], fl(M + "fuel_oil", 1000), [fo(M + "diesel", 500), fo(M + "naphtha", 300)], "heated", 300, 2, 0),
    ("cracking_tower", "bitumen_cracking", [], fl(M + "bitumen", 1000), [fo(M + "fuel_oil", 600), fo(M + "tar", 200)], "superheated", 400, 3, 1),
    ("cracking_tower", "diesel_cracking", [], fl(M + "diesel", 1000), [fo(M + "kerosene", 400), fo(M + "gasoline", 400)], "superheated", 400, 4, 1),
    ("reverb_smelter", "sand_to_glass", it("minecraft:sand", 4), None, [fo(M + "molten_glass", 1000)], "heated", 300, 2, 0),
    ("reverb_smelter", "cobblestone_to_lava", it("minecraft:cobblestone", 8), None, [fo("minecraft:lava", 500)], "superheated", 400, 3, 0),
    ("reverb_smelter", "netherrack_to_magma", it("minecraft:netherrack", 4), None, [fo(M + "magma_slurry", 500)], "superheated", 400, 2, 1),
    ("float_glass_line", "flat_glass", [], fl(M + "molten_glass", 1000), [out("minecraft:glass", 4)], "heated", 200, 1, 0),
    ("float_glass_line", "tinted_glass", it("minecraft:amethyst_shard"), fl(M + "molten_glass", 1000), [out("minecraft:tinted_glass", 2)], "heated", 300, 2, 1),
    ("float_glass_line", "black_glass", it("minecraft:ink_sac", 2), fl(M + "molten_glass", 1000), [out("minecraft:black_stained_glass", 4)], "heated", 300, 2, 1),
    ("tunnel_kiln", "fired_bricks", it("minecraft:clay_ball", 4), None, [out("minecraft:brick", 4)], "heated", 300, 1, 0),
    ("tunnel_kiln", "terracotta", it("minecraft:clay", 4), None, [out("minecraft:terracotta", 4)], "heated", 400, 2, 0),
    ("tunnel_kiln", "glazed_terracotta", it("minecraft:terracotta", 4) + it("minecraft:white_dye"), None, [out("minecraft:white_glazed_terracotta", 4)], "heated", 500, 3, 1),
    ("evaporation_hall", "brine_pan", [], fl("minecraft:water", 4000), [out(SALT, 3), fo(M + "distilled_water", 1000)], "none", 600, 2, 0),
    ("evaporation_hall", "solar_salt", [], fl("minecraft:water", 8000), [out(SALT, 8), fo(M + "distilled_water", 2000)], "none", 800, 4, 1),
    ("evaporation_hall", "dried_kelp", it("minecraft:kelp", 8), None, [out("minecraft:dried_kelp", 8)], "none", 400, 1, 1),
    ("recovery_boiler", "tar_recovery", [], fl(M + "tar", 1000), [fo(M + "distilled_water", 500), fo(M + "fuel_gas", 300)], "heated", 300, 2, 0),
    ("recovery_boiler", "fuel_oil_recovery", [], fl(M + "fuel_oil", 1000), [fo(M + "distilled_water", 800), fo(M + "fuel_gas", 400)], "superheated", 300, 3, 1),
    ("scrubber_tower", "fuel_gas_scrub", [], fl(M + "fuel_gas", 2000), [fo(M + "lpg", 500), fo(M + "distilled_water", 200)], "none", 200, 1, 0),
    ("scrubber_tower", "petroleum_gas_scrub", [], fl(M + "petroleum_gas", 1000), [fo(M + "lpg", 600), fo(M + "naphtha", 200)], "none", 300, 2, 1),
    ("rotary_calciner", "gravel_to_flint", it("minecraft:gravel", 8), None, [out("minecraft:flint", 8)], "heated", 300, 1, 0),
    ("rotary_calciner", "red_sand_roast", it("minecraft:red_sand", 4), None, [out("minecraft:terracotta", 4)], "superheated", 400, 2, 1),
    ("pickling_line", "descale_exposed_copper", it("minecraft:exposed_copper"), fl(M + "acetic_acid", 100), [out("minecraft:copper_block")], "none", 200, 1, 0),
    ("pickling_line", "descale_weathered_copper", it("minecraft:weathered_copper"), fl(M + "acetic_acid", 150), [out("minecraft:copper_block")], "none", 250, 2, 0),
    ("pickling_line", "descale_oxidized_copper", it("minecraft:oxidized_copper"), fl(M + "acetic_acid", 200), [out("minecraft:copper_block")], "none", 300, 2, 1),
    ("sintering_hall", "red_sandstone", it("minecraft:red_sand", 8) + it(COKE), None, [out("minecraft:red_sandstone", 8)], "heated", 400, 2, 0),
    ("sintering_hall", "smooth_sandstone", it("minecraft:sand", 8) + it(COKE), None, [out("minecraft:smooth_sandstone", 8)], "heated", 400, 2, 1),
    ("sintering_hall", "sintered_stone", it("minecraft:cobblestone", 8) + it(COKE), None, [out("minecraft:stone", 8)], "superheated", 500, 3, 1),
    ("fermentation_hall", "sugar_cane_ethanol", it("minecraft:sugar_cane", 8), None, [fo(M + "ethanol", 500), out("minecraft:sugar", 2)], "none", 600, 2, 0),
    ("fermentation_hall", "wheat_ethanol", it("minecraft:wheat", 8), None, [fo(M + "ethanol", 400)], "none", 600, 2, 0),
    # Recovery Boiler: burns the Paper Mill's black liquor back into lye
    ("recovery_boiler", "black_liquor_recovery", [], fl(M + "black_liquor", 1000), [fo(M + "lye", 700), fo(M + "fuel_gas", 300)], "heated", 400, 2, 1),
    # Spray Dryer Tower: liquids in, powders and pellets out
    ("spray_dryer_tower", "fertilizer_pellets", [], fl(M + "liquid_fertilizer", 1000), [out(M + "basic_fertilizer", 1)], "heated", 300, 2, 0),
    ("spray_dryer_tower", "honey_sugar", [], fl("create:honey", 1000), [out("minecraft:sugar", 6)], "heated", 300, 1, 0),
    ("spray_dryer_tower", "glycerin_soap", it(M + "wood_ash", 2), fl(M + "glycerin", 500), [out(M + "soap", 4)], "heated", 400, 3, 1),
    ("spray_dryer_tower", "black_liquor_ash", [], fl(M + "black_liquor", 1000), [out(M + "wood_ash", 6)], "superheated", 500, 4, 1),
    # Paper Mill Line: fibre to pulp to paper
    ("paper_mill_line", "pulp_from_logs", tg("minecraft:logs_that_burn", 4), fl(M + "lye", 500), [fo(M + "cellulose_pulp", 1000), fo(M + "black_liquor", 600)], "heated", 400, 2, 0),
    ("paper_mill_line", "pulp_from_cane", it("minecraft:sugar_cane", 8), fl("minecraft:water", 1000), [fo(M + "cellulose_pulp", 500), fo(M + "black_liquor", 200)], "heated", 300, 1, 0),
    ("paper_mill_line", "pulp_from_bamboo", it("minecraft:bamboo", 8), fl(M + "lye", 250), [fo(M + "cellulose_pulp", 750), fo(M + "black_liquor", 300)], "heated", 300, 1, 0),
    ("paper_mill_line", "pressed_paper", [], fl(M + "cellulose_pulp", 1000), [out("minecraft:paper", 8)], "heated", 300, 2, 1),
    # Hydroponics Hall: soil-free crops on fertilizer water
    ("hydroponics_hall", "wheat", it("minecraft:wheat_seeds", 4), fl(M + "liquid_fertilizer", 250), [out("minecraft:wheat", 8), out("minecraft:wheat_seeds", 2)], "none", 400, 1, 0),
    ("hydroponics_hall", "carrots", it("minecraft:carrot", 4), fl(M + "liquid_fertilizer", 250), [out("minecraft:carrot", 12)], "none", 400, 2, 0),
    ("hydroponics_hall", "potatoes", it("minecraft:potato", 4), fl(M + "liquid_fertilizer", 250), [out("minecraft:potato", 12)], "none", 400, 2, 0),
    ("hydroponics_hall", "beetroot", it("minecraft:beetroot_seeds", 4), fl(M + "liquid_fertilizer", 250), [out("minecraft:beetroot", 8), out("minecraft:beetroot_seeds", 2)], "none", 400, 2, 0),
    ("hydroponics_hall", "hormone_berries", it("minecraft:sweet_berries", 4), fl(M + "growth_hormone", 200), [out("minecraft:sweet_berries", 16)], "none", 300, 3, 1),
    ("hydroponics_hall", "hormone_bamboo", it("minecraft:bamboo", 4), fl(M + "growth_hormone", 200), [out("minecraft:bamboo", 20)], "none", 300, 3, 1),
    ("fermentation_hall", "berry_ethanol", it("minecraft:sweet_berries", 8), None, [fo(M + "ethanol", 300), out("minecraft:sugar", 2)], "none", 500, 1, 0),
    ("fermentation_hall", "vinegar_run", [], fl(M + "ethanol", 1000), [fo(M + "acetic_acid", 800)], "none", 500, 2, 1),
    # Fluid Expansion III, Earth Fluids: the Water Treatment Tower (fluids from tools/fluids3/fe3_fluids.py)
    ("water_treatment_tower", "softening", it(SALT), fl(M + "hard_water", 2000), [fo(M + "soft_water", 1800), fo(M + "scale_slurry", 200)], "none", 300, 1, 0),
    ("water_treatment_tower", "scale_to_calcite", [], fl(M + "scale_slurry", 1000), [out("minecraft:calcite", 2)], "none", 300, 1, 0),
    ("water_treatment_tower", "feedwater_polish", [], fl(M + "soft_water", 1000), [fo(M + "boiler_feedwater", 900)], "heated", 300, 2, 1),
    ("water_treatment_tower", "artesian_to_potable", [], fl(M + "artesian_water", 1000), [fo(M + "potable_water", 950)], "none", 200, 1, 0),
    ("water_treatment_tower", "rain_to_potable", it("minecraft:charcoal"), fl(M + "rain_water", 1000), [fo(M + "potable_water", 900)], "none", 200, 1, 0),
    ("water_treatment_tower", "atmospheric_to_potable", it("minecraft:charcoal"), fl(M + "atmospheric_water", 1000), [fo(M + "potable_water", 950)], "none", 200, 1, 0),
    ("water_treatment_tower", "chill_water", it("minecraft:ice", 2), fl(M + "soft_water", 1000), [fo(M + "chilled_water", 1000)], "none", 200, 1, 1),
    ("water_treatment_tower", "condensate_polish", [], fl(M + "condensate", 1000), [fo(M + "distilled_water", 950)], "none", 300, 1, 0),
    ("water_treatment_tower", "steam_condensing", [], fl(M + "geothermal_steam", 2000), [fo(M + "condensate", 1000)], "none", 200, 1, 0),
    ("water_treatment_tower", "mineralize_hot_spring", it(SALT), fl(M + "warm_water", 1000), [fo(M + "hot_spring_water", 1000)], "heated", 300, 1, 0),
    ("water_treatment_tower", "fumarole_scrub", [], fl(M + "fumarole_gas", 1000), [fo(M + "hydrogen_sulfide", 300), fo(M + "carbon_dioxide", 400)], "none", 300, 2, 1),
    ("water_treatment_tower", "brine_flash", [], fl(M + "geothermal_brine", 1000), [fo(M + "spent_brine", 700), fo(M + "silica_sol", 150)], "none", 300, 2, 1),
    ("water_treatment_tower", "silica_to_glass", [], fl(M + "silica_sol", 1000), [out("minecraft:glass", 2)], "heated", 300, 2, 0),
    ("water_treatment_tower", "deep_brine_salt", [], fl(M + "deep_brine", 2000), [out(SALT, 3), fo(M + "mineral_concentrate", 300)], "none", 400, 2, 0),
    ("water_treatment_tower", "spent_brine_salt", [], fl(M + "spent_brine", 2000), [out(SALT, 2), fo(M + "distilled_water", 500)], "heated", 400, 2, 0),
    ("water_treatment_tower", "concentrate_dry", [], fl(M + "mineral_concentrate", 1000), [out(SALT, 2), out("minecraft:sand", 2)], "none", 300, 1, 0),
    ("water_treatment_tower", "sulfur_water_strip", [], fl(M + "sulfur_water", 4000), [out(M + "sulfur", 1), fo(M + "soft_water", 2000)], "none", 400, 2, 1),
    ("water_treatment_tower", "carbonic_degas", [], fl(M + "carbonic_water", 1000), [fo(M + "soft_water", 800), fo(M + "carbon_dioxide", 300)], "none", 200, 1, 0),
    # Fluid Expansion III chat 2 (Exotic Chemistry): fluorite from fumaroles, the Gasifier and the Fischer-Tropsch Reactor.
    ("scrubber_tower", "fumarole_fluoride_scrub", it("minecraft:calcite"), fl(M + "fumarole_gas", 2000), [out(M + "fluorite"), fo(M + "hydrofluoric_acid", 150), fo(M + "carbon_dioxide", 500)], "none", 300, 2, 1),
    ("gasifier", "coal_gasification", it("minecraft:coal", 4), fl("minecraft:water", 1000), [fo(M + "syngas", 2000), out(M + "slag")], "heated", 300, 1, 0),
    ("gasifier", "coke_gasification", it(COKE, 4), fl("minecraft:water", 1000), [fo(M + "syngas", 2400)], "heated", 300, 1, 0),
    ("gasifier", "charcoal_gasification", it("minecraft:charcoal", 4), fl("minecraft:water", 1000), [fo(M + "syngas", 1600), out(M + "wood_ash")], "heated", 300, 1, 0),
    ("gasifier", "wood_gasification", tg("minecraft:logs", 8), fl("minecraft:water", 500), [fo(M + "syngas", 1200), fo(M + "tar", 100)], "heated", 400, 2, 0),
    ("gasifier", "tar_gasification", [], fl(M + "tar", 1000), [fo(M + "syngas", 2000)], "heated", 300, 2, 0),
    ("gasifier", "oxygen_blown_coal", it("minecraft:coal", 4), fl(M + "oxygen", 1000), [fo(M + "syngas", 4000), out(M + "slag")], "superheated", 300, 2, 1),
    ("gasifier", "bitumen_gasification", [], fl(M + "bitumen", 1000), [fo(M + "syngas", 2500), fo(M + "hydrogen_sulfide", 100)], "superheated", 400, 3, 1),
    ("fischer_tropsch_reactor", "syngas_synthesis", [], fl(M + "syngas", 2000), [fo(M + "synthetic_crude", 500), fo(M + "distilled_water", 300)], "heated", 400, 1, 0),
    ("fischer_tropsch_reactor", "producer_gas_synthesis", [], fl(M + "producer_gas", 4000), [fo(M + "synthetic_crude", 400), fo(M + "distilled_water", 200)], "heated", 400, 2, 1),
    ("fischer_tropsch_reactor", "wood_gas_synthesis", [], fl(M + "wood_gas", 3000), [fo(M + "synthetic_crude", 400), fo(M + "distilled_water", 300)], "heated", 400, 2, 1),
    # More Multiblocks chat 6: bulk chemistry. Fluids only flow in the one direction (no recipe turns an acid back into its feed).
    # Solvay Soda Tower: salt and ammonia (a frame recipe has one fluid input, so no brine/CO2 pair), 80-85% of the ammonia comes back
    ("solvay_soda_tower", "soda_ash_brine", it(SALT, 2), fl(M + "ammonia", 500), [out(SODA, 4), fo(M + "ammonia", 400)], "heated", 300, 1, 0),
    ("solvay_soda_tower", "soda_ash_bulk", it(SALT, 8), fl(M + "ammonia", 2000), [out(SODA, 16), fo(M + "ammonia", 1700)], "heated", 400, 3, 1),
    # Contact Sulfuric Line
    ("contact_sulfuric_line", "burn_sulfur", it(M + "sulfur", 2), fl(M + "oxygen", 1000), [fo(M + "sulfur_dioxide", 2000)], "heated", 200, 1, 0),
    ("contact_sulfuric_line", "contact_acid", [], fl(M + "sulfur_dioxide", 2000), [fo(M + "sulfuric_acid", 1000)], "heated", 200, 2, 0),
    ("contact_sulfuric_line", "double_contact_acid", [], fl(M + "sulfur_dioxide", 4000), [fo(M + "sulfuric_acid", 2200)], "superheated", 300, 3, 1),
    # Ostwald Nitric Tower
    ("ostwald_nitric_tower", "ostwald_nitric", [], fl(M + "ammonia", 1000), [fo(M + "nitric_acid", 900)], "superheated", 200, 2, 0),
    ("ostwald_nitric_tower", "ostwald_nitric_bulk", [], fl(M + "ammonia", 4000), [fo(M + "nitric_acid", 4200)], "superheated", 300, 4, 1),
    # Coal Washery: washes fuel on running water, same fuel back plus a little ash/sulfur
    ("coal_washery", "wash_coal", it("minecraft:coal", 8), fl("minecraft:water", 1000), [out("minecraft:coal", 8), out(M + "sulfur")], "none", 300, 1, 0),
    ("coal_washery", "wash_coke", it(COKE, 8), fl("minecraft:water", 1000), [out(COKE, 8), out(M + "wood_ash")], "none", 300, 1, 0),
    ("coal_washery", "wash_charcoal", it("minecraft:charcoal", 8), fl("minecraft:water", 1000), [out("minecraft:charcoal", 8), out(M + "wood_ash")], "none", 300, 1, 0),
    ("coal_washery", "jig_coal", it("minecraft:coal", 8), fl("minecraft:water", 2000), [out("minecraft:coal", 8), out(M + "sulfur", 3), out(M + "wood_ash", 2)], "none", 400, 3, 1),
    # Soap Works
    ("soap_works", "boil_soap", it(M + "tallow", 4) + it("minecraft:kelp", 2), fl(M + "lye", 500), [out(M + "soap", 6)], "heated", 300, 1, 0),
    ("soap_works", "salted_soap", it(M + "tallow", 6) + it(SALT, 2), fl(M + "lye", 1000), [out(M + "soap", 10), fo(M + "glycerin", 300)], "heated", 400, 3, 1),
    # Chlor-Alkali Hall: 10% worse than the powered Electrolyzer (no stress needed, so it must lose something)
    ("chlor_alkali_hall", "membrane_cell", [], fl(M + "purified_brine", 4000), [fo(M + "chlorine", 1800), fo(M + "crude_hydrogen", 1800)], "heated", 400, 2, 0),
    ("chlor_alkali_hall", "lye_cell", [], fl(M + "purified_brine", 4000), [fo(M + "lye", 1000), fo(M + "chlorine", 800)], "heated", 400, 2, 1),
    ("chlor_alkali_hall", "hcl_burner", [], fl(M + "chlorine", 1000), [fo(M + "hydrochloric_acid", 600)], "heated", 200, 3, 1),
    # Fluid Expansion IV chat 2 (Biorefinery). Oil Expeller: 10% less oil than the Seed Oil Press per seed, but it also makes Press Cake.
    ("oil_expeller", "seed_mix", tg("c:seeds", 8), None, [fo(M + "plant_oil", 360), out(M + "press_cake", 2)], "none", 200, 1, 0),
    ("oil_expeller", "kelp_press", it("minecraft:kelp", 8), None, [fo(M + "plant_oil", 180), out(M + "press_cake", 2)], "none", 240, 1, 0),
    ("oil_expeller", "sunflower_press", it("minecraft:sunflower", 4), None, [fo(M + "plant_oil", 900), out(M + "press_cake", 3), out("minecraft:green_dye", 2)], "none", 300, 2, 0),
    ("oil_expeller", "hot_expelled_seeds", tg("c:seeds", 8), None, [fo(M + "plant_oil", 440), out(M + "press_cake", 2)], "heated", 300, 3, 1),
    # Transesterifier: crude streams that Distillation then splits (1300 mB of mix gives 950 Biodiesel + 175 Glycerin in the end)
    ("transesterifier", "oil_transesterification", [], fl(M + "oil_methoxide_mix", 1300), [fo(M + "crude_biodiesel", 1000), fo(M + "crude_glycerin", 250)], "heated", 300, 1, 0),
    ("transesterifier", "tallow_transesterification", it(M + "tallow", 6), fl(M + "methoxide_solution", 300), [fo(M + "crude_biodiesel", 600), fo(M + "crude_glycerin", 150)], "heated", 300, 2, 1),
    # Fermentation Hall: lactic acid and stillage
    ("fermentation_hall", "lactic_fermentation", [], fl(M + "glucose_solution", 1000), [fo(M + "lactic_acid", 600), fo(M + "stillage", 250)], "none", 500, 2, 0),
    ("fermentation_hall", "syrup_lactic_fermentation", [], fl(M + "sugar_syrup", 1000), [fo(M + "lactic_acid", 400), fo(M + "stillage", 200)], "none", 500, 1, 0),
    ("fermentation_hall", "molasses_stillage", [], fl(M + "molasses", 1000), [fo(M + "ethanol", 350), fo(M + "stillage", 400)], "none", 600, 2, 1),
    # Soap Works: soap from plant oil (soda ash instead of lye)
    ("soap_works", "plant_oil_soap", it(SODA, 4), fl(M + "plant_oil", 1000), [out(M + "soap", 10), fo(M + "glycerin", 150)], "heated", 400, 2, 0),
    # Bioplastic Polymerizer: pellets that Stamping presses into Bioplastic Sheet
    ("bioplastic_polymerizer", "lactic_polycondensation", [], fl(M + "lactic_acid", 1000), [out(M + "pla_pellets", 8)], "heated", 300, 1, 0),
    ("bioplastic_polymerizer", "starch_polycondensation", [], fl(M + "starch_slurry", 1000), [out(M + "pla_pellets", 4)], "heated", 300, 2, 1),
    # Fluid Expansion IV chat 3 (Electronics chemistry): silicon -> wafer -> doped wafer. Chips only come from the Semiconductor Fab.
    # Borax pan: the boron for Diborane (a frame recipe has one fluid input)
    ("evaporation_hall", "borax_pan", [], fl(M + "deep_brine", 4000), [out(M + "borax", 2), fo(M + "distilled_water", 800)], "none", 700, 2, 1),
    # Siemens Reactor: sand to silicon, silicon to Trichlorosilane, Trichlorosilane to polysilicon rods (and Hydrochloric Acid back)
    ("siemens_reactor", "sand_reduction", tg("minecraft:sand", 5) + it(COKE, 4), None, [out(M + "silicon_lump", 3), fo(M + "carbon_monoxide", 300)], "superheated", 400, 2, 0),
    ("siemens_reactor", "silica_sol_reduction", it(COKE, 2), fl(M + "silica_sol", 1000), [out(M + "silicon_lump", 2), fo(M + "carbon_monoxide", 200)], "superheated", 300, 2, 0),
    ("siemens_reactor", "trichlorosilane_synthesis", it(M + "silicon_lump", 4), fl(M + "hydrochloric_acid", 1000), [fo(M + "trichlorosilane", 1000)], "heated", 300, 1, 0),
    ("siemens_reactor", "siemens_deposition", [], fl(M + "trichlorosilane", 1000), [out(M + "polysilicon_rod", 2), fo(M + "hydrochloric_acid", 600)], "superheated", 500, 2, 0),
    ("siemens_reactor", "fluidized_bed_deposition", [], fl(M + "trichlorosilane", 1000), [out(M + "polysilicon_rod", 3), fo(M + "hydrochloric_acid", 500)], "superheated", 400, 3, 1),
    # Photoresist Coater: 8 wafers per batch
    ("photoresist_coater", "spin_coat", it(M + "silicon_wafer", 8), fl(M + "photoresist", 400), [out(M + "coated_wafer", 8)], "heated", 200, 1, 0),
    ("photoresist_coater", "thin_film_coat", it(M + "silicon_wafer", 8), fl(M + "photoresist", 300), [out(M + "coated_wafer", 8)], "heated", 160, 2, 1),
    # Lithography Cell: the rarer the excimer gas, the faster
    ("lithography_cell", "neon_excimer_exposure", it(M + "coated_wafer", 8), fl(M + "neon", 200), [out(M + "exposed_wafer", 8)], "none", 300, 1, 0),
    ("lithography_cell", "krypton_excimer_exposure", it(M + "coated_wafer", 8), fl(M + "krypton", 100), [out(M + "exposed_wafer", 8)], "none", 200, 2, 0),
    ("lithography_cell", "xenon_excimer_exposure", it(M + "coated_wafer", 8), fl(M + "xenon", 100), [out(M + "exposed_wafer", 8)], "none", 120, 3, 1),
    # Wet Etch Bench: develop, then etch (the buffered oxide etch is a superacid mix: PTFE only)
    ("wet_etch_bench", "develop_pattern", it(M + "exposed_wafer", 8), fl(M + "developer_solution", 400), [out(M + "patterned_wafer", 8)], "none", 200, 1, 0),
    ("wet_etch_bench", "oxide_etch", it(M + "patterned_wafer", 8), fl(M + "buffered_oxide_etch", 400), [out(M + "etched_wafer", 8)], "none", 300, 2, 0),
    ("wet_etch_bench", "hf_dip_etch", it(M + "patterned_wafer", 8), fl(M + "hydrofluoric_acid", 600), [out(M + "etched_wafer", 8)], "none", 240, 3, 1),
    # Doping Chamber: n-type, p-type and an epitaxial layer
    ("doping_chamber", "n_type_diffusion", it(M + "etched_wafer", 8), fl(M + "phosphine", 200), [out(M + "n_doped_wafer", 8)], "heated", 300, 1, 0),
    ("doping_chamber", "p_type_diffusion", it(M + "etched_wafer", 8), fl(M + "diborane", 200), [out(M + "p_doped_wafer", 8)], "heated", 300, 1, 0),
    ("doping_chamber", "silane_epitaxy", it(M + "silicon_wafer", 8), fl(M + "silane", 400), [out(M + "epitaxial_wafer", 8)], "heated", 400, 2, 1),
    # Fluid Expansion IV chat 4 (Glass, ceramics and fibre). Float Glass Line: the optical blank of the lens line
    ("float_glass_line", "float_pane", [], fl(M + "molten_glass", 1000), [out(M + "float_pane", 3)], "heated", 300, 2, 0),
    ("float_glass_line", "annealed_float_pane", [], fl(M + "molten_glass", 1000), [out(M + "float_pane", 4)], "heated", 400, 3, 1),
    # Glaze Sprayer and Tunnel Kiln: bisque tile -> glazed bisque -> ceramic tile (8 per batch)
    ("glaze_sprayer", "spray_glaze", it(M + "bisque_tile", 8), fl(M + "glaze_slip", 400), [out(M + "glazed_bisque", 8)], "none", 200, 1, 0),
    ("glaze_sprayer", "dry_rack_glaze", it(M + "bisque_tile", 8), fl(M + "glaze_slip", 300), [out(M + "glazed_bisque", 8)], "none", 160, 2, 1),
    ("tunnel_kiln", "ceramic_firing", it(M + "glazed_bisque", 8), None, [out(M + "ceramic_tile", 8)], "heated", 400, 2, 0),
    ("tunnel_kiln", "flash_firing", it(M + "glazed_bisque", 8), None, [out(M + "ceramic_tile", 8)], "superheated", 240, 3, 1),
    # Fibre Spinneret: one melt, one filament (8 per bucket, 12 with a Draw Roller)
    ("fibre_spinneret", "nylon_spinning", [], fl(M + "nylon_melt", 1000), [out(M + "nylon_filament", 8)], "heated", 300, 1, 0),
    ("fibre_spinneret", "polyester_spinning", [], fl(M + "polyester_melt", 1000), [out(M + "polyester_filament", 8)], "heated", 300, 1, 0),
    ("fibre_spinneret", "glass_fibre_drawing", [], fl(M + "molten_glass", 1000), [out(M + "glass_filament", 8)], "heated", 300, 2, 0),
    ("fibre_spinneret", "drawn_nylon", [], fl(M + "nylon_melt", 1000), [out(M + "nylon_filament", 12)], "heated", 400, 3, 1),
    ("fibre_spinneret", "drawn_polyester", [], fl(M + "polyester_melt", 1000), [out(M + "polyester_filament", 12)], "heated", 400, 3, 1),
    ("fibre_spinneret", "drawn_glass_fibre", [], fl(M + "molten_glass", 1000), [out(M + "glass_filament", 12)], "superheated", 400, 3, 1),
    # Composite Press: Fiberglass Sheets and cloth in Epoxy Resin
    ("composite_press", "composite_layup", it(M + "fiberglass_sheet", 4) + it(M + "polyester_cloth", 4), fl(M + "epoxy_resin", 500), [out(M + "composite_panel", 4)], "heated", 400, 2, 0),
    ("composite_press", "filament_composite", it(M + "fiberglass_sheet", 2) + it(M + "glass_filament", 6), fl(M + "epoxy_resin", 300), [out(M + "composite_panel", 3)], "heated", 300, 1, 0),
    ("composite_press", "autoclaved_composite", it(M + "fiberglass_sheet", 4) + it(M + "polyester_cloth", 4), fl(M + "epoxy_resin", 400), [out(M + "composite_panel", 6)], "superheated", 500, 3, 1),
] + [
    # Dye Vat: Mordant fixes a plain dye on 8 white wool; paint dyes 8 carpets
    ("dye_vat", "mordant_wool_" + c, it("minecraft:white_wool", 8) + it("minecraft:%s_dye" % c), fl(M + "mordant", 200), [out("minecraft:%s_wool" % c, 8)], "heated", 200, 1, 0)
    for c in COLOURS if c != "white"
] + [
    ("dye_vat", "paint_carpet_" + c, it("minecraft:white_carpet", 8), fl(M + "%s_paint" % c, 300), [out("minecraft:%s_carpet" % c, 8)], "none", 200, 2, 1)
    for c in COLOURS if c != "white"
]

for machine, name, items, fluid, results, heat, time, weight, special in RECIPES:
    assert any(m["id"] == machine for m in MACHINES), machine
    ings = list(items) + ([fluid] if fluid else [])
    recipe = {"type": f"{MOD}:frame_processing", "machine": machine, "processing_time": time}
    if heat != "none":
        recipe["heat_requirement"] = heat
    if weight > 1:
        recipe["min_weight"] = weight
    if special:
        recipe["special"] = special
    recipe["ingredients"] = ings
    recipe["results"] = results
    write_json(DATA / f"recipe/frame_processing/{machine}/{name}.json", recipe)
# (written under a subfolder: Create's recipe type lookup only needs the type field)

# ---- advancements -------------------------------------------------------------------------------------------------
lang = json.loads(LANG_PATH.read_text())
for block_id, name, tip in ids:
    lang[f"block.{MOD}.{block_id}"] = name
    lang[f"block.{MOD}.{block_id}.tooltip.summary"] = tip

for m in MACHINES:
    cid = f"{m['id']}_controller"
    key = f"advancements.{MOD}.industry.frame_{m['id']}"
    lang[key + ".title"] = m["name"]
    lang[key + ".description"] = f"Place a {m['name']} Controller and grow it with segments. {m['info']}"
    write_json(DATA / f"advancement/industry/frame_{m['id']}.json", {
        "display": {"icon": {"id": f"{MOD}:{cid}"}, "title": {"translate": key + ".title"},
                    "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "parent": f"{MOD}:industry/root",
        "criteria": {"placed": {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:block_state_property", "block": f"{MOD}:{cid}"}]}}},
        "requirements": [["placed"]]})

for tier, prefix, cname, _b, weight, cap, special, runs in TIERS[1:]:
    key = f"advancements.{MOD}.industry.frame_tier_{tier}"
    metal = TIER_METAL[tier]
    lang[key + ".title"] = f"{cname}Framework"
    lang[key + ".description"] = f"Place a {metal}-tier segment on a framework machine: weight {weight} per body segment, up to {cap} per structure, up to {runs} runs per cycle."
    write_json(DATA / f"advancement/industry/frame_tier_{tier}.json", {
        "display": {"icon": {"id": f"{MOD}:{prefix}{MACHINES[0]['id']}_body"}, "title": {"translate": key + ".title"},
                    "description": {"translate": key + ".description"}, "frame": "goal", "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "parent": f"{MOD}:industry/root",
        "criteria": {m["id"]: {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:block_state_property", "block": f"{MOD}:{prefix}{m['id']}_body"}]}} for m in MACHINES},
        "requirements": [[m["id"] for m in MACHINES]]})

# ---- lang: goggles, display source, JEI, recipe type --------------------------------------------------------------
lang.update({
    f"{MOD}.frame.state": "Status: %s",
    f"{MOD}.frame.state.idle": "Idle", f"{MOD}.frame.state.running": "Running",
    f"{MOD}.frame.state.stalled": "Output full", f"{MOD}.frame.state.needs_heat": "Needs more heat",
    f"{MOD}.frame.state.needs_structure": "Needs a bigger structure", f"{MOD}.frame.state.paused": "Paused by console",
    f"{MOD}.frame.structure": "Segments: %s body, %s special, weight %s (%s runs per cycle)",
    f"{MOD}.frame.heat": "Heat: %s",
    f"{MOD}.frame.throttle": "Control Console: signal %s",
    f"{MOD}.frame.relief": "Relief Hatch fitted",
    f"{MOD}.frame.needs": "Recipe needs weight %1$s and %2$s special (have %3$s and %4$s)",
    f"{MOD}.frame.stalled": "Output full: empty the tanks or the item buffer",
    f"{MOD}.recipe.frame_processing": "Framework Processing",
    f"{MOD}.frame.jei.machine": "Machine: %s",
    f"{MOD}.frame.jei.weight": "Needs weight %s",
    f"{MOD}.frame.jei.special": "Needs %s special segment(s)",
    f"{MOD}.frame.jei.runs": "Each cycle runs up to 'weight' times (max 64; 96 with a Titanium segment, 128 Cast Iron, 192 Carbon Steel, 256 Cryosteel)",
    f"{MOD}.display_source.frame_controller.running": "Running %s%%",
    f"{MOD}.display_source.frame_controller.stalled": "Stalled: output full",
    f"{MOD}.display_source.frame_controller.needs_heat": "Needs more heat",
    f"{MOD}.display_source.frame_controller.needs_structure": "Needs a bigger structure",
    f"{MOD}.display_source.frame_controller.paused": "Paused",
    f"{MOD}.display_source.frame_controller.idle": "Idle",
    f"{MOD}.display_source.frame_controller.structure": "Body %s, special %s, weight %s",
    f"{MOD}.display_source.frame_controller.input": "In:",
    f"{MOD}.display_source.frame_controller.output": "Out:",
    f"{MOD}.display_source.frame_controller.empty": "empty",
    "createevenmorerecipes.display_source.frame_controller": "Framework Controller",
})
for m in MACHINES:
    lang[f"{MOD}.info.frame.{m['id']}"] = (
        f"{m['info']} {SHAPE_TEXT[m['shape']]} {m['body']} segments add throughput (weight 1, Compressed 4, Cast Iron 8, Titanium 6, Carbon Steel 12, Cryosteel 16; at most 16 Steel / 32 Compressed / 24 Cast Iron / 24 Titanium / 20 Carbon Steel / 16 Cryosteel per structure). "
        f"{m['special']} segments unlock the key recipes. Heat comes from a burner below the controller, a Smokestack column above adds draft, "
        f"and a Control Console beside it takes a redstone signal to slow or pause the machine.")
lang[f"{MOD}.info.frame.casing"] = "Insulated Casing and Glass Roof join a framework structure like segments but add no weight and count for nothing: they only let you wrap a machine in a roof or walls without breaking the scan. At most 64 are walked per structure."
lang[f"fluid_type.{MOD}.black_liquor"] = "Black Liquor"
lang[f"{MOD}.info.industry.black_liquor"] = ("Black Liquor is the spent cooking liquor of the Paper Mill Line (200 to 600 mB per pulp run). "
    "A Recovery Boiler burns 1000 mB back into 700 mB of Lye and 300 mB of Fuel Gas; a Spray Dryer Tower dries it to Wood Ash.")
lang[f"{MOD}.info.frame.status_lamp"] = "Place it against a framework or Grand Multiblock controller (any side). It checks every half second: dark when idle or unformed, green when running, red when stalled or short of heat, structure, kinetic power or sun, blue when a Control Console pauses the machine. It glows, so it also works as a light."
lang[f"{MOD}.info.frame.relief_hatch"] = "Fits into any framework structure. A machine stalled on full output for 10 seconds vents its output fluids, so the unit never jams for good. Items are never vented."
lang[f"{MOD}.info.frame.control_console"] = "Place it against a controller. A redstone signal of 1 to 14 slows the machine (14 = one fifteenth speed); 15 pauses it. The controller also gives a comparator signal: progress, or 15 while stalled."
LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")

# ---- tags ---------------------------------------------------------------------------------------------------------
all_ids = [i for i, _, _ in ids]
for path in (DATA / "tags/item/industry_items.json",):
    t = json.loads(path.read_text())
    for i in all_ids:
        v = f"{MOD}:{i}"
        if v not in t["values"]:
            t["values"].append(v)
    write_json(path, t)
path = MC_DATA / "tags/block/mineable/pickaxe.json"
t = json.loads(path.read_text())
for i in all_ids:
    v = f"{MOD}:{i}"
    if v not in t["values"]:
        t["values"].append(v)
t["values"] = sorted(t["values"])
write_json(path, t)
print(f"Industry III: {len(all_ids)} blocks, {len(RECIPES)} frame recipes, {len(MACHINES)} machines.")
