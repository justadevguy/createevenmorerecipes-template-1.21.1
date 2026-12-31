#!/usr/bin/env python3
"""Fast Travel chat 10 (wearables): item textures and models, recipes, block and item tags, advancements and lang of the
skates, Rail Grinders, Magnet Boots and the two Grappling Hook tiers (never hand-edit them;
guide/systems/fast-travel.md).

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat10.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from SkatesItem, WearableTicks and
GrapplingHookItem.
"""

import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import genlib as g  # noqa: E402
from gen_travel_chat1 import advancement  # noqa: E402

OUTLINE = (38, 34, 34, 255)
LEATHER = ((96, 62, 36, 255), (146, 100, 60, 255))
IRON = ((150, 154, 162, 255), (216, 220, 226, 255))
STEEL = ((80, 96, 120, 255), (146, 166, 196, 255))
TITANIUM = ((150, 140, 168, 255), (222, 214, 236, 255))
BRASS = ((180, 132, 48, 255), (242, 204, 104, 255))


def boot(body, sole):
    """One side-view boot in the upper part of the icon; the sole gear goes underneath."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(4, 1), (9, 1), (9, 6), (13, 8), (13, 10), (4, 10)], fill=body[0], outline=OUTLINE)
    d.line([(5, 2), (5, 9)], fill=body[1])
    d.line([(4, 3), (9, 3)], fill=sole[0])
    return img, d


def skates(wheel, body):
    img, d = boot(body, wheel)
    d.line([(3, 11), (13, 11)], fill=OUTLINE)
    for x in (3, 7, 11):
        d.ellipse([x, 12, x + 2, 14], fill=wheel[1], outline=OUTLINE)
    return img


def grinders():
    img, d = boot(LEATHER, BRASS)
    d.rectangle([3, 11, 13, 12], fill=BRASS[1], outline=OUTLINE)
    d.line([(1, 14), (14, 14)], fill=IRON[0])
    for x in (2, 5):
        d.point((x, 13), fill=(255, 190, 60, 255))
    return img


def magnet_boots():
    img, d = boot(STEEL, IRON)
    d.rectangle([3, 11, 13, 13], fill=(190, 52, 46, 255), outline=OUTLINE)
    d.rectangle([3, 11, 5, 13], fill=IRON[1], outline=OUTLINE)
    d.rectangle([11, 11, 13, 13], fill=IRON[1], outline=OUTLINE)
    return img


def hook(metal, cord):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line([(1, 14), (5, 13), (4, 10), (9, 7)], fill=cord)
    d.line([(8, 8), (12, 4)], fill=metal[0], width=2)
    d.line([(12, 4), (8, 2), (7, 4)], fill=metal[1])
    d.line([(12, 4), (14, 8), (12, 9)], fill=metal[1])
    d.line([(12, 4), (14, 1)], fill=metal[1])
    return img


ICONS = {
    "roller_skates": skates(IRON, LEATHER),
    "steel_skates": skates(STEEL, STEEL),
    "rail_grinders": grinders(),
    "magnet_boots": magnet_boots(),
    "steel_grappling_hook": hook(STEEL, LEATHER[1]),
    "titanium_grappling_hook": hook(TITANIUM, BRASS[1]),
}


def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/plates/steel" % g.MOD
    titanium = "#%s:gated/plates/titanium" % g.MOD
    andesite, boots = "andesite_mechanism", "minecraft:iron_boots"
    brass, precision = "#c:plates/brass", "create:precision_mechanism"
    g.shapeless(base + "roller_skates", [andesite, boots, "create:cogwheel", "create:cogwheel", "create:andesite_alloy"],
                "roller_skates")
    g.shapeless(base + "steel_skates", ["roller_skates", andesite, steel, steel], "steel_skates")
    g.shapeless(base + "rail_grinders", [precision, boots, brass, brass], "rail_grinders")
    g.shapeless(base + "magnet_boots", [precision, boots, "create:electron_tube", "create:electron_tube"], "magnet_boots")
    g.shapeless(base + "steel_grappling_hook", ["grappling_hook", andesite, steel, steel], "steel_grappling_hook")
    g.shapeless(base + "titanium_grappling_hook",
                ["steel_grappling_hook", "thermal_mechanism", titanium, titanium], "titanium_grappling_hook")


def tags():
    roads = [g.ref(n + s) for n in ("asphalt", "rolled_asphalt") for s in ("", "_slab", "_stairs")]
    roads += [g.ref(n) for n in ("moving_walkway", "express_walkway", "escalator")]
    roads += ["minecraft:smooth_stone", "minecraft:smooth_stone_slab", "#minecraft:stone_bricks"]
    g.own_tag("block/skate_surfaces", roads)
    g.own_tag("block/magnetic_surfaces", [
        "#c:storage_blocks/iron", *[g.ref(n) for n in ("iron_sheet_block", "steel_sheet_block", "steel_casing",
                                               "cast_iron_sheet_block", "cast_iron_casing")], "minecraft:iron_bars", "minecraft:iron_door",
        "minecraft:iron_trapdoor", "#minecraft:anvil", "create:industrial_iron_block", "create:metal_girder"])
    g.tag("minecraft:item/foot_armor", [g.ref(n) for n in ("roller_skates", "steel_skates", "rail_grinders", "magnet_boots")])


def lang():
    items = {
        "roller_skates": ("Roller Skates", "Wheels for your feet.", ("When worn", "Faster, above all on roads."),
            "Wear them as boots. 60%% faster on asphalt, smooth stone, stone bricks, walkways and escalators, and 10%% "
            "faster on other ground."),
        "steel_skates": ("Steel Skates", "Fast skates that hop kerbs.", ("When worn", "Faster; steps up whole blocks."),
            "Wear them as boots. 90%% faster on asphalt, smooth stone, stone bricks, walkways and escalators, 20%% faster "
            "elsewhere, and you roll up one-block steps without jumping."),
        "rail_grinders": ("Rail Grinders", "Grind rails and cables.", ("Sprint onto a rail", "Grind along it."),
            "Wear them as boots. Sprint onto any rail to slide along it, speeding up to 14 blocks a second; sneak to get "
            "off, jump to hop. R-Click a Cable Anchor with an empty hand to grind down its cable."),
        "magnet_boots": ("Magnet Boots", "Walk up iron and steel.", ("Walk into metal", "Climb; sneak to hold."),
            "Wear them as boots. Push against solid iron or steel (Blocks of Iron, sheet blocks, casings), iron bars, doors, anvils, industrial iron or metal "
            "girders to climb them; sneak to hang on, or let go to slide down slowly. Standing on them, you cannot be "
            "knocked back."),
        "steel_grappling_hook": ("Steel Grappling Hook", "A longer, stronger hook.", ("R-Click a block", "Fly to it."),
            "Reaches 32 blocks, pulls harder than the Grappling Hook and is ready again after 1.25 seconds."),
        "titanium_grappling_hook": ("Titanium Grappling Hook", "The longest reach.", ("R-Click a block", "Fly to it."),
            "Reaches 48 blocks, pulls hardest and is ready again after 1 second."),
    }
    entries = {}
    for item, (name, summary, pair, info) in items.items():
        key = "item.%s.%s" % (g.MOD, item)
        entries[key] = name
        entries.update(g.tooltip(key, summary, pair))
        entries["createevenmorerecipes.info.travel." + item] = info
    for adv, title, desc in (("skates", "Roll Out", "Make Roller Skates or Rail Grinders"),
                             ("grapples", "Hook, Line", "Make a Steel Grappling Hook")):
        entries["advancements.%s.kinetic.%s.title" % (g.MOD, adv)] = title
        entries["advancements.%s.kinetic.%s.description" % (g.MOD, adv)] = desc
    g.lang(entries)


def main():
    for name, img in ICONS.items():
        g.save_texture("item/" + name, img)
        g.flat_item(name)
    recipes()
    tags()
    advancement("skates", "walkways", "roller_skates", ["roller_skates", "rail_grinders"])
    advancement("grapples", "skates", "steel_grappling_hook", ["steel_grappling_hook"])
    lang()
    print("Wrote the Fast Travel chat 10 assets and data.")


if __name__ == "__main__":
    main()
