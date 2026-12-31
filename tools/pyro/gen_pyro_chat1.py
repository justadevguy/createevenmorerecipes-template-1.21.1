#!/usr/bin/env python3
"""Pyro update, chat 1 (foundation): the Fire Mechanism and the Combustion Mechanism (the two new progression gates), the Flint Striker,
Tinderbox and Oil Lighter, the Fuel Briquette Press (Andesite-tier Workshop-base machine, `briquetting`) with Firelog, Pitch Brand, Coal
Brick and Fuel Pellet, the Ash Pan and Soot. Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, the fuel burn
times (merged into the furnace fuel data map), tags, lang and the advancements `pyro/`. Never hand-edit what it writes. A rerun leaves git
status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat1.py   (after tools/revolution/gen_r0_textures.py and the Thermal textures exist)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/PyroFuels.java`, `IgnitionToolItem.java`, `OilLighterItem.java`,
`AshPanBlockEntity.java` and `Pyro.java`: change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, item, merge_fuels, mod,  # noqa: E402
                         processing, recipe, result, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import food_art_file, box  # noqa: E402

from PIL import Image  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
PRESS_STRESS = 4                              # Pyro.PRESS_STRESS, SU per RPM
STRIKER_DURABILITY, STRIKER_CHANCE = 64, 60   # IgnitionToolItem: durability, percent of strikes that light
TINDERBOX_DURABILITY = 256                    # IgnitionToolItem
LIGHTER_CAPACITY, LIGHTER_COST = 250, 5       # OilLighterItem: mB of Lamp Oil, mB per light
DEFAULT_SOOT, DEFAULT_ASH = 0.05, 0.25        # PyroFuels: items per 1000 burn ticks of an unlisted fuel
PAN_INTERVAL = 20                             # AshPanBlockEntity.INTERVAL (ticks between samples)
# Fuels: id -> (burn ticks, soot per 1000 ticks, ash per 1000 ticks); PyroFuels.table()
FUELS = {"firelog": (1200, 0.12, 0.20), "pitch_brand": (600, 0.30, 0.05), "coal_brick": (4000, 0.20, 0.35), "fuel_pellet": (400, 0.04, 0.35)}
# Briquetting: id -> (item inputs [(id, count)], fluid or None, result id, count, ticks)
BRIQ = {
    "firelog": ([("wood_chips", 3)], ("pine_pitch", 100), "firelog", 1, 80),
    "pitch_brand": ([("minecraft:stick", 1)], ("pine_pitch", 50), "pitch_brand", 1, 40),
    "coal_brick": ([("minecraft:coal", 2), ("soot", 1)], None, "coal_brick", 1, 100),
    "coal_brick_charcoal": ([("minecraft:charcoal", 2), ("soot", 1)], None, "coal_brick", 1, 100),
    "fuel_pellet": ([("sawdust", 3)], None, "fuel_pellet", 1, 40),
}
SOOT_DYE = 2                                  # Soot -> Black Dye at the Millstone
FIRE_LOOPS, COMBUSTION_LOOPS = 3, 1
FIRE_PITCH, COMBUSTION_DIESEL = 100, 250      # mB of Pine Pitch per loop / Diesel

ITEMS = ["fire_mechanism", "incomplete_fire_mechanism", "combustion_mechanism", "incomplete_combustion_mechanism", "flint_striker",
         "tinderbox", "oil_lighter", "firelog", "pitch_brand", "coal_brick", "fuel_pellet", "soot"]
MACHINES = ["fuel_briquette_press"]
BLOCKS = MACHINES + ["ash_pan"]

TEX = ASSETS / "textures"
TEX_ITEM = TEX / "item"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def canvas():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(path, img):
    out = TEX / (path + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    if not food_art_file(out):
        img.save(out)


def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


def put(img, pts, colour):
    for x, y in pts:
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), tuple(colour) + (255,))


def rect(img, x0, y0, x1, y1, colour):
    put(img, [(x, y) for x in range(x0, x1 + 1) for y in range(y0, y1 + 1)], colour)


def recolor(src, dst, ramp):
    """Maps the luminance of an existing item texture onto a colour ramp (the way the Revolution mechanisms were made)."""
    img = Image.open(TEX_ITEM / src).convert("RGBA")
    px = img.load()
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            r, g, b, a = px[x, y]
            if a:
                lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                px[x, y] = ramp[min(len(ramp) - 1, max(0, int(lum * len(ramp))))] + (a,)
    save("item/pyro/" + dst, img)


FIRE_RAMP = [(0x4A, 0x1A, 0x08), (0x8A, 0x32, 0x0E), (0xD0, 0x5A, 0x14), (0xF0, 0x9A, 0x2A), (0xFF, 0xD6, 0x6A)]
COMBUSTION_RAMP = [(0x2A, 0x10, 0x12), (0x5A, 0x1A, 0x1E), (0x8C, 0x2A, 0x2A), (0xB8, 0x4E, 0x3A), (0xE8, 0x8A, 0x5E)]


def striker_item():
    img = canvas()
    for i in range(9):                                   # a handle of wood running to the lower left
        put(img, [(3 + i // 2, 12 - i), (4 + i // 2, 12 - i)], (122, 88, 52) if i % 2 else (98, 68, 38))
    rect(img, 8, 3, 13, 6, (84, 86, 92))                 # the flint wedge
    rect(img, 9, 2, 12, 2, (120, 122, 130))
    put(img, [(13, 3), (13, 4), (12, 6)], (46, 48, 54))
    put(img, [(14, 2), (15, 1), (14, 4)], (255, 214, 90))  # a spark
    return img


def tinderbox_item():
    img = canvas()
    rect(img, 2, 6, 13, 13, (112, 78, 44))
    rect(img, 2, 6, 13, 7, (140, 100, 58))
    rect(img, 2, 13, 13, 13, (74, 50, 28))
    rect(img, 2, 8, 13, 8, (60, 40, 22))
    rect(img, 7, 7, 8, 10, (214, 170, 60))                # brass clasp
    put(img, [(7, 7), (8, 7)], (240, 206, 110))
    rect(img, 4, 3, 11, 5, (54, 36, 20))                   # open lid hinge with a few shavings
    put(img, [(5, 4), (7, 4), (9, 4), (6, 3), (8, 3)], (220, 190, 120))
    return img


def lighter_item():
    img = canvas()
    rect(img, 5, 7, 10, 14, (150, 154, 162))
    rect(img, 5, 7, 6, 14, (186, 190, 198))
    rect(img, 9, 7, 10, 14, (104, 108, 116))
    rect(img, 5, 7, 10, 8, (84, 88, 96))
    rect(img, 7, 5, 8, 6, (60, 62, 68))                    # hood
    put(img, [(7, 4), (8, 3), (7, 2)], (255, 150, 40))     # flame
    put(img, [(7, 3), (8, 4)], (255, 220, 100))
    put(img, [(7, 11), (8, 11), (7, 12), (8, 12)], (240, 232, 160))  # lamp oil window
    return img


def firelog_item():
    img = canvas()
    rnd = random.Random(931)
    for y in range(4, 13):
        for x in range(2, 14):
            put(img, [(x, y)], shade((134, 96, 56), 1 + rnd.uniform(-0.08, 0.08)))
    for x in (4, 8, 12):                                   # paper bands
        rect(img, x, 4, x + 1, 12, (226, 214, 180))
    rect(img, 2, 4, 13, 4, (90, 62, 34))
    rect(img, 2, 12, 13, 12, (90, 62, 34))
    put(img, [(2, 7), (2, 8), (13, 7), (13, 8)], (60, 40, 22))
    return img


def brand_item():
    img = canvas()
    for i in range(10):
        put(img, [(3 + i, 13 - i), (4 + i, 13 - i)], (112, 80, 46) if i % 2 else (92, 64, 36))
    for dx, dy in ((10, 3), (11, 3), (12, 3), (10, 4), (11, 4), (12, 4), (11, 5), (9, 4)):   # pitch-soaked head
        put(img, [(dx, dy)], (30, 26, 22))
    put(img, [(12, 2), (11, 1), (13, 1)], (255, 138, 36))
    put(img, [(12, 1)], (255, 214, 96))
    return img


def brick_item():
    img = canvas()
    rnd = random.Random(932)
    for y in range(5, 12):
        for x in range(2, 14):
            put(img, [(x, y)], shade((38, 38, 42), 1 + rnd.uniform(-0.15, 0.2)))
    rect(img, 2, 5, 13, 5, (84, 86, 94))
    rect(img, 2, 11, 13, 11, (18, 18, 20))
    put(img, [(4, 7), (5, 7), (9, 8), (10, 8), (7, 6)], (120, 124, 134))
    put(img, [(11, 9)], (200, 90, 40))
    return img


def pellet_item():
    img = canvas()
    for cx, cy in ((4, 5), (9, 4), (6, 9), (11, 10), (3, 11)):
        rect(img, cx, cy, cx + 2, cy + 3, (128, 90, 54))
        rect(img, cx, cy, cx + 2, cy, (160, 118, 72))
        rect(img, cx, cy + 3, cx + 2, cy + 3, (86, 58, 32))
    return img


def soot_item():
    img = canvas()
    rnd = random.Random(933)
    for y in range(7, 14):
        for x in range(3, 13):
            if abs(x - 7.5) / 5 + abs(y - 11) / 4 < 1.15 and rnd.random() > 0.12:
                put(img, [(x, y)], shade((44, 42, 44), 1 + rnd.uniform(-0.3, 0.45)))
    for _ in range(6):
        put(img, [(rnd.randint(4, 11), rnd.randint(5, 8))], (58, 56, 58))
    return img


def ash_pan_textures():
    rnd = random.Random(934)
    top = canvas()
    for y in range(16):
        for x in range(16):
            put(top, [(x, y)], shade((130, 128, 124), 1 + rnd.uniform(-0.18, 0.18)))
    for _ in range(26):
        put(top, [(rnd.randint(0, 15), rnd.randint(0, 15))], (176, 174, 168) if rnd.random() > 0.4 else (86, 84, 82))
    save("block/pyro/ash_pan_ash", top)
    side = canvas()
    for y in range(16):
        for x in range(16):
            put(side, [(x, y)], shade((70, 72, 78), 1 + rnd.uniform(-0.06, 0.06)))
    rect(side, 0, 0, 15, 1, (96, 98, 106))
    rect(side, 0, 14, 15, 15, (48, 50, 54))
    save("block/pyro/ash_pan_metal", side)


def textures():
    recolor("thermal_mechanism.png", "fire_mechanism", FIRE_RAMP)
    recolor("incomplete_thermal_mechanism.png", "incomplete_fire_mechanism", FIRE_RAMP)
    recolor("thermal_mechanism.png", "combustion_mechanism", COMBUSTION_RAMP)
    recolor("incomplete_thermal_mechanism.png", "incomplete_combustion_mechanism", COMBUSTION_RAMP)
    for name, fn in (("flint_striker", striker_item), ("tinderbox", tinderbox_item), ("oil_lighter", lighter_item),
                     ("firelog", firelog_item), ("pitch_brand", brand_item), ("coal_brick", brick_item), ("fuel_pellet", pellet_item),
                     ("soot", soot_item)):
        save("item/pyro/" + name, fn())
    ash_pan_textures()


# ---- Models, blockstates, loot ---------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/" + i)}})


def ash_pan_assets():
    metal, ash = mod("block/pyro/ash_pan_metal"), mod("block/pyro/ash_pan_ash")
    elements = [
        box([0, 0, 0], [16, 1, 16], "#metal", name="floor"),
        box([0, 1, 0], [16, 5, 1], "#metal", name="rim_n"), box([0, 1, 15], [16, 5, 16], "#metal", name="rim_s"),
        box([0, 1, 1], [1, 5, 15], "#metal", name="rim_w"), box([15, 1, 1], [16, 5, 15], "#metal", name="rim_e"),
        box([1, 1, 1], [15, 3, 15], "#ash", name="ash"),
    ]
    dec.model("block/ash_pan", {"parent": "minecraft:block/block", "textures": {"metal": metal, "ash": ash, "particle": metal},
                                "elements": elements})
    dec.blockstate("ash_pan", {"variants": {"": {"model": dec.mdl("ash_pan")}}})
    dec.item_model("ash_pan", dec.mdl("ash_pan"))
    dec.loot("ash_pan")


# ---- Machines --------------------------------------------------------------------------------------------------------------

def press_frame():
    return [
        box([0, 0, 0], [16, 4, 16], "#casing", name="plinth"),
        box([2, 4, 2], [14, 8, 14], "#brick", name="mould"),
        box([1, 8, 1], [15, 10, 15], "#iron", name="platen"),
        box([5, 10, 5], [11, 14, 11], "#wood", name="hopper_neck"),
        box([3, 14, 3], [13, 16, 13], "#wood", name="hopper_rim"),
        box([0, 4, 0], [2, 10, 2], "#log", name="post0"), box([14, 4, 0], [16, 10, 2], "#log", name="post1"),
        box([0, 4, 14], [2, 10, 16], "#log", name="post2"), box([14, 4, 14], [16, 10, 16], "#log", name="post3"),
    ]


def press_flywheel():
    return [
        tan.shaft([6, 4, 6], [10, 8, 10]),
        box([3, 5.5, 3], [13, 6.5, 13], "#iron", name="wheel"),
        box([7.5, 4, 2], [8.5, 8, 4], "#log", name="cam"),
    ]


def machines():
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/spruce_planks", "log": "minecraft:block/stripped_spruce_log",
         "iron": "minecraft:block/iron_block", "brick": "minecraft:block/bricks", "axis": "create:block/axis",
         "axis_top": "create:block/axis_top", "particle": "minecraft:block/bricks"}
    tan.machine("fuel_briquette_press", t, press_frame(), ("casing", "wood", "log", "iron", "brick"),
                "flywheel", press_flywheel(), ("axis", "axis_top", "iron", "log"))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS])
    for m in MACHINES:
        tan.loot_table(m)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def entries(inputs):
    out = []
    for i, n in inputs:
        out += [item(i) for _ in range(n)]
    return out


def shaped(path, pattern, key, out, count=1):
    recipe("crafting/pyro/" + path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                                     "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                     "result": result(out, count)})


def shapeless(path, ingredients, out, count=1):
    recipe("crafting/pyro/" + path, {"type": "minecraft:crafting_shapeless", "category": "misc",
                                     "ingredients": [item(i) for i in ingredients], "result": result(out, count)})


def assembly(path, base, transitional, final, loops, steps, extras):
    """A sequenced assembly; `steps` are ("deploy", ingredient id) / ("fill", fluid id, mB) / ("press",)."""
    inc = mod(transitional)
    seq = []
    for s in steps:
        if s[0] == "deploy":
            seq.append({"type": "create:deploying", "ingredients": [{"item": inc}, item(s[1])], "results": [{"id": inc}]})
        elif s[0] == "fill":
            seq.append({"type": "create:filling", "ingredients": [{"item": inc}, fluid(s[1], s[2])], "results": [{"id": inc}]})
        else:
            seq.append({"type": "create:pressing", "ingredients": [{"item": inc}], "results": [{"id": inc}]})
    recipe("sequenced_assembly/pyro/" + path, {
        "type": "create:sequenced_assembly", "ingredient": {"item": base}, "loops": loops,
        "results": [{"chance": 100.0, "id": mod(final)}] + [{"chance": c, "id": i} for i, c in extras],
        "sequence": seq, "transitional_item": {"id": inc}})


def recipes():
    # The two gates. Fire: a Precision Mechanism, Brass tier and Frontier-safe (flint, pine pitch, no Bronze / Cast Iron / Steel /
    # Thermal). Combustion: a Fire Mechanism plus a Thermal Mechanism, gated Steel Sheets and Diesel, so it inherits the Thermal gate.
    assembly("fire_mechanism", "create:precision_mechanism", "incomplete_fire_mechanism", "fire_mechanism", FIRE_LOOPS,
             [("deploy", "minecraft:flint"), ("fill", "pine_pitch", FIRE_PITCH), ("press",)],
             [("create:precision_mechanism", 10.0), ("minecraft:flint", 6.0), ("minecraft:charcoal", 4.0)])
    assembly("combustion_mechanism", mod("fire_mechanism"), "incomplete_combustion_mechanism", "combustion_mechanism", COMBUSTION_LOOPS,
             [("deploy", "thermal_mechanism"), ("deploy", "#createevenmorerecipes:gated/plates/steel"), ("fill", "diesel", COMBUSTION_DIESEL),
              ("press",), ("deploy", "#createevenmorerecipes:gated/plates/steel"), ("press",)],
             [(mod("fire_mechanism"), 10.0), (mod("steel_sheet"), 6.0), (mod("thermal_mechanism"), 4.0)])

    # Ignition tools and the Ash Pan
    shapeless("flint_striker", ["minecraft:flint", "minecraft:iron_nugget", "minecraft:stick"], "flint_striker")
    shaped("tinderbox", ["PPP", "PSP"], {"P": "#minecraft:planks", "S": "flint_striker"}, "tinderbox")
    shaped("oil_lighter", ["NF", "IB"], {"N": "minecraft:iron_nugget", "F": "minecraft:flint", "I": "minecraft:iron_ingot",
                                         "B": "minecraft:glass_bottle"}, "oil_lighter")
    shaped("ash_pan", ["P P", "PPP"], {"P": "#c:plates/iron"}, "ash_pan")
    shaped("fuel_briquette_press", ["XMX", "SCS", "P P"], {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing",
                                                          "P": "#c:plates/iron", "X": "minecraft:piston"}, "fuel_briquette_press")

    # Fuel Briquette Press
    for rid, (inputs, fl, out, count, ticks) in BRIQ.items():
        ingredients = entries(inputs) + ([fluid(fl[0], fl[1])] if fl else [])
        processing(mod("briquetting"), "briquetting/pyro/" + rid, ingredients, [result(out, count)], ticks)
    # Soot is a black pigment: the Millstone grinds it to Black Dye (Create's own Charcoal -> Black Dye recipe has another input)
    processing("create:milling", "milling/pyro/soot_to_black_dye", [item("soot")], [result("minecraft:black_dye", SOOT_DYE)], 50)


# ---- Fuel burn times, tags -------------------------------------------------------------------------------------------------

def fuels_and_tags():
    merge_fuels({k: v[0] for k, v in FUELS.items()})
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in ITEMS + MACHINES + ["ash_pan"]
                                                          if not i.startswith("incomplete_")])
    append_tag(MODID_DATA / "tags/item/tinder.json", [mod("sawdust"), mod("plant_fibre"), mod("wood_chips"), "minecraft:paper"])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("root", None, "own", ["flint_striker", "tinderbox", "oil_lighter"], "task", "First Spark",
     "Make a Flint Striker, a Tinderbox or an Oil Lighter"),
    ("oil_lighter", "root", "own", ["oil_lighter"], "task", "Pocket Flame", "Make an Oil Lighter and fill it with Lamp Oil"),
    ("fuel_briquette_press", "root", "place", "fuel_briquette_press", "task", "Pressed for Fuel", "Place a Fuel Briquette Press"),
    ("dense_fuel", "fuel_briquette_press", "own", ["firelog", "pitch_brand", "coal_brick", "fuel_pellet"], "task", "Dense Fuel",
     "Press a Firelog, a Pitch Brand, a Coal Brick or a Fuel Pellet"),
    ("ash_pan", "root", "place", "ash_pan", "task", "Ashes to Ashes", "Place an Ash Pan"),
    ("soot", "ash_pan", "own", ["soot"], "task", "Sooty Hands", "Collect Soot from an Ash Pan"),
    ("fire_mechanism", "root", "own", ["fire_mechanism"], "goal", "Playing With Fire",
     "Assemble a Fire Mechanism: flint, pine pitch and a press on a Precision Mechanism"),
    ("combustion_mechanism", "fire_mechanism", "own", ["combustion_mechanism"], "goal", "Internal Combustion",
     "Assemble a Combustion Mechanism: a Fire Mechanism, a Thermal Mechanism, Steel and Diesel"),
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
    names = {"fire_mechanism": "Fire Mechanism", "incomplete_fire_mechanism": "Incomplete Fire Mechanism",
             "combustion_mechanism": "Combustion Mechanism", "incomplete_combustion_mechanism": "Incomplete Combustion Mechanism",
             "flint_striker": "Flint Striker", "tinderbox": "Tinderbox", "oil_lighter": "Oil Lighter", "firelog": "Firelog",
             "pitch_brand": "Pitch Brand", "coal_brick": "Coal Brick", "fuel_pellet": "Fuel Pellet", "soot": "Soot"}
    for k, v in names.items():
        L[I + k] = v
    L[B + "fuel_briquette_press"] = "Fuel Briquette Press"
    L[B + "ash_pan"] = "Ash Pan"

    tip(I + "fire_mechanism", "The mid-game mechanism of fire machines: rollers, mortars, detonators, engines and heat conduits.")
    tip(I + "combustion_mechanism", "The late-game mechanism of combustion machines: gas engines, gas burners and heat storage. "
        "It holds a Thermal Mechanism, so everything made with it is Thermal gated too.")
    tip(I + "flint_striker", "Strike a block to light a campfire, a candle or a fire. It lights only _%d percent_ of the strikes, a miss costs "
        "nothing, and it lasts %d lights." % (STRIKER_CHANCE, STRIKER_DURABILITY))
    tip(I + "tinderbox", "Always lights, but burns one piece of tinder from your inventory (Sawdust, Plant Fibre, Wood Chips or "
        "Paper) per light. It lasts %d lights." % TINDERBOX_DURABILITY)
    tip(I + "oil_lighter", "Always lights, for %d mB of _Lamp Oil_ per light. It holds %d mB: fill it with a Spout, or click a tank of "
        "Lamp Oil." % (LIGHTER_COST, LIGHTER_CAPACITY))
    tip(I + "firelog", "A slow log of chips and pitch. Burns _%d seconds_ in a furnace or a Blaze Burner." % (FUELS["firelog"][0] // 20))
    tip(I + "pitch_brand", "A pitch-soaked stick. Burns _%d seconds_ and smokes heavily." % (FUELS["pitch_brand"][0] // 20))
    tip(I + "coal_brick", "Coal and soot pressed dense. Burns _%d seconds_." % (FUELS["coal_brick"][0] // 20))
    tip(I + "fuel_pellet", "Pressed sawdust. Burns _%d seconds_ and leaves a lot of ash." % (FUELS["fuel_pellet"][0] // 20))
    tip(I + "soot", "The black dust of burnt fuel. Press it into a Coal Brick, or grind it to Black Dye.")
    tip(B + "fuel_briquette_press", "Presses sawdust, chips, coal and soot into dense fuels.", ["When powered from below", "When its output is full"],
        ["Presses what funnels, chutes, belts or arms put in, faster the faster it turns. It has 3 input slots, a 1,000 mB tank for Pine "
         "Pitch and 4 output slots.", "It _stalls_ until there is room."])
    tip(B + "ash_pan", "A tray that catches the ash and soot of the burner on top of it.", ["When a burner above it burns fuel"],
        ["It collects Wood Ash and Soot. Right-click to empty it; hoppers and funnels may take from it."])

    L["createevenmorerecipes.pyro.no_tinder"] = "You need tinder: Sawdust, Plant Fibre, Wood Chips or Paper."
    L["createevenmorerecipes.pyro.lighter_empty"] = "Empty (holds %s mB of Lamp Oil)"
    L["createevenmorerecipes.pyro.lighter_fuel"] = "Lamp Oil: %s / %s mB"
    L["createevenmorerecipes.goggles.pyro.ash_pan"] = "Ash Pan"
    L["createevenmorerecipes.goggles.pyro.ash"] = "Wood Ash: %s"
    L["createevenmorerecipes.goggles.pyro.soot"] = "Soot: %s"
    L["createevenmorerecipes.recipe.briquetting"] = "Briquetting"

    K = "createevenmorerecipes.info.pyro."
    L[K + "fuel_briquette_press"] = ("The Fuel Briquette Press (3 item slots, 1,000 mB of Pine Pitch) presses: 3 Wood Chips and 100 mB Pine Pitch into a Firelog (80 "
                                     "ticks), a Stick and 50 mB Pine Pitch into a Pitch Brand (40), 2 Coal or Charcoal and 1 Soot into a Coal Brick (100), "
                                     "3 Sawdust into a Fuel Pellet (40).")
    L[K + "ash_pan"] = ("Put the Ash Pan under a Blaze Burner, or any burner that leaves ash: every %d ticks it turns the burn time into Wood Ash and Soot "
                        "(a fuel not listed gives %s Ash and %s Soot per 1000 burn ticks). A Blaze Cake and the Extreme Blaze Burner leave none. "
                        "Hoppers and funnels may take from it; right-click empties it." % (PAN_INTERVAL, DEFAULT_ASH, DEFAULT_SOOT))
    L[K + "fire_mechanism"] = ("Assembled on a Precision Mechanism: %d loops of deploying Flint, filling %d mB of Pine Pitch and pressing. It needs no "
                               "Bronze, Steel or Thermal Mechanism. Fire machines (rollers, mortars, detonators, engines, heat conduits) take it." %
                               (FIRE_LOOPS, FIRE_PITCH))
    L[K + "combustion_mechanism"] = ("Assembled on a Fire Mechanism: deploy a Thermal Mechanism, deploy a Steel Sheet, fill %d mB of Diesel, press, "
                                     "deploy another Steel Sheet, press. Because it holds a Thermal Mechanism, everything made with it is Thermal gated "
                                     "too." % COMBUSTION_DIESEL)
    L[K + "flint_striker"] = ("Right-click a campfire, candle or the side of a block: %d percent of the strikes light it, a miss costs no durability. %d "
                              "lights in all." % (STRIKER_CHANCE, STRIKER_DURABILITY))
    L[K + "tinderbox"] = ("Always lights what you click, and burns one tinder item of your inventory each time (Sawdust, Plant Fibre, Wood Chips or "
                          "Paper). %d lights in all." % TINDERBOX_DURABILITY)
    L[K + "oil_lighter"] = ("Always lights what you click for %d mB of Lamp Oil, %d mB in all. Fill it with a Spout or by right-clicking a tank of Lamp "
                            "Oil." % (LIGHTER_COST, LIGHTER_CAPACITY))
    for k, (burn, soot, ash) in FUELS.items():
        L[K + k] = ("%s: burns %d ticks (%d seconds) in a furnace or burner. Per 1000 ticks it leaves %s Soot and %s Wood Ash in an Ash Pan." %
                    (names[k], burn, burn // 20, soot, ash))
    L[K + "soot"] = ("Caught by an Ash Pan from burning fuel (not a dust of the ore line). 2 Coal or Charcoal and 1 Soot press into a Coal Brick; the "
                     "Millstone grinds 1 Soot into %d Black Dye." % SOOT_DYE)
    L.update(build_advancements(TREE, "minecraft:textures/block/bricks.png"))
    return L


def main():
    textures()
    item_models()
    ash_pan_assets()
    machines()
    recipes()
    fuels_and_tags()
    write_lang(lang())
    print("pyro chat 1: assets, recipes, tags, fuels, lang and advancements written")


if __name__ == "__main__":
    main()
