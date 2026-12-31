"""War Ruins II chat 3: the three War Horns, War Banner, War Sentry and Grapnel Launcher (art, models, loot, recipes, text),
the siege reward tables and the war journals. Run after editing: python3 tools/ruins/gen_sieges.py. Java: src/.../ruins/."""
import json
import sys
from pathlib import Path

from PIL import Image

sys.path[:0] = [str(Path(__file__).resolve().parents[1]), str(Path(__file__).resolve().parents[1] / "tables")]
import genlib as g
from gen_structures import loot_entry

M = g.MOD


def fill(base, *rows):
    img = Image.new("RGBA", (16, 16), base + (255,))
    for y, height, colour in rows:
        g.rect(img, 0, y, 16, y + height, colour)
    return img


def element(a, b, texture):
    return {"from": a, "to": b, "faces": {f: {"texture": "#" + texture} for f in ("north", "south", "east", "west", "up", "down")}}


def block(bid, textures, elements, tool="pickaxe"):
    refs = {k: "%s:block/%s" % (M, v) if ":" not in v else v for k, v in textures.items()}
    g.write_model("block/" + bid, {"parent": "minecraft:block/block", "textures": {**refs, "particle": next(iter(refs.values()))},
                                   "elements": elements})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % bid), {"variants": {"": {"model": "%s:block/%s" % (M, bid)}}})
    g.block_item(bid, "%s:block/%s" % (M, bid))
    g.loot(bid)
    g.tag("minecraft:block/mineable/" + tool, [bid])


# ---- Models ---------------------------------------------------------------------------------------------------------
for horn, colour in (("war_horn", (184, 112, 70)), ("siege_horn", (212, 168, 64)), ("doom_horn", (150, 44, 40))):
    g.save_texture("block/" + horn, fill(colour, (1, 2, g.shade(colour, 1.3)), (13, 3, g.shade(colour, 0.65))))
    block(horn, {"horn": horn, "post": "minecraft:block/stripped_dark_oak_log"}, [
        element([3, 0, 3], [13, 2, 13], "post"), element([7, 2, 7], [9, 9, 9], "post"), element([6, 8, 6], [10, 12, 12], "horn"),
        element([5, 8, 3], [11, 13, 6], "horn"), element([4, 7, 0], [12, 15, 3], "horn"), element([7, 9, 12], [9, 11, 15], "horn")])

banner = fill((150, 36, 34), (0, 2, (216, 176, 64)), (13, 1, (216, 176, 64)))
g.rect(banner, 6, 4, 10, 11, (216, 176, 64))
g.rect(banner, 4, 6, 12, 8, (216, 176, 64))
g.save_texture("block/war_banner", banner)
block("war_banner", {"cloth": "war_banner", "pole": "minecraft:block/stripped_spruce_log"}, [
    element([7, 0, 7], [9, 16, 9], "pole"), element([2, 14, 6], [14, 15, 7], "pole"), element([3, 3, 6], [13, 14, 7], "cloth")], "axe")

g.save_texture("block/war_sentry", fill((88, 96, 84), (1, 1, (130, 138, 122)), (12, 2, (52, 56, 48))))
g.save_texture("block/war_sentry_barrel", fill((46, 48, 54), (2, 2, (96, 100, 110))))
block("war_sentry", {"body": "war_sentry", "metal": "war_sentry_barrel"}, [
    element([2, 0, 2], [4, 6, 4], "metal"), element([12, 0, 2], [14, 6, 4], "metal"), element([2, 0, 12], [4, 6, 14], "metal"),
    element([12, 0, 12], [14, 6, 14], "metal"), element([3, 5, 3], [13, 7, 13], "metal"), element([4, 7, 5], [12, 14, 13], "body"),
    element([6, 9, 0], [7, 11, 5], "metal"), element([9, 9, 0], [10, 11, 5], "metal"), element([12, 8, 7], [15, 12, 11], "body")])

grapnel = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for i in range(7):  # barrel and grip
    g.rect(grapnel, 3 + i, 12 - i, 6 + i, 14 - i, (96, 100, 112))
g.rect(grapnel, 4, 13, 6, 16, (110, 74, 44))
for x, y in ((11, 4), (12, 3), (13, 2), (10, 1), (11, 1), (12, 1), (14, 3), (14, 4), (14, 5)):  # hook
    g.rect(grapnel, x, y, x + 1, y + 1, (206, 212, 222))
