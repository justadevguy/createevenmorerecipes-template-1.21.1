#!/usr/bin/env python3
"""Fluid Expansion II X8: the advancement tree `fluids2/` (data/createevenmorerecipes/advancement/fluids2/*.json) and its lang
keys (`advancements.createevenmorerecipes.fluids2.<id>.title` / `.description`, updated in place in en_us.json).

Each advancement is a `place` (placed_block), an `own` (inventory_changed holding any of the items) or an `all` (holding every
one of the items, a challenge). The root takes any of several items. Ids never change, only parents. A rerun leaves git
status clean.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
OUT = ROOT / "src/main/resources/data" / MOD / "advancement/fluids2"
LANG = ROOT / "src/main/resources/assets" / MOD / "lang/en_us.json"

DRINKS = ["beer_bottle", "ale_bottle", "stout_bottle", "berry_wine_bottle", "glow_wine_bottle", "dandelion_wine_bottle",
          "whiskey_bottle", "rum_bottle", "vodka_bottle", "apple_juice_bottle", "carrot_juice_bottle", "berry_juice_bottle",
          "melon_juice_bottle", "glow_berry_juice_bottle", "soda_pop_bottle", "sparkling_water_bottle",
          "mineral_water_bottle", "mug_of_coffee", "mug_of_broth"]

# id, parent (or None), kind, item id(s), frame, title, description
TREE = [
    ("root", None, "own", ["brewing_kettle", "injection_molder", "hydraulic_line", "spray_painter", "pharmacy_reactor"], "task",
     "Fluid Expansion II", "Make a Brewing Kettle, an Injection Molder, a Hydraulic Line, a Spray Painter or a Pharmacy Reactor"),
    # Brewery and Cellar
    ("brewing_kettle", "root", "place", "brewing_kettle", "task", "Pub Crawl", "Place a Brewing Kettle and start a batch"),
    ("beer", "brewing_kettle", "own", "beer_bottle", "task", "First Round", "Bottle your first Beer"),
    ("oak_cask", "beer", "place", "oak_cask", "task", "Barrel Aged", "Place a Wooden Cask: spirits want days, not minutes"),
    ("whiskey", "oak_cask", "own", "whiskey_bottle", "goal", "Single Malt", "Age Whiskey in a Cask and bottle it"),
    ("large_cask", "oak_cask", "place", "large_cask", "task", "Cellar Master", "Build a Large Cask"),
    ("beverage_tap", "oak_cask", "place", "beverage_tap", "task", "On Tap", "Place a Beverage Tap and pour a mug"),
    ("coffee", "brewing_kettle", "own", "mug_of_coffee", "task", "Morning Person", "Brew a Mug of Coffee from a Coffee Bush's beans"),
    ("juice_press", "root", "place", "juice_press", "task", "Fresh Squeezed", "Place a Juice Press"),
    ("carbonator", "juice_press", "place", "carbonator", "task", "Fizzy", "Place a Carbonator and make a Soda Pop"),
    ("all_drinks", "whiskey", "all", DRINKS, "challenge", "Bartender", "Hold every drink of the mod at once"),
    # Polymers and Finishes
    ("injection_molder", "root", "place", "injection_molder", "task", "Mould It", "Place an Injection Molder"),
    ("nylon_gear", "injection_molder", "own", "nylon_gear", "task", "Quiet Gears", "Mould a Nylon Gear"),
    ("fiberglass_sheet", "injection_molder", "own", "fiberglass_sheet", "task", "Itchy Work", "Lay up a Fiberglass Sheet"),
    ("plaster_wall", "root", "place", "plaster_wall", "task", "Fresh Coat", "Build a Plaster Wall"),
    ("spray_painter", "root", "place", "spray_painter", "task", "Paint the Town", "Place a Spray Painter and recolour a wall"),
    ("epoxy_floor", "plaster_wall", "place", "epoxy_floor", "goal", "Showroom Floor", "Pour an Epoxy Floor"),
    # Gases, Fire and Alchemy
    ("neon_tube", "root", "place", "neon_tube_red", "task", "Open All Night", "Place a Neon Tube"),
    ("xenon_floodlight", "neon_tube", "place", "xenon_floodlight", "goal", "Stadium Lights", "Place a Xenon Floodlight"),
    ("cryo_dewar", "neon_tube", "place", "cryo_dewar", "task", "Cold Storage", "Place a Cryo Dewar for liquid gases"),
    ("nitrator", "root", "place", "nitrator", "task", "Mind the Heat", "Place a Nitrator and keep it cold"),
    ("signal_flare", "nitrator", "own", "signal_flare", "task", "Light It Up", "Make a Signal Flare"),
    ("soul_still", "root", "place", "soul_still", "task", "Soul Searching", "Place a Soul Still and distil Soul Oil"),
    ("soul_oil_lantern", "soul_still", "place", "soul_oil_lantern", "task", "Eerie Glow", "Light a Soul Oil Lantern"),
    ("mending_bath", "soul_still", "place", "mending_bath", "task", "Good as New", "Place a Mending Bath"),
    ("medkit", "root", "own", "medkit", "task", "Patch Up", "Compound a Medkit in a Pharmacy Reactor"),
    ("blasting_charge", "root", "own", "blasting_charge", "goal", "Fire in the Hole", "Make a Blasting Charge from Nitroglycerin"),
    ("fracking", "root", "own", "fracking_fluid_bucket", "goal", "Shake It Loose", "Make Fracking Fluid for a Wellhead"),
    # Agrochemistry and Biorefinery
    ("septic_inlet", "root", "place", "septic_inlet", "task", "Waste Not", "Place a Septic Inlet and turn rotten leftovers into Sewage"),
    ("sewage_digester", "septic_inlet", "place", "sewage_digester", "task", "Gas from Garbage", "Place a Sewage Digester: Biogas and Digestate from Sewage"),
    ("fertigation_manifold", "sewage_digester", "place", "fertigation_manifold", "goal", "Liquid Gold",
     "Place a Fertigation Manifold and feed the farmland through pipes"),
    ("reverse_osmosis_unit", "root", "place", "reverse_osmosis_unit", "task", "Pure Water", "Place a Reverse Osmosis Unit and drink the sea"),
    ("algae_bioreactor", "root", "place", "algae_bioreactor", "task", "Green Gold", "Place an Algae Bioreactor in the sun"),
    ("algae_oil", "algae_bioreactor", "own", "algae_oil_bucket", "goal", "Pond Scum Pays", "Press Algae Oil from Algae Slurry"),
    ("bio_jet_fuel", "algae_oil", "own", "bio_jet_fuel_bucket", "challenge", "Green Skies", "Hydrotreat Algae Oil into Bio Jet Fuel"),
    ("hydrolyzer", "root", "place", "hydrolyzer", "task", "Sugar from Straw", "Place a Hydrolyzer and break crops down into Glucose Solution"),
    # Hydraulics
    ("hydraulic_motor", "root", "place", "hydraulic_motor", "task", "Pressure Drive", "Place a Hydraulic Motor on a line"),
    ("hydrostatic_press", "hydraulic_motor", "place", "hydrostatic_press", "goal", "Crushing Pressure", "Place a Hydrostatic Press"),
    ("hydraulic_accumulator", "hydraulic_motor", "place", "hydraulic_accumulator", "task", "Keep the Pressure",
     "Place an Accumulator that keeps the Motors turning"),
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
                "title": {"translate": "advancements.%s.fluids2.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.fluids2.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [[k] for k in crit] if kind == "all" else [list(crit)],
        }
        if parent:
            data["parent"] = "%s:fluids2/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/smooth_stone.png"
        (OUT / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        wanted["advancements.%s.fluids2.%s.title" % (MOD, adv_id)] = title
        wanted["advancements.%s.fluids2.%s.description" % (MOD, adv_id)] = desc
    prefix = "advancements.%s.fluids2." % MOD
    lang = {k: wanted.get(k, v) for k, v in lang.items() if not k.startswith(prefix) or k in wanted}
    lang.update({k: v for k, v in wanted.items() if k not in lang})
    LANG.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")
    print("FE2 advancements: %d" % len(TREE))


if __name__ == "__main__":
    main()
