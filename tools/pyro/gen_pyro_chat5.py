#!/usr/bin/env python3
"""Pyro update, chat 5 (Engines): the Stirling Engine, Two-Stroke Engine (Fire gated), Gas Engine, Rotary Engine, Cogeneration Unit and
Throttle Valve (Combustion gated). Writes models, blockstates, loot tables, recipes, tags, lang, JEI info text and the advancements added
to the `pyro/` tree. No pixel art: every model uses vanilla / Create textures. Never hand-edit what it writes. A rerun leaves git status
clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat5.py   (after gen_pyro_chat1.py: the advancement root and the helpers)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/engines/` (`EngineKind`, `EngineBlockEntity`,
`ThrottleValveBlock`): change both.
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
# (RPM, stress capacity per RPM) of EngineKind
STIRLING = (16, 48)          # Kindled; Seething = 2x RPM
TWO_STROKE = (24, 64)
GAS = (32, 96)
ROTARY = (128, 24)           # blaze fuel = 2x RPM
COGEN = (16, 64)
ITEM_DIVISOR = 3             # Two-Stroke: furnace time / 3
FLUID_DIVISOR = 4            # liquid fuels: burn per mB / 4 (the Combustion Engine's quarter)
ROTARY_THIRST = 2            # Rotary burns its liquid twice as fast
FLUID_UNIT = 50
GAS_TANK, ROTARY_TANK, COGEN_TANK = 2000, 4000, 2000
STEPS = 8                    # ThrottleValveBlock.STEPS

ENGINES = ["stirling_engine", "two_stroke_engine", "gas_engine", "rotary_engine", "cogeneration_unit"]
BLOCKS = ENGINES + ["throttle_valve"]
AXIS = {"axis": "create:block/axis", "axis_top": "create:block/axis_top"}


def su(kind):
    return kind[0] * kind[1]


# ---- Models ----------------------------------------------------------------------------------------------------------------

def sides(tex, **faces):
    d = {f: tex for f in ("north", "east", "south", "west", "up", "down")}
    d.update(faces)
    return d


def shaft(z0=13):
    """The shaft stub on the back (south in the base orientation)."""
    return box([6, 5, z0], [10, 9, 16], {"north": "#axis", "south": "#axis_top", "east": "#axis", "west": "#axis", "up": "#axis", "down": "#axis"},
               uv={"east": [6, 0, 6 + 16 - z0, 4], "west": [6, 0, 6 + 16 - z0, 4], "up": [6, 0, 10, 16 - z0], "down": [6, 0, 10, 16 - z0],
                   "south": [6, 6, 10, 10]}, name="shaft")  # the drawn parts of Create's axis textures


def engine_elements(kind):
    if kind == "stirling_engine":
        return [box([0, 0, 0], [16, 6, 13], sides("#base"), name="base"),
                box([3, 6, 2], [13, 15, 12], sides("#cyl"), name="cylinder"),
                box([2, 1, 13], [14, 13, 15], sides("#wheel"), name="flywheel"), shaft(15)]
    if kind == "two_stroke_engine":
        return [box([0, 0, 0], [16, 12, 13], sides("#side", north="#front", up="#top"), name="body"),
                box([10, 12, 9], [14, 16, 13], sides("#side", up="#top"), name="chimney"), shaft()]
    if kind == "gas_engine":
        return [box([0, 0, 0], [16, 9, 13], sides("#side", north="#front", up="#top"), name="body"),
                box([2, 9, 2], [14, 16, 11], sides("#tank"), name="tank"),
                box([6.5, 9, 11], [9.5, 12, 13], sides("#side"), name="feed"), shaft()]
    if kind == "rotary_engine":
        return [box([2, 0, 0], [14, 14, 13], sides("#side", north="#front", up="#top"), name="body"),
                box([0, 3, 2], [16, 11, 11], sides("#rotor"), name="rotor"), shaft()]
    if kind == "cogeneration_unit":
        return [box([0, 0, 0], [16, 12, 13], sides("#side", north="#front", up="#top"), name="body"),
                box([2, 12, 2], [14, 14, 11], sides("#plate"), name="heat_plate"), shaft()]
    raise KeyError(kind)


TEXTURES = {
    "stirling_engine": {"base": "minecraft:block/bricks", "cyl": "minecraft:block/copper_block", "wheel": "minecraft:block/iron_block"},
    "two_stroke_engine": {"side": "create:block/andesite_casing", "front": "minecraft:block/furnace_front", "top": "minecraft:block/furnace_top"},
    "gas_engine": {"side": "create:block/brass_casing", "front": "minecraft:block/smoker_front", "top": "minecraft:block/smoker_top",
                   "tank": "minecraft:block/cut_copper"},
    "rotary_engine": {"side": "minecraft:block/blast_furnace_top", "front": "minecraft:block/blast_furnace_front",
                      "top": "minecraft:block/blast_furnace_top", "rotor": "minecraft:block/red_concrete"},
    "cogeneration_unit": {"side": "create:block/brass_casing", "front": "minecraft:block/blast_furnace_front",
                          "top": "minecraft:block/blast_furnace_top", "plate": "minecraft:block/iron_block"},
}
LIT_FRONT = {"two_stroke_engine": "minecraft:block/furnace_front_on", "gas_engine": "minecraft:block/smoker_front_on",
             "rotary_engine": "minecraft:block/blast_furnace_front_on", "cogeneration_unit": "minecraft:block/blast_furnace_front_on"}


def engine_models():
    for kind in ENGINES:
        for lit in (False, True):
            tex = dict(TEXTURES[kind], **AXIS)
            if lit and kind in LIT_FRONT:
                tex["front"] = LIT_FRONT[kind]
            tex["particle"] = tex.get("side") or tex["base"]
            dec.model("block/%s%s" % (kind, "_lit" if lit else ""), {"parent": "minecraft:block/block", "textures": tex,
                                                                      "elements": engine_elements(kind)})
        variants = {}
        heats = ("none", "smouldering", "fading", "kindled", "seething") if kind == "cogeneration_unit" else (None,)   # Create's HeatLevel
        for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for lit in ("false", "true"):
                for heat in heats:
                    key = "facing=%s,lit=%s" % (facing, lit) + ("" if heat is None else ",blaze=" + heat)
                    variants[key] = dict({"model": dec.mdl(kind + ("_lit" if lit == "true" else ""))}, **({"y": rot} if rot else {}))
        dec.blockstate(kind, {"variants": variants})
        dec.item_model(kind, dec.mdl(kind))


def valve_model():
    tex = {"body": "minecraft:block/iron_block", "wheel": "minecraft:block/red_concrete", "particle": "minecraft:block/iron_block"}
    el = [box([0, 5, 5], [16, 11, 11], sides("#body"), name="pipe"),
          box([6, 11, 6], [10, 13, 10], sides("#body"), name="neck"),
          box([3, 13, 7], [13, 15, 9], sides("#wheel"), name="wheel0"), box([7, 13, 3], [9, 15, 13], sides("#wheel"), name="wheel1")]
    dec.model("block/throttle_valve", {"parent": "minecraft:block/block", "textures": tex, "elements": el})
    dec.blockstate("throttle_valve", {"variants": {"setting=%d" % n: {"model": dec.mdl("throttle_valve")} for n in range(1, STEPS + 1)}})
    dec.item_model("throttle_valve", dec.mdl("throttle_valve"))


def loot():
    for b in BLOCKS:
        dec.loot(b)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    steel = "#createevenmorerecipes:gated/plates/steel"
    # Fire gated (Frontier safe: brass, iron, bricks)
    shaped("stirling_engine", ["BKB", "SCM", "PPP"], {"B": "minecraft:bricks", "K": "minecraft:piston", "S": "create:shaft", "C": "create:brass_casing",
                                                      "M": "fire_mechanism", "P": "#c:plates/brass"}, "stirling_engine")
    shaped("two_stroke_engine", ["PKP", "FCM", "PSP"], {"P": "#c:plates/iron", "K": "minecraft:piston", "F": "minecraft:furnace",
                                                       "C": "create:andesite_casing", "M": "fire_mechanism", "S": "create:shaft"}, "two_stroke_engine")
    # Combustion gated (Combustion Mechanism: Thermal Mechanism, Steel, Diesel inside)
    shaped("gas_engine", ["PTP", "KCM", "PSP"], {"P": steel, "T": "create:fluid_tank", "K": "minecraft:piston", "C": "create:brass_casing",
                                                "M": "combustion_mechanism", "S": "create:shaft"}, "gas_engine")
    shaped("rotary_engine", ["PLP", "SCM", "PFP"], {"P": steel, "L": "create:large_cogwheel", "S": "create:shaft", "C": "create:brass_casing",
                                                   "M": "combustion_mechanism", "F": "create:fluid_pipe"}, "rotary_engine")
    shaped("cogeneration_unit", ["PFP", "EMS", "PCP"], {"P": steel, "F": "create:fluid_pipe", "E": "combustion_engine", "M": "combustion_mechanism",
                                                       "S": "create:shaft", "C": "create:brass_casing"}, "cogeneration_unit")
    shaped("throttle_valve", [" V ", "PMP", " R "], {"V": "create:fluid_valve", "P": steel, "M": "combustion_mechanism",
                                                    "R": "minecraft:redstone"}, "throttle_valve", 2)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(b) for b in BLOCKS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("stirling_engine", "fire_mechanism", "place", "stirling_engine", "task", "Hot Air", "Place a Stirling Engine"),
    ("two_stroke_engine", "stirling_engine", "place", "two_stroke_engine", "task", "Two Beats", "Place a Two-Stroke Engine"),
    ("gas_engine", "combustion_mechanism", "place", "gas_engine", "task", "Piped Power", "Place a Gas Engine"),
    ("rotary_engine", "gas_engine", "place", "rotary_engine", "task", "Round and Round", "Place a Rotary Engine"),
    ("cogeneration_unit", "gas_engine", "place", "cogeneration_unit", "goal", "Two for One", "Place a Cogeneration Unit"),
    ("throttle_valve", "gas_engine", "place", "throttle_valve", "task", "Easy on the Pedal", "Place a Throttle Valve"),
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
    for k, v in {"stirling_engine": "Stirling Engine", "two_stroke_engine": "Two-Stroke Engine", "gas_engine": "Gas Engine",
                 "rotary_engine": "Rotary Engine", "cogeneration_unit": "Cogeneration Unit", "throttle_valve": "Throttle Valve"}.items():
        L[B + k] = v

    shaft = "The shaft comes out of the back; redstone switches it off."
    tip(B + "stirling_engine", "Turns the heat below it into rotation. No fuel of its own.", ["On a heater that is Kindled or Seething", "On a lit Fire Pit, Bonfire or Fireplace"],
        ["%d RPM, %d SU (Seething: %d RPM, %d SU). Smouldering heat is not enough. %s" % (STIRLING[0], su(STIRLING), STIRLING[0] * 2, su(STIRLING) * 2, shaft),
         "Counts as Kindled: %d RPM." % STIRLING[0]])
    tip(B + "two_stroke_engine", "A small, dirty engine on solid fuel.", ["When fuelled with anything that burns", "With an Ash Pan underneath"],
        ["%d RPM, %d SU. One item burns for a third of its furnace time. Hoppers, funnels and arms can fuel it. %s" % (TWO_STROKE[0], su(TWO_STROKE), shaft),
         "Collects the Wood Ash and Soot the fuel leaves."])
    tip(B + "gas_engine", "Burns the fuel gases of the Gas Turbine, fed by pipe.", ["When it holds a fuel gas"],
        ["%d RPM, %d SU. Holds %d mB; burns %d mB at a time. Less power than a Gas Turbine on the same gas. %s" %
         (GAS[0], su(GAS), GAS_TANK, FLUID_UNIT, shaft)])
    tip(B + "rotary_engine", "Fast, light and thirsty.", ["When it holds a liquid fuel"],
        ["%d RPM, %d SU on the Combustion Engine's liquid fuels (blaze fuel: %d RPM, %d SU); burns them twice as fast. Holds %d mB. %s" %
         (ROTARY[0], su(ROTARY), ROTARY[0] * 2, su(ROTARY) * 2, ROTARY_TANK, shaft)])
    tip(B + "cogeneration_unit", "Makes rotation and heat from one fuel.", ["When it holds a fuel gas or liquid fuel", "With a Basin or boiler on top"],
        ["%d RPM, %d SU, and the block heats like a Kindled Blaze Burner. Holds %d mB. %s" % (COGEN[0], su(COGEN), COGEN_TANK, shaft),
         "The Basin reads Heated; a boiler counts it as a Kindled burner."])
    tip(B + "throttle_valve", "Limits the engine beside it.", ["When right-clicked", "When it gets a redstone signal"],
        ["Turns the dial 1/%d to %d/%d (sneak turns it back). The engine runs at that fraction of its RPM and uses fuel at that fraction." % (STEPS, STEPS, STEPS),
         "The dial is overridden by the signal strength / 15."])

    K = "createevenmorerecipes.pyro.engine."
    L[K + "powered"] = "Switched off by redstone"
    L[K + "running"] = "Running"
    L[K + "idle"] = "Idle (no fuel)"
    L[K + "no_heat"] = "No heat below (needs Kindled or Seething)"
    L[K + "throttled"] = "Throttled to %s%%"
    L[K + "fuel_left"] = "Fuel left: %s s at full throttle"
    L[K + "valve_set"] = "Throttle %s/%s"

    I = "createevenmorerecipes.info.pyro."
    L[I + "stirling_engine"] = ("Set it on a heater: a Kindled Blaze Burner, Lava Heater, Coke Firebox or Cogeneration Unit gives %d RPM (%d SU), a Seething one "
                                "%d RPM (%d SU); a lit Fire Pit, Bonfire or Fireplace counts as Kindled. It burns nothing itself, but a Coke Firebox or "
                                "Lava Heater below only burns fuel while it runs. Smouldering heat (campfire, lava) does nothing. Redstone switches it off." %
                                (STIRLING[0], su(STIRLING), STIRLING[0] * 2, su(STIRLING) * 2))
    L[I + "two_stroke_engine"] = ("Burns any item that burns (not a lava bucket) for a third of its furnace time at %d RPM (%d SU). Put an Ash Pan under it "
                                  "and the fuel leaves Wood Ash and Soot as usual. Hoppers, funnels and arms fuel it; nothing takes the fuel back. "
                                  "A Throttle Valve beside it lowers the speed and the use." % (TWO_STROKE[0], su(TWO_STROKE)))
    L[I + "gas_engine"] = ("Takes any fuel gas or fuel the Gas Turbine accepts (Fuel Gas, Hydrogen, Coal Gas, Wood Gas, Natural Gas, LPG, Syngas, ...) by "
                           "pipe, %d mB at a time, same burn times as the Gas Turbine, at %d RPM (%d SU). The tank holds %d mB." %
                           (FLUID_UNIT, GAS[0], su(GAS), GAS_TANK))
    L[I + "rotary_engine"] = ("Burns the Combustion Engine's liquid fuels (lava, Ethanol, Naphtha, Diesel family, Molten Blaze ...) at %d RPM, %d SU "
                              "(blaze fuel: %d RPM, %d SU), using them twice as fast per tick as the Combustion Engine would. The tank holds %d mB." %
                              (ROTARY[0], su(ROTARY), ROTARY[0] * 2, su(ROTARY) * 2, ROTARY_TANK))
    L[I + "cogeneration_unit"] = ("Burns a fuel gas or a liquid fuel and gives %d RPM (%d SU) and heat: a Basin on top reads Heated, and a boiler counts it as "
                                  "a Kindled burner. The tank holds %d mB. A Stirling Engine on top of it adds %d RPM more." %
                                  (COGEN[0], su(COGEN), COGEN_TANK, STIRLING[0]))
    L[I + "throttle_valve"] = ("Place it against any Pyro engine (Stirling, Two-Stroke, Gas, Rotary, Cogeneration). Right-click turns the dial 1/%d to %d/%d "
                               "(sneak turns it back); redstone signal / 15 overrides the dial. The engine then runs at that fraction of its RPM and uses its "
                               "fuel at that fraction. With several valves it obeys the most closed one. Checked every 10 ticks." % (STEPS, STEPS, STEPS))
    L.update(build_advancements(TREE))
    return L


def main():
    engine_models()
    valve_model()
    loot()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 5: models, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
