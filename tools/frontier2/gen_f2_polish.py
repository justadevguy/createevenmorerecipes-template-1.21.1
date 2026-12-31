#!/usr/bin/env python3
"""Frontier + Workshop expansion, chat 7 (polish): the collection advancements of the whole update (hold every fluid bucket, every
cloth, every curtain, a full set of armor, a full stack of a material, ...), hung off the branches of the earlier chats.
Writes `advancement/frontier2/<id>.json` and their lang keys (appended after the earlier chats' keys). Run after gen_f2_tiers.py
(its advancements are parents) and before tools/gen_ponder_lang.py.

Kinds (see f2_common.build_advancements): "all" = hold every item, "stack" = a full stack (64) of any item, "own" = any item.
"""
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from f2_common import build_advancements, write_lang  # noqa: E402

COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
           "brown", "green", "red", "black"]
BUCKETS = ["linseed_oil", "tannin_liquor", "hide_glue", "molten_beeswax", "molten_tallow", "lamp_oil", "pine_pitch", "retting_liquor"]
SETS = {
    "hardened_leather": ["helmet", "chestplate", "leggings", "boots"],
    "galvanized_iron": ["helmet", "chestplate", "leggings", "boots"],
    "brass": ["helmet", "chestplate", "leggings", "boots"],
}
TOOLS = ["sword", "pickaxe", "axe", "shovel", "hoe"]


def armor(material):
    return ["%s_%s" % (material, piece) for piece in SETS[material]]


TREE = [
    # the eight early fluids: one for each, then the set
    ("tannin_liquor", "linseed_oil", "own", "tannin_liquor_bucket", "task", "Bark and Bucket", "Obtain a bucket of Tannin Liquor"),
    ("hide_glue", "linseed_oil", "own", "hide_glue_bucket", "task", "Sticky Business", "Obtain a bucket of Hide Glue"),
    ("molten_beeswax", "linseed_oil", "own", "molten_beeswax_bucket", "task", "Wax Poetic", "Obtain a bucket of Molten Beeswax"),
    ("molten_tallow", "linseed_oil", "own", "molten_tallow_bucket", "task", "Rendered Down", "Obtain a bucket of Molten Tallow"),
    ("pine_pitch", "linseed_oil", "own", "pine_pitch_bucket", "task", "Black and Sticky", "Obtain a bucket of Pine Pitch"),
    ("retting_liquor", "retting_tank", "own", "retting_liquor_bucket", "task", "Rotten Smart", "Obtain a bucket of Retting Liquor"),
    ("early_chemist", "lamp_oil", "all", [b + "_bucket" for b in BUCKETS], "challenge", "Early Chemist",
     "Hold a bucket of every early fluid: Linseed Oil, Tannin Liquor, Hide Glue, Molten Beeswax, Molten Tallow, Lamp Oil, Pine Pitch and Retting Liquor"),
    # fibre and textiles
    ("field_to_thread", "thread", "all", ["retted_flax", "retted_hemp", "linen_thread", "hemp_twine", "wool_yarn"], "goal",
     "From Field to Thread", "Hold Retted Flax, Retted Hemp, Linen Thread, Hemp Twine and Wool Yarn at once"),
    ("four_cloths", "sailcloth", "all", ["linen_cloth", "hemp_cloth", "wool_cloth", "sailcloth"], "goal", "Bolt of Every Kind",
     "Hold Linen Cloth, Hemp Cloth, Wool Cloth and Sailcloth at once"),
    ("window_dresser", "curtains", "all", ["%s_curtain" % c for c in COLOURS], "challenge", "Window Dresser",
     "Hold a curtain of every one of the 16 colours"),
    ("rug_merchant", "curtains", "all", ["%s_rug" % c for c in COLOURS], "challenge", "Rug Merchant",
     "Hold a rug of every one of the 16 colours"),
    ("ropemaker", "rope_goods", "stack", "rope_coil", "goal", "Ropemaker's Order", "Hold a full stack of Rope Coils"),
    # leather and gear
    ("well_equipped", "waterskin", "all", ["waterskin", "satchel", "quiver"], "goal", "Well Equipped",
     "Hold a Waterskin, a Satchel and a Quiver at once"),
    ("full_quiver", "metal_arrow", "stack", ["copper_arrow", "galvanized_arrow", "calloy_arrow"], "goal", "Full Quiver",
     "Hold a full stack of metal arrows"),
    ("hardened_full", "hardened_armor", "all", armor("hardened_leather"), "goal", "Hard as Boiled Leather",
     "Hold a full set of Hardened Leather armor"),
    ("galvanized_toolkit", "galvanized_gear", "all", ["galvanized_iron_" + t for t in TOOLS], "goal", "Zinc-Coated Toolkit",
     "Hold every Galvanized Iron tool: sword, pickaxe, axe, shovel and hoe"),
    ("galvanized_full", "galvanized_armor", "all", armor("galvanized_iron"), "goal", "Rust Never Sleeps",
     "Hold a full set of Galvanized Iron armor"),
    ("brass_toolkit", "brass_gear", "all", ["brass_" + t for t in TOOLS], "goal", "Golden Toolkit",
     "Hold every Brass tool: sword, pickaxe, axe, shovel and hoe"),
    ("brass_full", "brass_armor", "all", armor("brass"), "goal", "Brass Knight", "Hold a full set of Brass armor"),
    ("wardrobe", "brass_full", "all", armor("hardened_leather") + armor("galvanized_iron") + armor("brass"), "challenge",
     "Three Wardrobes", "Hold every piece of Hardened Leather, Galvanized Iron and Brass armor at once"),
    # woodworks and masonry
    ("wood_chips", "wood_chipper", "stack", "wood_chips", "task", "Sawdust Everywhere", "Hold a full stack of Wood Chips"),
    ("veneer", "planer", "all", ["veneer", "glued_veneer"], "task", "Thin Skin", "Hold a Veneer and a Glued Veneer"),
    ("barrel_parts", "coopers_bench", "all", ["barrel_stave", "iron_hoop"], "task", "Hoops and Staves", "Hold a Barrel Stave and an Iron Hoop"),
    ("sheet_goods", "plywood", "stack", "plywood_sheet", "goal", "Sheet Goods", "Hold a full stack of Plywood Sheets"),
    ("master_builder", "timber_frame", "all",
     ["thatch_slab", "plywood_slab", "ashlar_slab", "ashlar_brick_slab", "timber_frame", "mine_timber_slab"], "goal", "Master Builder",
     "Hold a slab of thatch, plywood, ashlar, ashlar brick and mine timber, and a Timber Frame"),
    # mining
    ("underground_kit", "ore_sounder", "all", ["safety_lamp", "miners_headlamp", "ore_sounder"], "goal", "Underground Kit",
     "Hold a Safety Lamp, a Miner's Headlamp and an Ore Sounder at once"),
    ("powder_keg", "black_powder", "stack", "black_powder", "goal", "Powder Keg", "Hold a full stack of Black Powder"),
    # tiers
    ("loom_ladder", "supercompressed_workshop", "all",
     ["calloy_mechanical_loom", "compressed_mechanical_loom", "supercompressed_mechanical_loom"], "challenge", "Loom Ladder",
     "Hold the Calloy, Compressed and Supercompressed Mechanical Loom at once"),
]


def main():
    write_lang(build_advancements(TREE))
    print("frontier2 chat 7: %d collection advancements written" % len(TREE))


if __name__ == "__main__":
    main()
