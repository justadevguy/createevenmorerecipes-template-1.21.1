#!/usr/bin/env python3
"""Fast Travel chat 8 (walkways and lifts): textures (belts are animated), models, blockstates, loot, recipes, tags,
advancements and lang of the two Moving Walkways, Escalator, Paternoster Lift, Passenger Tube, Tube Station, Slide Pole
and Spiral Chute (never hand-edit them; guide/systems/fast-travel.md).

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat8.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from Walks, PaternosterBlock,
SlidePoleBlock, SpiralChuteBlock and TubeStationBlockEntity.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from genlib import (ASSETS, MOD, block_item, box, lang, loot, ref, save_texture, shapeless, tag, tooltip,  # noqa: E402
                    write_json, write_model)
from gen_travel_chat1 import advancement, panel, tex  # noqa: E402
from PIL import Image  # noqa: E402

BLOCKS = ("moving_walkway", "express_walkway", "escalator", "paternoster_lift", "passenger_tube", "tube_station",
          "slide_pole", "spiral_chute")
HORIZONTAL = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
BELTS = {"belt": ((30, 30, 34), (210, 168, 70)), "express_belt": ((28, 34, 52), (120, 200, 240))}


# ---- Textures -------------------------------------------------------------------------------------------------------

def chevrons(dark, light, frame):
    """A belt with arrows pointing down the texture, moved `frame` pixels that way."""
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            v = (y - frame + abs(x - 7 if x <= 7 else x - 8)) % 8
            colour = light if v in (0, 1) and 2 <= x <= 13 else dark
            if x in (0, 15):
                colour = (90, 90, 98)
            img.putpixel((x, y), colour + (255,))
    return img


def animated(name, frames):
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, frame in enumerate(frames):
        strip.paste(frame, (0, 16 * i))
    save_texture("block/travel/" + name, strip)
    write_json(ASSETS / ("textures/block/travel/%s.png.mcmeta" % name), {"animation": {"frametime": 2}})


def textures():
    for name, (dark, light) in BELTS.items():
        save_texture("block/travel/%s_still" % name, chevrons(dark, light, 0))
        animated(name + "_down", [chevrons(dark, light, i) for i in range(8)])
        if name != "express_belt":  # the Express Walkway only uses the other two
            animated(name + "_up", [chevrons(dark, light, i).transpose(Image.FLIP_TOP_BOTTOM) for i in range(8)])
    save_texture("block/travel/walk_side", panel((58, 60, 68), (128, 132, 144), 380, (34, 36, 42)))
    save_texture("block/travel/lift", panel((110, 76, 38), (178, 132, 74), 381, (60, 40, 18)))
    save_texture("block/travel/tube_station", panel((150, 112, 40), (226, 188, 92), 382, (92, 66, 24)))
    save_texture("block/travel/pole", panel((150, 30, 30), (236, 90, 80), 383))
    save_texture("block/travel/chute", panel((82, 104, 112), (158, 188, 196), 384, (46, 62, 70)))
    glass = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            glass.putpixel((x, y), (170, 130, 60, 255))
    for i in range(3, 8):
        glass.putpixel((i, 10 - i), (220, 245, 250, 255))
    for i in range(9, 12):
        glass.putpixel((i, 20 - i), (220, 245, 250, 255))
    save_texture("block/travel/tube_glass", glass)


# ---- Models ---------------------------------------------------------------------------------------------------------

def belt_box(frm, to, face):
    element = box(frm, to, "#side")
    element["faces"][face]["texture"] = "#belt"
    return element


def model(name, textures_, elements, **extra):
    textures_ = dict(textures_, particle=next(iter(textures_.values())))
    write_model(name, dict({"parent": "minecraft:block/block", "textures": textures_, "elements": elements}, **extra))


def variants(name, entries):
    write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": entries})


def turned(model_name, y):
    out = {"model": ref(model_name)}
    if y:
        out["y"] = y % 360
    return out


def walkway(name, belt):
    for suffix, sheet in (("block", "_still"), ("moving", "_down")):
        model("block/%s/%s" % (name, suffix), {"side": tex("walk_side"), "belt": tex(belt + sheet)},
              [belt_box((0, 0, 0), (16, 4, 16), "up")])
    entries = {}
    # The belt scrolls south in the unrotated model; positive rotation carries south (axis Z) or east (axis X).
    for facing, _ in HORIZONTAL:
        along_x = facing in ("east", "west")
        for flow, suffix, turn in (("still", "block", 0), ("forward", "moving", 0), ("back", "moving", 180)):
            entries["facing=%s,flow=%s" % (facing, flow)] = turned(
                "block/%s/%s" % (name, suffix), turn + (270 if along_x else 0))
    variants(name, entries)


def escalator():
    for suffix, sheet in (("block", "_still"), ("up", "_up"), ("down", "_down")):
        model("block/escalator/" + suffix, {"side": tex("walk_side"), "belt": tex("belt" + sheet)},
              [belt_box((0, 0, 0), (16, 8, 16), "up"), belt_box((0, 8, 0), (16, 16, 8), "up")])
    entries = {}
    for facing, y in HORIZONTAL:
        positive = facing in ("east", "south")
        for flow in ("still", "forward", "back"):
            suffix = "block" if flow == "still" else "up" if (flow == "forward") == positive else "down"
            entries["facing=%s,flow=%s" % (facing, flow)] = turned("block/escalator/" + suffix, y)
    variants("escalator", entries)


def paternoster():
    # Open to the north; the belt on the back wall scrolls up when the rotation is positive.
    for suffix, sheet in (("block", "_still"), ("forward", "_up"), ("back", "_down")):
        model("block/paternoster_lift/" + suffix, {"side": tex("lift"), "belt": tex("belt" + sheet)},
              [belt_box((1, 0, 14), (15, 16, 16), "north"), box((0, 0, 12), (1, 16, 16), "#side"),
               box((15, 0, 12), (16, 16, 16), "#side"), box((1, 0, 12), (15, 1, 14), "#side")])
    entries = {}
    for facing, y in HORIZONTAL:
        for flow, suffix in (("still", "block"), ("forward", "forward"), ("back", "back")):
            entries["facing=%s,flow=%s" % (facing, flow)] = turned("block/paternoster_lift/" + suffix, y)
    variants("paternoster_lift", entries)


def tube():
    model("block/passenger_tube/core", {"glass": tex("tube_glass")}, [box((3, 3, 3), (13, 13, 13), "#glass")],
          render_type="minecraft:cutout")
    model("block/passenger_tube/arm", {"glass": tex("tube_glass")},
          [box((3, 3, 0), (13, 13, 3), "#glass", faces=("east", "west", "up", "down", "north"))],
          render_type="minecraft:cutout")
    model("block/passenger_tube/block", {"glass": tex("tube_glass")}, [box((3, 3, 0), (13, 13, 16), "#glass")],
          render_type="minecraft:cutout")
    parts = [{"apply": {"model": ref("block/passenger_tube/core")}}]
    for side, turn in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
                       ("up", {"x": 270}), ("down", {"x": 90})):
        parts.append({"when": {side: "true"}, "apply": {"model": ref("block/passenger_tube/arm"), **turn}})
    write_json(ASSETS / "blockstates/passenger_tube.json", {"multipart": parts})


def others():
    tube()
    model("block/tube_station/block", {"brass": tex("tube_station"), "glass": tex("tube_glass")},
          [box((0, 0, 0), (16, 4, 16), "#brass"), box((0, 14, 0), (16, 16, 16), "#brass"),
           box((0, 4, 0), (2, 14, 2), "#brass"), box((14, 4, 0), (16, 14, 2), "#brass"),
           box((0, 4, 14), (2, 14, 16), "#brass"), box((14, 4, 14), (16, 14, 16), "#brass"),
           box((2, 4, 2), (14, 14, 14), "#glass", faces=("north", "east", "south", "west"))],
          render_type="minecraft:cutout")
    variants("tube_station", {"": {"model": ref("block/tube_station/block")}})
    model("block/slide_pole/block", {"pole": tex("pole")}, [box((6.5, 0, 6.5), (9.5, 16, 9.5), "#pole")])
    variants("slide_pole", {"": {"model": ref("block/slide_pole/block")}})
    # Open to the north, with four ledges winding down inside.
    model("block/spiral_chute/block", {"wall": tex("chute"), "slide": tex("lift")},
          [box((0, 0, 15), (16, 16, 16), "#wall"), box((0, 0, 0), (1, 16, 15), "#wall"),
           box((15, 0, 0), (16, 16, 15), "#wall"), box((1, 13, 1), (5, 14, 5), "#slide"),
           box((1, 9, 9), (5, 10, 15), "#slide"), box((9, 5, 11), (15, 6, 15), "#slide"),
           box((11, 1, 1), (15, 2, 7), "#slide")])
    variants("spiral_chute", {"facing=" + facing: turned("block/spiral_chute/block", y) for facing, y in HORIZONTAL})


# ---- Data -----------------------------------------------------------------------------------------------------------

def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/plates/steel" % MOD
    mech, alloy, sheet, shaft = "andesite_mechanism", "create:andesite_alloy", "create:iron_sheet", "create:shaft"
    shapeless(base + "moving_walkway", [mech, alloy, alloy, "minecraft:dried_kelp", shaft], "moving_walkway", 4)
    shapeless(base + "express_walkway", ["moving_walkway"] * 4 + [steel, steel], "express_walkway", 4)
    shapeless(base + "escalator", ["moving_walkway", "moving_walkway", mech, alloy], "escalator", 2)
    shapeless(base + "paternoster_lift", [mech, "create:andesite_casing", sheet, sheet, shaft], "paternoster_lift", 2)
    shapeless(base + "passenger_tube", ["create:brass_sheet"] * 2 + ["minecraft:glass"] * 3, "passenger_tube", 8)
    shapeless(base + "tube_station", ["create:precision_mechanism", "create:brass_casing", "passenger_tube", shaft],
              "tube_station")
    shapeless(base + "slide_pole", [sheet, sheet, alloy], "slide_pole", 4)
    shapeless(base + "spiral_chute", ["create:chute", sheet, sheet], "spiral_chute", 2)


def lang_entries():
    names = ("Moving Walkway", "Express Walkway", "Escalator", "Paternoster Lift", "Passenger Tube", "Tube Station",
             "Slide Pole", "Spiral Chute")
    entries = {"block.%s.%s" % (MOD, i): n for i, n in zip(BLOCKS, names)}
    text = "createevenmorerecipes.walk."
    entries.update({
        "entity.%s.tube_ride" % MOD: "Tube Ride",
        text + "destination": "Station %s of %s: %s tubes, %s, height %s",
        text + "heading.north": "north", text + "heading.south": "south",
        text + "heading.east": "east", text + "heading.west": "west",
        text + "no_station": "No other Tube Station is on this tube.",
        text + "no_power": "The station has no power: drive it from below.",
        "advancements.%s.kinetic.walkways.title" % MOD: "No Need to Walk",
        "advancements.%s.kinetic.walkways.description" % MOD: "Make a Moving Walkway, Escalator or Paternoster Lift",
        "advancements.%s.kinetic.passenger_tube.title" % MOD: "Fired Through a Tube",
        "advancements.%s.kinetic.passenger_tube.description" % MOD: "Make a Tube Station",
    })
    info = "createevenmorerecipes.info.travel."
    walk = ("Carries whoever stands on it, on top of their own walking. The shaft runs along the way of travel, so a row "
            "needs one source; reverse the rotation to reverse it. %s blocks per tick at %s RPM (the most). Stress %s. "
            "Sneak to stand still.")
    entries.update({
        info + "moving_walkway": walk % ("0.4", "128", "1"),
        info + "express_walkway": walk % ("0.8", "128", "4"),
        info + "escalator": "A moving stair, placed facing uphill. Each step passes rotation to the next one up and "
                            "ahead, so a whole flight needs one source. It carries up or down with the direction of "
                            "rotation, up to 0.3 blocks per tick at 96 RPM. Stress 2. Sneak to stand still.",
        info + "paternoster_lift": "Stack these to make a lift shaft, powered from the top or bottom. Step in from the "
                                   "open front: positive rotation lifts, negative lowers, up to 0.5 blocks per tick at "
                                   "128 RPM. Sneak to hover. Unpowered it lets you down slowly. Stress 2.",
        info + "passenger_tube": "Glass tube joining Tube Stations, in any direction and round any corner (up to 1024 "
                                 "blocks of tube). It branches: the station picks where you go.",
        info + "tube_station": "Powered from below, with tube on any other side. Click to be sent to the chosen station "
                               "(the nearest at first); sneak-click to choose another. 64 RPM is 0.5 blocks per tick, "
                               "192 RPM or more is 1.5. Sneaking mid-ride sets you down at the closer end. Stress 8.",
        info + "slide_pole": "Slide down safely at 0.45 blocks per tick, or 0.1 while sneaking. It never takes you up.",
        info + "spiral_chute": "A walled slide open on one side. Stack them: you drop at up to 0.9 blocks per tick (0.3 "
                               "sneaking) and land unhurt.",
    })
    for block, summary, pairs in (
            ("moving_walkway", "A belt for people.", (("When rotating", "Carries you along."),)),
            ("express_walkway", "A twice as fast walkway.", (("When rotating", "Carries you along."),)),
            ("escalator", "A moving stair.", (("When rotating", "Carries you up or down."),)),
            ("paternoster_lift", "One storey of a lift.", (("When rotating", "Lifts or lowers you."),
                                                           ("Sneaking", "Hover."))),
            ("passenger_tube", "Joins Tube Stations.", ()),
            ("tube_station", "Send yourself down the tube.", (("R-Click", "Ride."), ("Sneak R-Click", "Choose where."))),
            ("slide_pole", "Slide down it.", (("Sneaking", "Slide slowly."),)),
            ("spiral_chute", "A safe way down.", (("Sneaking", "Slide slowly."),))):
        entries.update(tooltip("block.%s.%s" % (MOD, block), summary, *pairs))
    return entries


def main():
    textures()
    walkway("moving_walkway", "belt")
    walkway("express_walkway", "express_belt")
    escalator()
    paternoster()
    others()
    for block in BLOCKS:
        block_item(block)
        loot(block)
    recipes()
    tag("minecraft:block/mineable/pickaxe", list(BLOCKS))
    advancement("walkways", "rider_trolleys", "moving_walkway", ["moving_walkway", "escalator", "paternoster_lift"])
    advancement("passenger_tube", "walkways", "tube_station", ["tube_station"])
    lang(lang_entries())
    print("Wrote the Fast Travel chat 8 assets and data.")


if __name__ == "__main__":
    main()
