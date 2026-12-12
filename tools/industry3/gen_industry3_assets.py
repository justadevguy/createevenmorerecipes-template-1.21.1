#!/usr/bin/env python3
"""Industry III: textures, models, blockstates, loot, crafting + frame_processing recipes, advancements, tags and lang
for the expandable framework multiblocks (java: industry3/frame/FrameMachine.ALL). Idempotent."""
import json
import re
import colorsys
import hashlib
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD
MC_DATA = ROOT / "src/main/resources/data/minecraft"
LANG_PATH = ASSETS / "lang/en_us.json"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/industry3/frame/FrameMachine.java"

# Machines are read from the Java list so the two never drift.
MACHINES = [dict(zip(("id", "name", "shape", "body", "special", "info"), m)) for m in re.findall(
    r'new FrameMachine\("([^"]+)", "([^"]+)", FrameShape\.(\w+), "([^"]+)", "([^"]+)",\s*"([^"]+)"\)', JAVA.read_text())]
assert len(MACHINES) == 12, len(MACHINES)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def accent(machine_id):
    h = int(hashlib.md5(machine_id.encode()).hexdigest()[:4], 16) / 65535
    r, g, b = colorsys.hsv_to_rgb(h, 0.55, 0.9)
    return (int(r * 255), int(g * 255), int(b * 255))


def shade(rgb, d):
    return tuple(max(0, min(255, c + d)) for c in rgb)


def texture(path, base, acc, kind, compressed):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (*base, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(*shade(base, -35), 255))
    d.line([(1, 1), (14, 1)], fill=(*shade(base, 25), 255))
    d.line([(1, 1), (1, 14)], fill=(*shade(base, 25), 255))
    if compressed:  # Blazesteel rim
        d.rectangle([1, 1, 14, 14], outline=(0xE0, 0x7A, 0x20, 255))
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
    elif kind == "console":
        d.rectangle([2, 3, 13, 8], fill=(0x10, 0x20, 0x30, 255), outline=(*acc, 255))
        for i, x in enumerate(range(3, 13, 3)):
            d.rectangle([x, 11, x + 1, 12], fill=(255, 60 + 40 * i, 60, 255))
    img.save(path)


ids = []   # (id, name, tooltip)


