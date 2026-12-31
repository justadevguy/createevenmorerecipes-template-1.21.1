#!/usr/bin/env python3
"""Pyro update, chat 6 (Burners & Heat): the Pellet Burner, Heat Conduit and Heat Vent (Fire gated), the Gas Burner, Oil Burner and
Storage Heater (Combustion gated) and the Burner Gauge (ungated). Writes models, blockstates, loot tables, recipes, tags, lang, JEI info
text and the advancements added to the `pyro/` tree. No pixel art: every model uses vanilla / Create textures. Never hand-edit what it
writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat6.py   (after gen_pyro_chat1.py: the advancement root and the helpers)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/heat/` (`BurnerKind`, `HeatConduits`,
`StorageHeaterBlockEntity`): change both.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import MOD, MODID_DATA, DATA, append_tag, build_advancements, mod, write_lang  # noqa: E402
from gen_pyro_chat1 import shaped  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
SLOT_LIMIT = 64            # BurnerKind.SLOT_LIMIT
PELLET_FACTOR = 2          # Fuel Pellets burn twice their furnace time
GAS_FACTOR = 2             # Gas Burner: Gas Turbine ticks per mB x 2
OIL_DIVISOR = 4            # Oil Burner: burn per mB / 4
FLUID_UNIT = 10
SEETHING_RATE = 4
GAS_TANK, OIL_TANK = 2000, 4000
OIL_SOOT = 0.10
MAX_CONDUITS = 16          # HeatConduits
SEETHING_REACH = 8
VENT_CHECK = 20
CAPACITY = 48000           # StorageHeaterBlockEntity (Kindled ticks)
SEETHING_CHARGE = 2

BURNERS = ["pellet_burner", "gas_burner", "oil_burner"]
BLOCKS = BURNERS + ["heat_conduit", "heat_vent", "storage_heater", "burner_gauge"]
HEATS = ("none", "smouldering", "fading", "kindled", "seething")        # Create's HeatLevel
FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def sides(tex, **faces):
    d = {f: tex for f in ("north", "east", "south", "west", "up", "down")}
    d.update(faces)
    return d


# ---- Models ----------------------------------------------------------------------------------------------------------------

BURNER_TEX = {
    "pellet_burner": {"side": "create:block/andesite_casing", "front": "minecraft:block/furnace_front", "top": "minecraft:block/furnace_top",
                      "lit": "minecraft:block/furnace_front_on"},
    "gas_burner": {"side": "create:block/copper_casing", "front": "minecraft:block/smoker_front", "top": "minecraft:block/smoker_top",
                   "lit": "minecraft:block/smoker_front_on"},
    "oil_burner": {"side": "minecraft:block/polished_blackstone", "front": "minecraft:block/blast_furnace_front",
                   "top": "minecraft:block/blast_furnace_top", "lit": "minecraft:block/blast_furnace_front_on"},
}


def burner_models():
    for b in BURNERS:
        t = BURNER_TEX[b]
        for lit in (False, True):
            tex = {"side": t["side"], "front": t["lit"] if lit else t["front"], "top": t["top"], "particle": t["side"]}
            dec.model("block/%s%s" % (b, "_lit" if lit else ""), {"parent": "minecraft:block/block", "textures": tex, "elements": [
                box([0, 0, 0], [16, 16, 16], sides("#side", north="#front", up="#top"), name="body")]})
        variants = {}
        for facing, rot in FACINGS:
            for heat in HEATS:
                lit = heat in ("kindled", "seething")
                variants["blaze=%s,facing=%s" % (heat, facing)] = dict({"model": dec.mdl(b + ("_lit" if lit else ""))}, **({"y": rot} if rot else {}))
        dec.blockstate(b, {"variants": variants})
        dec.item_model(b, dec.mdl(b))


def conduit_models():
    tex = {"pipe": "minecraft:block/cut_copper", "core": "minecraft:block/bricks", "particle": "minecraft:block/cut_copper"}
    core = box([4, 4, 4], [12, 12, 12], sides("#core"), name="core")
    arm = box([5, 5, 0], [11, 11, 4], sides("#pipe"), faces=("east", "west", "up", "down", "north"), name="arm")
    dec.model("block/heat_conduit_core", {"parent": "minecraft:block/block", "textures": tex, "elements": [core]})
    dec.model("block/heat_conduit_arm", {"textures": tex, "elements": [arm]})
    item_arms = [box([5, 5, 0], [11, 11, 4], sides("#pipe"), name="north"), box([5, 5, 12], [11, 11, 16], sides("#pipe"), name="south")]
    dec.model("block/heat_conduit_item", {"parent": "minecraft:block/block", "textures": tex, "elements": [core] + item_arms})
    rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    parts = [{"apply": {"model": dec.mdl("heat_conduit_core")}}]
    for side in ("north", "east", "south", "west", "up", "down"):
        parts.append({"when": {side: "true"}, "apply": dict({"model": dec.mdl("heat_conduit_arm")}, **rot[side])})
    dec.blockstate("heat_conduit", {"multipart": parts})
    dec.item_model("heat_conduit", dec.mdl("heat_conduit_item"))


def vent_models():
    for lit in (False, True):
        tex = {"side": "create:block/copper_casing", "bed": "minecraft:block/magma" if lit else "minecraft:block/blackstone_top",
               "grate": "minecraft:block/iron_bars", "particle": "create:block/copper_casing"}
        el = [box([0, 0, 0], [16, 13, 16], sides("#side", up="#bed"), name="body"),
              box([0, 13, 0], [16, 16, 16], {"north": "#side", "east": "#side", "south": "#side", "west": "#side", "up": "#grate"},
                  faces=("north", "east", "south", "west", "up"), name="grate")]
        dec.model("block/heat_vent%s" % ("_lit" if lit else ""), {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
                                                                  "textures": tex, "elements": el})
    dec.blockstate("heat_vent", {"variants": {"blaze=" + h: {"model": dec.mdl("heat_vent" + ("_lit" if h in ("kindled", "seething") else ""))}
                                              for h in HEATS}})
    dec.item_model("heat_vent", dec.mdl("heat_vent"))


def storage_heater_models():
    for lit in (False, True):
        tex = {"side": "minecraft:block/deepslate_tiles", "top": "minecraft:block/magma" if lit else "minecraft:block/iron_block",
               "bottom": "minecraft:block/iron_block", "particle": "minecraft:block/deepslate_tiles"}
        dec.model("block/storage_heater%s" % ("_lit" if lit else ""), {"parent": "minecraft:block/block", "textures": tex, "elements": [
            box([0, 0, 0], [16, 16, 16], sides("#side", up="#top", down="#bottom"), name="body")]})
    dec.blockstate("storage_heater", {"variants": {"blaze=" + h: {"model": dec.mdl("storage_heater" + ("_lit" if h == "kindled" else ""))}
                                                   for h in HEATS}})
    dec.item_model("storage_heater", dec.mdl("storage_heater"))


def gauge_models():
    tex = {"plate": "minecraft:block/copper_block", "dial": "minecraft:block/target_top", "particle": "minecraft:block/copper_block"}
    el = [box([3, 3, 14], [13, 13, 16], sides("#plate"), name="plate"),
          box([4, 4, 13], [12, 12, 14], sides("#plate", north="#dial"), name="dial")]
    dec.model("block/burner_gauge", {"parent": "minecraft:block/block", "textures": tex, "elements": el})
    dec.blockstate("burner_gauge", {"variants": {"facing=" + f: dict({"model": dec.mdl("burner_gauge")}, **({"y": r} if r else {}))
                                                 for f, r in FACINGS}})
    dec.item_model("burner_gauge", dec.mdl("burner_gauge"))


def loot():
    for b in BLOCKS:
        dec.loot(b)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    steel = "#createevenmorerecipes:gated/plates/steel"
    # Fire gated (Frontier safe: iron, copper, bricks, andesite)
    shaped("pellet_burner", ["PFP", "AMA", "BBB"], {"P": "#c:plates/iron", "F": "minecraft:furnace", "A": "create:andesite_alloy",
                                                    "M": "fire_mechanism", "B": "minecraft:bricks"}, "pellet_burner")
    shaped("heat_conduit", ["BCB", "CMC", "BCB"], {"B": "minecraft:bricks", "C": "#c:plates/copper", "M": "fire_mechanism"}, "heat_conduit", 8)
    shaped("heat_vent", ["IGI", "CMC", " D "], {"I": "#c:plates/iron", "G": "minecraft:iron_bars", "C": "#c:plates/copper",
                                                "M": "fire_mechanism", "D": "heat_conduit"}, "heat_vent")
    # Combustion gated (Combustion Mechanism: Thermal Mechanism, Steel, Diesel inside)
    shaped("gas_burner", ["PTP", "FMF", "PBP"], {"P": steel, "T": "create:fluid_tank", "F": "create:fluid_pipe", "M": "combustion_mechanism",
                                                 "B": "minecraft:blast_furnace"}, "gas_burner")
    shaped("oil_burner", ["PSP", "TMT", "PBP"], {"P": steel, "S": "create:spout", "T": "create:fluid_tank", "M": "combustion_mechanism",
                                                 "B": "minecraft:blast_furnace"}, "oil_burner")
    shaped("storage_heater", ["PFP", "FMF", "PFP"], {"P": steel, "F": "firebricks", "M": "combustion_mechanism"}, "storage_heater")
    # Ungated
    shaped("burner_gauge", [" R ", "CQC"], {"R": "minecraft:redstone", "C": "#c:plates/copper", "Q": "minecraft:compass"}, "burner_gauge", 2)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(b) for b in BLOCKS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("pellet_burner", "fire_mechanism", "place", "pellet_burner", "task", "Pellet Power", "Place a Pellet Burner"),
    ("heat_vent", "pellet_burner", "place", "heat_vent", "task", "Piped Warmth", "Place a Heat Vent on a line of Heat Conduits"),
    ("burner_gauge", "root", "place", "burner_gauge", "task", "Reading the Flame", "Place a Burner Gauge"),
    ("gas_burner", "combustion_mechanism", "place", "gas_burner", "task", "Blue Flame", "Place a Gas Burner"),
    ("oil_burner", "gas_burner", "place", "oil_burner", "goal", "Oil Fired", "Place an Oil Burner"),
    ("storage_heater", "gas_burner", "place", "storage_heater", "task", "Banked Heat", "Place a Storage Heater"),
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
    names = {"pellet_burner": "Pellet Burner", "gas_burner": "Gas Burner", "oil_burner": "Oil Burner", "heat_conduit": "Heat Conduit",
             "heat_vent": "Heat Vent", "storage_heater": "Storage Heater", "burner_gauge": "Burner Gauge"}
    for k, v in names.items():
        L[B + k] = v

    demand = "Burns only while the Basin, boiler or machine on top needs heat; redstone puts it out."
    tip(B + "pellet_burner", "A heater for solid fuel, like a Blaze Burner that needs no Blaze.", ["When fuelled", "With an Ash Pan underneath"],
        ["Kindled heat (Heated) for anything that burns, for its furnace time; Fuel Pellets last %dx as long. Holds %d. %s" % (PELLET_FACTOR, SLOT_LIMIT, demand),
         "Collects the Wood Ash and Soot the fuel leaves."])
    tip(B + "gas_burner", "A clean heater on the Gas Turbine's fuel gases, fed by pipe.", ["When it holds a fuel gas"],
        ["Kindled heat (Heated); one mB lasts %dx the Gas Turbine's ticks. Holds %d mB. Never Superheated. %s" % (GAS_FACTOR, GAS_TANK, demand)])
    tip(B + "oil_burner", "A hot, sooty heater on liquid fuels.", ["When it holds a liquid fuel", "With an Ash Pan underneath"],
        ["Kindled heat; Seething (Superheated) for a recipe that needs it, at %dx the fuel. Takes the Combustion Engine's fuels except lava. "
         "Holds %d mB. %s" % (SEETHING_RATE, OIL_TANK, demand), "Collects Soot (no ash)."])
    tip(B + "heat_conduit", "Carries a heater's heat to a Heat Vent.", ["Placed on a heater"],
        ["Join up to %d conduits from the heater to a Heat Vent. Seething heat cools to Kindled past %d conduits." % (MAX_CONDUITS, SEETHING_REACH)])
    tip(B + "heat_vent", "Gives off the heat of the heater at the other end of a Heat Conduit line.", ["Placed on a Heat Conduit"],
        ["A Basin, boiler or Stirling Engine on top reads the heater's heat, and the heater burns only while the vent's work needs it. "
         "One heater per vent (the nearest)."])
    tip(B + "storage_heater", "Banks heat for later.", ["On a heater", "With a Basin, boiler or machine on top"],
        ["Stores up to %d s of Kindled heat: 1 s per second from a Kindled heater, %d from a Seething one. The heater below burns for it." %
         (CAPACITY // 20, SEETHING_CHARGE),
         "Gives it back as Kindled heat, only while the work needs it; never Seething and never more than it took in. Redstone holds the charge."])
    tip(B + "burner_gauge", "Shows the heat of the heater it is fixed to.", ["Placed on a heater", "When right-clicked"],
        ["Comparator: none 0, smouldering 4, kindled 8, seething 12, ultra 15. A Display Link reads the heat and the fuel or charge left.",
         "Tells you the heat and what is left."])

    H = "createevenmorerecipes.pyro.heat."
    for k, v in {"none": "Out", "smouldering": "Smouldering", "kindled": "Kindled", "seething": "Seething", "ultra": "Ultra"}.items():
        L[H + k] = v
    G = "createevenmorerecipes.goggles.pyro."
    for k in ("pellet_burner", "gas_burner", "oil_burner", "heat_vent", "storage_heater"):
        L[G + k] = names[k]
    L[G + "heat"] = "Heat: %s"
    L[G + "burn_left"] = "Burn time left: %s"
    L[G + "charge"] = "Charge: %s (%s%%)"
    L[G + "charging"] = "Charging: +%s per tick"
    L[G + "vent_source"] = "From %s, %s conduits"
    L[G + "vent_no_source"] = "No heater serves this vent"
    L[G + "vent_cooled"] = "Seething cools to Kindled past %s conduits"
    for k, v in {"powered": "Put out by redstone", "no_fuel": "No fuel", "heated": "Heating (Heated)", "superheated": "Superheating",
                 "needs_oil": "Superheated needed: use an Oil Burner", "boiler": "Heating a boiler", "blocked": "Blocked: needs Ultra heat",
                 "idle": "Idle (nothing needs heat)", "held": "Holding its charge (redstone)"}.items():
        L[G + "work." + k] = v
    L["createevenmorerecipes.pyro.gauge.reading"] = "%s: %s"
    L["createevenmorerecipes.display_source.burner_gauge"] = "Burner Gauge"

    I = "createevenmorerecipes.info.pyro."
    L[I + "pellet_burner"] = ("A Basin, boiler or machine on top reads Kindled (Heated) heat from it while it holds fuel. It burns any item that burns "
                              "(not a lava bucket) for its furnace time (Coal 80 s) but only while the work on top needs heat; Fuel Pellets last %dx "
                              "as long. Holds %d items; hoppers, funnels and arms fuel it, an empty hand takes the fuel back. Never Superheated. An "
                              "Ash Pan under it collects Wood Ash and Soot. Redstone puts it out." % (PELLET_FACTOR, SLOT_LIMIT))
    L[I + "gas_burner"] = ("Kindled (Heated) heat from any fuel gas of the Gas Turbine (Fuel Gas, Hydrogen, Coal Gas, Wood Gas, Natural Gas, LPG, ...), "
                           "fed by pipe, %d mB at a time. One mB lasts %dx the turbine's ticks (Fuel Gas: %d s per 100 mB). It burns only while the "
                           "work on top needs heat and leaves no ash. Tank %d mB. Never Superheated. Redstone puts it out." %
                           (FLUID_UNIT, GAS_FACTOR, 9 * GAS_FACTOR * 100 // 20, GAS_TANK))
    L[I + "oil_burner"] = ("Kindled heat from the Combustion Engine's liquid fuels (not lava): one mB lasts its burn time / %d. For a recipe that needs "
                           "Superheated it goes Seething and burns %dx as fast; a boiler only ever gets Kindled. Never Ultra. Tank %d mB. An Ash Pan "
                           "under it collects Soot (%.2f per 1000 burn ticks, no ash). Redstone puts it out." %
                           (OIL_DIVISOR, SEETHING_RATE, OIL_TANK, OIL_SOOT))
    L[I + "heat_conduit"] = ("Put a conduit on top of a heater (Blaze Burner, Coke Firebox, Lava Heater, Pellet / Gas / Oil Burner, Storage Heater, ...), "
                             "run the line (any touching conduits, up to %d) and end it under a Heat Vent. Kindled heat reaches the whole line; "
                             "Seething cools to Kindled past %d conduits; Ultra never passes." % (MAX_CONDUITS, SEETHING_REACH))
    L[I + "heat_vent"] = ("Sits on the last Heat Conduit and shows the heat of the nearest heater on the line (checked every %d ticks). A Basin, "
                          "boiler, Stirling Engine or Storage Heater on it uses that heat, and a heater that burns on demand (Coke Firebox, Lava "
                          "Heater, Pyro burners) burns only while the work on the vent needs it. One heater per vent and one vent per heater: "
                          "a heater serves only the vent nearest to it." % VENT_CHECK)
    L[I + "storage_heater"] = ("Set it on a heater: it stores Kindled heat, 1 tick per tick from a Kindled heater, %d from a Seething one, up to %d s "
                               "(40 min), and a heater that burns on demand burns while it charges. On top it gives Kindled heat (Heated) while it "
                               "holds charge, spending 1 tick per tick only while the Basin, boiler or machine there works. Never Seething, never "
                               "more than it took in. Redstone holds the charge. Comparator: charge." % (SEETHING_CHARGE, CAPACITY // 20))
    L[I + "burner_gauge"] = ("Fix it to the side of any heater. A comparator reads the heat: none 0, smouldering 4, kindled 8, seething 12, ultra 15. "
                             "Right-click tells the heat; a Display Link on it shows the heater, its heat and (Pyro heaters) the fuel or charge left.")
    L.update(build_advancements(TREE))
    return L


def main():
    burner_models()
    conduit_models()
    vent_models()
    storage_heater_models()
    gauge_models()
    loot()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 6: models, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
