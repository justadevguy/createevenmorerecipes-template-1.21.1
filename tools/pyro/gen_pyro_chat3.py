#!/usr/bin/env python3
"""Pyro update, chat 3 (Fireworks): the Star Roller and Rocket Roller (Fire Mechanism machines), the Colourant Salt (dyeable: any dye
colour), the Aerial Shells I-III, the Mortar Tube and Mortar Rack and the Firing Board. Writes textures (Pillow, seeded), models,
blockstates, loot tables, every recipe, tags, lang, JEI info text and the advancements added to the `pyro/` tree. Never hand-edit what it
writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat3.py   (after gen_pyro_chat1.py: the advancement root and the helpers)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/fireworks/PyroFireworks.java`, `ShellItem.java`,
`MortarBlockEntity.java`, `FiringBoardBlockEntity.java`, `StarRollerBlockEntity.java` and `RocketRollerBlockEntity.java`: change both.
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
ROLLER_STRESS = 4                             # PyroFireworks.ROLLER_STRESS, SU per RPM
SHELL_STARS = (1, 3, 5)                       # PyroFireworks.SHELL_STARS: stars per shell tier I, II, III
ROCKET_STARS = 3                              # RocketRollerBlockEntity.ROCKET_STARS
FUSE, GAP, SIGNAL_DELAY = 20, 6, 2            # MortarBlockEntity: ticks
BOARD_MAX_STEPS = 14                          # FiringBoardBlockEntity.MAX_STEPS
BOARD_TEMPOS = (4, 6, 10, 15, 20, 40)         # FiringBoardBlockEntity.TEMPOS, ticks per step (default 10, 4 steps)
PLAIN_SALT = 0xE8E4D8                         # StarRollerBlockEntity.PLAIN_SALT
SALT_PER_BATCH = 4                            # Colourant Salt per 4 Salt + 1 Bone Meal, and per dye batch in the Basin

# Star shapes: id -> (shape item or None, rolling ticks)
SHAPES = {"small_ball": (None, 60), "large_ball": ("minecraft:fire_charge", 80), "star": ("minecraft:gold_nugget", 80),
          "creeper": ("minecraft:creeper_head", 100), "burst": ("minecraft:feather", 80)}
# Rocket Roller recipes: id -> (inputs, result id, count, flight, ticks)
ROCKETS = {
    "rocket_1": (["minecraft:paper", "black_powder"], "minecraft:firework_rocket", 2, 1, 60),
    "rocket_2": (["minecraft:paper", "black_powder", "fuel_pellet"], "minecraft:firework_rocket", 2, 2, 80),
    "rocket_3": (["minecraft:paper", "black_powder", "coal_brick"], "minecraft:firework_rocket", 2, 3, 100),
    "shell_1": (["minecraft:paper", "minecraft:clay_ball", "black_powder"], "aerial_shell_1", 1, 1, 80),
    "shell_2": (["minecraft:paper", "minecraft:brick", "black_powder", "fuel_pellet"], "aerial_shell_2", 1, 2, 120),
    "shell_3": (["minecraft:paper", "minecraft:brick", "black_powder", "coal_brick"], "aerial_shell_3", 1, 3, 160),
}
DYES = {"white": 0xF9FFFE, "orange": 0xF9801D, "magenta": 0xC74EBD, "light_blue": 0x3AB3DA, "yellow": 0xFED83D, "lime": 0x80C71F,
        "pink": 0xF38BAA, "gray": 0x474F52, "light_gray": 0x9D9D97, "cyan": 0x169C9C, "purple": 0x8932B8, "blue": 0x3C44AA,
        "brown": 0x835432, "green": 0x5E7C16, "red": 0xB02E26, "black": 0x1D1D21}

MACHINES = ["star_roller", "rocket_roller"]
BLOCKS = MACHINES + ["mortar_tube", "mortar_rack", "firing_board"]
ITEMS = ["colourant_salt", "aerial_shell_1", "aerial_shell_2", "aerial_shell_3"]
TEX_BLOCK = "block/pyro/"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def salt_item():
    """Grey-white crystals: the item is tinted by the dye colour, so the art stays neutral and bright."""
    img = canvas()
    rnd = random.Random(1301)
    for y in range(6, 14):
        for x in range(2, 14):
            if abs(x - 7.5) / 6 + abs(y - 10.5) / 4 < 1.05 and rnd.random() > 0.1:
                put(img, [(x, y)], shade((226, 226, 226), 1 + rnd.uniform(-0.16, 0.14)))
    for _ in range(9):
        put(img, [(rnd.randint(3, 12), rnd.randint(5, 9))], (255, 255, 255))
    for _ in range(5):
        put(img, [(rnd.randint(3, 12), rnd.randint(9, 13))], (170, 170, 170))
    return img


def shell_item(tier):
    band = {1: (196, 52, 44), 2: (52, 96, 196), 3: (226, 176, 44)}[tier]
    img = canvas()
    paper = (198, 162, 112)
    rect(img, 5, 5, 10, 14, paper)
    rect(img, 5, 5, 5, 14, shade(paper, 0.82))
    rect(img, 10, 5, 10, 14, shade(paper, 1.12))
    rect(img, 5, 8, 10, 8 + tier, band)
    rect(img, 5, 14, 10, 14, (70, 56, 40))
    rect(img, 6, 3, 9, 4, (46, 40, 36))
    put(img, [(7, 2), (8, 1)], (120, 84, 44))
    put(img, [(8, 0)], (255, 214, 80))
    return img


def mortar_textures():
    rnd = random.Random(1302)
    iron = canvas()
    for y in range(16):
        for x in range(16):
            put(iron, [(x, y)], shade((78, 80, 88), 1 + rnd.uniform(-0.07, 0.07)))
    for x in range(16):
        put(iron, [(x, 0), (x, 15)], (104, 106, 116))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13), (8, 8)):
        put(iron, [(x, y)], (150, 150, 160))
    save(TEX_BLOCK + "mortar_iron", iron)
    bore = canvas()
    for y in range(16):
        for x in range(16):
            put(bore, [(x, y)], (28, 26, 30))
    rect(bore, 3, 3, 12, 12, (14, 12, 14))
    save(TEX_BLOCK + "mortar_bore", bore)


def textures():
    save("item/pyro/colourant_salt", salt_item())
    for t in (1, 2, 3):
        save("item/pyro/aerial_shell_%d" % t, shell_item(t))
    mortar_textures()


# ---- Models ----------------------------------------------------------------------------------------------------------------

def item_models():
    asset("models/item/colourant_salt.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/colourant_salt")}})
    for t in (1, 2, 3):
        asset("models/item/aerial_shell_%d.json" % t, {"parent": "minecraft:item/generated",
                                                      "textures": {"layer0": mod("item/pyro/aerial_shell_%d" % t)}})
    dec.item_model("mortar_tube", dec.mdl("mortar_tube"))
    dec.item_model("mortar_rack", dec.mdl("mortar_rack"))
    dec.item_model("firing_board", dec.mdl("firing_board"))


def roller_machines():
    t = {"casing": "create:block/brass_casing", "wood": "minecraft:block/spruce_planks", "iron": "minecraft:block/iron_block",
         "axis": "create:block/axis", "axis_top": "create:block/axis_top", "pan": "minecraft:block/copper_block",
         "star": "minecraft:block/red_concrete", "paper": "minecraft:block/white_wool", "particle": "create:block/brass_casing"}
    star_frame = [
        box([0, 0, 0], [16, 4, 16], "#casing", name="plinth"),
        box([0, 4, 0], [16, 12, 2], "#casing", name="back"),
        box([0, 4, 2], [2, 12, 16], "#casing", name="cheek0"), box([14, 4, 2], [16, 12, 16], "#casing", name="cheek1"),
        box([4, 12, 0], [12, 14, 4], "#iron", name="chute"),
    ]
    star_drum = [
        tan.shaft([6, 4, 6], [10, 6, 10]),
        box([2, 6, 2], [14, 7, 14], "#pan", name="pan"),
        box([2, 7, 2], [14, 9, 3], "#pan", name="rim_n"), box([2, 7, 13], [14, 9, 14], "#pan", name="rim_s"),
        box([2, 7, 3], [3, 9, 13], "#pan", name="rim_w"), box([13, 7, 3], [14, 9, 13], "#pan", name="rim_e"),
        box([4, 7, 4], [6, 9, 6], "#star", name="star0"), box([9, 7, 6], [11, 9, 8], "#star", name="star1"),
        box([5, 7, 9], [7, 9, 11], "#star", name="star2"),
    ]
    tan.machine("star_roller", t, star_frame, ("casing", "iron"), "drum", star_drum, ("axis", "axis_top", "pan", "star"))
    rocket_frame = [
        box([0, 0, 0], [16, 4, 16], "#casing", name="plinth"),
        box([0, 4, 0], [2, 14, 2], "#wood", name="post0"), box([14, 4, 0], [16, 14, 2], "#wood", name="post1"),
        box([0, 4, 14], [2, 14, 16], "#wood", name="post2"), box([14, 4, 14], [16, 14, 16], "#wood", name="post3"),
        box([0, 14, 0], [16, 16, 2], "#wood", name="beam_n"), box([0, 14, 14], [16, 16, 16], "#wood", name="beam_s"),
    ]
    rocket_drum = [
        tan.shaft([6, 4, 6], [10, 6, 10]),
        box([2, 6, 2], [14, 8, 14], "#iron", name="disc"),
        box([4, 8, 4], [6, 13, 6], "#paper", name="mandrel0"), box([10, 8, 4], [12, 13, 6], "#paper", name="mandrel1"),
        box([4, 8, 10], [6, 13, 12], "#paper", name="mandrel2"), box([10, 8, 10], [12, 13, 12], "#paper", name="mandrel3"),
    ]
    tan.machine("rocket_roller", t, rocket_frame, ("casing", "wood"), "drum", rocket_drum, ("axis", "axis_top", "iron", "paper"))
    for m in MACHINES:
        tan.loot_table(m)


def mortar_models():
    tex = {"iron": mod(TEX_BLOCK + "mortar_iron"), "bore": mod(TEX_BLOCK + "mortar_bore"), "shell": "minecraft:block/orange_concrete",
           "particle": mod(TEX_BLOCK + "mortar_iron")}
    plain = {f: "#iron" for f in ("north", "east", "south", "west", "up", "down")}
    mouth = dict(plain, up="#bore")

    def write(name, elements):
        dec.model("block/" + name, {"parent": "minecraft:block/block", "textures": tex, "elements": elements})

    write("mortar_tube", [box([3, 0, 3], [13, 2, 13], plain, name="plate"), box([5, 2, 5], [11, 14, 11], mouth, name="body"),
                          box([4, 10, 4], [12, 12, 12], plain, name="collar")])
    write("mortar_tube_shell", [box([6, 14, 6], [10, 16, 10], "#shell", name="shell")])
    spots = [(4, 4), (12, 4), (4, 12), (12, 12)]
    rack = [box([0, 0, 0], [16, 3, 16], plain, name="plate")]
    for i, (cx, cz) in enumerate(spots):
        rack.append(box([cx - 3, 3, cz - 3], [cx + 3, 13, cz + 3], mouth, name="tube%d" % i))
    write("mortar_rack", rack)
    for i, (cx, cz) in enumerate(spots):
        write("mortar_rack_shell_%d" % i, [box([cx - 2, 13, cz - 2], [cx + 2, 15, cz + 2], "#shell", name="shell")])
    dec.blockstate("mortar_tube", {"multipart": [{"apply": {"model": dec.mdl("mortar_tube")}},
                                                 {"when": {"s0": "true"}, "apply": {"model": dec.mdl("mortar_tube_shell")}}]})
    dec.blockstate("mortar_rack", {"multipart": [{"apply": {"model": dec.mdl("mortar_rack")}}] + [
        {"when": {"s%d" % i: "true"}, "apply": {"model": dec.mdl("mortar_rack_shell_%d" % i)}} for i in range(4)]})


def board_models():
    for lit in (False, True):
        tex = {"wood": "minecraft:block/dark_oak_planks", "panel": "minecraft:block/blast_furnace_top",
               "lamp": "minecraft:block/redstone_lamp_on" if lit else "minecraft:block/redstone_lamp", "button": "minecraft:block/stone",
               "particle": "minecraft:block/dark_oak_planks"}
        el = [box([0, 0, 0], [16, 2, 16], "#wood", name="base"), box([1, 2, 1], [15, 4, 15], "#panel", name="panel")]
        for i in range(6):
            el.append(box([2 + i * 2.2, 4, 3], [3.8 + i * 2.2, 5, 4.6], "#lamp", name="lamp%d" % i))
        el.append(box([6, 4, 9], [10, 5, 13], "#button", name="button"))
        dec.model("block/firing_board" + ("_lit" if lit else ""), {"parent": "minecraft:block/block", "textures": tex, "elements": el})
    variants = {"power=0": {"model": dec.mdl("firing_board")}}
    variants.update({"power=%d" % p: {"model": dec.mdl("firing_board_lit")} for p in range(1, 16)})
    dec.blockstate("firing_board", {"variants": variants})


def loot():
    for b in ("mortar_tube", "mortar_rack", "firing_board"):
        dec.loot(b)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def stars_recipe(shape, extra, ticks):
    ingredients = [item("black_powder"), item("colourant_salt")] + ([item(extra)] if extra else [])
    out = {"id": "minecraft:firework_star", "components": {"minecraft:firework_explosion": {"shape": shape, "colors": [PLAIN_SALT]}}}
    processing(mod("star_rolling"), "star_rolling/pyro/%s" % shape, ingredients, [out], ticks)


def recipes():
    # Machines: the Workshop shape XMX / SCS / P P with the Fire Mechanism (Brass tier, Frontier-safe) as the gate
    key = {"M": "fire_mechanism", "S": "create:shaft", "C": "create:brass_casing", "P": "#c:plates/iron"}
    shaped("star_roller", ["XMX", "SCS", "P P"], dict(key, X="minecraft:cauldron"), "star_roller")
    shaped("rocket_roller", ["XMX", "SCS", "P P"], dict(key, X="minecraft:barrel"), "rocket_roller")
    shaped("mortar_tube", ["P P", "PMP", "PPP"], {"P": "#c:plates/iron", "M": "fire_mechanism"}, "mortar_tube", 2)
    shaped("mortar_rack", ["TPT", "PMP", "PPP"], {"T": "mortar_tube", "P": "#c:plates/iron", "M": "fire_mechanism"}, "mortar_rack")
    shaped("firing_board", [" C ", "RMR", "WWW"], {"C": "minecraft:clock", "R": "minecraft:repeater", "M": "fire_mechanism",
                                                   "W": "#minecraft:planks"}, "firing_board")
    # Colourant Salt: 4 Salt + Bone Meal; dye it with any dyes (vanilla blends them: any colour), or 16 exact dyes in a Basin
    shapeless("colourant_salt", ["salt"] * 4 + ["minecraft:bone_meal"], "colourant_salt", SALT_PER_BATCH)
    for dye, rgb in DYES.items():
        out = {"id": mod("colourant_salt"), "count": SALT_PER_BATCH,
               "components": {"minecraft:dyed_color": {"rgb": rgb, "show_in_tooltip": False}}}
        processing("create:mixing", "mixing/pyro/colourant_salt_%s" % dye,
                   [item("colourant_salt")] * SALT_PER_BATCH + [item("minecraft:%s_dye" % dye),
                                                                {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}],
                   [out], 100)
    # Star Roller
    for shape, (extra, ticks) in SHAPES.items():
        stars_recipe(shape, extra, ticks)
    # Rocket Roller: rockets and shells
    for rid, (inputs, out, count, flight, ticks) in ROCKETS.items():
        res = {"id": out if ":" in out else mod(out)}
        if count != 1:
            res["count"] = count
        if out == "minecraft:firework_rocket":
            res["components"] = {"minecraft:fireworks": {"flight_duration": flight}}
        processing(mod("rocket_rolling"), "rocket_rolling/pyro/%s" % rid, [item(i) for i in inputs], [res], ticks)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in MACHINES + ["mortar_tube", "mortar_rack"]])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("firing_board")])
    append_tag(DATA / "minecraft/tags/item/dyeable.json", [mod("colourant_salt")])
    append_tag(MODID_DATA / "tags/item/aerial_shells.json", [mod("aerial_shell_%d" % t) for t in (1, 2, 3)])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in BLOCKS + ITEMS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("star_roller", "fire_mechanism", "place", "star_roller", "task", "Rolling Stars", "Place a Star Roller"),
    ("colourant_salt", "star_roller", "own", "colourant_salt", "task", "Pyrotechnic Palette", "Make Colourant Salt and dye it any colour"),
    ("rocket_roller", "star_roller", "place", "rocket_roller", "task", "Rocket Science", "Place a Rocket Roller"),
    ("aerial_shell", "rocket_roller", "own", ["aerial_shell_1", "aerial_shell_2", "aerial_shell_3"], "task", "Shell Game",
     "Roll an Aerial Shell"),
    ("mortar", "aerial_shell", "place", ["mortar_tube", "mortar_rack"], "task", "Fire in the Hole", "Place a Mortar Tube or a Mortar Rack"),
    ("firing_board", "mortar", "place", "firing_board", "goal", "Grand Finale", "Place a Firing Board and run a programme into a Mortar Rack"),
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
    for k, v in {"star_roller": "Star Roller", "rocket_roller": "Rocket Roller", "mortar_tube": "Mortar Tube", "mortar_rack": "Mortar Rack",
                 "firing_board": "Firing Board"}.items():
        L[B + k] = v
    L[I + "colourant_salt"] = "Colourant Salt"
    for t, n in ((1, "I"), (2, "II"), (3, "III")):
        L[I + "aerial_shell_%d" % t] = "Aerial Shell " + n

    tip(B + "star_roller", "Rolls firework stars from Black Powder and Colourant Salt.", ["When powered from below", "When its output is full"],
        ["Rolls what funnels, chutes, belts or arms put in. The recipe names the shape item (none: small ball, Fire Charge: large ball, Gold Nugget: "
         "star, Creeper Head: creeper, Feather: burst). It has 9 input slots.", "It _stalls_ until there is room."])
    tip(B + "rocket_roller", "Rolls firework rockets and Aerial Shells and loads them with firework stars.",
        ["When powered from below", "With firework stars in the other slots"],
        ["Faster the faster it turns. It has 9 input slots.", "One star per slot goes into each product: a rocket holds %d, a shell %d, %d or %d. "
         "More stars than that and it does not start." % ((ROCKET_STARS,) + SHELL_STARS)])
    tip(I + "colourant_salt", "Salt that burns in a colour. Dye it like leather armour, in a crafting grid with any dyes, for any colour.")
    for t, n in ((1, "I"), (2, "II"), (3, "III")):
        flight = t
        tip(I + "aerial_shell_%d" % t, "A shell for a Mortar Tube or Rack: flight %d, up to %d stars. Its burst hurts nobody." % (flight, SHELL_STARS[t - 1]))
    tip(B + "mortar_tube", "Fires one Aerial Shell straight up.", ["When loaded", "When the way up is blocked"],
        ["Right-click with a shell to load it, an empty hand takes it back. Light it with a Flint Striker, Tinderbox or Oil Lighter (%d tick fuse) "
         "or give it a redstone signal." % FUSE, "The shell stays in the tube."])
    tip(B + "mortar_rack", "Four Mortar Tubes on one plate.", ["When loaded", "With a redstone signal"],
        ["Right-click with a shell to load the next slot. Lit with an ignition tool it fires every shell, %d ticks apart." % GAP,
         "Strength 1 to 4 fires that slot, strength 15 fires every loaded slot."])
    tip(B + "firing_board", "A timed sequencer for fireworks: it steps a redstone signal from 1 up to its step count.", ["Right-click", "Sneak + right-click",
        "Clock in hand"], ["Starts the programme (or stops it). A rising redstone signal starts it too.", "Changes the number of steps (1 to %d)." % BOARD_MAX_STEPS,
        "Changes the tempo: %s ticks per step." % ", ".join(str(t) for t in BOARD_TEMPOS)])

    L["createevenmorerecipes.goggles.pyro.mortar"] = "Mortar"
    L["createevenmorerecipes.goggles.pyro.mortar_loaded"] = "Loaded: %s / %s"
    L["createevenmorerecipes.goggles.pyro.firing_board"] = "Firing Board"
    L["createevenmorerecipes.goggles.pyro.board_steps"] = "Steps: %s"
    L["createevenmorerecipes.goggles.pyro.board_tempo"] = "Tempo: %s ticks per step"
    L["createevenmorerecipes.goggles.pyro.board_step"] = "Running: step %s of %s"
    L["createevenmorerecipes.pyro.board_steps"] = "Firing Board: %s steps"
    L["createevenmorerecipes.pyro.board_tempo"] = "Firing Board: %s ticks per step"
    L["createevenmorerecipes.recipe.star_rolling"] = "Star Rolling"
    L["createevenmorerecipes.recipe.rocket_rolling"] = "Rocket Rolling"

    K = "createevenmorerecipes.info.pyro."
    L[K + "star_roller"] = ("The Star Roller (9 input slots) needs Black Powder, one Colourant Salt and the shape item of the recipe: none for a small ball, a "
                            "Fire Charge for a large ball, a Gold Nugget for a star, a Creeper Head for a creeper, a Feather for a burst. Other items in "
                            "the slots change the star: every further Colourant Salt colour is one more colour (the star alternates), Glowstone Dust "
                            "adds twinkle, a Diamond a trail, Soot fades it to dark grey and Wood Ash to pale grey. One of each slot is used per star. "
                            "The recipes show a plain star.")
    L[K + "rocket_roller"] = ("The Rocket Roller (9 input slots) rolls Paper, Black Powder and a propellant into 2 rockets (none: flight 1, Fuel Pellet: "
                              "flight 2, Coal Brick: flight 3), or Paper, a casing and Black Powder into an Aerial Shell (Clay Ball: I; Brick and Fuel "
                              "Pellet: II; Brick and Coal Brick: III). Firework stars in the other slots go into the product, one per slot (rocket: up to "
                              "%d; shell I, II, III: up to %d, %d, %d); more and it does not start. A rocket is a vanilla firework rocket." %
                              ((ROCKET_STARS,) + SHELL_STARS))
    L[K + "colourant_salt"] = ("Craft 4 from 4 Salt and a Bone Meal. Craft it with any number of dyes, like leather armour, to dye it: the dyes blend to any "
                               "colour. In a Basin, 4 Colourant Salt, a dye and 250 mB Water give 4 salts of that exact dye colour. The Star Roller turns "
                               "the colour into the star's colour.")
    L[K + "aerial_shell_1"] = ("An Aerial Shell I: flight 1, 1 star. Roll it on the Rocket Roller from Paper, Clay Ball and Black Powder. A Mortar launches it "
                               "straight up; its burst does no damage.")
    L[K + "aerial_shell_2"] = ("An Aerial Shell II: flight 2, up to 3 stars. Roll it from Paper, Brick, Black Powder and a Fuel Pellet. The burst does no "
                               "damage.")
    L[K + "aerial_shell_3"] = ("An Aerial Shell III: flight 3, up to 5 stars. Roll it from Paper, Brick, Black Powder and a Coal Brick. The burst does no "
                               "damage.")
    L[K + "mortar_tube"] = ("Holds one Aerial Shell and fires it straight up when lit with an ignition tool (%d ticks of fuse) or on any redstone signal "
                            "change to a non-zero strength. If the way up is blocked the shell stays in the tube. The comparator reads the load." % FUSE)
    L[K + "mortar_rack"] = ("Four tubes in one block. A redstone strength of 1 to 4 fires that slot, 15 fires every loaded slot; an ignition tool fires them all "
                            "%d ticks apart. A Firing Board next to a Rack steps through the slots." % GAP)
    L[K + "firing_board"] = ("Emits redstone strength 1, then 2, up to its step count (1 to %d), each for its tempo (%s ticks), then goes quiet. Right-click "
                             "starts or stops it, a rising redstone signal starts it, sneak-click changes the steps, a Clock in hand the tempo." %
                             (BOARD_MAX_STEPS, ", ".join(str(t) for t in BOARD_TEMPOS)))
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    item_models()
    roller_machines()
    mortar_models()
    board_models()
    loot()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 3: assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
