#!/usr/bin/env python3
"""Sifting Industry chat 5: the Deck Sifter and Mesh Changer (models, loot, crafting, tags, advancements, lang, JEI
pages). The Rotary Screen and Shaker Table are in machines_table.py, the Yield Monitor in sensors_table.py, Mixed Spoil in
gen_decor.py and gen_sifter_recipes.py.

Usage (from the repo root): python3 tools/sifting/gen_screening.py
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from PIL import Image, ImageEnhance

BRONZE_CASING = g.ref("block/compressed_kinetic_sifter/casing")
BRONZE_FRAME = g.ref("block/compressed_kinetic_sifter/frame")
MESH = g.ref("block/kinetic_sifter/mesh")
PLANKS, LOG = "minecraft:block/spruce_planks", "minecraft:block/stripped_spruce_log"


def walls(low, high, texture, t=1):
    return [g.box([0, low, 0], [16, high, t], texture), g.box([0, low, 16 - t], [16, high, 16], texture),
            g.box([0, low, t], [t, high, 16 - t], texture), g.box([16 - t, low, t], [16, high, 16 - t], texture)]


def models():
    deck = [g.box([0, 0, 0], [16, 3, 16], "#casing")]
    deck += [g.box([x, 3, z], [x + 2, 14, z + 2], "#frame") for x in (0, 14) for z in (0, 14)]
    deck += walls(14, 16, "#frame", 2)
    # the two lower decks; the top one is the spinning tray of the fitted mesh
    for y in (4, 6):
        deck.append(g.box([2, y, 2], [14, y + 0.5, 14], "#mesh"))
    g.write_model("block/deck_sifter/block", {"parent": "minecraft:block/block", "textures": {
        "casing": BRONZE_CASING, "frame": BRONZE_FRAME, "mesh": MESH, "particle": BRONZE_CASING}, "elements": deck})

    changer = [g.box([0, 0, 14], [16, 16, 16], "#planks"), g.box([0, 0, 11], [1, 16, 14], "#wood"),
               g.box([15, 0, 11], [16, 16, 14], "#wood"), g.box([1, 1, 12], [15, 2, 14], "#wood"),
               g.box([1, 8, 12], [15, 9, 14], "#wood"), g.box([4, 12, 9], [12, 15, 14], "#brass"),
               g.box([7, 9, 9], [9, 12, 11], "#brass")]
    g.write_model("block/mesh_changer/block", {"parent": "minecraft:block/block", "textures": {
        "planks": PLANKS, "wood": LOG, "brass": "create:block/brass_block", "particle": PLANKS}, "elements": changer})

    g.cube_blockstate("deck_sifter")
    g.facing_blockstate("mesh_changer")
    g.block_item("deck_sifter")
    g.block_item("mesh_changer")


def compressed():
    """The Compressed Deck Sifter: the Deck Sifter in darker casings."""
    casing = Image.open(
        g.ASSETS / "textures/block/compressed_kinetic_sifter/casing.png").convert("RGBA")
    frame = Image.open(g.ASSETS / "textures/block/compressed_kinetic_sifter/frame.png").convert("RGBA")
    for name, img in (("casing", casing), ("frame", frame)):
        g.save_texture("block/compressed_deck_sifter/%s" % name, ImageEnhance.Brightness(img).enhance(0.72))
    own = {p: g.ref("block/compressed_deck_sifter/%s" % p) for p in ("casing", "frame")}
    g.write_model("block/compressed_deck_sifter/block", {"parent": g.ref("block/deck_sifter/block"),
                                                        "textures": {**own, "particle": own["casing"]}})
    g.cube_blockstate("compressed_deck_sifter")
    g.block_item("compressed_deck_sifter")
    g.loot("compressed_deck_sifter")
    g.tag("minecraft:block/mineable/pickaxe", ["compressed_deck_sifter"])
    g.shaped("crafting/compressed_deck_sifter", ["GMG", "SXS", "RSR"],
             {"S": "bronze_sheet_block", "X": "deck_sifter", "M": "thermal_mechanism", "G": "bronze_gear",
              "R": "bronze_rivets"}, "compressed_deck_sifter")
    block = "block.%s.compressed_deck_sifter" % g.MOD
    entries = {block: "Compressed Deck Sifter"}
    entries.update(g.tooltip(block, "A _2x faster_ Deck Sifter.", ("When powered", "Up to 16 runs per cycle, 8x the stress.")))
    g.lang(entries)


def data():
    for block in ("deck_sifter", "mesh_changer"):
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", ["deck_sifter"])
    g.tag("minecraft:block/mineable/axe", ["mesh_changer"])
    bronze = "#%s:gated/plates/bronze" % g.MOD
    g.shaped("crafting/deck_sifter", ["PSP", "PTP", "P P"],
             {"P": bronze, "S": "kinetic_sifter", "T": "thermal_mechanism"}, "deck_sifter")
    g.shaped("crafting/mesh_changer", [" H ", "PRP", " T "],
             {"H": "create:brass_hand", "P": bronze, "R": "mesh_rack", "T": "thermal_mechanism"}, "mesh_changer")


def lang():
    block = "block.%s." % g.MOD
    entries = {block + "deck_sifter": "Deck Sifter", block + "mesh_changer": "Mesh Changer",
               g.MOD + ".sifter.yield": "Last minute: %s sifted, %s nuggets",
               g.MOD + ".display_source.workshop_machine.yield": "%s sifted, %s nuggets per minute"}
    entries.update(g.tooltip(block + "deck_sifter", "A Sifter with three mesh decks.",
                             ("When powered", "Matching meshes add speed; different meshes sort by deck order.")))
    entries.update(g.tooltip(block + "mesh_changer", "A Mesh Rack that changes meshes by itself.",
                             ("Touching a Sifter", "Swaps out worn meshes and fits one that sifts the material.")))
    entries.update(g.info("deck_sifter", "The Deck Sifter (8 SU/RPM, shaft below) holds three meshes. A material goes"
                   " through the topmost deck whose mesh can sift it, so deck order sorts your materials. Every further deck"
                   " with the same mesh adds that much speed again, and they share the wear. Each item is sifted once."))
    entries.update(g.info("mesh_changer", "Holds six spare meshes. Touching a Kinetic Sifter or Deck Sifter, it swaps a mesh"
                   " with a tenth of its life left for a fresher one of its kind, and when no fitted mesh can sift the"
                   " waiting material it fits one that can."))
    entries.update(g.advancement("workshop/deck_sifter", "deck_sifter", "workshop/sifter", "Three Storeys",
                                 "Make a Deck Sifter"))
    entries.update(g.advancement("workshop/mesh_changer", "mesh_changer", "workshop/mesh_loom", "Quick Change",
                                 "Make a Mesh Changer"))
    entries.update(g.advancement("workshop/vibration_motor", "vibration_motor", "workshop/rotary_screen", "Good Vibrations",
                                 "Make a Vibration Motor"))
    g.lang(entries)


models()
data()
lang()
compressed()
