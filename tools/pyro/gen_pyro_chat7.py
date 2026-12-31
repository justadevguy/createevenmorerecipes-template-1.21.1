#!/usr/bin/env python3
"""Pyro update, chat 7 (Charring and Candles): Bulk Charring (lit Fire Pit under a fan) and Bulk Roasting (lit Fireplace), the Charred Wood
set (log, planks, stairs, slab, fence), the Taper (a burn-down candle made in the existing Candle Dipper), the Blowtorch, the Soul Brazier
(always-lit haunting catalyst) and Roasted Seeds. Writes textures (Pillow, seeded), models, blockstates, loot tables, recipes, tags, lang,
JEI info text and the advancements added to the `pyro/` tree. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat7.py   (after gen_pyro_chat1.py and gen_pyro_chat2.py: helpers, root advancement)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/charring/` (`PyroCharring`, `TaperBlock`, `BlowtorchItem`,
`SoulBrazierBlock`): change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, item, mod, processing, recipe, result, write_lang, write_json  # noqa: E402
from gen_pyro_chat1 import TEX, canvas, put, rect, save, shade, shaped, shapeless  # noqa: E402
from gen_pyro_chat2 import flame_planes  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
FIRE_SECONDS = 2           # PyroCharring.CHARRING_FIRE_TICKS = 40: an entity in a charring current burns 2 s
STAGE_SECONDS = 60         # TaperBlock.STAGE_TICKS = 1200
STAGES = 4                 # lit stages; light 12, 10, 8, 6
BLOW_CAPACITY, LIGHT_COST, CHAR_COST, HIT_COST = 500, 5, 10, 5    # BlowtorchItem
BRAZIER_LIGHT, BRAZIER_DAMAGE = 10, 2

BLOCKS = ["charred_log", "charred_planks", "charred_stairs", "charred_slab", "charred_fence", "taper", "soul_brazier"]
ITEMS = ["blowtorch", "roasted_seeds"]
TEX_BLOCK = "block/pyro/"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def planks_texture():
    rnd = random.Random(7101)
    img = canvas()
    for y in range(16):
        for x in range(16):
            put(img, [(x, y)], shade((44, 37, 34), 1 + rnd.uniform(-0.12, 0.12)))
    for y in (3, 7, 11, 15):
        rect(img, 0, y, 15, y, (22, 18, 17))
    for x, y in ((5, 1), (11, 5), (3, 9), (9, 13)):          # the seams between boards
        put(img, [(x, y), (x, y + 1), (x, y + 2)], (24, 20, 19))
    for x, y in ((2, 5), (12, 9), (7, 14)):                  # a few embers still glowing in the cracks
        put(img, [(x, y)], (176, 78, 30))
    save(TEX_BLOCK + "charred_planks", img)


def log_textures():
    rnd = random.Random(7102)
    side = canvas()
    for y in range(16):
        for x in range(16):
            f = 1 + rnd.uniform(-0.1, 0.1) + (0.12 if x % 4 == 0 else 0) - (0.1 if x % 4 == 2 else 0)
            put(side, [(x, y)], shade((36, 31, 29), f))
    for x, y in ((3, 4), (3, 5), (10, 9), (10, 10), (14, 2), (6, 13)):
        put(side, [(x, y)], (150, 66, 26))
    save(TEX_BLOCK + "charred_log_side", side)
    top = canvas()
    for y in range(16):
        for x in range(16):
            ring = max(abs(x - 7.5), abs(y - 7.5))
            base = (62, 52, 46) if int(ring) % 2 == 0 else (46, 38, 34)
            put(top, [(x, y)], shade(base if ring < 6.5 else (30, 26, 24), 1 + rnd.uniform(-0.06, 0.06)))
    save(TEX_BLOCK + "charred_log_top", top)


def taper_textures():
    rnd = random.Random(7103)
    img = canvas()
    for y in range(16):
        for x in range(16):
            put(img, [(x, y)], shade((238, 224, 176), 1 + rnd.uniform(-0.04, 0.04)))
    save(TEX_BLOCK + "taper", img)
    icon = canvas()
    rect(icon, 7, 6, 8, 15, (238, 224, 176))                 # the wax
    rect(icon, 7, 6, 7, 15, (252, 242, 204))
    put(icon, [(7, 5), (8, 5)], (40, 30, 26))                # the wick
    rect(icon, 7, 1, 8, 4, (255, 170, 50))                   # flame
    put(icon, [(7, 2), (8, 2), (7, 3), (8, 3)], (255, 232, 130))
    put(icon, [(6, 12), (9, 14)], (214, 198, 146))           # a drip
    save("item/pyro/taper", icon)


def seeds_item():
    rnd = random.Random(7104)
    img = canvas()
    for x, y in ((4, 9), (6, 7), (8, 9), (10, 7), (5, 11), (9, 11), (7, 5), (11, 10), (3, 8)):
        put(img, [(x, y), (x + 1, y), (x, y + 1)], (212 + rnd.randint(-10, 10), 164 + rnd.randint(-10, 10), 86))
        put(img, [(x + 1, y + 1)], (140, 92, 44))
    save("item/pyro/roasted_seeds", img)


def blowtorch_item():
    img = canvas()
    rect(img, 3, 8, 9, 11, (120, 124, 132))                  # the tank
    rect(img, 3, 8, 9, 8, (176, 180, 190))
    rect(img, 3, 11, 9, 11, (70, 72, 80))
    rect(img, 9, 9, 11, 10, (90, 94, 102))                   # the valve and neck
    rect(img, 11, 7, 12, 10, (62, 64, 70))                   # the nozzle
    rect(img, 4, 12, 5, 14, (86, 60, 40))                    # the grip
    put(img, [(13, 8), (13, 9), (14, 8), (14, 9)], (110, 190, 255))     # the blue flame
    put(img, [(15, 8), (15, 9)], (210, 240, 255))
    put(img, [(5, 9)], (210, 60, 40))
    save("item/pyro/blowtorch", img)


def textures():
    planks_texture()
    log_textures()
    taper_textures()
    seeds_item()
    blowtorch_item()


# ---- Models ----------------------------------------------------------------------------------------------------------------

def charred_models():
    t = lambda n: mod(TEX_BLOCK + n)
    plank = {"all": t("charred_planks")}
    dec.model("block/charred_planks", {"parent": "minecraft:block/cube_all", "textures": plank})
    dec.blockstate("charred_planks", {"variants": {"": {"model": dec.mdl("charred_planks")}}})
    cols = {"end": t("charred_log_top"), "side": t("charred_log_side")}
    dec.model("block/charred_log", {"parent": "minecraft:block/cube_column", "textures": cols})
    dec.model("block/charred_log_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": cols})
    dec.blockstate("charred_log", {"variants": {"axis=y": {"model": dec.mdl("charred_log")},
                                                "axis=z": {"model": dec.mdl("charred_log_horizontal"), "x": 90},
                                                "axis=x": {"model": dec.mdl("charred_log_horizontal"), "x": 90, "y": 90}}})
    st = {"bottom": t("charred_planks"), "top": t("charred_planks"), "side": t("charred_planks")}
    dec.model("block/charred_stairs", {"parent": "minecraft:block/stairs", "textures": st})
    dec.model("block/charred_stairs_inner", {"parent": "minecraft:block/inner_stairs", "textures": st})
    dec.model("block/charred_stairs_outer", {"parent": "minecraft:block/outer_stairs", "textures": st})
    dec.stairs_blockstate("charred_stairs")
    dec.model("block/charred_slab", {"parent": "minecraft:block/slab", "textures": st})
    dec.model("block/charred_slab_top", {"parent": "minecraft:block/slab_top", "textures": st})
    dec.blockstate("charred_slab", {"variants": {"type=bottom": {"model": dec.mdl("charred_slab")}, "type=double": {"model": dec.mdl("charred_planks")},
                                                 "type=top": {"model": dec.mdl("charred_slab_top")}}})
    fence = {"texture": t("charred_planks")}
    for suffix, parent in (("_post", "fence_post"), ("_side", "fence_side"), ("_inventory", "fence_inventory")):
        dec.model("block/charred_fence" + suffix, {"parent": "minecraft:block/" + parent, "textures": fence})
    parts = [{"apply": {"model": dec.mdl("charred_fence_post")}}]
    for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        parts.append({"when": {side: "true"}, "apply": dict({"model": dec.mdl("charred_fence_side"), "uvlock": True}, **({"y": y} if y else {}))})
    dec.blockstate("charred_fence", {"multipart": parts})
    for b in ("charred_log", "charred_planks", "charred_stairs", "charred_slab"):
        dec.item_model(b, dec.mdl(b))
    dec.item_model("charred_fence", dec.mdl("charred_fence_inventory"))
    for b in ("charred_log", "charred_planks", "charred_stairs", "charred_fence"):
        dec.loot(b)
    dec.loot("charred_slab", double_slab=True)


def taper_models():
    wax = mod(TEX_BLOCK + "taper")
    for stage in range(STAGES + 1):
        h = 10 - 2 * stage
        base = [box([7, 0, 7], [9, h, 9], "#wax", name="wax"), box([7.75, h, 7.75], [8.25, h + 1.5, 8.25], "#wick", name="wick")]
        tex = {"wax": wax, "wick": "minecraft:block/black_concrete", "particle": wax}
        dec.model("block/taper_%d" % stage, {"parent": "minecraft:block/block", "textures": tex, "elements": base})
        if stage < STAGES:
            tex_lit = dict(tex, flame="minecraft:block/campfire_fire")
            dec.model("block/taper_%d_lit" % stage, {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": tex_lit,
                                                     "elements": base + flame_planes(6.5, 9.5, h + 1, h + 4.5)})
    variants = {}
    for stage in range(STAGES + 1):
        variants["lit=false,stage=%d" % stage] = {"model": dec.mdl("taper_%d" % stage)}
        variants["lit=true,stage=%d" % stage] = {"model": dec.mdl("taper_%d_lit" % stage if stage < STAGES else "taper_%d" % stage)}
    dec.blockstate("taper", {"variants": variants})
    asset("models/item/taper.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/taper")}})
    write_json(MODID_DATA / "loot_table/blocks/taper.json", {
        "type": "minecraft:block", "random_sequence": mod("blocks/taper"),
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [
            {"condition": "minecraft:survives_explosion"},
            {"condition": "minecraft:block_state_property", "block": mod("taper"), "properties": {"stage": {"min": "0", "max": str(STAGES - 1)}}}],
                   "entries": [{"type": "minecraft:item", "name": mod("taper")}]}]})


def brazier_models():
    tex = {"bowl": "minecraft:block/iron_block", "soil": "minecraft:block/soul_soil", "flame": "minecraft:block/soul_campfire_fire",
           "particle": "minecraft:block/iron_block"}
    legs = [box([x, 0, z], [x + 2, 4, z + 2], "#bowl", name="leg") for x in (2, 12) for z in (2, 12)]
    body = [box([1, 4, 1], [15, 9, 15], {"north": "#bowl", "east": "#bowl", "south": "#bowl", "west": "#bowl", "down": "#bowl", "up": "#soil"}, name="bowl")]
    dec.model("block/soul_brazier", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": tex,
                                      "elements": legs + body + flame_planes(2, 14, 9, 16)})
    dec.blockstate("soul_brazier", {"variants": {"": {"model": dec.mdl("soul_brazier")}}})
    dec.item_model("soul_brazier", dec.mdl("soul_brazier"))
    dec.loot("soul_brazier")


def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/" + i)}})


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def fan(rtype, rid, ingredient, out, count=1):
    processing(mod(rtype), "%s/pyro/%s" % (rtype, rid), [item(ingredient)], [result(out, count)])


def recipes():
    # Bulk Charring: logs and planks only (the set is crafted from planks, so no recipe takes our own wood back in)
    fan("charring", "log", "#minecraft:logs", "charred_log")
    fan("charring", "planks", "#minecraft:planks", "charred_planks")
    # Bulk Roasting: seeds (Coffee Roaster keeps cocoa and coffee beans)
    for seed in ("minecraft:pumpkin_seeds", "minecraft:melon_seeds", "minecraft:beetroot_seeds", "minecraft:wheat_seeds", "flax_seeds", "hemp_seeds"):
        fan("bulk_roasting", seed.split(":")[-1], seed, "roasted_seeds")
    # Charred Wood set
    shapeless("charred_planks", ["charred_log"], "charred_planks", 4)
    shaped("charred_stairs", ["P  ", "PP ", "PPP"], {"P": "charred_planks"}, "charred_stairs", 4)
    shaped("charred_slab", ["PPP"], {"P": "charred_planks"}, "charred_slab", 6)
    shaped("charred_fence", ["PSP", "PSP"], {"P": "charred_planks", "S": "minecraft:stick"}, "charred_fence", 3)
    # Tapers come from the existing Candle Dipper (Andesite tier, ungated)
    processing(mod("candle_dipping"), "candle_dipping/pyro/tapers_from_beeswax", [item("beeswax"), item("minecraft:string")], [result("taper", 4)], 80)
    processing(mod("candle_dipping"), "candle_dipping/pyro/tapers_from_tallow", [item("tallow"), item("minecraft:string")], [result("taper", 3)], 80)
    # Fire gated
    shaped("blowtorch", ["IN ", "TM ", " B "], {"I": "#c:plates/iron", "N": "minecraft:iron_nugget", "T": "create:fluid_pipe", "M": "fire_mechanism",
                                                "B": "minecraft:glass_bottle"}, "blowtorch")
    shaped("soul_brazier", ["PSP", "IMI", "I I"], {"P": "minecraft:soul_torch", "S": "minecraft:soul_soil", "I": "#c:plates/iron", "M": "fire_mechanism"},
           "soul_brazier")


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    t = DATA / "minecraft/tags/block"
    append_tag(t / "mineable/axe.json", [mod(b) for b in BLOCKS[:5]])
    append_tag(t / "mineable/pickaxe.json", [mod("soul_brazier")])
    append_tag(t / "stairs.json", [mod("charred_stairs")])
    append_tag(t / "wooden_stairs.json", [mod("charred_stairs")])
    append_tag(t / "slabs.json", [mod("charred_slab")])
    append_tag(t / "wooden_slabs.json", [mod("charred_slab")])
    append_tag(t / "fences.json", [mod("charred_fence")])
    append_tag(t / "wooden_fences.json", [mod("charred_fence")])
    for tag, block in (("charring", "fire_pit"), ("bulk_roasting", "fireplace")):
        write_json(MODID_DATA / ("tags/block/fan_processing_catalysts/%s.json" % tag), {"values": [mod(block)]})
    append_tag(DATA / "create/tags/block/fan_processing_catalysts/haunting.json", [mod("soul_brazier")])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in BLOCKS + ITEMS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("charred_log", "fire_pit", "own", "charred_log", "task", "Scorched Earth", "Char a log: Bulk Charring over a lit Fire Pit, or a Blowtorch"),
    ("taper", "root", "own", "taper", "task", "Slow Burn", "Dip a Taper in the Candle Dipper"),
    ("blowtorch", "fire_mechanism", "own", "blowtorch", "task", "Hot Tool", "Make a Blowtorch"),
    ("roasted_seeds", "fireplace", "own", "roasted_seeds", "task", "Hearth Roasted", "Roast seeds in a fan blowing over a lit Fireplace"),
    ("soul_brazier", "fire_mechanism", "place", "soul_brazier", "task", "Spirit Fire", "Place a Soul Brazier"),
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
    for k, v in {"charred_log": "Charred Log", "charred_planks": "Charred Planks", "charred_stairs": "Charred Stairs", "charred_slab": "Charred Slab",
                 "charred_fence": "Charred Fence", "taper": "Taper", "soul_brazier": "Soul Brazier"}.items():
        L[B + k] = v
    L[I + "blowtorch"] = "Blowtorch"
    L[I + "roasted_seeds"] = "Roasted Seeds"
    tip(B + "charred_log", "Wood that has been through the fire and will not burn again.", ["Placed"], ["Never catches fire and does not spread it."])
    tip(B + "taper", "A slim wax candle that burns down to a stub.", ["Lit with an ignition tool", "Right-click"],
        ["Burns %d s per stage over %d stages (light 12, 10, 8, 6), then it is a dead stub." % (STAGE_SECONDS, STAGES), "Puts it out; the stage stays."])
    tip(B + "soul_brazier", "An iron bowl of soul fire that never goes out.", ["A fan blowing through it", "Standing in it"],
        ["Hauntes items, like a Soul Campfire.", "Burns for %d every half second, like soul fire." % BRAZIER_DAMAGE])
    tip(I + "blowtorch", "A hand torch on fuel gas.", ["Right-click a log or planks", "Right-click anything lightable", "Hit a mob"],
        ["Chars it on the spot (%d mB)." % CHAR_COST, "Lights it (%d mB), like the Oil Lighter." % LIGHT_COST, "Sets it alight for 4 s (%d mB)." % HIT_COST])
    L["createevenmorerecipes.pyro.blowtorch_empty"] = "No fuel gas (0 / %s mB)"
    L["createevenmorerecipes.pyro.blowtorch_fuel"] = "Fuel gas: %s / %s mB"
    L["createevenmorerecipes.recipe.fan_charring"] = "Bulk Charring"
    L["createevenmorerecipes.recipe.fan_charring.fan"] = "Fan behind a lit Fire Pit"
    L["createevenmorerecipes.recipe.fan_bulk_roasting"] = "Bulk Roasting"
    L["createevenmorerecipes.recipe.fan_bulk_roasting.fan"] = "Fan behind a lit Fireplace"
    L["createevenmorerecipes.nozzle.type.createevenmorerecipes.charring"] = "Charring"
    L["createevenmorerecipes.nozzle.type.createevenmorerecipes.bulk_roasting"] = "Roasting"

    K = "createevenmorerecipes.info.pyro."
    L[K + "charred_log"] = ("Bulk Charring turns logs and planks into Charred Logs and Planks: put a lit Fire Pit in an Encased Fan's air current "
                            "(anything caught in it burns for %d s). A Blowtorch chars a single log or planks block on the spot. The set (log, "
                            "planks, stairs, slab, fence) never catches fire." % FIRE_SECONDS)
    L[K + "charred_planks"] = L[K + "charred_log"]
    L[K + "taper"] = ("Made in the Candle Dipper from Beeswax (4 Tapers) or Tallow (3) and string. Light it with a Flint Striker, Tinderbox, Oil Lighter "
                      "or Blowtorch; each of its %d stages burns %d s (light 12, 10, 8, 6) and it ends as a dead stub. Right-click puts it out." %
                      (STAGES, STAGE_SECONDS))
    L[K + "blowtorch"] = ("Holds %d mB of any fuel gas of the Gas Turbine (fill it with a Spout or right-click a tank). Right-click a log or planks "
                          "to char it (%d mB), anything lightable to light it (%d mB); hit a mob to set it alight for 4 s (%d mB)." %
                          (BLOW_CAPACITY, CHAR_COST, LIGHT_COST, HIT_COST))
    L[K + "soul_brazier"] = ("An always-burning bowl of soul fire (light %d, no fuel). An Encased Fan blowing through it runs Create's Haunting recipes. "
                             "Standing in the flames does %d damage." % (BRAZIER_LIGHT, BRAZIER_DAMAGE))
    L[K + "roasted_seeds"] = ("Pumpkin, melon, beetroot, wheat, flax or hemp seeds roasted by an Encased Fan blowing through a lit Fireplace "
                              "(Bulk Roasting). A quick snack. The Coffee Roaster keeps the coffee and cocoa beans.")
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    charred_models()
    taper_models()
    brazier_models()
    item_models()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 7: assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
