#!/usr/bin/env python3
"""Generates the Away Factory's assets and data (never hand-edit them): the three Factory Ledgers, the item, fluid and Harvest Docks,
the Factory Survey Tool and the tag `away_renewables`: textures, models, blockstates, loot tables, the block tags `dockable_storage` (what a dock may stand on) and
`away_factory_machines` (machines without a shaft that count as machines), tooltips, JEI info pages and all `away.*` lang keys.
The recipes are lines in tools/tables/recipes_table.py.

Usage (from the repo root, needs Pillow and the Create jar in the Gradle cache):  python3 tools/awayfactory/gen_away_factory.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

BRASS, BRASS_DARK, BRASS_LIGHT = (214, 160, 72), (138, 94, 38), (246, 208, 120)
PAGE, INK, SCREEN = (238, 226, 196), (92, 70, 52), (44, 40, 50)
GREEN, ORANGE, TEAL = (111, 207, 111), (240, 138, 75), (110, 200, 210)
ROTATIONS = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}

VAULTS = ["blazesteel_vault", "bronze_vault", "cast_iron_vault", "cryosteel_vault", "stainless_steel_vault", "steel_vault",
          "titanium_cryo_vault", "titanium_vault"]
MACHINES = """acid_etcher compressed_acid_etcher parallel_acid_etcher routed_acid_etcher supercompressed_acid_etcher bessemer_converter
    steel_crucible compressed_steel_crucible cupola_furnace dip_tank compressed_dip_tank parallel_dip_tank routed_dip_tank
    supercompressed_dip_tank distillation_controller evaporation_pan fermentation_vat compressed_fermentation_vat
    parallel_fermentation_vat routed_fermentation_vat supercompressed_fermentation_vat flotation_cell compressed_flotation_cell
    supercompressed_flotation_cell galvanizing_vat glass_tank_furnace compressed_glass_tank_furnace
    supercompressed_glass_tank_furnace lye_leacher mercury_still compressed_mercury_still parallel_mercury_still
    routed_mercury_still supercompressed_mercury_still pot_still cast_iron_pot_still compressed_pot_still supercompressed_pot_still
    calloy_pot_still pottery_kiln compressed_pottery_kiln supercompressed_pottery_kiln calloy_pottery_kiln pyrolysis_retort
    compressed_pyrolysis_retort supercompressed_pyrolysis_retort settling_tank sluice_box compressed_sluice_box
    supercompressed_sluice_box solar_pan compressed_solar_pan supercompressed_solar_pan stabilizing_bath
    compressed_stabilizing_bath parallel_stabilizing_bath routed_stabilizing_bath supercompressed_stabilizing_bath vulcanizer
    cooking_range coke_oven_controller compressed_coke_oven_controller supercompressed_coke_oven_controller alloy_hearth
    compressed_alloy_hearth tempering_bath compressed_tempering_bath inline_fluid_mixer""".split()


STEEL, TITAN = (139, 146, 156), (188, 196, 210)
# LedgerTier: id -> (name, plate colour, casing, speed %, hours, edge, docks)
LEDGERS = {"factory_ledger": ("Factory Ledger", BRASS, "create:block/brass_casing", 50, 2, 32, 8),
           "steel_factory_ledger": ("Steel Factory Ledger", STEEL, "createevenmorerecipes:block/steel_casing", 60, 4, 48, 12),
           "titanium_factory_ledger": ("Titanium Factory Ledger", TITAN, "createevenmorerecipes:block/titanium_casing", 75, 8, 64, 16)}


def ledger(name, colour, casing):
    dark = tuple(c * 2 // 3 for c in colour)
    front = g.plate(colour, 1)
    g.rect(front, 2, 3, 14, 13, dark)
    g.rect(front, 3, 4, 13, 12, PAGE)                    # an open book
    g.rect(front, 8, 4, 9, 12, (204, 188, 150))
    for y, left, right in ((5, 7, 12), (7, 6, 11), (9, 7, 12)):
        g.rect(front, 4, y, left, y + 1, INK)
        g.rect(front, 10, y, right, y + 1, INK)
    g.rect(front, 4, 11, 6, 12, GREEN)
    g.rect(front, 10, 11, 12, 12, ORANGE)
    g.save_texture("block/%s/front" % name, front)
    top = g.plate(colour, 2)
    g.rect(top, 4, 4, 12, 12, SCREEN)                    # the clock on top
    g.rect(top, 5, 5, 11, 11, PAGE)
    g.rect(top, 7, 6, 8, 9, INK)
    g.rect(top, 7, 8, 10, 9, INK)
    g.save_texture("block/%s/top" % name, top)
    g.write_json(g.ASSETS / ("models/block/%s/block.json" % name), {
        "parent": "minecraft:block/orientable_with_bottom",
        "textures": {"front": g.ref("block/%s/front" % name), "top": g.ref("block/%s/top" % name),
                     "side": casing, "bottom": casing}})
    g.facing_blockstate(name)
    g.block_item(name)
    g.loot(name)


def dock(name, colour, inward):
    face = g.plate(BRASS, 3)
    g.rect(face, 4, 4, 12, 12, SCREEN)
    tip, step = (10, -1) if inward else (5, 1)           # the arrow points into the machine line or back out of it
    for n in range(4):
        y = tip + step * n
        g.rect(face, 7 - n if n < 3 else 7, y, 9 + n if n < 3 else 9, y + 1, colour)
    g.rect(face, 7, min(tip, tip + step * 5), 9, max(tip, tip + step * 5) + 1, colour)
    g.save_texture("block/%s/front" % name, face)

    def box(start, end, front):
        faces = {side: {"texture": "#side"} for side in ("north", "east", "west", "up", "down")}
        faces["south"] = {"texture": front, "uv": [start[0], 16 - end[1], end[0], 16 - start[1]]}
        return {"from": start, "to": end, "faces": faces}
    g.write_json(g.ASSETS / ("models/block/%s/block.json" % name), {
        "parent": "minecraft:block/block",
        "textures": {"side": "create:block/brass_casing", "front": g.ref("block/%s/front" % name), "particle": "create:block/brass_casing"},
        "elements": [box([1, 1, 0], [15, 15, 3], "#front"), box([3, 3, 3], [13, 13, 5], "#front")]})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
        "facing=%s" % side: dict({"model": g.ref("block/%s/block" % name)}, **turn) for side, turn in ROTATIONS.items()}})
    g.write_json(g.ASSETS / ("models/item/%s.json" % name), {          # turned round: the default view shows the plain back
        "parent": g.ref("block/%s/block" % name),
        "display": {"gui": {"rotation": [30, 45, 0], "translation": [2, 0, 0], "scale": [0.75, 0.75, 0.75]},
                    "fixed": {"rotation": [0, 180, 0], "scale": [0.75, 0.75, 0.75]}}})
    g.loot(name)


def survey_tool():
    img = g.pixels([
        "................", "..........bbbb..", ".........bttttb.", ".........bttttb.", ".........bttttb.", "..........bbbb..",
        ".........db.....", "........db......", ".......db.......", "......db........", ".....gd.........", "....gg..........",
        "...gg...........", "..gg............", ".gg.............", "................"],
        {"b": BRASS, "t": TEAL, "d": BRASS_DARK, "g": INK})
    g.save_texture("item/factory_survey_tool", img)
    g.flat_item("factory_survey_tool")


# what a Harvest Dock pays without inputs: things the world grows or makes endlessly, never metals, gems or sifting gravel
RENEWABLES = ["minecraft:cobblestone", "minecraft:cobbled_deepslate", "minecraft:stone", "minecraft:basalt", "#minecraft:logs",
              "#minecraft:saplings", "minecraft:stick", "minecraft:apple", "minecraft:wheat", "minecraft:wheat_seeds",
              "minecraft:carrot", "minecraft:potato", "minecraft:beetroot", "minecraft:beetroot_seeds", "minecraft:sugar_cane",
              "minecraft:bamboo", "minecraft:cactus", "minecraft:pumpkin", "minecraft:melon_slice", "minecraft:nether_wart",
              "minecraft:sweet_berries", "minecraft:kelp", "minecraft:cocoa_beans"]


ADVANCEMENTS = [
    ("ledger", "factory_ledger", "createevenmorerecipes:logext/root", "Open the Books", "Get a Factory Ledger"),
    ("steel", "steel_factory_ledger", "createevenmorerecipes:away_factory/ledger", "Longer Trips", "Get a Steel Factory Ledger"),
    ("titanium", "titanium_factory_ledger", "createevenmorerecipes:away_factory/steel", "Absentee Owner",
     "Get a Titanium Factory Ledger"),
]


def lang():
    away = "createevenmorerecipes.away."
    block = "block.createevenmorerecipes."
    keys = {
        block + "factory_fluid_input_dock": "Factory Fluid Input Dock",
        block + "factory_fluid_output_dock": "Factory Fluid Output Dock",
        block + "factory_harvest_dock": "Factory Harvest Dock",
        block + "factory_input_dock": "Factory Input Dock",
        block + "factory_output_dock": "Factory Output Dock",
        "item.createevenmorerecipes.factory_survey_tool": "Factory Survey Tool",
    }
    for name, (title, _, _, speed, hours, edge, docks) in LEDGERS.items():
        keys[block + name] = title
        tier = {"speed": speed, "hours": hours, "edge": edge, "docks": docks}
        keys.update(g.tooltip(
            block + name, "Measures a _factory_ while you are there and pays for its work after its chunks were _unloaded_.",
            ("When used with an empty Hand", "_Measures_ for 6 minutes what leaves the Input Docks and what reaches the Output Docks."),
            ("When you come back", "Pays _%(speed)s%%%%_ of the measured speed for up to _%(hours)s hours_, out of _real inputs_." % tier)))
        keys.update(g.info(name,
            "Pays for a factory's work while its chunks are unloaded. Set the area (up to %(edge)s blocks a side) and link up to "
            "%(docks)s docks with the Factory Survey Tool, let the factory run, then use the Ledger with an empty hand: it measures "
            "for 6 minutes, and the slowest of four parts counts. When you come back it pays %(speed)s%%%% of that speed for up to "
            "%(hours)s hours per trip. Only recipes that the machines in the area can run are paid, the inputs are taken from the "
            "docked storages, and nothing is paid once they are empty or the outputs are full. Heated recipes need fuel to leave a "
            "docked storage while measuring, and every Blaze Burner is charged for the whole time. Time counts only while the "
            "player who placed the Ledger is in the game and no chunk of the factory is loaded. If machines or their speeds "
            "changed, measure again." % tier))
    keys.update(g.tooltip(
        block + "factory_input_dock", "Tells a _Factory Ledger_ which storage a factory _takes from_.",
        ("When placed on a Chest, Barrel or Vault", "Everything the factory uses is taken from there, also for the time you were away.")))
    keys.update(g.tooltip(
        block + "factory_output_dock", "Tells a _Factory Ledger_ which storage a factory _fills_.",
        ("When placed on a Chest, Barrel or Vault", "What was made while you were away is put there, as far as it _fits_.")))
    keys.update(g.tooltip(
        "item.createevenmorerecipes.factory_survey_tool", "Sets up a _Factory Ledger_ and shows its area.",
        ("When used on a Factory Ledger", "_Picks_ it."),
        ("When used on a Dock", "_Links_ it to the picked Ledger, or unlinks it."),
        ("When sneak-used on two Docks", "Sends what one factory is paid to _another factory_."),
        ("When used on two other Blocks", "Sets the two _corners_ of the factory's area. _Sneak_ to drop the first corner.")))
    for name, what in (("input", "takes its materials from"), ("output", "puts its products into")):
        keys.update(g.info("factory_%s_dock" % name,
            "Marks the storage a factory %s for a Factory Ledger: a chest, barrel, shulker box or any vault. Place it on the "
            "storage and link it with the Factory Survey Tool. One storage takes one dock, and dock and storage must lie "
            "inside the Ledger's area. A dock that is moved or printed from a schematic starts unlinked." % what))
    for name, what in (("fluid_input", "takes its fluids from"), ("fluid_output", "puts its fluids into")):
        keys.update(g.tooltip(
            block + "factory_%s_dock" % name, "Tells a _Factory Ledger_ which tank a factory %s." % what,
            ("When placed on a Fluid Tank", "The fluid is measured and paid like items are.")))
        keys.update(g.info("factory_%s_dock" % name,
            "Marks the fluid tank a factory %s for a Factory Ledger: any tank except the creative one. Place it on the tank and "
            "link it with the Factory Survey Tool. One tank takes one dock." % what))
    keys.update(g.tooltip(
        block + "factory_harvest_dock", "Pays _renewables_ such as cobblestone, logs and crops that need _no inputs_.",
        ("When placed on a Chest, Barrel or Vault", "At most _256 items an hour_ per Ledger, whatever was measured.")))
    keys.update(g.info("factory_harvest_dock",
        "For farms and generators that take nothing in: cobblestone, stone, basalt, logs, saplings and crops that arrive in its "
        "storage are measured. While you are away the Ledger pays them at its speed, but all its Harvest Docks together give at "
        "most 256 items an hour. Metals, gems and everything else are never paid here."))
    keys.update(g.info("factory_survey_tool",
        "Use it on a Factory Ledger to pick it, on docks to link or unlink them, and on two other blocks to set the corners of "
        "the factory's area. While held it shows the area, the Input Docks in green and the Output Docks in orange. Freight link: sneak-use it on an Output Dock of one factory, then on an Input Dock of another. What the first is paid while you are away then arrives at the second (at most 3456 items wait in a link). Sneak-use a linked dock again to end it."))
    texts = {
        "dock.unlinked": "Not linked to a Factory Ledger",
        "dock.linked": "Linked to the Ledger at %s",
        "tool.ledger": "Factory Ledger picked",
        "tool.no_ledger": "Pick a Factory Ledger first",
        "tool.corner": "First corner set",
        "tool.corner_cleared": "First corner dropped",
        "tool.area": "Area set: measure the factory next",
        "dock.sends": "Freight link: sends its away pay on",
        "dock.receives": "Freight link: receives from another factory",
        "tool.freight_dock": "Freight links join a linked Output Dock to a linked Input Dock",
        "tool.freight_from": "Freight source picked: sneak-use another factory's Input Dock",
        "tool.freight_no_source": "Sneak-use another factory's Output Dock first",
        "tool.freight_on": "Freight link made",
        "tool.freight_off": "Freight link ended at this dock",
        "goggles.harvest": "Harvests per hour (paid: at most %s together):",
        "goggles.fluid_rate": "%s mB %s",
        "tool.too_big": "Too big: at most %s blocks a side",
        "tool.ledger_outside": "The Ledger must be inside the area",
        "tool.dock_added": "Dock linked (%s of %s)",
        "tool.dock_removed": "Dock unlinked",
        "tool.dock_taken": "This dock belongs to another Ledger",
        "tool.docks_full": "This Ledger has all %s docks already",
        "measuring_started": "Measuring: keep the factory running for %s minutes",
        "goggles.owner": "Owner: %s",
        "goggles.docks": "Docks: %s of %s",
        "goggles.no_area": "Set an area with the Factory Survey Tool",
        "goggles.not_measured": "Use with an empty hand to measure",
        "goggles.measuring": "Measuring: %s%%",
        "goggles.ready": "Pays %s%% speed for up to %s h away",
        "goggles.takes": "Takes per hour at full speed:",
        "goggles.makes": "Makes per hour at full speed:",
        "goggles.rate": "%sx %s",
        "goggles.last": "Last payout: %s items for %s min away",
        "problem.none": "All is well",
        "problem.no_fuel": "Heated recipes: fuel must come out of a docked storage",
        "problem.no_owner": "No owner: break it and place it by hand",
        "problem.moving": "Does not work on moving structures",
        "problem.no_area": "No area set",
        "problem.no_docks": "Needs an Input and an Output Dock, or a Harvest Dock",
        "problem.dock_lost": "A linked dock is missing",
        "problem.no_storage": "A dock needs a chest, barrel or vault behind it",
        "problem.outside": "A dock or its storage is outside the area",
        "problem.shared": "Another dock is on the same storage",
        "problem.overlap": "The area overlaps another Ledger's",
        "problem.no_machines": "No running machines in the area",
        "problem.not_loaded": "Part of the area is not loaded",
        "problem.machines_changed": "The machines or their speeds changed: measure again",
        "problem.no_input": "Nothing left the Input Docks",
        "problem.no_output": "Nothing reached the Output Docks",
        "problem.irregular": "The factory stood still for part of the time",
        "problem.no_recipe": "No recipe here makes these outputs from the docked inputs",
        "problem.out_of_input": "Ran out of inputs while you were away",
        "problem.output_full": "The outputs were full while you were away",
    }
    for kind, more in (("time", "lets trips last one hour longer"), ("efficiency", "adds 5 %% of the measured speed")):
        keys.update(g.info("factory_%s_upgrade" % kind, "Right-click a Factory Ledger with it: it " + more + ". A Ledger takes two of each "
                           "and drops them when broken. No Ledger goes past 75 %% or 8 hours, so the Titanium Ledger has no use for them."))
    texts.update({
        "problem.disabled": "The Away Factory is switched off on this server",
        "upgrade.full": "Already has two of these upgrades",
        "upgrade.capped": "Already at the highest value",
        "goggles.upgrades": "Upgrades: %s time, %s efficiency",
        "report.title": "While you were away: Factory Ledger at %s",
    })
    keys.update({away + key: text for key, text in texts.items()})
    source = "createevenmorerecipes.display_source.away_factory"
    keys.update({source: "Factory Ledger", source + ".mode": "Show", source + ".mode.status": "State",
                 source + ".mode.last": "Last payout", source + ".mode.rates": "Measured rates"})
    for path, icon, parent, title, text in ADVANCEMENTS:
        keys.update(g.advancement("away_factory/" + path, g.ref(icon), parent, title, text))
    g.lang(keys)


def main():
    for name, (_, colour, casing, *_numbers) in LEDGERS.items():
        ledger(name, colour, casing)
    dock("factory_input_dock", GREEN, False)
    dock("factory_output_dock", ORANGE, True)
    dock("factory_fluid_input_dock", TEAL, False)
    dock("factory_fluid_output_dock", (90, 130, 230), True)
    dock("factory_harvest_dock", (190, 220, 80), True)
    g.write_json(g.DATA / "tags/item/away_renewables.json", {"values": RENEWABLES})
    survey_tool()
    g.write_json(g.DATA / "tags/block/dockable_storage.json", {"values": [
        {"id": "#c:chests", "required": False}, {"id": "#c:barrels", "required": False}, "#minecraft:shulker_boxes",
        "create:item_vault", *map(g.ref, VAULTS)]})
    g.own_tag("block/away_factory_machines", MACHINES)
    g.tag("minecraft:block/mineable/pickaxe", ["factory_ledger", "factory_input_dock", "factory_output_dock"])
    lang()


if __name__ == "__main__":
    main()
