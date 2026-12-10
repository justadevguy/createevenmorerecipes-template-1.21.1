#!/usr/bin/env python3
"""Oil Works O8: advancement tree `oilworks/`, its lang keys and the item tag `oilworks_items` (root trigger).
Never hand-edit what it writes. Usage (repo root): python3 tools/oilworks/gen_oilworks_advancements.py
The tag keeps every existing entry (stage generators append their own) and adds the ones below.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
D = RES / "data/createevenmorerecipes"
LANG = RES / "assets/createevenmorerecipes/lang/en_us.json"
MOD = "createevenmorerecipes"

# id, icon item, parent, title, description, frame
TREE = [
    ("desalter", "desalter", "root", "Wash Day", "Build a Desalter and wash the salt out of crude oil", "task"),
    ("fcc", "fluid_catalytic_cracker", "desalter", "Cracking Up", "Build a Fluid Catalytic Cracker", "task"),
    ("coker", "delayed_coker", "fcc", "Slow Burn", "Build a Delayed Coker and turn the dregs into coke", "task"),
    ("petroleum_coke", "petroleum_coke", "coker", "Black Diamonds", "Get Petroleum Coke out of a Coker or Cracker", "task"),
    ("graphite_electrode", "graphite_electrode", "petroleum_coke", "Better Electrodes",
     "Bake a Graphite Electrode: four times the life of copper", "goal"),
    ("vacuum", "vacuum_pump", "desalter", "Pulling a Vacuum", "Build a Vacuum Pump for a Vacuum Segment", "task"),
    ("blending", "fuel_blending_tank", "fcc", "Mixologist", "Build a Fuel Blending Tank", "task"),
    ("premium", "premium_gasoline_bucket", "blending", "Premium Unleaded", "Blend Premium Gasoline", "goal"),
    ("jet_fuel", "jet_fuel_bucket", "premium", "Jet Set", "Blend Jet Fuel for the Gas Turbine", "goal"),
    ("jerrycan", "jerrycan", "premium", "Fuel Up", "Craft a Jerrycan", "task"),
    ("fuel_pump", "fuel_pump", "jerrycan", "Pump It", "Build a Fuel Pump", "task"),
    ("amine", "amine_treater", "root", "Sweet Talk", "Build an Amine Treater to sweeten sour gas", "task"),
    ("gas_wellhead", "gas_wellhead", "amine", "Gas Station", "Tap a gas pocket with a Gas Wellhead", "task"),
    ("lng", "lng_bucket", "gas_wellhead", "Chill Gas", "Chill Natural Gas into LNG", "goal"),
    ("tar_sand", "tar_sand", "root", "Sticky Business", "Find Tar Sand in a desert or badlands", "task"),
    ("offshore", "offshore_wellhead", "root", "Rigged", "Build an Offshore Wellhead on a platform", "goal"),
    ("oil_boom", "oil_boom", "offshore", "Containment", "Place an Oil Boom to keep a blowout in check", "task"),
    ("skimmer", "oil_skimmer", "oil_boom", "Skim Milk", "Build an Oil Skimmer", "task"),
    ("gas_detector", "gas_detector", "root", "Canary", "Build a Gas Detector", "task"),
    ("fire_foam", "fire_foam_bucket", "gas_detector", "Foam Party", "Make Fire Foam for your sprinklers", "task"),
    ("pig", "pig_launcher", "root", "Pig Out", "Build a Pig Launcher to scrub your pipes", "task"),
    ("parachute", "parachute", "root", "Drop Zone", "Sew a Parachute from synthetic fabric", "task"),
    ("shingles", "asphalt_shingles", "root", "Roofing", "Craft Asphalt Shingles", "task"),
    ("tyre_stack", "tyre_stack", "root", "Burning Rubber", "Craft a Tyre Stack and land on it", "challenge"),
]

# Items that start the tree and that other generators may not list yet.
ROOT_ITEMS = [t[1] for t in TREE if t[1] != "root"] + [
    "heavy_crude_bucket", "desalted_crude_bucket", "lube_cut_bucket", "asphalt_binder_bucket", "reformate_bucket",
    "alkylate_bucket", "biodiesel_bucket", "toluene_bucket", "lean_amine_bucket", "rich_amine_bucket",
    "octane_booster_bucket", "cetane_improver_bucket", "road_paint_bucket", "oil_slick_bucket",
    "vacuum_segment", "platform_riser", "platform_deck", "pipeline_pig", "carbon_black", "synthetic_fibre",
]


def wj(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def adv(icon, key, parent, frame, items, background=None, announce=True):
    display = {"icon": {"id": f"{MOD}:{icon}"},
               "title": {"translate": f"advancements.{MOD}.oilworks.{key}.title"},
               "description": {"translate": f"advancements.{MOD}.oilworks.{key}.description"},
               "frame": frame, "show_toast": True, "announce_to_chat": announce, "hidden": False}
    if background:
        display["background"] = background
    data = {"display": display}
    if parent:
        data["parent"] = f"{MOD}:oilworks/{parent}"
    cond = items if isinstance(items, str) else [f"{MOD}:{i}" for i in items]
    data["criteria"] = {"done": {"trigger": "minecraft:inventory_changed",
                                 "conditions": {"items": [{"items": cond}]}}}
    data["requirements"] = [["done"]]
    return data


def main():
    lang = json.loads(LANG.read_text(encoding="utf-8"))
    A = D / "advancement/oilworks"
    wj(A / "root.json", adv("jerrycan", "root", None, "task", "#createevenmorerecipes:oilworks_items",
                            "create:textures/block/brass_casing.png", announce=False))
    lang[f"advancements.{MOD}.oilworks.root.title"] = "Oil Works"
    lang[f"advancements.{MOD}.oilworks.root.description"] = "Get your hands on anything new from the oil industry"
    for key, icon, parent, title, desc, frame in TREE:
        item = icon
        wj(A / f"{key}.json", adv(icon, key, parent, frame, [item]))
        lang[f"advancements.{MOD}.oilworks.{key}.title"] = title
        lang[f"advancements.{MOD}.oilworks.{key}.description"] = desc
    LANG.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    tag = D / "tags/item/oilworks_items.json"
    values = json.loads(tag.read_text(encoding="utf-8"))["values"] if tag.exists() else []
    for i in ROOT_ITEMS:
        v = f"{MOD}:{i}"
        if v not in values:
            values.append(v)
    wj(tag, {"values": values})
    print(f"oilworks advancements: {len(TREE) + 1}")


if __name__ == "__main__":
    main()
