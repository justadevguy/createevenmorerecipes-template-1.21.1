"""Trades chat 11: the tier twins of 20 Andesite benches (Compressed + Supercompressed for all, Calloy for 6).

Writes blockstates, block / item / part models and framed textures (`textures/block/trades/tiers/<id>/`), loot tables,
recipes (`recipe/crafting/trades_tiers/`), the `trades_items` item tag, lang and the three advancements of the `trades/` tree. Reuses
the Frontier 2 twin machinery (`tools/frontier2/gen_f2_tiers.py`). Never hand-edit what it writes.

The pickaxe tag is not written here: run `python3 tools/tag_add.py minecraft:mineable/pickaxe <ids>` for the twin ids.
Run BEFORE `tools/supercompressed/gen_supercompressed.py` (its AUTO list has the `compressed_*` rows of this table and its FRAME_ONLY
holds `trades/tiers/compressed_`). Usage (repo root): python3 tools/trades/gen_trades_tiers.py
Numbers in the lang text are mirrored from `CompressionTier` and `trades/tiers/TradeTiers.java`: change them together.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier2"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import MOD, MODID_DATA, append_tag, build_advancements, mod, write_json, write_lang  # noqa: E402
import gen_f2_tiers as f2  # noqa: E402

f2.TEX_DIR = "trades/tiers"

# (base id, display name, spinning part, has tanks, Calloy twin too)
BASES = [
    ("wool_carder", "Wool Carder", "drum", False, True),
    ("fulling_mill", "Fulling Mill", "stocks", True, False),
    ("knitting_frame", "Knitting Frame", "needles", False, False),
    ("net_maker", "Net Maker", "shuttle", False, False),
    ("hide_scraper", "Hide Scraper", "blade", False, False),
    ("wheelwrights_bench", "Wheelwright's Bench", "wheel", False, False),
    ("potters_wheel", "Potter's Wheel", "disc", False, True),
    ("glaze_mill", "Glaze Mill", "stone", True, False),
    ("brick_press", "Brick Press", "ram", False, True),
    ("cob_mixer", "Cob Mixer", "paddle", True, False),
    ("stone_carver", "Stone Carver", "chisel", False, False),
    ("bone_mill", "Bone Mill", "pestle", True, False),
    ("thresher", "Thresher", "flail", False, True),
    ("chaff_cutter", "Chaff Cutter", "blade", False, False),
    ("hay_baler", "Hay Baler", "plunger", False, True),
    ("cane_crusher", "Cane Crusher", "rollers", True, False),
    ("flour_bolter", "Flour Bolter", "drum", False, True),
    ("sap_boiler", "Sap Boiler", "paddle", True, False),
    ("wax_press", "Wax Press", "screw", False, False),
    ("candle_dipper", "Candle Dipper", "rack", False, False),
    # Steel Variants chat 9
    ("alloy_annealer", "Alloy Annealer", "drum", True, False),
    ("pasteuriser", "Pasteuriser", "drum", True, False),
    ("hygienic_mixer", "Hygienic Mixer", "paddle", True, False),
    ("cip_washer", "CIP Washer", "rotor", True, False),
    ("pickling_bath", "Pickling Bath", "rack", True, False),
    ("magnetic_separator", "Magnetic Separator", "drum", False, False),
]


def twins():
    out = []
    for base, name, part, tanks, calloy in BASES:
        if calloy:
            out.append(("calloy", "calloy_" + base, base, name, [part], tanks))
        out.append(("compressed", "compressed_" + base, base, name, [part], tanks))
    return out


def recipe(tier, new_id, base):
    if tier == "calloy":
        data = {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SPS", " X ", "SCS"],
                "key": {"S": {"tag": MOD + ":gated/plates/calloy"}, "P": {"item": mod("calloy_mechanism")},
                        "X": {"item": mod(base)}, "C": {"item": mod("calloy_casing")}},
                "result": {"count": 1, "id": mod(new_id)}}
    else:
        data = {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["GMG", "SXS", "RSR"],
                "key": {"G": {"item": mod("bronze_gear")}, "M": {"item": mod("thermal_mechanism")},
                        "S": {"item": mod("bronze_sheet_block")}, "X": {"item": mod(base)}, "R": {"item": mod("bronze_rivets")}},
                "result": {"count": 1, "id": mod(new_id)}}
    write_json(MODID_DATA / "recipe/crafting/trades_tiers" / (new_id + ".json"), data)


def lang(items):
    L = {}
    B = "block." + MOD + "."
    K = MOD + ".info.trades."
    for tier, new_id, base, name, parts, tanks in items:
        if tier == "calloy":
            L[B + new_id] = "Calloy " + name
            L[B + new_id + ".tooltip.summary"] = (
                "The _Calloy_ %s: _1.5x_ the speed, _4_ runs per cycle, half as many output slots again%s, for _2x_ the stress." %
                (name, " and _2x_ the tanks" if tanks else ""))
            L[B + new_id + ".tooltip.condition1"] = "When turned from below"
            L[B + new_id + ".tooltip.behaviour1"] = "Same recipes as the plain bench, between it and the Compressed twin."
        else:
            L[B + new_id] = "Compressed " + name
            L[B + new_id + ".tooltip.summary"] = (
                "The _Compressed_ %s: _2x_ the speed, up to _16_ runs per cycle on a whole stack, _2x_ the output slots%s, for _8x_ the stress." %
                (name, " and _8x_ the tanks" if tanks else ""))
            L[B + new_id + ".tooltip.condition1"] = "When turned from below (_8x the stress_ of the plain bench)"
            L[B + new_id + ".tooltip.behaviour1"] = "Same recipes as the plain bench. Crafted from it with a Thermal Mechanism and Bronze."
    L[K + "tier_calloy"] = (
        "A Calloy tier twin of a Trades bench: the plain bench with a Calloy Mechanism, a Calloy Casing and Calloy plates. It runs 1.5 times "
        "as fast, finishes up to 4 runs per cycle, has half as many output slots again and twice the tank size, for twice the stress. Same "
        "recipes. The Compressed twin is built from the plain bench, not from this one.")
    L[K + "tier_compressed"] = (
        "A Compressed twin of a Trades bench: the plain bench, a Thermal Mechanism, 4 Bronze Sheet Blocks, 2 Bronze Gears and 2 Bronze Rivets. "
        "It runs twice as fast, finishes up to 16 runs per cycle on a whole stack, has twice the output slots and 8 times the tanks, for 8 times "
        "the stress (the same efficiency in an eighth of the space). Same recipes. Upgrade it once more with Titanium Sheet Blocks for the "
        "Supercompressed twin (1.5x faster again, 2x the batch, 4x the tanks, 4x the stress).")
    tree = [
        ("calloy_bench", "root", "own", [i[1] for i in items if i[0] == "calloy"], "goal", "Gunmetal Trade",
         "Obtain a Calloy tier Trades bench"),
        ("compressed_bench", "root", "own", [i[1] for i in items if i[0] == "compressed"], "goal", "Pressed for Time",
         "Obtain a Compressed twin of a Trades bench"),
        ("supercompressed_bench", "compressed_bench", "own", ["supercompressed_" + i[2] for i in items if i[0] == "compressed"],
         "challenge", "Master of the Trade", "Obtain a Supercompressed twin of a Trades bench"),
    ]
    L.update(build_advancements(tree))
    return L


def main():
    items = twins()
    for tier, new_id, base, name, parts, tanks in items:
        f2.assets(tier, new_id, base, parts)
        recipe(tier, new_id, base)
    ids = [i[1] for i in items]
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ids])
    write_lang(lang(items))
    print("trades chat 11: %d twins (%d Calloy, %d Compressed) written; pickaxe ids: %s" % (
        len(items), sum(1 for i in items if i[0] == "calloy"), sum(1 for i in items if i[0] == "compressed"),
        " ".join(mod(i) for i in ids + ["supercompressed_" + i[2] for i in items if i[0] == "compressed"])))


if __name__ == "__main__":
    main()
