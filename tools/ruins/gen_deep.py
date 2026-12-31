#!/usr/bin/env python3
"""War Ruins IV chat 3: the Deep Charge, its reward and the second field manual.

Run: python3 tools/ruins/gen_deep.py
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tables"))
from gen_structures import loot_entry  # noqa: E402
from PIL import Image  # noqa: E402

M = "createevenmorerecipes"
STEEL, BOOM = "#createevenmorerecipes:gated/plates/steel", "combustion_mechanism"


def element(a, b, texture):
    return {"from": a, "to": b, "faces": {f: {"texture": "#" + texture} for f in ("north", "south", "east", "west", "up", "down")}}


img = Image.new("RGBA", (16, 16), (58, 62, 72, 255))
for y, h, colour in ((2, 2, (230, 150, 40)), (7, 2, (90, 220, 190)), (12, 2, (230, 150, 40))):
    g.rect(img, 0, y, 16, y + h, colour)
g.save_texture("block/deep_charge", img)
g.write_model("block/deep_charge", {"parent": "minecraft:block/block", "textures": {
    "charge": M + ":block/deep_charge", "cap": "minecraft:block/netherite_block", "particle": M + ":block/deep_charge"}, "elements": [
    element([3, 0, 3], [13, 9, 13], "charge"), element([2, 9, 2], [14, 11, 14], "cap"), element([6, 11, 6], [10, 16, 10], "charge")]})
g.write_json(g.ASSETS / "blockstates/deep_charge.json", {"variants": {"": {"model": M + ":block/deep_charge"}}})
g.block_item("deep_charge", M + ":block/deep_charge")
g.loot("deep_charge")
g.tag("minecraft:block/mineable/pickaxe", ["deep_charge"])

g.shaped("crafting/arsenal/deep_charge", ["PDP", "TMT", "PTP"],
         {"P": STEEL, "D": "war_drill", "T": "minecraft:tnt", "M": BOOM}, "deep_charge")

# ---- Reward: no ore, metal or gems ----------------------------------------------------------------------------------
SALVAGE = [(M + ":salvaged_drill_bit", 1, 3, 3), (M + ":salvaged_lamp", 1, 2, 2), (M + ":salvaged_canister", 1, 2, 2)]
g.write_json(g.DATA / "loot_table/ruins/siege/deep.json", {"type": "minecraft:chest", "pools": [
    {"rolls": n, "entries": [loot_entry(*e) for e in entries]} for n, entries in (
        (5, [("emerald", 8, 18, 4), ("experience_bottle", 6, 12, 3), (M + ":field_dressing", 1, 3, 2),
             (M + ":breaching_charge", 1, 3, 2), (M + ":command_map_scrap", 1, 1, 2)]),
        (3, SALVAGE), (1, [(M + ":deep_charge_trophy", 1, 1, 1)]))]})

# ---- Field manual ---------------------------------------------------------------------------------------------------
PAGES = [
    "The Legion went under. Seismic Listener, lamp and pick first. Salvage from its diggers goes on the War Salvage Bench.",
    "Tunnel Map Scraps turn up in the tunnels' War Chests and crates. Four make a Command Map. Read it to find the complex.",
    "The Deep Foundry, near the lava, is where the second digger stands half built.",
    "A Deep Charge only takes below ground. Hold it for 150 seconds against the diggers. Half of them go for the charge.",
    "The Borer: its hull shrugs off blows while any plate or the drill holds. Lose the drill and it cannot dig. Lose the engine and it calls no help.",
    "Step out of its marked rush, and when the roof shakes, keep moving.",
]
keys, text = [], {}
for n, body in enumerate(PAGES):
    key = "%s.deep_manual.%d" % (M, n + 1)
    text[key] = body
    keys.append({"raw": json.dumps({"translate": key})})
g.write_json(g.DATA / "recipe/crafting/arsenal/deep_manual.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": M + ":salvaged_drill_bit"}],
    "result": {"id": "minecraft:written_book", "count": 1, "components": {"minecraft:written_book_content": {
        "title": "War Underground", "author": "A Legion Sapper", "pages": keys}}}})

# War Ruins V chat 4: the third manual, on the war in the air
air = ["The Legion took to the sky. Build flak, nets and searchlights before you go looking for it.",
       "Flak Turrets and the Flak Cannon reach flyers. Net Rounds and the Harpoon Winch drag them down.",
       "Flight Map Scraps lie in airfields, flak towers, mooring masts and fallen airships. Four make a Flight Map to the flagship.",
       "The Leviathan's three engines hold it up. Each one you shoot out brings it lower. Break them all and your sword reaches it.",
       "Its port gondola strafes, its starboard gun shells, its bay bombs. Break them to quiet them. Step off marked rings.",
       "Its plating builds the Skyguard Turret and the Escort Drone. Its deck gun is yours to carry."]
pages = []
for n, body in enumerate(air):
    key = "%s.air_manual.%d" % (M, n + 1)
    text[key] = body
    pages.append({"raw": json.dumps({"translate": key})})
g.write_json(g.DATA / "recipe/crafting/arsenal/air_manual.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": M + ":salvaged_wingcloth"}],
    "result": {"id": "minecraft:written_book", "count": 1, "components": {"minecraft:written_book_content": {
        "title": "War in the Air", "author": "A Legion Aviator", "pages": pages}}}})

text["block.%s.deep_charge" % M] = "Deep Charge"
text.update(g.info("deep_charge", "Plant it below sea level or lower (y 32 and under) and use it: the Legion's diggers attack in waves "
                   "for 150 seconds, the Foreman among them. Half go for the charge and wear it down. If it lasts, it blows "
                   "(breaking no blocks) and pays out salvage, a map scrap and a trophy. One assault every 30 minutes."))
text.update(g.tooltip("block.%s.deep_charge" % M, "Defend it deep under ground until it blows."))
text["%s.deep_charge.shallow" % M] = "Too shallow: plant it at y 32 or lower"
g.lang(text)
