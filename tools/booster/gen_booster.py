#!/usr/bin/env python3
"""Generates the Booster Fluids update's assets and data (stdlib + Pillow).

Usage (from the repo root):

    python3 tools/booster/gen_booster.py

One section per build chat (see guide/systems/booster-fluids.md). Textures, models, blockstates, item models, loot tables,
crafting recipes and the advancement tab `advancement/booster/` are written here; lang goes in with `tools/lang_add.py`,
the pickaxe tag with `tools/tag_add.py`, hand-written recipes (chilling) are not touched. Drawing helpers come from
tools/lubrication/gen_lubrication_assets.py. Deterministic, so a rerun changes nothing.

Chat 4 (Bay and cap raisers): blocks booster_bay (steel casing with four sight glasses on Create's encased-shaft model),
cryo_governor (the Governor dial in titanium on the same model), titanium_heat_sink and cryosteel_heat_sink (the Maintenance
fin drawing, files in block/maintenance/), their crafting recipes and loot tables, advancements bay, cryosteel_sink, cryo_governor.

Chat 3 (Burst and nature fluids): block afterburner (cube_bottom_top, powered variants; steel casing with a flame-orange
nozzle band), item booster_cell (an Oil Can in steel with cryo-violet bands), their crafting recipes and loot table,
advancements afterburner, ozone, bloom, cell.

Chat 1 (Hyper foundation): blocks booster_injector (steel plate, a violet-white cryo sight slot and a ceramic-white nozzle
tip; facing like the Coolant Jacket) and compressed_booster_injector (cube_bottom_top, titanium plating, a frosted cryo
window); crafting recipes of both; loot tables; advancements root, injector, compressed_injector, hyper, assist, catalysis, shield.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "lubrication"))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "maintenance"))
from gen_lubrication_assets import (MOD, ROOT, STEEL, cube_element, new, oil_can, oiler_item_display, outline, pick,  # noqa: E402
                                    plate, ramp, rect, save, write_json)
from gen_lubrication_assets import BRASS, COPPER, GUNMETAL  # noqa: E402
from gen_maintenance_assets import (COOLANT, GLASS, cube_block, facing_blockstate, fin_face, fin_side,  # noqa: E402
                                    heat_sink_model)

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

CRYO = ramp("#2a1f6e", "#4e3fb0", "#8f7df0", "#c8bfff", "#f4f1ff")
TITANIUM = ramp("#3a3f4a", "#5f6877", "#8f9aae", "#bcc7da", "#e6edf8")
CERAMIC = ramp("#8d8a86", "#b4b0a8", "#d6d2c8", "#ece8de", "#faf7ef")
FLAME = ramp("#5a1408", "#a8340c", "#e8661a", "#ffa43a", "#ffe69a")
OIL_AMBER = ramp("#7a4d08", "#b8862b", "#e0a93c", "#f6cd6e", "#fff0b0")
CRYOSTEEL = ramp("#1f3a4d", "#3a6580", "#6a9cb8", "#a3cfe2", "#e4f6fc")
GREEN = ramp("#1c5a22", "#2f9a3a", "#5ce06a", "#9ef0a4", "#e0fce2")
ROT = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}


def write_data(rel, data):
    path = DATA / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(name):
    write_data("loot_table/blocks/%s.json" % name, {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, name)})


# --------------------------------------------------------------------------------------------------------------------
# Chat 1: Booster Injector
# --------------------------------------------------------------------------------------------------------------------

def injector_body():
    """Steel body: plate with a cryo-violet band behind a sight slot."""
    img = plate(STEEL, True)
    px = img.load()
    for x in range(4, 12):
        px[x, 6] = pick(STEEL, 0.1)
        px[x, 7] = pick(CRYO, 0.85 if x % 2 else 0.6)
        px[x, 8] = pick(CRYO, 0.7 if x % 2 else 0.9)
        px[x, 9] = pick(STEEL, 0.1)
    return img


def injector_tip():
    """A ceramic-white injector nozzle with a dark violet bore."""
    img = plate(CERAMIC, False)
    px = img.load()
    rect(px, 6, 6, 9, 9, pick(CERAMIC, 0.2))
    rect(px, 7, 7, 8, 8, pick(CRYO, 0.4))
    return img


def injector_collar():
    """The cap ring between body and tip: titanium with a violet line."""
    img = plate(TITANIUM, False)
    px = img.load()
    for x in range(1, 15):
        px[x, 8] = pick(CRYO, 0.5 if x % 3 else 0.8)
    return img


def compressed_side():
    img = plate(TITANIUM, False)
    px = img.load()
    for y in range(3, 10):
        for x in range(4, 12):
            if x in (4, 11) or y in (3, 9):
                px[x, y] = pick(TITANIUM, 0.05)
            else:
                px[x, y] = pick(CRYO, 0.9 - 0.5 * (y - 4) / 5)
    for x, y in ((5, 4), (6, 4), (5, 5), (9, 7)):
        px[x, y] = pick(CRYO, 1.0)
    rect(px, 7, 11, 8, 13, pick(CERAMIC, 0.6))
    for x, y in ((2, 2), (13, 2), (2, 12), (13, 12)):
        px[x, y] = pick(TITANIUM, 0.95)
    return img


def compressed_top():
    img = plate(TITANIUM, True)
    px = img.load()
    for y in range(5, 11):
        for x in range(5, 11):
            d = abs(x - 7.5) + abs(y - 7.5)
            px[x, y] = pick(CERAMIC, 0.9 - d * 0.12) if d < 3.5 else pick(TITANIUM, 0.2)
    rect(px, 7, 7, 8, 8, pick(CRYO, 0.55))
    return img


def gen_injector():
    save(injector_body(), "block/booster/booster_injector_body.png")
    save(injector_tip(), "block/booster/booster_injector_tip.png")
    save(injector_collar(), "block/booster/booster_injector_collar.png")
    save(plate(STEEL, False), "block/booster/booster_injector_steel.png")
    tex = "%s:block/booster/" % MOD
    write_json("models/block/booster_injector.json", {
        "textures": {"body": tex + "booster_injector_body", "steel": tex + "booster_injector_steel",
                     "collar": tex + "booster_injector_collar", "tip": tex + "booster_injector_tip",
                     "particle": tex + "booster_injector_body"},
        "elements": [
            cube_element([3, 0, 3], [13, 2, 13], "steel"),
            cube_element([4, 2, 4], [12, 8, 12], "body"),
            cube_element([6, 8, 6], [10, 10, 10], "collar"),
            cube_element([7, 10, 7], [9, 13, 9], "tip"),
        ],
    })
    write_json("models/item/booster_injector.json", {"parent": "%s:block/booster_injector" % MOD,
                                                     "display": oiler_item_display()})
    facing_blockstate("booster_injector")
    save(compressed_side(), "block/booster/compressed_booster_injector_side.png")
    save(compressed_top(), "block/booster/compressed_booster_injector_top.png")
    name = "compressed_booster_injector"
    write_json("models/block/%s.json" % name, {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "side": tex + name + "_side", "top": tex + name + "_top", "bottom": tex + name + "_top"}})
    write_json("models/item/%s.json" % name, {"parent": "%s:block/%s" % (MOD, name)})
    write_json("blockstates/%s.json" % name, {"variants": {"": {"model": "%s:block/%s" % (MOD, name)}}})
    loot("booster_injector")
    loot("compressed_booster_injector")

    def item(i):
        return {"item": "%s:%s" % (MOD, i)}

    def tag(t):
        return {"tag": "%s:gated/%s" % (MOD, t)}

    # Thermal gate: a Thermal Mechanism and gated Steel; Hyper-capable: a Cryo Mechanism.
    write_data("recipe/crafting/booster/booster_injector.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["STS", "PCP", " N "],
        "key": {"S": tag("plates/steel"), "T": item("thermal_mechanism"), "P": {"item": "create:fluid_pipe"},
                "C": item("cryo_mechanism"), "N": item("ceramic_nozzle")},
        "result": {"count": 1, "id": "%s:booster_injector" % MOD}})
    write_data("recipe/crafting/booster/compressed_booster_injector.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["GMG", "SXS", "SNS"],
        "key": {"G": tag("gears/titanium"), "M": item("thermal_mechanism"), "S": item("titanium_sheet_block"),
                "X": item("booster_injector"), "N": item("ceramic_nozzle")},
        "result": {"count": 1, "id": "%s:compressed_booster_injector" % MOD}})


# --------------------------------------------------------------------------------------------------------------------
# Chat 3: Afterburner and Booster Cell
# --------------------------------------------------------------------------------------------------------------------

def afterburner_side(lit):
    """Steel casing with a flame band behind a grille; hotter when powered."""
    img = plate(STEEL, True)
    px = img.load()
    for x in range(3, 13):
        for y in range(5, 11):
            heat = 0.35 + 0.1 * ((x + y) % 3) + (0.3 if lit else 0.0) + 0.08 * (y - 5)
            px[x, y] = pick(FLAME, min(1.0, heat))
    for x in range(3, 13):                      # grille bars over the band
        if x % 2 == 0:
            for y in range(5, 11):
                px[x, y] = pick(STEEL, 0.15)
    for x in range(3, 13):
        px[x, 4] = pick(STEEL, 0.1)
        px[x, 11] = pick(STEEL, 0.1)
    return img


def afterburner_top(lit):
    """A round exhaust cone: dark bore ringed with flame."""
    img = plate(STEEL, True)
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 1.8:
                px[x, y] = pick(FLAME, 1.0 if lit else 0.55)
            elif d < 3.0:
                px[x, y] = pick(STEEL, 0.05)
            elif d < 4.2:
                px[x, y] = pick(FLAME, (0.85 if lit else 0.5) - 0.1 * (d - 3.0))
            elif d < 5.0:
                px[x, y] = pick(STEEL, 0.2)
    return img


def booster_cell():
    """The Steel Oil Can with a cryo-violet band on its body, a ceramic cap and a violet drop."""
    img = oil_can(STEEL, None, False)
    px = img.load()
    for y in (10, 12):
        for x in range(3, 11):
            px[x, y] = pick(CRYO, 0.8 - 0.4 * (x - 3) / 7)
    for x in range(5, 9):
        px[x, 6] = pick(CERAMIC, 0.75)
    px[15, 1] = pick(CRYO, 0.9)
    for x, y in outline(img):
        px[x, y] = pick(STEEL, 0.0)
    return img


def gen_burst():
    tex = "%s:block/booster/" % MOD
    for lit in (False, True):
        suffix = "_on" if lit else ""
        save(afterburner_side(lit), "block/booster/afterburner_side%s.png" % suffix)
        save(afterburner_top(lit), "block/booster/afterburner_top%s.png" % suffix)
        write_json("models/block/afterburner%s.json" % suffix, {
            "parent": "minecraft:block/cube_bottom_top", "textures": {
                "side": tex + "afterburner_side" + suffix, "top": tex + "afterburner_top" + suffix,
                "bottom": tex + "afterburner_top" + suffix}})
    write_json("models/item/afterburner.json", {"parent": "%s:block/afterburner" % MOD})
    write_json("blockstates/afterburner.json", {"variants": {
        "powered=false": {"model": "%s:block/afterburner" % MOD},
        "powered=true": {"model": "%s:block/afterburner_on" % MOD}}})
    loot("afterburner")
    save(booster_cell(), "item/booster/booster_cell.png")
    write_json("models/item/booster_cell.json", {"parent": "minecraft:item/generated",
                                                 "textures": {"layer0": "%s:item/booster/booster_cell" % MOD}})

    def item(i):
        return {"item": "%s:%s" % (MOD, i)}

    def tag(t):
        return {"tag": "%s:gated/%s" % (MOD, t)}

    # Thermal gate: a Thermal Mechanism and gated Steel in both.
    write_data("recipe/crafting/booster/afterburner.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["STS", "POP", "SNS"],
        "key": {"S": tag("plates/steel"), "T": item("thermal_mechanism"), "P": {"item": "create:fluid_pipe"},
                "O": item("overdrive_coil"), "N": item("ceramic_nozzle")},
        "result": {"count": 1, "id": "%s:afterburner" % MOD}})
    write_data("recipe/crafting/booster/booster_cell.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["SNS", "SXS", " T "],
        "key": {"S": tag("plates/steel"), "N": item("ceramic_nozzle"), "X": item("steel_oil_can"),
                "T": item("thermal_mechanism")},
        "result": {"count": 1, "id": "%s:booster_cell" % MOD}})


# --------------------------------------------------------------------------------------------------------------------
# Chat 4: Booster Bay, Titanium / Cryosteel Heat Sinks, Cryo Governor
# --------------------------------------------------------------------------------------------------------------------

def casing():
    from PIL import Image
    return Image.open(ROOT / "src/main/resources/assets" / MOD / "textures/block/steel_casing.png").convert("RGBA").crop((0, 0, 16, 16))


def bay_side():
    """Steel casing with four sight glasses (Hyper violet, coolant cyan, Assist amber, Nature green) above a vent strip."""
    img = casing()
    px = img.load()
    for i, liquid in enumerate((CRYO, COOLANT, OIL_AMBER, GREEN)):
        x0 = 2 + i * 3
        for y in range(3, 10):
            for x in range(x0, x0 + 2):
                if y in (3, 9):
                    px[x, y] = pick(TITANIUM, 0.6)
                else:
                    px[x, y] = pick(liquid, 0.85 - 0.08 * (y - 4)) if y >= 5 else pick(GLASS, 0.8)
    for x in range(2, 14):
        px[x, 11] = pick(GUNMETAL, 0.1 if x % 2 else 0.35)
        px[x, 12] = pick(TITANIUM, 0.45)
    return img


def cryo_governor_side():
    """The Overclock Governor's dial in titanium with a cryo-violet needle past the end of the scale."""
    img = casing()
    px = img.load()
    for y in range(4, 12):
        for x in range(4, 12):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.2:
                px[x, y] = pick(TITANIUM, 0.55) if d > 3.2 else pick(GLASS, 0.85 - 0.08 * d)
    for x, y in ((5, 9), (5, 7), (6, 5), (8, 5), (10, 6)):
        px[x, y] = pick(GUNMETAL, 0.2)
    for x, y in ((8, 8), (9, 7), (10, 7)):
        px[x, y] = pick(CRYO, 0.75)
    px[7, 8] = pick(GUNMETAL, 0.0)
    return img


