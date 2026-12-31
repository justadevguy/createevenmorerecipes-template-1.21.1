#!/usr/bin/env python3
"""Industry V chat 2 by hand: the Line Shaft, the Drop Pulley, the Warning Beacons and the riveted textures of the decor.

    python3 tools/industry5/gen_industry5.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

IRON = "minecraft:block/iron_block"
DARK = "minecraft:block/anvil"
AXIS = {"axis": "create:block/axis", "top": "create:block/axis_top"}


def rod(frm, to):
    faces = {f: "axis" for f in ("east", "west", "up", "down")}
    faces.update({"north": "top", "south": "top"})
    return g.box(frm, to, faces)


def model(path, textures, elements, particle):
    g.write_model(path, {"parent": "minecraft:block/block", "textures": dict(textures, particle=particle), "elements": elements})


def kinetic(block, elements, textures):
    """A housing that stays put (authored for the Z axis) and its item model with the shaft in it."""
    model("block/industry5/%s" % block, textures, elements, textures["m"])
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {
        "axis=z": {"model": "%s:block/industry5/%s" % (g.MOD, block)},
        "axis=x": {"model": "%s:block/industry5/%s" % (g.MOD, block), "y": 90}}})
    g.loot(block)


# ---- Line Shaft and Drop Pulley ---------------------------------------------------------------------------------------

housing = {"m": DARK, "p": IRON}
# a hanger from the ceiling with a bearing around the shaft
hanger = [g.box((3, 15, 4), (13, 16, 12), "#p"), g.box((4, 10, 6), (6, 15, 10), "#m"), g.box((10, 10, 6), (12, 15, 10), "#m"),
          g.box((4, 4, 6), (6, 10, 10), "#m"), g.box((10, 4, 6), (12, 10, 10), "#m"), g.box((6, 4, 6), (10, 6, 10), "#m")]
# two thin bearing blocks, the wheel between them
bearings = [g.box((5, 5, 0), (11, 11, 2), "#m"), g.box((5, 5, 14), (11, 11, 16), "#m")]
for block, elements in (("line_shaft", hanger), ("drop_pulley", bearings)):
    kinetic(block, elements, housing)

shaft = [rod((6, 6, 0), (10, 10, 16))]
model("block/industry5/line_shaft_spin", AXIS, shaft, AXIS["axis"])
wheel = shaft + [g.box((2, 6, 5), (14, 10, 11), "#w"), g.box((6, 2, 5), (10, 14, 11), "#w"),
                 g.box((3, 3, 5.5), (13, 13, 10.5), "#w")]
model("block/industry5/drop_pulley_spin", dict(AXIS, w=IRON), wheel, IRON)
belt = [g.box((1, -8, 6.5), (2, 8, 9.5), "#b"), g.box((14, -8, 6.5), (15, 8, 9.5), "#b")]
model("block/industry5/drop_belt", {"b": "minecraft:block/brown_wool"}, belt, "minecraft:block/brown_wool")

for block, spin, elements in (("line_shaft", "line_shaft_spin", hanger + shaft), ("drop_pulley", "drop_pulley_spin", bearings + wheel)):
    model("block/industry5/%s_item" % block, dict(AXIS, m=DARK, p=IRON, w=IRON), elements, DARK)
    g.block_item(block, "%s:block/industry5/%s_item" % (g.MOD, block))

g.shaped("crafting/industry5/line_shaft", [" C ", "SSS"], {"C": "galvanized_bracket", "S": "create:shaft"}, "line_shaft", 3)
g.shaped("crafting/industry5/drop_pulley", ["BPB", " S "], {"B": "create:belt_connector", "P": "steel_curved_plate", "S": "line_shaft"},
         "drop_pulley", 2)

# ---- Warning Beacons --------------------------------------------------------------------------------------------------

BEACONS = [("amber_warning_beacon", "Amber Warning Beacon", (232, 140, 20), "minecraft:orange_dye"),
           ("red_warning_beacon", "Red Warning Beacon", (200, 40, 30), "minecraft:red_dye")]
for block, name, colour, dye in BEACONS:
    for state, shade, factor in (("off", 0.55, 0), ("on", 1.25, 14)):
        img = g.noise(g.shade(colour, shade), block + state, 10)
        g.rect(img, 0, 7, 16, 9, g.shade(colour, shade * 1.2 if state == "on" else 0.75))
        g.save_texture("block/industry5/%s_%s" % (block, state), img)
        textures = {"m": DARK, "l": "%s:block/industry5/%s_%s" % (g.MOD, block, state)}
        model("block/industry5/%s_%s" % (block, state), textures,
              [g.box((4, 0, 4), (12, 3, 12), "#m"), g.box((5, 3, 5), (11, 10, 11), "#l"), g.box((6, 10, 6), (10, 11, 10), "#m")], DARK)
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {
        "lit=false": {"model": "%s:block/industry5/%s_off" % (g.MOD, block)},
        "lit=true": {"model": "%s:block/industry5/%s_on" % (g.MOD, block)}}})
    g.block_item(block, "%s:block/industry5/%s_off" % (g.MOD, block))
    g.loot(block)
    g.shaped("crafting/industry5/%s" % block, [" D ", " T ", " B "],
             {"D": dye, "T": "minecraft:redstone_torch", "B": "galvanized_bracket"}, block, 2)

g.tag("minecraft:block/mineable/pickaxe", ["line_shaft", "drop_pulley"] + [b[0] for b in BEACONS])

# ---- Riveted textures for the decor lines (tools/decor/gen_decor.py) -------------------------------------------------


def rivets(colour, seed, spots, band=None):
    img = g.plate(colour, seed)
    if band:
        for x in band:
            g.rect(img, x, 0, x + 1, 16, g.shade(colour, 0.65))
    for x, y in spots:
        g.rect(img, x, y, x + 2, y + 2, g.shade(colour, 1.4))
        g.rect(img, x, y + 2, x + 2, y + 3, g.shade(colour, 0.5))
    return img


STEEL = (120, 126, 136)
corners = [(2, 2), (7, 2), (12, 2), (2, 11), (7, 11), (12, 11)]
g.save_texture("block/industry5/riveted_steel", rivets(STEEL, 1, corners))
g.save_texture("block/industry5/riveted_column", rivets(STEEL, 2, [(x, y) for x in (1, 13) for y in (1, 6, 11)], band=(4, 11)))
g.save_texture("block/industry5/riveted_column_end", rivets((96, 100, 110), 3, [(2, 2), (12, 2), (2, 11), (12, 11)]))
g.save_texture("block/industry5/box_beam", rivets((104, 110, 122), 4, [(x, y) for x in (2, 7, 12) for y in (1, 12)], band=(0, 15)))

# ---- Lang, advancement -----------------------------------------------------------------------------------------------

# ---- Rotors (chat 3; the items are Java, industry5/Rotors) ---------------------------------------------------------------

ROTORS = [("steel_rotor", "Steel Rotor", (132, 138, 148), 25, 2), ("titanium_rotor", "Titanium Rotor", (188, 190, 200), 40, 4),
          ("carbon_steel_rotor", "Carbon Steel Rotor", (86, 90, 100), 60, 6)]
for item, name, colour, bonus, hours in ROTORS:
    g.save_texture("item/%s" % item, g.item_shape("gear", colour, (90, 190, 120)))
    g.flat_item(item)

lang = {}
for item, name, colour, bonus, hours in ROTORS:
    lang["item.%s.%s" % (g.MOD, item)] = name
    lang.update(g.tooltip("item.%s.%s" % (g.MOD, item), "A _balanced_ turbine rotor.",
                          ("Right-click a turbine", "Carries _%d%%%% more stress_ for about _%d hours_ of running." % (bonus, hours))))
    lang.update(g.info(item, "Click it on any turbine for %d%%%% more stress capacity. It wears out after about %d hours of running and "
                       "comes back as an unbalanced rotor, which the Balancing Machine trues up again. Sneak with an empty hand to take it out."
                       % (bonus, hours)))
lang["%s.rotor.fitted" % g.MOD] = "%s: %s%% life left"
lang["%s.rotor.worn" % g.MOD] = "Rotor worn out: balance it again"
lang["%s.rotor.installed" % g.MOD] = "Fitted: %s"
entries = g.advancement("industry5/fit_rotor", "steel_rotor", "industry5/balancing_machine", "Well Balanced",
                        "Fit a balanced rotor to a turbine")
g.write_json(g.DATA / "advancement/industry5/fit_rotor.json", {
    "display": {"icon": {"id": "%s:steel_rotor" % g.MOD}, "title": {"translate": "advancements.%s.industry5.fit_rotor.title" % g.MOD},
                "description": {"translate": "advancements.%s.industry5.fit_rotor.description" % g.MOD}, "frame": "task",
                "show_toast": True, "announce_to_chat": True, "hidden": False},
    "parent": "%s:industry5/balancing_machine" % g.MOD, "criteria": {"done": {"trigger": "minecraft:impossible"}}})
lang.update(entries)
lang["block.%s.line_shaft" % g.MOD] = "Line Shaft"
lang["block.%s.drop_pulley" % g.MOD] = "Drop Pulley"
lang.update(g.tooltip("block.%s.line_shaft" % g.MOD, "A _shaft_ in a _hanger bearing_, for running power overhead.",
                      ("In a row", "Passes _rotation_ along like a shaft.")))
lang.update(g.tooltip("block.%s.drop_pulley" % g.MOD, "A pulley that _belts itself_ to another straight below or above.",
                      ("Two in one column", "Up to _6 blocks_ apart with only open space between and the same axis: both turn alike.")))
lang.update(g.info("line_shaft", "A shaft in a hanger bearing. Run it under a roof and drop power to machines with Drop Pulleys."))
lang.update(g.info("drop_pulley", "Put one on the line shaft and one straight below it, 2 to 6 blocks, facing the same way. "
                   "They belt themselves together and turn at the same speed. A block in between throws the belt off."))
for block, name, colour, dye in BEACONS:
    lang["block.%s.%s" % (g.MOD, block)] = name
    lang.update(g.tooltip("block.%s.%s" % (g.MOD, block), "A lamp that _flashes_ to warn.",
                          ("With a redstone signal", "Flashes about once a second.")))
    lang.update(g.info(block, "Flashes while it has a redstone signal."))
lang["%s.drop_pulley.no_belt" % g.MOD] = "No belt: needs a Drop Pulley straight above or below"
lang["%s.drop_pulley.below" % g.MOD] = "Belted to the pulley %s blocks below"
lang["%s.drop_pulley.above" % g.MOD] = "Belted to the pulley %s blocks above"
lang.update(g.advancement("industry5/drop_pulley", "drop_pulley", "fluid_industry/root", "Overhead Power",
                          "Build a Line Shaft or a Drop Pulley", items=["drop_pulley", "line_shaft"]))
g.lang(lang)
