#!/usr/bin/env python3
"""Generates the Maintenance update's visual assets (textures, models, blockstates, item models).

Usage (from the repo root, needs Pillow):

    python3 tools/maintenance/gen_maintenance_assets.py

One section per build stage (see guide/systems/maintenance.md). Loot tables, tags, recipes and lang are hand-written.
Drawing helpers come from tools/lubrication/gen_lubrication_assets.py. Everything is deterministic, so a rerun
changes nothing.

B1 Cooling: items ice_pack, packed_ice_pack, blue_ice_pack (textures/item/maintenance/); blocks coolant_jacket
(copper plate with a coolant coil and a brass inlet, facing like the Drip Oiler) and compressed_coolant_jacket
(cube_bottom_top, bronze with a frosted coolant window).
B2 Damping: items felt_pad, cork_mount, spring_mount.
B3 Cutting Fluid: blocks cutting_fluid_nozzle (steel plate, sight-slot body, brass spout) and
compressed_cutting_fluid_nozzle (cube_bottom_top, bronze with an amber window and a spout).
B4 Fuel Economy: items fuel_stabilizer (briquette), combustion_catalyst and blazing_additive (vials).
B5 Overdrive: items overdrive_charge, supercharged_overdrive_charge (cells); block overdrive_coil (cube_bottom_top,
brass frame round a copper winding, redstone core; powered=true swaps to the _on textures with a violet core).
B6 Byproduct Recovery: items sorting_reagent (grit pouch), refining_reagent and prismatic_reagent (vials).
B7 Cap raisers: blocks bronze/cast_iron/steel_heat_sink (8 fin plates on a copper core, cutout) and overclock_governor
(the Create encased shaft model with a dial on a steel casing side, per axis like the Kinetic Monitor).
B8a Tools: items maintenance_kit (toolbox) and maintenance_tablet (brass slate).
B8b Service: blocks service_bay / compressed_service_bay (encased shaft, steel casing with three sight glasses,
brass / bronze trim) and service_gauge (dial plate, facing like the Coolant Jacket, lamp lit when powered).
B12 Fluid Expansion grades: items rubber_isolator, zeolite_reagent (vial); blocks oxygen_lance (steel plate, body with
an oxygen-blue sight slot, ceramic tip; facing) and compressed_oxygen_lance (cube_bottom_top, steel, blue window).
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "lubrication"))
from gen_lubrication_assets import (BRASS, BRONZE, COPPER, GUNMETAL, MOD, OIL, STEEL, cube_element, hexc, new,  # noqa: E402
                                    oiler_item_display, outline, pick, plate, ramp, rect, save, write_json)

ICE = ramp("#3d6fa3", "#6b9fd4", "#9cc8f0", "#c8e6ff", "#f2fbff")
PACKED = ramp("#2c4f86", "#4a72b8", "#7aa0e0", "#a9c6f2", "#dcecff")
BLUE_ICE = ramp("#13306e", "#2350a8", "#3f7ae0", "#74a8f6", "#b8d8ff")
COOLANT = ramp("#1c6e7a", "#2fa3b4", "#5ce0f0", "#9ef0fa", "#e0fcff")
LEATHER = ramp("#3b2210", "#5a3518", "#7a4a24", "#9a6436", "#b8804c")
FACING_ROT = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
              "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}


def item_model(name, folder="maintenance"):
    write_json("models/item/%s.json" % name, {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "%s:item/%s/%s" % (MOD, folder, name)},
    })


def facing_blockstate(name):
    write_json("blockstates/%s.json" % name, {"variants": {
        "facing=%s" % f: dict({"model": "%s:block/%s" % (MOD, name)}, **r) for f, r in FACING_ROT.items()}})


def cube_block(name, side, top, bottom=None):
    write_json("models/block/%s.json" % name, {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "side": "%s:block/maintenance/%s" % (MOD, side), "top": "%s:block/maintenance/%s" % (MOD, top),
        "bottom": "%s:block/maintenance/%s" % (MOD, bottom or top)}})
    write_json("models/item/%s.json" % name, {"parent": "%s:block/%s" % (MOD, name)})
    write_json("blockstates/%s.json" % name, {"variants": {"": {"model": "%s:block/%s" % (MOD, name)}}})


# ---------------------------------------------------------------------------------------------------------------------
# B1 Cooling
# ---------------------------------------------------------------------------------------------------------------------

def ice_pack(r):
    """A padded pouch of ice: rounded body, a leather strap across the top, crystal glints."""
    img = new()
    px = img.load()
    for y in range(5, 14):
        for x in range(2, 14):
            if (x in (2, 13) and y in (5, 13)):
                continue
            t = 0.72 - 0.45 * (x - 2) / 11 - 0.12 * (y - 5) / 8
            if (x + y) % 5 == 0:
                t += 0.12
            px[x, y] = pick(r, t)
    # quilting seams
    for x in range(3, 13):
        px[x, 9] = pick(r, 0.28)
    for y in range(6, 13):
        px[7, y] = pick(r, 0.3)
    # strap and buckle
    rect(px, 4, 3, 11, 4, pick(LEATHER, 0.55))
    for x in range(4, 12):
        px[x, 3] = pick(LEATHER, 0.8)
    px[3, 4] = pick(LEATHER, 0.3)
    px[12, 4] = pick(LEATHER, 0.3)
    rect(px, 7, 2, 8, 4, pick(BRASS, 0.7))
    px[7, 2] = pick(BRASS, 0.95)
    # frost glints
    for x, y in ((4, 6), (10, 7), (5, 11), (11, 11)):
        px[x, y] = pick(r, 1.0)
    for x, y in outline(img):
        px[x, y] = pick(r, 0.0)
    return img


def jacket_top():
    """Copper plate with a cyan coolant coil running round it."""
    img = plate(COPPER, True)
    px = img.load()
    coil = [(x, 3) for x in range(3, 13)] + [(12, y) for y in range(4, 13)] + [(x, 12) for x in range(3, 12)] \
        + [(3, y) for y in range(6, 12)] + [(x, 6) for x in range(4, 10)] + [(9, y) for y in range(7, 10)] \
        + [(x, 9) for x in range(6, 9)]
    for i, (x, y) in enumerate(coil):
        px[x, y] = pick(COOLANT, 0.55 + 0.25 * ((i // 2) % 2))
    return img


def jacket_side():
    img = plate(COPPER, False)
    px = img.load()
    for x in range(1, 15):
        px[x, 13] = pick(COOLANT, 0.5 if x % 3 else 0.8)
    return img


def compressed_jacket_side():
    img = plate(BRONZE, False)
    px = img.load()
    for y in range(3, 11):
        for x in range(4, 12):
            if x in (4, 11) or y in (3, 10):
                px[x, y] = pick(BRONZE, 0.05)
            else:
                px[x, y] = pick(COOLANT, 0.9 - 0.45 * (y - 4) / 5)
    for x, y in ((5, 4), (6, 4), (5, 5), (9, 8)):
        px[x, y] = pick(ICE, 1.0)
    for x in range(2, 14):
        px[x, 13] = pick(COOLANT, 0.45 if x % 2 else 0.75)
    for x, y in ((2, 2), (13, 2), (2, 11), (13, 11)):
        px[x, y] = pick(BRONZE, 0.95)
    return img


def compressed_jacket_top():
    img = plate(BRONZE, True)
    px = img.load()
    for y in range(5, 11):
        for x in range(5, 11):
            d = abs(x - 7.5) + abs(y - 7.5)
            px[x, y] = pick(BRASS, 0.9 - d * 0.12) if d < 3.5 else pick(BRONZE, 0.2)
    rect(px, 7, 7, 8, 8, pick(COOLANT, 0.7))
    return img


def gen_cooling():
    for name, r in (("ice_pack", ICE), ("packed_ice_pack", PACKED), ("blue_ice_pack", BLUE_ICE)):
        save(ice_pack(r), "item/maintenance/%s.png" % name)
        item_model(name)
    save(jacket_top(), "block/maintenance/coolant_jacket_top.png")
    save(jacket_side(), "block/maintenance/coolant_jacket_side.png")
    save(plate(BRASS, False), "block/maintenance/attachment_brass.png")
    tex = "%s:block/maintenance/" % MOD
    write_json("models/block/coolant_jacket.json", {
        "textures": {"top": tex + "coolant_jacket_top", "side": tex + "coolant_jacket_side",
                     "brass": tex + "attachment_brass", "particle": tex + "coolant_jacket_side"},
        "elements": [
            {"from": [1, 0, 1], "to": [15, 3, 15], "faces": {
                "up": {"texture": "#top"}, "down": {"texture": "#side"},
                "north": {"texture": "#side", "uv": [1, 13, 15, 16]}, "south": {"texture": "#side", "uv": [1, 13, 15, 16]},
                "east": {"texture": "#side", "uv": [1, 13, 15, 16]}, "west": {"texture": "#side", "uv": [1, 13, 15, 16]}}},
            cube_element([6, 3, 6], [10, 6, 10], "brass"),
        ],
    })
    write_json("models/item/coolant_jacket.json", {"parent": "%s:block/coolant_jacket" % MOD,
                                                   "display": oiler_item_display()})
    facing_blockstate("coolant_jacket")
    save(compressed_jacket_side(), "block/maintenance/compressed_coolant_jacket_side.png")
    save(compressed_jacket_top(), "block/maintenance/compressed_coolant_jacket_top.png")
    cube_block("compressed_coolant_jacket", "compressed_coolant_jacket_side", "compressed_coolant_jacket_top")


# ---------------------------------------------------------------------------------------------------------------------
# B2 Damping
# ---------------------------------------------------------------------------------------------------------------------

FELT = ramp("#3a3a40", "#55555e", "#72727c", "#8e8e98", "#ababb4")
CORK = ramp("#5c3d1e", "#86592c", "#b07a42", "#cf9c62", "#e8c08a")


def felt_pad():
    """A square felt pad, stitched round the edge, seen at a slight angle."""
    img = new()
    px = img.load()
    for y in range(4, 13):
        for x in range(2, 14):
            t = 0.55 + 0.08 * (((x * 7 + y * 3) % 5) - 2) / 2 - 0.2 * (y - 4) / 8
            px[x, y] = pick(FELT, t)
    for x in range(2, 14):
        px[x, 4] = pick(FELT, 0.85)
        px[x, 12] = pick(FELT, 0.15)
    for x in range(3, 13, 2):
        px[x, 6] = pick(FELT, 0.95)
        px[x, 10] = pick(FELT, 0.95)
    for x, y in outline(img):
        px[x, y] = pick(FELT, 0.0)
    return img


def cork_mount():
    """A cork block with an iron base plate and two nail heads."""
    img = new()
    px = img.load()
    for y in range(3, 11):
        for x in range(3, 13):
            t = 0.6 - 0.3 * (x - 3) / 9 + (0.15 if (x * 5 + y * 7) % 6 == 0 else 0) - (0.12 if (x + y * 3) % 7 == 0 else 0)
            px[x, y] = pick(CORK, t)
    for x in range(3, 13):
        px[x, 3] = pick(CORK, 0.9)
    rect(px, 2, 11, 13, 13, pick(STEEL, 0.45))
    for x in range(2, 14):
        px[x, 11] = pick(STEEL, 0.8)
        px[x, 13] = pick(STEEL, 0.2)
    for x in (5, 10):
        px[x, 12] = pick(STEEL, 0.95)
    for x, y in outline(img):
        px[x, y] = pick(CORK, 0.0)
    return img


def spring_mount():
    """A steel coil spring between a cast iron foot and a leather-faced top plate."""
    img = new()
    px = img.load()
    rect(px, 3, 2, 12, 3, pick(LEATHER, 0.6))
    for x in range(3, 13):
        px[x, 2] = pick(LEATHER, 0.85)
    rect(px, 3, 4, 12, 4, pick(STEEL, 0.6))
    for i, y in enumerate(range(5, 12)):
        for x in range(4, 12):
            on = (x + y + (i % 2)) % 4 in (0, 1)
            if on:
                px[x, y] = pick(STEEL, 0.85 - 0.45 * (x - 4) / 7)
    rect(px, 2, 12, 13, 13, pick(GUNMETAL, 0.55))
    for x in range(2, 14):
        px[x, 12] = pick(GUNMETAL, 0.9)
    for x, y in outline(img):
        px[x, y] = pick(GUNMETAL, 0.0)
    return img


def gen_damping():
    for name, img in (("felt_pad", felt_pad()), ("cork_mount", cork_mount()), ("spring_mount", spring_mount())):
        save(img, "item/maintenance/%s.png" % name)
        item_model(name)


# ---------------------------------------------------------------------------------------------------------------------
# B3 Cutting Fluid
# ---------------------------------------------------------------------------------------------------------------------

CUTTING = ramp("#6e5410", "#9c7a22", "#c8a040", "#e6c870", "#f8eab0")


def nozzle_body():
    """Iron body of the nozzle: plate with a band of cutting-fluid amber through a sight slot."""
    img = plate(STEEL, True)
    px = img.load()
    for x in range(4, 12):
        px[x, 7] = pick(STEEL, 0.1)
        px[x, 8] = pick(CUTTING, 0.75 if x % 2 else 0.55)
        px[x, 9] = pick(STEEL, 0.1)
    return img


def compressed_nozzle_side():
    img = plate(BRONZE, False)
    px = img.load()
    for y in range(3, 10):
        for x in range(4, 12):
            if x in (4, 11) or y in (3, 9):
                px[x, y] = pick(BRONZE, 0.05)
            else:
                px[x, y] = pick(CUTTING, 0.85 - 0.45 * (y - 4) / 4)
    for x, y in ((5, 4), (6, 4), (5, 5)):
        px[x, y] = pick(CUTTING, 1.0)
    rect(px, 7, 11, 8, 13, pick(STEEL, 0.6))
    px[7, 14] = pick(CUTTING, 0.8)
    for x, y in ((2, 2), (13, 2), (2, 12), (13, 12)):
        px[x, y] = pick(BRONZE, 0.95)
    return img


def compressed_nozzle_top():
    img = plate(BRONZE, True)
    px = img.load()
    for y in range(5, 11):
        for x in range(5, 11):
            d = abs(x - 7.5) + abs(y - 7.5)
            px[x, y] = pick(STEEL, 0.9 - d * 0.12) if d < 3.5 else pick(BRONZE, 0.2)
    rect(px, 7, 7, 8, 8, pick(CUTTING, 0.7))
    return img


def gen_cutting():
    save(nozzle_body(), "block/maintenance/cutting_fluid_nozzle_body.png")
    save(plate(STEEL, False), "block/maintenance/cutting_fluid_nozzle_steel.png")
    tex = "%s:block/maintenance/" % MOD
    write_json("models/block/cutting_fluid_nozzle.json", {
        "textures": {"body": tex + "cutting_fluid_nozzle_body", "steel": tex + "cutting_fluid_nozzle_steel",
                     "brass": tex + "attachment_brass", "particle": tex + "cutting_fluid_nozzle_body"},
        "elements": [
            cube_element([3, 0, 3], [13, 2, 13], "steel"),
            cube_element([5, 2, 5], [11, 7, 11], "body"),
            cube_element([7, 7, 7], [9, 11, 9], "brass"),
        ],
    })
    write_json("models/item/cutting_fluid_nozzle.json", {"parent": "%s:block/cutting_fluid_nozzle" % MOD,
                                                         "display": oiler_item_display()})
    facing_blockstate("cutting_fluid_nozzle")
    save(compressed_nozzle_side(), "block/maintenance/compressed_cutting_fluid_nozzle_side.png")
    save(compressed_nozzle_top(), "block/maintenance/compressed_cutting_fluid_nozzle_top.png")
    cube_block("compressed_cutting_fluid_nozzle", "compressed_cutting_fluid_nozzle_side",
               "compressed_cutting_fluid_nozzle_top")


# ---------------------------------------------------------------------------------------------------------------------
# B4 Fuel Economy
# ---------------------------------------------------------------------------------------------------------------------

CHARCOAL = ramp("#1a1612", "#2c2620", "#45392e", "#5e4e3e", "#7a6650")
TALLOW = ramp("#9c8a5a", "#c2b07a", "#ddd09a", "#eee4b8", "#faf4dc")
SULFUR = ramp("#7a6a10", "#b09a1c", "#d8c232", "#ecdc5a", "#fbf2a0")
BLAZE = ramp("#7a1e04", "#c4420c", "#f07a18", "#ffb43a", "#fff0a0")
GLASS = ramp("#6d8f98", "#97b8c0", "#c8e2e8", "#eef9fb")


def briquette():
    """Fuel Stabilizer: a charcoal briquette wrapped in a tallow band."""
    img = new()
    px = img.load()
    for y in range(4, 13):
        for x in range(3, 13):
            if (x, y) in ((3, 4), (12, 4), (3, 12), (12, 12)):
                continue
            t = 0.55 - 0.35 * (x - 3) / 9 + (0.2 if (x * 3 + y * 5) % 7 == 0 else 0)
            px[x, y] = pick(CHARCOAL, t)
    for x in range(3, 13):
        for y in (7, 8, 9):
            px[x, y] = pick(TALLOW, 0.75 - 0.4 * (x - 3) / 9 - (0.15 if y == 9 else 0))
    for x, y in outline(img):
        px[x, y] = pick(CHARCOAL, 0.0)
    return img


def vial(liquid, cork=LEATHER, glow=False):
    """A stoppered glass vial: neck at the top, a round body holding the liquid."""
    img = new()
    px = img.load()
    rect(px, 6, 1, 9, 2, pick(cork, 0.6))
    px[6, 1] = pick(cork, 0.85)
    rect(px, 6, 3, 9, 4, pick(GLASS, 0.5))
    for y in range(5, 15):
        for x in range(3, 13):
            dx, dy = x - 7.5, y - 9.5
            if dx * dx / 25 + dy * dy / 25 > 1.0:
                continue
            if y <= 6:
                px[x, y] = pick(GLASS, 0.7)
            else:
                t = 0.85 - 0.5 * (x - 3) / 9 - 0.15 * (y - 7) / 7
                px[x, y] = pick(liquid, t + (0.15 if glow and (x + y) % 4 == 0 else 0))
    px[5, 8] = pick(GLASS, 1.0)
    px[5, 9] = pick(GLASS, 0.9)
    for x, y in outline(img):
        px[x, y] = pick(GLASS, 0.0) if not glow else pick(liquid, 0.0)
    return img


def gen_fuel():
    for name, img in (("fuel_stabilizer", briquette()), ("combustion_catalyst", vial(SULFUR)),
                      ("blazing_additive", vial(BLAZE, cork=GUNMETAL, glow=True))):
        save(img, "item/maintenance/%s.png" % name)
        item_model(name)


# ---------------------------------------------------------------------------------------------------------------------
# B5 Overdrive
# ---------------------------------------------------------------------------------------------------------------------

SPARK = ramp("#5a1a7a", "#8a2ec4", "#b860f0", "#dca0ff", "#f6e6ff")
REDSTONE = ramp("#4a0a0a", "#8a1010", "#c41c1c", "#f04040", "#ff9a9a")


def charge(core, cap):
    """Overdrive Charge: a squat cell with metal caps and a glowing core band."""
    img = new()
    px = img.load()
    for y in range(3, 14):
        for x in range(4, 12):
            t = 0.8 - 0.5 * (x - 4) / 7
            if y <= 4 or y >= 12:
                px[x, y] = pick(cap, t)
            else:
                px[x, y] = pick(core, t + (0.2 if (x + y) % 5 == 0 else 0))
    rect(px, 7, 1, 8, 2, pick(cap, 0.9))
    for x in range(5, 11):
        px[x, 8] = pick(SPARK, 0.95 if x % 2 else 0.75)
    for x, y in outline(img):
        px[x, y] = pick(cap, 0.0)
    return img


def coil_side(lit):
    """Brass frame around a copper winding, a redstone core showing through the middle."""
    img = plate(BRASS, False)
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            band = (y - 3) % 2
            px[x, y] = pick(COPPER, 0.75 - 0.35 * (x - 3) / 9 - 0.2 * band)
    core = SPARK if lit else REDSTONE
    for y in range(6, 10):
        for x in range(6, 10):
            px[x, y] = pick(core, 0.95 - 0.12 * (abs(x - 7.5) + abs(y - 7.5)) + (0.1 if lit else 0))
    return img


def coil_top(lit):
    img = plate(BRASS, True)
    px = img.load()
    for y in range(4, 12):
        for x in range(4, 12):
            d = max(abs(x - 7.5), abs(y - 7.5))
            px[x, y] = pick(COPPER, 0.8 - 0.1 * d) if d > 1.5 else pick(SPARK if lit else REDSTONE, 0.85)
    return img


def gen_overdrive():
    save(charge(REDSTONE, COPPER), "item/maintenance/overdrive_charge.png")
    save(charge(SPARK, BRASS), "item/maintenance/supercharged_overdrive_charge.png")
    item_model("overdrive_charge")
    item_model("supercharged_overdrive_charge")
    tex = "%s:block/maintenance/" % MOD
    for lit in (False, True):
        suffix = "_on" if lit else ""
        save(coil_side(lit), "block/maintenance/overdrive_coil_side%s.png" % suffix)
        save(coil_top(lit), "block/maintenance/overdrive_coil_top%s.png" % suffix)
        write_json("models/block/overdrive_coil%s.json" % suffix, {
            "parent": "minecraft:block/cube_bottom_top", "textures": {
                "side": tex + "overdrive_coil_side" + suffix, "top": tex + "overdrive_coil_top" + suffix,
                "bottom": tex + "overdrive_coil_top" + suffix}})
    write_json("models/item/overdrive_coil.json", {"parent": "%s:block/overdrive_coil" % MOD})
    write_json("blockstates/overdrive_coil.json", {"variants": {
        "powered=false": {"model": "%s:block/overdrive_coil" % MOD},
        "powered=true": {"model": "%s:block/overdrive_coil_on" % MOD}}})


# ---------------------------------------------------------------------------------------------------------------------
# B6 Byproduct Recovery
# ---------------------------------------------------------------------------------------------------------------------

CLAY = ramp("#5a6070", "#7a8296", "#9aa2b4", "#b8c0d0", "#dce2ec")
KELP = ramp("#1e3a14", "#2e5a1e", "#447a2a", "#5e9a3a", "#86be5a")
AMBER = ramp("#5a3008", "#8a5010", "#c07a1c", "#e8a632", "#fcd88a")
PRISM = ramp("#3a2a6e", "#5a5ac0", "#6ab0e8", "#a6ecd8", "#f4f0ff")


def pouch(fill, speck):
    """Sorting Reagent: a cloth pouch of grey grit with green flecks, tied at the neck."""
    img = new()
    px = img.load()
    for y in range(5, 15):
        for x in range(3, 13):
            dx, dy = x - 7.5, y - 10
            if dx * dx / 25 + dy * dy / 22 > 1.0:
                continue
            t = 0.8 - 0.5 * (x - 3) / 9 - 0.1 * (y - 5) / 9
            px[x, y] = pick(speck, 0.7) if (x * 5 + y * 3) % 7 == 0 else pick(fill, t)
    rect(px, 6, 3, 9, 4, pick(LEATHER, 0.7))
    rect(px, 7, 1, 8, 2, pick(fill, 0.85))
    for x, y in outline(img):
        px[x, y] = pick(fill, 0.0)
    return img


def gen_byproduct():
    for name, img in (("sorting_reagent", pouch(CLAY, KELP)), ("refining_reagent", vial(AMBER)),
                      ("prismatic_reagent", vial(PRISM, cork=BRASS, glow=True))):
        save(img, "item/maintenance/%s.png" % name)
        item_model(name)


# ---------------------------------------------------------------------------------------------------------------------
# B7 Cap raisers
# ---------------------------------------------------------------------------------------------------------------------

CAST_IRON = ramp("#1e1e22", "#33343a", "#4c4e56", "#686b75", "#8a8e98")
SINK_METALS = (("bronze", BRONZE), ("cast_iron", CAST_IRON), ("steel", STEEL))


def fin_face(r):
    """The flat face of a fin plate: brushed metal with a copper ring where the core passes through."""
    img = plate(r, False)
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            if x in (3, 12) or y in (3, 12):
                px[x, y] = pick(COPPER, 0.35)
            elif 4 <= x <= 11 and 4 <= y <= 11:
                px[x, y] = pick(COPPER, 0.75 - 0.35 * (x + y - 8) / 14)
    return img


def fin_side(r):
    """Fin edges seen from the side: one bright row per fin (even rows), copper core in the gaps."""
    img = new()
    px = img.load()
    for y in range(16):
        for x in range(16):
            if y % 2 == 0:
                px[x, y] = pick(r, 0.85 - 0.5 * x / 15)
            else:
                px[x, y] = pick(COPPER, 0.3 - 0.15 * x / 15)
    return img


def heat_sink_model(metal):
    tex = "%s:block/maintenance/" % MOD
    faces_fin = {"up": {"texture": "#fin"}, "down": {"texture": "#fin"}}
    elements = [{"from": [4, 0, 4], "to": [12, 16, 12], "faces": {
        d: {"texture": "#core"} for d in ("north", "south", "east", "west")}}]
    for y in range(0, 16, 2):
        side = {"texture": "#side", "uv": [0, 15 - y, 16, 16 - y]}
        elements.append({"from": [0, y, 0], "to": [16, y + 1, 16], "faces": dict(faces_fin, **{
            d: dict(side) for d in ("north", "south", "east", "west")})})
    write_json("models/block/%s_heat_sink.json" % metal, {
        "render_type": "minecraft:cutout",
        "textures": {"fin": tex + "%s_heat_sink_fin" % metal, "side": tex + "%s_heat_sink_side" % metal,
                     "core": tex + "heat_sink_core", "particle": tex + "%s_heat_sink_fin" % metal},
        "elements": elements})
    write_json("models/item/%s_heat_sink.json" % metal, {"parent": "%s:block/%s_heat_sink" % (MOD, metal)})
    write_json("blockstates/%s_heat_sink.json" % metal, {"variants": {"": {"model": "%s:block/%s_heat_sink" % (MOD, metal)}}})


def governor_side():
    """Steel casing with a governor dial: a brass bezel, a red needle past the end of the scale."""
    from PIL import Image
    img = Image.open(Path(__file__).resolve().parents[2] / "src/main/resources/assets" / MOD
                     / "textures/block/steel_casing.png").convert("RGBA").crop((0, 0, 16, 16))
    px = img.load()
    for y in range(4, 12):
        for x in range(4, 12):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.2:
                px[x, y] = pick(BRASS, 0.55) if d > 3.2 else pick(GLASS, 0.85 - 0.08 * d)
    for x, y in ((5, 9), (5, 7), (6, 5), (8, 5), (10, 6)):
        px[x, y] = pick(GUNMETAL, 0.2)
    for x, y in ((8, 8), (9, 7), (10, 7)):
        px[x, y] = (200, 40, 40, 255)
    px[7, 8] = pick(GUNMETAL, 0.0)
    return img


def gen_cap_raisers():
    for metal, r in SINK_METALS:
        save(fin_face(r), "block/maintenance/%s_heat_sink_fin.png" % metal)
        save(fin_side(r), "block/maintenance/%s_heat_sink_side.png" % metal)
        heat_sink_model(metal)
    save(plate(COPPER, False), "block/maintenance/heat_sink_core.png")
    save(governor_side(), "block/maintenance/overclock_governor_side.png")
    side = "%s:block/maintenance/overclock_governor_side" % MOD
    write_json("models/block/overclock_governor.json", {"parent": "create:block/encased_shaft/block", "textures": {
        "casing": side, "opening": "%s:block/steel_casing_opening" % MOD, "particle": side}})
    write_json("models/item/overclock_governor.json", {"parent": "%s:block/overclock_governor" % MOD})
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}
    write_json("blockstates/overclock_governor.json", {"variants": {
        "axis=%s" % a: dict({"model": "%s:block/overclock_governor" % MOD, "uvlock": True}, **r) for a, r in rot.items()}})

# ---------------------------------------------------------------------------------------------------------------------
# B8a Kit and Tablet
# ---------------------------------------------------------------------------------------------------------------------

ANDESITE = ramp("#4a4c48", "#6a6d67", "#8c8f88", "#a9aca4", "#c8cac2")
SCREEN = ramp("#0c1a1e", "#123a40", "#1f6a70", "#3fb0a8", "#9ff0d8")


def toolbox():
    """Maintenance Kit: an andesite-cased toolbox with a leather handle and a brass latch."""
    img = new()
    px = img.load()
    for y in range(6, 14):
        for x in range(1, 15):
            px[x, y] = pick(ANDESITE, 0.8 - 0.45 * (x - 1) / 13 - (0.15 if y >= 12 else 0))
    for x in range(1, 15):
        px[x, 8] = pick(ANDESITE, 0.25)
    rect(px, 5, 3, 10, 3, pick(LEATHER, 0.7))
    px[5, 4] = px[5, 5] = pick(LEATHER, 0.5)
    px[10, 4] = px[10, 5] = pick(LEATHER, 0.4)
    rect(px, 7, 8, 8, 9, pick(BRASS, 0.85))
    for x, y in ((2, 10), (13, 10)):
        px[x, y] = pick(COPPER, 0.7)
    for x, y in outline(img):
        px[x, y] = pick(ANDESITE, 0.0)
    return img


def tablet():
    """Maintenance Tablet: a brass-framed slate with a teal screen showing three channel bars."""
    img = new()
    px = img.load()
    for y in range(1, 15):
        for x in range(3, 13):
            px[x, y] = pick(BRASS, 0.75 - 0.4 * (x - 3) / 9)
    for y in range(3, 12):
        for x in range(5, 11):
            px[x, y] = pick(SCREEN, 0.25 + 0.15 * (y % 2))
    for y, length, r in ((4, 5, OIL), (6, 3, COOLANT), (8, 2, ramp("#7a1010", "#c41c1c", "#f04040", "#ff8080"))):
        for x in range(5, 5 + length):
            px[x, y] = pick(r, 0.8)
    px[7, 13] = px[8, 13] = pick(GUNMETAL, 0.3)
    for x, y in outline(img):
        px[x, y] = pick(BRASS, 0.0)
    return img


def gen_tools():
    for name, img in (("maintenance_kit", toolbox()), ("maintenance_tablet", tablet())):
        save(img, "item/maintenance/%s.png" % name)
        item_model(name)

# ---------------------------------------------------------------------------------------------------------------------
# B8b Service Bay and Service Gauge
# ---------------------------------------------------------------------------------------------------------------------

CUT = ramp("#5a4208", "#8a6a14", "#c09a2a", "#e6c254", "#f8e69a")


def bay_side(trim):
    """Steel casing with three sight glasses (oil, coolant, cutting fluid) above a vent strip; trim colours the rim."""
    from PIL import Image
    img = Image.open(Path(__file__).resolve().parents[2] / "src/main/resources/assets" / MOD
                     / "textures/block/steel_casing.png").convert("RGBA").crop((0, 0, 16, 16))
    px = img.load()
    for i, liquid in enumerate((OIL, COOLANT, CUT)):
        x0 = 3 + i * 4
        for y in range(3, 10):
            for x in range(x0, x0 + 3):
                if y == 3 or y == 9:
                    px[x, y] = pick(trim, 0.6)
                else:
                    px[x, y] = pick(liquid, 0.85 - 0.08 * (y - 4)) if y >= 5 else pick(GLASS, 0.8)
    for x in range(3, 13):
        px[x, 11] = pick(GUNMETAL, 0.1 if x % 2 else 0.35)
        px[x, 12] = pick(trim, 0.45)
    return img


def gauge_face(lit):
    """The Service Gauge's dial: brass plate, a round dial with a needle, a lamp in the corner."""
    img = plate(BRASS, True)
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            d = ((x - 7.5) ** 2 + (y - 8) ** 2) ** 0.5
            if d <= 4.6:
                px[x, y] = pick(GUNMETAL, 0.3) if d > 3.8 else pick(GLASS, 0.9 - 0.06 * d)
    for x, y in ((6, 9), (7, 8), (8, 7), (9, 6)):
        px[x, y] = (200, 40, 40, 255)
    px[7, 8] = pick(GUNMETAL, 0.0)
    for x, y in ((12, 2), (13, 2), (12, 3), (13, 3)):
        px[x, y] = (255, 70, 60, 255) if lit else (90, 20, 20, 255)
    return img


