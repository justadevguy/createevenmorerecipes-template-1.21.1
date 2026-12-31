#!/usr/bin/env python3
"""Pyro update, chat 9 (Fire Weapons & Traps): the Flame Jet Trap (Iron, Bronze, Steel, Blazesteel), Pitch and Fire Arrows, the
Incendiary Mine, the Smoke Screen Generator, the Ember Bed and the Napalm Pit. Writes textures (Pillow, seeded), models, blockstates,
loot tables, recipes, tags, lang, JEI info text and the advancements added to the `pyro/` tree. Never hand-edit what it writes. A
rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat9.py   (after gen_pyro_chat1.py: helpers, root advancement)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/weapons/`: change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, mod, recipe, write_lang  # noqa: E402
from gen_pyro_chat1 import canvas, put, rect, save, shade, shaped, shapeless  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from gen_calloy import evenly, recolour_stretched  # noqa: E402
from workshop_common import box, minecraft_texture  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
TIERS = [("iron", "Iron", 4, 3), ("bronze", "Bronze", 5, 4), ("steel", "Steel", 6, 6), ("blazesteel", "Blazesteel", 8, 10)]  # id, name, reach, damage
JET_COST, JET_INTERVAL, JET_BURN = 25, 10, 5                         # FlameJetTrapBlock
PIT_COST, PIT_SECONDS, PIT_DAMAGE, PIT_BURN = 250, 10, 5, 8          # NapalmPitBlock
MINE_RADIUS, MINE_DAMAGE, MINE_BURN, MINE_FIRES = 4, 4, 8, 8         # IncendiaryMineBlock
SMOKE_RADIUS, SMOKE_SOOT, SMOKE_COAL = 5, 10, 40                     # SmokeScreenBlockEntity (seconds)
EMBER_DAMAGE, EMBER_BURN, EMBER_MINUTES, EMBER_MAX = 2, 3, 5, 8      # EmberBedBlock / EmberBedBlockEntity
FIRE_ARROW_BURN, PITCH_MB = 8, 50                                    # FireArrowItem

JETS = [t[0] + "_flame_jet_trap" for t in TIERS]
BLOCKS = JETS + ["napalm_pit", "incendiary_mine", "smoke_screen_generator", "ember_bed"]
ARROWS = ["pitch_arrow", "fire_arrow"]
TEX = "block/pyro/"
METALS = {"iron": (190, 190, 196), "bronze": (190, 122, 60), "steel": (112, 120, 132), "blazesteel": (150, 58, 40)}


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def plate(colour, seed, rim=0.7):
    rnd = random.Random(seed)
    img = canvas()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            put(img, [(x, y)], shade(colour, (rim if edge else 1) + rnd.uniform(-0.05, 0.05)))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(img, [(x, y)], shade(colour, 1.3))
    return img


def textures():
    for n, (tier, _, _, _) in enumerate(TIERS):
        side = plate(METALS[tier], 9100 + n)
        save(TEX + tier + "_flame_jet_side", side)
        for state, core in (("", (40, 30, 26)), ("_on", (255, 150, 40))):
            front = side.copy()
            rect(front, 4, 4, 11, 11, (52, 48, 48))
            rect(front, 6, 6, 9, 9, core)
            if state:
                put(front, [(7, 7), (8, 8)], (255, 230, 120))
            save(TEX + tier + "_flame_jet_front" + state, front)
    steel = (96, 100, 108)
    for state, fill in (("", (150, 100, 30)), ("_lit", (255, 140, 30))):
        rnd = random.Random(9110)
        top = plate(steel, 9111)
        for y in range(2, 14):
            for x in range(2, 14):
                put(top, [(x, y)], shade(fill, 1 + rnd.uniform(-0.2, 0.25 if state else 0.08)))
        save(TEX + "napalm_pit_top" + state, top)
    save(TEX + "napalm_pit_side", plate(steel, 9112))
    for state, lamp in (("", (90, 40, 30)), ("_armed", (240, 60, 30))):
        mine = plate((92, 86, 80), 9120)
        rect(mine, 5, 5, 10, 10, (150, 70, 30))
        rect(mine, 7, 7, 8, 8, lamp)
        save(TEX + "incendiary_mine" + state, mine)
    smoke = plate((118, 118, 122), 9130)
    save(TEX + "smoke_screen_side", smoke)
    top = smoke.copy()
    for y in range(4, 13, 2):
        rect(top, 3, y, 12, y, (34, 34, 36))
    save(TEX + "smoke_screen_top", top)
    for state, hot in (("", (70, 52, 46)), ("_lit", (255, 112, 24))):
        rnd = random.Random(9140)
        img = canvas()
        for y in range(16):
            for x in range(16):
                put(img, [(x, y)], shade((52, 38, 36), 1 + rnd.uniform(-0.25, 0.25)))
        for _ in range(30):
            x, y = rnd.randrange(1, 15), rnd.randrange(1, 15)
            put(img, [(x, y), (x + 1, y)], shade(hot, 1 + rnd.uniform(-0.2, 0.3)))
        save(TEX + "ember_bed" + state, img)
    for name, ramp in (("pitch_arrow", evenly("#14100C", "#3A2A18", "#6B4A26", "#A07840", "#D8B878")),
                       ("fire_arrow", evenly("#2A0C06", "#7A2008", "#D0501A", "#FF9A2A", "#FFE68A"))):
        save("item/pyro/" + name, recolour_stretched(minecraft_texture("item/arrow"), ramp))


# ---- Models ----------------------------------------------------------------------------------------------------------------

FACE_Y = {"north": 0, "east": 90, "south": 180, "west": 270}


def jet_models():
    for tier, _, _, _ in TIERS:
        bid = tier + "_flame_jet_trap"
        for state in ("", "_on"):
            dec.model("block/" + bid + state, {"parent": "minecraft:block/orientable", "textures": {
                "top": mod(TEX + tier + "_flame_jet_side"), "side": mod(TEX + tier + "_flame_jet_side"),
                "front": mod(TEX + tier + "_flame_jet_front" + state)}})
        variants = {}
        for facing, y in FACE_Y.items():
            for powered in (False, True):
                v = {"model": dec.mdl(bid + ("_on" if powered else ""))}
                if y:
                    v["y"] = y
                variants["facing=%s,powered=%s" % (facing, str(powered).lower())] = v
        dec.blockstate(bid, {"variants": variants})
        dec.item_model(bid, dec.mdl(bid))


def slab_model(name, height, top, side):
    dec.model("block/" + name, {"parent": "minecraft:block/block", "textures": {"t": top, "s": side, "particle": side}, "elements": [
        box([0, 0, 0], [16, height, 16], {"up": "#t", "down": "#s", "north": "#s", "east": "#s", "south": "#s", "west": "#s"})]})


def stateful(bid, prop, off, on):
    dec.blockstate(bid, {"variants": {prop + "=false": {"model": dec.mdl(off)}, prop + "=true": {"model": dec.mdl(on)}}})


def other_models():
    for state in ("", "_lit"):
        slab_model("napalm_pit" + state, 2, mod(TEX + "napalm_pit_top" + state), mod(TEX + "napalm_pit_side"))
        slab_model("ember_bed" + state, 4, mod(TEX + "ember_bed" + state), mod(TEX + "ember_bed"))
    stateful("napalm_pit", "lit", "napalm_pit", "napalm_pit_lit")
    stateful("ember_bed", "lit", "ember_bed", "ember_bed_lit")
    for state in ("", "_armed"):
        t = mod(TEX + "incendiary_mine" + state)
        dec.model("block/incendiary_mine" + state, {"parent": "minecraft:block/block", "textures": {"0": t, "particle": t}, "elements": [
            box([3, 0, 3], [13, 2, 13], "#0")]})
    stateful("incendiary_mine", "armed", "incendiary_mine", "incendiary_mine_armed")
    dec.model("block/smoke_screen_generator", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": mod(TEX + "smoke_screen_top"), "side": mod(TEX + "smoke_screen_side"), "bottom": mod(TEX + "smoke_screen_side")}})
    dec.blockstate("smoke_screen_generator", {"variants": {"": {"model": dec.mdl("smoke_screen_generator")}}})
    dec.item_model("napalm_pit", dec.mdl("napalm_pit"))
    dec.item_model("ember_bed", dec.mdl("ember_bed"))
    dec.item_model("incendiary_mine", dec.mdl("incendiary_mine_armed"))
    dec.item_model("smoke_screen_generator", dec.mdl("smoke_screen_generator"))
    for i in ARROWS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/pyro/" + i)}})
    for b in BLOCKS:
        dec.loot(b)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    for tier, _, _, _ in TIERS:
        metal = "#c:plates/iron" if tier == "iron" else "#createevenmorerecipes:gated/plates/" + tier
        shaped(tier + "_flame_jet_trap", [" F ", "PMP", "PTP"], {"F": "minecraft:flint", "P": metal, "M": "fire_mechanism",
                                                              "T": "create:fluid_tank"}, tier + "_flame_jet_trap")
    shaped("incendiary_mine", ["BPB", "GMG"], {"B": "minecraft:blaze_powder", "P": "#c:plates/iron", "G": "minecraft:gunpowder",
                                               "M": "fire_mechanism"}, "incendiary_mine", 4)
    shaped("smoke_screen_generator", ["PBP", "PCP", "PMP"], {"P": "#c:plates/iron", "B": "minecraft:iron_bars", "C": "minecraft:campfire",
                                                             "M": "fire_mechanism"}, "smoke_screen_generator")
    shaped("ember_bed", ["CCC", "NMN"], {"C": "minecraft:charcoal", "N": "minecraft:nether_bricks", "M": "fire_mechanism"}, "ember_bed", 4)
    shaped("napalm_pit", ["P P", "PCP", "PMP"], {"P": "#createevenmorerecipes:gated/plates/steel", "C": "minecraft:cauldron",
                                                 "M": "combustion_mechanism"}, "napalm_pit")
    recipe("filling/pyro/pitch_arrow", {"type": "create:filling", "ingredients": [{"item": "minecraft:arrow"}, fluid("pine_pitch", PITCH_MB)],
                                        "results": [{"id": mod("pitch_arrow")}]})
    shapeless("fire_arrow", ["pitch_arrow"] * 4 + ["minecraft:gunpowder"], "fire_arrow", 4)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS])
    append_tag(DATA / "minecraft/tags/item/arrows.json", [mod(a) for a in ARROWS])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in BLOCKS + ARROWS])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("pitch_arrow", "root", "own", "pitch_arrow", "task", "Tipped With Pitch", "Make Pitch Arrows"),
    ("flame_jet_trap", "fire_mechanism", "own", JETS, "task", "Stay Back", "Make a Flame Jet Trap"),
    ("incendiary_mine", "fire_mechanism", "place", "incendiary_mine", "task", "Hot Step", "Lay an Incendiary Mine"),
    ("smoke_screen_generator", "fire_mechanism", "place", "smoke_screen_generator", "task", "Now You Don't", "Place a Smoke Screen Generator"),
    ("ember_bed", "fire_mechanism", "place", "ember_bed", "task", "Walking on Coals", "Place an Ember Bed"),
    ("napalm_pit", "combustion_mechanism", "place", "napalm_pit", "goal", "Sticky Situation", "Place a Napalm Pit"),
]


# ---- Lang ------------------------------------------------------------------------------------------------------------------

def lang():
    L = {}

    def tip(prefix, summary, cond, beh):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond, beh), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I, P = "block." + MOD + ".", "item." + MOD + ".", MOD + ".pyro."
    for tier, name, reach, damage in TIERS:
        bid = tier + "_flame_jet_trap"
        L[B + bid] = name + " Flame Jet Trap"
        tip(B + bid, "A nozzle that breathes fire while powered.", ["Redstone", "Wrench"],
            ["Burns %d mB of fuel per burst: a %d block flame, %d damage." % (JET_COST, reach, damage), "Cycles who it targets."])
    L[B + "napalm_pit"] = "Napalm Pit"
    L[B + "incendiary_mine"] = "Incendiary Mine"
    L[B + "smoke_screen_generator"] = "Smoke Screen Generator"
    L[B + "ember_bed"] = "Ember Bed"
    L[I + "pitch_arrow"] = "Pitch Arrow"
    L[I + "fire_arrow"] = "Fire Arrow"
    tip(B + "napalm_pit", "A shallow pit of Napalm that goes up when stepped in.", ["Stepped in or powered", "Pipe or bucket"],
        ["%d mB burns for %d s, setting targets alight." % (PIT_COST, PIT_SECONDS), "Holds 2000 mB of Napalm."])
    tip(B + "incendiary_mine", "A landmine that burns instead of blasting.", ["Stepped on", "Right-click with Gunpowder"],
        ["Sets everything within %d blocks alight." % MINE_RADIUS, "Re-arms it."])
    tip(B + "smoke_screen_generator", "Hides an area in thick smoke.", ["Powered and fuelled"],
        ["Blinds everything within %d blocks; mobs lose their target." % SMOKE_RADIUS])
    tip(B + "ember_bed", "A bed of embers that burns whoever walks on it.", ["Coal or Charcoal, then light it"],
        ["Each burns %d min; holds %d." % (EMBER_MINUTES, EMBER_MAX)])
    L[P + "pitch_arrow_hint"] = "Burning: sets what it hits alight"
    L[P + "fire_arrow_hint"] = "Burns %d s and lights where it lands" % FIRE_ARROW_BURN
    G = MOD + ".goggles.pyro."
    L[G + "flame_jet"] = "Flame Jet Trap"
    L[G + "napalm_pit"] = "Napalm Pit"
    L[G + "smoke_screen"] = "Smoke Screen Generator"
    L[G + "ember_bed"] = "Ember Bed"

    K = MOD + ".info.pyro."
    L[K + "flame_jet_trap"] = ("Holds 2000 mB of fuel: a fuel gas, diesel, kerosene, petrol, naphtha, napalm, oil, alcohol or lava. While "
                               "powered it burns %d mB every %d ticks as a flame that stops at the first solid block: Iron %d blocks and %d "
                               "damage, Bronze %d and %d, Steel %d and %d, Blazesteel %d and %d, plus %d s of burning. It places no fire. "
                               "Wrench to change who it targets; the comparator reads the fuel." %
                               ((JET_COST, JET_INTERVAL) + tuple(v for t in TIERS for v in t[2:]) + (JET_BURN,)))
    L[K + "napalm_pit"] = ("Holds 2000 mB of Napalm. When a target steps in, or on a redstone signal, %d mB burn for %d s: targets within "
                           "2.5 blocks of its centre take %d damage twice a second and burn for %d s. It places no fire. Wrench to change who it targets." %
                           (PIT_COST, PIT_SECONDS, PIT_DAMAGE, PIT_BURN))
    L[K + "incendiary_mine"] = ("Goes off under a target: everything within %d blocks takes %d damage and burns for %d s, and up to %d fires "
                                "are scattered (none when explosiveBlockDamage is off). Disarm with Wire Cutters, re-arm with Gunpowder." %
                                (MINE_RADIUS, MINE_DAMAGE, MINE_BURN, MINE_FIRES))
    L[K + "smoke_screen_generator"] = ("Feed it Soot (%d s each), coal or charcoal (%d s each) by hand or hopper and give it a redstone signal: "
                                       "everything within %d blocks, friend or foe, is blinded and mobs there lose their target." %
                                       (SMOKE_SOOT, SMOKE_COAL, SMOKE_RADIUS))
    L[K + "ember_bed"] = ("Right-click with coal or charcoal (%d min each, %d at most), then light it with any ignition tool. Targets walking on "
                          "it take %d damage and burn for %d s. An Ash Pan below collects its ash and soot." %
                          (EMBER_MINUTES, EMBER_MAX, EMBER_DAMAGE, EMBER_BURN))
    L[K + "pitch_arrow"] = "An arrow dipped in pine pitch (%d mB in a Spout). It flies burning and sets what it hits alight; water puts it out." % PITCH_MB
    L[K + "fire_arrow"] = ("A Pitch Arrow with gunpowder: burns its target for %d s and, where it hits a block, lights campfires, Fire Pits and "
                           "other fires, or starts a fire." % FIRE_ARROW_BURN)
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    jet_models()
    other_models()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 9: assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
