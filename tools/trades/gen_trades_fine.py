#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 8 (precision and music): five Workshop-base benches - the Brass Lens Grinder (Loupe,
Spyglass, Brass Mirror), the Roll Punch (Blank Music Rolls and six tunes; Andesite), the Brass Locksmith's Bench (Brass Key, Padlock,
Locked Gate), the Brass Luthier's Bench (Panpipes, Lute, Hand Chimes) and the Bookbinder's Bench (Book, Bound Journal, Account Ledger;
Andesite) - and three machines that are not benches: the Brass Barrel Organ (kinetic, plays the rolls), the Brass Heliograph (sunlight
redstone link) and the Locked Gate (a door that needs a bound key). Also the crafting recipes.
The plan's Cam Sequencer already exists (Revolution), so its Brass slot became the Luthier's Bench.
Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit
what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_fine.py   (after gen_trades_crafts.py and the earlier trades generators)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/fine/Finecraft.java` and the block entity classes:
change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, mod, write_lang)  # noqa: E402
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block, canvas, put, save, shade  # noqa: E402
from gen_trades_crafts import bench, legs, line, plinth, shaped, tex, walls  # noqa: E402
from gen_trades_water import shaft_block  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, LUTHIER_STRESS, ORGAN_STRESS = 4, 2, 3          # SU per RPM (Finecraft)
# Barrel Organ (BarrelOrganBlockEntity): one note every STEP_BASE / RPM ticks (at least MIN_STEP)
ORGAN_STEP_BASE, ORGAN_MIN_STEP = 160, 2
# Heliograph (HeliographBlock): reach in blocks, seconds between checks
HELIO_RANGE, HELIO_CHECK = 24, 20
# Instruments (InstrumentItem): two octaves, cooldown in ticks; Loupe cooldown
INSTR_NOTES, INSTR_COOLDOWN, LOUPE_COOLDOWN = 24, 4, 10
# The six tunes (OrganTunes.NAMES, same order) and the item that punches each into a Blank Music Roll
TUNES = [("march", "minecraft:redstone", "March"), ("waltz", "minecraft:gold_nugget", "Waltz"),
         ("lullaby", "minecraft:amethyst_shard", "Lullaby"), ("hymn", "minecraft:lapis_lazuli", "Hymn"),
         ("jig", "minecraft:iron_nugget", "Jig"), ("ballad", "minecraft:bone_meal", "Ballad")]
TUNE_COLOURS = [(200, 40, 40), (230, 190, 50), (160, 100, 220), (50, 80, 200), (200, 200, 200), (230, 230, 210)]

# id -> (inputs [(item, count)], [(result id, count)], water mB, ticks)
LENS = {
    "loupe": ([("minecraft:glass_pane", 1), ("create:brass_sheet", 1), ("minecraft:stick", 1)], [("loupe", 1)], 0, 80),
    "spyglass": ([("optic_lens", 2), ("create:brass_sheet", 2), ("leather_strap", 1)], [("minecraft:spyglass", 1)], 0, 120),
    "brass_mirror": ([("minecraft:glass_pane", 1), ("create:brass_sheet", 2), ("create:brass_nugget", 1)], [("brass_mirror", 1)], 0, 100),
}
ROLLS = {"blank_roll": ([("parchment", 2), ("minecraft:stick", 1)], [("blank_music_roll", 2)], 0, 60)}
for _n, _marker, _t in TUNES:
    ROLLS["roll_" + _n] = ([("blank_music_roll", 1), (_marker, 1)], [("music_roll_" + _n, 1)], 0, 80)
LOCK = {
    "brass_key": ([("create:brass_ingot", 1), ("minecraft:iron_nugget", 2)], [("brass_key", 2)], 0, 80),
    "padlock": ([("create:brass_sheet", 2), ("#c:plates/iron", 1), ("create:brass_nugget", 1)], [("padlock", 1)], 0, 100),
    "locked_gate": ([("padlock", 1), ("minecraft:iron_bars", 4)], [("locked_gate", 1)], 0, 120),
}
LUTHERY = {
    "panpipes": ([("minecraft:bamboo", 5), ("minecraft:string", 1), ("create:brass_nugget", 1)], [("panpipes", 1)], 0, 80),
    "lute": ([("#minecraft:planks", 3), ("minecraft:string", 3), ("create:brass_nugget", 1)], [("lute", 1)], 0, 120),
    "hand_chimes": ([("create:brass_nugget", 4), ("minecraft:string", 1), ("minecraft:stick", 1)], [("hand_chimes", 1)], 0, 100),
}
BOOKS = {
    "book": ([("parchment", 3), ("leather_strap", 1), ("minecraft:string", 1)], [("minecraft:book", 1)], 0, 60),
    "bound_journal": ([("minecraft:book", 1), ("quill", 1), ("ink_pot", 1)], [("bound_journal", 1)], 0, 100),
    "account_ledger": ([("bound_journal", 1), ("minecraft:iron_nugget", 2), ("parchment", 2)], [("account_ledger", 1)], 0, 120),
}

ITEMS = (["loupe", "brass_mirror", "blank_music_roll"] + ["music_roll_" + t[0] for t in TUNES] +
         ["brass_key", "padlock", "panpipes", "lute", "hand_chimes", "bound_journal", "account_ledger"])
MACHINES = ["lens_grinder", "roll_punch", "locksmiths_bench", "luthiers_bench", "bookbinders_bench"]
OTHERS = ["barrel_organ", "heliograph", "locked_gate"]

# ---- Pixel art -------------------------------------------------------------------------------------------------------------

BRASS, BRASS_LIGHT, IRON, WOOD, PAPER, LEATHER = (205, 160, 60), (240, 205, 110), (150, 150, 158), (130, 90, 55), (230, 212, 164), (120, 78, 48)
GLASS = (190, 225, 235)


def rect(img, x0, y0, x1, y1, colour):
    put(img, [(x, y) for y in range(y0, y1 + 1) for x in range(x0, x1 + 1)], colour)


def loupe_item():
    img = canvas()
    for a in range(0, 360, 20):                           # brass ring around the lens
        import math
        put(img, [(round(6 + 4.2 * math.cos(math.radians(a))), round(6 + 4.2 * math.sin(math.radians(a))))], BRASS)
    for y in range(3, 10):
        for x in range(3, 10):
            if (x - 6) ** 2 + (y - 6) ** 2 <= 11:
                put(img, [(x, y)], GLASS)
    put(img, [(4, 4), (5, 4)], (250, 255, 255))
    line(img, (9, 9), (14, 14), WOOD)
    line(img, (10, 9), (14, 13), shade(WOOD, 1.2))
    return img


def mirror_item():
    img = canvas()
    rect(img, 3, 2, 12, 13, BRASS)
    rect(img, 4, 3, 11, 12, (214, 232, 240))
    line(img, (5, 10), (9, 4), (250, 255, 255))
    line(img, (6, 11), (10, 5), (240, 250, 255))
    rect(img, 6, 14, 9, 14, shade(BRASS, 0.7))
    return img


def roll_item(colour=None):
    img = canvas()
    rect(img, 3, 4, 12, 12, PAPER)
    rect(img, 3, 4, 4, 12, shade(PAPER, 0.82))
    rect(img, 11, 4, 12, 12, shade(PAPER, 0.82))
    put(img, [(3, 3), (4, 3), (11, 3), (12, 3), (3, 13), (4, 13), (11, 13), (12, 13)], shade(PAPER, 0.65))
    if colour:
        rnd = random.Random(sum(colour))
        for x in range(5, 11):
            put(img, [(x, rnd.choice((6, 7, 9, 10)))], colour)
    else:
        for y in (6, 8, 10):
            put(img, [(x, y) for x in range(5, 11)], shade(PAPER, 0.92))
    return img


def key_item():
    img = canvas()
    for p in ((2, 2), (3, 2), (4, 2), (2, 3), (4, 3), (2, 4), (3, 4), (4, 4)):
        put(img, [p], BRASS_LIGHT)
    line(img, (5, 5), (12, 12), BRASS)
    line(img, (6, 5), (13, 12), shade(BRASS, 0.8))
    put(img, [(10, 13), (11, 13), (12, 14), (13, 14)], BRASS)
    return img


def padlock_item():
    img = canvas()
    for p in ((5, 2), (6, 1), (7, 1), (8, 1), (9, 1), (10, 2), (5, 3), (5, 4), (5, 5), (10, 3), (10, 4), (10, 5)):
        put(img, [p], IRON)
    rect(img, 3, 6, 12, 14, BRASS)
    rect(img, 3, 6, 12, 7, BRASS_LIGHT)
    rect(img, 7, 9, 8, 12, (40, 30, 20))
    return img


def panpipes_item():
    img = canvas()
    cane = (176, 192, 84)
    for k, h in enumerate((11, 9, 8, 6, 5)):
        x = 1 + k * 3
        rect(img, x, 14 - h, x + 1, 13, cane)
        put(img, [(x, 14 - h), (x + 1, 14 - h)], (60, 50, 20))
    rect(img, 1, 8, 14, 9, (150, 90, 55))
    return img


def lute_item():
    img = canvas()
    import math
    for y in range(7, 15):
        for x in range(2, 10):
            if ((x - 5.5) / 3.6) ** 2 + ((y - 10.5) / 3.9) ** 2 <= 1:
                put(img, [(x, y)], (180, 120, 66) if x + y < 15 else (150, 96, 52))
    put(img, [(5, 10), (6, 10), (5, 11), (6, 11)], (40, 28, 18))
    line(img, (8, 8), (13, 2), (96, 64, 40))
    line(img, (9, 8), (14, 3), (96, 64, 40))
    put(img, [(13, 1), (14, 1), (14, 2)], (60, 40, 25))
    line(img, (6, 9), (12, 3), (240, 240, 230))
    return img


def chimes_item():
    img = canvas()
    rect(img, 3, 1, 12, 2, WOOD)
    for k, length in enumerate((10, 8, 11, 7)):
        x = 3 + k * 3
        put(img, [(x, 3)], (220, 220, 220))
        rect(img, x, 4, x + 1, 3 + length, BRASS if k % 2 == 0 else BRASS_LIGHT)
    return img


def journal_item():
    img = canvas()
    rect(img, 4, 2, 12, 14, LEATHER)
    rect(img, 4, 2, 5, 14, shade(LEATHER, 0.7))
    rect(img, 11, 3, 12, 13, PAPER)
    rect(img, 7, 5, 10, 8, BRASS)
    put(img, [(8, 6), (9, 6)], shade(BRASS, 0.6))
    rect(img, 6, 12, 10, 12, shade(LEATHER, 1.25))
    return img


def ledger_item():
    img = canvas()
    rect(img, 3, 2, 13, 14, (40, 40, 46))
    rect(img, 3, 2, 5, 14, (40, 96, 60))
    rect(img, 3, 2, 13, 3, (40, 96, 60))
    rect(img, 3, 13, 13, 14, (40, 96, 60))
    rect(img, 7, 5, 11, 7, BRASS_LIGHT)
    rect(img, 7, 9, 11, 9, (200, 200, 190))
    rect(img, 7, 11, 11, 11, (200, 200, 190))
    return img


def textures():
    save("item/trades/loupe", loupe_item())
    save("item/trades/brass_mirror", mirror_item())
    save("item/trades/blank_music_roll", roll_item())
    for (name, _m, _t), colour in zip(TUNES, TUNE_COLOURS):
        save("item/trades/music_roll_" + name, roll_item(colour))
    save("item/trades/brass_key", key_item())
    save("item/trades/padlock", padlock_item())
    save("item/trades/panpipes", panpipes_item())
    save("item/trades/lute", lute_item())
    save("item/trades/hand_chimes", chimes_item())
    save("item/trades/bound_journal", journal_item())
    save("item/trades/account_ledger", ledger_item())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})


def organ_assets():
    """The Barrel Organ: a horizontal barrel on feet with hoops, five pipes on top and collars where the shaft goes through."""
    els = [box([3, 3, 2], [13, 11, 14], "#wood", name="barrel"), box([2.5, 2.5, 4], [13.5, 11.5, 5.5], "#iron", name="hoop_a"),
           box([2.5, 2.5, 10.5], [13.5, 11.5, 12], "#iron", name="hoop_b"), box([2, 0, 3], [4, 3, 13], "#wood", name="foot_w"),
           box([12, 0, 3], [14, 3, 13], "#wood", name="foot_e"), box([6, 6, 0], [10, 10, 2], "#casing", name="collar_n"),
           box([6, 6, 14], [10, 10, 16], "#casing", name="collar_s")]
    for k, h in enumerate((5, 4, 3, 4, 5)):                 # organ pipes standing on the barrel
        els.append(box([3 + k * 2, 11, 6], [4.5 + k * 2, 11 + h, 8], "#pipe", name="pipe_%d" % k))
    shaft_block("barrel_organ", els, {"wood": "minecraft:block/spruce_planks", "iron": "minecraft:block/iron_block",
                                      "casing": "create:block/brass_casing", "pipe": "minecraft:block/gold_block",
                                      "particle": "minecraft:block/spruce_planks"})


def heliograph_assets():
    """The Heliograph (facing north: the mirror looks north): a post on a brass foot with a round mirror in a brass frame; the lens
    glows while it sends or receives."""
    keys = {"iron": "minecraft:block/iron_block", "brass": "create:block/brass_casing", "particle": "create:block/brass_casing"}
    for state, lens in (("off", "minecraft:block/light_gray_stained_glass"), ("lit", "minecraft:block/yellow_concrete")):
        els = [box([4, 0, 4], [12, 2, 12], "#brass", name="foot"), box([7, 2, 7], [9, 9, 9], "#iron", name="post"),
               box([3, 9, 6.5], [13, 15, 8], "#brass", name="frame"), box([6.5, 8, 5.5], [9.5, 9, 7], "#iron", name="hinge"),
               box([4, 10, 5.75], [12, 14, 6.5], "#iron", name="silvering"),
               box([4, 10, 5], [12, 14, 5.75], "#lens", name="mirror")]  # the see-through part last
        dec.model("block/heliograph_" + state, {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                                                "textures": {**keys, "lens": lens}, "elements": els})
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for sending in ("false", "true"):
            for receiving in ("false", "true"):
                v = {"model": dec.mdl("heliograph_" + ("lit" if "true" in (sending, receiving) else "off"))}
                if rot:
                    v["y"] = rot
                variants["facing=%s,receiving=%s,sending=%s" % (facing, receiving, sending)] = v
    dec.blockstate("heliograph", {"variants": variants})
    dec.item_model("heliograph", dec.mdl("heliograph_off"))
    dec.loot("heliograph")


def gate_assets():
    """The Locked Gate (axis x, 4 pixels thick in Z): two rails and bars with a brass lock plate; open it is two posts."""
    tex_keys = {"iron": "minecraft:block/iron_block", "brass": "create:block/brass_casing", "particle": "minecraft:block/iron_block"}
    closed = [box([0, 0, 6], [16, 2, 10], "#iron", name="rail_bottom"), box([0, 14, 6], [16, 16, 10], "#iron", name="rail_top"),
              box([0, 2, 6], [2, 14, 10], "#iron", name="post_w"), box([14, 2, 6], [16, 14, 10], "#iron", name="post_e"),
              box([6, 5, 5], [10, 10, 6], "#brass", name="lock"), box([7, 10, 5], [9, 12, 6], "#iron", name="shackle")]
    for k, x in enumerate((3.5, 6.5, 9.5, 12)):
        closed.append(box([x, 2, 7], [x + 1, 14, 9], "#iron", name="bar_%d" % k))
    opened = [box([0, 0, 6], [2, 16, 10], "#iron", name="post_w"), box([14, 0, 6], [16, 16, 10], "#iron", name="post_e"),
              box([2, 5, 2], [4, 10, 6], "#brass", name="lock"), box([2, 0, 4], [3, 16, 6], "#iron", name="leaf_a"),
              box([13, 0, 4], [14, 16, 6], "#iron", name="leaf_b")]
    dec.model("block/locked_gate", {"parent": "minecraft:block/block", "textures": tex_keys, "elements": closed})
    dec.model("block/locked_gate_open", {"parent": "minecraft:block/block", "textures": tex_keys, "elements": opened})
    variants = {}
    for axis, rot in (("x", 0), ("z", 90)):
        for state, name in (("false", "locked_gate"), ("true", "locked_gate_open")):
            v = {"model": dec.mdl(name)}
            if rot:
                v["y"] = rot
            variants["axis=%s,open=%s" % (axis, state)] = v
    dec.blockstate("locked_gate", {"variants": variants})
    dec.item_model("locked_gate", dec.mdl("locked_gate"))
    dec.loot("locked_gate")


def decor_assets():
    organ_assets()
    heliograph_assets()
    gate_assets()
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def lens_frame():
    return [plinth()] + legs(8, "log") + [box([0, 8, 0], [16, 10, 16], "#wood", name="top"), box([2, 10, 2], [14, 12, 14], "#stone", name="bed"),
                                          box([5, 12, 5], [11, 13, 11], "#glass", name="blank"), box([1, 10, 13], [6, 14, 15], "#brass", name="tray"),
                                          box([11, 10, 1], [15, 15, 5], "#iron", name="lamp")]


def lens_disc():
    return [tan.shaft([6, 3, 6], [10, 12, 10]), box([3, 11.5, 3], [13, 12.5, 13], "#grind", name="disc")]


def punch_frame():
    return [plinth()] + legs(7, "log") + [box([0, 7, 0], [16, 9, 16], "#wood", name="top"), box([2, 9, 10], [14, 12, 13], "#paper", name="roll"),
                                          box([1, 9, 9], [2, 13, 14], "#log", name="spool_w"), box([14, 9, 9], [15, 13, 14], "#log", name="spool_e"),
                                          box([5, 9, 2], [11, 11, 6], "#iron", name="die")]


def punch_drum():
    return [tan.shaft([6, 3, 6], [10, 13, 10]), box([3, 9, 3], [13, 12, 8], "#iron", name="drum"), box([5, 12, 4], [6, 14, 5], "#iron", name="pin_a"),
            box([9, 12, 6], [10, 14, 7], "#iron", name="pin_b")]


def lock_frame():
    return [plinth()] + legs(8, "log") + [box([0, 8, 0], [16, 10, 16], "#wood", name="top"), box([10, 10, 3], [14, 14, 8], "#iron", name="vice"),
                                          box([2, 10, 6], [9, 11, 8], "#gold", name="blank"), box([1, 4, 1], [15, 8, 15], "#brass", name="drawer"),
                                          box([6, 5, 15], [10, 7, 16], "#iron", name="knob")]


def lock_cam():
    return [tan.shaft([6, 3, 6], [10, 14, 10]), box([4, 10, 4], [12, 12, 12], "#iron", name="cam_a"), box([5.5, 12, 5.5], [10.5, 14, 10.5], "#brass", name="cam_b")]


def luthier_frame():
    return [plinth()] + legs(6, "log") + [box([0, 6, 0], [16, 8, 16], "#wood", name="top"), box([3, 8, 3], [13, 11, 13], "#dark", name="body"),
                                          box([6.5, 11, 1], [9.5, 15, 5], "#dark", name="neck"), box([7.5, 11, 5], [8.5, 12, 11], "#cloth", name="strings"),
                                          box([1, 8, 12], [4, 12, 15], "#brass", name="pegbox")]


def luthier_peg():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([3, 13, 7.5], [13, 14, 8.5], "#brass", name="peg_bar"),
            box([2, 12.5, 7], [4, 14.5, 9], "#iron", name="knob_a"), box([12, 12.5, 7], [14, 14.5, 9], "#iron", name="knob_b")]


def book_frame():
    return [plinth()] + legs(7, "log") + [box([0, 7, 0], [16, 9, 16], "#wood", name="top"), box([2, 9, 2], [10, 12, 14], "#paper", name="stack"),
                                          box([10, 9, 3], [14, 13, 6], "#dark", name="cover_a"), box([10, 9, 8], [14, 11, 13], "#ink", name="cover_b"),
                                          box([1, 9, 1], [3, 14, 3], "#iron", name="screw_post")]


def book_press():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([1, 12, 1], [11, 14, 15], "#dark", name="plate")]


def machines():
    brass = {"casing": "create:block/brass_casing"}
    tan.machine("lens_grinder", tex("birch_planks", "stripped_birch_log", brass), lens_frame(), ("casing", "wood", "log", "stone", "glass", "brass", "iron"),
                "disc", lens_disc(), ("axis", "axis_top", "grind"), clear="glass")
    tan.machine("roll_punch", tex("oak_planks", "stripped_oak_log"), punch_frame(), ("casing", "wood", "log", "paper", "iron"),
                "drum", punch_drum(), ("axis", "axis_top", "iron"))
    tan.machine("locksmiths_bench", tex("spruce_planks", "stripped_spruce_log", brass), lock_frame(), ("casing", "wood", "log", "iron", "gold", "brass"),
                "cam", lock_cam(), ("axis", "axis_top", "iron", "brass"))
    tan.machine("luthiers_bench", tex("dark_oak_planks", "stripped_dark_oak_log", brass), luthier_frame(),
                ("casing", "wood", "log", "dark", "cloth", "brass"), "peg", luthier_peg(), ("axis", "axis_top", "brass", "iron"))
    tan.machine("bookbinders_bench", tex("spruce_planks", "stripped_spruce_log"), book_frame(), ("casing", "wood", "log", "paper", "dark", "ink", "iron"),
                "press", book_press(), ("axis", "axis_top", "dark"))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES] + [mod("heliograph"), mod("locked_gate")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("barrel_organ")])


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("roll_punch", "minecraft:note_block"), ("bookbinders_bench", "minecraft:lectern")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)
    # The Brass tier: Create's Precision Mechanism + brass plates + a Brass Casing (no Bronze, no Thermal Mechanism)
    brass = {"B": "#c:plates/brass", "M": "create:precision_mechanism", "S": "create:shaft", "C": "create:brass_casing"}
    for machine, x in (("lens_grinder", "minecraft:grindstone"), ("locksmiths_bench", "minecraft:tripwire_hook"),
                       ("luthiers_bench", "minecraft:bamboo"), ("barrel_organ", "minecraft:jukebox")):
        shaped(machine, ["BMB", "SXS", "BCB"], {**brass, "X": x}, machine)
    shaped("heliograph", ["BXB", "BMB", " C "], {**brass, "X": "brass_mirror"}, "heliograph")
    bench("lens_grinding", LENS)
    bench("roll_punching", ROLLS)
    bench("locksmithing", LOCK)
    bench("luthery", LUTHERY)
    bench("bookbinding", BOOKS)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + OTHERS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("lens_grinder", "root", "place", "lens_grinder", "task", "Sharp Eyes", "Place a Brass Lens Grinder"),
    ("loupe", "lens_grinder", "own", ["loupe", "minecraft:spyglass"], "task", "Closer Look", "Grind a Loupe or a Spyglass"),
    ("heliograph", "lens_grinder", "place", "heliograph", "goal", "Flash Signal", "Place a Brass Heliograph"),
    ("roll_punch", "root", "place", "roll_punch", "task", "Hole in One", "Place a Roll Punch"),
    ("music_roll", "roll_punch", "own", ["music_roll_" + t[0] for t in TUNES], "task", "Notes on Paper", "Punch a tune into a Music Roll"),
    ("barrel_organ", "roll_punch", "place", "barrel_organ", "goal", "Grinding Out a Tune", "Place a Brass Barrel Organ"),
    ("locksmiths_bench", "root", "place", "locksmiths_bench", "task", "Under Lock and Key", "Place a Brass Locksmith's Bench"),
    ("locked_gate", "locksmiths_bench", "place", "locked_gate", "goal", "Members Only", "Place a Locked Gate"),
    ("luthiers_bench", "root", "place", "luthiers_bench", "task", "Fine Tuning", "Place a Brass Luthier's Bench"),
    ("instrument", "luthiers_bench", "own", ["panpipes", "lute", "hand_chimes"], "task", "Play On", "Make Panpipes, a Lute or Hand Chimes"),
    ("bookbinders_bench", "root", "place", "bookbinders_bench", "task", "Bound to Please", "Place a Bookbinder's Bench"),
    ("account_ledger", "bookbinders_bench", "own", ["account_ledger", "bound_journal"], "task", "Balance the Books", "Bind a Journal or a Ledger"),
]


# ---- Lang ------------------------------------------------------------------------------------------------------------------

def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I = "block." + MOD + ".", "item." + MOD + "."
    items = {"loupe": "Loupe", "brass_mirror": "Brass Mirror", "blank_music_roll": "Blank Music Roll", "brass_key": "Brass Key", "padlock": "Padlock",
             "panpipes": "Panpipes", "lute": "Lute", "hand_chimes": "Hand Chimes", "bound_journal": "Bound Journal", "account_ledger": "Account Ledger"}
    for name, _m, title in TUNES:
        items["music_roll_" + name] = "Music Roll: " + title
        L["createevenmorerecipes.trades.tune." + name] = title
    for k, v in items.items():
        L[I + k] = v
    names = {"lens_grinder": "Brass Lens Grinder", "roll_punch": "Roll Punch", "locksmiths_bench": "Brass Locksmith's Bench",
             "luthiers_bench": "Brass Luthier's Bench", "bookbinders_bench": "Bookbinder's Bench", "barrel_organ": "Brass Barrel Organ",
             "heliograph": "Brass Heliograph", "locked_gate": "Locked Gate"}
    for k, v in names.items():
        L[B + k] = v

    bench_cond = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    three = "It has 3 input slots and 9 output slots."
    tip(B + "lens_grinder", "A _Brass_ bench that grinds Loupes, Spyglasses and Brass Mirrors.", bench_cond,
        ["Grinds what is put in, faster the faster it turns. " + three, stall])
    tip(B + "roll_punch", "Punches _Music Rolls_ for the Barrel Organ from Parchment.", bench_cond,
        ["Punches what is put in, faster the faster it turns. " + three, stall])
    tip(B + "locksmiths_bench", "A _Brass_ bench for Brass Keys, Padlocks and Locked Gates.", bench_cond,
        ["Files what is put in, faster the faster it turns. " + three, stall])
    tip(B + "luthiers_bench", "A _Brass_ bench for Panpipes, Lutes and Hand Chimes.", bench_cond,
        ["Tunes what is put in, faster the faster it turns. " + three, stall])
    tip(B + "bookbinders_bench", "Binds Books, Bound Journals and Account Ledgers from Parchment.", bench_cond,
        ["Binds what is put in, faster the faster it turns. " + three, stall])
    tip(B + "barrel_organ", "A _kinetic_ barrel organ. It plays a punched Music Roll while a shaft turns it.",
        ["With a Music Roll in hand", "With sneak and an empty hand", "With a redstone signal", "A comparator"],
        ["Loads the roll. It plays one note every %d / RPM ticks (at least %d)." % (ORGAN_STEP_BASE, ORGAN_MIN_STEP),
         "Takes the roll out.", "Pauses the tune.", "Reads how far into the tune it is (0 to 15)."])
    tip(B + "heliograph", "Sends a redstone signal to another Heliograph in line of sight, by _sunlight_.",
        ["With a redstone signal, in daylight under open sky", "When another Heliograph sends to it"],
        ["Flashes a signal towards the Heliograph it faces, up to %d blocks away." % HELIO_RANGE,
         "Gives off redstone power 15."])
    tip(B + "locked_gate", "A gate that only opens for the _Brass Key_ bound to it.",
        ["With an unbound Brass Key", "With the bound key", "With the bound key and sneak"],
        ["Binds a lock to the gate and the key.", "Opens or closes it.", "Removes the lock."])

    tip(I + "loupe", "Right-click a block for its hardness and blast resistance.")
    tip(I + "brass_mirror", "A polished brass mirror. It goes into the Heliograph.")
    tip(I + "blank_music_roll", "Unpunched. Punch a tune into it at the Roll Punch.")
    for name, marker, title in TUNES:
        tip(I + "music_roll_" + name, "A punched roll of %s for the Barrel Organ." % title)
    tip(I + "brass_key", "Right-click a Locked Gate to bind the key to it.")
    tip(I + "padlock", "A brass padlock. It goes into the Locked Gate.")
    tip(I + "panpipes", "Right-click to play a note. Look down for low notes, up for high ones.")
    tip(I + "lute", "Right-click to play a note. Look down for low notes, up for high ones.")
    tip(I + "hand_chimes", "Right-click to ring a note. Look down for low notes, up for high ones.")
    tip(I + "bound_journal", "A bound journal with a brass clasp. It goes into Account Ledgers.")
    tip(I + "account_ledger", "A ledger for a merchant's accounts. Made at the Bookbinder's Bench.")

    L["createevenmorerecipes.trades.loupe"] = "%s: hardness %s, blast resistance %s"
    L["createevenmorerecipes.trades.key_bound"] = "Fits lock %s"
    L["createevenmorerecipes.trades.key_unbound"] = "Unbound: right-click a Locked Gate to bind it"
    L["createevenmorerecipes.barrel_organ.loaded"] = "Barrel Organ: %s"
    L["createevenmorerecipes.barrel_organ.full"] = "Barrel Organ: a roll is already inside"
    L["createevenmorerecipes.barrel_organ.empty"] = "Barrel Organ: no roll inside"
    L["createevenmorerecipes.locked_gate.bound"] = "Locked Gate: key bound to lock %s"
    L["createevenmorerecipes.locked_gate.unlocked"] = "Locked Gate: the lock is removed"
    L["createevenmorerecipes.locked_gate.wrong_key"] = "Locked Gate: this key does not fit"
    L["createevenmorerecipes.locked_gate.locked"] = "Locked Gate: it is locked"

    for k, v in {"lens_grinding": "Lens Grinding", "roll_punching": "Roll Punching", "locksmithing": "Locksmithing", "luthery": "Luthery",
                 "bookbinding": "Bookbinding"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    n = LENS
    L[K + "lens_grinder"] = ("The Brass Lens Grinder (Create's Precision Mechanism, no Bronze) grinds a Loupe from a Glass Pane, a Brass Sheet and a Stick (%d ticks), "
                            "a Spyglass from 2 Optic Lenses, 2 Brass Sheets and a Leather Strap (%d) and a Brass Mirror from a Glass Pane, 2 Brass Sheets and a Brass "
                            "Nugget (%d)." % (n["loupe"][3], n["spyglass"][3], n["brass_mirror"][3]))
    L[K + "loupe"] = "Made at the Lens Grinder. Right-click a block for its hardness and blast resistance in the action bar (%d tick cooldown)." % LOUPE_COOLDOWN
    L[K + "brass_mirror"] = "Ground at the Lens Grinder. It is the heart of the Heliograph."
    r = ROLLS
    L[K + "roll_punch"] = ("The Roll Punch presses 2 Parchment and a Stick into 2 Blank Music Rolls (%d ticks). A Blank Roll and one marker item punch a tune (%d ticks): "
                          "Redstone is the March, Gold Nugget the Waltz, Amethyst Shard the Lullaby, Lapis Lazuli the Hymn, Iron Nugget the Jig and Bone Meal the Ballad." %
                          (r["blank_roll"][3], r["roll_march"][3]))
    L[K + "music_rolls"] = "Punched at the Roll Punch. Load one into a Barrel Organ: six tunes, the March, Waltz, Lullaby, Hymn, Jig and Ballad."
    L[K + "barrel_organ"] = ("A shaft through the block turns it (%d SU per RPM). Right-click with a Music Roll to load it, sneak with an empty hand to take it out. "
                            "It plays one note every %d / RPM ticks (never faster than every %d), looping the tune; a redstone signal pauses it and a comparator reads "
                            "how far into the tune it is, 0 to 15." % (ORGAN_STRESS, ORGAN_STEP_BASE, ORGAN_MIN_STEP))
    k = LOCK
    L[K + "locksmiths_bench"] = ("The Brass Locksmith's Bench (Create's Precision Mechanism, no Bronze) files 2 Brass Keys from a Brass Ingot and 2 Iron Nuggets (%d ticks), "
                                "a Padlock from 2 Brass Sheets, an iron plate and a Brass Nugget (%d) and a Locked Gate from a Padlock and 4 Iron Bars (%d)." %
                                (k["brass_key"][3], k["padlock"][3], k["locked_gate"][3]))
    L[K + "brass_key"] = "Filed at the Locksmith's Bench. Right-click a Locked Gate without a lock and the key binds to it for good: only that key opens it."
    L[K + "padlock"] = "Made at the Locksmith's Bench. It goes into the Locked Gate."
    L[K + "locked_gate"] = ("Right-click it with a Brass Key: an unbound key binds a lock to the gate (and the key shows the lock number), the bound key opens and closes it, "
                           "sneak with the key removes the lock. Without a lock it opens with a click. It is a door, not a vault: a pickaxe still breaks it.")
    z = LUTHERY
    L[K + "luthiers_bench"] = ("The Brass Luthier's Bench (Create's Precision Mechanism, no Bronze) builds Panpipes from 5 Bamboo, String and a Brass Nugget (%d ticks), "
                              "a Lute from 3 planks, 3 String and a Brass Nugget (%d) and Hand Chimes from 4 Brass Nuggets, String and a Stick (%d)." %
                              (z["panpipes"][3], z["lute"][3], z["hand_chimes"][3]))
    L[K + "instruments"] = ("Right-click to play one note (a flute, a guitar or a chime, %d tick cooldown). The pitch follows where you look: straight down is the "
                           "lowest note, straight up the highest, two octaves in all." % INSTR_COOLDOWN)
    b = BOOKS
    L[K + "bookbinders_bench"] = ("The Bookbinder's Bench binds 3 Parchment, a Leather Strap and String into a Book (%d ticks), a Book, a Quill and an Ink Pot into a Bound "
                                 "Journal (%d) and a Journal, 2 Iron Nuggets and 2 Parchment into an Account Ledger (%d)." %
                                 (b["book"][3], b["bound_journal"][3], b["account_ledger"][3]))
    L[K + "bound_journal"] = "Bound at the Bookbinder's Bench. It goes into Account Ledgers."
    L[K + "account_ledger"] = "Bound at the Bookbinder's Bench from a Bound Journal."
    L[K + "heliograph"] = ("Two Heliographs facing each other, up to %d blocks apart with no opaque block between, make a sunlight link. The sender needs a redstone "
                          "signal, daylight, open sky and no rain; the receiver gives off redstone power 15. It checks once every %d ticks and only while it has "
                          "a signal or is receiving, so it costs nothing idle." % (HELIO_RANGE, HELIO_CHECK))
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    item_models()
    decor_assets()
    machines()
    recipes()
    tags()
    write_lang(lang())
    print("trades chat 8: precision and music assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
