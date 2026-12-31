#!/usr/bin/env python3
"""Pyro update, chat 10 (Upgrades, Twins & Decor): the Compressed twins of the four Workshop machines, five engines and three burners,
the Turbocharger, Nitrous Injector, Exhaust Recuperator, Catalytic Converter and five decor blocks. Writes models, blockstates, loot,
recipes, tags, lang, JEI info text and advancements. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat10.py   (after gen_pyro_chat1..9.py: the twins copy their models)
Numbers are mirrored by `pyro/upgrades/`, `PyroEngines` and `BurnerBlockEntity`: change both.
"""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "frontier2"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import ASSETS, MOD, MODID_DATA, DATA, append_tag, build_advancements, mod, write_json, write_lang  # noqa: E402
from gen_pyro_chat1 import shaped  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
import gen_f2_tiers as f2  # noqa: E402
from workshop_common import ASSETS as ASSET_DIR, box  # noqa: E402

f2.TEX_DIR = "pyro/tiers"

# (base id, name, spinning part)
MACHINES = [("fuel_briquette_press", "Fuel Briquette Press", "flywheel"), ("star_roller", "Star Roller", "drum"),
            ("rocket_roller", "Rocket Roller", "drum"), ("dynamite_roller", "Dynamite Roller", "drum")]
ENGINES = [("stirling_engine", "Stirling Engine"), ("two_stroke_engine", "Two-Stroke Engine"), ("gas_engine", "Gas Engine"),
           ("rotary_engine", "Rotary Engine"), ("cogeneration_unit", "Cogeneration Unit")]
BURNERS = [("pellet_burner", "Pellet Burner"), ("gas_burner", "Gas Burner"), ("oil_burner", "Oil Burner")]
UPGRADES = ["turbocharger", "nitrous_injector", "exhaust_recuperator", "catalytic_converter"]
DECOR = ["fire_grate", "andirons", "stove_pipe", "cinder_block", "firebrick_hearth"]


def sides(tex, **faces):
    d = {f: tex for f in ("north", "east", "south", "west", "up", "down")}
    d.update(faces)
    return d


def gold_twin(base, full):
    """Copies the plain block's blockstate and models under compressed_<base> with a gold band round the bottom (and the top)."""
    new = "compressed_" + base
    state = (ASSET_DIR / "blockstates" / (base + ".json")).read_text()
    (ASSET_DIR / "blockstates" / (new + ".json")).write_text(state.replace("block/%s\"" % base, "block/%s\"" % new)
                                                             .replace("block/%s_lit\"" % base, "block/%s_lit\"" % new))
    depth = 16.1 if full else 13.1
    bands = [box([-0.1, -0.05, -0.1], [16.1, 1.5, depth], sides("#frame"), name="band")]
    if full:
        bands.append(box([-0.1, 14.5, -0.1], [16.1, 16.05, depth], sides("#frame"), name="top_band"))
    for suffix in ("", "_lit"):
        doc = json.loads((ASSET_DIR / "models/block" / (base + suffix + ".json")).read_text())
        doc["textures"]["frame"] = "minecraft:block/gold_block"
        doc["elements"] += bands
        write_json(ASSET_DIR / "models/block" / (new + suffix + ".json"), doc)
    dec.item_model(new, dec.mdl(new))


def twins():
    for base, _, part in MACHINES:
        f2.assets("compressed", "compressed_" + base, base, [part])
    for base, _ in ENGINES:
        gold_twin(base, False)
        dec.loot("compressed_" + base)
    for base, _ in BURNERS:
        gold_twin(base, True)
        dec.loot("compressed_" + base)


def block_model(name, textures, elements, cutout=False):
    data = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if cutout:
        data["render_type"] = "minecraft:cutout"
    dec.model("block/" + name, data)


def single(name, textures, elements, **kw):
    block_model(name, textures, elements, **kw)
    dec.blockstate(name, {"variants": {"": {"model": dec.mdl(name)}}})
    dec.item_model(name, dec.mdl(name))
    dec.loot(name)