def gen_service():
    tex = "%s:block/maintenance/" % MOD
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}
    for name, trim in (("service_bay", BRASS), ("compressed_service_bay", BRONZE)):
        save(bay_side(trim), "block/maintenance/%s_side.png" % name)
        write_json("models/block/%s.json" % name, {"parent": "create:block/encased_shaft/block", "textures": {
            "casing": tex + name + "_side", "opening": "%s:block/steel_casing_opening" % MOD, "particle": tex + name + "_side"}})
        write_json("models/item/%s.json" % name, {"parent": "%s:block/%s" % (MOD, name)})
        write_json("blockstates/%s.json" % name, {"variants": {
            "axis=%s" % a: dict({"model": "%s:block/%s" % (MOD, name), "uvlock": True}, **r) for a, r in rot.items()}})
    for lit in (False, True):
        suffix = "_on" if lit else ""
        save(gauge_face(lit), "block/maintenance/service_gauge_face%s.png" % suffix)
        write_json("models/block/service_gauge%s.json" % suffix, {
            "textures": {"face": tex + "service_gauge_face" + suffix, "side": tex + "attachment_brass",
                         "particle": tex + "attachment_brass"},
            "elements": [{"from": [2, 0, 2], "to": [14, 3, 14], "faces": {
                "up": {"texture": "#face"}, "down": {"texture": "#side"},
                "north": {"texture": "#side", "uv": [2, 13, 14, 16]}, "south": {"texture": "#side", "uv": [2, 13, 14, 16]},
                "east": {"texture": "#side", "uv": [2, 13, 14, 16]}, "west": {"texture": "#side", "uv": [2, 13, 14, 16]}}}]})
    write_json("models/item/service_gauge.json", {"parent": "%s:block/service_gauge" % MOD,
                                                  "display": oiler_item_display()})
    write_json("blockstates/service_gauge.json", {"variants": {
        "facing=%s,powered=%s" % (f, str(p).lower()): dict({"model": "%s:block/service_gauge%s" % (MOD, "_on" if p else "")}, **r)
        for f, r in FACING_ROT.items() for p in (False, True)}})


