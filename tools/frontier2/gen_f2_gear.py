#!/usr/bin/env python3
"""Frontier + Workshop expansion, chat 3 (gear and fletching): the Waterskin, Satchel and Quiver, the Fletcher's Bench with the Copper,
Galvanized and Calloy arrows, and the Galvanized Iron and Brass tool and armor sets. Writes textures (Pillow, seeded; tools, armor and
arrows are vanilla art recoloured from the client jar), models, blockstates, loot, every recipe, tags, lang and the advancements of the
chat. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/frontier2/gen_f2_gear.py   (after gen_f2_core.py, gen_f2_fibre.py and gen_f2_textile.py: it
appends to `frontier2_items`, which gen_f2_fibre.py writes)
Numbers below are quoted in lang, JEI and the guide and mirrored by `frontier2/gear/Gear.java` and `WaterskinItem.java`: change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from f2_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, item, mod, processing,  # noqa: E402
                       recipe, result, write_lang)
import gen_tanning as tan  # noqa: E402
from workshop_common import box, minecraft_texture, ramp_colour  # noqa: E402

from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
WATERSKIN_CAPACITY, WATERSKIN_SIP = 1000, 250       # mB; a sip equals a bottle (Fluids2Drinks.SERVING)
SATCHEL_SLOTS, QUIVER_SLOTS = 18, 9
ARROW_DAMAGE = {"copper_arrow": 2.5, "galvanized_arrow": 3.0, "calloy_arrow": 3.5}  # vanilla arrows 2.0
# Fletching recipes: id -> (inputs [(item, count)], arrows, ticks)
FLETCH = {
    "arrow": ([("minecraft:flint", 1), ("minecraft:stick", 1), ("minecraft:feather", 1)], 6, 60),
    "copper_arrow": ([("#c:nuggets/copper", 2), ("minecraft:stick", 1), ("minecraft:feather", 1)], 4, 80),
    "galvanized_arrow": ([("#%s:gated/plates/galvanized_iron" % MOD, 1), ("minecraft:stick", 2), ("minecraft:feather", 2)], 8, 100),
    "calloy_arrow": ([("#%s:gated/nuggets/calloy" % MOD, 2), ("minecraft:stick", 1), ("minecraft:feather", 1)], 4, 100),
}
# Cobbler recipes: id -> (inputs [(item, count)], ticks)
COBBLE = {
    "waterskin": ([("minecraft:leather", 3), ("leather_strap", 1), ("tarred_rope", 1)], 100),
    "satchel": ([("minecraft:leather", 4), ("leather_strap", 2), ("leather_belt", 1), ("linen_cloth", 1)], 200),
    "quiver": ([("minecraft:leather", 3), ("leather_strap", 1), ("leather_belt", 1), ("wool_cloth", 1)], 160),
}
# metal sets: id -> dict(material tag, name, tool stats, armor stats)
SETS = {
    "galvanized_iron": dict(name="Galvanized", mat="#%s:gated/plates/galvanized_iron" % MOD, mat_name="Galvanized Iron Sheets",
                            uses=300, speed=6.0, damage=2.0, ench=10, level="iron", armor=(2, 6, 5, 2), body=5, factor=17, aench=9,
                            ramp=[(0.0, (0x3C, 0x48, 0x56)), (0.4, (0x6E, 0x7C, 0x8A)), (0.75, (0xA3, 0xB1, 0xBD)), (1.0, (0xD8, 0xE1, 0xE8))]),
    "brass": dict(name="Brass", mat="#c:ingots/brass", mat_name="Brass Ingots",
                  uses=160, speed=8.0, damage=1.5, ench=20, level="stone", armor=(1, 3, 4, 2), body=4, factor=12, aench=20,
                  ramp=[(0.0, (0x6B, 0x45, 0x12)), (0.4, (0xB0, 0x7D, 0x22)), (0.75, (0xDD, 0xB0, 0x3C)), (1.0, (0xF8, 0xE0, 0x7A))]),
}
ARMOR_ORDER = ("boots", "leggings", "chestplate", "helmet")   # the tuple order of SETS[..]["armor"]
COPPER_RAMP = [(0.0, (0x6B, 0x2E, 0x1A)), (0.45, (0xB0, 0x59, 0x2F)), (0.8, (0xD9, 0x84, 0x50)), (1.0, (0xF2, 0xB0, 0x7C))]
GALV_RAMP = SETS["galvanized_iron"]["ramp"]
CALLOY_RAMP = [(0.0, (0x2E, 0x31, 0x3A)), (0.45, (0x58, 0x5E, 0x6B)), (0.8, (0x86, 0x8E, 0x9C)), (1.0, (0xB4, 0xBC, 0xC8))]
ARROW_RAMPS = {"copper_arrow": COPPER_RAMP, "galvanized_arrow": GALV_RAMP, "calloy_arrow": CALLOY_RAMP}

TOOLS = ["sword", "pickaxe", "axe", "shovel", "hoe"]
ARMOR = ["helmet", "chestplate", "leggings", "boots"]
ITEMS = ["waterskin", "satchel", "quiver"] + list(ARROW_DAMAGE)
SET_ITEMS = ["%s_%s" % (s, t) for s in SETS for t in TOOLS + ARMOR]
ARMOR_ITEMS = ["%s_%s" % (s, a) for s in SETS for a in ARMOR]
MACHINES = ["fletchers_bench"]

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


def metal_recolour(img, ramp, region=None):
    """Recolours the grey (metal) pixels of vanilla art onto `ramp`, keeping wood, leather and feathers; luminance stretched over the metal."""
    img = img.convert("RGBA")
    px = img.load()
    metal = [(x, y) for y in range(img.height) for x in range(img.width)
             if px[x, y][3] > 0 and max(px[x, y][:3]) - min(px[x, y][:3]) <= 20 and (region is None or region(x, y))]
    lums = [0.299 * px[x, y][0] + 0.587 * px[x, y][1] + 0.114 * px[x, y][2] for x, y in metal]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = img.copy()
    op = out.load()
    for (x, y), lum in zip(metal, lums):
        op[x, y] = ramp_colour(ramp, (lum - lo) / span) + (px[x, y][3],)
    return out


def waterskin_item():
    img = canvas()
    widths = [2, 3, 4, 4, 4, 4, 4, 3, 3, 2]
    for n, w in enumerate(widths):
        y = 5 + n
        for x in range(8 - w, 8 + w):
            f = 1.12 if x < 8 - w + 2 else (0.82 if x >= 8 + w - 2 else 1.0)
            img.putpixel((x, y), shade((150, 96, 54), f + (0.05 if n % 3 == 0 else 0.0)) + (255,))
    for y in range(6, 14, 2):                       # the stitched seam
        img.putpixel((8, y), (224, 196, 150, 255))
    for x, y in ((7, 3), (8, 3), (7, 4), (8, 4)):    # neck
        img.putpixel((x, y), (96, 62, 34, 255))
    for x, y in ((7, 1), (8, 1), (7, 2), (8, 2)):    # cork
        img.putpixel((x, y), shade((206, 170, 118), 1.0 if x == 7 else 0.86) + (255,))
    for x, y in ((5, 3), (4, 4), (4, 5), (5, 6)):    # strap loop
        img.putpixel((x, y), (60, 38, 22, 255))
    return img


def satchel_item():
    img = canvas()
    for y in range(6, 14):
        for x in range(3, 13):
            f = 1.0 + (0.1 if y == 6 else -0.12 if y == 13 else 0.0) + (0.05 if x == 3 else -0.06 if x == 12 else 0.0)
            img.putpixel((x, y), shade((142, 90, 50), f) + (255,))
    for y in range(6, 10):                           # flap
        for x in range(3, 13):
            img.putpixel((x, y), shade((112, 70, 38), 1.0 + (-0.12 if y == 9 else 0.0)) + (255,))
    for x, y in ((7, 8), (8, 8), (7, 9), (8, 9)):    # buckle
        img.putpixel((x, y), (222, 182, 70, 255))
    for x, y in ((4, 5), (5, 4), (5, 3), (6, 2), (7, 2), (8, 2), (9, 2), (10, 3), (10, 4), (11, 5)):  # shoulder strap
        img.putpixel((x, y), (66, 42, 24, 255))
    for y in (11, 12):
        for x in (4, 6, 8, 10):                      # stitches
            img.putpixel((x, y), (226, 198, 152, 255)) if (x + y) % 2 == 0 else None
    return img


def quiver_item():
    img = canvas()
    for i in range(9):                               # a slanted tube, bottom left to upper right
        x, y = 3 + i, 14 - i
        for dx in range(3):
            xx, yy = x + dx, y
            if 0 <= xx < 16 and 0 <= yy < 16:
                img.putpixel((xx, yy), shade((138, 88, 48), 1.1 if dx == 0 else 0.84 if dx == 2 else 1.0) + (255,))
        if 0 <= y - 1 < 16 and x + 3 < 16:
            img.putpixel((x + 3, y - 1), shade((138, 88, 48), 0.7) + (255,)) if i not in (0, 8) else None
    for x, y in ((9, 5), (10, 4), (11, 3), (12, 2)):  # the mouth, dark
        img.putpixel((x, y), (46, 28, 16, 255))
    for x, y in ((10, 3), (11, 2), (12, 1), (11, 4), (12, 3), (13, 2)):  # feathers sticking out
        img.putpixel((x, y), (236, 232, 222, 255) if (x + y) % 2 else (178, 52, 44, 255))
    for x, y in ((5, 11), (7, 9)):                   # bands
        img.putpixel((x, y), (214, 180, 120, 255))
        img.putpixel((x + 1, y), (214, 180, 120, 255))
    return img


def textures():
    save("item/frontier2/waterskin", waterskin_item())
    save("item/frontier2/satchel", satchel_item())
    save("item/frontier2/quiver", quiver_item())
    for arrow, ramp in ARROW_RAMPS.items():
        save("item/frontier2/" + arrow, metal_recolour(minecraft_texture("item/arrow"), ramp, region=lambda x, y: y <= 6))
    for sid, s in SETS.items():
        for tool in TOOLS:
            save("item/frontier2/%s_%s" % (sid, tool), metal_recolour(minecraft_texture("item/iron_" + tool), s["ramp"]))
        for piece in ARMOR:
            save("item/frontier2/%s_%s" % (sid, piece), metal_recolour(minecraft_texture("item/iron_" + piece), s["ramp"]))
        for n in (1, 2):
            out = TEX / ("models/armor/%s_layer_%d.png" % (sid, n))
            out.parent.mkdir(parents=True, exist_ok=True)
            metal_recolour(minecraft_texture("models/armor/iron_layer_%d" % n), s["ramp"]).save(out)


# ---- Models ----------------------------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS + ARMOR_ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/frontier2/" + i)}})
    for sid in SETS:
        for tool in TOOLS:
            asset("models/item/%s_%s.json" % (sid, tool),
                  {"parent": "minecraft:item/handheld", "textures": {"layer0": mod("item/frontier2/%s_%s" % (sid, tool))}})


FLETCHER_TEXTURES = {
    "casing": "create:block/andesite_casing", "wood": "minecraft:block/oak_planks", "log": "minecraft:block/stripped_oak_log",
    "feather": "minecraft:block/white_wool", "iron": "minecraft:block/iron_block", "axis": "create:block/axis",
    "axis_top": "create:block/axis_top", "particle": "minecraft:block/oak_planks",
}


def fletcher_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([1, 3, 2], [3, 9, 4], "#wood", name="leg_a"),
        box([13, 3, 2], [15, 9, 4], "#wood", name="leg_b"),
        box([1, 3, 12], [3, 9, 14], "#wood", name="leg_c"),
        box([13, 3, 12], [15, 9, 14], "#wood", name="leg_d"),
        box([0, 9, 1], [16, 11, 15], "#wood", name="top"),
        box([1, 11, 11], [7, 14, 15], "#feather", name="feather_bin"),
        box([1, 11, 11], [7, 12, 15], "#log", name="bin_floor"),
        box([9, 11, 12], [15, 12, 13], "#log", name="shaft_a"),
        box([9, 12.5, 12], [15, 13.5, 13], "#log", name="shaft_b"),
        box([9, 14, 12], [15, 15, 13], "#log", name="shaft_c"),
        box([2, 11, 3], [3, 15, 4], "#iron", name="clamp"),
    ]


def fletcher_part():
    return [
        tan.shaft([6, 3, 6], [10, 11, 10]),
        box([3, 11, 7.5], [13, 12, 8.5], "#iron", name="disc_x"),
        box([7.5, 11, 3], [8.5, 12, 13], "#iron", name="disc_z"),
        box([6, 11.2, 6], [10, 11.8, 10], "#feather", name="disc_hub"),
    ]


def machines():
    tan.machine("fletchers_bench", FLETCHER_TEXTURES, fletcher_frame(), ("casing", "wood", "log", "feather", "iron"),
                "wheel", fletcher_part(), ("axis", "axis_top", "iron", "feather"))
    for m in MACHINES:
        tan.loot_table(m)
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES])


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def entries(inputs):
    out = []
    for i, n in inputs:
        out += [item(i) for _ in range(n)]
    return out


def shaped(path, pattern, key, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern,
                                          "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                          "result": result(out, count)})


TOOL_PATTERNS = {
    "sword": ["M", "M", "S"], "pickaxe": ["MMM", " S ", " S "], "axe": ["MM", "MS", " S"], "shovel": ["M", "S", "S"], "hoe": ["MM", " S", " S"],
    "helmet": ["MMM", "M M"], "chestplate": ["M M", "MMM", "MMM"], "leggings": ["MMM", "M M", "M M"], "boots": ["M M", "M M"],
}


def recipes():
    shaped("fletchers_bench", ["FMF", "SCS", "P P"], {"F": "minecraft:feather", "M": "andesite_mechanism", "S": "create:shaft",
                                                       "C": "create:andesite_casing", "P": "#c:plates/iron"}, "fletchers_bench")
    for rid, (inputs, count, ticks) in FLETCH.items():
        out = "minecraft:arrow" if rid == "arrow" else rid
        processing(mod("fletching"), "fletching/frontier2/" + rid, entries(inputs), [result(out, count)], ticks)
    for rid, (inputs, ticks) in COBBLE.items():
        processing(mod("cobbling"), "cobbling/frontier2/" + rid, entries(inputs), [result(rid)], ticks)
    for sid, s in SETS.items():
        for piece, pattern in TOOL_PATTERNS.items():
            shaped("%s_%s" % (sid, piece), pattern, {"M": s["mat"], "S": "minecraft:stick"}, "%s_%s" % (sid, piece))


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    allitems = ITEMS + SET_ITEMS + MACHINES
    append_tag(MODID_DATA / "tags/item/frontier2_items.json", [mod(i) for i in allitems])
    append_tag(DATA / "minecraft/tags/item/arrows.json", [mod(a) for a in ARROW_DAMAGE])
    # vanilla's tool and armor tags list vanilla items only: enchanting, trims and tool abilities need ours (Calloy's were never tagged)
    sets = list(SETS) + ["calloy"]
    for tool, tag in (("sword", "swords"), ("pickaxe", "pickaxes"), ("axe", "axes"), ("shovel", "shovels"), ("hoe", "hoes")):
        append_tag(DATA / ("minecraft/tags/item/%s.json" % tag), [mod("%s_%s" % (s, tool)) for s in sets])
    for slot, piece in (("head", "helmet"), ("chest", "chestplate"), ("leg", "leggings"), ("foot", "boots")):
        append_tag(DATA / ("minecraft/tags/item/enchantable/%s_armor.json" % slot), [mod("%s_%s" % (s, piece)) for s in sets])
    append_tag(DATA / "minecraft/tags/item/trimmable_armor.json", [mod("%s_%s" % (s, a)) for s in sets for a in ARMOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("waterskin", "leather_goods", "own", ["waterskin"], "task", "Wet Your Whistle", "Stitch a Waterskin at the Cobbler's Bench"),
    ("satchel", "leather_goods", "own", ["satchel"], "task", "Pack Mule", "Stitch a Satchel at the Cobbler's Bench"),
    ("fletchers_bench", "cobbler_bench", "place", "fletchers_bench", "task", "Straight Shooter", "Place a Fletcher's Bench"),
    ("quiver", "fletchers_bench", "own", ["quiver"], "task", "Quick Draw", "Stitch a Quiver at the Cobbler's Bench"),
    ("metal_arrow", "fletchers_bench", "own", list(ARROW_DAMAGE), "task", "Pointed Remarks",
     "Fletch a Copper, Galvanized or Calloy Arrow"),
    ("galvanized_gear", "metal_arrow", "own", ["galvanized_iron_pickaxe", "galvanized_iron_sword", "galvanized_iron_axe"], "task",
     "Rust Never Sleeps", "Craft a Galvanized Iron tool"),
    ("galvanized_armor", "galvanized_gear", "own", ["galvanized_iron_" + a for a in ARMOR], "goal", "Zinc Plated",
     "Craft a piece of Galvanized Iron armor"),
    ("brass_gear", "metal_arrow", "own", ["brass_pickaxe", "brass_sword", "brass_axe"], "task", "All That Glitters",
     "Craft a Brass tool"),
    ("brass_armor", "brass_gear", "own", ["brass_" + a for a in ARMOR], "goal", "Gilded Guard", "Craft a piece of Brass armor"),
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
    names = {"waterskin": "Waterskin", "satchel": "Satchel", "quiver": "Quiver", "copper_arrow": "Copper Arrow",
             "galvanized_arrow": "Galvanized Arrow", "calloy_arrow": "Calloy Arrow"}
    piece_names = {"sword": "Sword", "pickaxe": "Pickaxe", "axe": "Axe", "shovel": "Shovel", "hoe": "Hoe", "helmet": "Helmet",
                   "chestplate": "Chestplate", "leggings": "Leggings", "boots": "Boots"}
    for k, v in names.items():
        L[I + k] = v
    L[B + "fletchers_bench"] = "Fletcher's Bench"
    for sid, s in SETS.items():
        for piece, pname in piece_names.items():
            L[I + "%s_%s" % (sid, piece)] = "%s %s" % (s["name"], pname)

    L["createevenmorerecipes.metal_arrow.damage"] = "Base damage %s (vanilla arrows 2.0)"
    L["createevenmorerecipes.waterskin.empty"] = "Empty (holds %s mB)"
    L["createevenmorerecipes.waterskin.contents"] = "%s: %s / %s mB"
    L["createevenmorerecipes.quiver.contents"] = "%s arrows in %s slots"
    L["createevenmorerecipes.satchel.contents"] = "%s of %s slots used"

    tip(I + "waterskin", "A leather flask for drinks: _%d mB_, one _%d mB_ sip per drink (a bottle's worth). Fills from a Water source, a Spout, a "
        "Beverage Tap or any fluid container, and holds Water, Milk, Honey and every bottled drink." % (WATERSKIN_CAPACITY, WATERSKIN_SIP),
        ["When used on a Water source", "When used in the air"],
        ["Fills an empty skin with %d mB of Water and takes the source." % WATERSKIN_CAPACITY,
         "Drinks one sip: Water puts you out, Milk clears all effects, Honey cures Poison, other drinks do what their bottle does."])
    tip(I + "satchel", "A shoulder bag with _%d slots_. Use it to open it; it holds anything except other pouches and shulker boxes." % SATCHEL_SLOTS)
    tip(I + "quiver", "A quiver with _%d slots_ for arrows. Use it to open it. While it is anywhere in your inventory, bows and crossbows draw "
        "from it when you carry no loose arrow." % QUIVER_SLOTS)
    for a, dmg in ARROW_DAMAGE.items():
        tip(I + a, "An arrow with a %s head; base damage %s, vanilla arrows do 2.0. Never infinite: Infinity does not save it." %
            (a.split("_")[0].title(), dmg))
    tip(B + "fletchers_bench", "Binds heads, shafts and feathers into _arrows_: %d at a time, more than the crafting grid." % 4,
        ["When powered from below", "When its output is full"],
        ["Fletches what funnels, chutes, belts or arms put in, faster the faster it turns. It has 4 input slots and 9 output slots.",
         "It _stalls_ until there is room."])
    for sid, s in SETS.items():
        for piece in ARMOR:
            pts = s["armor"][ARMOR_ORDER.index(piece)]
            tip(I + "%s_%s" % (sid, piece), "%s armor: %d armor points; durability factor %d (iron 15, gold 7), enchantability %d." %
                (s["name"], pts, s["factor"], s["aench"]))
        for tool in TOOLS:
            tip(I + "%s_%s" % (sid, tool), "%s tools: %d uses, mining speed %s, +%s attack damage, enchantability %d, mine like %s tools." %
                (s["name"], s["uses"], s["speed"], s["damage"], s["ench"], s["level"]))

    L["createevenmorerecipes.recipe.fletching"] = "Fletching"
    K = "createevenmorerecipes.info.frontier2."
    L[K + "fletchers_bench"] = ("The Fletcher's Bench fletches arrows from items fed in: 1 Flint, 1 Stick and 1 Feather make %d Arrows (the table makes 4); "
                                "2 Copper Nuggets make 4 Copper Arrows, 1 Galvanized Iron Sheet makes 8 Galvanized Arrows and 2 Calloy Nuggets "
                                "make 4 Calloy Arrows, each with Sticks and Feathers." % FLETCH["arrow"][1])
    L[K + "waterskin"] = ("A %d mB flask. Fill it from a Water source (right-click), the Spout, a Beverage Tap or a Basin; drink in the air, %d mB a sip. "
                          "Stitched at the Cobbler's Bench from 3 Leather, 1 Leather Strap and 1 Tarred Rope." % (WATERSKIN_CAPACITY, WATERSKIN_SIP))
    L[K + "satchel"] = "%d slots, any item but pouches and shulker boxes. 4 Leather, 2 Leather Straps, 1 Leather Belt and 1 Linen Cloth at the Cobbler's Bench." % SATCHEL_SLOTS
    L[K + "quiver"] = ("%d slots for arrows. Anywhere in your inventory it feeds bows and crossbows when you carry no loose arrow; Infinity and "
                       "creative use none. 3 Leather, 1 Leather Strap, 1 Leather Belt and 1 Wool Cloth at the Cobbler's Bench." % QUIVER_SLOTS)
    L[K + "metal_arrow"] = ("Metal arrows hit harder than vanilla (2.0): Copper %s, Galvanized %s, Calloy %s. The Infinity enchantment never saves them. "
                            "Fletch them at the Fletcher's Bench." % tuple(ARROW_DAMAGE.values()))
    for sid, s in SETS.items():
        L[K + sid.replace("_iron", "") + "_gear"] = (
            "%s tools (%d uses, speed %s, +%s damage, enchantability %d, %s mining level) and armor (boots %d, leggings %d, chestplate %d, helmet %d; "
            "durability factor %d), crafted from %s." % (s["name"], s["uses"], s["speed"], s["damage"], s["ench"], s["level"], *s["armor"],
                                                         s["factor"], s["mat_name"]))
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    item_models()
    machines()
    recipes()
    tags()
    write_lang(lang())
    print("frontier2 chat 3: gear assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