g.save_texture("item/grapnel_launcher", grapnel)
g.write_json(g.ASSETS / "models/item/grapnel_launcher.json",
             {"parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/grapnel_launcher" % M}})

# ---- Recipes (every one holds a Fire or Combustion Mechanism, or a horn that does) ---------------------------------
FIRE, BOOM = "fire_mechanism", "combustion_mechanism"
g.shaped("crafting/ruins/war_horn", [" CC", "PMC", "P  "], {"C": "#c:ingots/copper", "P": "#minecraft:planks", "M": FIRE}, "war_horn")
g.shaped("crafting/ruins/siege_horn", ["III", "IHI", " M "], {"I": "legion_insignia", "H": "war_horn", "M": FIRE}, "siege_horn")
g.shaped("crafting/ruins/doom_horn", ["III", "IHI", "IMI"], {"I": "legion_insignia", "H": "siege_horn", "M": BOOM}, "doom_horn")
g.shaped("crafting/ruins/war_banner", ["SWW", "SWW", "SMI"],
         {"S": "minecraft:stick", "W": "minecraft:red_wool", "M": FIRE, "I": "legion_insignia"}, "war_banner")
g.shaped("crafting/ruins/war_sentry", [" P ", "PMP", "IFI"],
         {"P": "#c:plates/iron", "M": "create:precision_mechanism", "I": "#c:ingots/iron", "F": FIRE}, "war_sentry")
g.shaped("crafting/ruins/grapnel_launcher", ["  H", " C ", "AF "],
         {"H": "minecraft:tripwire_hook", "C": "minecraft:chain", "A": "create:andesite_alloy", "F": FIRE}, "grapnel_launcher",
         category="equipment")

# ---- Siege rewards: no ore, metal or gems; the insignia buys the next horn ------------------------------------------


def pool(rolls, *entries, chance=1):
    out = {"rolls": rolls, "entries": [loot_entry(*e) for e in entries]}
    if chance < 1:
        out["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return out


def journal_pool(chance):
    out = {"rolls": 1, "entries": [{"type": "minecraft:loot_table", "value": M + ":ruins/war_journal"}]}
    if chance < 1:
        out["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return out


def always(item, low=1, high=1):
    return pool(1, (item, low, high, 1))


INSIGNIA, KEY = M + ":legion_insignia", M + ":war_chest_key"
SUPPLIES = [("tacz:ammo@9mm", 16, 32, 4), (M + ":field_dressing", 1, 3, 4), (M + ":frag_charge", 1, 3, 3),
            (M + ":rally_flask", 1, 1, 2)]
SALVAGE = [(M + ":salvaged_gearbox", 1, 2, 3), (M + ":salvaged_gun_tube", 1, 1, 2), (M + ":salvaged_optic", 1, 1, 2)]
REWARDS = {
    "skirmish": [pool(3, ("emerald", 3, 8, 6), ("experience_bottle", 2, 5, 4), *SUPPLIES), always(INSIGNIA, 2, 3),
                 always(M + ":skirmish_trophy"), journal_pool(0.5), pool(1, *SALVAGE, chance=0.6)],
    "siege": [pool(5, ("emerald", 6, 14, 6), ("experience_bottle", 4, 10, 5), ("golden_apple", 1, 2, 3),
                   ("tacz:ammo@308", 16, 32, 4), ("book+enchant", 1, 1, 4), *SUPPLIES), always(INSIGNIA, 3, 5), always(KEY),
              always(M + ":siege_trophy"), journal_pool(1), pool(2, *SALVAGE)],
    "great": [pool(7, ("emerald", 10, 24, 6), ("experience_bottle", 8, 16, 5), ("golden_apple", 2, 4, 4),
                   ("book+enchant", 1, 2, 6), (M + ":warforged_plate", 1, 2, 5), ("enchanted_golden_apple", 1, 1, 1),
                   ("totem_of_undying", 1, 1, 1), *SUPPLIES), always(INSIGNIA, 4, 6), always(KEY, 2, 2),
              always(M + ":great_siege_trophy"), pool(3, *SALVAGE), pool(1, (M + ":warlord_sigil", 1, 1, 1), chance=0.35), journal_pool(1)],
}
for name, pools in REWARDS.items():
    g.write_json(g.DATA / ("loot_table/ruins/siege/%s.json" % name), {"type": "minecraft:chest", "pools": pools})

# ---- War journals: written books, found in siege spoils and the battlefields' war chests ----------------------------
JOURNALS = [
    ("Recruit's Diary", "A Legion Recruit",
     ["They told us the war was over. The sergeant laughed and handed me a rifle.", "Marksmen train by the wall. They say: close the gap and they are helpless."]),
    ("Gunner's Log", "Mortar Crew Three",
     ["The red ring shows where the shell lands. We count one and a half. Smart men move.", "Nothing reaches under a roof. Do not tell the enemy."]),
    ("Engineer's Notes", "Walker Yard",
     ["The walker shrugs off fire from the front. The core at its back is bare. I told them twice.", "The turret turns slowly. Circle it."]),
    ("Quartermaster's Ledger", "Quartermaster Hale",
     ["The alarm bells feed every post. Break one and no help comes.", "Keep the ammo dumps apart. One spark takes them all."]),
    ("The Warlord's Orders", "The Warlord",
     ["There was no surrender. There will be none.", "If they sound their horns at home, answer. Break nothing. Take everything that stands up."]),
]
text, books = {}, []
for n, (title, author, pages) in enumerate(JOURNALS):
    keys = []
    for p, body in enumerate(pages):
        key = "%s.journal.%d.%d" % (M, n + 1, p + 1)
        text[key] = body
        keys.append({"raw": json.dumps({"translate": key})})
    books.append({"type": "minecraft:item", "name": "minecraft:written_book", "functions": [
        {"function": "minecraft:set_components",
         "components": {"minecraft:written_book_content": {"title": title, "author": author, "pages": keys}}}]})
g.write_json(g.DATA / "loot_table/ruins/war_journal.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": books}]})

