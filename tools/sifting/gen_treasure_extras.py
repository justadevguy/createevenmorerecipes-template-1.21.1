#!/usr/bin/env python3
"""Sifting Industry chat 7: the Treasure Map (art, crafting, cache loot table, lang), the museum_pieces tag and the
treasure advancements. The finds are in treasure_table.py, the bench in machines_table.py, the cases in storage_table.py.

Usage (from the repo root): python3 tools/sifting/gen_treasure_extras.py
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g

PIECES = ["ammonite_fossil", "trilobite_fossil", "fern_fossil", "raptor_bone", "clay_idol", "old_coin", "silver_coin",
          "crown_coin", "rune_tablet", "crusted_relic", "map_corner"]


def entry(name, weight, low=1, high=1):
    e = {"type": "minecraft:item", "name": name, "weight": weight}
    if high > 1:
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}}]
    return e


def data():
    g.own_tag("item/museum_pieces", PIECES)
    g.save_texture("item/treasure_map", g.item_shape("tablet", (224, 200, 150), (180, 60, 40)))
    g.flat_item("treasure_map")
    g.shaped("crafting/treasure_map", ["SS", "SS"], {"S": "map_corner"}, "treasure_map")
    # no metal and nothing gated: emeralds, curiosities and the rarer finds
    g.write_json(g.DATA / "loot_table/treasure/map_cache.json", {"type": "minecraft:chest", "pools": [
        {"rolls": 3, "entries": [entry("minecraft:emerald", 6, 2, 6), entry(g.ref("old_coin"), 8, 2, 5),
                                 entry(g.ref("silver_coin"), 5, 1, 3), entry(g.ref("crusted_relic"), 8, 2, 4),
                                 entry("minecraft:name_tag", 2), entry("minecraft:saddle", 2),
                                 entry("minecraft:experience_bottle", 4, 3, 8)]},
        {"rolls": 1, "entries": [entry(g.ref("crown_coin"), 5), entry(g.ref("rune_tablet"), 2),
                                 entry(g.ref("raptor_bone"), 5), entry(g.ref("clay_idol"), 8)]}]})


def lang():
    entries = {"item.%s.treasure_map" % g.MOD: "Treasure Map"}
    entries.update(g.tooltip("item.%s.treasure_map" % g.MOD, "Leads to a buried cache.",
                             ("When used", "Points to the cache. Use it on the spot to dig it up.")))
    base = "%s.treasure_map." % g.MOD
    entries.update({base + "marked": "The map marks a spot %s blocks away.", base + "point": "The cache is %s blocks %s.",
                    base + "found": "You dug up the cache!"})
    for way in ("north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"):
        entries[base + way] = way.replace("_", "-")
    entries.update(g.info("treasure_map", "Four Map Corners make a Treasure Map. Using it marks a spot 80 to 240 blocks off and"
                   " tells you the way there. Use it again within 4 blocks of the spot to dig up the cache."))
    entries.update(g.advancement("workshop/treasure_map", "treasure_map", "workshop/appraisal_bench", "X Marks the Spot",
                                 "Piece together a Treasure Map"))
    entries.update(g.advancement("workshop/museum", "museum_case", "workshop/appraisal_bench", "Curator",
                                 "Make a Museum Case"))
    g.lang(entries)


data()
lang()