# ---------------------------------------------------------------------------------------------------------------------
# B12 Fluid Expansion grades
# ---------------------------------------------------------------------------------------------------------------------

RUBBER = ramp("#141414", "#222224", "#333338", "#46464c", "#5c5c64")
ZEOLITE = ramp("#6a5a3a", "#9a8a5e", "#c4b68a", "#e0d6b0", "#f6f0dc")
OXYGEN = ramp("#1c3c7a", "#2e5cb4", "#4f86e0", "#86b2f4", "#c8dcff")
CERAMIC = ramp("#8a7a6a", "#b0a090", "#d0c4b4", "#e8dfd2", "#faf6ee")


def rubber_isolator():
    """A black rubber block bonded between two steel plates, a steel spring visible through its middle."""
    img = new()
    px = img.load()
    rect(px, 2, 2, 13, 3, pick(STEEL, 0.6))
    for x in range(2, 14):
        px[x, 2] = pick(STEEL, 0.9)
    for y in range(4, 12):
        for x in range(3, 13):
            t = 0.6 - 0.35 * (x - 3) / 9 + (0.12 if (x * 3 + y * 5) % 9 == 0 else 0)
            px[x, y] = pick(RUBBER, t)
    for y in range(5, 11):
        if y % 2:
            for x in range(6, 10):
                px[x, y] = pick(STEEL, 0.85 - 0.1 * (x - 6))
    rect(px, 2, 12, 13, 13, pick(STEEL, 0.45))
    for x in range(2, 14):
        px[x, 13] = pick(STEEL, 0.2)
    for x, y in outline(img):
        px[x, y] = pick(RUBBER, 0.0)
    return img


