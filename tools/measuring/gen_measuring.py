#!/usr/bin/env python3
"""Generates the instruments and wall panels (Measuring Blocks, chats 1 to 5): textures, models, blockstates, item models, loot,
recipes, advancements, the mineable tag and lang. Never hand-edit the output; rerun this (from the repo root, needs
Pillow and Create's jar in the Gradle cache).

    python3 tools/measuring/gen_measuring.py

Faces: the two on the shaft axis are a casing with a shaft hole, the other four a dial or a digit window. Needles and
digits are drawn by InstrumentRenderer (the dial pivot is 9 px up the face, so row 7 of the texture).
"""

import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402
from PIL import Image  # noqa: E402

T = g.MOD + ":block/measuring/"
CREAM = (0xE6, 0xDC, 0xBC, 255)
RIM = (0x4A, 0x46, 0x40, 255)
INK = (0x2A, 0x24, 0x1E, 255)
WINDOW = (0x1C, 0x22, 0x20, 255)
RED = (0xB4, 0x2A, 0x20, 255)

# id -> (face kind, has lamp, accent colour of the frame corners)
INSTRUMENTS = {
    "tachometer": ("dial", False, (0x2F, 0x7A, 0xC8, 255)),
    "speed_switch": ("dial", True, (0x3A, 0x9A, 0x4A, 255)),
    "stress_switch": ("dial", True, (0xD6, 0x8A, 0x20, 255)),
    "load_meter": ("window", False, (0x8A, 0x4A, 0xB0, 255)),
    "power_meter": ("counter", False, (0xC8, 0xA8, 0x30, 255)),
    "overstress_alarm": ("window", True, (0xB4, 0x2A, 0x20, 255)),
}


def casing():
    return g.create_texture("block/andesite_casing").convert("RGBA").crop((0, 0, 16, 16))


def disc(img, cx, cy, radius, colour):
    for y in range(16):
        for x in range(16):
            if math.hypot(x + .5 - cx, y + .5 - cy) <= radius:
                img.putpixel((x, y), colour)


def rect(img, x1, y1, x2, y2, colour):
    for y in range(y1, y2):
        for x in range(x1, x2):
            img.putpixel((x, y), colour)


def face(kind, accent, lamp=None):
    img = casing()
    if kind == "dial":
        disc(img, 8, 7, 6.8, RIM)
        disc(img, 8, 7, 6.1, CREAM)
        for i in range(11):
            a = math.radians(-135 + i * 27)
            for r in (5.2,) if i % 5 else (4.3, 5.2):
                img.putpixel((int(8 + math.sin(a) * r), int(7 - math.cos(a) * r)), INK)
    else:
        top, bottom = (3, 13) if kind == "counter" else (4, 12)
        rect(img, 1, top, 15, bottom, RIM)
        rect(img, 2, top + 1, 14, bottom - 1, WINDOW)
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15), (1, 0), (0, 1)):
        img.putpixel((x, y), accent)
    if lamp is not None:
        rect(img, 12, 0, 16, 4, RIM)
        rect(img, 13, 1, 15, 3, (0xFF, 0x4A, 0x30, 255) if lamp else (0x50, 0x18, 0x14, 255))
    return img


def shaft_end():
    img = casing()
    disc(img, 8, 8, 3.4, RIM)
    disc(img, 8, 8, 2.6, (0x14, 0x12, 0x10, 255))
    return img


def solid(colour):
    return Image.new("RGBA", (16, 16), colour)


def cube_model(axis, face_tex, end_tex):
    ends = {"x": ("east", "west"), "y": ("up", "down"), "z": ("north", "south")}[axis]
    faces = {}
    for side in ("north", "south", "east", "west", "up", "down"):
        entry = {"uv": [0, 0, 16, 16], "texture": "#end" if side in ends else "#face", "cullface": side}
        if side not in ends and side in ("up", "down"):
            entry["rotation"] = 180  # the renderer's "up" on these faces
        faces[side] = entry
    return {"parent": "minecraft:block/block", "textures": {"particle": end_tex, "face": face_tex, "end": end_tex},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]}


def part(frm, to, tex):
    return g.box(frm, to, "#" + tex, uv=[0, 0, 4, 4])


def make_art():
    g.save_texture("block/measuring/end", shaft_end())
    g.save_texture("block/measuring/needle", solid(RED))
    g.save_texture("block/measuring/hub", solid(RIM))
    g.save_texture("block/measuring/marker", solid((0x2A, 0x9A, 0x40, 255)))
    g.write_model("block/measuring/needle", {
        "textures": {"particle": T + "needle", "needle": T + "needle", "hub": T + "hub"},
        "elements": [part((7.6, 9, -0.3), (8.4, 13.8, -0.05), "needle"), part((7.1, 8.1, -0.4), (8.9, 9.9, -0.05), "hub")]})
    g.write_model("block/measuring/marker", {
        "textures": {"particle": T + "marker", "marker": T + "marker"},
        "elements": [part((7.6, 13.4, -0.2), (8.4, 15.2, -0.02), "marker")]})
    for name, (kind, has_lamp, accent) in INSTRUMENTS.items():
        variants = {}
        for lit in (False, True):
            tex = name + ("_lit" if lit and has_lamp else "")
            g.save_texture("block/measuring/" + tex, face(kind, accent, lit if has_lamp else None))
            for axis in "xyz":
                model = name + "_" + axis + ("_lit" if lit and has_lamp else "")
                g.write_model("block/measuring/" + model, cube_model(axis, T + tex, T + "end"))
                variants["axis=%s,lit=%s" % (axis, str(lit).lower())] = {"model": T + model}
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": variants})
        g.block_item(name, T + name + "_y")


