#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 9 (bronze works): four Bronze-tier Workshop-base benches - the Bell Foundry (Handbell, Bell,
Ship's Bell, Church Bell, Gong), the Stamp Mill (black powder), the Riveting Bench (riveted plate blocks) and the Spinning Jenny (fibre
to thread in bulk) - the Tree Feller (a kinetic saw block, crafted only) and six decor blocks. Writes textures (Pillow, seeded),
models, blockstates, loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit what it writes. A rerun leaves
git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_bronze.py   (after gen_trades_fine.py: it reuses the leather / tanning tools)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/bronze/Bronzeworks.java`, `TreeFellerBlockEntity.java` and
`HandbellItem.java`: change both. Nothing here melts, and no bell, rivet or plate ever turns back into metal.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, item, mod,  # noqa: E402
                           processing, recipe, result, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block, canvas, fill, put, save, shade  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, HEAVY_STRESS, FELLER_STRESS = 6, 8, 8  # SU per RPM (Bronzeworks)
# Tree Feller (TreeFellerBlockEntity): looks at the block in front every CHECK ticks at MIN_SPEED RPM or more
FELLER_CHECK, FELLER_COOLDOWN, FELLER_MAX_LOGS, FELLER_MIN_SPEED = 40, 100, 96, 8
HANDBELL_COOLDOWN = 10

PLATE = "#createevenmorerecipes:gated/plates/bronze"
INGOT = "#createevenmorerecipes:gated/ingots/bronze"
RIVET = "#createevenmorerecipes:gated/blind_rivets/bronze"

# Bell Foundry: id -> (inputs [(item, count)], result id, count, ticks)
BELLS = {
    "handbell": ([(PLATE, 2), ("leather_strap", 1)], "handbell", 1, 100),
    "bell": ([(INGOT, 3), ("minecraft:stick", 1)], "minecraft:bell", 1, 160),
    "ship_bell": ([("minecraft:bell", 1), (PLATE, 2), ("tarred_rope", 1)], "ship_bell", 1, 120),
    "church_bell": ([("minecraft:bell", 1), (INGOT, 4), (PLATE, 2)], "church_bell", 1, 200),
    "gong": ([(PLATE, 4), ("minecraft:chain", 2)], "gong", 1, 140),
}
# Stamp Mill: the Mortar and Pestle makes 2 Black Powder from 1 Sulfur + 1 Charcoal + 1 Bone Meal; the mill makes 3
STAMP = {
    "black_powder_charcoal": ([("sulfur", 1), ("minecraft:charcoal", 1), ("minecraft:bone_meal", 1)], "black_powder", 3, 100),
    "black_powder_coal": ([("sulfur", 1), ("minecraft:coal", 1), ("minecraft:bone_meal", 1)], "black_powder", 3, 100),
    "black_powder_char": ([("sulfur", 1), ("minecraft:charcoal", 1), ("bone_char", 1)], "black_powder", 3, 80),
}
# Riveting Bench
RIVETING = {
    "riveted_plate": ([(PLATE, 4), (RIVET, 2)], "riveted_plate", 4, 100),
    "boiler_plate": ([("riveted_plate", 4), ("minecraft:coal", 1)], "boiler_plate", 4, 80),
    "riveted_pillar": ([("riveted_plate", 2), (INGOT, 1)], "riveted_pillar", 2, 100),
}
# Spinning Jenny (the Spinning Wheel: 2 retted fibre -> 3 thread in 80 ticks, 1 roving -> 1 yarn in 40, 1 wool -> 2 yarn in 60)
JENNY = {
    "hemp_twine": ([("retted_hemp", 4)], "hemp_twine", 8, 100),
    "linen_thread": ([("retted_flax", 4)], "linen_thread", 8, 100),
    "wool_yarn_roving": ([("wool_roving", 4)], "wool_yarn", 6, 80),
    "wool_yarn_wool": ([("#minecraft:wool", 4)], "wool_yarn", 8, 100),
}

ITEMS = ["handbell"]
MACHINES = ["bell_foundry", "stamp_mill", "riveting_bench", "spinning_jenny"]
PLATES = ["riveted_plate", "boiler_plate", "riveted_pillar"]
CHIMES = ["ship_bell", "church_bell", "gong"]
DECOR = PLATES + CHIMES

TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def handbell_item():
    img = canvas()
    rnd = random.Random(1001)
    for y in range(4, 12):                                # the cup, wider towards the lip
        half = 2 + (y - 4) * 3 // 7
        for x in range(8 - half, 8 + half):
            put(img, [(x, y)], shade((196, 134, 62), 1 + rnd.uniform(-0.08, 0.08)))
    put(img, [(x, 12) for x in range(3, 13)], (150, 98, 44))
    put(img, [(7, 13), (8, 13), (7, 14), (8, 14)], (92, 62, 36))      # the clapper
    put(img, [(7, 1), (8, 1), (7, 2), (8, 2), (7, 3), (8, 3)], (120, 80, 48))  # the handle
    return img


def plate_tex(base, seed, rivet=(236, 190, 120)):
    img = fill(base, seed, 0.05)
    for k in range(16):                                   # a darker seam border
        put(img, [(k, 0), (k, 15), (0, k), (15, k)], shade(base, 0.72))
    for cx, cy in ((3, 3), (12, 3), (3, 12), (12, 12), (7, 3), (7, 12), (3, 7), (12, 7)):
        put(img, [(cx, cy), (cx + 1, cy), (cx, cy + 1), (cx + 1, cy + 1)], shade(rivet, 0.9))
        put(img, [(cx, cy)], rivet)
    return img


def pillar_side():
    img = fill((176, 112, 60), 1030, 0.05)
    for y in range(0, 16, 5):
        for x in range(16):
            put(img, [(x, y)], (120, 74, 40))
    for y in range(2, 16, 5):
        put(img, [(3, y), (12, y)], (236, 190, 120))
    return img


def textures():
    save("item/trades/handbell", handbell_item())
    save("block/trades/riveted_plate", plate_tex((184, 120, 64), 1010))
    save("block/trades/boiler_plate", plate_tex((96, 74, 62), 1020, (200, 150, 96)))
    save("block/trades/riveted_pillar", pillar_side())
    save("block/trades/riveted_pillar_top", plate_tex((156, 100, 54), 1032))


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    asset("models/item/handbell.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/handbell")}})


def cube(bid):
    dec.model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": mod("block/trades/" + bid)}})
    dec.blockstate(bid, {"variants": {"": {"model": dec.mdl(bid)}}})
    dec.item_model(bid, dec.mdl(bid))
    dec.loot(bid)


def decor_assets():
    cube("riveted_plate")
    cube("boiler_plate")
    side, end = mod("block/trades/riveted_pillar"), mod("block/trades/riveted_pillar_top")
    dec.model("block/riveted_pillar", {"parent": "minecraft:block/cube_column", "textures": {"end": end, "side": side}})
    dec.model("block/riveted_pillar_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": end, "side": side}})
    dec.blockstate("riveted_pillar", {"variants": {"axis=y": {"model": dec.mdl("riveted_pillar")},
                                                   "axis=z": {"model": dec.mdl("riveted_pillar_horizontal"), "x": 90},
                                                   "axis=x": {"model": dec.mdl("riveted_pillar_horizontal"), "x": 90, "y": 90}}})
    dec.item_model("riveted_pillar", dec.mdl("riveted_pillar"))
    dec.loot("riveted_pillar")
    bronze = {"b": mod("block/bronze_sheet_block"), "w": "minecraft:block/dark_oak_planks", "particle": mod("block/bronze_sheet_block")}
    # Ship's Bell: a small bell on a post (fixed shape 4..12)
    box_block("ship_bell", [
        box([4, 0, 4], [12, 1, 12], "#w", name="base"), box([7, 1, 7], [9, 12, 9], "#w", name="post"),
        box([5, 4, 5], [11, 10, 11], "#b", name="cup"), box([4, 3, 4], [12, 5, 12], "#b", name="lip"),
        box([7.5, 2, 7.5], [8.5, 4, 8.5], "#w", name="clapper"), box([6, 12, 6], [10, 14, 10], "#b", name="crown")], bronze)
    # Church Bell: a big bell in a timber frame (fixed shape 1..15)
    box_block("church_bell", [
        box([1, 0, 1], [3, 16, 3], "#w", name="post_a"), box([13, 0, 1], [15, 16, 3], "#w", name="post_b"),
        box([1, 0, 13], [3, 16, 15], "#w", name="post_c"), box([13, 0, 13], [15, 16, 15], "#w", name="post_d"),
        box([1, 14, 1], [15, 16, 15], "#w", name="roof"), box([5, 3, 5], [11, 12, 11], "#b", name="cup"),
        box([3, 1, 3], [13, 5, 13], "#b", name="lip"), box([7, 0.5, 7], [9, 3, 9], "#w", name="clapper")], bronze)
    # Gong: a plate on a frame, thin in depth
    box_block("gong", [
        box([1, 0, 6], [3, 16, 10], "#w", name="post_a"), box([13, 0, 6], [15, 16, 10], "#w", name="post_b"),
        box([1, 14, 6], [15, 16, 10], "#w", name="beam"), box([3, 3, 7.5], [13, 13, 8.5], "#b", name="disc"),
        box([5, 2, 7.5], [11, 14, 8.5], "#b", name="disc_tall")], bronze)
    for m in MACHINES:
        tan.loot_table(m)
    feller_assets()


def feller_assets():
    """The Tree Feller: a bronze body with a saw disc on the front (north) and the shaft (drawn by the renderer) running east-west."""
    t = {"body": mod("block/infrastructure/bronze_casing"), "blade": "minecraft:block/iron_block", "bronze": mod("block/bronze_sheet_block"),
         "particle": mod("block/infrastructure/bronze_casing")}
    els = [box([2, 2, 4], [14, 14, 14], "#body", name="body"), box([3, 3, 0.5], [13, 13, 4], "#bronze", name="hood"),
           box([4, 4, 0], [12, 12, 0.5], "#blade", name="disc"), box([6.5, 6.5, 0], [9.5, 9.5, 1], "#bronze", name="hub"),
           box([6, 0, 6], [10, 2, 10], "#body", name="foot")]
    dec.model("block/tree_feller", {"parent": "minecraft:block/block", "textures": t, "elements": els})
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        v = {"model": dec.mdl("tree_feller")}
        if rot:
            v["y"] = rot
        variants["facing=" + facing] = v
    dec.blockstate("tree_feller", {"variants": variants})
    dec.item_model("tree_feller", dec.mdl("tree_feller"))
    dec.loot("tree_feller")


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": mod("block/infrastructure/bronze_casing"), "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "stone": "minecraft:block/smooth_stone", "bronze": mod("block/bronze_sheet_block"), "plate": mod("block/trades/riveted_plate"),
         "melt": "minecraft:block/orange_terracotta", "wool": "minecraft:block/white_wool", "dark": "minecraft:block/dark_oak_planks",
         "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def plinth():
    return box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")


def posts(top, key="wood"):
    return [box([1, 3, 1], [3, top, 3], "#" + key, name="post_a"), box([13, 3, 1], [15, top, 3], "#" + key, name="post_b"),
            box([1, 3, 13], [3, top, 15], "#" + key, name="post_c"), box([13, 3, 13], [15, top, 15], "#" + key, name="post_d")]


def foundry_frame():
    return [plinth()] + posts(10, "bronze") + [
        box([1, 3, 1], [15, 6, 15], "#melt", name="sandbed"), box([0, 10, 0], [16, 12, 16], "#log", name="beam"),
        box([6, 12, 6], [10, 15, 10], "#bronze", name="crane_post"), box([3, 14, 7], [13, 15, 9], "#bronze", name="crane_arm")]


def foundry_mould():
    return [tan.shaft([6, 3, 6], [10, 11, 10]),
            box([3, 6, 3], [13, 8, 13], "#bronze", name="turntable"), box([5, 8, 5], [11, 12, 11], "#melt", name="mould"),
            box([6.5, 12, 6.5], [9.5, 13, 9.5], "#bronze", name="sprue")]


def stamp_frame():
    return [plinth(), box([1, 3, 1], [15, 5, 15], "#stone", name="mortar_bed")] + posts(15, "log") + [
        box([1, 13, 1], [15, 15, 3], "#log", name="head_n"), box([1, 13, 13], [15, 15, 15], "#log", name="head_s"),
        box([4, 5, 5], [6, 13, 7], "#iron", name="stamp_a"), box([10, 5, 5], [12, 13, 7], "#iron", name="stamp_b"),
        box([4, 5, 9], [6, 13, 11], "#iron", name="stamp_c"), box([10, 5, 9], [12, 13, 11], "#iron", name="stamp_d")]


def stamp_camshaft():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([2, 9, 7.5], [14, 11, 8.5], "#bronze", name="cam_x"), box([7.5, 7, 2], [8.5, 9, 14], "#bronze", name="cam_z"),
            box([3, 11, 6], [5, 12, 10], "#iron", name="lug_a"), box([11, 11, 6], [13, 12, 10], "#iron", name="lug_b")]


def riveting_frame():
    return [plinth()] + posts(8, "bronze") + [
        box([0, 8, 0], [16, 10, 16], "#log", name="top"), box([2, 10, 2], [8, 14, 8], "#iron", name="anvil"),
        box([9, 10, 9], [14, 11, 14], "#plate", name="plate_stack"), box([10, 11, 10], [13, 12, 13], "#plate", name="plate_stack_2")]


def riveting_hammer():
    return [tan.shaft([6, 3, 6], [10, 15, 10]),
            box([3, 12, 7.5], [13, 14, 8.5], "#iron", name="arm"), box([2, 9, 7], [5, 13, 9], "#bronze", name="head"),
            box([11, 9, 7], [14, 13, 9], "#bronze", name="head_b")]


def jenny_frame():
    return [plinth()] + posts(9, "wood") + [
        box([0, 9, 0], [16, 10, 16], "#log", name="bed"),
        box([2, 10, 2], [5, 14, 6], "#wool", name="bobbin_a"), box([6, 10, 2], [9, 14, 6], "#wool", name="bobbin_b"),
        box([10, 10, 2], [13, 14, 6], "#wool", name="bobbin_c"), box([2, 10, 10], [14, 12, 14], "#wool", name="roving"),
        box([1, 14, 1], [15, 15, 3], "#bronze", name="guide_bar")]


def jenny_wheel():
    return [tan.shaft([6, 3, 6], [10, 13, 10]),
            box([2, 5, 7.5], [14, 7, 8.5], "#bronze", name="spoke_x"), box([7.5, 5, 2], [8.5, 7, 14], "#bronze", name="spoke_z"),
            box([4, 4, 4], [12, 5, 12], "#log", name="rim"), box([6, 7, 6], [10, 9, 10], "#bronze", name="hub")]


def machines():
    tan.machine("bell_foundry", tex("spruce_planks", "stripped_spruce_log"), foundry_frame(), ("casing", "bronze", "melt", "log"),
                "mould", foundry_mould(), ("axis", "axis_top", "bronze", "melt"))
    tan.machine("stamp_mill", tex("oak_planks", "stripped_oak_log"), stamp_frame(), ("casing", "stone", "log", "iron"),
                "camshaft", stamp_camshaft(), ("axis", "axis_top", "bronze", "iron"))
    tan.machine("riveting_bench", tex("dark_oak_planks", "stripped_dark_oak_log"), riveting_frame(), ("casing", "bronze", "log", "iron", "plate"),
                "hammer", riveting_hammer(), ("axis", "axis_top", "iron", "bronze"))
    tan.machine("spinning_jenny", tex("birch_planks", "stripped_birch_log"), jenny_frame(), ("casing", "wood", "log", "wool", "bronze"),
                "wheel", jenny_wheel(), ("axis", "axis_top", "bronze", "log"))
    pick = [mod(m) for m in MACHINES + ["tree_feller"] + DECOR]
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", pick)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def entries(inputs):
    out = []
    for i, n in inputs:
        out += [item(i) for _ in range(n)]
    return out


def shaped(path, pattern, key, out, count=1):
    recipe("crafting/trades/" + path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                                       "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                       "result": result(out, count)})


def recipes():
    # Bronze benches: gated bronze plates + the Thermal Mechanism + the bench's own tool + Bronze Casing (no Andesite shortcut)
    base = {"P": PLATE, "M": "thermal_mechanism", "S": "create:shaft", "C": "bronze_casing"}
    for machine, tool in (("bell_foundry", "minecraft:bell"), ("stamp_mill", "minecraft:hopper"),
                          ("riveting_bench", "minecraft:anvil"), ("spinning_jenny", "spinning_wheel")):
        shaped(machine, ["PMP", "SRS", "PCP"], {**base, "R": tool}, machine)
    shaped("tree_feller", ["PMP", "SRS", "PCP"], {**base, "R": "create:mechanical_saw"}, "tree_feller")
    for rtype, table in (("bell_founding", BELLS), ("stamp_milling", STAMP), ("bronze_riveting", RIVETING), ("jenny_spinning", JENNY)):
        for rid, (inputs, out, count, ticks) in table.items():
            processing(mod(rtype), "%s/trades/%s" % (rtype, rid), entries(inputs), [result(out, count)], ticks)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + ["tree_feller"] + DECOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("bell_foundry", "root", "place", "bell_foundry", "task", "Cast in Bronze", "Place a Bell Foundry"),
    ("handbell", "bell_foundry", "own", ["handbell"], "task", "Ring a Ding", "Cast a Handbell"),
    ("cast_bells", "bell_foundry", "own", ["ship_bell", "church_bell", "gong"], "goal", "For Whom the Bell Tolls",
     "Cast a Ship's Bell, Church Bell or Gong"),
    ("stamp_mill", "root", "place", "stamp_mill", "task", "Stamp of Approval", "Place a Stamp Mill"),
    ("stamped_powder", "stamp_mill", "own", ["black_powder"], "task", "Powder Keg Party", "Stamp some Black Powder"),
    ("riveting_bench", "root", "place", "riveting_bench", "task", "Rivet Rouser", "Place a Riveting Bench"),
    ("riveted_plates", "riveting_bench", "own", ["riveted_plate", "boiler_plate", "riveted_pillar"], "goal", "Hold It Together",
     "Rivet a Riveted Plate, Boiler Plate or Riveted Pillar"),
    ("spinning_jenny", "root", "place", "spinning_jenny", "task", "Spin Doctor", "Place a Spinning Jenny"),
    ("jenny_yarn", "spinning_jenny", "own", ["wool_yarn", "hemp_twine", "linen_thread"], "task", "Many Threads", "Spin fibre into thread"),
    ("tree_feller", "root", "place", "tree_feller", "goal", "Timber!", "Place a Tree Feller"),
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
    L[I + "handbell"] = "Handbell"
    names = {"bell_foundry": "Bell Foundry", "stamp_mill": "Stamp Mill", "riveting_bench": "Riveting Bench", "spinning_jenny": "Spinning Jenny",
             "tree_feller": "Tree Feller", "riveted_plate": "Riveted Plate", "boiler_plate": "Boiler Plate", "riveted_pillar": "Riveted Pillar",
             "ship_bell": "Ship's Bell", "church_bell": "Church Bell", "gong": "Gong"}
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    three = "It has 3 input slots and 9 output slots."
    tip(B + "bell_foundry", "A _Bronze_ bench that casts Handbells, Bells, Ship's Bells, Church Bells and Gongs.", bench,
        ["Casts what is put in, faster the faster it turns. " + three, stall])
    tip(B + "stamp_mill", "A _Bronze_ bench of iron stamps that makes more Black Powder than the Mortar and Pestle.", bench,
        ["Stamps what is put in, faster the faster it turns. " + three, stall])
    tip(B + "riveting_bench", "A _Bronze_ bench that rivets Bronze Plates into Riveted Plate blocks.", bench,
        ["Rivets what is put in, faster the faster it turns. " + three, stall])
    tip(B + "spinning_jenny", "A _Bronze_ bench that spins four fibres at once: more thread, faster than the Spinning Wheel.", bench,
        ["Spins what is put in, faster the faster it turns. " + three, stall])
    tip(B + "tree_feller", "A _kinetic_ saw that fells the natural tree in front of it.",
        ["When turned by a shaft through its sides at %d RPM or more" % FELLER_MIN_SPEED, "When the block in front is a log of a natural tree"],
        ["Looks at the block in front once every %d ticks (no other scanning) and takes %d stress per RPM." % (FELLER_CHECK, FELLER_STRESS),
         "Fells the whole tree at once (up to %d logs) and rests %d ticks. Leaves are left to decay; logs touching no natural leaves are never cut."
         % (FELLER_MAX_LOGS, FELLER_COOLDOWN)])
    tip(I + "handbell", "Right-click to ring it.")
    tip(B + "riveted_plate", "Bronze plates held with rivets.")
    tip(B + "boiler_plate", "Sooty, heavy riveted boiler plating.")
    tip(B + "riveted_pillar", "A riveted girder that can be placed on its side.")
    tip(B + "ship_bell", "A small cast bell. Right-click to ring it.")
    tip(B + "church_bell", "A big cast bell in a timber frame. Right-click to ring it.")
    tip(B + "gong", "A hanging bronze gong. Right-click to strike it.")

    for k, v in {"bell_founding": "Bell Founding", "stamp_milling": "Stamp Milling", "bronze_riveting": "Bronze Riveting", "jenny_spinning": "Jenny Spinning"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    b = BELLS
    L[K + "bell_foundry"] = ("The Bell Foundry casts a Handbell from 2 Bronze Plates and a Leather Strap (%d ticks), a Bell from 3 Bronze Ingots and a Stick (%d), "
                             "a Ship's Bell from a Bell, 2 Plates and Tarred Rope (%d), a Church Bell from a Bell, 4 Ingots and 2 Plates (%d) and a Gong "
                             "from 4 Plates and 2 Chains (%d). Nothing here melts back." %
                             (b["handbell"][3], b["bell"][3], b["ship_bell"][3], b["church_bell"][3], b["gong"][3]))
    L[K + "handbell"] = "Cast at the Bell Foundry. Right-click to ring it (%d tick cooldown)." % HANDBELL_COOLDOWN
    L[K + "cast_bells"] = "Cast at the Bell Foundry. Right-click one to ring it: the Ship's Bell is bright, the Church Bell deep, the Gong deepest."
    s = STAMP
    L[K + "stamp_mill"] = ("The Stamp Mill makes 3 Black Powder (the Mortar and Pestle makes 2) from Sulfur, Bone Meal and Charcoal (%d ticks) or Coal (%d), or from "
                           "Sulfur, Charcoal and Bone Char (%d)." %
                           (s["black_powder_charcoal"][3], s["black_powder_coal"][3], s["black_powder_char"][3]))
    r = RIVETING
    L[K + "riveting_bench"] = ("The Riveting Bench rivets 4 Bronze Plates and 2 Bronze Blind Rivets into 4 Riveted Plates (%d ticks), 4 Riveted Plates and a Coal into "
                               "4 Boiler Plates (%d) and 2 Riveted Plates and a Bronze Ingot into 2 Riveted Pillars (%d)." %
                               (r["riveted_plate"][3], r["boiler_plate"][3], r["riveted_pillar"][3]))
    L[K + "riveted_plates"] = "Riveted at the Riveting Bench. Decor only: nothing turns them back into metal."
    j = JENNY
    L[K + "spinning_jenny"] = ("The Spinning Jenny spins 4 Retted Hemp into 8 Hemp Twine (%d ticks), 4 Retted Flax into 8 Linen Thread (%d), 4 Wool Roving into 6 "
                               "Wool Yarn (%d) and 4 Wool into 8 Wool Yarn (%d). The Spinning Wheel spins one batch at a time." %
                               (j["hemp_twine"][3], j["linen_thread"][3], j["wool_yarn_roving"][3], j["wool_yarn_wool"][3]))
    L[K + "tree_feller"] = ("The Tree Feller faces the way you looked when you placed it; a shaft turns it from the side at %d RPM or more (%d stress per RPM). "
                            "Every %d ticks it looks at the one block in front; if that is a log of a natural tree (logs touching leaves nobody placed) it "
                            "fells the whole tree, up to %d logs, and rests %d ticks. The drops fall where the logs stood." %
                            (FELLER_MIN_SPEED, FELLER_STRESS, FELLER_CHECK, FELLER_MAX_LOGS, FELLER_COOLDOWN))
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
    print("trades chat 9: bronze works assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
