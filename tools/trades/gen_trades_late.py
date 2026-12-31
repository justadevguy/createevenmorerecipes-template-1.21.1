#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 10 (late set): the Bronze Jacquard Loom (patterned cloth from punched Music Rolls), the Andesite
Mortar Mixer (lime mortar and mortared masonry) and Icehouse (ice from snow), three plain blocks without block entities (Bronze Carillon,
Brass Tally Counter, Brass Telescope), four items (Damask / Brocade / Tartan Cloth, Lime Mortar) and five decor blocks (three rugs,
Mortared Bricks, Mortared Stone). Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and the
advancements `trades/`. Never hand-edit what it writes. A rerun leaves git status clean.

The big mineable tag is not written here: run `python3 tools/tag_add.py minecraft:mineable/pickaxe <ids>` (ids = MACHINES + PLAIN +
MASONRY below; the chat's commit already holds them).

Usage (from the repo root): python3 tools/trades/gen_trades_late.py   (after gen_trades_bronze.py: it reuses its tools)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/late/Latecraft.java`, `CarillonBlock.java`: change both.
Nothing here melts, and no cloth, rug or masonry ever turns back into metal.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (ASSETS, MOD, MODID_DATA, append_tag, asset, build_advancements, mod,  # noqa: E402
                           processing, result, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block, canvas, fill, put, save, shade  # noqa: E402
from gen_trades_bronze import PLATE, shaped, entries, tex as bronze_tex, plinth, posts  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, HEAVY_STRESS = 6, 8  # SU per RPM (Latecraft)
CARILLON_PITCH_MIN, CARILLON_PITCH_MAX = 0.63, 1.5  # strength 1 .. 15: 2^((n - 8) / 12)
TALLY_MAX = 15

# Jacquard Loom: a punched Music Roll is the pattern card (consumed): id -> (inputs [(item, count)], result id, count, ticks)
JACQUARD = {
    "damask_cloth": ([("linen_cloth", 4), ("music_roll_waltz", 1)], "damask_cloth", 4, 120),
    "brocade_cloth": ([("wool_cloth", 4), ("music_roll_hymn", 1), ("minecraft:gold_nugget", 1)], "brocade_cloth", 4, 140),
    "tartan_cloth": ([("wool_cloth", 4), ("music_roll_jig", 1), ("minecraft:red_dye", 1)], "tartan_cloth", 4, 120),
}
# Mortar Mixer
MORTAR = {
    "lime_mortar": ([("minecraft:sand", 2), ("minecraft:clay_ball", 1), ("minecraft:bone_meal", 1)], "lime_mortar", 4, 80),
    "mortared_bricks": ([("minecraft:brick", 4), ("lime_mortar", 2)], "mortared_bricks", 4, 100),
    "mortared_stone": ([("minecraft:stone_bricks", 4), ("lime_mortar", 2)], "mortared_stone", 4, 100),
}
# Icehouse (snow packed in straw)
ICE = {
    "ice": ([("minecraft:snowball", 4), ("straw", 1)], "minecraft:ice", 1, 100),
    "packed_ice": ([("minecraft:ice", 4), ("straw", 2)], "minecraft:packed_ice", 1, 120),
}

ITEMS = ["damask_cloth", "brocade_cloth", "tartan_cloth", "lime_mortar"]
MACHINES = ["jacquard_loom", "mortar_mixer", "icehouse"]
PLAIN = ["carillon", "tally_counter", "telescope"]
RUGS = ["damask_rug", "brocade_rug", "tartan_rug"]
MASONRY = ["mortared_bricks", "mortared_stone"]
DECOR = RUGS + MASONRY
CLOTH_COLOURS = {"damask_cloth": (196, 196, 206), "brocade_cloth": (206, 168, 70), "tartan_cloth": (170, 40, 44)}
TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def cloth_item(name):
    base = CLOTH_COLOURS[name]
    img = canvas()
    rnd = random.Random(sum(map(ord, name)))
    for y in range(3, 13):
        for x in range(2, 14):
            put(img, [(x, y)], shade(base, 1 + rnd.uniform(-0.06, 0.06)))
    pat = shade(base, 0.62)
    if name == "tartan_cloth":
        for k in range(3, 13, 3):
            put(img, [(x, k) for x in range(2, 14)], (240, 220, 120))
            put(img, [(k - 1, y) for y in range(3, 13)], (30, 40, 90))
    elif name == "brocade_cloth":
        for cx, cy in ((5, 5), (10, 5), (5, 10), (10, 10)):
            put(img, [(cx, cy), (cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)], (250, 236, 150))
    else:
        for cx, cy in ((5, 5), (10, 5), (5, 10), (10, 10)):
            put(img, [(cx, cy), (cx + 1, cy + 1), (cx - 1, cy - 1)], pat)
    return img


def mortar_item():
    img = canvas()
    rnd = random.Random(1101)
    for y in range(7, 13):
        for x in range(3, 13):
            put(img, [(x, y)], shade((190, 184, 168), 1 + rnd.uniform(-0.07, 0.07)))
    for y in range(4, 7):
        half = 2 + (y - 4)
        put(img, [(x, y) for x in range(8 - half, 8 + half)], shade((200, 194, 178), 1 + rnd.uniform(-0.05, 0.05)))
    put(img, [(x, 13) for x in range(3, 13)], (120, 116, 104))
    return img


def rug_tex(name):
    base = CLOTH_COLOURS[name.replace("_rug", "_cloth")]
    img = fill(shade(base, 0.9), sum(map(ord, name)), 0.05)
    for k in range(16):
        put(img, [(k, 0), (k, 15), (0, k), (15, k)], shade(base, 0.65))
        put(img, [(k, 2), (k, 13), (2, k), (13, k)], shade(base, 1.15))
    return img


def masonry_tex(brick):
    img = fill((150, 70, 58) if brick else (130, 130, 134), 1120 if brick else 1121, 0.06)
    mortar = (212, 206, 190)
    for y in (0, 5, 10, 15):
        put(img, [(x, y) for x in range(16)], mortar)
    for row, y0 in enumerate((0, 5, 10)):
        off = 0 if row % 2 == 0 else 4
        for x in range(off, 16, 8):
            put(img, [(x, y) for y in range(y0, y0 + 5)], mortar)
    return img


def textures():
    for n in ("damask_cloth", "brocade_cloth", "tartan_cloth"):
        save("item/trades/" + n, cloth_item(n))
    save("item/trades/lime_mortar", mortar_item())
    for r in RUGS:
        save("block/trades/" + r, rug_tex(r))
    save("block/trades/mortared_bricks", masonry_tex(True))
    save("block/trades/mortared_stone", masonry_tex(False))


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})


def cube(bid):
    dec.model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": mod("block/trades/" + bid)}})
    dec.blockstate(bid, {"variants": {"": {"model": dec.mdl(bid)}}})
    dec.item_model(bid, dec.mdl(bid))
    dec.loot(bid)


def decor_assets():
    for m in MASONRY:
        cube(m)
    for r in RUGS:
        t = mod("block/trades/" + r)
        box_block(r, [box([0, 0, 0], [16, 1, 16], "#r", name="rug")], {"r": t, "particle": t})
    bronze = {"b": mod("block/bronze_sheet_block"), "w": "minecraft:block/dark_oak_planks", "g": "minecraft:block/gold_block",
              "i": "minecraft:block/iron_block", "glass": "minecraft:block/light_blue_stained_glass", "particle": mod("block/bronze_sheet_block")}
    # Carillon: a timber frame with a row of three bells, small to large (fixed shape 1..15)
    box_block("carillon", [
        box([1, 0, 1], [3, 16, 15], "#w", name="post_a"), box([13, 0, 1], [15, 16, 15], "#w", name="post_b"),
        box([1, 13, 6], [15, 16, 10], "#w", name="beam"),
        box([3.5, 8, 7], [6.5, 13, 9], "#b", name="bell_a"), box([3, 7, 6.5], [7, 9, 9.5], "#b", name="lip_a"),
        box([6.5, 4, 6.5], [9.5, 13, 9.5], "#b", name="bell_b"), box([6, 3, 6], [10, 6, 10], "#b", name="lip_b"),
        box([9.5, 8, 7], [12.5, 13, 9], "#b", name="bell_c"), box([9, 7, 6.5], [13, 9, 9.5], "#b", name="lip_c"),
        box([1, 0, 1], [15, 1, 15], "#w", name="floor")], bronze)
    # Tally Counter: a brass box with three wheels on top (fixed shape 3..13, height 9)
    box_block("tally_counter", [
        box([3, 0, 3], [13, 5, 13], "#g", name="body"), box([4, 5, 5], [6, 8, 11], "#i", name="wheel_a"),
        box([6.5, 5, 5], [8.5, 8, 11], "#i", name="wheel_b"), box([9, 5, 5], [11, 8, 11], "#i", name="wheel_c"),
        box([11.5, 5, 5], [12.5, 8, 11], "#b", name="reset"), box([3, 5, 3], [13, 6, 4.5], "#b", name="rail")], bronze)
    # Telescope: a tripod and a brass tube on a mount (fixed shape 3..13)
    box_block("telescope", [
        box([3, 0, 3], [5, 7, 5], "#w", name="leg_a"), box([11, 0, 3], [13, 7, 5], "#w", name="leg_b"),
        box([7, 0, 11], [9, 7, 13], "#w", name="leg_c"), box([4, 7, 4], [12, 9, 12], "#b", name="mount"),
        box([6, 9, 1], [10, 13, 13], "#g", name="tube"), box([5.5, 9.5, 0], [10.5, 13.5, 2], "#g", name="eyepiece"),
        box([6.5, 10, 12.5], [9.5, 13, 15], "#glass", name="lens")], bronze, clear=True)
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def a_tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "stone": "minecraft:block/smooth_stone", "bronze": mod("block/bronze_sheet_block"), "ice": "minecraft:block/blue_ice",
         "sand": "minecraft:block/sand", "straw": "minecraft:block/hay_block_side",
         "mortar": mod("block/trades/mortared_stone"), "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def a_plinth():
    return box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")


def a_posts(top, key="wood"):
    return [box([1, 3, 1], [3, top, 3], "#" + key, name="post_a"), box([13, 3, 1], [15, top, 3], "#" + key, name="post_b"),
            box([1, 3, 13], [3, top, 15], "#" + key, name="post_c"), box([13, 3, 13], [15, top, 15], "#" + key, name="post_d")]


def jacquard_frame():
    return [plinth()] + posts(14, "bronze") + [
        box([0, 14, 0], [16, 16, 16], "#log", name="head"), box([2, 3, 2], [14, 5, 14], "#log", name="bed"),
        box([3, 5, 3], [13, 9, 13], "#wool", name="warp"), box([1, 10, 3], [15, 12, 5], "#plate", name="card_rack")]


def jacquard_drum():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([3, 9, 3], [13, 13, 13], "#log", name="drum"),
            box([3.5, 10, 2.5], [4.5, 12, 13.5], "#iron", name="peg_a"), box([11.5, 10, 2.5], [12.5, 12, 13.5], "#iron", name="peg_b"),
            box([6, 13, 6], [10, 14, 10], "#bronze", name="hub")]


def mixer_frame():
    return [a_plinth()] + a_posts(8, "log") + [
        box([2, 3, 2], [14, 9, 14], "#stone", name="trough"), box([3, 6, 3], [13, 9, 13], "#mortar", name="mix"),
        box([0, 12, 0], [16, 14, 16], "#log", name="top")]


def mixer_paddle():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([2, 6, 7.5], [14, 8, 8.5], "#wood", name="arm_x"),
            box([7.5, 6, 2], [8.5, 8, 14], "#wood", name="arm_z"), box([4, 4, 4], [12, 6, 12], "#iron", name="blade")]


def icehouse_frame():
    return [a_plinth()] + a_posts(12, "log") + [
        box([2, 3, 2], [14, 9, 14], "#straw", name="straw_bed"), box([4, 9, 4], [12, 12, 12], "#ice", name="ice_stack"),
        box([0, 12, 0], [16, 14, 16], "#wood", name="roof")]


def icehouse_saw():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([2, 5, 7.5], [14, 7, 8.5], "#iron", name="blade_x"),
            box([7.5, 5, 2], [8.5, 7, 14], "#iron", name="blade_z"), box([6, 7, 6], [10, 9, 10], "#wood", name="hub")]


def machines():
    t = bronze_tex("dark_oak_planks", "stripped_dark_oak_log")
    t.update({"wool": "minecraft:block/white_wool", "plate": mod("block/trades/riveted_plate")})
    tan.machine("jacquard_loom", t, jacquard_frame(), ("casing", "bronze", "log", "wool", "plate"),
                "drum", jacquard_drum(), ("axis", "axis_top", "log", "iron", "bronze"))
    tan.machine("mortar_mixer", a_tex("oak_planks", "stripped_oak_log"), mixer_frame(), ("casing", "stone", "log", "mortar"),
                "paddle", mixer_paddle(), ("axis", "axis_top", "wood", "iron"))
    tan.machine("icehouse", a_tex("spruce_planks", "stripped_spruce_log"), icehouse_frame(), ("casing", "straw", "ice", "log", "wood"),
                "saw", icehouse_saw(), ("axis", "axis_top", "iron", "wood"))


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    # Andesite benches: Andesite Mechanism + shaft + casing + iron plate, the bench's tool on both sides
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("mortar_mixer", "minecraft:cauldron"), ("icehouse", "minecraft:snow_block")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)
    # Bronze: gated bronze plates + the Thermal Mechanism + the bench's tool + Bronze Casing
    base = {"P": PLATE, "M": "thermal_mechanism", "S": "create:shaft", "C": "bronze_casing"}
    shaped("jacquard_loom", ["PMP", "SRS", "PCP"], {**base, "R": "mechanical_loom"}, "jacquard_loom")
    shaped("carillon", ["PMP", "BRB", "PCP"], {**base, "B": "ship_bell", "R": "church_bell"}, "carillon")
    # Brass: Create's Precision Mechanism + brass plates + a Brass Casing (no Bronze, no Thermal Mechanism)
    brass = {"B": "#c:plates/brass", "M": "create:precision_mechanism", "C": "create:brass_casing"}
    shaped("tally_counter", ["BXB", "BMB", " C "], {**brass, "X": "minecraft:comparator"}, "tally_counter")
    shaped("telescope", ["BXB", "BMB", " C "], {**brass, "X": "minecraft:spyglass"}, "telescope")
    # Rugs: 4 cloth in a square
    for rug, cloth in zip(RUGS, ("damask_cloth", "brocade_cloth", "tartan_cloth")):
        shaped(rug, ["XX", "XX"], {"X": cloth}, rug, 2)
    for rtype, table in (("jacquard_weaving", JACQUARD), ("mortar_mixing", MORTAR), ("ice_packing", ICE)):
        for rid, (inputs, out, count, ticks) in table.items():
            processing(mod(rtype), "%s/trades/%s" % (rtype, rid), entries(inputs), [result(out, count)], ticks)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + PLAIN + DECOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("jacquard_loom", "root", "place", "jacquard_loom", "task", "Pattern Recognition", "Place a Jacquard Loom"),
    ("patterned_cloth", "jacquard_loom", "own", ["damask_cloth", "brocade_cloth", "tartan_cloth"], "goal", "Woven Stories",
     "Weave Damask, Brocade or Tartan Cloth"),
    ("carillon", "jacquard_loom", "place", "carillon", "goal", "Ring the Changes", "Place a Carillon"),
    ("mortar_mixer", "root", "place", "mortar_mixer", "task", "Mix It Up", "Place a Mortar Mixer"),
    ("mortared_masonry", "mortar_mixer", "own", ["mortared_bricks", "mortared_stone"], "task", "Well Pointed", "Mix mortared masonry"),
    ("icehouse", "root", "place", "icehouse", "task", "Cold Comfort", "Place an Icehouse"),
    ("tally_counter", "root", "place", "tally_counter", "task", "Keeping Count", "Place a Tally Counter"),
    ("telescope", "root", "place", "telescope", "goal", "Stargazer", "Place a Telescope"),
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
    for k, v in {"damask_cloth": "Damask Cloth", "brocade_cloth": "Brocade Cloth", "tartan_cloth": "Tartan Cloth", "lime_mortar": "Lime Mortar"}.items():
        L[I + k] = v
    for k, v in {"jacquard_loom": "Jacquard Loom", "mortar_mixer": "Mortar Mixer", "icehouse": "Icehouse", "carillon": "Carillon",
                 "tally_counter": "Brass Tally Counter", "telescope": "Brass Telescope", "damask_rug": "Damask Rug", "brocade_rug": "Brocade Rug",
                 "tartan_rug": "Tartan Rug", "mortared_bricks": "Mortared Bricks", "mortared_stone": "Mortared Stone"}.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    three = "It has 3 input slots and 9 output slots."
    tip(B + "jacquard_loom", "A _Bronze_ loom that weaves patterned cloth, steered by a punched Music Roll used as a pattern card.", bench,
        ["Weaves what is put in, faster the faster it turns. " + three, stall])
    tip(B + "mortar_mixer", "Mixes Lime Mortar and lays it into mortared masonry.", bench,
        ["Mixes what is put in, faster the faster it turns. " + three, stall])
    tip(B + "icehouse", "Packs snow in straw into Ice and Packed Ice.", bench,
        ["Packs what is put in, faster the faster it turns. " + three, stall])
    tip(B + "carillon", "A rack of cast bells that rings when its _redstone signal_ changes.",
        ["When the signal changes to 1 to 15", "When used"],
        ["Rings one bell: strength 1 is the deepest, 15 the brightest (pitch %.2f to %.1f)." % (CARILLON_PITCH_MIN, CARILLON_PITCH_MAX),
         "Rings the middle bell."])
    tip(B + "tally_counter", "Counts _redstone pulses_ from 0 to %d, then starts again; a comparator reads the count." % TALLY_MAX,
        ["When a signal arrives", "When used", "When used while sneaking"], ["Adds one.", "Adds one.", "Resets the count to 0."])
    tip(B + "telescope", "Right-click to read the sky: weather, time of day and moon.")
    tip(I + "lime_mortar", "Mixed at the Mortar Mixer. Lays bricks and stone into mortared masonry.")
    for k in ("damask_cloth", "brocade_cloth", "tartan_cloth"):
        tip(I + k, "Woven at the Jacquard Loom. Craft four into two rugs.")
    for k in RUGS:
        tip(B + k, "A thin patterned rug.")
    for k in MASONRY:
        tip(B + k, "Masonry laid in lime mortar.")

    for k, v in {"jacquard_weaving": "Jacquard Weaving", "mortar_mixing": "Mortar Mixing", "ice_packing": "Ice Packing"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    L["createevenmorerecipes.telescope.read"] = "Telescope: %s, %s, %s, %s"
    for k, v in {"dawn": "dawn", "day": "daytime", "dusk": "dusk", "night": "night"}.items():
        L["createevenmorerecipes.telescope.when." + k] = v
    for k, v in {"clear": "clear skies", "rain": "rain", "thunder": "thunderstorm"}.items():
        L["createevenmorerecipes.telescope.weather." + k] = v
    for n, v in enumerate(["full moon", "waning gibbous", "last quarter", "waning crescent", "new moon", "waxing crescent", "first quarter",
                           "waxing gibbous"]):
        L["createevenmorerecipes.telescope.moon.%d" % n] = v
    L["createevenmorerecipes.telescope.sky.open"] = "open sky"
    L["createevenmorerecipes.telescope.sky.blocked"] = "view blocked"

    K = "createevenmorerecipes.info.trades."
    j = JACQUARD
    L[K + "jacquard_loom"] = ("The Jacquard Loom weaves 4 Linen Cloth and a Waltz Music Roll into 4 Damask Cloth (%d ticks), 4 Wool Cloth, a Hymn Music Roll and a Gold "
                              "Nugget into 4 Brocade Cloth (%d) and 4 Wool Cloth, a Jig Music Roll and Red Dye into 4 Tartan Cloth (%d). The roll is used up: "
                              "punch more at the Roll Punch." % (j["damask_cloth"][3], j["brocade_cloth"][3], j["tartan_cloth"][3]))
    L[K + "patterned_cloth"] = "Woven at the Jacquard Loom. Four make two rugs (Damask, Brocade or Tartan)."
    L[K + "rugs"] = "Crafted from patterned cloth. Decor only."
    m = MORTAR
    L[K + "mortar_mixer"] = ("The Mortar Mixer mixes 2 Sand, a Clay Ball and Bone Meal into 4 Lime Mortar (%d ticks), then lays 4 Bricks with 2 Lime Mortar into 4 Mortared "
                             "Bricks (%d) or 4 Stone Bricks with 2 Lime Mortar into 4 Mortared Stone (%d)." %
                             (m["lime_mortar"][3], m["mortared_bricks"][3], m["mortared_stone"][3]))
    L[K + "lime_mortar"] = "Mixed at the Mortar Mixer from Sand, Clay and Bone Meal."
    L[K + "mortared_masonry"] = "Laid at the Mortar Mixer. Decor only."
    i = ICE
    L[K + "icehouse"] = ("The Icehouse packs 4 Snowballs and Straw into an Ice block (%d ticks) and 4 Ice and 2 Straw into Packed Ice (%d)." %
                         (i["ice"][3], i["packed_ice"][3]))
    L[K + "carillon"] = ("The Carillon rings one bell whenever the redstone signal into it changes to a new strength from 1 to 15: 1 is the deepest, 15 the brightest. "
                         "Right-click rings the middle bell. It has no block entity and never ticks.")
    L[K + "tally_counter"] = ("The Tally Counter adds one for every redstone pulse (rising edge) and wraps from %d back to 0. A comparator reads the count; "
                              "right-click adds one, sneak + right-click resets." % TALLY_MAX)
    L[K + "telescope"] = "Right-click the Telescope to read the weather, the time of day, the moon phase and whether the sky above it is open."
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
    print("trades chat 10: late set assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