AM = "andesite_mechanism"
PM = "create:precision_mechanism"
TM = "thermal_mechanism"
# Basic meters use an Andesite Mechanism, the finer ones a Precision Mechanism. No metal gate: pre-Bronze.
RECIPES = {
    "tachometer": ["create:speedometer", "create:andesite_casing", AM, "minecraft:glass_pane"],
    "speed_switch": ["create:speedometer", "create:andesite_casing", AM, "minecraft:redstone"],
    "stress_switch": ["create:stressometer", "create:andesite_casing", PM, "minecraft:redstone"],
    "load_meter": ["create:stressometer", "create:andesite_casing", AM, "minecraft:glass_pane"],
    "power_meter": ["create:stressometer", "create:andesite_casing", PM, "minecraft:clock"],
    "overstress_alarm": ["create:stressometer", "create:andesite_casing", AM, "minecraft:note_block",
                         "minecraft:redstone_lamp"],
    "calibration_key": ["minecraft:iron_nugget", "create:andesite_alloy", AM],
    "peak_hold_dial": ["create:andesite_casing", AM, "minecraft:glass_pane", "minecraft:comparator"],
    "instrument_panel": ["create:andesite_casing", PM, "minecraft:glass_pane", "minecraft:redstone"],
    "big_digit_display": ["create:andesite_casing", AM, "minecraft:glass_pane", "minecraft:glowstone_dust"],
    "annunciator": ["create:andesite_casing", AM, "minecraft:redstone_lamp", "minecraft:note_block"],
    "remote_dial": ["create:andesite_casing", PM, "minecraft:glass_pane", "create:redstone_link"],
    "rate_meter": ["create:andesite_casing", AM, "minecraft:glass_pane", "create:belt_connector"],
    "item_totalizer": ["create:andesite_casing", PM, "minecraft:glass_pane", "create:content_observer"],
    "idle_monitor": ["create:andesite_casing", AM, "minecraft:clock", "minecraft:redstone_torch"],
    "jam_detector": ["create:andesite_casing", AM, "minecraft:observer", "minecraft:redstone_lamp"],
    "fluid_totalizer": ["create:andesite_casing", PM, "create:fluid_pipe", "minecraft:glass_pane"],
    "batching_valve": ["create:andesite_casing", PM, "create:fluid_valve", "minecraft:redstone"],
    "light_meter": ["create:andesite_casing", AM, "minecraft:glass_pane", "minecraft:daylight_detector"],
    "altimeter": ["create:andesite_casing", AM, "minecraft:glass_pane", "minecraft:iron_ingot"],
    "rangefinder": ["create:andesite_casing", PM, "minecraft:glass_pane", "minecraft:spyglass"],
    "entity_radar": ["create:andesite_casing", PM, "minecraft:compass", "minecraft:redstone"],
    "crop_meter": ["create:andesite_casing", AM, "minecraft:glass_pane", "minecraft:wheat_seeds"],
    "tick_meter": ["create:andesite_casing", PM, "minecraft:clock", "minecraft:comparator"],
    "day_moon_dial": ["create:andesite_casing", AM, "minecraft:clock", "minecraft:daylight_detector"],
    "xp_meter": ["create:andesite_casing", PM, "minecraft:glass_pane", "create:experience_nugget"],
    "apiary_meter": ["create:andesite_casing", AM, "minecraft:glass_pane", "minecraft:honeycomb"],
    "compressed_entity_radar": ["entity_radar", TM, PM, "minecraft:compass"],
    "compressed_rangefinder": ["rangefinder", TM, PM, "minecraft:spyglass"],
    "surveyor_tablet": ["calibration_key", PM, "minecraft:glass_pane", "minecraft:paper"],
}

# Decor set: id -> (name, ingredient next to Andesite Alloy)
DECOR = {
    "dial_face_plate": ("Dial Face Plate", "minecraft:paper"),
    "control_panel_plate": ("Control Panel Plate", "minecraft:iron_nugget"),
    "switch_panel_plate": ("Switch Panel Plate", "minecraft:lever"),
    "lamp_panel_plate": ("Lamp Panel Plate", "minecraft:glowstone_dust"),
    "gauge_cluster_plate": ("Gauge Cluster Plate", "minecraft:glass_pane"),
}


