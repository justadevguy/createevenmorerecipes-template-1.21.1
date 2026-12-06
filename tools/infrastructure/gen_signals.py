#!/usr/bin/env python3
"""Generates the Signals textures, models, blockstates and loot tables (Infrastructure stage I4). Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_signals.py

Blocks: bell_alarm, factory_siren, warning_beacon, floodlight, smoke_detector, emergency_stop. Every model is built standing on
the floor (its back at y=0, pointing up); the blockstates turn it onto the wall / ceiling / any facing.
Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/infrastructure/*.png
    models/block/infrastructure/*.json, models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json
"""

import itertools
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

BRONZE = [(0x5D, 0x33, 0x0F), (0x75, 0x41, 0x12), (0xA4, 0x59, 0x16), (0xD6, 0x94, 0x5A), (0xD5, 0xB0, 0x8F)]
STEEL = [(0x20, 0x22, 0x26), (0x35, 0x39, 0x3F), (0x45, 0x4A, 0x52), (0x83, 0x8D, 0x9C), (0x9A, 0xA6, 0xB8)]
COLORS = {"amber": (0xFF, 0xA3, 0x1A), "red": (0xE0, 0x24, 0x1C), "green": (0x3C, 0xD6, 0x3C), "blue": (0x2F, 0x6B, 0xF0)}

TEX = ASSETS / "textures/block/infrastructure"
MODELS = ASSETS / "models/block/infrastructure"


def metal(ramp, seed):
    """A brushed metal tile: noisy mid tone, light top/left edge, dark bottom/right edge."""
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            c = ramp[rng.choice((1, 2, 2, 2, 3))]
            if x == 0 or y == 0:
                c = ramp[3]
            if x == 15 or y == 15:
                c = ramp[0]
            img.putpixel((x, y), c + (255,))
    return img


def rivets(img, ramp):
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        img.putpixel((x, y), ramp[4] + (255,))
        img.putpixel((x + (1 if x < 8 else -1), y), ramp[0] + (255,))
    return img


def glass(colour, alpha, seed):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            k = 1.0 + (0.12 if (x + y) % 7 == 0 else 0) - (0.10 if rng.random() < .15 else 0)
            if x in (0, 15) or y in (0, 15):
                k *= 0.8
            c = tuple(max(0, min(255, round(v * k))) for v in colour)
            img.putpixel((x, y), c + (alpha,))
    return img


def solid(colour, seed, border=0.7):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            k = border if x in (0, 15) or y in (0, 15) else 1.0 + rng.choice((-.06, 0, 0, .06))
            img.putpixel((x, y), tuple(max(0, min(255, round(v * k))) for v in colour) + (255,))
    return img


def detector(alarm):
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            edge = x in (0, 15) or y in (0, 15)
            c = (0xA9, 0xAB, 0xA6) if edge else (0xDD, 0xDE, 0xD6) if (x + y) % 5 else (0xD0, 0xD2, 0xCA)
            img.putpixel((x, y), c + (255,))
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11), (8, 3), (8, 12), (3, 8), (12, 8)):
        img.putpixel((x, y), (0x3A, 0x3C, 0x40, 255))
    led = (0xFF, 0x30, 0x20) if alarm else (0x4A, 0x14, 0x12)
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        img.putpixel((x, y), led + (255,))
    return img