def upgrade_models():
    single("turbocharger", {"body": "minecraft:block/iron_block", "fan": "create:block/brass_casing", "particle": "minecraft:block/iron_block"},
           [box([1, 0, 1], [15, 10, 15], sides("#body"), name="housing"), box([4, 10, 4], [12, 16, 12], sides("#fan"), name="intake")])
    single("nitrous_injector", {"tank": "minecraft:block/lapis_block", "cap": "minecraft:block/iron_block", "particle": "minecraft:block/lapis_block"},
           [box([3, 0, 3], [13, 13, 13], sides("#tank"), name="bottle"), box([6, 13, 6], [10, 16, 10], sides("#cap"), name="valve")])
    single("catalytic_converter", {"body": "minecraft:block/smooth_stone", "pipe": "minecraft:block/iron_block",
                                   "particle": "minecraft:block/smooth_stone"},
           [box([2, 2, 2], [14, 14, 14], sides("#body"), name="core"), box([5, 5, 0], [11, 11, 16], sides("#pipe"), name="pipe")])
    # the Recuperator carries Create's HeatLevel
    for lit in (False, True):
        tex = {"side": "create:block/copper_casing", "top": "minecraft:block/magma" if lit else "minecraft:block/iron_block",
               "particle": "create:block/copper_casing"}
        block_model("exhaust_recuperator" + ("_lit" if lit else ""), tex, [box([0, 0, 0], [16, 16, 16], sides("#side", up="#top"), name="body")])
    dec.blockstate("exhaust_recuperator", {"variants": {"blaze=" + h: {"model": dec.mdl(
        "exhaust_recuperator" + ("_lit" if h == "kindled" else ""))} for h in ("none", "smouldering", "fading", "kindled", "seething")}})
    dec.item_model("exhaust_recuperator", dec.mdl("exhaust_recuperator"))
    dec.loot("exhaust_recuperator")


def decor_models():
    iron = {"m": "minecraft:block/iron_block", "particle": "minecraft:block/iron_block"}
    bars = [box([x, 1, 0], [x + 2, 3, 16], sides("#m"), name="bar%d" % x) for x in (1, 5, 9, 13)]
    ends = [box([0, 0, z], [16, 1, z + 2], sides("#m"), name="rail%d" % z) for z in (1, 13)]
    single("fire_grate", iron, bars + ends)
    black = {"m": "minecraft:block/blackstone", "particle": "minecraft:block/blackstone"}
    dogs = [e for x in (2, 12) for e in (box([x, 0, 3], [x + 2, 10, 5], sides("#m"), name="post%d" % x),
                                          box([x, 2, 5], [x + 2, 4, 13], sides("#m"), name="log%d" % x))]
    single("andirons", black, dogs + [box([4, 3, 8], [12, 4, 10], sides("#m"), name="crossbar")])
    single("stove_pipe", {"m": "minecraft:block/blackstone_top", "particle": "minecraft:block/blackstone_top"},
           [box([4, 0, 4], [12, 16, 12], sides("#m"), name="pipe"), box([3.5, 6, 3.5], [12.5, 8, 12.5], sides("#m"), name="collar")])
    single("cinder_block", {"m": "minecraft:block/tuff_bricks", "particle": "minecraft:block/tuff_bricks"},
           [box([0, 0, 0], [16, 16, 16], sides("#m"), name="block")])
    single("firebrick_hearth", {"m": "minecraft:block/bricks", "bed": "minecraft:block/nether_bricks", "particle": "minecraft:block/bricks"},
           [box([0, 0, 0], [16, 6, 16], sides("#m", up="#bed"), name="slab")])


