#!/usr/bin/env python3
"""Fast Travel chat 9 (water routes): textures, models, blockstates, loot, recipes, tags, advancements and lang of the two
Current Jets, Tow Winch, Lock Gate, Lock Pump, Mooring Stage and Guide Buoy (never hand-edit them;
guide/systems/fast-travel.md).

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat9.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from Waterways and the block entities.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from genlib import (ASSETS, MOD, block_item, box, lang, loot, ref, save_texture, shapeless, tag, tooltip,  # noqa: E402
                    write_json, write_model)
from gen_travel_chat1 import advancement, panel, tex  # noqa: E402

BLOCKS = ("current_jet", "express_jet", "tow_winch", "lock_gate", "lock_pump", "mooring_stage", "guide_buoy")
HORIZONTAL = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


# ---- Textures -------------------------------------------------------------------------------------------------------

def ringed(dark, light, seed, ring):
    """A panel with a round opening drawn in it."""
    img = panel(dark, light, seed, tuple(c // 2 for c in dark))
    for x in range(16):
        for y in range(16):
            d = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if d < 14:
                img.putpixel((x, y), (20, 40, 62, 255))
            elif d < 30:
                img.putpixel((x, y), ring + (255,))
    return img


def textures():
    save_texture("block/travel/jet", panel((96, 100, 108), (170, 176, 188), 390, (52, 56, 64)))
    save_texture("block/travel/jet_nozzle", ringed((96, 100, 108), (170, 176, 188), 391, (214, 176, 90)))
    save_texture("block/travel/express_jet", panel((44, 62, 92), (108, 150, 196), 392, (24, 34, 54)))
    save_texture("block/travel/express_jet_nozzle", ringed((44, 62, 92), (108, 150, 196), 393, (220, 230, 240)))
    save_texture("block/travel/tow_winch", panel((110, 76, 38), (178, 132, 74), 394, (60, 40, 18)))
    gate = panel((92, 62, 34), (160, 116, 66), 395, (48, 32, 16))
    for x in range(16):
        for y in (3, 12):
            gate.putpixel((x, y), (70, 74, 82, 255))
    save_texture("block/travel/lock_gate", gate)
    save_texture("block/travel/lock_pump", panel((150, 82, 56), (214, 134, 94), 396, (92, 46, 30)))
    save_texture("block/travel/lock_grate", ringed((150, 82, 56), (214, 134, 94), 397, (70, 74, 82)))
    save_texture("block/travel/mooring", panel((70, 74, 82), (132, 138, 150), 398, (220, 190, 70)))
    save_texture("block/travel/buoy_red", panel((150, 30, 30), (236, 90, 80), 399))
    save_texture("block/travel/buoy_light", panel((220, 180, 60), (255, 240, 160), 400))


# ---- Models ---------------------------------------------------------------------------------------------------------

def model(name, textures_, elements, **extra):
    textures_ = dict(textures_, particle=next(iter(textures_.values())))
    write_model(name, dict({"parent": "minecraft:block/block", "textures": textures_, "elements": elements}, **extra))


def variants(name, entries):
    write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": entries})


def turned(model_name, y):
    out = {"model": ref(model_name)}
    if y:
        out["y"] = y
    return out


def facing_front(name, body, front, front_face="north"):
    """A cube whose `front` texture faces the block's facing (the unrotated model looks north)."""
    element = box((0, 0, 0), (16, 16, 16), "#body")
    element["faces"][front_face]["texture"] = "#front"
    model("block/%s/block" % name, {"body": tex(body), "front": tex(front)}, [element])