# ---- Text -------------------------------------------------------------------------------------------------------------
HORN = ("Blow it to call a %s on the spot: attackers arrive 18 to 26 blocks out on open ground and march on the horn. They break "
        "no blocks. Win for the %s spoils. The siege is called off on Peaceful or if everyone is gone for half a minute. You can "
        "call one siege every 30 minutes.")
BLOCKS = [
    ("war_horn", "War Horn", "Calls a small Iron Legion assault.", HORN % ("skirmish of three waves", "Skirmish")),
    ("siege_horn", "Siege Horn", "Calls a full Iron Legion siege.", HORN % ("siege of four waves", "Siege")),
    ("doom_horn", "Doom Horn", "Calls a great siege, with a Walker and a Marshal.",
     HORN % ("great siege of five waves, ending in a Siege Walker and an Iron Marshal", "Great Siege")),
    ("war_banner", "War Banner", "Players and tamed animals near it hit harder and take less.",
     "Plant it: players and tamed animals within 12 blocks get Strength and Resistance."),
    ("war_sentry", "War Sentry", "Shoots hostile mobs with the TaCZ rounds you give it.",
     "Put TaCZ rounds in by hand, hopper or funnel. It shoots the nearest hostile mob it can see within 20 blocks, twice a second: "
     "5 damage for pistol and light rifle rounds, 8 for .308, 7.62 and shells, 12 for the heaviest. No rockets or grenades. A "
     "redstone signal holds its fire. Its kills give no player drops or experience."),
]
for bid, name, tip, info in BLOCKS:
    text["block.%s.%s" % (M, bid)] = name
    text.update(g.info(bid, info))
    text.update(g.tooltip("block.%s.%s" % (M, bid), tip))
text.update(g.info("grapnel_launcher", "Hold use to fire a hook at a block up to 32 blocks away and reel yourself to it. Falls while "
                   "reeling do no harm."))
text.update(g.tooltip("item.%s.grapnel_launcher" % M, "Reels you to the block you aim at.", ("When held used", "Pulls you in.")))
text.update({"item.%s.grapnel_launcher" % M: "Grapnel Launcher", "%s.device.part.ammo" % M: "Ammunition",
             "%s.war_horn.spent" % M: "Your lungs need %s more min before another siege"})
for bid, info in (("legion_insignia", "Taken from the attackers of a siege you called. Makes the bigger War Horns, the War Banner "
                                      "and Officer's armor."),
                  ("warlord_sigil", "The Warlord's seal. Also sometimes among the spoils of a great siege. Makes the Warlord Hammer."),
                  ("skirmish_trophy", "Won by holding a skirmish. It cannot be crafted."),
                  ("siege_trophy", "Won by holding a siege. It cannot be crafted."),
                  ("great_siege_trophy", "Won by holding a great siege. It cannot be crafted.")):
    text.update(g.info(bid, info))
g.lang(text)