def block(block_id, name, tooltip, base, acc, kind, compressed=False, controller=False):
    ids.append((block_id, name, tooltip))
    texture(ASSETS / f"textures/block/{block_id}.png", base, acc, "side" if controller else kind, compressed)
    if controller:
        texture(ASSETS / f"textures/block/{block_id}_front.png", base, acc, "front", False)
        write_json(ASSETS / f"models/block/{block_id}.json", {"parent": "minecraft:block/orientable", "textures": {
            "front": f"{MOD}:block/{block_id}_front", "side": f"{MOD}:block/{block_id}", "top": f"{MOD}:block/{block_id}"}})
        write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": {
            "facing=north": {"model": f"{MOD}:block/{block_id}"},
            "facing=east": {"model": f"{MOD}:block/{block_id}", "y": 90},
            "facing=south": {"model": f"{MOD}:block/{block_id}", "y": 180},
            "facing=west": {"model": f"{MOD}:block/{block_id}", "y": 270}}})
    else:
        write_json(ASSETS / f"models/block/{block_id}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{block_id}"}})
        write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": {"": {"model": f"{MOD}:block/{block_id}"}}})
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": f"{MOD}:block/{block_id}"})
    write_json(DATA / f"loot_table/blocks/{block_id}.json", {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def gate(form):
    return {"tag": f"{MOD}:gated/{form}/steel"}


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

for m in MACHINES:
    acc = accent(m["id"])
    mid = m["id"]
    block(f"{mid}_controller", f"{m['name']} Controller",
          f"Controller of the {m['name']}. {m['info']} {SHAPE_TEXT[m['shape']]}", (0x6A, 0x72, 0x7E), acc, "front", controller=True)
    for comp in (False, True):
        prefix = "compressed_" if comp else ""
        base = (0x36, 0x3A, 0x42) if comp else (0x80, 0x88, 0x94)
        cname = "Compressed " if comp else ""
        block(f"{prefix}{mid}_body", f"{cname}{m['body']} Segment",
              f"Adds throughput to the {m['name']}: weight {'4' if comp else '1'} (more runs per cycle and bigger tanks). "
              f"{'Blazesteel' if comp else 'Steel'} tier: at most {'32' if comp else '16'} per structure.", base, acc, "body", comp)
        block(f"{prefix}{mid}_special", f"{cname}{m['special']} Segment",
              f"Unlocks the key recipes of the {m['name']} (counts {'2' if comp else '1'} towards a recipe's special requirement).",
              base, acc, "special", comp)
    shaped(f"{mid}_controller", ["PMP", "BTB", "PIP"], {"P": gate("plates"), "M": MECH, "B": {"item": f"{MOD}:{mid}_body"},
           "T": {"item": "create:fluid_tank"}, "I": gate("ingots")})
    shaped(f"{mid}_body", ["PIP", "I I", "PIP"], {"P": gate("plates"), "I": gate("ingots")}, 2)
    shaped(f"{mid}_special", ["PMP", "PBP", "PMP"], {"P": gate("plates"), "M": MECH, "B": {"item": f"{MOD}:{mid}_body"}})
    shapeless(f"compressed_{mid}_body", [{"item": f"{MOD}:{mid}_body"}, BLAZE, gate("plates"), gate("plates")])
    shapeless(f"compressed_{mid}_special", [{"item": f"{MOD}:{mid}_special"}, BLAZE, gate("plates"), gate("plates")])

block("relief_hatch", "Relief Hatch", "Joins any framework structure. When the machine stalls on full output for 10 seconds it vents its output fluids, so it never jams for good.",
      (0x8A, 0x78, 0x66), (0xFF, 0xA0, 0x30), "relief")
shaped("relief_hatch", ["PPP", "BVB", "PPP"], {"P": gate("plates"), "B": {"item": "minecraft:iron_bars"}, "V": {"item": "create:fluid_valve"}})
block("control_console", "Control Console", "Place it against a controller: redstone signal 1-14 slows the machine, 15 pauses it.",
      (0x4A, 0x58, 0x6A), (0x40, 0xC0, 0xF0), "console")
shaped("control_console", ["PRP", "CMC", "PPP"], {"P": gate("plates"), "R": {"item": "minecraft:redstone"},
       "C": {"item": "minecraft:comparator"}, "M": MECH})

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
    ("fermentation_hall", "berry_ethanol", it("minecraft:sweet_berries", 8), None, [fo(M + "ethanol", 300), out("minecraft:sugar", 2)], "none", 500, 1, 0),
    ("fermentation_hall", "vinegar_run", [], fl(M + "ethanol", 1000), [fo(M + "acetic_acid", 800)], "none", 500, 2, 1),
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
    f"{MOD}.frame.stalled": "Output full: empty the tanks or the item buffer",
    f"{MOD}.recipe.frame_processing": "Framework Processing",
    f"{MOD}.frame.jei.machine": "Machine: %s",
    f"{MOD}.frame.jei.weight": "Needs weight %s",
    f"{MOD}.frame.jei.special": "Needs %s special segment(s)",
    f"{MOD}.frame.jei.runs": "Each cycle runs up to 'weight' times (max 64)",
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
        f"{m['info']} {SHAPE_TEXT[m['shape']]} {m['body']} segments add throughput (weight 1, Compressed 4; at most 16 Steel / 32 Compressed). "
        f"{m['special']} segments unlock the key recipes. Heat comes from a burner below the controller, a Smokestack column above adds draft, "
        f"and a Control Console beside it takes a redstone signal to slow or pause the machine.")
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
