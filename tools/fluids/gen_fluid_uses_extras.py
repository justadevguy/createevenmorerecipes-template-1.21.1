#!/usr/bin/env python3
"""Generates advancements and JEI info / recipe lang keys for Fluid Expansion Uses."""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"

ADVANCEMENTS = [
    ("culinary_fluids", "fluids/root", "maple_pancakes", "task", "Maple & Buttered Goods",
     "Process Cream into Butter, Vinegar into pickles, and Maple Syrup into sweet treats."),
    ("slag_glass", "fluids/root", "slag_glass", "task", "Amber From Waste",
     "Cast or mix Molten Slag into Slag Glass."),
    ("catalytic_reformer", "fluids/black_gold", "catalytic_reformer", "task", "High-Octane Upgrading",
     "Craft a Catalytic Reformer to upgrade Naphtha and Methanol into Gasoline."),
    ("gas_turbine", "fluids/black_gold", "gas_turbine", "task", "Turbine Power",
     "Craft a Gas Turbine to generate kinetic force from fuel gases and Oxygen."),
    ("oxygen_injector", "fluids/liquid_air", "oxygen_injector", "task", "Oxygen Enriched",
     "Craft an Oxygen Injector to boost metallurgical furnaces, converters, and crucibles."),
    ("liquid_sprayer", "fluids/root", "liquid_sprayer", "task", "Automated Paving",
     "Craft a Liquid Sprayer to apply Concrete, Asphalt, Varnish, or Fertilizer in-world."),
    ("acid_etcher", "fluids/sulfuric", "acid_etcher", "task", "Precision Etching",
     "Craft an Acid Etching Bath for Quartz, Redstone, stone decor, and enchantment stripping."),
    ("cryo_quench", "fluids/cryogenic", "cryo_quench_chamber", "task", "Sub-Zero Tempering",
     "Craft a Cryo-Quench Chamber to temper Hardened Steel and grow Frost Quartz."),
    ("solvent_extractor", "fluids/root", "solvent_extractor", "task", "Every Drop Recovered",
     "Craft a Solvent Extractor to recover oils, waxes, Rosin, and dyes with solvents."),
    ("utility_diffusers", "fluids/salt_of_the_earth", "greenhouse_diffuser", "task", "Atmospheric Control",
     "Craft a Greenhouse Diffuser, Cryo Diffuser, or Multi-Gas Discharge Lamp."),
]

