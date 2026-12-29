#!/usr/bin/env python3
"""War Ruins III chat 3: the Colossus Beacon, the Demolition Charge, the War Sentry heads, their rewards and the field manual.

Run: python3 tools/ruins/gen_colossus.py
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


def fill(base, *bands):
    img = Image.new("RGBA", (16, 16), (*base, 255))
    for y, h, colour in bands:
        g.rect(img, 0, y, 16, y + h, colour)
    return img


def element(a, b, texture):
    return {"from": a, "to": b, "faces": {f: {"texture": "#" + texture} for f in ("north", "south", "east", "west", "up", "down")}}


def block(bid, textures, elements):
    refs = {k: "%s:block/%s" % (M, v) if ":" not in v else v for k, v in textures.items()}
    g.write_model("block/" + bid, {"parent": "minecraft:block/block", "textures": {**refs, "particle": next(iter(refs.values()))},
                                   "elements": elements})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % bid), {"variants": {"": {"model": "%s:block/%s" % (M, bid)}}})
    g.block_item(bid, "%s:block/%s" % (M, bid))
    g.loot(bid)
    g.tag("minecraft:block/mineable/pickaxe", [bid])


# ---- Models ---------------------------------------------------------------------------------------------------------
g.save_texture("block/colossus_beacon", fill((60, 62, 68), (1, 2, (255, 150, 30)), (13, 3, (36, 38, 42))))
block("colossus_beacon", {"beacon": "colossus_beacon", "base": "minecraft:block/polished_blackstone"}, [
    element([2, 0, 2], [14, 3, 14], "base"), element([6, 3, 6], [10, 11, 10], "beacon"), element([4, 11, 4], [12, 16, 12], "beacon")])
g.save_texture("block/assault_charge", fill((168, 44, 36), (3, 2, (232, 196, 60)), (11, 2, (232, 196, 60))))
block("assault_charge", {"charge": "assault_charge", "cap": "minecraft:block/iron_block"}, [
    element([2, 0, 4], [6, 12, 12], "charge"), element([6, 0, 4], [10, 14, 12], "charge"), element([10, 0, 4], [14, 12, 12], "charge"),
    element([1, 5, 3], [15, 7, 13], "cap")])

SENTRY = [element([x, 0, z], [x + 2, 6, z + 2], "metal") for x in (2, 12) for z in (2, 12)]
SENTRY += [element([3, 5, 3], [13, 7, 13], "metal"), element([4, 7, 5], [12, 14, 13], "body"), element([12, 8, 7], [15, 12, 11], "body")]
g.save_texture("block/flame_war_sentry", fill((150, 76, 36), (1, 1, (232, 140, 40)), (12, 2, (60, 30, 20))))
block("flame_war_sentry", {"body": "flame_war_sentry", "metal": "war_sentry_barrel"}, SENTRY + [
    element([6, 8, 1], [10, 12, 5], "metal"), element([5, 7, 0], [11, 13, 2], "body")])
g.save_texture("block/arc_war_sentry", fill((56, 92, 140), (1, 1, (110, 220, 240)), (12, 2, (24, 36, 60))))
block("arc_war_sentry", {"body": "arc_war_sentry", "metal": "war_sentry_barrel"}, SENTRY + [
    element([7, 9, 0], [9, 11, 5], "metal"), element([5, 7, 3], [11, 13, 4], "body"), element([6, 8, 1], [10, 12, 2], "body")])

# ---- Recipes (every one holds a Combustion Mechanism or an input that does) ----------------------------------------
g.shaped("crafting/arsenal/colossus_beacon", [" S ", "BHD", " M "],
         {"S": "war_sight", "B": "war_barrel", "H": "war_horn", "D": "war_drive", "M": BOOM}, "colossus_beacon")
g.shaped("crafting/arsenal/assault_charge", ["PTP", "TMT", "PTP"],
         {"P": STEEL, "T": "minecraft:tnt", "M": BOOM}, "assault_charge")
g.shapeless("crafting/arsenal/flame_war_sentry", ["war_sentry", "war_barrel", "minecraft:blaze_powder", BOOM], "flame_war_sentry")
g.shapeless("crafting/arsenal/arc_war_sentry", ["war_sentry", "arc_coil", BOOM], "arc_war_sentry")

# ---- Rewards: no ore, metal or gems ---------------------------------------------------------------------------------
SALVAGE = [(M + ":salvaged_gearbox", 1, 3, 3), (M + ":salvaged_gun_tube", 1, 2, 2), (M + ":salvaged_optic", 1, 2, 2)]


def pool(rolls, *entries):
    return {"rolls": rolls, "entries": [loot_entry(*e) for e in entries]}


REWARDS = {
    "colossus": [pool(4, ("emerald", 8, 20, 4), ("experience_bottle", 6, 14, 3), ("golden_apple", 1, 3, 2), ("book+enchant", 1, 1, 2),
                      (M + ":warforged_plate", 1, 2, 2))],
    "assault": [pool(5, ("emerald", 6, 16, 4), ("experience_bottle", 4, 10, 3), (M + ":field_dressing", 1, 3, 2),
                     (M + ":frag_charge", 1, 3, 2)), pool(3, *SALVAGE), pool(1, (M + ":assault_trophy", 1, 1, 1))],
}
for name, pools in REWARDS.items():
    g.write_json(g.DATA / ("loot_table/ruins/siege/%s.json" % name), {"type": "minecraft:chest", "pools": pools})

# ---- Field manual: a written book ----------------------------------------------------------------------------------
PAGES = [
    "Salvage comes from war machines you beat. Work it on a War Salvage Bench into barrels, drives and sights.",
    "Guns: the Field Cannon fires flat, the Field Mortar over walls. Load a shell by hand. Shells spare players and break nothing.",
    "A Walker Companion follows and fights. A Scout Drone marks enemies. Sneak-click to fold either one up.",
    "The Colossus Beacon calls a Colossus. Its armour turns blows while a weak point holds: both shoulder guns and the reactor on its back.",
    "Break the left gun to end its mortar, the right to end its beam, the reactor to stop it calling help.",
    "A Demolition Charge must be held for two and a half minutes. Machines next to it wear it down. Kill them first.",
]
keys, text = [], {}
for n, body in enumerate(PAGES):
    key = "%s.manual.%d" % (M, n + 1)
    text[key] = body
    keys.append({"raw": json.dumps({"translate": key})})
g.write_json(g.DATA / "recipe/crafting/arsenal/field_manual.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": M + ":salvaged_gearbox"}],
    "result": {"id": "minecraft:written_book", "count": 1, "components": {"minecraft:written_book_content": {
        "title": "War Machine Manual", "author": "A Legion Engineer", "pages": keys}}}})

# ---- Text -----------------------------------------------------------------------------------------------------------
BLOCKS = [
    ("colossus_beacon", "Colossus Beacon", "Calls the Colossus to fight you.",
     "Use it on open ground: two waves of machines march in, then the Colossus. Its body takes little damage while a weak point "
     "holds: shoot or strike its two shoulder guns and the reactor on its back. Nothing breaks blocks. One siege every 30 minutes."),
    ("assault_charge", "Demolition Charge", "Defend it until it blows.",
     "Place it and use it: war machines attack for 150 seconds. Half go for the charge, and each one within 3 blocks wears it "
     "down. If it lasts, it blows (breaking no blocks) and pays out salvage and a trophy. It is used up either way."),
    ("flame_war_sentry", "Flame War Sentry", "A War Sentry that sets its targets alight.",
     "Like the War Sentry. Each shot also sets the target and hostile mobs beside it on fire."),
    ("arc_war_sentry", "Arc War Sentry", "A War Sentry whose shots jump between mobs.",
     "Like the War Sentry. Each shot arcs on to two more hostile mobs within 6 blocks."),
]
for bid, name, tip, info in BLOCKS:
    text["block.%s.%s" % (M, bid)] = name
    text.update(g.info(bid, info))
    text.update(g.tooltip("block.%s.%s" % (M, bid), tip))
text.update({
    "%s.assault_charge.bar" % M: "Charge %s%% - %ss to go",
    "%s.assault_charge.lost" % M: "The charge is wrecked",
    "%s.colossus.left_gun" % M: "The Colossus loses its mortar!",
    "%s.colossus.right_gun" % M: "The Colossus loses its beam!",
    "%s.colossus.reactor" % M: "The reactor breaks: it can call no more help!",
})
g.lang(text)
