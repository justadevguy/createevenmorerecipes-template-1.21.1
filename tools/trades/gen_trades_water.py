#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 7 (water and rails): two Workshop-base benches - the Andesite Sand Filter Bed (Water into
Potable Water through sand, gravel and charcoal; the first bench with an output tank) and the Brass Boatwright's Bench (boats, Ship's
Wheel, Lifebuoy, Ship's Anchor) - and four machines that are not benches: the Minecart Station (loads / unloads chest and hopper
minecarts), the Archimedes Screw (kinetic water lift), the Water Clock (redstone timer run by water) and the Portcullis Winch (with
the Portcullis Grille it lowers and raises). Also three decor blocks and the crafting recipes.
Writes models, blockstates, loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit what it writes. A rerun
leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_water.py   (after gen_trades_crafts.py and the earlier trades generators)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/water/Waterworks.java` and the block entity classes:
change both.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, fresult, item, mod,  # noqa: E402
                           processing, result, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block  # noqa: E402
from gen_trades_crafts import entries, legs, plinth, shaped, shapeless, tex, walls  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, SCREW_STRESS, WINCH_STRESS = 4, 3, 2          # SU per RPM (Waterworks)
# Minecart Station (MinecartStationBlockEntity): ITEMS items every INTERVAL ticks
STATION_INTERVAL, STATION_ITEMS = 8, 8
# Archimedes Screw (ArchimedesScrewBlockEntity)
SCREW_CAPACITY, SCREW_RATE = 1000, 5                  # mB tank, mB per second per RPM
# Water Clock (WaterClockBlockEntity)
CLOCK_CAPACITY, CLOCK_PULSE_VOLUME, CLOCK_PULSE_TICKS = 1000, 250, 2
CLOCK_RATES = [1, 2, 4]                               # mB per tick: slow, medium, fast
# Portcullis Winch (PortcullisWinchBlockEntity)
WINCH_STORED, WINCH_REACH, WINCH_STEP_BASE, WINCH_MIN_STEP = 32, 16, 96, 4
# Sand Filter Bed (2000 mB water tank in, 2000 mB output tank): id -> (inputs, mB of water in, mB of Potable Water out, ticks)
FILTER_WATER = 1000
FILTER = {
    "potable_water": ([("minecraft:sand", 1), ("minecraft:gravel", 1), ("minecraft:charcoal", 1)], FILTER_WATER, FILTER_WATER, 200),
    "potable_water_bone_char": ([("minecraft:sand", 1), ("minecraft:gravel", 1), ("bone_char", 1)], FILTER_WATER, FILTER_WATER, 120),
}
# Brass Boatwright's Bench
WOODS = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry"]
BOAT_TICKS = 100
BOATS = {}
for _w in WOODS:
    BOATS[_w + "_boat"] = ([("minecraft:%s_planks" % _w, 4), ("tarred_rope", 1)], [("minecraft:%s_boat" % _w, 1)], BOAT_TICKS)
BOATS["bamboo_raft"] = ([("minecraft:bamboo_planks", 4), ("tarred_rope", 1)], [("minecraft:bamboo_raft", 1)], BOAT_TICKS)
BOATS["ship_wheel"] = ([("create:brass_sheet", 1), ("minecraft:stick", 4), ("create:brass_nugget", 1)], [("ship_wheel", 1)], 120)
BOATS["lifebuoy"] = ([("tarred_rope", 2), ("minecraft:white_wool", 2), ("minecraft:red_dye", 1)], [("lifebuoy", 1)], 100)
BOATS["ship_anchor"] = ([("#c:plates/iron", 3), ("tarred_rope", 1)], [("ship_anchor", 1)], 140)

MACHINES = ["sand_filter_bed", "boatwrights_bench"]
OTHERS = ["minecart_station", "archimedes_screw", "water_clock", "portcullis_winch", "portcullis_grille"]
DECOR = ["ship_wheel", "lifebuoy", "ship_anchor"]


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def station_assets():
    """The Minecart Station (facing north: the rail is on the north side): a casing body, an iron chute towards the rail and a lamp on
    top that is lime while loading and orange while unloading."""
    for state, lamp in (("load", "#lime"), ("unload", "#orange")):
        els = [box([0, 0, 4], [16, 10, 16], "#casing", name="body"), box([3, 3, 0], [13, 8, 4], "#iron", name="chute"),
               box([5, 10, 7], [11, 12, 13], lamp, name="lamp"), box([0, 0, 2], [16, 3, 4], "#casing", name="lip")]
        dec.model("block/minecart_station_" + state, {"parent": "minecraft:block/block", "textures": {
            "casing": "create:block/andesite_casing", "iron": "minecraft:block/iron_block", "lime": "minecraft:block/lime_concrete",
            "orange": "minecraft:block/orange_concrete", "particle": "create:block/andesite_casing"}, "elements": els})
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for unload, state in (("false", "load"), ("true", "unload")):
            v = {"model": dec.mdl("minecart_station_" + state)}
            if rot:
                v["y"] = rot
            variants["facing=%s,unload=%s" % (facing, unload)] = v
    dec.blockstate("minecart_station", {"variants": variants})
    dec.item_model("minecart_station", dec.mdl("minecart_station_load"))
    dec.loot("minecart_station")


def shaft_block(bid, elements, textures):
    """A kinetic block whose shaft (drawn by the renderer) runs through the facing axis: north / south as modelled, east / west turned."""
    dec.model("block/" + bid, {"parent": "minecraft:block/block", "textures": textures, "elements": elements})
    variants = {}
    for facing, rot in (("north", 0), ("south", 0), ("east", 90), ("west", 90)):
        v = {"model": dec.mdl(bid)}
        if rot:
            v["y"] = rot
        variants["facing=" + facing] = v
    dec.blockstate(bid, {"variants": variants})
    dec.item_model(bid, dec.mdl(bid))
    dec.loot(bid)


def screw_assets():
    """The Archimedes Screw: an upright wooden tube with iron bands and a pair of collars where the shaft goes through."""
    els = [box([4, 0, 4], [12, 16, 12], "#wood", name="tube"), box([3, 0, 3], [13, 2, 13], "#iron", name="band_bottom"),
           box([3, 14, 3], [13, 16, 13], "#iron", name="band_top"), box([3, 5, 3], [13, 6.5, 13], "#iron", name="band_mid_a"),
           box([3, 9.5, 3], [13, 11, 13], "#iron", name="band_mid_b"), box([5, 6, 1], [11, 10, 4], "#casing", name="collar_n"),
           box([5, 6, 12], [11, 10, 15], "#casing", name="collar_s")]
    shaft_block("archimedes_screw", els, {"wood": "minecraft:block/stripped_oak_log", "iron": "minecraft:block/iron_block",
                                          "casing": "create:block/andesite_casing", "particle": "minecraft:block/stripped_oak_log"})


def winch_assets():
    """The Portcullis Winch: a frame with a rope drum between two cheeks; the shaft goes through the drum."""
    els = [box([2, 3, 0], [14, 14, 2], "#casing", name="cheek_n"), box([2, 3, 14], [14, 14, 16], "#casing", name="cheek_s"),
           box([3, 5, 2], [13, 12, 14], "#log", name="drum"), box([2, 0, 2], [14, 3, 14], "#casing", name="base"),
           box([4, 12, 5], [12, 13, 11], "#rope", name="coil")]
    shaft_block("portcullis_winch", els, {"casing": "create:block/andesite_casing", "log": "minecraft:block/stripped_spruce_log",
                                          "rope": "minecraft:block/hay_block_side", "particle": "create:block/andesite_casing"})


def clock_assets():
    """The Water Clock: a pedestal, an upper glass vessel with water, a spigot and a lower vessel; the lamp lights while it pulses."""
    tex_keys = {"wood": "minecraft:block/spruce_planks", "glass": "minecraft:block/light_blue_stained_glass",
                "water": "minecraft:block/light_blue_concrete", "copper": "minecraft:block/copper_block", "particle": "minecraft:block/spruce_planks"}
    for state, lamp in (("off", "minecraft:block/redstone_lamp"), ("on", "minecraft:block/redstone_block")):
        els = [box([2, 0, 2], [14, 2, 14], "#wood", name="base"),
               box([4, 2, 4], [12, 3.5, 12], "#water", name="lower_water"), box([7, 5, 7], [9, 8, 9], "#copper", name="spigot"),
               box([5, 8, 5], [11, 13, 11], "#water", name="upper_water"),
               box([3, 15, 3], [13, 16, 13], "#wood", name="lid"), box([14, 5, 7], [15.5, 7, 9], "#lamp", name="lamp"),
               # The glass last: the inventory and Ponder do not sort see-through faces.
               box([3, 2, 3], [13, 5, 13], "#glass", name="lower"), box([4, 8, 4], [12, 15, 12], "#glass", name="upper")]
        dec.model("block/water_clock_" + state, {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                                                 "textures": {**tex_keys, "lamp": lamp}, "elements": els})
    dec.blockstate("water_clock", {"variants": {"powered=false": {"model": dec.mdl("water_clock_off")},
                                                "powered=true": {"model": dec.mdl("water_clock_on")}}})
    dec.item_model("water_clock", dec.mdl("water_clock_off"))
    dec.loot("water_clock")


def grille_assets():
    """The Portcullis Grille (runs along X, four pixels thick in Z): vertical bars between two rails; axis=z turned."""
    els = [box([0, 2, 6], [16, 4, 10], "#iron", name="rail_bottom"), box([0, 12, 6], [16, 14, 10], "#iron", name="rail_top")]
    for k, x in enumerate((1, 5, 9, 13)):
        els.append(box([x, 0, 7], [x + 2, 16, 9], "#iron", name="bar_%d" % k))
    dec.model("block/portcullis_grille", {"parent": "minecraft:block/block", "textures": {
        "iron": "minecraft:block/iron_block", "particle": "minecraft:block/iron_block"}, "elements": els})
    dec.blockstate("portcullis_grille", {"variants": {"axis=x": {"model": dec.mdl("portcullis_grille")},
                                                      "axis=z": {"model": dec.mdl("portcullis_grille"), "y": 90}}})
    dec.item_model("portcullis_grille", dec.mdl("portcullis_grille"))
    dec.loot("portcullis_grille")


def decor_assets():
    # Ship's Wheel: a rim, eight spokes and handles on the back of the block
    wheel = [box([6, 6, 13], [10, 10, 16], "#w", name="hub"), box([1, 7, 14], [15, 9, 15], "#w", name="spoke_h"),
             box([7, 1, 14], [9, 15, 15], "#w", name="spoke_v"), box([2, 2, 14], [14, 3, 15], "#w", name="rim_s"),
             box([2, 13, 14], [14, 14, 15], "#w", name="rim_n"), box([2, 3, 14], [3, 13, 15], "#w", name="rim_w"),
             box([13, 3, 14], [14, 13, 15], "#w", name="rim_e"), box([0, 7, 13], [2, 9, 15], "#b", name="grip_w"),
             box([14, 7, 13], [16, 9, 15], "#b", name="grip_e"), box([7, 0, 13], [9, 2, 15], "#b", name="grip_s"),
             box([7, 14, 13], [9, 16, 15], "#b", name="grip_n")]
    box_block("ship_wheel", wheel, {"w": "minecraft:block/dark_oak_planks", "b": "create:block/brass_casing", "particle": "minecraft:block/dark_oak_planks"})
    # Lifebuoy: a ring of red and white quarters on the wall
    ring = [box([4, 12, 14], [12, 14, 16], "#r", name="top"), box([4, 2, 14], [12, 4, 16], "#r", name="bottom"),
            box([2, 4, 14], [4, 12, 16], "#r", name="left"), box([12, 4, 14], [14, 12, 16], "#r", name="right"),
            box([2, 12, 14], [4, 14, 16], "#w", name="corner_nw"), box([12, 12, 14], [14, 14, 16], "#w", name="corner_ne"),
            box([2, 2, 14], [4, 4, 16], "#w", name="corner_sw"), box([12, 2, 14], [14, 4, 16], "#w", name="corner_se")]
    box_block("lifebuoy", ring, {"r": "minecraft:block/red_wool", "w": "minecraft:block/white_wool", "particle": "minecraft:block/red_wool"})
    # Ship's Anchor: shank, stock, ring and the curved crown with two flukes
    anchor = [box([7, 0, 7], [9, 14, 9], "#i", name="shank"), box([3, 11, 7], [13, 13, 9], "#i", name="stock"),
              box([6, 14, 7], [10, 16, 9], "#i", name="ring"), box([3, 1, 7], [13, 3, 9], "#i", name="crown"),
              box([3, 3, 7], [5, 6, 9], "#i", name="fluke_w"), box([11, 3, 7], [13, 6, 9], "#i", name="fluke_e")]
    box_block("ship_anchor", anchor, {"i": "minecraft:block/iron_block", "particle": "minecraft:block/iron_block"})
    station_assets()
    screw_assets()
    winch_assets()
    clock_assets()
    grille_assets()
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def filter_frame():
    return [plinth()] + legs(4, "log") + walls(4, 12, "wood", "bed") + [
        box([2, 4, 2], [14, 6, 14], "#gravel", name="gravel"), box([2, 6, 2], [14, 7, 14], "#charcoal", name="charcoal"),
        box([2, 7, 2], [14, 10, 14], "#sand", name="sand"), box([2, 10, 2], [14, 11.5, 14], "#water", name="water"),
        box([6, 5, 14], [10, 7, 16], "#iron", name="outlet"), box([6, 12, 1], [10, 15, 5], "#iron", name="inlet")]


def filter_paddle():
    return [tan.shaft([6, 3, 6], [10, 13, 10]), box([3, 11, 7.5], [13, 12, 8.5], "#wood", name="blade_x"),
            box([7.5, 11, 3], [8.5, 12, 13], "#wood", name="blade_z")]


def boat_frame():
    return [plinth()] + legs(8, "log") + [box([0, 8, 0], [16, 10, 16], "#wood", name="top"),
                                          box([2, 10, 4], [14, 11, 12], "#dark", name="hull_floor"),
                                          box([2, 11, 4], [14, 13, 5], "#dark", name="hull_n"), box([2, 11, 11], [14, 13, 12], "#dark", name="hull_s"),
                                          box([14, 11, 6], [16, 12, 10], "#dark", name="bow"), box([1, 10, 1], [4, 14, 4], "#brass", name="post"),
                                          box([12, 10, 12], [15, 12, 15], "#iron", name="vice")]


def boat_windlass():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([4, 10, 4], [12, 13, 12], "#log", name="drum"),
            box([3, 11, 7.5], [13, 12, 8.5], "#cloth", name="rope")]


def machines():
    extra = {"sand": "minecraft:block/sand", "gravel": "minecraft:block/gravel", "charcoal": "minecraft:block/coal_block",
             "water": "minecraft:block/light_blue_concrete"}
    tan.machine("sand_filter_bed", tex("oak_planks", "stripped_oak_log", extra), filter_frame(),
                ("casing", "wood", "log", "gravel", "charcoal", "sand", "water", "iron"), "paddle", filter_paddle(), ("axis", "axis_top", "wood"))
    tan.machine("boatwrights_bench", tex("spruce_planks", "stripped_spruce_log", {"casing": "create:block/brass_casing"}), boat_frame(),
                ("casing", "wood", "log", "dark", "brass", "iron"), "windlass", boat_windlass(), ("axis", "axis_top", "log", "cloth"))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json",
               [mod(m) for m in MACHINES] + [mod(o) for o in OTHERS] + [mod("ship_anchor")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("ship_wheel")])


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("sand_filter_bed", "minecraft:sand"), ("minecart_station", "minecraft:hopper"), ("archimedes_screw", "minecraft:bucket"),
                       ("water_clock", "minecraft:glass_bottle"), ("portcullis_winch", "minecraft:chain")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)
    # The one Brass bench: Create's Precision Mechanism + brass plates + a Brass Casing (no Bronze, no Thermal Mechanism)
    shaped("boatwrights_bench", ["BMB", "SXS", "BCB"], {"B": "#c:plates/brass", "M": "create:precision_mechanism", "S": "create:shaft",
                                                       "X": "#minecraft:boats", "C": "create:brass_casing"}, "boatwrights_bench")
    shaped("portcullis_grille", ["BSB", "BSB", "BSB"], {"B": "minecraft:iron_bars", "S": "minecraft:stick"}, "portcullis_grille", 3)
    for rid, (inputs, water, out, ticks) in FILTER.items():
        processing(mod("filtering"), "filtering/trades/" + rid, entries(inputs) + [fluid("minecraft:water", water)],
                   [fresult("potable_water", out)], ticks)
    for rid, (inputs, outs, ticks) in BOATS.items():
        processing(mod("boatbuilding"), "boatbuilding/trades/" + rid, entries(inputs), [result(o, c) for o, c in outs], ticks)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in MACHINES + OTHERS + DECOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("sand_filter_bed", "root", "place", "sand_filter_bed", "task", "Clear as Water", "Place a Sand Filter Bed"),
    ("boatwrights_bench", "root", "place", "boatwrights_bench", "goal", "Shipshape", "Place a Brass Boatwright's Bench"),
    ("ship_fittings", "boatwrights_bench", "own", ["ship_wheel", "lifebuoy", "ship_anchor"], "task", "Man the Helm",
     "Make a Ship's Wheel, Lifebuoy or Ship's Anchor"),
    ("minecart_station", "root", "place", "minecart_station", "task", "Cargo Handling", "Place a Minecart Station"),
    ("archimedes_screw", "root", "place", "archimedes_screw", "task", "Eureka", "Place an Archimedes Screw"),
    ("water_clock", "root", "place", "water_clock", "task", "Drip, Drip, Drip", "Place a Water Clock"),
    ("portcullis_winch", "root", "place", "portcullis_winch", "goal", "Hold the Gate", "Place a Portcullis Winch"),
    ("portcullis_grille", "portcullis_winch", "own", ["portcullis_grille"], "task", "Raise the Grille", "Craft a Portcullis Grille"),
]


# ---- Lang ------------------------------------------------------------------------------------------------------------------

def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B = "block." + MOD + "."
    names = {"sand_filter_bed": "Sand Filter Bed", "boatwrights_bench": "Brass Boatwright's Bench", "minecart_station": "Minecart Station",
             "archimedes_screw": "Archimedes Screw", "water_clock": "Water Clock", "portcullis_winch": "Portcullis Winch",
             "portcullis_grille": "Portcullis Grille", "ship_wheel": "Ship's Wheel", "lifebuoy": "Lifebuoy", "ship_anchor": "Ship's Anchor"}
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    three = "It has 3 input slots and 9 output slots."
    tip(B + "sand_filter_bed", "Filters _Water_ through sand, gravel and charcoal into Potable Water.", bench + ["With pipes"],
        ["Filters what is put in, faster the faster it turns. " + three + " Water comes in through pipes on any side but the shaft (2,000 mB tank).",
         stall, "Potable Water comes out into a 2,000 mB tank that pipes drain."])
    tip(B + "boatwrights_bench", "A _Brass_ bench for boats, rafts, Ship's Wheels, Lifebuoys and Ship's Anchors.", bench,
        ["Builds what is put in, faster the faster it turns. " + three, stall])
    tip(B + "minecart_station", "Loads or unloads a _chest or hopper minecart_ on the rail beside it. The inventory goes on its back.",
        ["Without a redstone signal", "With an empty hand", "A comparator"],
        ["Moves up to %d items every %d ticks." % (STATION_ITEMS, STATION_INTERVAL), "Switches between loading and unloading.",
         "Reads how full the cart is (0 to 15)."])
    tip(B + "archimedes_screw", "A _kinetic water lift_. It draws water from the source below and pushes it into the container above.",
        ["When a shaft turns it over water"],
        ["Lifts %d mB per second per RPM into a %s mB tank. The source is not used up." % (SCREW_RATE, format(SCREW_CAPACITY, ","))])
    tip(B + "water_clock", "A redstone timer run by _water_: fill it and it drips.",
        ["With water in it", "With an empty hand", "A comparator"],
        ["Drains %s mB per tick and pulses redstone every %d mB." % (" / ".join(str(r) for r in CLOCK_RATES), CLOCK_PULSE_VOLUME),
         "Cycles the rate: slow, medium, fast.", "Reads the water level (0 to 15)."])
    tip(B + "portcullis_winch", "A kinetic winch that lowers and raises a _portcullis_ of grilles under it.",
        ["Without a redstone signal", "With a redstone signal", "With grilles in hand", "With sneak and an empty hand"],
        ["Lowers grilles from its stock, one at a time, up to %d blocks." % WINCH_REACH,
         "Hauls the grilles back up into its stock (%d at most)." % WINCH_STORED, "Adds one to the stock (sneak: the whole stack).",
         "Takes one grille out of the stock."])
    tip(B + "portcullis_grille", "A wall of iron bars the Portcullis Winch lowers and raises.")
    tip(B + "ship_wheel", "A ship's wheel for the wall.")
    tip(B + "lifebuoy", "A red and white lifebuoy for the wall.")
    tip(B + "ship_anchor", "A heavy iron anchor, only for show.")

    L["createevenmorerecipes.minecart_station.load"] = "Minecart Station: loading the cart"
    L["createevenmorerecipes.minecart_station.unload"] = "Minecart Station: unloading the cart"
    L["createevenmorerecipes.water_clock.rate"] = "Water Clock: rate %s, a pulse every %s s"
    L["createevenmorerecipes.portcullis_winch.stock"] = "Portcullis Winch: %s / %s grilles in stock"

    L["createevenmorerecipes.recipe.filtering"] = "Filtering"
    L["createevenmorerecipes.recipe.boatbuilding"] = "Boatbuilding"
    K = "createevenmorerecipes.info.trades."
    f = FILTER
    L[K + "sand_filter_bed"] = ("The Sand Filter Bed filters %s mB of Water through a Sand, a Gravel and a Charcoal into %s mB of Potable Water (%d ticks); "
                                "a Bone Char in place of the Charcoal is faster (%d). It holds 2,000 mB of water in and 2,000 mB of Potable Water out, "
                                "so Potable Water needs no Water Treatment Tower." %
                                (format(FILTER_WATER, ","), format(FILTER_WATER, ","), f["potable_water"][3], f["potable_water_bone_char"][3]))
    L[K + "boatwrights_bench"] = ("The Brass Boatwright's Bench (Create's Precision Mechanism, no Bronze) builds a boat from 4 planks of one wood and a Tarred Rope "
                                  "(%d ticks; all 8 woods and the Bamboo Raft), a Ship's Wheel from a Brass Sheet, 4 Sticks and a Brass Nugget (%d), a Lifebuoy "
                                  "from 2 Tarred Rope, 2 White Wool and Red Dye (%d) and a Ship's Anchor from 3 iron plates and a Tarred Rope (%d)." %
                                  (BOAT_TICKS, BOATS["ship_wheel"][2], BOATS["lifebuoy"][2], BOATS["ship_anchor"][2]))
    L[K + "minecart_station"] = ("Put it beside a rail with an inventory (a chest, a barrel, a belt end) on its back. A chest or hopper minecart on the rail in front "
                                 "is loaded from the inventory, or unloaded into it after an empty-hand click, %d items every %d ticks. A redstone signal pauses it; "
                                 "a comparator reads how full the cart is. It faces the rail beside it when you place it." % (STATION_ITEMS, STATION_INTERVAL))
    L[K + "archimedes_screw"] = ("A shaft through the block turns it (%d SU per RPM). Over a water source or a waterlogged block it lifts %d mB per second per RPM "
                                 "into a %s mB tank, and every 4 ticks pushes the tank into the fluid container above it (a tank, a cauldron-like block, a pipe). "
                                 "Pipes and neighbours can also take water from its top and sides. The source is never used up." %
                                 (SCREW_STRESS, SCREW_RATE, format(SCREW_CAPACITY, ",")))
    secs = [CLOCK_PULSE_VOLUME / r / 20 for r in CLOCK_RATES]
    L[K + "water_clock"] = ("Fill it with a bucket or pipes (%s mB of water). It drains %s mB per tick (slow, medium, fast: an empty-hand click cycles) and pulses "
                            "redstone for %d ticks every %d mB: %g, %g or %g seconds between pulses. A comparator reads the water level, 0 to 15." %
                            (format(CLOCK_CAPACITY, ","), " / ".join(str(r) for r in CLOCK_RATES), CLOCK_PULSE_TICKS, CLOCK_PULSE_VOLUME, *secs))
    L[K + "portcullis_winch"] = ("A shaft through the block turns it (%d SU per RPM); the gate runs along the shaft. Without a redstone signal it lowers grilles "
                                 "from its stock, one every %d / RPM ticks (at least %d), up to %d blocks below it or until something is in the way; with a signal "
                                 "it hauls them up into the stock again (%d at most). Right-click with grilles to stock it, sneak with an empty hand to take one out. "
                                 "Grilles craft from 6 Iron Bars and 3 Sticks (3 grilles)." %
                                 (WINCH_STRESS, WINCH_STEP_BASE, WINCH_MIN_STEP, WINCH_REACH, WINCH_STORED))
    L[K + "water_decor"] = "Ship's Wheels, Lifebuoys and Ship's Anchors are decor from the Boatwright's Bench."
    L.update(build_advancements(TREE))
    return L


def main():
    decor_assets()
    machines()
    recipes()
    tags()
    write_lang(lang())
    print("trades chat 7: water and rails assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