def models():
    for jet in ("current_jet", "express_jet"):
        texture = "jet" if jet == "current_jet" else "express_jet"
        facing_front(jet, texture, texture + "_nozzle")
        variants(jet, {"facing=" + f: turned("block/%s/block" % jet, y) for f, y in HORIZONTAL})
    model("block/tow_winch/block", {"body": tex("tow_winch"), "drum": tex("mooring")},
          [box((0, 0, 0), (16, 6, 16), "#body"), box((1, 6, 4), (4, 16, 12), "#body"),
           box((12, 6, 4), (15, 16, 12), "#body"), box((4, 8, 5), (12, 14, 11), "#drum")])
    variants("tow_winch", {"facing=" + f: turned("block/tow_winch/block", y) for f, y in HORIZONTAL})
    facing_front("lock_pump", "lock_pump", "lock_grate", "up")
    variants("lock_pump", {"": {"model": ref("block/lock_pump/block")}})
    model("block/lock_gate/block", {"wood": tex("lock_gate")}, [box((0, 0, 0), (16, 16, 16), "#wood")])
    model("block/lock_gate/open", {"wood": tex("lock_gate")}, [box((0, 0, 0), (16, 2, 16), "#wood")])
    entries = {}
    for open_ in ("false", "true"):
        for powered in ("false", "true"):
            for wet in ("false", "true"):
                entries["open=%s,powered=%s,waterlogged=%s" % (open_, powered, wet)] = turned(
                    "block/lock_gate/" + ("open" if open_ == "true" else "block"), 0)
    variants("lock_gate", entries)
    facing_front("mooring_stage", "mooring", "buoy_light")
    plate = box((0, 0, 0), (16, 4, 16), "#plate")
    model("block/mooring_stage/block", {"plate": tex("mooring"), "arrow": tex("buoy_light")},
          [plate, box((6, 4, 1), (10, 5, 7), "#arrow"), box((4, 4, 3), (12, 5, 5), "#arrow")])
    entries = {}
    for facing, y in HORIZONTAL:
        for powered in ("false", "true"):
            for wet in ("false", "true"):
                entries["facing=%s,powered=%s,waterlogged=%s" % (facing, powered, wet)] = turned(
                    "block/mooring_stage/block", y)
    variants("mooring_stage", entries)
    model("block/guide_buoy/block", {"red": tex("buoy_red"), "light": tex("buoy_light")},
          [box((5, 0, 5), (11, 5, 11), "#red"), box((7, 5, 7), (9, 10, 9), "#red"),
           box((6, 10, 6), (10, 12, 10), "#light")])
    variants("guide_buoy", {"": {"model": ref("block/guide_buoy/block")}})


# ---- Data -----------------------------------------------------------------------------------------------------------

def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/plates/steel" % MOD
    mech, alloy, sheet, casing = "andesite_mechanism", "create:andesite_alloy", "create:iron_sheet", "create:andesite_casing"
    shapeless(base + "current_jet", [mech, casing, sheet, sheet, "create:propeller"], "current_jet", 2)
    shapeless(base + "express_jet", ["current_jet", "current_jet", steel, steel], "express_jet", 2)
    shapeless(base + "tow_winch", [mech, casing, "rope_cable", "create:shaft"], "tow_winch")
    shapeless(base + "lock_gate", ["#minecraft:planks"] * 4 + [alloy, alloy], "lock_gate", 4)
    shapeless(base + "lock_pump", [mech, "create:copper_casing", "create:mechanical_pump"], "lock_pump")
    shapeless(base + "mooring_stage", [alloy, sheet, "minecraft:chain"], "mooring_stage", 2)
    shapeless(base + "guide_buoy", [sheet, alloy, "minecraft:dried_kelp", "minecraft:torch"], "guide_buoy", 4)


