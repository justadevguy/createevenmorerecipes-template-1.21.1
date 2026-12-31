#!/usr/bin/env python3
"""Generates JEI info lang keys and the alloys advancement tree for Utility Alloys.

Usage:
    python3 tools/alloys/gen_alloy_polish.py
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
ADV = DATA / "advancement/alloys"
MOD = "createevenmorerecipes"


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def adv(adv_id: str, parent, icon: str, frame: str, criteria: dict, title: str, desc: str, lang: dict):
    data = {
        "display": {
            "icon": {"id": f"{MOD}:{icon}" if ":" not in icon else icon},
            "title": {"translate": f"advancements.{MOD}.alloys.{adv_id}.title"},
            "description": {"translate": f"advancements.{MOD}.alloys.{adv_id}.description"},
            "frame": frame,
            "show_toast": True,
            "announce_to_chat": True,
            "hidden": False,
        },
        "criteria": criteria,
    }
    if parent is None:
        data["display"]["background"] = "minecraft:textures/block/smooth_stone.png"
    else:
        data["parent"] = f"{MOD}:alloys/{parent}"
    write_json(ADV / f"{adv_id}.json", data)
    lang[f"advancements.{MOD}.alloys.{adv_id}.title"] = title
    lang[f"advancements.{MOD}.alloys.{adv_id}.description"] = desc


def main():
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text())

    # JEI info keys
    lang[f"{MOD}.info.utility_alloys.induction_heater"] = (
        "Converts rotational SU into heat without fuel. Base reaches Heated at 64+ RPM; "
        "Compressed reaches Superheated at 128+ RPM."
    )
    metal_info = {
        "wrought_iron": "Early forged iron from the Pottery Kiln or Trip Hammer. Gives higher yields on nails, bars, and chains.",
        "pewter": "Soft copper-zinc casting alloy made in the Alloy Hearth. Used for faucets, fittings, and trim.",
        "babbitt_metal": "Low-friction bearing alloy made with Plant Oil. Crafts Babbitt Bearing Kits and cheaper bushings/bearings.",
        "brazing_alloy": "Hard solder alloy made with Red Alloy and Flux. Crafts 2x Electron Tubes and Pipe Patches.",
        "silicon_bronze": "Corrosion-resistant bronze made with Quartz and Coke. Crafts cheaper Bronze Fluid Pipes.",
        "spring_steel": "Quenched steel from the Tempering Bath. Crafts Spring Steel Loaders and high-yield springs.",
        "tool_steel": "Hardened wear-resistant steel from the Tempering Bath. Crafts Crushing Wheels and heavy tooling.",
        "ferrosilicon": "Deoxidizer made in a superheated Alloy Hearth. Boosts Steel mixing yield and electronics.",
        "nichrome": "High-resistance heating alloy. Powers Kinetic Induction Heaters and alternate Pipe Heaters.",
        "invar": "Low-expansion precision alloy. Crafts Invar Stabilizers and alternate Precision Mechanisms.",
        "constantan": "Thermocouple & signal alloy. Crafts alternate Display Links and signal components.",
        "titanium_carbide": "Endgame cermet quenched in Coolant. Crafts Carbide Cutting Tips and Steel Hobs.",
        "ductile_iron": "Tough Cast Iron alloyed with Copper in the Alloy Hearth. For pressure pipes, radiators and heavy hardware.",
        "gunmetal": "Bronze and Zinc alloy from the Alloy Hearth. For bearings, valves and firearm parts.",
        "stainless_steel": "Corrosion-proof Steel alloyed with Copper and Zinc in a superheated Alloy Hearth. For chemical vessels and pressure hardware.",
        "carbon_steel": "Industry IV's metal between Titanium and Blazesteel: a Steel Ingot degassed in a Vacuum Arc Remelter, carburized in a Cementation Furnace and hardened in a Quench & Temper Line (1 Steel Ingot makes 1 Carbon Steel Ingot). Four go into every Blazesteel Blend.",
        "fortified_steel": "The metal between Steel and Titanium: a Steel Ingot nitrided in a Tempering Bath with Salt and 250 mB of Ammonia (1 Steel Ingot makes 1 Fortified Steel Ingot). Hard-skinned hardware for heavy machines; nothing turns it back.",
        "cryosteel": "The metal above Blazesteel, forged at absolute cold: only the Cryo Forge turns a Cryosteel Blend (4 Blazesteel Ingots, a Cryo Core, Rime Dust and Frost Quartz) into 4 Cryosteel Ingots, with Liquid Helium Cold Plates on it. Nothing turns it back into Blazesteel.",
        "electrical_steel": "Steel alloyed with Ferrosilicon (3 to 1) in a superheated Alloy Hearth: the magnetic side-grade. Anneal a Sheet into 2 Electrical Laminations.",
        "weathering_steel": "Steel alloyed with Copper (3 to 1) in a superheated Alloy Hearth: builds its own patina, for outdoor work. Anneal a Sheet into a Weathering Cladding Sheet.",
        "armour_steel": "Steel alloyed with Nichrome (3 to 1) in a superheated Alloy Hearth: shrugs off shock and blast. Anneal 2 Sheets into an Armour Plate.",
        "white_iron": "Cast Iron alloyed with Nichrome (3 to 1) in a superheated Alloy Hearth: very hard against abrasion, for grinding and crushing. Anneal an Ingot into 4 Grinding Balls.",
        "silal": "Cast Iron alloyed with Ferrosilicon (3 to 1) in a superheated Alloy Hearth: holds heat without scaling. Anneal an Ingot into 2 Grate Bars.",
    }
    for m, txt in metal_info.items():
        lang[f"{MOD}.info.utility_alloys.metal.{m}"] = txt

    # Advancements
    adv(
        "root", None, "wrought_iron_ingot", "task",
        {"get_wrought": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{MOD}:wrought_iron_ingot"}]}}},
        "Utility Metallurgy", "Forge Wrought Iron in a Pottery Kiln or under a Trip Hammer", lang,
    )
    adv(
        "alloy_hearth", "root", "alloy_hearth", "task",
        {"place": {"trigger": "minecraft:placed_block", "conditions": {"location": [{"condition": "minecraft:block_state_property", "block": f"{MOD}:alloy_hearth"}]}}},
        "Small-Batch Hearth", "Place an Alloy Hearth to blend multi-metal utility alloys", lang,
    )
    adv(
        "pewter_babbitt", "alloy_hearth", "babbitt_metal_ingot", "task",
        {"get_babbitt": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{MOD}:babbitt_metal_ingot"}]}}},
        "White Metal Bearings", "Alloy Pewter and Babbitt Metal in an Alloy Hearth", lang,
    )
    adv(
        "tempering_bath", "alloy_hearth", "tempering_bath", "task",
        {"place": {"trigger": "minecraft:placed_block", "conditions": {"location": [{"condition": "minecraft:block_state_property", "block": f"{MOD}:tempering_bath"}]}}},
        "Quench & Temper", "Place a Tempering Bath to harden Spring Steel and Tool Steel", lang,
    )
    adv(
        "induction_heater", "alloy_hearth", "induction_heater", "goal",
        {"place": {"trigger": "minecraft:placed_block", "conditions": {"location": [{"condition": "minecraft:block_state_property", "block": f"{MOD}:induction_heater"}]}}},
        "Fuel-Free Heat", "Power a Kinetic Induction Heater with rotational SU", lang,
    )
    adv(
        "industrial_alloys", "induction_heater", "invar_ingot", "goal",
        {"get_invar": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{MOD}:invar_ingot"}]}}},
        "Precision Metallurgy", "Produce Invar, Constantan, Nichrome, or Ferrosilicon", lang,
    )
    adv(
        "titanium_carbide", "tempering_bath", "titanium_carbide_ingot", "challenge",
        {"get_carbide": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{MOD}:titanium_carbide_ingot"}]}}},
        "Cermet Edge", "Quench Titanium Carbide in Coolant inside a Tempering Bath", lang,
    )

    lang_path.write_text(json.dumps(lang, indent=2) + "\n")
    print("Generated JEI info lang and alloys advancement tree.")


if __name__ == "__main__":
    main()