def recipes():
    bronze = mod("bronze_sheet_block")
    for base in [m[0] for m in MACHINES] + [e[0] for e in ENGINES] + [b[0] for b in BURNERS]:
        shaped("twins/compressed_" + base, ["SMS", "GXG", "SCS"], {"S": "bronze_sheet_block", "M": "thermal_mechanism", "G": "bronze_gear",
                                                                  "X": base, "C": "combustion_mechanism"}, "compressed_" + base)
    assert bronze
    steel = "#createevenmorerecipes:gated/plates/steel"
    shaped("turbocharger", ["PFP", "KMK", "PSP"], {"P": steel, "F": "create:propeller", "K": "create:cogwheel", "M": "combustion_mechanism",
                                                  "S": "create:shaft"}, "turbocharger")
    shaped("nitrous_injector", ["PTP", "FMF", " R "], {"P": steel, "T": "create:fluid_tank", "F": "create:fluid_pipe",
                                                      "M": "combustion_mechanism", "R": "minecraft:redstone"}, "nitrous_injector")
    shaped("exhaust_recuperator", ["CCC", "PMP", "PFP"], {"C": "#c:plates/copper", "P": steel, "M": "combustion_mechanism",
                                                         "F": "create:fluid_pipe"}, "exhaust_recuperator")
    shaped("catalytic_converter", ["PBP", "BMB", "PBP"], {"P": steel, "B": "minecraft:iron_bars", "M": "combustion_mechanism"},
           "catalytic_converter")
    shaped("fire_grate", ["BBB", "I I"], {"B": "minecraft:iron_bars", "I": "#c:ingots/iron"}, "fire_grate", 4)
    shaped("andirons", ["N N", "III"], {"N": "#c:nuggets/iron", "I": "#c:ingots/iron"}, "andirons", 2)
    shaped("stove_pipe", ["P P", "P P"], {"P": "#c:plates/iron"}, "stove_pipe", 4)
    shaped("cinder_block", ["GA", "AG"], {"G": "minecraft:gravel", "A": "wood_ash"}, "cinder_block", 4)
    shaped("firebrick_hearth", ["NNN", "BBB"], {"N": "minecraft:nether_brick", "B": "minecraft:bricks"}, "firebrick_hearth", 3)


def tags():
    twin_ids = ["compressed_" + b[0] for b in MACHINES + ENGINES + BURNERS]
    everything = twin_ids + UPGRADES + DECOR
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in everything])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(b) for b in everything])


TREE = [
    ("compressed_pyro", "combustion_mechanism", "own", ["compressed_" + b[0] for b in MACHINES + ENGINES + BURNERS], "goal",
     "Under Pressure", "Obtain a Compressed Pyro machine"),
    ("turbocharger", "gas_engine", "place", "turbocharger", "task", "Forced Induction", "Place a Turbocharger"),
    ("nitrous_injector", "turbocharger", "place", "nitrous_injector", "goal", "Breathe Deep", "Place a Nitrous Injector"),
    ("exhaust_recuperator", "gas_engine", "place", "exhaust_recuperator", "task", "Nothing Wasted", "Place an Exhaust Recuperator"),
    ("catalytic_converter", "gas_engine", "place", "catalytic_converter", "task", "Clean Burn", "Place a Catalytic Converter"),
    ("pyro_decor", "root", "own", DECOR, "task", "Hearth and Home", "Obtain a piece of Pyro decoration"),
]


