#!/usr/bin/env python3
"""Pyro update, chat 8 (Fire Safety): the Fire Extinguisher (Fire Foam), the Heat Detector (analogue heat reading), the Firebreak
(no fire in a cube around it, `FireBlockFirebreakMixin`), the Fire Suit (4 pieces), the Fire Control Panel (links detectors to sirens,
sprinklers and beacons) and the Flare Gun. Writes textures (Pillow, seeded; the suit is a recolour of the iron armour), models,
blockstates, loot tables, recipes, tags, lang, JEI info text and the advancements added to the `pyro/` tree. Never hand-edit what it
writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/pyro/gen_pyro_chat8.py   (after gen_pyro_chat1.py: helpers, root advancement)
Numbers below are quoted in lang, JEI and the guide and mirrored by `pyro/safety/` (`FireExtinguisherItem`, `HeatDetectorBlock`,
`Firebreaks`, `FireSuit`, `FireControlPanelBlockEntity`, `FlareGunItem`): change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from pyro_common import DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, mod, write_lang  # noqa: E402
from gen_pyro_chat1 import canvas, put, rect, save, shade, shaped  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from gen_calloy import evenly, recolour_stretched  # noqa: E402
from workshop_common import box, minecraft_texture, save_texture  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
EXT_CAPACITY, EXT_COST, EXT_REACH, EXT_COOLDOWN, EXT_WATER_DAMAGE = 2000, 25, 6, 10, 3     # FireExtinguisherItem
DET_INTERVAL, DET_RADIUS = 40, 3                                                           # HeatDetectorBlock
DET_LAVA, DET_FIRE, DET_FLAME, DET_FURNACE, DET_MAGMA = 15, 12, 8, 6, 4
FIREBREAK_RADIUS = 6                                                                       # Firebreaks.RADIUS
SUIT_CUT, SUIT_BURN_TICKS = 20, 20                                                         # FireSuit: percent per piece, full-set burn cap
PANEL_LINKS, PANEL_RANGE, PANEL_INTERVAL, PANEL_DRIVE = 16, 32, 20, 60                     # FireControlPanelBlockEntity
GUN_DURABILITY, GUN_COOLDOWN = 128, 20                                                     # FlareGunItem

BLOCKS = ["heat_detector", "firebreak", "fire_control_panel"]
SUIT = [("helmet", "fire_suit_hood", "Fire Suit Hood"), ("chestplate", "fire_suit_jacket", "Fire Suit Jacket"),
        ("leggings", "fire_suit_trousers", "Fire Suit Trousers"), ("boots", "fire_suit_boots", "Fire Suit Boots")]
ITEMS = ["fire_extinguisher", "flare_gun"]
TEX_BLOCK = "block/pyro/"
SUIT_RAMP = evenly("#3A2A1E", "#7A5634", "#C08A4C", "#E8C27E", "#FFF2CE")


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def firebreak_texture():
    rnd = random.Random(8101)
    img = canvas()
    rect(img, 0, 0, 15, 15, (196, 188, 172))                 # the pale mortar
    for row in range(4):
        y0 = row * 4
        off = 0 if row % 2 == 0 else 4
        for bx in range(-1, 3):
            x0 = bx * 8 + off
            for y in range(y0, y0 + 3):
                for x in range(x0, x0 + 7):
                    if 0 <= x < 16:
                        put(img, [(x, y)], shade((150, 58, 42), 1 + rnd.uniform(-0.1, 0.1)))
    rect(img, 0, 7, 15, 8, (236, 236, 230))                   # the white retardant band
    for x in range(0, 16, 3):
        put(img, [(x, 7)], (210, 212, 206))
    save(TEX_BLOCK + "firebreak", img)


def panel_textures():
    rnd = random.Random(8102)
    side = canvas()
    for y in range(16):
        for x in range(16):
            put(side, [(x, y)], shade((150, 36, 32), 1 + rnd.uniform(-0.06, 0.06)))
    rect(side, 0, 0, 15, 0, (96, 22, 20))
    rect(side, 0, 15, 15, 15, (96, 22, 20))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        put(side, [(x, y)], (190, 190, 196))                  # rivets
    save(TEX_BLOCK + "fire_control_panel_side", side)
    for state, lamp in (("", (90, 30, 26)), ("_alarm", (255, 90, 60))):
        front = side.copy()
        rect(front, 2, 2, 13, 13, (40, 40, 44))               # the black face
        for i, x in enumerate((3, 6, 9, 12)):                 # four zone lamps
            colour = lamp if (state and i % 2 == 0) else ((60, 160, 70) if not state else (255, 200, 80))
            put(front, [(x, 4), (x + 1, 4), (x, 5), (x + 1, 5)], colour)
        rect(front, 4, 8, 11, 9, (200, 200, 190))             # the label strip
        put(front, [(5, 11), (6, 11), (9, 11), (10, 11)], (220, 40, 30))   # the two push buttons
        put(front, [(5, 12), (6, 12), (9, 12), (10, 12)], (160, 28, 22))
        save(TEX_BLOCK + "fire_control_panel_front" + state, front)


def detector_textures():
    for state, core in (("", (120, 70, 40)), ("_hot", (255, 120, 40))):
        img = canvas()
        rect(img, 0, 0, 15, 15, (214, 186, 120))              # brass shell
        for x in range(16):
            put(img, [(x, 0), (x, 15)], (170, 140, 80))
        for y in range(16):
            put(img, [(0, y), (15, y)], (170, 140, 80))
        rect(img, 5, 5, 10, 10, (70, 60, 50))                  # the sensing bulb
        rect(img, 6, 6, 9, 9, core)
        put(img, [(7, 7)], shade(core, 1.25))
        save(TEX_BLOCK + "heat_detector" + state, img)


def extinguisher_item():
    img = canvas()
    rect(img, 5, 4, 10, 14, (196, 32, 28))                    # the cylinder
    rect(img, 5, 4, 5, 14, (232, 70, 60))
    rect(img, 10, 4, 10, 14, (130, 20, 18))
    rect(img, 5, 9, 10, 10, (236, 236, 230))                  # the label band
    rect(img, 6, 2, 9, 3, (60, 60, 64))                       # the valve head
    rect(img, 9, 1, 12, 1, (40, 40, 44))                      # the handle
    put(img, [(11, 3), (12, 4), (12, 5), (13, 6), (13, 7)], (30, 30, 32))   # the hose
    put(img, [(13, 8), (14, 8)], (90, 90, 96))                # the nozzle
    put(img, [(5, 15), (10, 15)], (70, 16, 14))
    save("item/pyro/fire_extinguisher", img)


def flare_gun_item():
    img = canvas()
    rect(img, 3, 5, 13, 7, (236, 120, 30))                    # the wide barrel
    rect(img, 3, 5, 13, 5, (255, 170, 80))
    rect(img, 12, 4, 13, 8, (200, 92, 20))                    # the muzzle
    rect(img, 4, 8, 7, 9, (200, 92, 20))                      # the frame
    rect(img, 4, 10, 6, 14, (70, 52, 40))                     # the grip
    rect(img, 4, 10, 4, 14, (100, 76, 58))
    put(img, [(8, 9), (8, 10), (7, 10)], (40, 40, 44))        # the trigger guard
    put(img, [(2, 5), (2, 6)], (60, 60, 64))                  # the hammer
    save("item/pyro/flare_gun", img)


def suit_textures():
    for piece, iid, _ in SUIT:
        recolour_stretched(minecraft_texture("item/iron_%s" % piece), SUIT_RAMP).save(Path(TEX_ITEM_DIR) / ("%s.png" % iid))
    for layer in (1, 2):
        save_texture("models/armor/fire_suit_layer_%d" % layer, recolour_stretched(minecraft_texture("models/armor/iron_layer_%d" % layer), SUIT_RAMP))


TEX_ITEM_DIR = str(Path(__file__).resolve().parents[2] / "src/main/resources/assets/createevenmorerecipes/textures/item/pyro")


def textures():
    Path(TEX_ITEM_DIR).mkdir(parents=True, exist_ok=True)
    firebreak_texture()
    panel_textures()
    detector_textures()
    extinguisher_item()
    flare_gun_item()
    suit_textures()


# ---- Models ----------------------------------------------------------------------------------------------------------------

FLOOR_Y = {"north": 0, "east": 90, "south": 180, "west": 270}
CEILING_Y = {"north": 180, "east": 270, "south": 0, "west": 90}


def detector_models():
    for state in ("", "_hot"):
        t = mod(TEX_BLOCK + "heat_detector" + state)
        dec.model("block/heat_detector" + state, {"parent": "minecraft:block/block", "textures": {"0": t, "particle": t}, "elements": [
            box([4, 0, 4], [12, 2, 12], "#0", name="base"), box([5, 2, 5], [11, 3, 11], "#0", name="bulb")]})
    variants = {}
    for face, (xrot, ymap) in (("floor", (0, FLOOR_Y)), ("wall", (90, FLOOR_Y)), ("ceiling", (180, CEILING_Y))):
        for facing, y in ymap.items():
            for hot in (False, True):
                v = {"model": dec.mdl("heat_detector_hot" if hot else "heat_detector")}
                if xrot:
                    v["x"] = xrot
                if y:
                    v["y"] = y
                variants["face=%s,facing=%s,hot=%s" % (face, facing, str(hot).lower())] = v
    dec.blockstate("heat_detector", {"variants": variants})
    dec.item_model("heat_detector", dec.mdl("heat_detector"))


def panel_models():
    for state in ("", "_alarm"):
        dec.model("block/fire_control_panel" + state, {"parent": "minecraft:block/orientable", "textures": {
            "top": mod(TEX_BLOCK + "fire_control_panel_side"), "side": mod(TEX_BLOCK + "fire_control_panel_side"),
            "front": mod(TEX_BLOCK + "fire_control_panel_front" + state)}})
    variants = {}
    for facing, y in FLOOR_Y.items():
        for alarm in (False, True):
            v = {"model": dec.mdl("fire_control_panel_alarm" if alarm else "fire_control_panel")}
            if y:
                v["y"] = y
            variants["alarm=%s,facing=%s" % (str(alarm).lower(), facing)] = v
    dec.blockstate("fire_control_panel", {"variants": variants})
    dec.item_model("fire_control_panel", dec.mdl("fire_control_panel"))


def other_models():
    dec.model("block/firebreak", {"parent": "minecraft:block/cube_all", "textures": {"all": mod(TEX_BLOCK + "firebreak")}})
    dec.blockstate("firebreak", {"variants": {"": {"model": dec.mdl("firebreak")}}})
    dec.item_model("firebreak", dec.mdl("firebreak"))
    for i in ITEMS + [iid for _, iid, _ in SUIT]:
        parent = "minecraft:item/handheld" if i == "flare_gun" else "minecraft:item/generated"
        asset("models/item/%s.json" % i, {"parent": parent, "textures": {"layer0": mod("item/pyro/" + i)}})
    for b in BLOCKS:
        dec.loot(b)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def recipes():
    # Fire gated (Fire Mechanism)
    shaped("fire_extinguisher", [" T ", "PMP", "PBP"], {"T": "create:fluid_pipe", "P": "#c:plates/iron", "M": "fire_mechanism",
                                                        "B": "minecraft:bucket"}, "fire_extinguisher")
    shaped("heat_detector", ["CQC", "RMR"], {"C": "#c:plates/copper", "Q": "minecraft:quartz", "R": "minecraft:redstone", "M": "fire_mechanism"},
           "heat_detector", 2)
    shaped("firebreak", ["BGB", "GMG", "BGB"], {"B": "minecraft:bricks", "G": "minecraft:gravel", "M": "fire_mechanism"}, "firebreak", 8)
    shaped("flare_gun", ["PPF", " MW"], {"P": "#c:plates/iron", "F": "minecraft:flint", "M": "fire_mechanism", "W": "#minecraft:planks"}, "flare_gun")
    # Combustion gated
    shaped("fire_control_panel", ["PLP", "RMR", "PCP"], {"P": "#createevenmorerecipes:gated/plates/steel", "L": "minecraft:redstone_lamp",
                                                         "R": "minecraft:comparator", "M": "combustion_mechanism", "C": "create:brass_casing"},
           "fire_control_panel")
    # Fire Suit: ungated, Frontier-safe (Hardened Leather, wool, a glass visor)
    key = {"L": "hardened_leather", "W": "#minecraft:wool", "G": "minecraft:glass_pane"}
    shaped("fire_suit_hood", ["LLL", "LGL"], key, "fire_suit_hood")
    shaped("fire_suit_jacket", ["L L", "LWL", "LLL"], key, "fire_suit_jacket")
    shaped("fire_suit_trousers", ["LLL", "W W", "L L"], key, "fire_suit_trousers")
    shaped("fire_suit_boots", ["L L", "W W"], key, "fire_suit_boots")


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS])
    mc = DATA / "minecraft/tags/item/enchantable"
    for (_, iid, _), tag in zip(SUIT, ("head_armor", "chest_armor", "leg_armor", "foot_armor")):
        append_tag(mc / ("%s.json" % tag), [mod(iid)])
    append_tag(DATA / "minecraft/tags/item/enchantable/durability.json", [mod("flare_gun")])
    append_tag(MODID_DATA / "tags/item/pyro_items.json", [mod(i) for i in BLOCKS + ITEMS] + [mod(iid) for _, iid, _ in SUIT])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("fire_extinguisher", "fire_mechanism", "own", "fire_extinguisher", "task", "Put It Out", "Make a Fire Extinguisher"),
    ("heat_detector", "fire_mechanism", "place", "heat_detector", "task", "Feeling the Heat", "Place a Heat Detector"),
    ("firebreak", "fire_mechanism", "place", "firebreak", "task", "Line in the Ash", "Place a Firebreak: no fire within %d blocks" % FIREBREAK_RADIUS),
    ("flare_gun", "fire_mechanism", "own", "flare_gun", "task", "Mayday", "Make a Flare Gun"),
    ("fire_suit", "root", "all", [iid for _, iid, _ in SUIT], "goal", "Fireproof", "Have all four pieces of the Fire Suit"),
    ("fire_control_panel", "combustion_mechanism", "place", "fire_control_panel", "goal", "Command Centre", "Place a Fire Control Panel"),
]


# ---- Lang ------------------------------------------------------------------------------------------------------------------

def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I, P = "block." + MOD + ".", "item." + MOD + ".", MOD + ".pyro."
    L[B + "heat_detector"] = "Heat Detector"
    L[B + "firebreak"] = "Firebreak"
    L[B + "fire_control_panel"] = "Fire Control Panel"
    L[I + "fire_extinguisher"] = "Fire Extinguisher"
    L[I + "flare_gun"] = "Flare Gun"
    for _, iid, name in SUIT:
        L[I + iid] = name
        tip(I + iid, "Part of the Fire Suit: Hardened Leather lined with wool.", ["Worn"],
            ["Cuts fire, lava and burning damage by %d%%%% per piece; the full set puts you out after 1 s." % SUIT_CUT])

    tip(B + "heat_detector", "Gives a redstone signal as strong as the hottest thing near it.", ["Every %d s" % (DET_INTERVAL // 20), "Right-click"],
        ["Reads a %dx%dx%d cube: lava %d, fire or a burning mob %d, a lit campfire or open fire %d, a lit furnace %d, magma %d, a heater "
         "its Burner Gauge value." % (2 * DET_RADIUS + 1, 2 * DET_RADIUS + 1, 2 * DET_RADIUS + 1, DET_LAVA, DET_FIRE, DET_FLAME, DET_FURNACE, DET_MAGMA),
         "Shows the reading."])
    tip(B + "firebreak", "A fire-retardant brick that keeps fire out of the area around it.", ["Placed"],
        ["No fire lives, spreads or burns a block within %d blocks (a cube)." % FIREBREAK_RADIUS])
    tip(B + "fire_control_panel", "Links detectors to sirens, sprinklers and beacons.", ["Sneak + right-click with the item", "A linked input trips"],
        ["Links a detector or output (up to %d, within %d blocks); in the air clears." % (PANEL_LINKS, PANEL_RANGE),
         "Alarm: redstone 15, sirens sound, sprinklers spray, beacons light."])
    tip(I + "fire_extinguisher", "A hand extinguisher of Fire Foam.", ["Right-click", "Right-click a tank of Fire Foam"],
        ["Sprays %d blocks ahead (%d mB): puts out fires, campfires, candles and burning mobs." % (EXT_REACH, EXT_COST), "Refills it."])
    tip(I + "flare_gun", "Fires Flare Cartridges far across the sky.", ["Right-click with a Flare Cartridge"],
        ["Shoots it; where it lands a Signal Flare burns and nearby mobs glow."])

    L[P + "firebreak_radius"] = "Keeps fire out within %s blocks"
    L[P + "heat_detector_reading"] = "Heat reading: %s / 15"
    L[P + "extinguisher_empty"] = "Out of Fire Foam"
    L[P + "extinguisher_foam"] = "Fire Foam: %s / %s mB"
    L[P + "flare_gun_empty"] = "No Flare Cartridge"
    L[P + "panel_linked"] = "Panel: %s new links (%s / %s), %s skipped (full or out of range)"
    L[P + "panel_alarm"] = "ALARM: %s inputs, %s outputs, %s tripped"
    L[P + "panel_clear"] = "All clear: %s inputs, %s outputs, %s tripped"
    L[P + "panel_unlink"] = "Unlinked %s (%s / %s)"
    L[P + "panel_full"] = "The panel holds %s links"
    L[P + "panel_link_input"] = "Linked %s as an input (%s / %s)"
    L[P + "panel_link_output"] = "Linked %s as an output (%s / %s)"
    L[P + "panel_cleared"] = "Panel links cleared"
    L[P + "panel_item_links"] = "Links stored: %s / %s"
    G = MOD + ".goggles.pyro."
    L[G + "fire_control"] = "Fire Control Panel"
    L[G + "panel_state_alarm"] = "ALARM"
    L[G + "panel_state_clear"] = "All clear"
    L[G + "panel_links"] = "Links: %s"
    L[G + "panel_inputs"] = "Inputs (tripped): %s"
    L[G + "panel_outputs"] = "Outputs: %s"

    K = MOD + ".info.pyro."
    L[K + "fire_extinguisher"] = ("Holds %d mB of Fire Foam (fill it with a Spout, or right-click a tank of foam). Right-click sprays a cone up to "
                                  "%d blocks ahead for %d mB (%d tick cooldown): fire blocks go out, lit campfires, candles, Tapers and Fire Pits / "
                                  "Bonfires / Fireplaces are put out (their fuel stays), burning mobs stop burning, mobs that water hurts take %d "
                                  "damage, and flammable vapour and Oil Slicks at the end of the spray are smothered." %
                                  (EXT_CAPACITY, EXT_REACH, EXT_COST, EXT_COOLDOWN, EXT_WATER_DAMAGE))
    L[K + "heat_detector"] = ("The analogue sibling of the Smoke Detector. Every %d s it reads the hottest thing in a %dx%dx%d cube around it and "
                              "gives that as a redstone signal on every side: lava %d, a fire block or a burning mob %d, a lit campfire or open fire %d, "
                              "a lit furnace %d, a magma block %d, a heater its Burner Gauge value (smouldering 4, kindled 8, seething 12, Ultra 15). "
                              "Right-click shows the reading." %
                              (DET_INTERVAL // 20, 2 * DET_RADIUS + 1, 2 * DET_RADIUS + 1, 2 * DET_RADIUS + 1, DET_LAVA, DET_FIRE, DET_FLAME,
                               DET_FURNACE, DET_MAGMA))
    L[K + "firebreak"] = ("While a Firebreak is loaded, fire cannot live within %d blocks of it (a %dx%dx%d cube): a fire block there goes out on its "
                          "next tick, fire never spreads into the cube and no block in it burns away. Campfires, Fire Pits and furnaces are not fire "
                          "blocks and keep burning." % (FIREBREAK_RADIUS, 2 * FIREBREAK_RADIUS + 1, 2 * FIREBREAK_RADIUS + 1, 2 * FIREBREAK_RADIUS + 1))
    L[K + "fire_control_panel"] = ("Hold the panel and sneak + right-click blocks to link them (again to unlink, up to %d): any redstone source is an "
                                   "input (Smoke, Heat and Gas Detectors, levers), Factory Sirens, Sprinklers and Warning Beacons are outputs. Place it "
                                   "within %d blocks of its links (sneak + right-click a placed panel with a linking panel to add more). Every %d s "
                                   "it checks its inputs; while one gives a signal it is in alarm: redstone 15 on every side, sirens sound, sprinklers "
                                   "spray whatever their mode, beacons light. The comparator reads how many inputs are tripped." %
                                   (PANEL_LINKS, PANEL_RANGE, PANEL_INTERVAL // 20))
    L[K + "flare_gun"] = ("Fires a Flare Cartridge from your off hand or inventory much further than a throw. Where it lands a Signal Flare burns "
                          "and mobs nearby glow. %d shots, %d s cooldown." % (GUN_DURABILITY, GUN_COOLDOWN // 20))
    L[K + "fire_suit"] = ("Four pieces of Hardened Leather lined with wool, light as leather armour (the items do not burn). Each piece worn cuts "
                          "fire, lava, burning and magma damage by %d%%%%; with the full set you burn for at most 1 s." % SUIT_CUT)
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    detector_models()
    panel_models()
    other_models()
    recipes()
    tags()
    write_lang(lang())
    print("pyro chat 8: assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()
