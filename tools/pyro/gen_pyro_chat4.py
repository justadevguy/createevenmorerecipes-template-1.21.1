#!/usr/bin/env python3
"""Pyro update, chat 4 (Demolition): the Plunger Detonator, the Remote Detonator, the Trench Charge, the Terrace Charge, the Blast Blanket
and the Dynamite Roller with its Dynamite Sticks. Writes textures (Pillow, seeded), models, blockstates, loot tables, every recipe,
tags, lang, JEI info text and the advancements added to the `pyro/` tree. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat4.py   (after gen_pyro_chat1.py: the advancement root and the helpers)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/demolition/` (`Blasting`, `TrenchChargeBlock`,
`TerraceChargeBlock`, `DynamiteBlock`, `PlungerDetonatorBlock`, `RemoteDetonatorItem`, `PyroDemolition`): change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, item, mod, processing,  # noqa: E402
                         recipe, result, write_lang)
from gen_pyro_chat1 import canvas, put, rect, save, shade, shaped, shapeless  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
import gen_tanning as tan  # noqa: E402
from workshop_common import box  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
HARDNESS_CAP = 5.0                       # Blasting.MAX_HARDNESS
BLANKET_RADIUS = 3                       # Blasting.BLANKET_RADIUS (a 7x7x7 cube around the blanket)
MAX_SCAN = 40                            # Blasting.MAX_SCAN
TRENCH_LENGTH, TRENCH_WIDTH, TRENCH_DEPTH = 12, 3, 2   # TrenchChargeBlock
TERRACE_SIDE, TERRACE_HEIGHT = 9, 4                    # TerraceChargeBlock (radius 4)
DYNAMITE_RADIUS = 2                      # DynamiteBlock
FUSE_SECONDS = 3                         # BlastingKegBlock: 60 ticks
PULSE = 20                               # PlungerDetonatorBlock.PULSE, ticks
MAX_LINKS, RANGE, COOLDOWN = 16, 64, 40  # RemoteDetonatorItem
ROLLER_STRESS = 4                        # PyroDemolition.ROLLER_STRESS, SU per RPM
STICKS_PER_BATCH, NITRO_MB, ROLL_TICKS = 4, 250, 120   # the dynamite_rolling recipe

BLOCKS = ["plunger_detonator", "trench_charge", "terrace_charge", "blast_blanket", "dynamite_stick", "dynamite_roller"]
ITEMS = ["remote_detonator"]
TEX_BLOCK = "block/pyro/"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def fill(base, seed, spread=0.07):
    rnd = random.Random(seed)
    img = canvas()
    for y in range(16):
        for x in range(16):
            put(img, [(x, y)], shade(base, 1 + rnd.uniform(-spread, spread)))
    return img


def trench_textures():
    side = fill((156, 104, 52), 1401)
    for y in (0, 15):
        rect(side, 0, y, 15, y, (84, 54, 28))
    for y in (4, 11):                                       # iron straps
        rect(side, 0, y, 15, y, (104, 106, 114))
    save(TEX_BLOCK + "trench_charge_side", side)
    front = fill((92, 60, 34), 1403, 0.05)
    rect(front, 4, 4, 11, 11, (22, 18, 18))
    put(front, [(8, 3), (8, 2), (9, 1), (10, 1)], (222, 210, 170))
    put(front, [(11, 0)], (255, 190, 60))
    save(TEX_BLOCK + "trench_charge_front", front)
    top = fill((156, 104, 52), 1405, 0.05)                  # an arrow pointing north: the way the trench runs
    for y in range(3, 14):
        put(top, [(7, y), (8, y)], (36, 30, 26))
    for i in range(4):
        put(top, [(7 - i, 3 + i), (8 + i, 3 + i)], (36, 30, 26))
    save(TEX_BLOCK + "trench_charge_top", top)


def terrace_textures():
    side = fill((196, 156, 56), 1411)
    for y in (0, 15):
        rect(side, 0, y, 15, y, (110, 84, 28))
    for y in (5, 10):
        rect(side, 0, y, 15, y, (104, 106, 114))
    save(TEX_BLOCK + "terrace_charge_side", side)
    top = fill((196, 156, 56), 1413, 0.05)                  # terraces: stepped squares
    for inset, shade_f in ((1, 0.7), (4, 0.82), (7, 0.94)):
        lo, hi = inset, 15 - inset
        for k in range(lo, hi + 1):
            put(top, [(k, lo), (k, hi), (lo, k), (hi, k)], shade((196, 156, 56), shade_f))
    put(top, [(7, 7), (8, 7), (7, 8), (8, 8)], (24, 20, 20))
    save(TEX_BLOCK + "terrace_charge_top", top)
    save(TEX_BLOCK + "terrace_charge_bottom", fill((120, 94, 36), 1415, 0.05))


def dynamite_textures():
    side = fill((184, 44, 36), 1421, 0.05)
    rect(side, 0, 5, 15, 7, (226, 220, 200))                # the paper label
    rect(side, 0, 5, 15, 5, (200, 192, 170))
    save(TEX_BLOCK + "dynamite_side", side)
    end = fill((150, 36, 30), 1423, 0.05)
    rect(end, 5, 5, 10, 10, (110, 28, 24))
    save(TEX_BLOCK + "dynamite_end", end)
    save(TEX_BLOCK + "dynamite_fuse", fill((214, 200, 150), 1425, 0.06))
    save(TEX_BLOCK + "dynamite_fuse_lit", fill((255, 200, 70), 1427, 0.08))
    img = canvas()                                          # item: one red stick on the diagonal with a fuse
    for i in range(10):
        put(img, [(3 + i, 12 - i), (4 + i, 12 - i), (4 + i, 11 - i)], shade((184, 44, 36), 1.0 if i % 2 else 0.88))
    for i in range(3, 7):
        put(img, [(3 + i, 11 - i), (4 + i, 10 - i)], (226, 220, 200))
    put(img, [(13, 2), (14, 1), (14, 2)], (214, 200, 150))
    put(img, [(15, 0)], (255, 200, 70))
    put(img, [(2, 13), (3, 13)], (110, 28, 24))
    save("item/pyro/dynamite_stick", img)


def blanket_texture():
    img = fill((70, 72, 78), 1431, 0.06)
    for k in range(0, 16, 4):                               # woven grid and orange stitching
        rect(img, k, 0, k, 15, shade((70, 72, 78), 0.8))
        rect(img, 0, k, 15, k, shade((70, 72, 78), 0.8))
    for k in range(1, 15, 3):
        put(img, [(k, 1), (k, 14), (1, k), (14, k)], (226, 132, 40))
    save(TEX_BLOCK + "blast_blanket", img)


def remote_item():
    img = canvas()
    rect(img, 4, 6, 11, 14, (74, 76, 84))                   # the housing
    rect(img, 4, 6, 11, 6, (110, 112, 122))
    rect(img, 5, 8, 10, 11, (40, 42, 48))
    put(img, [(6, 9), (7, 9)], (200, 60, 50))               # the red button
    put(img, [(6, 10), (7, 10)], (160, 40, 36))
    put(img, [(9, 9), (9, 10)], (90, 200, 90))
    rect(img, 12, 2, 12, 7, (150, 150, 160))                # the antenna
    put(img, [(12, 1)], (255, 200, 70))
    save("item/pyro/remote_detonator", img)


def textures():
    trench_textures()
    terrace_textures()
    dynamite_textures()
    blanket_texture()
    remote_item()


# ---- Models ----------------------------------------------------------------------------------------------------------------

def item_models():
    asset("models/item/remote_detonator.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/remote_detonator")}})
    asset("models/item/dynamite_stick.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/dynamite_stick")}})
    for b in ("plunger_detonator", "trench_charge", "terrace_charge", "blast_blanket", "dynamite_roller"):
        dec.item_model(b, dec.mdl(b))


def charge_models():
    # Trench Charge: an orientable cube (front = the bore, top = the arrow), rotated to its facing
    dec.model("block/trench_charge", {"parent": "minecraft:block/orientable", "textures": {
        "top": mod(TEX_BLOCK + "trench_charge_top"), "front": mod(TEX_BLOCK + "trench_charge_front"),
        "side": mod(TEX_BLOCK + "trench_charge_side"), "particle": mod(TEX_BLOCK + "trench_charge_side")}})
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for lit in ("false", "true"):
            variants["facing=%s,lit=%s" % (facing, lit)] = dict({"model": dec.mdl("trench_charge")}, **({"y": rot} if rot else {}))
    dec.blockstate("trench_charge", {"variants": variants})
    dec.model("block/terrace_charge", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "side": mod(TEX_BLOCK + "terrace_charge_side"), "top": mod(TEX_BLOCK + "terrace_charge_top"),
        "bottom": mod(TEX_BLOCK + "terrace_charge_bottom"), "particle": mod(TEX_BLOCK + "terrace_charge_side")}})
    dec.blockstate("terrace_charge", {"variants": {"lit=false": {"model": dec.mdl("terrace_charge")},
                                                   "lit=true": {"model": dec.mdl("terrace_charge")}}})


def dynamite_models():
    for lit in (False, True):
        tex = {"side": mod(TEX_BLOCK + "dynamite_side"), "end": mod(TEX_BLOCK + "dynamite_end"),
               "fuse": mod(TEX_BLOCK + ("dynamite_fuse_lit" if lit else "dynamite_fuse")), "particle": mod(TEX_BLOCK + "dynamite_side")}
        faces = {f: "#side" for f in ("north", "east", "south", "west")}
        faces.update(up="#end", down="#end")
        el = [box([5, 0, 5], [8, 9, 8], faces, name="stick0"), box([8, 0, 5], [11, 9, 8], faces, name="stick1"),
              box([6.5, 0, 8], [9.5, 9, 11], faces, name="stick2"),
              box([7.5, 9, 6.5], [8.5, 11, 7.5], "#fuse", name="fuse")]
        dec.model("block/dynamite_stick" + ("_lit" if lit else ""), {"parent": "minecraft:block/block", "textures": tex, "elements": el})
    dec.blockstate("dynamite_stick", {"variants": {"lit=false": {"model": dec.mdl("dynamite_stick")},
                                                   "lit=true": {"model": dec.mdl("dynamite_stick_lit")}}})


def blanket_models():
    dec.model("block/blast_blanket", {"parent": "minecraft:block/block", "textures": {"all": mod(TEX_BLOCK + "blast_blanket"),
                                                                                      "particle": mod(TEX_BLOCK + "blast_blanket")},
                                      "elements": [box([0, 0, 0], [16, 2, 16], "#all", name="mat")]})
    dec.blockstate("blast_blanket", {"variants": {"": {"model": dec.mdl("blast_blanket")}}})


def plunger_models():
    for pressed in (False, True):
        tex = {"wood": "minecraft:block/dark_oak_planks", "iron": "minecraft:block/iron_block", "red": "minecraft:block/red_concrete",
               "box": "minecraft:block/blast_furnace_top", "particle": "minecraft:block/dark_oak_planks"}
        top = 5 if pressed else 11
        el = [box([1, 0, 1], [15, 3, 15], "#wood", name="base"), box([3, 3, 3], [13, 5, 13], "#box", name="box"),
              box([7, 5, 7], [9, top, 9], "#iron", name="shaft"), box([4, top, 6], [12, top + 2, 10], "#red", name="handle")]
        dec.model("block/plunger_detonator" + ("_down" if pressed else ""), {"parent": "minecraft:block/block", "textures": tex, "elements": el})
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for powered in ("false", "true"):
            variants["facing=%s,powered=%s" % (facing, powered)] = dict(
                {"model": dec.mdl("plunger_detonator" if powered == "false" else "plunger_detonator_down")}, **({"y": rot} if rot else {}))
    dec.blockstate("plunger_detonator", {"variants": variants})


def dynamite_roller_machine():
    t = {"casing": "create:block/brass_casing", "wood": "minecraft:block/spruce_planks", "iron": "minecraft:block/iron_block",
         "axis": "create:block/axis", "axis_top": "create:block/axis_top", "red": "minecraft:block/red_concrete",
         "paper": "minecraft:block/white_wool", "particle": "create:block/brass_casing"}
    frame = [
        box([0, 0, 0], [16, 4, 16], "#casing", name="plinth"),
        box([0, 4, 0], [16, 12, 2], "#casing", name="back"),
        box([0, 4, 2], [2, 8, 16], "#casing", name="cheek0"), box([14, 4, 2], [16, 8, 16], "#casing", name="cheek1"),
        box([5, 12, 0], [11, 15, 3], "#iron", name="hopper"),
        box([0, 4, 14], [16, 6, 16], "#wood", name="lip"),
    ]
    drum = [
        tan.shaft([6, 4, 6], [10, 6, 10]),
        box([2, 6, 2], [14, 8, 14], "#iron", name="disc"),
        box([3, 8, 3], [5, 14, 13], "#paper", name="roll0"), box([7, 8, 3], [9, 14, 13], "#red", name="roll1"),
        box([11, 8, 3], [13, 14, 13], "#paper", name="roll2"),
    ]
    tan.machine("dynamite_roller", t, frame, ("casing", "iron", "wood"), "drum", drum, ("axis", "axis_top", "iron", "paper", "red"))
    tan.loot_table("dynamite_roller")


def loot():
    for b in ("plunger_detonator", "trench_charge", "terrace_charge", "blast_blanket", "dynamite_stick"):
        dec.loot(b)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    plate = "#c:plates/iron"
    # Detonators and charges (Fire Mechanism for the detonators and the roller; the charges build on the ungated Quarry Charge)
    shaped("plunger_detonator", [" L ", "PMP", "WRW"], {"L": "minecraft:lever", "P": plate, "M": "fire_mechanism", "W": "#minecraft:planks",
                                                       "R": "minecraft:redstone"}, "plunger_detonator")
    shaped("remote_detonator", [" T ", "PMP", " C "], {"T": "minecraft:redstone_torch", "P": plate, "M": "fire_mechanism",
                                                      "C": "minecraft:repeater"}, "remote_detonator")
    shaped("trench_charge", ["PBP", "BQB", "PBP"], {"P": plate, "B": "black_powder", "Q": "quarry_charge"}, "trench_charge")
    shaped("terrace_charge", ["BPB", "PQP", "BPB"], {"P": plate, "B": "black_powder", "Q": "quarry_charge"}, "terrace_charge")
    shaped("blast_blanket", ["HHH", "PPP", "HHH"], {"H": "hardened_leather", "P": plate}, "blast_blanket", 2)
    shaped("dynamite_roller", ["XMX", "SCS", "P P"], {"X": "minecraft:iron_bars", "M": "fire_mechanism", "S": "create:shaft",
                                                     "C": "create:brass_casing", "P": plate}, "dynamite_roller")
    # The Dynamite Roller: Paper, Sawdust (the absorbent) and Nitroglycerin
    processing(mod("dynamite_rolling"), "dynamite_rolling/pyro/dynamite_stick",
               [item("minecraft:paper"), item("minecraft:paper"), item("sawdust"), item("sawdust"), fluid("nitroglycerin", NITRO_MB)],
               [result("dynamite_stick", STICKS_PER_BATCH)], ROLL_TICKS)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod("plunger_detonator"), mod("dynamite_roller")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(b) for b in ("trench_charge", "terrace_charge", "dynamite_stick")])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in BLOCKS + ITEMS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("plunger_detonator", "fire_mechanism", "place", "plunger_detonator", "task", "Push the Plunger", "Place a Plunger Detonator"),
    ("remote_detonator", "plunger_detonator", "own", "remote_detonator", "task", "Fire in the Hole, Remotely", "Make a Remote Detonator"),
    ("trench_charge", "plunger_detonator", "place", "trench_charge", "task", "Dig Deep", "Place a Trench Charge"),
    ("terrace_charge", "trench_charge", "place", "terrace_charge", "task", "Level Ground", "Place a Terrace Charge"),
    ("blast_blanket", "terrace_charge", "own", "blast_blanket", "task", "Cover Your Work", "Make a Blast Blanket"),
    ("dynamite_roller", "fire_mechanism", "place", "dynamite_roller", "task", "Nobel Pursuits", "Place a Dynamite Roller"),
    ("dynamite_stick", "dynamite_roller", "own", "dynamite_stick", "goal", "Stick of Dynamite", "Roll a Dynamite Stick"),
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
    for k, v in {"plunger_detonator": "Plunger Detonator", "trench_charge": "Trench Charge", "terrace_charge": "Terrace Charge",
                 "blast_blanket": "Blast Blanket", "dynamite_stick": "Dynamite Stick", "dynamite_roller": "Dynamite Roller"}.items():
        L[B + k] = v
    L[I + "remote_detonator"] = "Remote Detonator"

    limits = "Breaks plain blocks up to the hardness of deepslate ore (not obsidian, chests or machines) and drops what they drop."
    tip(B + "plunger_detonator", "A plunger box for blasting.", ["When right-clicked"],
        ["Gives redstone strength 15 on every side for %d ticks: a Blasting Keg, Quarry / Trench / Terrace Charge or Dynamite Stick next to it, "
         "or on a wire from it, goes off." % PULSE])
    tip(I + "remote_detonator", "Fires linked charges from a distance.", ["Sneak + right-click a charge", "Right-click in the air",
                                                                         "Sneak + right-click in the air"],
        ["Links it (again to unlink): up to %d, all in one dimension. Any Blasting Keg, charge, Dynamite Stick, Mortar or fire works." % MAX_LINKS,
         "Lights every linked block within %d blocks of you (loaded chunks only)." % RANGE, "Clears all links."])
    tip(B + "trench_charge", "A Blasting Keg that digs a trench.", ["When lit"],
        ["After a %d second fuse it digs a trench %d wide, %d deep and %d long in the way you faced when you set it. %s" %
         (FUSE_SECONDS, TRENCH_WIDTH, TRENCH_DEPTH, TRENCH_LENGTH, limits)])
    tip(B + "terrace_charge", "A Blasting Keg that clears a terrace.", ["When lit"],
        ["After a %d second fuse it clears a flat %dx%d area, %d blocks up from its own layer; the floor stays. %s" %
         (FUSE_SECONDS, TERRACE_SIDE, TERRACE_SIDE, TERRACE_HEIGHT, limits)])
    tip(B + "blast_blanket", "Protects what lies beneath from explosions.", ["Within %d blocks" % BLANKET_RADIUS],
        ["Every explosion, ours or not, spares the blocks within %d blocks of the blanket (a 7x7x7 cube). Blasts wider than %d blocks ignore it." %
         (BLANKET_RADIUS, MAX_SCAN)])
    tip(B + "dynamite_stick", "A small charge: set it down and light it.", ["When lit"],
        ["After a %d second fuse it breaks every plain block in a sphere of radius %d (the blocks the Trench Charge may break) and hurts what stands near." %
         (FUSE_SECONDS, DYNAMITE_RADIUS)])
    tip(B + "dynamite_roller", "Rolls Dynamite Sticks from Paper, Sawdust and Nitroglycerin.", ["When powered from below", "When its output is full"],
        ["Rolls what funnels, chutes, belts or arms put in; pipes bring the Nitroglycerin.", "It _stalls_ until there is room."])

    L["createevenmorerecipes.recipe.dynamite_rolling"] = "Dynamite Rolling"
    L["createevenmorerecipes.pyro.remote_linked"] = "Linked (%s / %s)"
    L["createevenmorerecipes.pyro.remote_unlinked"] = "Unlinked (%s / %s)"
    L["createevenmorerecipes.pyro.remote_full"] = "The detonator holds %s links"
    L["createevenmorerecipes.pyro.remote_cleared"] = "Links cleared"
    L["createevenmorerecipes.pyro.remote_none"] = "Nothing linked in this dimension"
    L["createevenmorerecipes.pyro.remote_fired"] = "Lit %s of %s linked charges"
    L["createevenmorerecipes.pyro.remote_links"] = "Linked: %s / %s"

    K = "createevenmorerecipes.info.pyro."
    L[K + "plunger_detonator"] = ("Right-click pushes the plunger down: for %d ticks the block gives redstone strength 15 on every side. A Blasting Keg, "
                                  "Quarry Charge, Trench Charge, Terrace Charge or Dynamite Stick beside it goes off at once, and redstone wire carries the "
                                  "signal to charges further away." % PULSE)
    L[K + "remote_detonator"] = ("Sneak + right-click a Blasting Keg, a charge, a Dynamite Stick, a Mortar or another block an ignition tool lights to link it "
                                 "(again to unlink), up to %d in one dimension. Right-click in the air to light every linked block within %d blocks of you "
                                 "(chunks that are not loaded are skipped); sneak + right-click in the air clears the links. %d tick cooldown. "
                                 "The tooltip shows how many are linked." % (MAX_LINKS, RANGE, COOLDOWN))
    L[K + "trench_charge"] = ("A Quarry Charge in an iron case. Set it on the ground facing along the line you want and light it (flint and steel, Fuse "
                              "Cord, redstone, a detonator): after %d seconds it digs a trench %d wide, %d deep and %d long in front of it (the two layers "
                              "under its own). Plain blocks only, up to the hardness of deepslate ore; they drop as usual. A Blast Blanket nearby spares "
                              "blocks. The config option explosiveBlockDamage turns the block damage off." %
                              (FUSE_SECONDS, TRENCH_WIDTH, TRENCH_DEPTH, TRENCH_LENGTH))
    L[K + "terrace_charge"] = ("A Quarry Charge in an iron case. Set it on a slope and light it: after %d seconds it clears every plain block of a %dx%d "
                               "area, from its own layer up %d blocks, leaving a flat terrace. Same limits as the Trench Charge: plain blocks up to the "
                               "hardness of deepslate ore, normal drops, spared by a Blast Blanket." % (FUSE_SECONDS, TERRACE_SIDE, TERRACE_SIDE, TERRACE_HEIGHT))
    L[K + "blast_blanket"] = ("A thin leather-and-iron mat. Every explosion (vanilla, from this mod or another) spares the blocks within %d blocks of a "
                              "blanket, a 7x7x7 cube around it, and our charges do the same. The blanket itself survives. Blasts more than %d blocks across "
                              "ignore blankets." % (BLANKET_RADIUS, MAX_SCAN))
    L[K + "dynamite_roller"] = ("Rolls %d Dynamite Sticks from 2 Paper, 2 Sawdust and %d mB Nitroglycerin in %d ticks. Needs rotation; pipes bring the "
                                "Nitroglycerin." % (STICKS_PER_BATCH, NITRO_MB, ROLL_TICKS))
    L[K + "dynamite_stick"] = ("Set it down and light it: after %d seconds it breaks every plain block (up to the hardness of deepslate ore, normal drops) "
                               "in a sphere of radius %d and hurts entities near it. A Blast Blanket spares blocks. Stacks to 16." %
                               (FUSE_SECONDS, DYNAMITE_RADIUS))
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    item_models()
    charge_models()
    dynamite_models()
    blanket_models()
    plunger_models()
    dynamite_roller_machine()
    loot()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 4: assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
