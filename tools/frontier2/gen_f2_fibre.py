#!/usr/bin/env python3
"""Frontier + Workshop expansion, chat 1 (fibre): Flax and Hemp, the Retting Tank, the Spinning Wheel, the early fluids' recipes,
lang, tags and the advancement tree `frontier2/`. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/frontier2/gen_f2_fibre.py   (run gen_f2_core.py first: it writes the fluids and their lang)

Writes: textures (Pillow, seeded): crop stages, seeds, produce, fibre items, the retting water; models and blockstates of the crops
(`block/frontier2/`), of the two machines (reusing the Tanning Vat frame of `tools/frontier/gen_tanning.py`) and item models; loot
tables; every recipe (crafting, retting, spinning, oil pressing, weaving, mixing, tanning, honey extracting, filling, digesting);
tags (`frontier2_items`, `minecraft:crops`, `maintains_farmland`, mineable, compostables); lang; the advancement tree.
Numbers below are quoted in lang and the guide: change them in both.
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from f2_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, fresult, item,  # noqa: E402
                       mod, processing, recipe, result, write_json, write_lang)
from f2_table import FIBRE_CROPS  # noqa: E402
import gen_tanning as tan  # noqa: E402
from workshop_common import box, write_model  # noqa: E402

from PIL import Image  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
LINSEED_PER_SEED = 60        # mB of Linseed Oil per Flax Seed in the Seed Oil Press
HEMP_OIL_PER_SEED = 50       # mB of Plant Oil per Hemp Seed
RET_BATCH = 4                # stalks per retting batch
RET_WATER = 500              # mB of Water per batch
RET_LIQUOR = 100             # mB of Retting Liquor per batch
RET_TIME = 400               # ticks at 16 RPM
LIQUOR_BIOGAS, LIQUOR_DIGESTATE = 200, 350   # Sewage Digester, per 1000 mB of Retting Liquor
BURNER_LAMP, BURNER_PITCH = 600, 1200        # Blaze Burner ticks per 100 mB (Fibre.java)

ITEMS = ["flax_seeds", "flax", "hemp_seeds", "hemp", "retted_flax", "retted_hemp", "linen_thread", "hemp_twine", "wool_yarn"]
MACHINES = ["retting_tank", "spinning_wheel"]

TEX = ASSETS / "textures"


# ---- Pixel art ----------------------------------------------------------------------------------------------------------

def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def canvas():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def stalk(img, x, top, bottom, base, rnd, lean=0):
    for y in range(top, bottom):
        t = (bottom - y) / max(1, bottom - top)
        px = x + int(round(lean * t))
        if 0 <= px < 16:
            img.putpixel((px, y), shade(base, 0.85 + 0.3 * t + rnd.uniform(-0.05, 0.05)) + (255,))


def crop_stage(crop, stage):
    img = canvas()
    rnd = random.Random("%s%d" % (crop, stage))
    if crop == "flax":
        base, tip = (112, 160, 78), (92, 132, 190)
        xs = [2, 5, 8, 11, 13]
        top_h = [3, 7, 11, 14][stage]
        for i, x in enumerate(xs):
            h = top_h - (i % 2)
            if h > 0:
                stalk(img, x, 16 - h, 16, base, rnd, lean=(1 if i % 2 else -1) if stage > 1 else 0)
                if stage == 3:
                    img.putpixel((x, 16 - h), tip + (255,))
                    if x + 1 < 16:
                        img.putpixel((x + 1, 16 - h + 1), shade(tip, 1.15) + (255,))
    else:
        base, leaf = (70, 124, 54), (88, 150, 64)
        xs = [3, 7, 11]
        top_h = [3, 8, 12, 16][stage]
        for i, x in enumerate(xs):
            h = top_h - (i == 0)
            if h > 0:
                stalk(img, x, 16 - h, 16, base, rnd)
                if stage >= 1:
                    for k in range(2, h, 3):  # serrated leaf pairs
                        y = 16 - k
                        for dx in (-1, 1):
                            if 0 <= x + dx < 16:
                                img.putpixel((x + dx, y), leaf + (255,))
                            if stage >= 2 and 0 <= x + 2 * dx < 16 and k > 3:
                                img.putpixel((x + 2 * dx, y + 1), shade(leaf, 0.9) + (255,))
    return img


def seeds_item(color, dark):
    img = canvas()
    rnd = random.Random(sum(color))
    for _ in range(26):
        x, y = rnd.randint(4, 11), rnd.randint(6, 12)
        if (x - 7.5) ** 2 / 20 + (y - 9) ** 2 / 9 < 1:
            img.putpixel((x, y), shade(color, rnd.uniform(0.85, 1.15)) + (255,))
    for _ in range(4):
        img.putpixel((rnd.randint(5, 10), rnd.randint(7, 11)), dark + (255,))
    return img


def bundle(base, tip, leafy=False, seed=1, tie=(120, 84, 48)):
    """A bunch of stalks lying diagonally, tied in the middle."""
    img = canvas()
    rnd = random.Random(seed)
    for i in range(5):
        off = i - 2
        for t in range(14):
            x, y = 1 + t + (off if False else 0), 14 - t + off
            if 0 <= x < 16 and 0 <= y < 16:
                img.putpixel((x, y), shade(base, 0.85 + 0.25 * (t / 14) + rnd.uniform(-0.05, 0.05)) + (255,))
        ex, ey = 14, 1 + off
        if 0 <= ey < 16:
            img.putpixel((ex, ey), tip + (255,))
            if leafy and ex + 1 < 16:
                img.putpixel((ex, max(0, ey - 1)), shade(tip, 1.1) + (255,))
    for t in (6, 7):
        for off in range(-3, 4):
            x, y = 1 + t, 14 - t + off
            if 0 <= y < 16:
                img.putpixel((x, y), tie + (255,))
    return img


def thread_item(base, dark, kind):
    img = canvas()
    cx, cy = 8, 8
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if kind == "yarn":
                if d <= 5.2:
                    f = 1.12 - d / 14 + (0.07 if (x + y) % 3 == 0 else -0.04)
                    img.putpixel((x, y), shade(base, f) + (255,))
            elif 3.0 <= d <= 5.6:  # a coil
                img.putpixel((x, y), shade(base, 0.92 + (0.14 if (x + y) % 2 else 0)) + (255,))
    if kind == "yarn":
        for i in range(5):
            img.putpixel((11 + i // 2, 11 + i), dark + (255,)) if 11 + i < 16 and 11 + i // 2 < 16 else None
        for x, y in ((5, 6), (6, 5), (7, 4), (9, 10), (10, 9), (8, 11)):
            img.putpixel((x, y), shade(base, 0.8) + (255,))
    else:
        for x, y in ((8, 3), (7, 3), (6, 4)):
            img.putpixel((x, y), dark + (255,))
    return img


def retting_water():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    rnd = random.Random(91)
    for y in range(16):
        for x in range(16):
            ripple = 0.06 if (x * 2 + y * 3) % 8 < 2 else 0.0
            s = 0.92 + ripple + rnd.uniform(-0.04, 0.04)
            px[x, y] = tuple(min(255, int(c * s)) for c in (96, 112, 52)) + (255,)
    for _ in range(5):
        px[rnd.randrange(1, 15), rnd.randrange(1, 15)] = (156, 168, 96, 255)
    return img


def save(path, img):
    out = TEX / (path + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def textures():
    for crop, seed, produce, height, slowdown in FIBRE_CROPS:
        for stage in range(4):
            save("block/frontier2/%s_plant_stage%d" % (crop, stage), crop_stage(crop, stage))
    save("item/frontier2/flax_seeds", seeds_item((176, 130, 66), (92, 60, 30)))
    save("item/frontier2/hemp_seeds", seeds_item((150, 138, 112), (70, 64, 48)))
    save("item/frontier2/flax", bundle((118, 164, 82), (100, 140, 200), seed=3))
    save("item/frontier2/hemp", bundle((74, 128, 56), (96, 156, 70), leafy=True, seed=5))
    save("item/frontier2/retted_flax", bundle((196, 178, 124), (214, 198, 150), seed=7))
    save("item/frontier2/retted_hemp", bundle((172, 144, 96), (196, 168, 118), seed=9))
    save("item/frontier2/linen_thread", thread_item((226, 214, 176), (160, 144, 100), "thread"))
    save("item/frontier2/hemp_twine", thread_item((178, 146, 92), (112, 86, 50), "thread"))
    save("item/frontier2/wool_yarn", thread_item((238, 234, 224), (180, 60, 56), "yarn"))
    save("block/retting_tank/water", retting_water())


# ---- Models, blockstates, loot ---------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/frontier2/" + i)}})


def crop_assets():
    for crop, seed, produce, height, slowdown in FIBRE_CROPS:
        plant = crop + "_plant"
        variants = {}
        for stage in range(4):
            asset("models/block/frontier2/%s_stage%d.json" % (plant, stage), {
                "parent": "minecraft:block/crop", "render_type": "minecraft:cutout",
                "textures": {"crop": mod("block/frontier2/%s_stage%d" % (plant, stage))}})
            variants["age=%d" % stage] = {"model": mod("block/frontier2/%s_stage%d" % (plant, stage))}
        asset("blockstates/%s.json" % plant, {"variants": variants})
        ripe = {"condition": "minecraft:block_state_property", "block": mod(plant), "properties": {"age": "3"}}
        survives = {"condition": "minecraft:survives_explosion"}
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % plant), {
            "type": "minecraft:block",
            "pools": [
                {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [ripe, survives], "entries": [{
                    "type": "minecraft:item", "name": mod(produce),
                    "functions": [{"function": "minecraft:set_count", "add": False,
                                   "count": {"type": "minecraft:uniform", "min": 2.0, "max": 3.0}}]}]},
                {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [survives], "entries": [{
                    "type": "minecraft:alternatives", "children": [
                        {"type": "minecraft:item", "name": mod(seed), "conditions": [ripe],
                         "functions": [{"function": "minecraft:set_count", "add": False,
                                        "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}}]},
                        {"type": "minecraft:item", "name": mod(seed)}]}]}],
            "random_sequence": mod("blocks/" + plant)})


# ---- Machines ------------------------------------------------------------------------------------------------------------

RETTING_TEXTURES = {
    "casing": "create:block/andesite_casing", "stave": "minecraft:block/jungle_planks", "hoop": "create:block/andesite_casing",
    "tannin": mod("block/retting_tank/water"), "floor": "minecraft:block/dark_oak_planks",
    "axis": "create:block/axis", "axis_top": "create:block/axis_top", "bar": "minecraft:block/stripped_jungle_log",
    "particle": "minecraft:block/jungle_planks",
}
WHEEL_TEXTURES = {
    "casing": "create:block/andesite_casing", "wood": "minecraft:block/spruce_planks", "rim": "minecraft:block/stripped_spruce_log",
    "axis": "create:block/axis", "axis_top": "create:block/axis_top", "particle": "minecraft:block/spruce_planks",
}


def wheel_frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    # Two uprights and a cross beam carrying the bobbin, beside the wheel.
    e += [
        box([1, 3, 1], [3, 12, 3], "#wood", name="post_a"),
        box([1, 3, 13], [3, 12, 15], "#wood", name="post_b"),
        box([1, 11, 1], [3, 13, 15], "#wood", name="beam"),
        box([3, 11.5, 6], [6, 12.5, 10], "#rim", name="bobbin_arm"),
        box([13, 3, 1], [15, 5, 15], "#wood", name="treadle"),
    ]
    return e


def wheel_part():
    e = [tan.shaft([6, 3, 6], [10, 13, 10])]
    # A flat wheel: rim ring (four bars) and two spokes, spun by the shaft.
    e += [
        box([3, 8, 3], [13, 9, 4], "#rim", name="rim_n"),
        box([3, 8, 12], [13, 9, 13], "#rim", name="rim_s"),
        box([3, 8, 4], [4, 9, 12], "#rim", name="rim_w"),
        box([12, 8, 4], [13, 9, 12], "#rim", name="rim_e"),
        box([4, 8, 7.5], [12, 8.8, 8.5], "#wood", name="spoke_x"),
        box([7.5, 8, 4], [8.5, 8.8, 12], "#wood", name="spoke_z"),
    ]
    return e


def machines():
    tan.machine("retting_tank", RETTING_TEXTURES, tan.vat_frame(), ("casing", "stave", "hoop", "tannin", "floor"),
                "agitator", tan.vat_paddle(), ("axis", "axis_top", "bar"))
    tan.machine("spinning_wheel", WHEEL_TEXTURES, wheel_frame(), ("casing", "wood", "rim"),
                "wheel", wheel_part(), ("axis", "axis_top", "rim", "wood"))
    for m in MACHINES:
        tan.loot_table(m)
    tan.add_tag_values(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES])


# ---- Recipes -------------------------------------------------------------------------------------------------------------

def many(i, n):
    return [item(i) for _ in range(n)]


def recipes():
    # Crafting (pre-Bronze: Andesite Mechanism, Create's Andesite Casing)
    recipe("crafting/frontier2/retting_tank", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PMP", "SCS", " B "],
        "key": {"P": item("#c:plates/iron"), "M": item("andesite_mechanism"), "S": item("create:shaft"),
                "C": item("create:andesite_casing"), "B": item("minecraft:barrel")},
        "result": result("retting_tank")})
    recipe("crafting/frontier2/spinning_wheel", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["STS", "MCM", " G "],
        "key": {"S": item("minecraft:stick"), "T": item("minecraft:string"), "M": item("andesite_mechanism"),
                "C": item("create:andesite_casing"), "G": item("iron_gear")},
        "result": result("spinning_wheel")})

    water = fluid("minecraft:water", RET_WATER)
    for fibre in ("flax", "hemp"):
        processing(mod("retting"), "retting/frontier2/retted_" + fibre, many(fibre, RET_BATCH) + [water],
                   [result("retted_" + fibre, RET_BATCH), fresult("retting_liquor", RET_LIQUOR)], RET_TIME)
    processing(mod("spinning"), "spinning/frontier2/linen_thread", many("retted_flax", 2), [result("linen_thread", 3)], 80)
    processing(mod("spinning"), "spinning/frontier2/hemp_twine", many("retted_hemp", 2), [result("hemp_twine", 3)], 80)
    processing(mod("spinning"), "spinning/frontier2/wool_yarn", [item("#minecraft:wool")], [result("wool_yarn", 2)], 60)

    # Seed oils (Seed Oil Press)
    processing(mod("oil_pressing"), "oil_pressing/frontier2/flax_seeds", [item("flax_seeds")],
               [fresult("linseed_oil", LINSEED_PER_SEED)], 100)
    processing(mod("oil_pressing"), "oil_pressing/frontier2/hemp_seeds", [item("hemp_seeds")],
               [fresult("plant_oil", HEMP_OIL_PER_SEED)], 100)

    # Loom: the fibre and Linseed Oil pay off here
    processing(mod("weaving"), "weaving/frontier2/linen_canvas", many("linen_thread", 3), [result("canvas")], 80)
    processing(mod("weaving"), "weaving/frontier2/hemp_rope", many("hemp_twine", 4), [result("rope", 4)], 60)
    processing(mod("weaving"), "weaving/frontier2/waterproof_canvas_linseed", [item("canvas"), fluid("linseed_oil", 80)],
               [result("waterproof_canvas")], 60)

    # Mixer
    processing("create:mixing", "mixing/frontier2/tannin_liquor", [fluid("tannin", 1000)], [fresult("tannin_liquor", 500)], 120, "heated")
    processing("create:mixing", "mixing/frontier2/hide_glue_from_hide", many("minecraft:rabbit_hide", 2) + [fluid("minecraft:water", 250)],
               [fresult("hide_glue", 250)], None, "heated")
    processing("create:mixing", "mixing/frontier2/hide_glue_from_flesh", many("minecraft:rotten_flesh", 3) + [fluid("minecraft:water", 250)],
               [fresult("hide_glue", 250)], None, "heated")
    processing("create:mixing", "mixing/frontier2/molten_tallow", many("tallow", 2), [fresult("molten_tallow", 200)], None, "heated")
    processing("create:mixing", "mixing/frontier2/lamp_oil", [fluid("linseed_oil", 800), fluid("turpentine", 200)],
               [fresult("lamp_oil", 1000)], None)
    processing("create:mixing", "mixing/frontier2/pine_pitch", many("rosin", 3) + [item("minecraft:charcoal")],
               [fresult("pine_pitch", 300)], None, "heated")

    # Tanning Vat: Tannin Liquor is a stronger Tannin, same leather per mB of Tannin, faster
    processing(mod("tanning"), "tanning/frontier2/leather_from_rabbit_hide_liquor", many("minecraft:rabbit_hide", 2) + [fluid("tannin_liquor", 50)],
               [result("minecraft:leather")], 60)
    processing(mod("tanning"), "tanning/frontier2/leather_from_rotten_flesh_liquor", many("minecraft:rotten_flesh", 3) + [fluid("tannin_liquor", 125)],
               [result("minecraft:leather")], 120)

    # Honey Extractor, Sewage Digester, Spout
    processing(mod("honey_extracting"), "honey_extracting/frontier2/honeycomb_wax", [item("minecraft:honeycomb")],
               [fresult("molten_beeswax", 150)], 80)
    processing(mod("digesting"), "digesting/frontier2/retting_liquor", [fluid("retting_liquor", 1000)],
               [fresult("biogas", LIQUOR_BIOGAS), fresult("digestate", LIQUOR_DIGESTATE)], 1200, "heated")
    processing("create:filling", "filling/frontier2/sticky_piston", [item("minecraft:piston"), fluid("hide_glue", 100)],
               [result("minecraft:sticky_piston")])
    processing("create:filling", "filling/frontier2/dipped_candle", [item("minecraft:string"), fluid("molten_tallow", 100)],
               [result("minecraft:candle")])
    for src, dst in (("copper_block", "waxed_copper_block"), ("exposed_copper", "waxed_exposed_copper"),
                     ("weathered_copper", "waxed_weathered_copper"), ("oxidized_copper", "waxed_oxidized_copper")):
        processing("create:filling", "filling/frontier2/" + dst, [item("minecraft:" + src), fluid("molten_beeswax", 50)],
                   [result("minecraft:" + dst)])


# ---- Tags and data maps --------------------------------------------------------------------------------------------------

def tags():
    ids = [mod(i) for i in ITEMS + MACHINES]
    append_tag(MODID_DATA / "tags/item/frontier2_items.json", ids)  # chat 2 appends to the same tag
    plants = [mod(c[0] + "_plant") for c in FIBRE_CROPS]
    append_tag(DATA / "minecraft/tags/block/crops.json", plants)
    append_tag(DATA / "minecraft/tags/block/maintains_farmland.json", plants)
    path = DATA / "neoforge/data_maps/item/compostables.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for i, chance in (("flax_seeds", 0.3), ("hemp_seeds", 0.3), ("flax", 0.5), ("hemp", 0.5), ("retted_flax", 0.4), ("retted_hemp", 0.4)):
        data["values"].setdefault(mod(i), {"chance": chance})
    write_json(path, data)


# ---- Advancements ---------------------------------------------------------------------------------------------------------

# id, parent, kind (own/place), items, frame, title, description
TREE = [
    ("root", None, "own", ["flax_seeds", "hemp_seeds"], "task", "Cottage Industry",
     "Find Flax or Hemp seeds: tall grass drops them rarely and farmers sell them"),
    ("fibre_harvest", "root", "own", ["flax", "hemp"], "task", "Stalks and Seeds", "Grow and harvest Flax or Hemp"),
    ("retting_tank", "fibre_harvest", "place", "retting_tank", "task", "Soaking It In",
     "Place a Retting Tank and fill it with Water"),
    ("retted_fibre", "retting_tank", "own", ["retted_flax", "retted_hemp"], "task", "Loose Fibres",
     "Ret Flax or Hemp until the fibre comes free"),
    ("spinning_wheel", "retted_fibre", "place", "spinning_wheel", "task", "Round and Round", "Place a Spinning Wheel"),
    ("thread", "spinning_wheel", "own", ["linen_thread", "hemp_twine", "wool_yarn"], "goal", "Spun to Order",
     "Spin Linen Thread, Hemp Twine or Wool Yarn"),
    ("linseed_oil", "root", "own", ["linseed_oil_bucket"], "task", "Drying Oil", "Press Flax Seeds into Linseed Oil"),
    ("lamp_oil", "linseed_oil", "own", ["lamp_oil_bucket"], "goal", "Burning the Midnight Oil",
     "Mix Linseed Oil and Turpentine into Lamp Oil"),
]


def advancements():
    return build_advancements(TREE, "minecraft:textures/block/jungle_planks.png")


# ---- Lang ----------------------------------------------------------------------------------------------------------------

def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I = "block." + MOD + ".", "item." + MOD + "."
    for crop, seed, produce, height, slowdown in FIBRE_CROPS:
        L[B + crop + "_plant"] = crop.title() + " Plant"
    names = {"flax_seeds": "Flax Seeds", "flax": "Flax", "hemp_seeds": "Hemp Seeds", "hemp": "Hemp", "retted_flax": "Retted Flax",
             "retted_hemp": "Retted Hemp", "linen_thread": "Linen Thread", "hemp_twine": "Hemp Twine", "wool_yarn": "Wool Yarn"}
    for k, v in names.items():
        L[I + k] = v
    L[B + "retting_tank"] = "Retting Tank"
    L[B + "spinning_wheel"] = "Spinning Wheel"

    tip(I + "flax_seeds", "Plant on _farmland_ (or Loam) to grow Flax. A Crop Planter can sow it. Press the seeds for _Linseed Oil_.",
        ["When harvested"], ["A ripe plant gives _2 to 3 Flax_ and _1 to 2_ seeds. A Crop Harvester keeps one for the next sowing."])
    tip(I + "hemp_seeds", "Plant on _farmland_ (or Loam) to grow Hemp. It grows at half the speed of wheat. Pressed seeds give _Plant Oil_.",
        ["When harvested"], ["A ripe plant gives _2 to 3 Hemp_ and _1 to 2_ seeds. A Crop Harvester keeps one for the next sowing."])
    tip(I + "flax", "Stalks of flax. _Ret_ them in a Retting Tank to loosen the fibre.")
    tip(I + "hemp", "Tall hemp stalks. _Ret_ them in a Retting Tank to loosen the fibre.")
    tip(I + "retted_flax", "Soaked flax, ready for the _Spinning Wheel_: 2 give 3 _Linen Thread_.")
    tip(I + "retted_hemp", "Soaked hemp, ready for the _Spinning Wheel_: 2 give 3 _Hemp Twine_.")
    tip(I + "linen_thread", "Fine thread spun from flax. 3 weave into _Canvas_ in the Mechanical Loom.")
    tip(I + "hemp_twine", "Strong twine spun from hemp. 4 weave into 4 _Rope_ in the Mechanical Loom.")
    tip(I + "wool_yarn", "Yarn spun from any wool: 1 wool gives 2. 3 weave into _Wool Cloth_ in the Mechanical Loom.")

    tip(B + "retting_tank", "Steeps _Flax_ and _Hemp_ in _Water_ until the fibre comes loose, and leaves _Retting Liquor_ behind.",
        ["When powered from below", "When pipes are attached", "When its output is full"],
        ["Rets what funnels, chutes, belts or arms put in, faster the faster it turns. A batch is %d stalks and %d mB of Water for %d mB of Retting Liquor; it has 3 input slots, a _4 bucket_ input tank and a _2 bucket_ output tank." % (RET_BATCH, RET_WATER, RET_LIQUOR),
         "It takes only the fluids a recipe uses, from any side but the bottom, and gives out the Retting Liquor.",
         "It _stalls_ until there is room."])
    tip(B + "spinning_wheel", "Spins _retted fibre_ and _wool_ into thread, twine and yarn.",
        ["When powered from below", "When its output is full"],
        ["Spins what funnels, chutes, belts or arms put in, faster the faster it turns. It has 4 input slots and 9 output slots.",
         "It _stalls_ until there is room."])

    L["createevenmorerecipes.recipe.retting"] = "Retting"
    L["createevenmorerecipes.recipe.spinning"] = "Spinning"

    K = "createevenmorerecipes.info.frontier2."
    L[K + "fibre_seeds"] = ("Flax and Hemp sprout on farmland or Loam like wheat (hemp is half as fast). Find the first seed as a rare drop "
                            "from breaking grass or ferns (not with shears), or buy it from a farmer: Flax Seeds at level 1, Hemp Seeds at level 2. "
                            "A ripe plant gives 2 to 3 stalks and 1 to 2 seeds. The Crop Harvester and Crop Planter handle both.")
    L[K + "flax"] = ("Flax stalks. Ret them in a Retting Tank (%d stalks and %d mB Water give %d Retted Flax and %d mB Retting Liquor, %d ticks at 16 RPM). "
                     "Its seeds press into %d mB of Linseed Oil each in the Seed Oil Press." % (RET_BATCH, RET_WATER, RET_BATCH, RET_LIQUOR, RET_TIME, LINSEED_PER_SEED))
    L[K + "hemp"] = ("Hemp stalks. Ret them in a Retting Tank (%d stalks and %d mB Water give %d Retted Hemp and %d mB Retting Liquor, %d ticks at 16 RPM). "
                     "Its seeds press into %d mB of Plant Oil each in the Seed Oil Press." % (RET_BATCH, RET_WATER, RET_BATCH, RET_LIQUOR, RET_TIME, HEMP_OIL_PER_SEED))
    L[K + "retting_tank"] = ("The Retting Tank soaks %d Flax or Hemp stalks in %d mB of Water for %d ticks (at 16 RPM) and gives back the retted fibre and "
                             "%d mB of Retting Liquor. Retting Liquor feeds a Sewage Digester: 1000 mB give %d mB Biogas and %d mB Digestate (heated)." %
                             (RET_BATCH, RET_WATER, RET_TIME, RET_LIQUOR, LIQUOR_BIOGAS, LIQUOR_DIGESTATE))
    L[K + "spinning_wheel"] = ("The Spinning Wheel turns 2 Retted Flax into 3 Linen Thread, 2 Retted Hemp into 3 Hemp Twine and 1 wool of any colour into "
                               "2 Wool Yarn. The Mechanical Loom weaves 3 Linen Thread into Canvas and 4 Hemp Twine into 4 Rope.")
    L[K + "retted_fibre"] = "Soaked flax or hemp from the Retting Tank. Spin 2 of them into 3 thread or twine at the Spinning Wheel."
    L[K + "thread"] = ("Linen Thread (3 make a Canvas), Hemp Twine (4 make 4 Rope) and Wool Yarn (2 per wool) come from the Spinning Wheel. "
                       "The Mechanical Loom weaves 2 thread or 3 yarn into cloth.")
    L.update(advancements())
    return L


def main():
    textures()
    item_models()
    crop_assets()
    machines()
    recipes()
    tags()
    write_lang(lang())
    print("frontier2 chat 1: fibre assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
