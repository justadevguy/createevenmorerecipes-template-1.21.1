#!/usr/bin/env python3
"""Deterministic recipe and advancement generator for Traps & Fortifications."""
import json
from pathlib import Path
import sys

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src" / "main" / "resources" / "data" / "createevenmorerecipes"
REC = DATA / "recipe" / "crafting" / "traps"
ADV = DATA / "advancement" / "traps"

REC.mkdir(parents=True, exist_ok=True)
ADV.mkdir(parents=True, exist_ok=True)

ALL_7 = ["iron", "galvanized_iron", "bronze", "cast_iron", "steel", "titanium", "blazesteel", "cryosteel"]
CHEM_TIERS = ["bronze", "cast_iron", "steel", "titanium", "blazesteel", "cryosteel"]
CLUSTER_TIERS = ["steel", "titanium", "blazesteel", "cryosteel"]
ELEC_TIERS = ["bronze", "steel", "titanium", "blazesteel", "cryosteel"]
CATAPULT_TIERS = ["iron", "bronze", "steel"]
GRINDER_TIERS = ["iron", "bronze", "steel", "blazesteel", "cryosteel"]
CLAYMORE_TIERS = ["steel", "titanium", "blazesteel", "cryosteel"]
TRIPWIRE_TIERS = ["iron", "steel"]
SPRAYER_TIERS = ["bronze", "steel", "titanium"]
HEDGEHOG_TIERS = ["cast_iron", "steel", "titanium"]
EMBRASURE_TIERS = ["cast_iron", "steel", "titanium"]


def plate(tid: str) -> dict:
    if tid == "iron":
        return {"tag": "c:plates/iron"}
    return {"tag": f"createevenmorerecipes:gated/plates/{tid}"}


def ingot(tid: str) -> dict:
    if tid == "iron":
        return {"tag": "c:ingots/iron"}
    if tid == "galvanized_iron":
        return {"tag": "createevenmorerecipes:gated/plates/galvanized_iron"}
    return {"tag": f"createevenmorerecipes:gated/ingots/{tid}"}


def gate_item(tid: str) -> dict:
    """Returns thermal_mechanism for Bronze (since Bronze itself is mixer-made), or plate for already-gated metals."""
    if tid == "bronze":
        return {"item": "createevenmorerecipes:thermal_mechanism"}
    return plate(tid)


def write_shaped(name: str, pattern: list, key: dict, result_id: str, count: int = 1):
    obj = {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": key,
        "result": {"id": f"createevenmorerecipes:{result_id}", "count": count},
    }
    (REC / f"{name}.json").write_text(json.dumps(obj, indent=2) + "\n")


def write_shapeless(name: str, ingredients: list, result_id: str, count: int = 1):
    obj = {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients,
        "result": {"id": f"createevenmorerecipes:{result_id}", "count": count},
    }
    (REC / f"{name}.json").write_text(json.dumps(obj, indent=2) + "\n")


