#!/usr/bin/env python3
"""Fluid Expansion III chats 1-2: the advancement tree `fluids3/` (data/createevenmorerecipes/advancement/fluids3/*.json) and its lang
keys (`advancements.createevenmorerecipes.fluids3.<id>.title` / `.description`, updated in place in en_us.json).

Each advancement is a `place` (placed_block), an `own` (inventory_changed holding any of the items) or an `all` (holding every
one of the items, a challenge). The root takes any of several items. Ids never change, only parents. A rerun leaves git
status clean.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
OUT = ROOT / "src/main/resources/data" / MOD / "advancement/fluids3"
LANG = ROOT / "src/main/resources/assets" / MOD / "lang/en_us.json"

WATERS = ["rain_water_bucket", "atmospheric_water_bucket", "artesian_water_bucket", "hard_water_bucket", "soft_water_bucket",
          "boiler_feedwater_bucket", "potable_water_bucket", "warm_water_bucket", "chilled_water_bucket", "condensate_bucket",
          "hot_spring_water_bucket"]

# id, parent (or None), kind, item id(s), frame, title, description
TREE = [
    ("root", None, "own", ["aquifer_well", "geothermal_well", "rain_catcher", "atmospheric_water_generator",
                           "water_treatment_tower_controller"], "task",
     "Earth Fluids", "Make an Aquifer Well, a Geothermal Well, a Rain Catcher, an Atmospheric Water Generator or a Water Treatment Tower"),
    ("aquifer_well", "root", "place", "aquifer_well", "task", "Tapping the Aquifer", "Place an Aquifer Well over the groundwater a Seismic Surveyor found"),
    ("geothermal_well", "aquifer_well", "place", "geothermal_well", "goal", "Deep Heat", "Place a Geothermal Well at Y 0 or below over a geothermal field"),
    ("geothermal_brine", "geothermal_well", "own", "geothermal_brine_bucket", "task", "Free Heat", "Hold a bucket of Geothermal Brine: a Heat Exchanger burns it as fuel"),
    ("rain_catcher", "root", "place", "rain_catcher", "task", "Singing in the Rain", "Place a Rain Catcher under open sky"),
    ("atmospheric_water_generator", "rain_catcher", "place", "atmospheric_water_generator", "task", "Water from Air",
     "Place an Atmospheric Water Generator and spin it"),
    ("water_treatment_tower", "root", "place", "water_treatment_tower_controller", "goal", "Clean Water", "Place a Water Treatment Tower controller"),
    ("boiler_feedwater", "water_treatment_tower", "own", "boiler_feedwater_bucket", "task", "Gentle on the Boiler", "Soften and polish water into Boiler Feedwater"),
    ("potable_water", "water_treatment_tower", "own", "potable_water_bucket", "task", "Safe to Drink", "Filter water into Potable Water"),
    ("hot_spring", "root", "own", "hot_spring_water_bucket", "task", "Natural Spa", "Scoop a bucket of Hot Spring Water from a hot spring"),
    ("spa_bath", "hot_spring", "place", "spa_bath", "goal", "Soak Time", "Place a Spa Bath and fill it with Hot Spring Water"),
    ("thermal_mud", "spa_bath", "own", "thermal_mud_bucket", "task", "Mud Pack", "Scoop Thermal Mud from a mud pot"),
    ("all_waters", "water_treatment_tower", "all", WATERS, "challenge", "Water Connoisseur", "Hold a bucket of every Earth Fluids water at once"),
    # Chat 2: Exotic Chemistry
    ("fluorite", "root", "own", "fluorite", "task", "Fluorspar", "Get Fluorite from a Scrubber Tower or a Chemical Reactor"),
    ("titanium_chemical_reactor", "fluorite", "place", ["titanium_chemical_reactor", "compressed_titanium_chemical_reactor"], "goal",
     "Lined with Titanium", "Place a Titanium Chemical Reactor: the only reactor for fluorine and superacids"),
    ("superacid", "titanium_chemical_reactor", "own", "fluorosulfuric_acid_bucket", "goal", "Stronger than Sulfuric",
     "Hold a bucket of Fluorosulfuric Acid, a superacid"),
    ("ptfe_sheet", "titanium_chemical_reactor", "own", "ptfe_sheet", "task", "Non-Stick", "Press PTFE Resin into a PTFE Sheet"),
    ("ptfe_plumbing", "ptfe_sheet", "place", ["ptfe_fluid_pipe", "ptfe_fluid_tank", "compressed_ptfe_fluid_pipe", "compressed_ptfe_fluid_tank"],
     "goal", "Acid-Proof Plumbing", "Place a PTFE fluid pipe or tank: the only fluid blocks superacids can't eat"),
    ("ozone_generator", "root", "place", "ozone_generator", "task", "Smell of Thunder", "Place an Ozone Generator and feed it Oxygen or Compressed Air"),
    ("gasifier", "root", "place", "gasifier_controller", "task", "Coal to Gas", "Place a Gasifier controller"),
    ("synthetic_crude", "gasifier", "own", "synthetic_crude_bucket", "goal", "Fuel from Gas", "Make Synthetic Crude in a Fischer-Tropsch Reactor"),
    # Chat 3: Power and Thermal
    ("hydro_turbine", "rain_catcher", "place", "hydro_turbine", "task", "Pelton Wheel", "Place a Hydro Turbine and pipe water into it"),
    ("binary_cycle_turbine", "geothermal_well", "place", "binary_cycle_turbine", "goal", "Power from the Earth",
     "Place a Binary-Cycle Turbine beside a Geothermal Well: fuel-free power"),
    ("heat_pump", "atmospheric_water_generator", "place", "heat_pump", "goal", "Heat from Cold", "Place a Heat Pump: heat for a machine, Chilled Water for a Cold Plate"),
    ("redox_charger", "root", "place", "redox_charger", "task", "Charging Up", "Place a Redox Charger and spin it"),
    ("redox_discharger", "redox_charger", "place", "redox_discharger", "task", "Flow Battery", "Place a Redox Discharger beside a Redox Charger"),
    ("charged_electrolyte", "redox_charger", "own", "charged_electrolyte_bucket", "goal", "Portable Power", "Hold a bucket of Charged Electrolyte"),
    # Chat 4: Compressed twins, Rain Barrel, decor
    ("compressed_twin", "root", "place", ["compressed_hydro_turbine", "compressed_binary_cycle_turbine", "compressed_redox_discharger",
                                          "compressed_redox_charger", "compressed_heat_pump", "compressed_atmospheric_water_generator",
                                          "compressed_ozone_generator", "compressed_aquifer_well", "compressed_geothermal_well"],
     "goal", "An Eighth of the Space", "Place the Compressed twin of an Earth, Chemistry or Power machine: 8x the tanks and flow"),
    ("rain_barrel", "rain_catcher", "place", "rain_barrel", "task", "Barrel of Rain", "Place a Rain Barrel, the Compressed Rain Catcher"),
    ("valve_wheel", "root", "place", "valve_wheel", "task", "Hand on the Valve", "Place a Valve Wheel"),
    ("ptfe_tiles", "ptfe_sheet", "own", "ptfe_tiles", "task", "Spotless", "Craft PTFE Tiles from PTFE Sheet Blocks"),
]


def jid(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def criteria(kind, items):
    items = items if isinstance(items, list) else [items]
    out = {}
    for item in items:
        if kind == "place":
            out[item] = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": jid(item)}]}}
        else:
            out[item] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(item)}]}}
    return out


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    lang = json.loads(LANG.read_text())
    wanted = {}
    for adv_id, parent, kind, items, frame, title, desc in TREE:
        crit = criteria(kind, items)
        icon = (items if isinstance(items, list) else [items])[0]
        data = {
            "display": {
                "icon": {"id": jid(icon)},
                "title": {"translate": "advancements.%s.fluids3.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.fluids3.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [[k] for k in crit] if kind == "all" else [list(crit)],
        }
        if parent:
            data["parent"] = "%s:fluids3/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/smooth_stone.png"
        (OUT / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        wanted["advancements.%s.fluids3.%s.title" % (MOD, adv_id)] = title
        wanted["advancements.%s.fluids3.%s.description" % (MOD, adv_id)] = desc
    prefix = "advancements.%s.fluids3." % MOD
    lang = {k: wanted.get(k, v) for k, v in lang.items() if not k.startswith(prefix) or k in wanted}
    lang.update({k: v for k, v in wanted.items() if k not in lang})
    LANG.write_text(json.dumps(lang, indent=2, ensure_ascii=True) + "\n")
    print("FE3 advancements: %d" % len(TREE))


if __name__ == "__main__":
    main()