def lance_body():
    """Steel body of the lance: plate with a band of oxygen blue through a sight slot."""
    img = plate(STEEL, True)
    px = img.load()
    for x in range(4, 12):
        px[x, 7] = pick(STEEL, 0.1)
        px[x, 8] = pick(OXYGEN, 0.8 if x % 2 else 0.6)
        px[x, 9] = pick(STEEL, 0.1)
    return img


def lance_tip():
    """The ceramic tip (the burner's Ceramic Nozzle) with a dark bore."""
    img = plate(CERAMIC, False)
    px = img.load()
    rect(px, 6, 6, 9, 9, pick(CERAMIC, 0.2))
    rect(px, 7, 7, 8, 8, pick(OXYGEN, 0.3))
    return img


def compressed_lance_side():
    img = plate(STEEL, False)
    px = img.load()
    for y in range(3, 10):
        for x in range(4, 12):
            if x in (4, 11) or y in (3, 9):
                px[x, y] = pick(STEEL, 0.05)
            else:
                px[x, y] = pick(OXYGEN, 0.85 - 0.45 * (y - 4) / 4)
    for x, y in ((5, 4), (6, 4), (5, 5)):
        px[x, y] = pick(OXYGEN, 1.0)
    rect(px, 7, 11, 8, 13, pick(CERAMIC, 0.6))
    for x, y in ((2, 2), (13, 2), (2, 12), (13, 12)):
        px[x, y] = pick(STEEL, 0.95)
    return img