def shaft_block(name, side_png):
    tex = "%s:block/booster/" % MOD
    write_json("models/block/%s.json" % name, {"parent": "create:block/encased_shaft/block", "textures": {
        "casing": tex + side_png, "opening": "%s:block/steel_casing_opening" % MOD, "particle": tex + side_png}})
    write_json("models/item/%s.json" % name, {"parent": "%s:block/%s" % (MOD, name)})
    write_json("blockstates/%s.json" % name, {"variants": {
        "axis=%s" % a: dict({"model": "%s:block/%s" % (MOD, name), "uvlock": True}, **r) for a, r in ROT.items()}})


def gen_bay():
    save(bay_side(), "block/booster/booster_bay_side.png")
    shaft_block("booster_bay", "booster_bay_side")
    save(cryo_governor_side(), "block/booster/cryo_governor_side.png")
    shaft_block("cryo_governor", "cryo_governor_side")
    # The two top Heat Sinks reuse the Maintenance fin drawing (textures and models in block/maintenance/ like the others).
    for metal, r in (("titanium", TITANIUM), ("cryosteel", CRYOSTEEL)):
        save(fin_face(r), "block/maintenance/%s_heat_sink_fin.png" % metal)
        save(fin_side(r), "block/maintenance/%s_heat_sink_side.png" % metal)
        heat_sink_model(metal)
        loot("%s_heat_sink" % metal)
    loot("booster_bay")
    loot("cryo_governor")

    def item(i):
        return {"item": i if ":" in i else "%s:%s" % (MOD, i)}

    def tag(t):
        return {"tag": "%s:gated/%s" % (MOD, t)}

    def shaped(name, pattern, key, result):
        write_data("recipe/crafting/booster/%s.json" % name, {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": 1, "id": "%s:%s" % (MOD, result or name)}})

    # Thermal gate: both sinks chain from the Steel Heat Sink (Thermal gated); the Bay holds a Thermal Mechanism itself.
    copper = {"tag": "c:plates/copper"}
    shaped("titanium_heat_sink", ["TCT", "CSC", "TCT"],
           {"T": tag("plates/titanium"), "C": copper, "S": item("steel_heat_sink")}, None)
    shaped("cryosteel_heat_sink", ["ICI", "CTC", "IMI"],
           {"I": tag("plates/cryosteel"), "C": copper, "T": item("titanium_heat_sink"), "M": item("cryo_mechanism")}, None)
    shaped("cryo_governor", ["SMS", "TGT", " L "],
           {"S": tag("plates/cryosteel"), "M": item("cryo_mechanism"), "T": tag("plates/titanium"),
            "G": item("overclock_governor"), "L": item("charged_redstone_lattice")}, None)
    shaped("booster_bay", ["TMT", "ISI", "TNT"],
           {"T": tag("plates/titanium"), "M": item("thermal_mechanism"), "I": item("booster_injector"),
            "S": item("service_bay"), "N": item("cryo_mechanism")}, None)


# --------------------------------------------------------------------------------------------------------------------
# Chat 5: Injector Rack decor (the Extension Rack pattern in cryo violet; casing crafted, the rest cut from it)
RACK = ["casing", "plating", "panel", "grate", "vent", "lamp", "pillar", "cabinet"]


def gen_rack():
    sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "logext"))
    import gen_logext
    gen_logext.SKY = [tuple(CRYO[i][:3]) for i in range(4)]
    for name in RACK:
        bid = "injector_rack_" + name
        m = "%s:block/booster/%s" % (MOD, bid)
        if name == "pillar":
            save(gen_logext.rack_texture("pillar_side"), "block/booster/%s_side.png" % bid)
            save(gen_logext.rack_texture("pillar_end"), "block/booster/%s_end.png" % bid)
            write_json(ROOT / ("src/main/resources/assets/%s/models/block/booster/%s.json" % (MOD, bid)), {
                "parent": "minecraft:block/cube_column", "textures": {"end": m + "_end", "side": m + "_side"}})
            write_json(ROOT / ("src/main/resources/assets/%s/blockstates/%s.json" % (MOD, bid)), {"variants": {
                "axis=y": {"model": m}, "axis=z": {"model": m, "x": 90}, "axis=x": {"model": m, "x": 90, "y": 90}}})
        else:
            save(gen_logext.rack_texture(name), "block/booster/%s.png" % bid)
            write_json(ROOT / ("src/main/resources/assets/%s/models/block/booster/%s.json" % (MOD, bid)), {
                "parent": "minecraft:block/cube_all", "textures": {"all": m}})
            write_json(ROOT / ("src/main/resources/assets/%s/blockstates/%s.json" % (MOD, bid)),
                       {"variants": {"": {"model": m}}})
        write_json(ROOT / ("src/main/resources/assets/%s/models/item/%s.json" % (MOD, bid)), {"parent": m})
        loot(bid)
    own = lambda n: {"item": "%s:injector_rack_%s" % (MOD, n)}
    write_data("recipe/crafting/booster/injector_rack_casing.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [{"item": "minecraft:iron_ingot"}, {"item": "minecraft:iron_ingot"}, {"item": "minecraft:amethyst_shard"}],
        "result": {"id": "%s:injector_rack_casing" % MOD, "count": 4}})
    write_data("recipe/crafting/booster/injector_rack_lamp.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [own("casing"), {"item": "minecraft:glowstone_dust"}],
        "result": {"id": "%s:injector_rack_lamp" % MOD, "count": 1}})
    for name in RACK:
        if name not in ("casing", "lamp"):
            write_data("recipe/stonecutting/booster/injector_rack_%s.json" % name, {
                "type": "minecraft:stonecutting", "ingredient": own("casing"),
                "result": {"id": "%s:injector_rack_%s" % (MOD, name), "count": 1}})
        if name != "casing":
            write_data("recipe/stonecutting/booster/injector_rack_casing_from_%s.json" % name, {
                "type": "minecraft:stonecutting", "ingredient": own(name),
                "result": {"id": "%s:injector_rack_casing" % MOD, "count": 1}})


