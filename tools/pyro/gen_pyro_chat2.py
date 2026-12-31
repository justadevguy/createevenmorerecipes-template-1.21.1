#!/usr/bin/env python3
"""Pyro update, chat 2 (Open Fires): Fire Pit, Bonfire, Fireplace + Mantel, Flue Pipe, Pitch Torch, Oil Sconce, Hand Warmer and the Warmth
effect. Writes textures (Pillow, seeded), models, blockstates, loot tables, recipes, tags, lang, JEI info text and the advancements added to
the `pyro/` tree. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat2.py   (after gen_pyro_chat1.py: the ash texture and the advancement root)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/OpenFireBlock.java` (Kind), `FlueDraft.java`, `Warmth.java`,
`HandWarmerItem.java` and `OilSconceBlock.java`: change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, item, mod, recipe,  # noqa: E402
                         result, write_lang)
from gen_pyro_chat1 import canvas, put, rect, save, shade, shaped  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from f2_common import write_json  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
# Kind: (warmth radius in blocks, fuel ticks spent per tick, light). OpenFireBlock.Kind
PIT, BONFIRE, FIREPLACE = (4, 1.0, 13), (8, 2.0, 15), (6, 0.5, 14)
FLUE_SAVE, FLUE_CAP = 4, 6                    # FlueDraft: percent of fuel saved per pipe, pipes counted
WARMTH_SECONDS = 5                            # Warmth.DURATION 100 ticks
WARMER_CAP_MIN, WARMER_X = 20, 4              # HandWarmerItem: 24000 ticks, warmth ticks per fuel burn tick
TORCH_LIGHT, SCONCE_LIGHT = 15, 14            # Pitch Torch, Oil Sconce

FIRES = ["fire_pit", "bonfire", "fireplace"]
BLOCKS = FIRES + ["mantel", "flue_pipe", "pitch_torch", "oil_sconce"]
ITEMS = ["hand_warmer"]

TEX_BLOCK = "block/pyro/"
FLAME = "minecraft:block/campfire_fire"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def pipe_texture():
    rnd = random.Random(941)
    img = canvas()
    for y in range(16):
        for x in range(16):
            put(img, [(x, y)], shade((74, 76, 82), 1 + rnd.uniform(-0.07, 0.07)))
    rect(img, 0, 0, 15, 0, (104, 106, 114))
    rect(img, 0, 15, 15, 15, (46, 48, 52))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13), (8, 7)):
        put(img, [(x, y)], (128, 130, 138))
    save(TEX_BLOCK + "flue_pipe", img)


def torch_texture():
    img = canvas()
    rect(img, 7, 7, 8, 15, (112, 78, 44))                 # the stick
    rect(img, 7, 7, 7, 15, (138, 98, 56))
    rect(img, 6, 4, 9, 7, (26, 22, 20))                   # the pitch-soaked head
    put(img, [(6, 4), (9, 4)], (44, 38, 34))
    rect(img, 7, 1, 8, 3, (255, 150, 40))                 # flame
    put(img, [(6, 2), (9, 2), (7, 0)], (255, 120, 30))
    put(img, [(7, 2), (8, 2), (7, 3), (8, 3)], (255, 224, 110))
    save(TEX_BLOCK + "pitch_torch", img)


def sconce_texture():
    rnd = random.Random(942)
    img = canvas()
    for y in range(16):
        for x in range(16):
            put(img, [(x, y)], shade((176, 140, 72), 1 + rnd.uniform(-0.1, 0.1)))
    rect(img, 0, 0, 15, 1, (214, 178, 100))
    rect(img, 0, 14, 15, 15, (110, 84, 40))
    save(TEX_BLOCK + "oil_sconce", img)


def warmer_item():
    img = canvas()
    rect(img, 4, 3, 11, 13, (92, 96, 104))
    rect(img, 4, 3, 5, 13, (130, 134, 142))
    rect(img, 10, 3, 11, 13, (62, 66, 72))
    rect(img, 4, 3, 11, 4, (150, 154, 162))
    rect(img, 4, 12, 11, 13, (46, 48, 54))
    for y in (6, 8, 10):                                   # glowing vents
        rect(img, 6, y, 9, y, (255, 150, 50))
    put(img, [(7, 6), (8, 6)], (255, 214, 100))
    put(img, [(7, 2), (8, 2), (6, 2), (9, 2)], (190, 194, 202))   # carry loop
    save("item/pyro/hand_warmer", img)


def warmth_icon():
    from PIL import Image
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    flame = [(9, 2), (9, 3), (8, 4), (9, 4), (10, 4), (8, 5), (9, 5), (10, 5), (11, 5), (7, 6), (8, 6), (9, 6), (10, 6), (11, 6),
             (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (11, 7), (12, 7), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (11, 8), (12, 8),
             (5, 9), (6, 9), (7, 9), (8, 9), (9, 9), (10, 9), (11, 9), (12, 9), (13, 9), (5, 10), (6, 10), (7, 10), (8, 10), (9, 10),
             (10, 10), (11, 10), (12, 10), (13, 10), (5, 11), (6, 11), (7, 11), (8, 11), (9, 11), (10, 11), (11, 11), (12, 11),
             (13, 11), (6, 12), (7, 12), (8, 12), (9, 12), (10, 12), (11, 12), (12, 12), (7, 13), (8, 13), (9, 13), (10, 13), (11, 13),
             (8, 14), (9, 14), (10, 14)]
    px = img.load()
    for x, y in flame:
        px[x, y] = (232, 104, 36, 255)
    for x, y in [p for p in flame if 6 <= p[0] <= 12 and 8 <= p[1] <= 13 and not (p[0] in (6, 12) and p[1] in (8, 13))]:
        px[x, y] = (255, 168, 60, 255)
    for x, y in [(8, 10), (9, 10), (10, 10), (8, 11), (9, 11), (10, 11), (9, 9), (9, 12), (8, 12), (10, 12)]:
        px[x, y] = (255, 230, 130, 255)
    out = ASSETS / "textures/mob_effect/warmth.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def textures():
    pipe_texture()
    torch_texture()
    sconce_texture()
    warmer_item()
    warmth_icon()


# ---- Models ----------------------------------------------------------------------------------------------------------------

def flame_planes(lo, hi, y0, y1):
    """Two crossing zero-thickness planes of the animated campfire flame."""
    full = [0, 0, 16, 16]
    return [
        box([lo, y0, 8], [hi, y1, 8], "#flame", faces=("north", "south"), uv=full, name="flame_x"),
        box([8, y0, lo], [8, y1, hi], "#flame", faces=("east", "west"), uv=full, name="flame_z"),
    ]


def tilted(element, origin, axis, angle):
    out = dict(element)
    out["rotation"] = {"origin": origin, "axis": axis, "angle": angle}
    return out


def write_block_model(path, textures, elements, extra=None):
    data = {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": textures, "elements": elements}
    data.update(extra or {})
    dec.model("block/" + path, data)


def fire_pit_models():
    ash = mod(TEX_BLOCK + "ash_pan_ash")
    for lit in (False, True):
        log = "minecraft:block/campfire_log_lit" if lit else "minecraft:block/campfire_log"
        el = [
            box([0, 0, 0], [16, 5, 3], "#stone", name="ring_n"), box([0, 0, 13], [16, 5, 16], "#stone", name="ring_s"),
            box([0, 0, 3], [3, 5, 13], "#stone", name="ring_w"), box([13, 0, 3], [16, 5, 13], "#stone", name="ring_e"),
            box([3, 0, 3], [13, 2, 13], "#ash", name="ash"),
            box([3, 2, 4], [13, 4, 6], "#log", name="log_a"), box([3, 2, 10], [13, 4, 12], "#log", name="log_b"),
            box([4, 4, 3], [6, 6, 13], "#log", name="log_c"), box([10, 4, 3], [12, 6, 13], "#log", name="log_d"),
        ]
        if lit:
            el += flame_planes(2, 14, 3, 14)
        write_block_model("fire_pit_lit" if lit else "fire_pit", {"stone": "minecraft:block/cobblestone", "ash": ash, "log": log,
                                                                    "flame": FLAME, "particle": "minecraft:block/cobblestone"}, el)


def bonfire_models():
    ash = mod(TEX_BLOCK + "ash_pan_ash")
    for lit in (False, True):
        log = "minecraft:block/campfire_log_lit" if lit else "minecraft:block/campfire_log"
        el = [
            box([0, 0, 0], [16, 3, 3], "#stone", name="ring_n"), box([0, 0, 13], [16, 3, 16], "#stone", name="ring_s"),
            box([0, 0, 3], [3, 3, 13], "#stone", name="ring_w"), box([13, 0, 3], [16, 3, 13], "#stone", name="ring_e"),
            box([3, 0, 3], [13, 2, 13], "#ash", name="ash"),
            tilted(box([6, 1, 10], [10, 15, 12], "#log", name="lean_s"), [8, 1, 11], "x", -22.5),
            tilted(box([6, 1, 4], [10, 15, 6], "#log", name="lean_n"), [8, 1, 5], "x", 22.5),
            tilted(box([10, 1, 6], [12, 15, 10], "#log", name="lean_e"), [11, 1, 8], "z", 22.5),
            tilted(box([4, 1, 6], [6, 15, 10], "#log", name="lean_w"), [5, 1, 8], "z", -22.5),
            box([4, 2, 7], [12, 4, 9], "#log", name="base_a"), box([7, 2, 4], [9, 4, 12], "#log", name="base_b"),
        ]
        if lit:
            el += flame_planes(1, 15, 2, 16)
        write_block_model("bonfire_lit" if lit else "bonfire", {"stone": "minecraft:block/cobblestone", "ash": ash, "log": log,
                                                                  "flame": FLAME, "particle": "minecraft:block/campfire_log"}, el)


def fireplace_models():
    ash = mod(TEX_BLOCK + "ash_pan_ash")
    for lit in (False, True):
        log = "minecraft:block/campfire_log_lit" if lit else "minecraft:block/campfire_log"
        el = [
            box([0, 0, 0], [16, 2, 16], "#hearth", name="hearth"),
            box([0, 2, 0], [3, 16, 16], "#brick", name="wall_w"), box([13, 2, 0], [16, 16, 16], "#brick", name="wall_e"),
            box([3, 12, 0], [13, 16, 16], "#brick", name="lintel"), box([3, 2, 13], [13, 12, 16], "#brick", name="back"),
            box([3, 2, 12], [13, 12, 13], "#soot", name="back_soot"),
            box([3, 2, 2], [13, 3, 12], "#ash", name="ash"),
            box([4, 3, 4], [12, 5, 6], "#log", name="log_a"), box([4, 3, 8], [12, 5, 10], "#log", name="log_b"),
            box([5, 5, 5], [7, 7, 11], "#log", name="log_c"),
        ]
        if lit:
            el += flame_planes(3, 13, 3, 11)
        write_block_model("fireplace_lit" if lit else "fireplace", {"hearth": "minecraft:block/stone_bricks", "brick": "minecraft:block/bricks",
                                                                      "soot": "minecraft:block/blackstone", "ash": ash, "log": log,
                                                                      "flame": FLAME, "particle": "minecraft:block/bricks"}, el)


def mantel_model():
    el = [
        box([0, 12, 0], [16, 16, 16], "#top", name="beam"),
        box([0, 10, 0], [16, 12, 3], "#front", name="fascia"),
        box([1, 4, 0], [4, 10, 3], "#log", name="corbel_w"), box([12, 4, 0], [15, 10, 3], "#log", name="corbel_e"),
    ]
    write_block_model("mantel", {"top": "minecraft:block/spruce_planks", "front": "minecraft:block/stripped_spruce_log",
                                 "log": "minecraft:block/stripped_spruce_log", "particle": "minecraft:block/spruce_planks"}, el)


def flue_pipe_model():
    el = [box([5, 0, 5], [11, 16, 11], "#pipe", name="pipe"), box([4, 0, 4], [12, 2, 12], "#pipe", name="collar_low"),
          box([4, 14, 4], [12, 16, 12], "#pipe", name="collar_high")]
    write_block_model("flue_pipe", {"pipe": mod(TEX_BLOCK + "flue_pipe"), "particle": mod(TEX_BLOCK + "flue_pipe")}, el)


def sconce_models():
    for lit in (False, True):
        el = [
            box([5, 3, 14], [11, 13, 16], "#metal", name="plate"), box([7, 5, 10], [9, 7, 14], "#metal", name="arm"),
            box([5, 6, 6], [11, 8, 12], "#metal", name="cup"),
            box([6, 8, 7], [10, 13, 11], "#glass", name="chimney"),
        ]
        if lit:
            el += [box([6.5, 8, 9], [9.5, 12, 9], "#flame", faces=("north", "south"), uv=[0, 0, 16, 16], name="flame_x"),
                   box([8, 8, 7.5], [8, 12, 10.5], "#flame", faces=("east", "west"), uv=[0, 0, 16, 16], name="flame_z")]
        write_block_model("oil_sconce_lit" if lit else "oil_sconce", {"metal": mod(TEX_BLOCK + "oil_sconce"), "glass": "minecraft:block/glass",
                                                                         "flame": FLAME, "particle": mod(TEX_BLOCK + "oil_sconce")}, el)


def blockstates():
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for b in ("fire_pit", "bonfire"):
        dec.blockstate(b, {"variants": {"lit=false": {"model": dec.mdl(b)}, "lit=true": {"model": dec.mdl(b + "_lit")}}})
    dec.blockstate("fireplace", {"variants": {"facing=%s,lit=%s" % (f, str(lit).lower()): {
        "model": dec.mdl("fireplace_lit" if lit else "fireplace"), "y": y} for f, y in rot.items() for lit in (False, True)}})
    dec.blockstate("oil_sconce", {"variants": {"facing=%s,lit=%s" % (f, str(lit).lower()): {
        "model": dec.mdl("oil_sconce_lit" if lit else "oil_sconce"), "y": y} for f, y in rot.items() for lit in (False, True)}})
    dec.blockstate("mantel", {"variants": {"facing=%s" % f: {"model": dec.mdl("mantel"), "y": y} for f, y in rot.items()}})
    dec.blockstate("flue_pipe", {"variants": {"": {"model": dec.mdl("flue_pipe")}}})
    # Torches: the vanilla templates, so the torch shape and the wall tilt come for free
    tex = {"torch": mod(TEX_BLOCK + "pitch_torch")}
    dec.model("block/pitch_torch", {"parent": "minecraft:block/template_torch", "render_type": "minecraft:cutout", "textures": tex})
    dec.model("block/pitch_torch_wall", {"parent": "minecraft:block/template_torch_wall", "render_type": "minecraft:cutout",
                                         "textures": tex})
    dec.blockstate("pitch_torch", {"variants": {"": {"model": dec.mdl("pitch_torch")}}})
    dec.blockstate("pitch_torch_wall", {"variants": {"facing=%s" % f: {"model": dec.mdl("pitch_torch_wall"), "y": (y - 90) % 360}
                                                     for f, y in rot.items()}})


def item_models():
    for b in ("fire_pit", "bonfire", "fireplace", "mantel", "flue_pipe", "oil_sconce"):
        dec.item_model(b, dec.mdl(b))
    asset("models/item/pitch_torch.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(TEX_BLOCK + "pitch_torch")}})
    dec.item_model("pitch_torch_wall", dec.mdl("pitch_torch_wall"))
    asset("models/item/hand_warmer.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/hand_warmer")}})


def loot():
    for b in BLOCKS:
        dec.loot(b)
    write_json(MODID_DATA / "loot_table" / "blocks" / "pitch_torch_wall.json", {
        "type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                                              "entries": [{"type": "minecraft:item", "name": mod("pitch_torch")}]}]})


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    shaped("fire_pit", ["C C", "CFC", "CCC"], {"C": "minecraft:cobblestone", "F": "minecraft:flint"}, "fire_pit")
    shaped("bonfire", ["BLB", "LPL", "CCC"], {"B": "pitch_brand", "L": "#minecraft:logs", "P": "fire_pit", "C": "minecraft:cobblestone"}, "bonfire")
    shaped("fireplace", ["BBB", "BPB", "B B"], {"B": "minecraft:brick", "P": "fire_pit"}, "fireplace")
    shaped("mantel", ["PPP", "S S"], {"P": "#minecraft:planks", "S": "minecraft:stick"}, "mantel", 2)
    shaped("flue_pipe", ["P P", "P P", "P P"], {"P": "#c:plates/iron"}, "flue_pipe", 6)
    shaped("pitch_torch", ["B", "S"], {"B": "pitch_brand", "S": "minecraft:stick"}, "pitch_torch", 4)
    shaped("oil_sconce", ["PGP", " B "], {"P": "#c:plates/iron", "G": "minecraft:glass_pane", "B": "minecraft:glass_bottle"}, "oil_sconce", 2)
    shaped("hand_warmer", ["PNP", "NFN", "PNP"], {"P": "#c:plates/iron", "N": "minecraft:iron_nugget", "F": "firelog"}, "hand_warmer")


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in ("fire_pit", "fireplace", "flue_pipe", "oil_sconce")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(b) for b in ("bonfire", "mantel")])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in BLOCKS + ITEMS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("fire_pit", "root", "place", "fire_pit", "task", "Around the Fire", "Place a Fire Pit"),
    ("bonfire", "fire_pit", "place", "bonfire", "goal", "Rest at the Bonfire",
     "Place a Bonfire, light it and click it with an empty hand to set your respawn point"),
    ("fireplace", "fire_pit", "place", "fireplace", "task", "Hearth and Home", "Place a Fireplace"),
    ("flue_pipe", "fire_pit", "own", "flue_pipe", "task", "Drawing Air", "Make a Flue Pipe and stack it above a fire to save fuel"),
    ("pitch_torch", "root", "own", "pitch_torch", "task", "Pitch Black Light", "Make a Pitch Torch"),
    ("hand_warmer", "root", "own", "hand_warmer", "task", "Warm Hands", "Make a Hand Warmer and charge it with fuel"),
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
    for k, v in {"fire_pit": "Fire Pit", "bonfire": "Bonfire", "fireplace": "Fireplace", "mantel": "Mantel", "flue_pipe": "Flue Pipe",
                 "pitch_torch": "Pitch Torch", "oil_sconce": "Oil Sconce"}.items():
        L[B + k] = v
    L[B + "pitch_torch_wall"] = "Pitch Torch"
    L[I + "pitch_torch"] = "Pitch Torch"
    L[I + "hand_warmer"] = "Hand Warmer"
    L["effect." + MOD + ".warmth"] = "Warmth"

    pct = FLUE_SAVE * FLUE_CAP
    tip(B + "fire_pit", "A stone ring with one fuel slot. Lit with a Flint Striker, Tinderbox, Oil Lighter, Flint and Steel or a Fire Charge.",
        ["When lit", "In the rain"],
        ["Gives _Warmth_ to players within %d blocks, sets entities standing in it alight and leaves ash and soot for an Ash Pan below. "
         "Flue Pipes above save fuel." % PIT[0], "A fire under open sky goes out."])
    tip(B + "bonfire", "A big fire of leaning logs. Click it with an empty hand while it burns to set your respawn point.",
        ["When lit", "In the rain"],
        ["Gives _Warmth_ and _Regeneration_ to players within %d blocks, and burns fuel _twice as fast_. You respawn beside it only while it "
         "still burns." % BONFIRE[0], "A fire under open sky goes out."])
    tip(B + "fireplace", "A brick hearth with one fuel slot. It burns _half as fast_ and never goes out in the rain.", ["When lit"],
        ["Gives _Warmth_ to players within %d blocks. Flue Pipes above save fuel; a Mantel above looks right." % FIREPLACE[0]])
    tip(B + "mantel", "A decorative shelf on corbels, made for the top of a Fireplace.")
    tip(B + "flue_pipe", "An iron chimney pipe.", ["When stacked straight above a Fire Pit, Bonfire, Fireplace or Brazier"],
        ["Every pipe saves _%d percent_ of the fuel it burns, up to %d pipes (%d percent)." % (FLUE_SAVE, FLUE_CAP, pct)])
    tip(B + "pitch_torch", "A torch dipped in pitch: light %d, brighter than a plain torch." % TORCH_LIGHT)
    tip(B + "oil_sconce", "A wall lamp with a glass chimney: light %d. Click to put it out or light it; a redstone signal puts it out." % SCONCE_LIGHT)
    tip(I + "hand_warmer", "Keeps the _Warmth_ effect on you while it has charge and is in your hotbar or off hand. Right-click with a fuel in "
        "the other hand to charge it: %d warmth ticks per burn tick of the fuel, up to %d minutes." % (WARMER_X, WARMER_CAP_MIN))

    L["createevenmorerecipes.pyro.hand_warmer.charge"] = "Warmth left: %s:%s"
    for kind in FIRES:
        L["createevenmorerecipes.goggles.pyro." + kind] = {"fire_pit": "Fire Pit", "bonfire": "Bonfire", "fireplace": "Fireplace"}[kind]
    L["createevenmorerecipes.goggles.pyro.burning"] = "Burning: %s"
    L["createevenmorerecipes.goggles.pyro.out"] = "Out%s"
    L["createevenmorerecipes.goggles.pyro.fuel"] = "Fuel: %s"
    L["createevenmorerecipes.goggles.pyro.radius"] = "Warmth radius: %s blocks"
    L["createevenmorerecipes.goggles.pyro.flue"] = "Flue Pipes: %s"

    K = "createevenmorerecipes.info.pyro."
    L[K + "fire_pit"] = ("A Fire Pit holds one stack of fuel (anything that burns, with the Pyro burn times). Light it with an ignition tool, Flint and "
                         "Steel or a Fire Charge. While lit it gives Warmth to players within %d blocks, sets entities standing in it alight and "
                         "leaves ash and soot: put an Ash Pan under it. It goes out in the rain under open sky." % PIT[0])
    L[K + "bonfire"] = ("A Bonfire burns fuel twice as fast. While lit it gives Warmth and Regeneration to players within %d blocks. Click it with an "
                        "empty hand to set your respawn point; you respawn beside it only while it burns. Sneak-click takes the fuel out." % BONFIRE[0])
    L[K + "fireplace"] = ("A Fireplace burns fuel at half speed and keeps burning in the rain. While lit it gives Warmth to players within %d blocks. "
                          "A Flue Pipe column above saves fuel." % FIREPLACE[0])
    L[K + "mantel"] = "A decorative shelf for the top of a Fireplace. It has no function."
    L[K + "flue_pipe"] = ("Stack Flue Pipes straight above a burning Fire Pit, Bonfire, Fireplace or Brazier: each saves %d percent of the fuel, up to %d "
                          "pipes (%d percent). The top pipe lets the smoke out. Cast Iron Smokestacks on kilns and furnaces work separately." %
                          (FLUE_SAVE, FLUE_CAP, pct))
    L[K + "pitch_torch"] = "Craft 4 from a Pitch Brand and a Stick. Light %d (a plain torch gives 14)." % TORCH_LIGHT
    L[K + "oil_sconce"] = ("A wall lamp: light %d. Click it to put it out or relight it; a redstone signal puts it out and it stays out until clicked "
                           "again." % SCONCE_LIGHT)
    L[K + "hand_warmer"] = ("Hold it in your hotbar or off hand to keep the Warmth effect (no powder snow freeze, no freeze damage). Right-click with a "
                            "fuel in the other hand to charge it: every burn tick of the fuel gives %d warmth ticks (a Coal gives %d minutes), up to %d "
                            "minutes in all. Fires within reach give Warmth too: Fire Pit %d blocks, Bonfire %d, Fireplace %d." %
                            (WARMER_X, 1600 * WARMER_X // 1200, WARMER_CAP_MIN, PIT[0], BONFIRE[0], FIREPLACE[0]))
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    fire_pit_models()
    bonfire_models()
    fireplace_models()
    mantel_model()
    flue_pipe_model()
    sconce_models()
    blockstates()
    item_models()
    loot()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 2: assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