def compressed_lance_top():
    img = plate(STEEL, True)
    px = img.load()
    for y in range(5, 11):
        for x in range(5, 11):
            d = abs(x - 7.5) + abs(y - 7.5)
            px[x, y] = pick(CERAMIC, 0.9 - d * 0.12) if d < 3.5 else pick(STEEL, 0.2)
    rect(px, 7, 7, 8, 8, pick(OXYGEN, 0.5))
    return img


def gen_fe_grades():
    save(rubber_isolator(), "item/maintenance/rubber_isolator.png")
    item_model("rubber_isolator")
    save(vial(ZEOLITE, cork=STEEL), "item/maintenance/zeolite_reagent.png")
    item_model("zeolite_reagent")
    save(lance_body(), "block/maintenance/oxygen_lance_body.png")
    save(lance_tip(), "block/maintenance/oxygen_lance_tip.png")
    tex = "%s:block/maintenance/" % MOD
    write_json("models/block/oxygen_lance.json", {
        "textures": {"body": tex + "oxygen_lance_body", "steel": tex + "cutting_fluid_nozzle_steel",
                     "tip": tex + "oxygen_lance_tip", "particle": tex + "oxygen_lance_body"},
        "elements": [
            cube_element([4, 0, 4], [12, 2, 12], "steel"),
            cube_element([6, 2, 6], [10, 9, 10], "body"),
            cube_element([7, 9, 7], [9, 13, 9], "tip"),
        ],
    })
    write_json("models/item/oxygen_lance.json", {"parent": "%s:block/oxygen_lance" % MOD,
                                                 "display": oiler_item_display()})
    facing_blockstate("oxygen_lance")
    save(compressed_lance_side(), "block/maintenance/compressed_oxygen_lance_side.png")
    save(compressed_lance_top(), "block/maintenance/compressed_oxygen_lance_top.png")
    cube_block("compressed_oxygen_lance", "compressed_oxygen_lance_side", "compressed_oxygen_lance_top")


if __name__ == "__main__":
    gen_cooling()
    gen_damping()
    gen_cutting()
    gen_fuel()
    gen_overdrive()
    gen_byproduct()
    gen_cap_raisers()
    gen_tools()
    gen_service()
    gen_fe_grades()