def main():
    count = 0

    for tid in ALL_7:
        p = plate(tid)
        i = ingot(tid)
        g = gate_item(tid)

        # Spikes
        write_shaped(f"{tid}_spikes", [" I ", "IPI", "PPP"], {"I": i, "P": g}, f"{tid}_spikes", 2)
        count += 1

        # Compressed Spikes
        write_shaped(f"compressed_{tid}_spikes", ["SSS", "SPS", "SSS"],
                     {"S": {"item": f"createevenmorerecipes:{tid}_spikes"}, "P": p},
                     f"compressed_{tid}_spikes", 1)
        count += 1

        # Retractable Spikes
        write_shaped(f"{tid}_retractable_spikes", [" S ", "RPR", " C "],
                     {"S": {"item": f"createevenmorerecipes:{tid}_spikes"},
                      "R": {"item": "minecraft:redstone"},
                      "P": {"item": "minecraft:piston"},
                      "C": g},
                     f"{tid}_retractable_spikes", 1)
        count += 1

        # Landmine
        write_shaped(f"{tid}_landmine", [" P ", "RGR", " M "],
                     {"P": {"item": "minecraft:heavy_weighted_pressure_plate"},
                      "R": {"item": "minecraft:gunpowder"},
                      "G": p,
                      "M": g},
                     f"{tid}_landmine", 2)
        count += 1

        # Barbed Wire
        write_shaped(f"{tid}_barbed_wire", ["PBP", "BGB", "PBP"],
                     {"P": p, "B": {"item": "minecraft:iron_bars"}, "G": g},
                     f"{tid}_barbed_wire", 4)
        count += 1

        # Concertina Wire
        write_shaped(f"{tid}_concertina_wire", [" W ", "WPW", " W "],
                     {"W": {"item": f"createevenmorerecipes:{tid}_barbed_wire"}, "P": p},
                     f"{tid}_concertina_wire", 2)
        count += 1

        # Bear Trap
        write_shaped(f"{tid}_bear_trap", ["I I", "PGP", " R "],
                     {"I": i, "P": p, "G": g, "R": {"item": "minecraft:heavy_weighted_pressure_plate"}},
                     f"{tid}_bear_trap", 1)
        count += 1

        # Pitfall Trapdoor
        write_shaped(f"{tid}_pitfall_trapdoor", ["PGP", " T "],
                     {"P": p, "G": g, "T": {"item": "minecraft:iron_trapdoor"}},
                     f"{tid}_pitfall_trapdoor", 2)
        count += 1

    # Chemical Landmines
    for tid in CHEM_TIERS:
        write_shapeless(f"{tid}_chemical_landmine", [
            {"item": f"createevenmorerecipes:{tid}_landmine"},
            {"item": "create:fluid_tank"},
            plate(tid),
        ], f"{tid}_chemical_landmine", 1)
        count += 1

    # Cluster Landmines
    for tid in CLUSTER_TIERS:
        write_shaped(f"compressed_{tid}_cluster_mine", [" M ", "MTM", " M "],
                     {"M": {"item": f"createevenmorerecipes:{tid}_landmine"},
                      "T": {"item": "minecraft:tnt"}},
                     f"compressed_{tid}_cluster_mine", 1)
        count += 1

    # Electrified Wire
    for tid in ELEC_TIERS:
        write_shaped(f"{tid}_electrified_wire", [" R ", "CWC", " R "],
                     {"W": {"item": f"createevenmorerecipes:{tid}_barbed_wire"},
                      "C": {"item": "createevenmorerecipes:copper_wire"},
                      "R": {"item": "minecraft:redstone"}},
                     f"{tid}_electrified_wire", 2)
        count += 1

    # Catapult Pads
    for tid in CATAPULT_TIERS:
        write_shaped(f"{tid}_catapult_pad", ["PPP", " S ", "CGC"],
                     {"P": plate(tid),
                      "S": {"item": "minecraft:piston"},
                      "C": {"item": "create:cogwheel"},
                      "G": gate_item(tid)},
                     f"{tid}_catapult_pad", 1)
        count += 1

    # Spinning Grinders
    for tid in GRINDER_TIERS:
        write_shaped(f"{tid}_spinning_grinder", [" S ", "PGP", " C "],
                     {"S": {"item": f"createevenmorerecipes:{tid}_spikes"},
                      "P": plate(tid),
                      "G": gate_item(tid),
                      "C": {"item": "create:shaft"}},
                     f"{tid}_spinning_grinder", 1)
        count += 1

    # Claymores
    for tid in CLAYMORE_TIERS:
        write_shaped(f"{tid}_claymore_mine", ["NPN", "GTG", " P "],
                     {"N": {"item": "minecraft:iron_nugget"},
                      "P": plate(tid),
                      "G": {"item": "minecraft:gunpowder"},
                      "T": {"item": "minecraft:tripwire_hook"}},
                     f"{tid}_claymore_mine", 1)
        count += 1

    # Tripwire Posts
    for tid in TRIPWIRE_TIERS:
        write_shaped(f"{tid}_tripwire_post", [" R ", " P ", " P "],
                     {"R": {"item": "minecraft:redstone_torch"}, "P": ingot(tid)},
                     f"{tid}_tripwire_post", 2)
        count += 1

    # Fluid Sprayers
    for tid in SPRAYER_TIERS:
        write_shaped(f"{tid}_fluid_sprayer_trap", [" N ", "PTP", " R "],
                     {"N": {"item": "create:fluid_pipe"},
                      "P": plate(tid),
                      "T": {"item": "create:fluid_tank"},
                      "R": gate_item(tid)},
                     f"{tid}_fluid_sprayer_trap", 1)
        count += 1

    # Czech Hedgehogs & Embrasures
    for tid in HEDGEHOG_TIERS:
        write_shaped(f"{tid}_czech_hedgehog", ["I I", " P ", "I I"],
                     {"I": ingot(tid), "P": plate(tid)},
                     f"{tid}_czech_hedgehog", 2)
        count += 1

    for tid in EMBRASURE_TIERS:
        write_shaped(f"{tid}_embrasure", ["PPP", "P P", "PPP"],
                     {"P": plate(tid)},
                     f"{tid}_embrasure", 4)
        count += 1

    # Barriers & Mine Sweeper
    write_shaped("sandbag_barrier", ["SSS", "SWS"],
                 {"S": {"item": "minecraft:sand"}, "W": {"item": "minecraft:white_wool"}},
                 "sandbag_barrier", 4)
    write_shaped("galvanized_hesco_barrier", ["PBP", "SGS", "PBP"],
                 {"P": plate("galvanized_iron"), "B": {"item": "minecraft:iron_bars"},
                  "S": {"item": "minecraft:sand"}, "G": {"item": "minecraft:gravel"}},
                 "galvanized_hesco_barrier", 4)
    write_shaped("steel_hesco_barrier", ["PBP", "SGS", "PBP"],
                 {"P": plate("steel"), "B": {"item": "minecraft:iron_bars"},
                  "S": {"item": "minecraft:sand"}, "G": {"item": "minecraft:gravel"}},
                 "steel_hesco_barrier", 4)
    write_shaped("mine_sweeper", ["PCP", " B "],
                 {"P": plate("steel"), "C": {"item": "create:andesite_casing"},
                  "B": {"item": "createevenmorerecipes:steel_wire_cutters"}},
                 "mine_sweeper", 1)
    count += 4

    # Tools & Upgrades
    write_shaped("executioner_module", [" Q ", "PSP", " R "],
                 {"Q": {"item": "minecraft:quartz"}, "P": plate("steel"),
                  "S": {"item": "minecraft:soul_sand"}, "R": {"item": "minecraft:redstone"}},
                 "executioner_module", 1)
    for tid in ("iron", "steel", "titanium"):
        write_shaped(f"{tid}_wire_cutters", [" I ", " P ", "R R"],
                     {"I": ingot(tid), "P": plate(tid), "R": {"item": "minecraft:redstone"}},
                     f"{tid}_wire_cutters", 1)
    write_shaped("bronze_mine_detector", [" C ", " R ", "PBP"],
                 {"C": {"item": "create:copper_sheet"}, "R": {"item": "minecraft:redstone"},
                  "P": plate("bronze"), "B": {"item": "createevenmorerecipes:thermal_mechanism"}},
                 "bronze_mine_detector", 1)
    write_shaped("steel_mine_detector", [" C ", " R ", "PBP"],
                 {"C": {"item": "create:copper_sheet"}, "R": {"item": "minecraft:redstone"},
                  "P": plate("steel"), "B": {"item": "createevenmorerecipes:bronze_mine_detector"}},
                 "steel_mine_detector", 1)
    count += 6

    # Advancements
    (ADV / "root.json").write_text(json.dumps({
        "display": {
            "icon": {"id": "createevenmorerecipes:iron_spikes"},
            "title": {"translate": "advancements.createevenmorerecipes.traps.root.title"},
            "description": {"translate": "advancements.createevenmorerecipes.traps.root.description"},
            "background": "minecraft:textures/gui/advancements/backgrounds/stone.png",
            "show_toast": True,
            "announce_to_chat": True,
        },
        "criteria": {
            "has_spikes": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": "createevenmorerecipes:iron_spikes"}]},
            }
        },
    }, indent=2) + "\n")

    (ADV / "blazesteel.json").write_text(json.dumps({
        "parent": "createevenmorerecipes:traps/root",
        "display": {
            "icon": {"id": "createevenmorerecipes:blazesteel_spikes"},
            "title": {"translate": "advancements.createevenmorerecipes.traps.blazesteel.title"},
            "description": {"translate": "advancements.createevenmorerecipes.traps.blazesteel.description"},
            "frame": "challenge",
            "show_toast": True,
            "announce_to_chat": True,
        },
        "criteria": {
            "has_blazesteel": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": "createevenmorerecipes:blazesteel_spikes"}]},
            }
        },
    }, indent=2) + "\n")

    (ADV / "cryosteel.json").write_text(json.dumps({
        "parent": "createevenmorerecipes:traps/blazesteel",
        "display": {
            "icon": {"id": "createevenmorerecipes:cryosteel_spikes"},
            "title": {"translate": "advancements.createevenmorerecipes.traps.cryosteel.title"},
            "description": {"translate": "advancements.createevenmorerecipes.traps.cryosteel.description"},
            "frame": "challenge",
            "show_toast": True,
            "announce_to_chat": True,
        },
        "criteria": {
            "has_cryosteel": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": "createevenmorerecipes:cryosteel_spikes"}]},
            }
        },
    }, indent=2) + "\n")

    print(f"Generated {count} trap recipes and 3 advancements.")


if __name__ == "__main__":
    main()