INFO_LANG = {
    "createevenmorerecipes.recipe.fluids_uses.time": "%ss",
    "createevenmorerecipes.recipe.fluids_uses.time_64": "%ss at 64 RPM",
    "createevenmorerecipes.info.fluids_uses.catalytic_reformer":
        "Kinetic (16 SU/RPM, 64 RPM base) with top shaft and Blaze Burner below. Upgrades Naphtha, Methanol, Fuel Oil, and Coal Tar over a Zeolite Catalyst (wears 1 per run). Compressed runs 2x faster with 8x tanks and 16 runs per cycle.",
    "createevenmorerecipes.info.fluids_uses.gas_turbine":
        "Burns Fuel Gas, Petroleum Gas, Hydrogen, Coal Gas, Wood Gas, Natural Gas, LPG, Kerosene or Jet Fuel to generate 8192 SU at 64 RPM (8x when Compressed). Per mB it burns Jet Fuel 14 ticks, Kerosene 11, LPG 10, Natural Gas 8. Piping Oxygen into the secondary tank grants x1.5 stress capacity.",
    "createevenmorerecipes.info.fluids_uses.oxygen_injector":
        "Point at a Blast Furnace Tuyere, Bessemer Converter, Hot Blast Stove, or Steel Crucible. Uses Oxygen (2 mB / 10 ticks: +150°C, +50%% speed) or Liquid Oxygen (1 mB / 20 ticks: +200°C, +65%% speed) only while the target is working.",
    "createevenmorerecipes.info.fluids_uses.liquid_sprayer":
        "Applies Liquid Concrete (250 mB -> Poured Concrete, optional dye slot), Bitumen (250 mB -> Asphalt), Varnish (50 mB -> Varnished Wood), or Liquid Fertilizer (50 mB -> 3x3 crop boost) in-world or on moving contraptions.",
    "createevenmorerecipes.info.fluids_uses.concrete_mixer_contraption":
        "When mounted on a moving contraption, the Concrete Mixer pulls Cement, Sand, Gravel, and Water from the contraption's storage and outputs Liquid Concrete into mounted tanks.",
    "createevenmorerecipes.info.fluids_uses.acid_etcher":
        "PVC/Steel-lined bath (4000 mB, 32000 Compressed, 12000 shared Parallel/Routed). Polishes Quartz, etches stone/circuits/Redstone, pickles copper, and strips enchantments with 250 mB Hydrochloric Acid into Experience Nuggets.",
    "createevenmorerecipes.info.fluids_uses.cryo_quench_chamber":
        "Kinetic (8 SU/RPM, 64 Compressed). Quenches Red-Hot Steel Sheets, creates Frost Quartz, and freezes ice/obsidian using Chilled Brine or Liquid Nitrogen. Adjacent Frozen/Cryogenic Cold Plate gives +50%% speed.",
    "createevenmorerecipes.info.fluids_uses.solvent_extractor":
        "Kinetic (8 SU/RPM, 64 Compressed, 24 Parallel, 36 Routed). Extracts Base Oil, Rosin, Paraffin Wax, Gypsum, and dyes using Benzene, Methanol, Turpentine, Gasoline, or Acetic Acid. Heated burner below gives +50%% speed.",
    "createevenmorerecipes.info.fluids_uses.discharge_lamp":
        "Mountable on floor, wall, or ceiling (200 mB gas tank, 1 mB / 600 ticks). Glows violet (Argon), ice-blue (Nitrogen), acid-green (Chlorine), cyan (Ammonia), or warm amber (LPG).",
    "createevenmorerecipes.info.fluids_uses.greenhouse_diffuser":
        "Consumes CO2 or Ammonia (10 mB / 40 ticks; Ammonia gives 2x growth) to boost crops, saplings, and Verdant Quartz within 4 blocks, and boosts adjacent Bulk Growing fans.",
    "createevenmorerecipes.info.fluids_uses.cryo_diffuser":
        "Uses Dry Ice (400 ticks) or Liquid Nitrogen (10 mB / 20 ticks) to freeze nearby water, cool burning entities, and boost adjacent Bulk Freezing fans.",
    "createevenmorerecipes.info.fluids_uses.slag_glass":
        "Dark-amber industrial glass cast or mixed from Molten Slag.",
}


def update_lang(entries):
    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    existing = {}
    for idx, line in enumerate(lines):
        if '": "' in line:
            k = line.split('"', 2)[1]
            existing[k] = idx
    add = []
    for k, v in entries.items():
        if k in existing:
            comma = "," if lines[existing[k]].rstrip().endswith(",") else ""
            lines[existing[k]] = '  "%s": %s%s' % (k, json.dumps(v), comma)
        else:
            add.append((k, v))
    if add:
        if not lines[-2].rstrip().endswith(","):
            lines[-2] = lines[-2] + ","
        for i, (k, v) in enumerate(add):
            comma = "," if i < len(add) - 1 else ""
            lines.insert(-1, '  "%s": %s%s' % (k, json.dumps(v), comma))
    LANG.write_text("\n".join(lines) + "\n")


def main():
    lang = dict(INFO_LANG)
    for aid, parent, icon, frame, title, desc in ADVANCEMENTS:
        path = DATA / f"advancement/fluids/{aid}.json"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps({
            "display": {
                "icon": {"id": f"{MOD}:{icon}"},
                "title": {"translate": f"advancements.{MOD}.fluids.{aid}.title"},
                "description": {"translate": f"advancements.{MOD}.fluids.{aid}.description"},
                "frame": frame,
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "parent": f"{MOD}:{parent}",
            "criteria": {
                "done": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": f"{MOD}:{icon}"}]},
                }
            },
            "requirements": [["done"]],
        }, indent=2) + "\n")
        lang[f"advancements.{MOD}.fluids.{aid}.title"] = title
        lang[f"advancements.{MOD}.fluids.{aid}.description"] = desc
    update_lang(lang)
    print(f"Wrote {len(ADVANCEMENTS)} advancements and {len(lang)} lang keys.")


if __name__ == "__main__":
    main()
