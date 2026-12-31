#!/usr/bin/env python3
"""Trades chat 12: collection advancements for the items no earlier chat's advancement asked for. Run after all other trades
generators (`python3 tools/trades/gen_trades_polish.py`); parents are advancements those write."""

from trades_common import build_advancements, write_lang

TREE = [
    ("sweet_blocks", "maple_sugar", "all", ["maple_sugar_block", "bagasse_block", "beeswax_block"], "task",
     "Sweet Storage", "Hold blocks of Maple Sugar, Bagasse and Beeswax."),
    ("odds_and_ends", "bone_fittings", "all", ["bone_inlay", "bristle_tuft", "fat_scrap"], "task",
     "Waste Not", "Hold Bone Inlay, a Bristle Tuft and a Fat Scrap."),
    ("brass_key", "locked_gate", "own", "brass_key", "task",
     "Under Lock and Key", "Hold a Brass Key."),
    ("wheel_stock", "shod_wheel", "all", ["wooden_wheel", "cart_wheel"], "task",
     "Spare Wheels", "Hold a Wooden Wheel and a Cart Wheel."),
    ("wall_hangings", "patterned_cloth", "all", ["tartan_rug", "damask_rug", "brocade_rug", "hanging_scroll"], "goal",
     "Furnished", "Hold the Tartan, Damask and Brocade Rugs and a Hanging Scroll."),
    ("temple_stone", "gargoyle", "all", ["stone_column", "stone_baluster", "carved_relief"], "goal",
     "Stonework", "Hold a Stone Column, a Stone Baluster and a Carved Relief."),
    ("outbuildings", "fodder", "all", ["feed_sack", "tool_rack", "hide_rack", "weir_stakes"], "goal",
     "Well Kept Yard", "Hold a Feed Sack, a Tool Rack, a Hide Rack and Weir Stakes."),
]


def main():
    write_lang(build_advancements(TREE))
    print("trades chat 12: %d collection advancements written" % len(TREE))


if __name__ == "__main__":
    main()
