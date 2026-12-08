#!/usr/bin/env python3
"""Generates the Millworks M6b Railway textures, models, blockstates, item models and loot tables. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/millworks/gen_railway.py

Blocks: semaphore_signal, buffer_stop, water_crane, train_loading_chute, railway_crossing_gate.
Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/millworks/railway_*.png
    models/block/millworks/<id>*.json, models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
STEEL = [(0x20, 0x22, 0x26), (0x35, 0x39, 0x3F), (0x45, 0x4A, 0x52), (0x83, 0x8D, 0x9C), (0x9A, 0xA6, 0xB8)]
BRONZE = [(0x5D, 0x33, 0x0F), (0x75, 0x41, 0x12), (0xA4, 0x59, 0x16), (0xD6, 0x94, 0x5A)]
RED = [(0x8A, 0x14, 0x14), (0xB3, 0x1B, 0x1B), (0xD2, 0x2A, 0x24)]
WHITE = [(0xD8, 0xD8, 0xD4), (0xF0, 0xF0, 0xEC)]

TEX = "block/millworks/railway_"


def noise(palette, weights, seed):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choices(palette, weights)[0] + (255,)
    return img


def stripes(a, b, seed, hazard=True):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = (a if ((x + y) // 4) % 2 == 0 else b) + (255,)
    return img


def flat(colours, seed):
    """A flat panel with a one pixel darker rim, colours = (rim, body, light)."""
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            c = colours[0] if edge else (colours[1] if rng.random() < 0.85 else colours[2])
            px[x, y] = c + (255,)
    return img


def textures():
    out = ASSETS / "textures" / TEX.rsplit("/", 1)[0]
    out.mkdir(parents=True, exist_ok=True)
    items = {
        "cast_iron": noise(GRAPHITE[:3], [3, 6, 2], 601),
        "steel": noise(STEEL[1:4], [4, 5, 2], 602),
        "bronze": noise(BRONZE, [1, 3, 4, 2], 603),
        "red": flat(RED, 604),
        "hazard": stripes((0xE8, 0xC0, 0x1C), (0x20, 0x22, 0x26), 605),
        "arm": stripes(RED[1], WHITE[1], 606),
        "lamp_off": flat(((0x30, 0x20, 0x20), (0x4A, 0x32, 0x32), (0x5A, 0x3C, 0x3C)), 607),
        "lamp_red": flat(((0xB0, 0x20, 0x20), (0xFF, 0x3A, 0x30), (0xFF, 0x7A, 0x6A)), 608),
        "lamp_amber": flat(((0xB0, 0x78, 0x10), (0xFF, 0xB8, 0x20), (0xFF, 0xE0, 0x80)), 609),
        "lamp_green": flat(((0x18, 0x80, 0x30), (0x30, 0xE0, 0x50), (0x90, 0xFF, 0xA0)), 610),
        "flange_load": flat(((0x18, 0x6A, 0x28), (0x2E, 0xA8, 0x44), (0x4C, 0xC8, 0x62)), 611),
        "flange_unload": flat(((0xA0, 0x4A, 0x10), (0xE0, 0x7A, 0x1A), (0xF8, 0xA0, 0x40)), 612),
        "water": flat(((0x20, 0x40, 0xA0), (0x38, 0x68, 0xE0), (0x70, 0x98, 0xF0)), 613),
    }
    for name, img in items.items():
        img.save(out / ("railway_%s.png" % name), optimize=False)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def face_uv(face, f, t):
    ax = {"north": (0, 1), "south": (0, 1), "east": (2, 1), "west": (2, 1), "up": (0, 2), "down": (0, 2)}[face]
    a0, a1 = f[ax[0]], t[ax[0]]
    b0, b1 = f[ax[1]], t[ax[1]]
    if min(f) < 0 or max(t) > 16:
        return [0, 0, 16, 16]
    if ax[1] == 1:
        return [a0, 16 - b1, a1, 16 - b0]
    return [a0, b0, a1, b1]


def cube(f, t, tex, rot=None):
    el = {"from": list(f), "to": list(t), "faces": {}}
    for face in ("north", "south", "east", "west", "up", "down"):
        el["faces"][face] = {"uv": face_uv(face, f, t), "texture": "#" + tex}
    if rot:
        el["rotation"] = {"origin": rot[0], "axis": rot[1], "angle": rot[2]}
    return el


def model(textures_, elements):
    t = {"particle": textures_["particle"]}
    t.update(textures_)
    return {"parent": "minecraft:block/block", "textures": {k: "%s:%s" % (MOD, v) for k, v in t.items()},
            "elements": elements}


def save_model(name, data):
    write_json(ASSETS / "models/block/millworks" / (name + ".json"), data)


def ref(name):
    return "%s:block/millworks/%s" % (MOD, name)


ROT = {"north": 0, "east": 90, "south": 180, "west": 270}


def rot_y(facing, base="north"):
    r = (ROT[facing] - ROT[base]) % 360
    return {"y": r} if r else {}


def loot(block, prop=None):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}
    pool = {"rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}
    if prop:
        pool["conditions"].append({"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block),
                                   "properties": {prop[0]: prop[1]}})
    write_json(DATA / "loot_table/blocks" / (block + ".json"),
               {"type": "minecraft:block", "pools": [pool]})


def item_model(block, parent):
    write_json(ASSETS / "models/item" / (block + ".json"), {"parent": ref(parent)})


# ---------------------------------------------------------------- semaphore
def semaphore():
    base = {"iron": TEX + "cast_iron", "steel": TEX + "steel", "particle": TEX + "cast_iron"}
    save_model("semaphore_signal_lower", model(base, [
        cube((4, 0, 4), (12, 3, 12), "steel"), cube((6, 3, 6), (10, 16, 10), "iron")]))
    lamp = {"stop": "lamp_red", "caution": "lamp_amber", "clear": "lamp_green"}
    for aspect in ("stop", "caution", "clear"):
        tex = dict(base, arm=TEX + "arm", lamp=TEX + lamp[aspect])
        post = [cube((6, 0, 6), (10, 12, 10), "iron"), cube((5, 12, 5), (11, 14, 11), "steel")]
        if aspect == "stop":
            arm = [cube((10, 9, 7), (14, 11, 9), "arm"), cube((14, 8.5, 6.5), (16, 11.5, 9.5), "lamp")]
        elif aspect == "caution":
            r = ([10, 10, 8], "z", -45)
            arm = [cube((10, 9, 7), (14, 11, 9), "arm", r), cube((14, 8.5, 6.5), (16, 11.5, 9.5), "lamp", r)]
        else:
            arm = [cube((10, 5, 7), (12, 11, 9), "arm"), cube((9.5, 3, 6.5), (12.5, 5, 9.5), "lamp")]
        save_model("semaphore_signal_upper_" + aspect, model(tex, post + arm))
    variants = {}
    for facing in ROT:
        r = rot_y(facing, "east")
        variants["half=lower,facing=" + facing] = dict({"model": ref("semaphore_signal_lower")}, **r)
        for aspect in lamp:
            variants["half=upper,aspect=%s,facing=%s" % (aspect, facing)] = dict(
                {"model": ref("semaphore_signal_upper_" + aspect)}, **r)
    write_json(ASSETS / "blockstates/semaphore_signal.json", {"variants": variants})
    item_model("semaphore_signal", "semaphore_signal_upper_caution")
    loot("semaphore_signal", ("half", "lower"))


# ---------------------------------------------------------------- buffer stop
def buffer_stop():
    tex = {"iron": TEX + "cast_iron", "steel": TEX + "steel", "red": TEX + "red", "bronze": TEX + "bronze",
           "particle": TEX + "cast_iron"}
    els = [cube((0, 0, 0), (16, 3, 16), "iron"), cube((0, 3, 12), (16, 14, 16), "iron"),
           cube((0, 14, 12), (16, 16, 16), "steel")]
    for x in (2, 10):
        els += [cube((x + 1, 5, 6), (x + 3, 9, 12), "steel"),   # spring column
                cube((x, 4, 3), (x + 4, 10, 6), "red"),          # buffer head
                cube((x + 0.5, 4.5, 8), (x + 3.5, 5.5, 9), "bronze"),
                cube((x + 0.5, 8.5, 8), (x + 3.5, 9.5, 9), "bronze")]
    save_model("buffer_stop", model(tex, els))
    write_json(ASSETS / "blockstates/buffer_stop.json", {"variants": {
        "facing=" + f: dict({"model": ref("buffer_stop")}, **rot_y(f)) for f in ROT}})
    item_model("buffer_stop", "buffer_stop")
    loot("buffer_stop")


# ---------------------------------------------------------------- water crane
def water_crane():
    tex = {"iron": TEX + "cast_iron", "steel": TEX + "steel", "water": TEX + "water", "particle": TEX + "cast_iron"}
    save_model("water_crane_bottom", model(tex, [
        cube((2, 0, 2), (14, 16, 14), "iron"), cube((1, 2, 1), (15, 4, 15), "steel"),
        cube((1, 11, 1), (15, 13, 15), "steel")]))
    save_model("water_crane_middle", model(tex, [
        cube((5, 0, 5), (11, 16, 11), "iron"), cube((4, 6, 4), (12, 8, 12), "steel")]))
    for filling in (False, True):
        els = [cube((5, 0, 5), (11, 10, 11), "iron"), cube((4, 10, 4), (12, 13, 12), "steel"),
               cube((6, 8, -14), (10, 12, 10), "iron"), cube((5, 7, -15), (11, 13, -12), "steel")]
        if filling:
            els += [cube((6, 0, -14), (10, 7, -10), "iron"), cube((7.5, -9, -13), (8.5, 0, -11), "water")]
        else:
            els += [cube((6, 4, -14), (10, 8, -10), "iron")]
        save_model("water_crane_top_" + ("filling" if filling else "idle"), model(tex, els))
    variants = {"part=bottom": {"model": ref("water_crane_bottom")}, "part=middle": {"model": ref("water_crane_middle")}}
    for f in ROT:
        for filling in (False, True):
            variants["part=top,filling=%s,facing=%s" % (str(filling).lower(), f)] = dict(
                {"model": ref("water_crane_top_" + ("filling" if filling else "idle"))}, **rot_y(f))
    write_json(ASSETS / "blockstates/water_crane.json", {"variants": variants})
    item_model("water_crane", "water_crane_bottom")
    loot("water_crane", ("part", "bottom"))


# ---------------------------------------------------------------- loading chute
def chute():
    for mode in ("load", "unload"):
        tex = {"steel": TEX + "steel", "hazard": TEX + "hazard", "flange": TEX + "flange_" + mode,
               "particle": TEX + "steel"}
        els = [cube((4, 9, 4), (12, 16, 12), "steel"), cube((2, 6, 2), (14, 9, 14), "flange"),
               cube((5, 1, 5), (11, 6, 11), "steel"), cube((3, 0, 3), (13, 1, 13), "hazard"),
               cube((3, 13, 3), (13, 16, 4), "steel"), cube((3, 13, 12), (13, 16, 13), "steel")]
        save_model("train_loading_chute_" + mode, model(tex, els))
    write_json(ASSETS / "blockstates/train_loading_chute.json", {"variants": {
        "mode=load": {"model": ref("train_loading_chute_load")},
        "mode=unload": {"model": ref("train_loading_chute_unload")}}})
    item_model("train_loading_chute", "train_loading_chute_load")
    loot("train_loading_chute")


# ---------------------------------------------------------------- crossing gate
def gate():
    tex = {"steel": TEX + "steel", "iron": TEX + "cast_iron", "arm": TEX + "arm", "bronze": TEX + "bronze",
           "particle": TEX + "steel", "off": TEX + "lamp_off", "on": TEX + "lamp_red"}
    def build(name, left, right, closed):
        els = [cube((4, 0, 10), (12, 2, 16), "iron"), cube((6, 2, 12), (10, 16, 16), "steel"),
               cube((10, 9, 13), (12, 12, 15), "bronze"),
               cube((6, 12, 10), (8, 14, 12), left), cube((8, 12, 10), (10, 14, 12), right),
               cube((6, 9, 10), (8, 11, 12), left), cube((8, 9, 10), (10, 11, 12), right)]
        if closed:
            els.append(cube((7, 13, -16), (9, 15, 12), "arm"))
        else:
            els.append(cube((7, 15, 13), (9, 31, 15), "arm"))
        save_model(name, model(tex, els))
    build("railway_crossing_gate_open", "off", "off", False)
    build("railway_crossing_gate_closed_a", "on", "off", True)
    build("railway_crossing_gate_closed_b", "off", "on", True)
    variants = {}
    for f in ROT:
        r = rot_y(f)
        variants["facing=%s,closed=false" % f] = dict({"model": ref("railway_crossing_gate_open")}, **r)
        variants["facing=%s,closed=true,lit=true" % f] = dict({"model": ref("railway_crossing_gate_closed_a")}, **r)
        variants["facing=%s,closed=true,lit=false" % f] = dict({"model": ref("railway_crossing_gate_closed_b")}, **r)
    write_json(ASSETS / "blockstates/railway_crossing_gate.json", {"variants": variants})
    item_model("railway_crossing_gate", "railway_crossing_gate_open")
    loot("railway_crossing_gate")


def main():
    textures()
    semaphore()
    buffer_stop()
    water_crane()
    chute()
    gate()


if __name__ == "__main__":
    main()
