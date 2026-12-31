#!/usr/bin/env python3
"""Frontier + Workshop expansion, chat 5 (mining and prospecting): Mine Timber decor, the Safety Lamp, the Miner's Headlamp, the Ore
Sounder, Black Powder and the Quarry Charge. Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and
the advancements of the chat. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/frontier2/gen_f2_mining.py   (after gen_f2_core.py, gen_f2_fibre.py, gen_f2_textile.py,
gen_f2_gear.py and gen_f2_wood.py: it appends to `frontier2_items`, which gen_f2_fibre.py writes)
Numbers below are quoted in lang, JEI and the guide and mirrored by `frontier2/mining/` (SafetyLampBlockEntity, MinersHeadlampItem,
OreSounderItem, QuarryChargeBlock): change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from f2_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, item, mod,  # noqa: E402
                       recipe, result, write_json, write_lang)
import gen_andesite_decor as dec  # noqa: E402

from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
LAMP_CAPACITY = 1000        # mB, the Safety Lamp tank
LAMP_TICKS_PER_MB = 12      # 1 mB every 12 ticks: a bucket burns 10 minutes
HEAD_CAPACITY = 2000        # mB, the Miner's Headlamp tank
HEAD_DRAIN = 2              # mB per second, only in the dark
HEAD_DARK = 8               # light level (block and sky) under which it burns
SOUNDER_RADIUS, SOUNDER_COOLDOWN, SOUNDER_DURABILITY = 8, 100, 64
SOUNDER_SPARSE = (3, 12, 30)   # trace up to 3, sparse up to 12, moderate up to 30, rich above
QUARRY_DEPTH, QUARRY_WIDTH, QUARRY_HARDNESS, QUARRY_DAMAGE = 6, 3, 5.0, 6
POWDER_PER_CRAFT = 2

ITEMS = ["black_powder", "ore_sounder", "miners_headlamp"]
TIMBER = ["mine_timber", "mine_timber_beam", "mine_timber_planking", "mine_timber_stairs", "mine_timber_slab",
          "mine_timber_cribbing", "mine_timber_brace"]
BLOCKS = ["safety_lamp", "quarry_charge"] + TIMBER

TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


def canvas():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(path, img):
    out = TEX / (path + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def fill(base, seed, spread=0.07):
    rnd = random.Random(seed)
    img = canvas()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), shade(base, 1 + rnd.uniform(-spread, spread)) + (255,))
    return img


def put(img, pts, colour, alpha=255):
    for x, y in pts:
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), tuple(colour) + (alpha,))


def rect(img, x0, y0, x1, y1, colour, alpha=255):
    put(img, [(x, y) for x in range(x0, x1 + 1) for y in range(y0, y1 + 1)], colour, alpha)


BARK = (88, 62, 38)
WOOD = (132, 98, 58)
PLANK = (112, 84, 52)
IRON = (96, 98, 104)


def timber_side(seed=501):
    img = fill(BARK, seed, 0.08)
    rnd = random.Random(seed + 1)
    for x in range(16):                                   # bark furrows, vertical
        if rnd.random() < 0.45:
            for y in range(16):
                if rnd.random() < 0.7:
                    img.putpixel((x, y), shade(BARK, 0.7 + rnd.uniform(-0.05, 0.05)) + (255,))
    for y in (4, 11):                                     # two iron straps nailed round the post
        for x in range(16):
            img.putpixel((x, y), shade(IRON, 1 + (x % 4) * 0.03) + (255,))
    return img


def timber_end(seed=503):
    img = fill(WOOD, seed, 0.05)
    for r, f in ((7, 0.78), (5, 0.9), (3, 0.78), (1, 0.95)):   # growth rings
        for y in range(16):
            for x in range(16):
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                if r - 0.6 <= d <= r + 0.4:
                    img.putpixel((x, y), shade(WOOD, f) + (255,))
    for x in range(16):
        for y in (0, 15):
            img.putpixel((x, y), shade(BARK, 1.0) + (255,))
        for y in range(16):
            if x in (0, 15):
                img.putpixel((x, y), shade(BARK, 1.0) + (255,))
    return img


def beam_side(seed=511):
    img = fill(PLANK, seed, 0.05)
    rnd = random.Random(seed + 1)
    for y in range(16):                                   # lengthwise grain
        for x in range(16):
            if y % 4 == 0 and rnd.random() < 0.8:
                img.putpixel((x, y), shade(PLANK, 0.8) + (255,))
    for y in (3, 12):                                     # bolts
        put(img, [(2, y), (13, y)], (60, 60, 64))
    return img


def beam_end(seed=513):
    img = fill(PLANK, seed, 0.05)
    for i in range(16):
        for j in (0, 15):
            img.putpixel((i, j), shade(PLANK, 0.7) + (255,))
            img.putpixel((j, i), shade(PLANK, 0.7) + (255,))
    for x in range(3, 13):
        img.putpixel((x, 7), shade(PLANK, 0.85) + (255,))
        img.putpixel((x, 9), shade(PLANK, 0.85) + (255,))
    return img


def planking_tex(seed=521):
    img = fill(PLANK, seed, 0.06)
    rnd = random.Random(seed + 1)
    for y in (0, 5, 10, 15):                              # board joints
        for x in range(16):
            img.putpixel((x, y), shade(PLANK, 0.62) + (255,))
    for x in range(16):
        for y in range(16):
            if y % 5 != 0 and rnd.random() < 0.12:
                img.putpixel((x, y), shade(PLANK, 0.82) + (255,))
    for y in (2, 7, 12):                                  # nails
        put(img, [(1, y), (14, y)], (52, 52, 56))
    return img


def cribbing_tex(seed=531):
    img = fill(shade(BARK, 0.7), seed, 0.06)
    for y0 in (0, 8):                                     # stacked log ends: two courses of 2x2 squares
        for x0 in (0, 8):
            for dy in range(1, 7):
                for dx in range(1, 7):
                    d = ((dx - 3.5) ** 2 + (dy - 3.5) ** 2) ** 0.5
                    img.putpixel((x0 + dx, y0 + dy), shade(WOOD, 0.75 if int(d) % 2 else 1.0) + (255,))
    return img


def brace_tex(seed=541):
    img = planking_tex(seed)
    for i in range(16):                                   # the diagonal brace, both ways
        for t in (-1, 0, 1):
            for x, y in ((i, i + t), (15 - i, i + t)):
                if 0 <= y < 16:
                    img.putpixel((x, y), shade(WOOD, 1.0 - 0.1 * abs(t)) + (255,))
    return img


def lamp_metal():
    img = fill(IRON, 551, 0.08)
    for y in (0, 15):
        for x in range(16):
            img.putpixel((x, y), shade(IRON, 0.7) + (255,))
    put(img, [(2, 2), (13, 2), (2, 13), (13, 13)], (186, 188, 196))
    return img


def lamp_gauze(lit):
    """Wire gauze over a glass chimney: grey wires with open cells (the flame shows through)."""
    img = canvas()
    glass = (255, 230, 150) if lit else (210, 226, 235)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), glass + (90 if lit else 60,))
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                img.putpixel((x, y), (88, 90, 96, 255))
    return img


def lamp_flame():
    img = canvas()
    for y in range(16):
        w = max(0, 3 - abs(y - 9) // 2) if y > 3 else 0
        for x in range(8 - w, 8 + w):
            img.putpixel((x, y), (255, 214, 90, 255) if abs(x - 7.5) < 1.5 else (240, 140, 40, 255))
    return img


def quarry_side(seed=561):
    img = fill((150, 70, 52), seed, 0.06)
    for y in (0, 15):
        for x in range(16):
            img.putpixel((x, y), (80, 40, 30, 255))
    for y in (5, 10):                                     # two paper-wrapped bands
        for x in range(16):
            img.putpixel((x, y), (206, 190, 150, 255))
    return img


def quarry_front(seed=563):
    img = fill((86, 44, 36), seed, 0.05)
    for y in range(5, 11):                                # the bore: a dark hole with a fuse stub
        for x in range(5, 11):
            img.putpixel((x, y), (24, 20, 20, 255))
    put(img, [(8, 4), (8, 3), (9, 2), (10, 2)], (220, 210, 170))
    put(img, [(10, 1)], (255, 190, 60))
    return img


def quarry_back(seed=565):
    return fill((120, 56, 44), seed, 0.05)


def black_powder_item():
    img = canvas()
    rnd = random.Random(571)
    rows = {7: (5, 10), 8: (4, 11), 9: (3, 12), 10: (3, 12), 11: (4, 11), 12: (5, 10)}
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            img.putpixel((x, y), shade((46, 46, 50), 1 + rnd.uniform(-0.25, 0.3)) + (255,))
    put(img, [(6, 6), (9, 6), (7, 5)], (70, 70, 76))
    return img


def sounder_item():
    img = canvas()
    for i in range(11):                                   # a diagonal rod
        put(img, [(3 + i, 12 - i)], (170, 172, 178))
        put(img, [(3 + i, 13 - i)], (120, 122, 128))
    put(img, [(11, 3), (12, 2), (13, 1), (12, 3), (13, 2)], (220, 190, 80))   # the tuned tip
    put(img, [(2, 13), (3, 14), (2, 14), (1, 14)], (112, 80, 48))             # the handle
    return img


def headlamp_item():
    img = canvas()
    cap = (112, 78, 48)
    for y in range(5, 12):                                # a brimmed leather cap seen from the front
        w = {5: 3, 6: 5, 7: 6, 8: 7, 9: 7, 10: 7, 11: 7}[y]
        for x in range(8 - w, 8 + w):
            img.putpixel((x, y), shade(cap, 0.85 + 0.05 * (y % 3)) + (255,))
    rect(img, 2, 12, 13, 12, shade(cap, 0.7))
    rect(img, 6, 6, 9, 9, (92, 94, 100))                  # the lamp housing
    rect(img, 7, 7, 8, 8, (255, 224, 120))                # the lens
    put(img, [(5, 5), (10, 5)], (150, 152, 158))
    return img


def textures():
    save("block/frontier2/mine_timber_side", timber_side())
    save("block/frontier2/mine_timber_end", timber_end())
    save("block/frontier2/mine_timber_beam_side", beam_side())
    save("block/frontier2/mine_timber_beam_end", beam_end())
    save("block/frontier2/mine_timber_planking", planking_tex())
    save("block/frontier2/mine_timber_cribbing", cribbing_tex())
    save("block/frontier2/mine_timber_brace", brace_tex())
    save("block/frontier2/safety_lamp_metal", lamp_metal())
    save("block/frontier2/safety_lamp_gauze", lamp_gauze(False))
    save("block/frontier2/safety_lamp_gauze_lit", lamp_gauze(True))
    save("block/frontier2/safety_lamp_flame", lamp_flame())
    save("block/frontier2/quarry_charge_side", quarry_side())
    save("block/frontier2/quarry_charge_front", quarry_front())
    save("block/frontier2/quarry_charge_back", quarry_back())
    save("item/frontier2/black_powder", black_powder_item())
    save("item/frontier2/ore_sounder", sounder_item())
    save("item/frontier2/miners_headlamp", headlamp_item())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/frontier2/" + i)}})


def faces(tex, *only):
    return {f: {"texture": tex} for f in only or ("north", "east", "south", "west", "up", "down")}


def box_el(lo, hi, tex, only=None):
    return {"from": lo, "to": hi, "faces": faces(tex, *(only or ()))}


def lamp_model(lit):
    els = [box_el([5, 0, 5], [11, 2, 11], "#metal"),
           box_el([5, 2, 5], [11, 10, 11], "#gauze"),
           box_el([5, 10, 5], [11, 12, 11], "#metal"),
           box_el([7, 12, 7], [9, 13, 9], "#metal")]
    if lit:
        els.insert(1, {"from": [7, 2, 7], "to": [9, 8, 9], "faces": {
            "north": {"texture": "#flame"}, "south": {"texture": "#flame"}, "east": {"texture": "#flame"}, "west": {"texture": "#flame"}}})
    tex = {"metal": mod("block/frontier2/safety_lamp_metal"), "flame": mod("block/frontier2/safety_lamp_flame"),
           "gauze": mod("block/frontier2/safety_lamp_gauze_lit" if lit else "block/frontier2/safety_lamp_gauze"),
           "particle": mod("block/frontier2/safety_lamp_metal")}
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": tex, "elements": els}


def block_assets():
    dec.model("block/safety_lamp", lamp_model(False))
    dec.model("block/safety_lamp_lit", lamp_model(True))
    dec.blockstate("safety_lamp", {"variants": {"lit=false": {"model": dec.mdl("safety_lamp")}, "lit=true": {"model": dec.mdl("safety_lamp_lit")}}})
    dec.item_model("safety_lamp", dec.mdl("safety_lamp"))
    write_json(MODID_DATA / "loot_table/blocks/safety_lamp.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": mod("safety_lamp"), "functions": [
            {"function": "minecraft:copy_components", "source": "block_entity", "include": [mod("fluid_content")]}]}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

    for name, side, end in (("mine_timber", "mine_timber_side", "mine_timber_end"),
                            ("mine_timber_beam", "mine_timber_beam_side", "mine_timber_beam_end")):
        t = {"end": mod("block/frontier2/" + end), "side": mod("block/frontier2/" + side)}
        dec.model("block/" + name, {"parent": "minecraft:block/cube_column", "textures": t})
        dec.model("block/%s_horizontal" % name, {"parent": "minecraft:block/cube_column_horizontal", "textures": t})
        dec.blockstate(name, {"variants": {"axis=y": {"model": dec.mdl(name)},
                                           "axis=z": {"model": dec.mdl(name + "_horizontal"), "x": 90},
                                           "axis=x": {"model": dec.mdl(name + "_horizontal"), "x": 90, "y": 90}}})
        dec.item_model(name, dec.mdl(name))
        dec.loot(name)
    for name in ("mine_timber_planking", "mine_timber_cribbing", "mine_timber_brace"):
        dec.model("block/" + name, {"parent": "minecraft:block/cube_all", "textures": {"all": mod("block/frontier2/" + name)}})
        dec.blockstate(name, {"variants": {"": {"model": dec.mdl(name)}}})
        dec.item_model(name, dec.mdl(name))
        dec.loot(name)
    tex = mod("block/frontier2/mine_timber_planking")
    t = {"bottom": tex, "top": tex, "side": tex}
    dec.model("block/mine_timber_stairs", {"parent": "minecraft:block/stairs", "textures": t})
    dec.model("block/mine_timber_stairs_inner", {"parent": "minecraft:block/inner_stairs", "textures": t})
    dec.model("block/mine_timber_stairs_outer", {"parent": "minecraft:block/outer_stairs", "textures": t})
    dec.stairs_blockstate("mine_timber_stairs")
    dec.item_model("mine_timber_stairs", dec.mdl("mine_timber_stairs"))
    dec.loot("mine_timber_stairs")
    dec.model("block/mine_timber_slab", {"parent": "minecraft:block/slab", "textures": t})
    dec.model("block/mine_timber_slab_top", {"parent": "minecraft:block/slab_top", "textures": t})
    dec.blockstate("mine_timber_slab", {"variants": {"type=bottom": {"model": dec.mdl("mine_timber_slab")},
                                                     "type=double": {"model": dec.mdl("mine_timber_planking")},
                                                     "type=top": {"model": dec.mdl("mine_timber_slab_top")}}})
    dec.item_model("mine_timber_slab", dec.mdl("mine_timber_slab"))
    dec.loot("mine_timber_slab", double_slab=True)

    # the Quarry Charge: a crate whose front (the bore) is its +Y face, turned like a barrel (lit = same model)
    qt = {"side": mod("block/frontier2/quarry_charge_side"), "top": mod("block/frontier2/quarry_charge_front"),
          "bottom": mod("block/frontier2/quarry_charge_back"), "particle": mod("block/frontier2/quarry_charge_side")}
    dec.model("block/quarry_charge", {"parent": "minecraft:block/cube_bottom_top", "textures": qt})
    rot = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "east": {"x": 90, "y": 90}, "south": {"x": 90, "y": 180},
           "west": {"x": 90, "y": 270}}
    variants = {}
    for facing, r in rot.items():
        for lit in ("false", "true"):
            variants["facing=%s,lit=%s" % (facing, lit)] = {"model": dec.mdl("quarry_charge"), **r}
    dec.blockstate("quarry_charge", {"variants": variants})
    dec.item_model("quarry_charge", dec.mdl("quarry_charge"))
    dec.loot("quarry_charge")


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def shaped(path, pattern, key, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                                          "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                          "result": result(out, count)})


def shapeless(path, ingredients, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shapeless", "category": "misc",
                                          "ingredients": [item(i) for i in ingredients], "result": result(out, count)})


def recipes():
    shaped("safety_lamp", [" P ", "BLB", " P "], {"P": "#c:plates/iron", "B": "minecraft:iron_bars", "L": "oil_lantern"}, "safety_lamp")
    shaped("miners_headlamp", ["NLN", "SHS"],
           {"N": "#c:nuggets/iron", "L": "oil_lantern", "S": "leather_strap", "H": "hardened_leather_helmet"}, "miners_headlamp")
    shaped("ore_sounder", [" I ", "ACA", " I "], {"I": "#c:ingots/iron", "A": "create:andesite_alloy", "C": "minecraft:compass"}, "ore_sounder")
    shapeless("black_powder", ["mortar_and_pestle", "sulfur", "minecraft:charcoal", "minecraft:bone_meal"], "black_powder",
              POWDER_PER_CRAFT)
    shaped("quarry_charge", ["PBP", "BKB", "PBP"], {"P": "minecraft:paper", "B": "black_powder", "K": "blasting_keg"}, "quarry_charge")

    shaped("mine_timber", ["L", "L"], {"L": "#minecraft:logs"}, "mine_timber", 4)
    shaped("mine_timber_beam", ["TNT"], {"T": "mine_timber", "N": "#c:nuggets/iron"}, "mine_timber_beam", 2)
    shaped("mine_timber_planking", ["PP", "PP"], {"P": "minecraft:spruce_planks"}, "mine_timber_planking", 4)
    shaped("mine_timber_stairs", ["S  ", "SS ", "SSS"], {"S": "mine_timber_planking"}, "mine_timber_stairs", 4)
    shaped("mine_timber_slab", ["SSS"], {"S": "mine_timber_planking"}, "mine_timber_slab", 6)
    shaped("mine_timber_cribbing", ["TT", "TT"], {"T": "mine_timber"}, "mine_timber_cribbing", 2)
    shaped("mine_timber_brace", ["PB", "BP"], {"P": "mine_timber_planking", "B": "mine_timber_beam"}, "mine_timber_brace", 2)


# ---- Tags -------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/frontier2_items.json", [mod(i) for i in ITEMS + BLOCKS])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(x) for x in TIMBER + ["quarry_charge"]])
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod("safety_lamp")])
    for kind, ids in (("stairs", ["mine_timber_stairs"]), ("slabs", ["mine_timber_slab"])):
        append_tag(DATA / ("minecraft/tags/block/%s.json" % kind), [mod(i) for i in ids])
        append_tag(DATA / ("minecraft/tags/item/%s.json" % kind), [mod(i) for i in ids])
    # vanilla's armor tags list vanilla items only: enchanting and trims need the headlamp added
    append_tag(DATA / "minecraft/tags/item/enchantable/head_armor.json", [mod("miners_headlamp")])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("mine_timber", "wood_chipper", "own", ["mine_timber", "mine_timber_beam", "mine_timber_cribbing", "mine_timber_brace"], "task",
     "Prop It Up", "Craft Mine Timber from logs"),
    ("safety_lamp", "lamp_oil", "place", "safety_lamp", "task", "Davy Would Approve", "Place a Safety Lamp and fill it with Lamp Oil"),
    ("miners_headlamp", "hardened_armor", "own", ["miners_headlamp"], "goal", "Lamp on the Brow",
     "Craft a Miner's Headlamp from a Hardened Leather helmet and a lantern"),
    ("ore_sounder", "mine_timber", "own", ["ore_sounder"], "task", "Ringing the Rock", "Craft an Ore Sounder"),
    ("black_powder", "ore_sounder", "own", ["black_powder"], "task", "Grinding Powder", "Grind Black Powder in a Mortar and Pestle"),
    ("quarry_charge", "black_powder", "place", "quarry_charge", "goal", "Fire in the Hole", "Place a Quarry Charge against the rock"),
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
    for k, v in {"black_powder": "Black Powder", "ore_sounder": "Ore Sounder", "miners_headlamp": "Miner's Headlamp"}.items():
        L[I + k] = v
    for k, v in {"safety_lamp": "Safety Lamp", "quarry_charge": "Quarry Charge", "mine_timber": "Mine Timber",
                 "mine_timber_beam": "Mine Timber Beam", "mine_timber_planking": "Mine Timber Planking",
                 "mine_timber_stairs": "Mine Timber Stairs", "mine_timber_slab": "Mine Timber Slab",
                 "mine_timber_cribbing": "Mine Timber Cribbing", "mine_timber_brace": "Mine Timber Brace"}.items():
        L[B + k] = v

    minutes = LAMP_CAPACITY * LAMP_TICKS_PER_MB // 20 // 60
    tip(B + "safety_lamp", "A wire-gauze lamp that burns _Lamp Oil_ from a %s mB tank and gives full light while it has oil (%d minutes a bucket)." %
        (format(LAMP_CAPACITY, ","), minutes),
        ["Right-clicked with a Lamp Oil bucket", "Comparator, goggles", "Broken"],
        ["Fills from the bucket. A Spout, pipe or funnel fills it too.",
         "Gives a _redstone signal_ from its oil level (0 to 15). Goggles show the oil left.",
         "The oil stays _on the item_ and burns on when the lamp is placed again."])
    L["tooltip.createevenmorerecipes.safety_lamp.contents"] = "Lamp Oil: %s / %s mB"
    L["tooltip.createevenmorerecipes.safety_lamp.empty"] = "Empty (%s mB)"
    tip(I + "miners_headlamp", "A Hardened Leather cap with a lamp on the brow. Worn in the dark it burns _%d mB_ of Lamp Oil a second and "
        "gives Night Vision." % HEAD_DRAIN,
        ["Worn in the dark (light under %d)" % HEAD_DARK, "Right-clicked with a Lamp Oil bucket"],
        ["Burns oil and keeps Night Vision on. In the light it burns nothing.",
         "Tops the tank up by a bucket (worn, or the lamp in your other hand). A Spout fills it too."])
    L["tooltip.createevenmorerecipes.miners_headlamp.contents"] = "Lamp Oil: %s / %s mB"
    L["tooltip.createevenmorerecipes.miners_headlamp.empty"] = "Empty (%s mB)"
    tip(I + "ore_sounder", "A tuned rod that rings against ore: tells how rich the rock is within %d blocks and which way most of it lies." %
        SOUNDER_RADIUS,
        ["Right-clicked"], ["Counts the ore blocks around you (it needs loaded chunks), shows the richness and direction on the action bar "
                            "and wears the rod. Then it rests %d seconds." % (SOUNDER_COOLDOWN // 20)])
    tip(I + "black_powder", "Sulfur, charcoal and bone meal ground in a Mortar and Pestle. It packs a Quarry Charge.")
    tip(B + "quarry_charge", "A Blasting Keg that bores. Set it against rock and light the fuse: it blasts a %dx%d shaft %d blocks deep." %
        (QUARRY_WIDTH, QUARRY_WIDTH, QUARRY_DEPTH),
        ["Placed against a block", "Lit"],
        ["It points _into_ the block it was set on. Lit with Flint and Steel, a Fuse Cord or a redstone signal, like the Blasting Keg.",
         "Breaks plain blocks up to the hardness of deepslate ore (not obsidian, no containers or machines) and drops what they normally "
         "drop. It hurts anyone within %s blocks." % "3.5"])
    for b, summary in (("mine_timber", "A rough post strapped with iron, for shoring up a shaft."),
                       ("mine_timber_beam", "A squared beam, bolted. For roofs and crossties."),
                       ("mine_timber_planking", "Rough boards nailed for lagging and shaft walls."),
                       ("mine_timber_cribbing", "Stacked log ends, the cribbing that holds a roof."),
                       ("mine_timber_brace", "Planking with a cross brace.")):
        tip(B + b, summary)
    tip(B + "mine_timber_stairs", "Stairs of mine timber planking.")
    tip(B + "mine_timber_slab", "A slab of mine timber planking.")

    L["createevenmorerecipes.frontier2.sounder.none"] = "The rock rings dull: no ore within %s blocks"
    L["createevenmorerecipes.frontier2.sounder.read"] = "The rock rings %s: %s ore, mostly %s"
    L["createevenmorerecipes.frontier2.sounder.unloaded"] = "The rock around you is not loaded yet"
    for k, v in (("trace", "faintly"), ("sparse", "thinly"), ("moderate", "richly"), ("rich", "loud and clear")):
        L["createevenmorerecipes.frontier2.sounder." + k] = v
    for d, v in (("down", "below"), ("up", "above"), ("north", "north"), ("south", "south"), ("east", "east"), ("west", "west")):
        L["createevenmorerecipes.frontier2.sounder.dir." + d] = v

    K = "createevenmorerecipes.info.frontier2."
    L[K + "mine_timber"] = ("Mine Timber: 2 logs make 4 posts; 2 posts and an Iron Nugget make 2 beams; planking from Spruce Planks (4), stairs, slabs, "
                            "cribbing (4 posts make 2) and braces. All burn slowly.")
    L[K + "safety_lamp"] = ("Holds %s mB of Lamp Oil and is lit while it has some, burning 1 mB every %d ticks (a bucket lasts %d minutes). Fill it with a bucket, "
                            "a Spout or a pipe; it keeps its oil when broken and gives a comparator signal." %
                            (format(LAMP_CAPACITY, ","), LAMP_TICKS_PER_MB, minutes))
    L[K + "miners_headlamp"] = ("Worn, it burns %d mB of Lamp Oil a second whenever the light at your head is under %d, and keeps Night Vision on. Its "
                                "%s mB tank fills with a Lamp Oil bucket (right-click) or a Spout." % (HEAD_DRAIN, HEAD_DARK, format(HEAD_CAPACITY, ",")))
    L[K + "ore_sounder"] = ("Right-click to count the ore blocks within %d blocks and read the richness (none, faint up to %d, thin up to %d, rich up to %d, loud "
                            "above) and the main direction. %d uses, a %d-second rest between scans. The Surveyor's Transit measures distance instead." %
                            (SOUNDER_RADIUS, SOUNDER_SPARSE[0], SOUNDER_SPARSE[1], SOUNDER_SPARSE[2], SOUNDER_DURABILITY, SOUNDER_COOLDOWN // 20))
    L[K + "black_powder"] = "Ground from a Mortar and Pestle, Sulfur, Charcoal and Bone Meal (%d Black Powder). Four go round a Blasting Keg in a Quarry Charge." % POWDER_PER_CRAFT
    L[K + "quarry_charge"] = ("A Blasting Keg ringed with 4 Black Powder and 4 Paper. Set it against rock: it bores a %dx%d shaft %d deep, breaking blocks up to "
                              "hardness %s and leaving containers and machines alone. Normal drops only." % (QUARRY_WIDTH, QUARRY_WIDTH, QUARRY_DEPTH, QUARRY_HARDNESS))
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    item_models()
    block_assets()
    recipes()
    tags()
    write_lang(lang())
    print("frontier2 chat 5: mining assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