def advancement(name, icon, parent, criteria, frame="task", background=None, all_of=False):
    adv = {"display": {"icon": {"id": icon}, "title": {"translate": "advancements.%s.booster.%s.title" % (MOD, name)},
                       "description": {"translate": "advancements.%s.booster.%s.description" % (MOD, name)},
                       "frame": frame, "show_toast": True, "announce_to_chat": frame == "challenge", "hidden": False},
           "criteria": criteria, "requirements": [[c] for c in criteria] if all_of else [list(criteria)]}
    if background:
        adv["display"]["background"] = background
    if parent:
        adv["parent"] = "%s:booster/%s" % (MOD, parent)
    write_data("advancement/booster/%s.json" % name, adv)


def has(item_id):
    return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "%s:%s" % (MOD, item_id)}]}}


def placed(*blocks):
    terms = [{"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, b)} for b in blocks]
    return {"trigger": "minecraft:placed_block", "conditions": {"location": [
        {"condition": "minecraft:any_of", "terms": terms}]}}


def gen_advancements():
    advancement("root", "%s:booster_injector" % MOD, None,
                {"injector": has("booster_injector"), "compressed": has("compressed_booster_injector")},
                background="minecraft:textures/block/smooth_stone.png")
    advancement("injector", "%s:booster_injector" % MOD, "root", {"placed": placed("booster_injector")})
    advancement("compressed_injector", "%s:compressed_booster_injector" % MOD, "injector",
                {"placed": placed("compressed_booster_injector")})
    advancement("hyper", "%s:overclock_governor" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_hyper" % MOD, "conditions": {}}}, frame="challenge")
    # chat 2: signature pairs, each granted by a Booster Injector feeding the grade (BoosterAdvancements.granted)
    advancement("assist", "%s:hydraulic_fluid_bucket" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_assist" % MOD, "conditions": {}}})
    advancement("catalysis", "%s:hydrogen_peroxide_bucket" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_catalysis" % MOD, "conditions": {}}})
    advancement("shield", "%s:liquid_argon_bucket" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_shield" % MOD, "conditions": {}}})
    # chat 3: Afterburner / Ozone / Liquid Light + Experience (granted by BoosterAdvancements.granted) / Booster Cell
    advancement("afterburner", "%s:afterburner" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_afterburner" % MOD, "conditions": {}}})
    advancement("ozone", "%s:ozone_generator" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_ozone" % MOD, "conditions": {}}})
    advancement("bloom", "%s:liquid_experience_bucket" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_bloom" % MOD, "conditions": {}}})
    advancement("cell", "%s:booster_cell" % MOD, "injector", {"has_it": has("booster_cell")})
    # chat 4: Booster Bay (code-awarded), Cryosteel Heat Sink, Cryo Governor
    advancement("bay", "%s:booster_bay" % MOD, "injector",
                {"got_it": {"trigger": "%s:booster_bay" % MOD, "conditions": {}}})
    advancement("cryosteel_sink", "%s:cryosteel_heat_sink" % MOD, "hyper", {"placed": placed("cryosteel_heat_sink")})
    advancement("cryo_governor", "%s:cryo_governor" % MOD, "cryosteel_sink", {"placed": placed("cryo_governor")})
    # chat 5: the whole Injector Rack decor set
    advancement("rack", "%s:injector_rack_casing" % MOD, "root",
                {n: has("injector_rack_" + n) for n in RACK}, all_of=True)


if __name__ == "__main__":
    gen_injector()
    gen_burst()
    gen_bay()
    gen_rack()
    gen_advancements()