# ---- Wall panels (chat 2) ----

def panel_face(name):
    img = casing()
    if name in ("peak_hold_dial", "remote_dial", "rate_meter", "idle_monitor", "jam_detector", "light_meter",
                "altimeter", "rangefinder", "entity_radar", "crop_meter", "tick_meter",
                "day_moon_dial", "xp_meter", "apiary_meter", "compressed_entity_radar", "compressed_rangefinder"):
        return face("dial", PANELS[name])
    if name == "instrument_panel":
        for cx in (0, 8):
            for cy in (0, 8):
                rect(img, cx, cy, cx + 8, cy + 8, RIM)
                rect(img, cx + 1, cy + 1, cx + 7, cy + 7, CREAM)
    elif name == "item_totalizer":
        rect(img, 1, 4, 15, 12, RIM)
        rect(img, 2, 5, 14, 11, WINDOW)
        for x in (0, 1, 14, 15):
            img.putpixel((x, 15), PANELS[name])
    elif name == "annunciator":
        rect(img, 0, 0, 16, 16, RIM)
        for column in (0, 1):
            for row in range(4):
                rect(img, column * 8 + 1, row * 4, column * 8 + 7, row * 4 + 3, WINDOW)
    else:  # big digit display: open at both sides, so a row of them joins
        rect(img, 0, 2, 16, 14, RIM)
        rect(img, 0, 3, 16, 13, WINDOW)
    accent = PANELS[name]
    if name in ("instrument_panel", "annunciator"):
        img.putpixel((0, 15), accent)
        img.putpixel((15, 15), accent)
    return img


def decor_face(name):
    img = casing()
    if name == "dial_face_plate":
        return face("dial", (0x55, 0x55, 0x55, 255))
    if name == "control_panel_plate":
        rect(img, 2, 2, 14, 14, RIM)
        rect(img, 3, 3, 13, 13, CREAM)
        for y in (5, 8, 11):
            rect(img, 4, y, 12, y + 1, INK)
    elif name == "switch_panel_plate":
        for x in (2, 7, 12):
            rect(img, x, 3, x + 2, 13, WINDOW)
            rect(img, x, 4 if x != 7 else 9, x + 2, 7 if x != 7 else 12, CREAM)
    elif name == "lamp_panel_plate":
        for cx, colour in ((4, RED), (12, (0x3A, 0x9A, 0x4A, 255))):
            for cy in (4, 12):
                disc(img, cx, cy, 2.8, RIM)
                disc(img, cx, cy, 1.8, colour)
    else:
        for cx, cy in ((4.5, 4.5), (11.5, 4.5), (8, 11.5)):
            disc(img, cx, cy, 3.6, RIM)
            disc(img, cx, cy, 2.7, CREAM)
            disc(img, cx, cy, 0.8, RED)
    return img


def plate_model(face_tex):
    faces = {side: {"texture": "#face" if side == "north" else "#side"} for side in
             ("north", "south", "east", "west", "up", "down")}
    faces["north"]["uv"] = [0, 0, 16, 16]
    faces["south"]["cullface"] = "south"
    return {"parent": "minecraft:block/block", "textures": {"particle": T + "plate", "face": face_tex, "side": T + "plate"},
            "elements": [{"from": [0, 0, 13], "to": [16, 16, 16], "faces": faces}]}


def key_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    brass = (0xD8, 0xA8, 0x40, 255)
    dark = (0x7A, 0x58, 0x20, 255)
    disc(img, 5, 5, 3.6, dark)
    disc(img, 5, 5, 2.8, brass)
    disc(img, 5, 5, 1.2, (0, 0, 0, 0))
    for i in range(7):
        rect(img, 6 + i, 6 + i, 8 + i, 8 + i, brass)
    for x, y in ((11, 14), (13, 14), (13, 10)):
        rect(img, x, y - 1, x + 1, y + 1, dark)
    return img


def tablet_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rect(img, 2, 1, 14, 15, (0x7A, 0x58, 0x20, 255))
    rect(img, 3, 2, 13, 14, (0xD8, 0xA8, 0x40, 255))
    rect(img, 4, 3, 12, 11, CREAM)
    for y in (4, 6, 8):
        rect(img, 5, y, 11, y + 1, INK)
    disc(img, 8, 12.5, 1.2, RED)
    return img


def make_panel_art():
    g.save_texture("block/measuring/plate", casing())
    g.save_texture("block/measuring/lamp", solid((0xFF, 0xB0, 0x20, 255)))
    g.write_model("block/measuring/lamp", {
        "textures": {"particle": T + "lamp", "lamp": T + "lamp"},
        "elements": [part((0, 0, -0.2), (6, 3, -0.05), "lamp")]})
    g.save_texture("item/calibration_key", key_texture())
    g.flat_item("calibration_key")
    g.save_texture("item/surveyor_tablet", tablet_texture())
    g.flat_item("surveyor_tablet")
    for name in [*PANELS, *DECOR]:
        g.save_texture("block/measuring/" + name, decor_face(name) if name in DECOR else panel_face(name))
        g.write_model("block/measuring/" + name, plate_model(T + name))
        model = T + name
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
            "facing=%s" % side: {"model": model, "y": y} if y else {"model": model}
            for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        g.block_item(name, model)


