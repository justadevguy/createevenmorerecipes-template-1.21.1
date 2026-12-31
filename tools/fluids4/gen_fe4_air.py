#!/usr/bin/env python3
"""Fluid Expansion IV chat 1, Cryogenic Air: the Air Prepurifier and Noble Gas Adsorber assets and crafting recipes, the new
Cryogenic Air Separation Plant recipes (grand_multiblock), the chilling recipes, lang and the advancements (advancement/fluids4/).
Never hand-edit what it writes; rerun it (idempotent, a rerun leaves git status clean). Needs Pillow.

Usage (from the repo root): python3 tools/fluids4/gen_fe4_air.py   (after gen_fe4_core.py; run tools/gen_ponder_lang.py last)

Numbers quoted in the lang come from fluids4/air/GasBedBlockEntity (splits) and the recipes below: change both together.
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/fluids"))
import gen_oil_blocks as oil  # noqa: E402  (plate, grille, disc)

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
TEX = ASSETS / "textures"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
BLOCKS = ["air_prepurifier", "noble_gas_adsorber"]

RAMPS = {
    "air_prepurifier": [(0x3A, 0x50, 0x64), (0x5C, 0x7C, 0x98), (0x88, 0xAC, 0xC8), (0xC8, 0xE4, 0xF4)],
    "noble_gas_adsorber": [(0x4A, 0x30, 0x66), (0x76, 0x58, 0x9C), (0xA4, 0x8C, 0xCC), (0xE0, 0xC8, 0xF8)],
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def save(rel, img):
    out = TEX / rel
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def bed_side(ramp, seed):
    img = oil.plate(ramp, seed)
    px = img.load()
    for y in range(3, 13):  # a column of adsorbent pellets behind a grille
        for x in range(3, 13):
            px[x, y] = (ramp[0] if x in (3, 12) or y in (3, 12) else ramp[2 if (x * 3 + y * 5) % 4 else 3]) + (255,)
    return img


def textures():
    for i, b in enumerate(BLOCKS):
        ramp = RAMPS[b]
        save("block/fluids4/%s_side.png" % b, bed_side(ramp, 401 + i))
        save("block/fluids4/%s_top.png" % b, oil.grille(ramp, 411 + i))


def models_and_items():
    for b in BLOCKS:
        side, top = "%s:block/fluids4/%s_side" % (MOD, b), "%s:block/fluids4/%s_top" % (MOD, b)
        write_json(ASSETS / ("models/block/fluids4/%s.json" % b), {"parent": "minecraft:block/cube_column",
                   "textures": {"end": top, "side": side, "particle": side}})
        write_json(ASSETS / ("blockstates/%s.json" % b), {"variants": {"": {"model": "%s:block/fluids4/%s" % (MOD, b)}}})
        write_json(ASSETS / ("models/item/%s.json" % b), {"parent": "%s:block/fluids4/%s" % (MOD, b)})
        write_json(DATA / ("loot_table/blocks/%s.json" % b), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, b)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    path = MC_TAGS / "mineable/pickaxe.json"
    doc = json.loads(path.read_text())
    new = ["%s:%s" % (MOD, b) for b in BLOCKS if "%s:%s" % (MOD, b) not in doc["values"]]
    if new:
        doc["values"] = sorted(doc["values"] + new)  # tools/extensions/gen_extensions.py leaves the file sorted
        write_json(path, doc)


def m(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def item(i):
    return {"item": m(i)}


def tag(t):
    return {"tag": m(t)}


def shaped(name, pattern, key):
    write_json(DATA / "recipe/crafting/fluids4/air" / (name + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"count": 1, "id": m(name)}})


def gm(name, fluid_in, fluid_out, time):
    write_json(DATA / "recipe/grand_multiblock/air_separation_plant" / ("fe4_%s.json" % name), {
        "type": "%s:grand_multiblock" % MOD, "machine": "air_separation_plant",
        "ingredients": [{"type": "neoforge:single", "fluid": m(fluid_in[0]), "amount": fluid_in[1]}],
        "results": [{"id": m(f), "amount": a} for f, a in fluid_out],
        "processing_time": time, "heat_requirement": "none"})


def chilling(name, cold, fluid_in, fluid_out, time):
    write_json(DATA / "recipe/chilling/fluids4" / ("%s.json" % name), {
        "type": "%s:chilling" % MOD, "cold": cold,
        "ingredients": [{"type": "neoforge:single", "fluid": m(fluid_in[0]), "amount": fluid_in[1]}],
        "results": [{"id": m(fluid_out[0]), "amount": fluid_out[1]}], "processing_time": time})


def recipes():
    shaped("air_prepurifier", ["PGP", "STS", "PMP"],
           {"P": tag("gated/plates/steel"), "G": item("minecraft:iron_bars"), "S": item("create:fluid_pipe"),
            "T": item("create:fluid_tank"), "M": item("thermal_mechanism")})
    shaped("noble_gas_adsorber", ["PMP", "SXS", "PTP"],
           {"P": tag("gated/plates/steel"), "M": item("chemical_mechanism"), "S": item("create:fluid_pipe"),
            "X": item("air_prepurifier"), "T": item("create:fluid_tank")})
    # Cryogenic Air Separation Plant (Grand Multiblock, 2 fluid outputs per recipe): gaseous streams, noble gas bleeds, argon
    gm("fractionation", ("liquid_air", 1000), [("nitrogen", 760), ("oxygen", 210)], 160)
    gm("crude_argon_draw", ("liquid_air", 2000), [("crude_argon", 200), ("nitrogen", 1400)], 240)
    gm("argon_polish", ("crude_argon", 500), [("argon", 450), ("nitrogen", 40)], 180)
    gm("noble_gas_bleed", ("liquid_air", 4000), [("neon_helium_mix", 120), ("krypton_xenon_mix", 80)], 400)
    chilling("liquid_air_from_dry_air", "frozen", ("dry_air", 1000), ("liquid_air", 250), 200)
    for gas, amt, out, got in (("argon", 1000, "liquid_argon", 400), ("neon", 1000, "liquid_neon", 300),
                               ("krypton", 1000, "liquid_krypton", 300), ("xenon", 1000, "liquid_xenon", 300)):
        chilling(out, "cryogenic", (gas, amt), (out, got), 240)


K = MOD + "."
B = "block.%s." % MOD
S = K + "fluids4.air.status."
LANG_BLOCK = {
    B + "air_prepurifier": "Air Prepurifier",
    B + "air_prepurifier.tooltip.summary": "A pressure-swing bed with no moving parts. Pipe _Compressed Air_ in; every second it takes _100 mB_ and gives _85 mB Dry Air_ and _5 mB Carbon Dioxide_ into two output tanks that pipes drain.",
    B + "air_prepurifier.tooltip.condition1": "Output tanks",
    B + "air_prepurifier.tooltip.behaviour1": "Each output tank holds one gas. If Carbon Dioxide or Dry Air is stuck in the wrong tank, the bed waits until pipes empty it.",
    B + "noble_gas_adsorber": "Noble Gas Adsorber",
    B + "noble_gas_adsorber.tooltip.summary": "A zeolite bed that splits the noble gas mixes the Cryogenic Air Separation Plant bleeds off. Takes _50 mB_ a second of _Neon-Helium Mix_ (30 Neon + 20 Helium) or _Krypton-Xenon Mix_ (32 Krypton + 18 Xenon).",
    B + "noble_gas_adsorber.tooltip.condition1": "Output tanks",
    B + "noble_gas_adsorber.tooltip.behaviour1": "Each output tank holds one gas: drain both before you switch from one mix to the other.",
    S + "idle": "Idle",
    S + "working": "Working",
    S + "no_feed": "Needs feed gas",
    S + "blocked": "Output tank holds another gas",
    S + "full": "Output tank full",
    K + "info.fluids4.air_prepurifier": "No rotation needed. Pipe Compressed Air into the 4000 mB feed tank; every second the bed takes 100 mB and makes 85 mB of Dry Air and 5 mB of Carbon Dioxide (two 4000 mB drain-only tanks). Chill Dry Air with a Frozen Cold Plate: 1000 mB gives 250 mB of Liquid Air, 2.5 times what plain Compressed Air gives.",
    K + "info.fluids4.noble_gas_adsorber": "Feed it what the Cryogenic Air Separation Plant's noble gas bleed makes (4000 mB of Liquid Air gives 120 mB Neon-Helium Mix and 80 mB Krypton-Xenon Mix). Every second it takes 50 mB of one mix: Neon-Helium becomes 30 Neon and 20 Helium, Krypton-Xenon becomes 32 Krypton and 18 Xenon. Chill the noble gases with a Cryogenic Cold Plate to get Liquid Argon, Neon, Krypton and Xenon, which work as cryogenic coolant.",
}

ADV = [
    ("root", None, "own", ["air_prepurifier", "noble_gas_adsorber"], "task",
     "Cryogenic Air", "Place an Air Prepurifier or a Noble Gas Adsorber"),
    ("air_prepurifier", "root", "place", "air_prepurifier", "task", "Dry and Clean", "Place an Air Prepurifier and feed it Compressed Air"),
    ("noble_gas_adsorber", "air_prepurifier", "place", "noble_gas_adsorber", "goal", "Rare Air", "Place a Noble Gas Adsorber"),
    ("liquid_xenon", "noble_gas_adsorber", "own", "liquid_xenon_bucket", "challenge", "Coldest Gas in the Room",
     "Hold a bucket of Liquid Xenon, chilled from air you split yourself"),
]


def jid(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def criteria(kind, items):
    items = items if isinstance(items, list) else [items]
    out = {}
    for it in items:
        if kind == "place":
            out[it] = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": jid(it)}]}}
        else:
            out[it] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(it)}]}}
    return out


def advancements():
    out = DATA / "advancement/fluids4"
    for adv_id, parent, kind, items, frame, title, desc in ADV:
        crit = criteria(kind, items)
        icon = (items if isinstance(items, list) else [items])[0]
        data = {"display": {"icon": {"id": jid(icon)},
                            "title": {"translate": "advancements.%s.fluids4.%s.title" % (MOD, adv_id)},
                            "description": {"translate": "advancements.%s.fluids4.%s.description" % (MOD, adv_id)},
                            "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
                "criteria": crit, "requirements": [list(crit)]}
        if parent:
            data["parent"] = "%s:fluids4/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/smooth_stone.png"
        write_json(out / ("%s.json" % adv_id), data)
        LANG_BLOCK["advancements.%s.fluids4.%s.title" % (MOD, adv_id)] = title
        LANG_BLOCK["advancements.%s.fluids4.%s.description" % (MOD, adv_id)] = desc


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    data.update(LANG_BLOCK)
    LANG.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


if __name__ == "__main__":
    advancements()
    textures()
    models_and_items()
    recipes()
    lang()
    print("fluid expansion IV air: ok")