def lang_entries():
    names = ("Current Jet", "Express Current Jet", "Tow Winch", "Lock Gate", "Lock Pump", "Mooring Stage", "Guide Buoy")
    entries = {"block.%s.%s" % (MOD, i): n for i, n in zip(BLOCKS, names)}
    text = "createevenmorerecipes.water."
    entries.update({
        text + "lock_height": "Lock Pump fills %s blocks deep",
        text + "mooring_signal": "Releases on click or redstone only",
        text + "mooring_timer": "Releases after %s seconds",
        text + "buoy_picked": "Buoy chosen: click the next one.",
        text + "buoy_linked": "Buoys chained.",
        text + "buoy_cleared": "Buoy unchained.",
        text + "buoy_too_far": "The next buoy must be within 32 blocks.",
        "advancements.%s.kinetic.water_routes.title" % MOD: "Against No Current",
        "advancements.%s.kinetic.water_routes.description" % MOD: "Make a Current Jet, Tow Winch or Guide Buoy",
        "advancements.%s.kinetic.boat_locks.title" % MOD: "Lock Keeper",
        "advancements.%s.kinetic.boat_locks.description" % MOD: "Make a Lock Pump",
    })
    info = "createevenmorerecipes.info.travel."
    jet = ("Pushes boats the way it faces, up to %s blocks ahead (a solid wall ends the line). Set it in the channel at or "
           "just under the water, shaft in at the back. %s blocks per tick at 128 RPM (the most). Stress %s.")
    entries.update({
        info + "current_jet": jet % ("24", "0.5", "4"),
        info + "express_jet": jet % ("48", "1", "8"),
        info + "tow_winch": "Place it beside a Cable Anchor and power it: boats under the cable are towed away from the "
                            "winch, along up to 16 spans, taking the straightest way. Cables may hang up to 8 blocks above "
                            "the boat. Rope tows at up to 0.6 blocks per tick, steel at 1 (speed is RPM / 256). Redstone "
                            "stops it. Stress 4.",
        info + "lock_gate": "A wall that opens. Click it or give it redstone; touching gates move together (32 at most). "
                            "Closed it holds water back. Build a lock chamber with a gate at each end.",
        info + "lock_pump": "The floor of a lock chamber, powered from below. With redstone it fills the walled space above "
                            "one layer at a time (click to set 1 to 8 layers), lifting the boats; without, it drains. A "
                            "layer that is not walled in (over 48 blocks) stays dry. Faster rotation is faster. Stress 8.",
        info + "mooring_stage": "Set it under a berth, facing the way out. It holds the boats above it. Click it or pulse "
                                "redstone to send them on; sneak-click to release by itself after 5, 10 or 20 seconds.",
        info + "guide_buoy": "Floats on water. Click one, then the next (within 32 blocks), and so on: boats near the line "
                             "between them are led along it at 0.35 blocks per tick. Sneak-click to unchain.",
    })
    for block, summary, pairs in (
            ("current_jet", "A current for boats.", (("When rotating", "Pushes boats ahead."),)),
            ("express_jet", "A fast, long current.", (("When rotating", "Pushes boats ahead."),)),
            ("tow_winch", "Tows boats under a cable.", (("Beside a Cable Anchor", "Pulls along the cable."),)),
            ("lock_gate", "A wall that opens.", (("R-Click", "Open or close."),)),
            ("lock_pump", "Raises and lowers a lock.", (("Redstone", "Fill, else drain."), ("R-Click", "Set depth."))),
            ("mooring_stage", "Holds and relaunches boats.", (("R-Click", "Release."), ("Sneak R-Click", "Set timer."))),
            ("guide_buoy", "Boats follow the chain.", (("R-Click", "Chain buoys."), ("Sneak R-Click", "Unchain.")))):
        entries.update(tooltip("block.%s.%s" % (MOD, block), summary, *pairs))
    return entries


def main():
    textures()
    models()
    for block in BLOCKS:
        block_item(block)
        loot(block)
    recipes()
    tag("minecraft:block/mineable/pickaxe", [b for b in BLOCKS if b != "guide_buoy"])
    advancement("water_routes", "walkways", "current_jet", ["current_jet", "tow_winch", "guide_buoy"])
    advancement("boat_locks", "water_routes", "lock_pump", ["lock_pump"])
    lang(lang_entries())
    print("Wrote the Fast Travel chat 9 assets and data.")


if __name__ == "__main__":
    main()