def lang():
    L = {}
    B = "block." + MOD + "."
    I = MOD + ".info.pyro."

    def tip(key, summary, cond, beh):
        L[B + key + ".tooltip.summary"] = summary
        L[B + key + ".tooltip.condition1"] = cond
        L[B + key + ".tooltip.behaviour1"] = beh

    for base, name, _ in MACHINES:
        L[B + "compressed_" + base] = "Compressed " + name
        tip("compressed_" + base, "The _Compressed_ %s: _2x_ the speed, up to _16_ runs per cycle, _2x_ the output slots, for _8x_ the stress." % name,
            "When turned from below", "Same recipes as the plain machine.")
    for base, name in ENGINES:
        L[B + "compressed_" + base] = "Compressed " + name
        if base == "stirling_engine":
            tip("compressed_" + base, "A _Compressed_ Stirling Engine: _2x_ the stress capacity from the same heat.",
                "On a Kindled or Seething heater", "Same RPM as the plain engine.")
        else:
            tip("compressed_" + base, "A _Compressed_ %s: _4x_ the stress capacity and tank, burning fuel _4x_ as fast." % name,
                "When fuelled", "Same RPM and the same stress per fuel as the plain engine.")
    for base, name in BURNERS:
        L[B + "compressed_" + base] = "Compressed " + name
        tip("compressed_" + base, "A _Compressed_ %s: _4x_ the tank, and each fuel unit burns _1.5x_ as long." % name,
            "When fuelled", "Same heat as the plain burner, never higher." + (" Its item slot is no bigger." if base == "pellet_burner" else ""))

    names = {"turbocharger": "Turbocharger", "nitrous_injector": "Nitrous Injector", "exhaust_recuperator": "Exhaust Recuperator",
             "catalytic_converter": "Catalytic Converter", "fire_grate": "Fire Grate", "andirons": "Andirons", "stove_pipe": "Stove Pipe",
             "cinder_block": "Cinder Block", "firebrick_hearth": "Firebrick Hearth"}
    for k, v in names.items():
        L[B + k] = v
    tip("turbocharger", "Forces more air into an engine.", "Touching a fuel engine", "_1.5x_ stress capacity, _2x_ fuel use. A Combustion Engine also needs an oiled Engine Sump.")
    tip("nitrous_injector", "A burst of speed from oxygen.", "Touching a running engine while powered by redstone",
        "_1.5x_ RPM (up to the Create limit). Uses 5 mB of Oxygen every half second; Liquid Oxygen lasts twice as long.")
    tip("exhaust_recuperator", "Puts an engine's waste heat to work.", "On top of a running fuel engine", "Heats a Basin or boiler above like a Kindled Blaze Burner.")
    tip("catalytic_converter", "Cleans the smoke.", "Touching an engine, burner or fire that drops into an Ash Pan",
        "The Ash Pan collects no Soot.")

    L[I + "turbocharger"] = ("Place it against any face of a fuel engine (not the Stirling Engine). The engine gives 1.5 times the stress capacity "
                             "and burns its fuel twice as fast. A second one does nothing.")
    L[I + "nitrous_injector"] = ("Fill it with Oxygen or Liquid Oxygen (4000 mB) by pipe or bucket and power it with redstone. A running fuel "
                                 "engine beside it turns 1.5 times as fast, up to Create's speed limit, using 5 mB every half second (Liquid "
                                 "Oxygen lasts twice as long).")
    L[I + "exhaust_recuperator"] = ("Set it on top of a fuel engine and put a Basin or boiler above. While the engine runs it heats like a "
                                    "Kindled Blaze Burner. A Stirling Engine burns nothing and gives no heat.")
    L[I + "catalytic_converter"] = ("Any engine, burner or fire it touches leaves no Soot in the Ash Pan underneath. Wood Ash is unaffected.")
    L[I + "compressed_pyro"] = ("Compressed Pyro machines take the plain machine, a Combustion Mechanism, a Thermal Mechanism, 2 Bronze Gears and "
                                "4 Bronze Sheet Blocks. Workshop machines run twice as fast with 16 runs per cycle for 8 times the stress. "
                                "Engines give 4 times the capacity for 4 times the fuel (Stirling: twice the capacity). Burners hold 4 times "
                                "the fluid and stretch each fuel unit by half.")
    L[I + "pyro_decor"] = "Decoration for a hearth: grate, andirons, stove pipe, cinder blocks and a firebrick hearth."
    L[MOD + ".pyro.engine.turbo"] = "Turbocharged"
    L[MOD + ".pyro.engine.nitro"] = "Nitrous injection"
    L.update(build_advancements(TREE))
    write_lang(L)


def main():
    twins()
    upgrade_models()
    decor_models()
    recipes()
    tags()
    lang()


if __name__ == "__main__":
    main()