PANELS = {
    "peak_hold_dial": (0xB4, 0x2A, 0x20, 255),
    "instrument_panel": (0x2F, 0x7A, 0xC8, 255),
    "big_digit_display": (0x3A, 0x9A, 0x4A, 255),
    "annunciator": (0xD6, 0x8A, 0x20, 255),
    "remote_dial": (0x8A, 0x4A, 0xB0, 255),
    "rate_meter": (0x3A, 0x9A, 0x4A, 255),
    "item_totalizer": (0xC8, 0xA8, 0x30, 255),
    "idle_monitor": (0x2F, 0x7A, 0xC8, 255),
    "jam_detector": (0xD6, 0x8A, 0x20, 255),
    "light_meter": (0xC8, 0xA8, 0x30, 255),
    "altimeter": (0x2F, 0x7A, 0xC8, 255),
    "rangefinder": (0x8A, 0x4A, 0xB0, 255),
    "entity_radar": (0xB4, 0x2A, 0x20, 255),
    "crop_meter": (0x3A, 0x9A, 0x4A, 255),
    "tick_meter": (0x55, 0x55, 0x55, 255),
    "day_moon_dial": (0x2F, 0x4A, 0x9A, 255),
    "xp_meter": (0x7A, 0xC8, 0x30, 255),
    "apiary_meter": (0xE0, 0x9A, 0x10, 255),
    "compressed_entity_radar": (0x60, 0x10, 0x10, 255),
    "compressed_rangefinder": (0x46, 0x1A, 0x60, 255),
}

# Flow gates (chat 3): id -> accent colour
GATES = {"fluid_totalizer": (0x2F, 0x7A, 0xC8, 255), "batching_valve": (0xB4, 0x2A, 0x20, 255)}

# blockstate rotation of a model whose front (the output) faces north
ROTATIONS = {"north": {}, "south": {"y": 180}, "east": {"y": 90}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}


def port(colour):
    img = casing()
    disc(img, 8, 8, 5.4, RIM)
    disc(img, 8, 8, 4.2, colour)
    disc(img, 8, 8, 2.4, (0x14, 0x12, 0x10, 255))
    return img


def make_gate_art():
    g.save_texture("block/measuring/flow_in", port((0x9A, 0x94, 0x86, 255)))
    for name, accent in GATES.items():
        g.save_texture("block/measuring/" + name, face("counter", accent))
        g.save_texture("block/measuring/" + name + "_out", port(accent))
        faces = {side: {"texture": "#face", "cullface": side} for side in ("east", "west", "up", "down")}
        faces["north"] = {"texture": "#out", "cullface": "north"}
        faces["south"] = {"texture": "#in", "cullface": "south"}
        g.write_model("block/measuring/" + name, {
            "parent": "minecraft:block/block",
            "textures": {"particle": T + "flow_in", "face": T + name, "out": T + name + "_out", "in": T + "flow_in"},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]})
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
            "facing=%s" % side: {"model": T + name, **turn} for side, turn in ROTATIONS.items()}})
        g.block_item(name, T + name)


