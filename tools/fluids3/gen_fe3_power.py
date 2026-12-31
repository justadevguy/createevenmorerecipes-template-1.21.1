#!/usr/bin/env python3
"""Fluid Expansion III chat 3, Power and Thermal: textures, models, blockstates, items, loot, tags, recipes and lang of the Hydro
Turbine, Binary-Cycle Turbine, Redox Discharger (generators), Redox Charger and Heat Pump, plus the electrolyte recipe. Never
hand-edit what it writes; rerun it (idempotent, a rerun leaves git status clean). Needs Pillow. The two electrolyte fluids are rows
of tools/fluids3/fe3_fluids.py (gen_fe3_core.py); the advancements are gen_fe3_advancements.py.

Usage (from the repo root): python3 tools/fluids3/gen_fe3_power.py

Writes: textures/block/fluids3/{hydro_turbine,binary_turbine,redox_discharger,redox_charger,heat_pump}_*.png, models/block/fluids3/*.json,
blockstates, item models, loot tables, mineable/pickaxe (appended once), recipe/crafting/fluids3/power/*.json,
recipe/reacting/fluids3/power/discharged_electrolyte.json and one block of lang keys. Numbers quoted in the lang come from
HydroTurbineBlockEntity, BinaryTurbineBlockEntity, RedoxDischargerBlockEntity, RedoxChargerBlockEntity, HeatPumpBlockEntity and
ColdPlateBlockEntity: change both together.
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/workshop"))
sys.path.insert(0, str(ROOT / "tools/fluids"))
from workshop_common import box  # noqa: E402
import gen_oil_blocks as oil  # noqa: E402  (plate, band, grille, disc)

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
TEX = ASSETS / "textures"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
GENERATORS = ["hydro_turbine", "binary_cycle_turbine", "redox_discharger"]
BLOCKS = GENERATORS + ["redox_charger", "heat_pump"]

HYDRO = [(0x2A, 0x4A, 0x6A), (0x4A, 0x7C, 0xA4), (0x78, 0xA8, 0xCC), (0xB0, 0xD8, 0xF0)]
GEO = [(0x5A, 0x30, 0x20), (0x9A, 0x58, 0x38), (0xC8, 0x84, 0x58), (0xE8, 0xB0, 0x80)]
REDOX = [(0x3A, 0x24, 0x5A), (0x68, 0x44, 0x9C), (0x90, 0x6C, 0xCC), (0xC8, 0xA8, 0xF0)]
PUMP = [(0x24, 0x50, 0x58), (0x40, 0x84, 0x90), (0x6C, 0xB0, 0xBC), (0xA8, 0xDC, 0xE4)]
RAMPS = {"hydro_turbine": HYDRO, "binary_cycle_turbine": GEO, "redox_discharger": REDOX, "redox_charger": REDOX, "heat_pump": PUMP}
GLOW = {"hydro_turbine": (0x9C, 0xE0, 0xFF), "binary_cycle_turbine": (0xFF, 0xE0, 0x80), "redox_discharger": (0xF0, 0x90, 0xFF),
        "redox_charger": (0xC8, 0xA8, 0xF0), "heat_pump": (0xFF, 0x9A, 0x40)}
DARK = {"hydro_turbine": (0x10, 0x20, 0x38), "binary_cycle_turbine": (0x30, 0x14, 0x0C), "redox_discharger": (0x1C, 0x10, 0x30),
        "redox_charger": (0x1C, 0x10, 0x30), "heat_pump": (0x10, 0x28, 0x30)}
SEEDS = {"hydro_turbine": 410, "binary_cycle_turbine": 420, "redox_discharger": 430, "redox_charger": 440, "heat_pump": 450}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def save(rel, img):
    out = TEX / rel
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def side(block, hot=False):
    ramp = RAMPS[block]
    img = oil.plate(ramp, SEEDS[block])
    px = img.load()
    if block == "heat_pump":  # a cold band over a hot band
        for y in (5, 6):
            for x in range(1, 15):
                px[x, y] = ((0x70, 0xC8, 0xFF) if not hot else (0x90, 0xD8, 0xFF)) + (255,)
        for y in (9, 10):
            for x in range(1, 15):
                px[x, y] = ((0xE0, 0x70, 0x30) if not hot else (0xFF, 0xB0, 0x40)) + (255,)
    elif block == "redox_charger":  # cell stack: vertical electrode plates
        for x in range(3, 14, 3):
            for y in range(3, 13):
                px[x, y] = ramp[3] + (255,)
                px[x + 1, y] = ramp[0] + (255,)
    else:  # a glowing seam
        for x in range(1, 15):
            px[x, 7] = GLOW[block] + (255,)
            px[x, 8] = ramp[0] + (255,)
    return img


def textures():
    for block in BLOCKS:
        ramp, seed = RAMPS[block], SEEDS[block]
        save("block/fluids3/%s_side.png" % block, side(block))
        save("block/fluids3/%s_top.png" % block, oil.grille(ramp, seed + 1))
        if block in GENERATORS:
            save("block/fluids3/%s_front.png" % block, oil.disc(ramp, seed + 2, DARK[block]))
            save("block/fluids3/%s_front_lit.png" % block, oil.disc(ramp, seed + 2, GLOW[block]))
        else:
            save("block/fluids3/%s_end.png" % block, oil.disc(ramp, seed + 2, DARK[block]))
    save("block/fluids3/heat_pump_side_hot.png", side("heat_pump", hot=True))
    save("block/fluids3/heat_pump_end_hot.png", oil.disc(PUMP, SEEDS["heat_pump"] + 2, GLOW["heat_pump"]))


def tex(name):
    return "%s:block/fluids3/%s" % (MOD, name)


def models():
    out = ASSETS / "models/block/fluids3"
    for block in GENERATORS:
        for lit in (False, True):
            front = tex(block + ("_front_lit" if lit else "_front"))
            write_json(out / (block + ("_lit" if lit else "") + ".json"), {
                "textures": {"side": tex(block + "_side"), "top": tex(block + "_top"), "front": front, "particle": tex(block + "_side")},
                "elements": [box((0, 0, 0), (16, 16, 12), {"north": "#front", "south": "#side", "east": "#side", "west": "#side",
                                                           "up": "#top", "down": "#top"})]})
    for block, hot in (("redox_charger", False), ("heat_pump", False), ("heat_pump", True)):
        suffix = "_hot" if hot else ""
        write_json(out / (block + suffix + ".json"), {
            "textures": {"side": tex(block + "_side" + suffix), "top": tex(block + "_top"), "end": tex(block + "_end" + suffix),
                         "particle": tex(block + "_side" + suffix)},
            "elements": [box((0, 0, 2), (16, 16, 14), {"north": "#end", "south": "#end", "east": "#side", "west": "#side",
                                                       "up": "#top", "down": "#top"})]})


ROT = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def variant(model, y):
    return {"model": model} if y == 0 else {"model": model, "y": y}


def blockstates():
    bs = ASSETS / "blockstates"
    m = lambda n: "%s:block/fluids3/%s" % (MOD, n)
    for block in GENERATORS:
        write_json(bs / (block + ".json"), {"variants": {
            "facing=%s,lit=%s" % (f, str(lit).lower()): variant(m(block + ("_lit" if lit else "")), y)
            for f, y in ROT for lit in (False, True)}})
    write_json(bs / "redox_charger.json", {"variants": {"facing=%s" % f: variant(m("redox_charger"), y) for f, y in ROT}})
    write_json(bs / "heat_pump.json", {"variants": {
        "facing=%s,blaze=%s" % (f, b): variant(m("heat_pump_hot" if b in ("kindled", "seething") else "heat_pump"), y)
        for f, y in ROT for b in ("none", "smouldering", "fading", "kindled", "seething")}})


def items_and_loot():
    for block in BLOCKS:
        write_json(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/fluids3/%s" % (MOD, block)})
        write_json(DATA / ("loot_table/blocks/%s.json" % block), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def append_tag(path, ids, sort=False):
    doc = json.loads(path.read_text()) if path.exists() else {"values": []}
    new = [i for i in ids if i not in doc["values"]]
    if new or not path.exists():
        doc["values"] += new
        if sort:
            doc["values"].sort()
        write_json(path, doc)


def tags():
    append_tag(MC_TAGS / "mineable/pickaxe.json", ["%s:%s" % (MOD, b) for b in BLOCKS], sort=True)  # other generators sort this file


# ---- recipes --------------------------------------------------------------------------------------------------------

def m(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def item(i):
    return {"item": m(i)}


def tag(t):
    return {"tag": m(t)}


def shaped(name, pattern, key):
    write_json(DATA / "recipe/crafting/fluids3/power" / (name + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"count": 1, "id": m(name)}})


PLATE = tag("gated/plates/steel")
MECH = item("thermal_mechanism")


def recipes():
    shaped("hydro_turbine", ["PSP", "TMT", "PUP"],
           {"P": PLATE, "S": item("create:shaft"), "T": item("create:fluid_pipe"), "M": MECH, "U": item("create:mechanical_pump")})
    shaped("binary_cycle_turbine", ["PXP", "TMT", "PHP"],
           {"P": PLATE, "X": item("gas_turbine"), "T": item("create:fluid_tank"), "M": MECH, "H": item("heat_exchanger")})
    shaped("heat_pump", ["PCP", "UMU", "PHP"],
           {"P": PLATE, "C": item("cold_plate"), "U": item("create:mechanical_pump"), "M": MECH, "H": item("heat_exchanger")})
    shaped("redox_charger", ["PEP", "TMT", "PEP"],
           {"P": PLATE, "E": item("copper_electrode"), "T": item("create:fluid_tank"), "M": MECH})
    shaped("redox_discharger", ["PEP", "TMT", "PSP"],
           {"P": PLATE, "E": item("copper_electrode"), "T": item("create:fluid_tank"), "M": MECH, "S": item("create:shaft")})
    fl = lambda f, a: {"type": "neoforge:single", "fluid": m(f), "amount": a}
    write_json(DATA / "recipe/reacting/fluids3/power/discharged_electrolyte.json", {
        "type": "%s:reacting" % MOD, "heat_requirement": "heated", "processing_time": 200,
        "ingredients": [fl("formaldehyde", 250), fl("sulfuric_acid", 250), fl("distilled_water", 500)],
        "results": [{"id": m("discharged_electrolyte"), "amount": 1000}]})


# ---- lang -----------------------------------------------------------------------------------------------------------

K = MOD + "."
B = "block.%s." % MOD
P = K + "fluids3.power."
LANG_BLOCK = {
    B + "hydro_turbine": "Hydro Turbine",
    B + "hydro_turbine.tooltip.summary": "A _Pelton wheel_ that needs no fuel: _100 mB_ of water a second spin it at _32 RPM_ with _128 SU per RPM_ (4096 SU).",
    B + "hydro_turbine.tooltip.condition1": "Water piped in",
    B + "hydro_turbine.tooltip.behaviour1": "Takes Water, Rain, Atmospheric, Artesian, Soft or any other earth water through its front or sides. A quarter is lost as spray: _75 mB_ a second leave through the drain-only tailwater tank, so a closed loop needs make-up water (a Rain Catcher or an Aquifer Well). A full tailwater tank stops it.",
    B + "hydro_turbine.tooltip.condition2": "Redstone signal",
    B + "hydro_turbine.tooltip.behaviour2": "Stops the turbine.",
    B + "binary_cycle_turbine": "Binary-Cycle Turbine",
    B + "binary_cycle_turbine.tooltip.summary": "A generator for _Geothermal Wells_ that burns nothing: _Geothermal Brine_ (20 mB a second) or the better _Geothermal Steam_ (16 mB a second, _1.5x_ capacity) spin it at _64 RPM_ with _96 SU per RPM_ (6144 SU).",
    B + "binary_cycle_turbine.tooltip.condition1": "Spent fluid",
    B + "binary_cycle_turbine.tooltip.behaviour1": "Brine leaves as _Spent Brine_ and steam as 8 mB of _Condensate_ in a drain-only tank (a Water Treatment Tower turns both into Salt, Silica and Distilled Water). A full tank stops it.",
    B + "binary_cycle_turbine.tooltip.condition2": "Boiler Feedwater in the working-fluid tank",
    B + "binary_cycle_turbine.tooltip.behaviour2": "Adds _1.25x_ capacity for 5 mB a second. A redstone signal stops the turbine.",
    B + "heat_pump": "Heat Pump",
    B + "heat_pump.tooltip.summary": "Moves heat between the Heat and Cold Plate systems. Needs _32 RPM_ (24 SU per RPM).",
    B + "heat_pump.tooltip.condition1": "Under a Basin or heated machine, with Warm Water, Hot Spring Water or Condensate",
    B + "heat_pump.tooltip.behaviour1": "Gives _Heated_ (never Superheated) without burning anything: every 60 ticks of work it pulls the heat out of 30 mB of the source, which leaves as _Chilled Water_. Works only while something above wants Heated; Heat Pipes carry it on.",
    B + "heat_pump.tooltip.condition2": "With plain water (Water, Rain, Soft, Potable...)",
    B + "heat_pump.tooltip.behaviour2": "Makes Chilled Water instead: _10 mB x RPM / 32_ a second from twice as much water. A Cold Plate takes Chilled Water and returns Warm Water, which closes the loop.",
    B + "redox_charger": "Redox Charger",
    B + "redox_charger.tooltip.summary": "Half of the _Redox Flow Battery_: stores rotation as _Charged Electrolyte_. Needs _16 RPM_ (16 SU per RPM) and turns _0.25 mB x RPM_ a second of Discharged Electrolyte into Charged Electrolyte.",
    B + "redox_charger.tooltip.condition1": "Charged Electrolyte",
    B + "redox_charger.tooltip.behaviour1": "Drains out of a 4000 mB tank by pipe, and fits a _Canister_: carry the power away. A Redox Discharger gives back only _70%%_ of the energy.",
    B + "redox_discharger": "Redox Discharger",
    B + "redox_discharger.tooltip.summary": "The other half of the _Redox Flow Battery_: _100 mB_ a second of Charged Electrolyte spin it at _64 RPM_ with _70 SU per RPM_ (4480 SU).",
    B + "redox_discharger.tooltip.condition1": "Discharged Electrolyte",
    B + "redox_discharger.tooltip.behaviour1": "Leaves in a drain-only tank (a Chemical Reactor makes it from Formaldehyde, Sulfuric Acid and Distilled Water; the Redox Charger charges it again). A redstone signal stops the discharger.",
    P + "status.idle": "Idle: no input",
    P + "status.running": "Running",
    P + "status.powered": "Stopped by redstone",
    P + "status.output_full": "Output tank full",
    P + "boosted": "Working-fluid boost",
    P + "charger.slow": "Too slow: needs %s RPM",
    P + "charger.full": "Charged Electrolyte tank full",
    P + "charger.no_feed": "Needs Discharged Electrolyte",
    P + "charger.rate": "Charging %s mB/s",
    P + "heatpump.status.idle": "Idle",
    P + "heatpump.status.slow": "Too slow: needs %s RPM",
    P + "heatpump.status.no_source": "Needs more source fluid",
    P + "heatpump.status.output_full": "Chilled Water tank full",
    P + "heatpump.status.waiting": "Nothing above wants heat",
    P + "heatpump.status.heating": "Heating",
    P + "heatpump.status.blocked": "Above wants more than Heated",
    P + "heatpump.status.cooling": "Making Chilled Water",
    # JEI info pages
    K + "info.fluids3.hydro_turbine": "A fuel-free generator: 100 mB of water a second (Water, Rain Water, Atmospheric, Artesian or Soft Water, ...) spin it at 32 RPM with 128 SU per RPM (4096 SU). 75 mB of the same water leaves through the drain-only tailwater tank, 25 mB a second is lost as spray, so a loop needs make-up water. Intake in front, shaft out of the back; a redstone signal stops it.",
    K + "info.fluids3.binary_cycle_turbine": "Runs on a Geothermal Well, no fuel: Geothermal Brine (20 mB a second, leaves as Spent Brine) or Geothermal Steam (16 mB a second, 1.5x capacity, leaves as 8 mB of Condensate) spin it at 64 RPM with 96 SU per RPM (6144 SU, 9216 SU on steam). Boiler Feedwater in the working-fluid tank (5 mB a second) adds 1.25x. A redstone signal stops it.",
    K + "info.fluids3.heat_pump": "Needs 32 RPM (24 SU per RPM). Heating: with Warm Water, Hot Spring Water or Condensate in the source tank it gives Heated to the Basin or machine above (through Heat Pipes too) while that wants it, drawing 30 mB per 60 ticks of work out as Chilled Water. Cooling: with plain water it makes 10 mB x RPM / 32 of Chilled Water a second from twice as much water. Chilled Water is a Chilled Cold Plate coolant that comes back as Warm Water.",
    K + "info.fluids3.redox_charger": "The charging half of the Redox Flow Battery. At 16 RPM or more (16 SU per RPM) it turns 0.25 mB x RPM a second of Discharged Electrolyte into Charged Electrolyte (64 mB a second at 256 RPM). Charged Electrolyte fills a Canister: portable power. A Discharger returns 70%% of the stress spent.",
    K + "info.fluids3.redox_discharger": "The generating half of the Redox Flow Battery: 100 mB a second of Charged Electrolyte spin it at 64 RPM with 70 SU per RPM (4480 SU) and leave as Discharged Electrolyte. The Charger spends 64 SU-seconds per mB and this gives back 44.8, 70%%. Make Discharged Electrolyte in a Chemical Reactor from Formaldehyde, Sulfuric Acid and Distilled Water. A redstone signal stops it.",
    # Cold Plate (new coolant) and fluid info pages that named the Heat Pump before it existed
    B + "cold_plate.tooltip.summary": "A Steel plate that gives machines beside it _cold_. _Coolant_, _Antifreeze_ and _Chilled Water_ make it _Chilled_, _Chilled Brine_ _Frozen_ and _Liquid Nitrogen_ _Cryogenic_ and _Liquid Helium_ _Absolute_. It returns Spent Coolant, Warm Water, Brine or gas.",
    B + "cold_plate.tooltip.behaviour1": "Fill its 4000 mB input tank with a bucket or a pipe; it takes only those cold fluids. While a neighbour wants cold the fluid gives, it drains 10 mB every 20 ticks and puts 10 mB of Spent Coolant, Warm Water or Brine (40 mB of gas from Liquid Nitrogen or Helium, 1 to 4) into its 4000 mB output tank, which only drains. A full output stops it.",
    K + "info.fluids.boiler_feedwater": "Boiler Feedwater. Made by: Water Treatment Tower (soft water, polished). Used by: Boilers, Binary-Cycle Turbine (working-fluid boost).",
    K + "info.fluids.warm_water": "Warm Water. Made by: Aquifer Well (warm aquifer), Cold Plate (returned Chilled Water). Used by: Spa Bath, Heat Pump (heat source), Water Treatment Tower (Hot Spring Water).",
    K + "info.fluids.chilled_water": "Chilled Water. Made by: Water Treatment Tower (soft water + Ice), Heat Pump. Used by: Cold Plate (Chilled coolant).",
    K + "info.fluids.condensate": "Condensate. Made by: Water Treatment Tower (condensed Geothermal Steam), Binary-Cycle Turbine. Used by: Heat Pump (heat source), Water Treatment Tower (Distilled Water).",
    K + "info.fluids.geothermal_brine": "Geothermal Brine. Made by: Geothermal Well (liquid field). Used by: Heat Exchanger (Heated, no fuel), Binary-Cycle Turbine, Water Treatment Tower.",
    K + "info.fluids.geothermal_steam": "Geothermal Steam. Made by: Geothermal Well (dry steam field). Used by: Binary-Cycle Turbine, Water Treatment Tower (Condensate).",
}


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    data.update(LANG_BLOCK)
    LANG.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    textures()
    models()
    blockstates()
    items_and_loot()
    tags()
    recipes()
    lang()
    print("ok: %d blocks" % len(BLOCKS))