def hazard(seed):
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            c = (0xE8, 0xC0, 0x1C) if ((x + y) // 3) % 2 == 0 else (0x22, 0x22, 0x24)
            if x in (0, 15) or y in (0, 15):
                c = (0x14, 0x14, 0x16)
            img.putpixel((x, y), c + (255,))
    return img


def grid(on):
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            line = x % 5 == 0 or y % 5 == 0
            if on:
                c = (0xFF, 0xF4, 0xC8) if not line else (0xE0, 0xC8, 0x80)
            else:
                c = (0x9C, 0xA0, 0xA0) if not line else (0x5A, 0x5C, 0x60)
            img.putpixel((x, y), c + (255,))
    return img


def button(colour, seed):
    img = solid(colour, seed, 0.6)
    hi = tuple(min(255, round(v * 1.35)) for v in colour) + (255,)
    for x, y in ((4, 4), (5, 4), (4, 5), (5, 5), (6, 4), (4, 6)):
        img.putpixel((x, y), hi)
    return img


def write_textures():
    TEX.mkdir(parents=True, exist_ok=True)
    out = {
        "bell_alarm": rivets(metal(BRONZE, 401), BRONZE),
        "bell_alarm_plate": rivets(metal(STEEL, 402), STEEL),
        "factory_siren": rivets(metal(STEEL, 403), STEEL),
        "factory_siren_horn": metal(BRONZE, 404),
        "warning_beacon_base": rivets(metal(STEEL, 405), STEEL),
        "floodlight": rivets(metal(STEEL, 406), STEEL),
        "floodlight_lens_off": grid(False),
        "floodlight_lens_on": grid(True),
        "smoke_detector": detector(False),
        "smoke_detector_alarm": detector(True),
        "emergency_stop_base": hazard(407),
        "emergency_stop_button": button((0xD0, 0x1C, 0x1C), 408),
        "emergency_stop_button_latched": button((0x7A, 0x10, 0x10), 409),
    }
    for i, (name, colour) in enumerate(COLORS.items()):
        out["beacon_dome_" + name] = glass(colour, 120, 410 + i)
        out["beacon_dome_" + name + "_lit"] = glass(tuple(min(255, v + 40) for v in colour), 190, 420 + i)
        out["beacon_lens_" + name] = solid(colour, 430 + i, 0.8)
    for name, img in out.items():
        img.save(TEX / (name + ".png"))


# ---- models -------------------------------------------------------------------------------------------------------

def tex(name):
    return "%s:block/infrastructure/%s" % (MOD, name)


def box(frm, to, texture, emit=0):
    face = {"texture": "#" + texture}
    if emit:
        face["light_emission"] = emit
    return {"from": frm, "to": to, "faces": {d: dict(face) for d in ("north", "east", "south", "west", "up", "down")}}


def model(textures, elements, render_type=None):
    m = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if render_type:
        m["render_type"] = render_type
    return m


def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def write_models():
    M = MODELS
    # Bell Alarm: plate, post, two-step bell, hook.
    dump(M / "bell_alarm.json", model(
        {"particle": tex("bell_alarm"), "0": tex("bell_alarm"), "1": tex("bell_alarm_plate")},
        [box([4, 0, 4], [12, 1.5, 12], "1"), box([7.5, 1.5, 7.5], [8.5, 12, 8.5], "1"),
         box([4, 2, 4], [12, 5, 12], "0"), box([5, 5, 5], [11, 8, 11], "0"), box([7, 8, 7], [9, 10, 9], "1")]))
    # Factory Siren: plate, stem, flared horn mouth.
    dump(M / "factory_siren.json", model(
        {"particle": tex("factory_siren"), "0": tex("factory_siren"), "1": tex("factory_siren_horn")},
        [box([3, 0, 3], [13, 2, 13], "0"), box([5, 2, 5], [11, 8, 11], "0"), box([4, 8, 4], [12, 10, 12], "1"),
         box([3, 10, 3], [13, 12, 13], "1")]))
    # Warning Beacon: steel foot, glass dome, static lens (unlit only; lit, the block entity renderer spins it).
    for name in COLORS:
        base = [box([5, 0, 5], [11, 2, 11], "0")]
        lens = [box([5.5, 3, 7.5], [10.5, 6, 8.5], "2"), box([7.5, 3, 5.5], [8.5, 6, 10.5], "2")]
        dump(M / ("warning_beacon_%s_unlit.json" % name), model(
            {"particle": tex("warning_beacon_base"), "0": tex("warning_beacon_base"), "1": tex("beacon_dome_" + name),
             "2": tex("beacon_lens_" + name)},
            base + lens + [box([5, 2, 5], [11, 7, 11], "1")], "minecraft:translucent"))
        dump(M / ("warning_beacon_%s_lit.json" % name), model(
            {"particle": tex("warning_beacon_base"), "0": tex("warning_beacon_base"), "1": tex("beacon_dome_%s_lit" % name)},
            base + [box([5, 2, 5], [11, 7, 11], "1", 12)], "minecraft:translucent"))
        dump(M / ("beacon_lens_%s.json" % name), model(
            {"particle": tex("beacon_lens_" + name), "2": tex("beacon_lens_" + name)}, lens, "minecraft:cutout"))
    # Floodlight: foot, housing, lens.
    for state, lens in (("off", "floodlight_lens_off"), ("on", "floodlight_lens_on")):
        dump(M / ("floodlight_%s.json" % state), model(
            {"particle": tex("floodlight"), "0": tex("floodlight"), "1": tex(lens)},
            [box([3, 0, 3], [13, 2, 13], "0"), box([4, 2, 4], [12, 5, 12], "0"), box([3.5, 5, 3.5], [12.5, 6.5, 12.5], "0"),
             {"from": [4.5, 6.5, 4.5], "to": [11.5, 7, 11.5],
              "faces": {"up": {"texture": "#1", **({"light_emission": 15} if state == "on" else {})},
                        "down": {"texture": "#0"}, "north": {"texture": "#0"}, "east": {"texture": "#0"},
                        "south": {"texture": "#0"}, "west": {"texture": "#0"}}}]))
    # Smoke Detector: a disc.
    for state, t in (("idle", "smoke_detector"), ("alarm", "smoke_detector_alarm")):
        dump(M / ("smoke_detector_%s.json" % state), model(
            {"particle": tex("smoke_detector"), "0": tex(t)},
            [box([4, 0, 4], [12, 2, 12], "0"), box([5, 2, 5], [11, 3, 11], "0")]))
    # Emergency Stop: hazard plate, collar, mushroom button (raised, or pushed in when latched).
    for state, t, top in (("released", "emergency_stop_button", 6), ("latched", "emergency_stop_button_latched", 4)):
        dump(M / ("emergency_stop_%s.json" % state), model(
            {"particle": tex("emergency_stop_base"), "0": tex("emergency_stop_base"), "1": tex(t)},
            [box([3, 0, 3], [13, 2, 13], "0"), box([6, 2, 6], [10, 3.5, 10], "0"), box([4.5, 3.5, 4.5], [11.5, top, 11.5], "1")]))


# ---- blockstates, items, loot -------------------------------------------------------------------------------------

DIRECTIONAL = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "east": {"x": 90, "y": 90},
               "south": {"x": 90, "y": 180}, "west": {"x": 90, "y": 270}}