def make_data():
    g.shapeless("crafting/measuring/calibration_key", RECIPES["calibration_key"], "calibration_key")
    g.shapeless("crafting/measuring/surveyor_tablet", RECIPES["surveyor_tablet"], "surveyor_tablet")
    for name, (_, extra) in DECOR.items():
        g.loot(name)
        g.shapeless("crafting/measuring/" + name, ["create:andesite_alloy", "create:andesite_alloy", extra], name, 4)
    for name in [*INSTRUMENTS, *PANELS, *GATES]:
        g.loot(name)
        g.shapeless("crafting/measuring/" + name, RECIPES[name], name, 2 if name == "big_digit_display" else 1)
        g.write_json(g.DATA / ("advancement/kinetic/%s.json" % name), {
            "display": {
                "icon": {"id": g.ref(name)},
                "title": {"translate": "advancements.createevenmorerecipes.kinetic.%s.title" % name},
                "description": {"translate": "advancements.createevenmorerecipes.kinetic.%s.description" % name},
                "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
            "parent": g.MOD + ":kinetic/root",
            "criteria": {"got_it": {"trigger": "minecraft:placed_block", "conditions": {"location": [{
                "condition": "minecraft:any_of",
                "terms": [{"condition": "minecraft:block_state_property", "block": g.ref(name)}]}]}}},
            "requirements": [["got_it"]]})
    g.tag("minecraft:block/mineable/pickaxe", [*INSTRUMENTS, *PANELS, *GATES, *DECOR])


NAMES = {
    "tachometer": ("Tachometer", "A large _RPM_ dial on a shaft.", "Clicking the face",
                   "Sets the _full scale_, 16 to 256 RPM. A comparator reads the needle."),
    "speed_switch": ("Speed Switch", "A redstone switch on the _speed_ of a shaft.", "Inside the RPM band",
                     "Gives a full _redstone signal_. Click a face to set the two ends of the band."),
    "stress_switch": ("Stress Switch", "A redstone switch on the _stress usage_ of a network.", "Above the on mark",
                      "Gives a _redstone signal_ until usage drops to the off mark, so it never flickers."),
    "load_meter": ("Load Meter", "Shows the _spare stress capacity_ of a network.", "On a shaft",
                   "Displays spare _SU_ in big digits. A comparator reads the spare share."),
    "power_meter": ("Power Meter", "Counts stress _used and offered_ over time.", "Sneak-clicking it",
                    "Resets the counters. Top row is used, bottom row is offered, in SU-minutes."),
    "overstress_alarm": ("Overstress Alarm", "Lights, rings and signals when the network is _overstressed_.",
                         "Empty-hand clicking it", "Clears the trip count and the time of the last trip."),
    "peak_hold_dial": ("Peak Hold Dial", "Remembers the _lowest and highest_ signal behind it.", "Empty-hand clicking it",
                       "Forgets both marks. A comparator reads the highest signal."),
    "instrument_panel": ("Instrument Panel", "Up to _four readings_ on one wall plate.", "Calibration Key on a quarter",
                         "Puts the picked-up source in that quarter."),
    "big_digit_display": ("Big Digit Display", "One _large number_ across a row of plates.", "Side by side",
                          "Up to eight join into one wide display. Link any of them."),
    "annunciator": ("Annunciator", "Eight _named warning lamps_.", "A linked source signals",
                    "Its lamp lights, beeps and blinks until you click the panel."),
    "remote_dial": ("Remote Dial", "A _wireless copy_ of another instrument.", "Calibration Key on it",
                    "Shows the picked-up source, with its comparator output."),
    "rate_meter": ("Rate Meter", "_Items per minute_ on the block behind it.", "Empty-hand clicking it",
                   "Steps the full scale of the dial; sneaking clears the count."),
    "item_totalizer": ("Item Totalizer", "_Lifetime counts_ of what passes, by item.", "Sneak-clicking it",
                       "Clears the counts. Goggles list the biggest."),
    "idle_monitor": ("Idle Monitor", "Signals when a _machine sits idle_.", "Empty-hand clicking it",
                     "Steps the time it must be idle for."),
    "jam_detector": ("Jam Detector", "Signals when an _item is stuck_.", "Empty-hand clicking it",
                     "Steps the time an item may sit still."),
    "fluid_totalizer": ("Fluid Totalizer", "Counts _every millibucket_ passing through.", "Back in, front out",
                        "Sneak-click it with an empty hand to clear the total."),
    "batching_valve": ("Batching Valve", "Passes a _set amount_, then _shuts_.", "A redstone pulse",
                       "Starts the next batch, like an empty-hand click."),
    "light_meter": ("Light Meter", "The _light level_ on its face.", "On a wall",
                    "Needle and comparator read 0 to 15, daylight included."),
    "altimeter": ("Altimeter", "Shows its _height_ in the world.", "On a wall",
                  "Goggles add the height above sea level."),
    "rangefinder": ("Rangefinder", "_Distance_ to the first block ahead.", "Looking across a gap",
                    "Reads up to 64 blocks. A comparator reads the distance, up to 15."),
    "entity_radar": ("Entity Radar", "Counts _monsters, players or animals_ around it.", "Empty-hand clicking it",
                     "Picks what it counts; sneaking steps the radius."),
    "crop_meter": ("Crop Meter", "Average _ripeness_ of the field in front.", "Every crop ripe",
                   "Its lamp lights and it gives a _redstone signal_."),
    "tick_meter": ("Server Tick Meter", "_Milliseconds per tick_ of the server.", "Above 50 ms",
                   "The server is _lagging_: lamp and redstone signal."),
    "day_moon_dial": ("Day and Moon Dial", "_Time of day_, day count and moon.", "At night",
                      "Its lamp lights and it gives a _redstone signal_."),
    "xp_meter": ("XP Meter", "The _experience level_ of the nearest player.", "At level 30",
                 "Its lamp lights and it gives a _redstone signal_."),
    "apiary_meter": ("Apiary Meter", "_Honey and bees_ of the hive behind it.", "Honey ready",
                     "Its lamp lights and it gives a _redstone signal_."),
    "compressed_entity_radar": ("Compressed Entity Radar", "An Entity Radar with a _much longer reach_.",
                                "Empty-hand clicking it", "Picks what it counts; sneaking steps 32, 48 or 64 blocks."),
    "compressed_rangefinder": ("Compressed Rangefinder", "A Rangefinder that sees _256 blocks_.", "Looking across a gap",
                               "The comparator spans the whole range."),
}

ADVANCEMENTS = {
    "tachometer": ("Round and Round", "Place a Tachometer"),
    "speed_switch": ("Sweet Spot", "Place a Speed Switch"),
    "stress_switch": ("Easy Does It", "Place a Stress Switch so your factory sheds load by itself"),
    "load_meter": ("Room to Spare", "Place a Load Meter"),
    "power_meter": ("Reading the Meter", "Place a Power Meter"),
    "overstress_alarm": ("Red Alert", "Place an Overstress Alarm and hope it stays quiet"),
    "peak_hold_dial": ("High Water Mark", "Place a Peak Hold Dial"),
    "instrument_panel": ("Control Room", "Place an Instrument Panel"),
    "big_digit_display": ("Writ Large", "Place a Big Digit Display"),
    "annunciator": ("All Lamps Green", "Place an Annunciator"),
    "remote_dial": ("Action at a Distance", "Place a Remote Dial"),
    "rate_meter": ("Keeping Pace", "Place a Rate Meter"),
    "item_totalizer": ("Stock Take", "Place an Item Totalizer"),
    "idle_monitor": ("No Slacking", "Place an Idle Monitor"),
    "jam_detector": ("Stuck Fast", "Place a Jam Detector"),
    "fluid_totalizer": ("Every Drop", "Place a Fluid Totalizer"),
    "batching_valve": ("Measured Pour", "Place a Batching Valve"),
    "light_meter": ("Bright Idea", "Place a Light Meter"),
    "altimeter": ("Head for Heights", "Place an Altimeter"),
    "rangefinder": ("Measure Twice", "Place a Rangefinder"),
    "entity_radar": ("Who Goes There", "Place an Entity Radar"),
    "crop_meter": ("Harvest Time?", "Place a Crop Meter"),
    "tick_meter": ("Watching the Clock", "Place a Server Tick Meter"),
    "day_moon_dial": ("Moonlighting", "Place a Day and Moon Dial"),
    "xp_meter": ("Feeling Experienced", "Place an XP Meter"),
    "apiary_meter": ("Busy Bees", "Place an Apiary Meter"),
    "compressed_entity_radar": ("Early Warning", "Place a Compressed Entity Radar"),
    "compressed_rangefinder": ("As Far as the Eye", "Place a Compressed Rangefinder"),
}

JEI = {
    "tachometer": "A needle shows the shaft's RPM against a full scale you set on its face: 16, 32, 64, 128 or 256 RPM. "
                  "A comparator reads it as 0 to 15, and a Display Link shows speed and scale.",
    "speed_switch": "Gives a full redstone signal while the speed is inside a band of RPM (both ends included). Click a "
                    "face to set the two ends; the marks on the dial show them. A stopped shaft never counts.",
    "stress_switch": "Turns on when the network's stress usage reaches the on percentage and off again only when it "
                     "falls to the off percentage (90%% and 70%% to begin with). Overstress reads as 100%%. Wire it to a "
                     "clutch or a gearshift to shed load.",
    "load_meter": "Shows the network's spare stress capacity (capacity minus stress) in big digits, 0 while "
                  "overstressed. A comparator reads the spare share of the capacity.",
    "power_meter": "Adds up the network's stress over time in SU-minutes: the top row is what the machines used, the "
                   "bottom row what the sources offered. It counts once a second while loaded. Sneak-click it with an "
                   "empty hand to reset. A comparator reads the current usage.",
    "overstress_alarm": "While its network is overstressed its lamp is lit, it gives a redstone signal and rings every "
                        "3 seconds. It counts the trips and keeps the time of the last one. Click it with an empty hand "
                        "to clear them. A comparator reads the trip count, up to 15.",
    "calibration_key": "Links sources to wall panels. Click any instrument, Speedometer, Stressometer or block with a "
                       "comparator or redstone output to pick it up, then click a panel to put it there. A key renamed "
                       "in an anvil labels the slot with its name. Sneak-click a linked slot to set its label, unit "
                       "and scale (the ends a dial shows) or to unlink it.",
    "peak_hold_dial": "Sits on a wall and reads the block behind it, or the redstone reaching it. The needle is the "
                      "signal now, the two marks the lowest and highest so far. A comparator reads the highest. Click "
                      "it with an empty hand to start over.",
    "instrument_panel": "Shows up to four linked readings, one per quarter. The comparator reads the highest of them. "
                        "Links reach any distance in the same dimension but only read loaded chunks.",
    "big_digit_display": "Displays with the same facing placed side by side join into one, up to 8 wide. It shows the "
                         "first linked source among them, or the redstone signal at its left end when none is linked.",
    "annunciator": "Eight lamps in two columns, each linked to a source and named. A lamp lights while its switch or "
                   "alarm signals (other blocks: while their output is above 0). New lamps beep and blink until the "
                   "panel is clicked with an empty hand. It gives a redstone signal while any lamp is lit; a "
                   "comparator counts them.",
    "remote_dial": "Copies one linked source: its needle or digits, comparator and redstone signal, at any distance in "
                   "the same dimension while the source is loaded.",
    "rate_meter": "Mounted on a belt, depot, chute, chest or machine, it shows the items per minute over the last 60 "
                  "seconds: items leaving a belt or depot, items arriving in an inventory. An empty hand steps the dial's "
                  "full scale (60, 120, 600, 1200 or 3600), sneaking clears it. A comparator reads the needle.",
    "item_totalizer": "Counts, by item, what leaves the belt or depot behind it or arrives in the inventory behind it. "
                      "The face shows the total; goggles and a Display Link list the 5 biggest. It keeps up to 64 kinds. "
                      "Sneak-click it with an empty hand to clear. The comparator rises one level each time the total "
                      "doubles.",
    "idle_monitor": "Gives a redstone signal when the block behind it has stood still, or its items and fluids have not "
                    "changed, for the set time: 10, 30, 60, 120 or 300 seconds (30 to begin with, an empty hand steps "
                    "it). A comparator reads the progress, 15 when idle.",
    "jam_detector": "Gives a redstone signal when the same item sits on the belt segment or depot behind it, or an "
                    "inventory stays full and unchanged, for the set time: 5, 10, 20, 30 or 60 seconds (10 to begin "
                    "with, an empty hand steps it). A comparator reads the progress, 15 when jammed.",
    "fluid_totalizer": "Sits in a fluid line: pipes or pumps fill its back, and it pushes into the tank in front or a "
                       "pump pulls from there (it does not push into a pipe by itself). It counts every mB let in. "
                       "Sneak-click it with an empty hand to clear. The comparator rises one level each time the total "
                       "doubles, starting at 1 bucket.",
    "batching_valve": "Fills like the Fluid Totalizer but lets in exactly one batch, then shuts. Set the batch on a side "
                      "face in steps of 250 mB, up to 64,000 mB (1,000 to begin with). A redstone pulse or an empty hand "
                      "starts the next batch. A comparator reads the progress, 15 once the batch is through.",
    "light_meter": "Shows the light level on its face, 0 to 15, daylight included. A comparator reads the same level; "
                   "goggles split it into block and sky light.",
    "altimeter": "Shows the height (Y) of the block it is on. The dial and comparator span the build height, bottom to "
                 "top; goggles add the height above sea level.",
    "rangefinder": "Looks straight out from its face and shows how many blocks of space there are before the first solid "
                   "block, up to 64. A comparator reads the distance up to 15, and 0 when nothing is in range.",
    "entity_radar": "Counts monsters, players or animals in a cube around it once a second: empty hand picks which, "
                    "sneaking steps the radius (8, 16 or 32 blocks). A comparator reads the count, up to 15.",
    "crop_meter": "Averages the ripeness of crops in the 9 by 9 field in front of it, at its height and two blocks "
                  "below. A comparator reads it; when every crop is ripe its lamp lights and it gives a redstone signal.",
    "tick_meter": "Shows the server's average milliseconds per tick. At 50 and below the server keeps its 20 ticks a "
                  "second; above that the lamp lights and it gives a redstone signal. A comparator reads 0 to 15 for 0 "
                  "to 50 ms.",
    "day_moon_dial": "Shows the time of day on a 24 hour dial, to ten minutes, with the day count below. At night its "
                     "lamp lights and it gives a redstone signal. A comparator reads the moon phase, 1 (full) to 8.",
    "xp_meter": "Shows the experience level of the nearest player within 8 blocks, with the progress to the next level "
                "on the dial. From level 30 it gives a redstone signal. A comparator reads the level, up to 15.",
    "apiary_meter": "Hang it on a beehive or bee nest: it shows the honey level (0 to 5) and the bees inside. When the "
                    "honey is ready it gives a redstone signal. A comparator reads the honey, 15 when full.",
    "compressed_entity_radar": "An Entity Radar with a radius of 32, 48 or 64 blocks.",
    "compressed_rangefinder": "A Rangefinder that reaches 256 blocks of loaded chunks. A comparator spreads that range "
                              "over 1 to 15.",
    "surveyor_tablet": "Click up to 8 instruments, gauges or blocks with a redstone output to remember them (click again "
                       "to remove). Use it in the air to list every reading; sneak-use in the air to forget them all. "
                       "It reads loaded chunks in the same dimension.",
}

TEXT = {
    "full_scale": "Full scale", "band": "Speed band", "from": "From", "to": "To", "thresholds": "Switching points",
    "on_at": "On at", "off_at": "Off at", "rpm": "Speed: %1$s RPM", "scale": "Full scale: %1$s RPM",
    "band_range": "Band: %1$s to %2$s RPM", "output_on": "Signal: on", "output_off": "Signal: off",
    "usage": "Usage: %1$s", "threshold_range": "On at %1$s, off at %2$s", "spare": "Spare: %1$s su",
    "load": "Load: %1$s of %2$s su", "used": "Used: %1$s SU-min", "offered": "Offered: %1$s SU-min",
    "average": "Average usage: %1$s", "since": "Counting for %1$s", "overstressed": "OVERSTRESSED",
    "normal": "Network is fine", "trips": "Trips: %1$s", "last_trip": "Last trip: day %1$s at %2$s",
    "never": "No trip recorded",
}

GATE_TEXT = {
    "batch": "Batch size", "total": "Total: %1$s mB", "through": "Batch: %1$s of %2$s mB",
    "shut": "Shut: pulse to start the next", "open": "Open",
}

PANEL_TEXT = {
    "unlinked": "Not linked. Use a Calibration Key.", "offline": "Offline", "alarm": "ALARM", "ok": "ok",
    "signal": "Signal: %1$s", "now": "Now: %1$s", "low": "Lowest: %1$s", "high": "Highest: %1$s",
    "key.picked": "Picked up %1$s", "key.empty": "Pick up a source first", "key.linked": "Linked to slot %1$s",
    "key.invalid": "That source cannot be linked here", "key.holding": "Holding source at %1$s %2$s %3$s",
    "screen.title": "Calibrate slot %1$s", "screen.label": "Label (blank: block name)",
    "screen.range": "Dial ends: low and high (blank: as is)", "screen.unit": "Unit", "screen.done": "Done",
    "screen.unlink": "Unlink", "rate": "Rate: %1$s items/min", "rate_scale": "Full scale: %1$s",
    "total": "Total: %1$s", "more_kinds": "and %1$s more kinds", "nothing": "Nothing to watch behind it",
    "limit": "Limit: %1$s s", "idle": "IDLE for %1$s s", "quiet": "Quiet for %1$s s",
    "jammed": "JAMMED for %1$s s", "waiting": "Unchanged for %1$s s",
    "light": "Light: %1$s", "light_parts": "Block %1$s, sky %2$s", "height": "Height: Y %1$s",
    "sea": "Above sea level: %1$s", "range": "Clear ahead: %1$s blocks", "range_none": "Nothing within %1$s blocks",
    "radar.monsters": "Monsters: %1$s", "radar.players": "Players: %1$s", "radar.animals": "Animals: %1$s",
    "radar_radius": "Radius: %1$s", "no_crops": "No crops in front", "ripeness": "Ripeness: %1$s%%",
    "ripe_count": "Ripe: %1$s of %2$s",
    "clock": "Time: %1$s", "day": "Day %1$s", "moon.0": "Full moon", "moon.1": "Waning gibbous",
    "moon.2": "Last quarter", "moon.3": "Waning crescent", "moon.4": "New moon", "moon.5": "Waxing crescent",
    "moon.6": "First quarter", "moon.7": "Waxing gibbous", "xp_level": "Level: %1$s",
    "xp_progress": "To next level: %1$s%%", "xp_nobody": "No player within %1$s blocks",
    "honey": "Honey: %1$s of %2$s", "bees": "Bees inside: %1$s", "no_hive": "No hive behind it",
    "tablet.added": "Added %1$s (%2$s of %3$s)", "tablet.removed": "Removed %1$s (%2$s of %3$s)",
    "tablet.full": "The tablet holds %1$s sources", "tablet.empty": "Click a source to add it first",
    "tablet.cleared": "Forgot all sources", "tablet.holding": "Sources: %1$s of %2$s", "tablet.offline": "Offline",
    "tablet.line": "%1$s (%2$s %3$s %4$s): %5$s", "mspt": "Tick: %1$s ms", "tps": "TPS: %1$s",
}


def make_lang():
    entries = {"createevenmorerecipes.display_source.instrument": "Instrument"}
    for name, (title, summary, condition, behaviour) in NAMES.items():
        key = "block.createevenmorerecipes." + name
        entries[key] = title
        entries.update(g.tooltip(key, summary, (condition, behaviour)))
        entries["advancements.createevenmorerecipes.kinetic.%s.title" % name] = ADVANCEMENTS[name][0]
        entries["advancements.createevenmorerecipes.kinetic.%s.description" % name] = ADVANCEMENTS[name][1]
        entries["createevenmorerecipes.jei.info.measuring." + name] = JEI[name]
    entries["item.createevenmorerecipes.calibration_key"] = "Calibration Key"
    entries["item.createevenmorerecipes.surveyor_tablet"] = "Surveyor's Tablet"
    entries["createevenmorerecipes.jei.info.measuring.surveyor_tablet"] = JEI["surveyor_tablet"]
    for name, (title, _) in DECOR.items():
        entries["block.createevenmorerecipes." + name] = title
    entries["createevenmorerecipes.jei.info.measuring.calibration_key"] = JEI["calibration_key"]
    for key, text in PANEL_TEXT.items():
        entries["createevenmorerecipes.panel." + key] = text
    for key, text in TEXT.items():
        entries["createevenmorerecipes.instrument." + key] = text
    for key, text in GATE_TEXT.items():
        entries["createevenmorerecipes.flow_gate." + key] = text
    g.lang(entries)


if __name__ == "__main__":
    make_art()
    make_panel_art()
    make_gate_art()
    make_data()
    make_lang()