FLOOR_Y = {"north": 0, "east": 90, "south": 180, "west": 270}
CEILING_Y = {"north": 180, "east": 270, "south": 0, "west": 90}
WALL_Y = {"north": 0, "east": 90, "south": 180, "west": 270}


def m(name):
    return {"model": "%s:block/infrastructure/%s" % (MOD, name)}


def directional_state(block, props, pick):
    """props: {name: [values]} besides facing; pick(**props) -> model name."""
    variants = {}
    names = list(props)
    for facing, rot in DIRECTIONAL.items():
        for combo in itertools.product(*(props[n] for n in names)):
            kw = dict(zip(names, combo))
            key = ",".join(["facing=" + facing] + ["%s=%s" % (n, str(v).lower()) for n, v in kw.items()])
            variants[key] = {**m(pick(**kw)), **rot}
    dump(ASSETS / ("blockstates/%s.json" % block), {"variants": variants})


def face_state(block, props, pick):
    variants = {}
    names = list(props)
    for face, (xrot, ymap) in (("floor", (0, FLOOR_Y)), ("wall", (90, WALL_Y)), ("ceiling", (180, CEILING_Y))):
        for facing, y in ymap.items():
            for combo in itertools.product(*(props[n] for n in names)):
                kw = dict(zip(names, combo))
                key = ",".join(["face=" + face, "facing=" + facing] + ["%s=%s" % (n, str(v).lower()) for n, v in kw.items()])
                rot = {}
                if xrot:
                    rot["x"] = xrot
                if y:
                    rot["y"] = y
                variants[key] = {**m(pick(**kw)), **rot}
    dump(ASSETS / ("blockstates/%s.json" % block), {"variants": variants})


def item_and_loot(block, item_model):
    dump(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/infrastructure/%s" % (MOD, item_model)})
    dump(DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def write_states():
    B = [True, False]
    face_state("bell_alarm", {"powered": B}, lambda powered: "bell_alarm")
    directional_state("factory_siren", {"powered": B}, lambda powered: "factory_siren")
    directional_state("warning_beacon", {"color": list(COLORS), "lit": B},
                      lambda color, lit: "warning_beacon_%s_%s" % (color, "lit" if lit else "unlit"))
    directional_state("floodlight", {"lit": B, "powered": B}, lambda lit, powered: "floodlight_" + ("on" if lit else "off"))
    face_state("smoke_detector", {"alarm": [0, 1, 2]}, lambda alarm: "smoke_detector_" + ("alarm" if alarm else "idle"))
    face_state("emergency_stop", {"stopped": B}, lambda stopped: "emergency_stop_" + ("latched" if stopped else "released"))
    item_and_loot("bell_alarm", "bell_alarm")
    item_and_loot("factory_siren", "factory_siren")
    item_and_loot("warning_beacon", "warning_beacon_amber_unlit")
    item_and_loot("floodlight", "floodlight_off")
    item_and_loot("smoke_detector", "smoke_detector_idle")
    item_and_loot("emergency_stop", "emergency_stop_released")


if __name__ == "__main__":
    write_textures()
    write_models()
    write_states()
