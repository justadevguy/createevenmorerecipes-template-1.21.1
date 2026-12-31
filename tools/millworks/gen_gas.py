#!/usr/bin/env python3
"""Millworks M2 Gas and Fire: textures, models, blockstates, item models and loot tables of the Gas Lamp, Gas Street
Light, Gasometer, Brazier and Coal Bunker. Deterministic: a rerun leaves `git status` clean.

    python3 tools/millworks/gen_gas.py
"""
import json
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD
TEX = ASSETS / "textures/block/millworks"
TP = MOD + ":block/millworks/"  # texture path prefix

CAST = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
STEEL = [(0x20, 0x22, 0x26), (0x35, 0x39, 0x3F), (0x45, 0x4A, 0x52), (0x83, 0x8D, 0x9C), (0x9A, 0xA6, 0xB8)]
HOT = [(0x7A, 0x1E, 0x08), (0xC8, 0x48, 0x10), (0xF0, 0x8A, 0x1C), (0xFF, 0xD2, 0x50)]
COAL = [(0x0C, 0x0C, 0x0E), (0x18, 0x18, 0x1B), (0x26, 0x26, 0x2A), (0x3A, 0x3A, 0x40)]


def save(name, img):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def noise(pal, seed, weights=None):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = pal[rnd.choices(range(len(pal)), weights or [1] * len(pal))[0]] + (255,)
    return img


def border(img, dark, light):
    px = img.load()
    for i in range(16):
        px[i, 0] = px[0, i] = light + (255,)
        px[i, 15] = px[15, i] = dark + (255,)
    return img


def rivets(img, pal):
    px = img.load()
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[x, y] = pal[-1] + (255,)
    return img


def textures():
    iron = border(noise(CAST, 11, [2, 4, 3, 1]), CAST[0], CAST[3])
    save("gas_iron", rivets(iron, CAST))
    # glass: clear, with a frame line and a bright streak (cutout, so only fully clear or fully opaque pixels)
    glass = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = glass.load()
    for i in range(16):
        px[i, 0] = px[i, 15] = CAST[1] + (255,)
        px[0, i] = px[15, i] = CAST[1] + (255,)
    for i in range(3, 10):
        px[3, i] = (210, 230, 235, 255)
    save("gas_lamp_glass", glass)
    glow = noise([(0xFF, 0xF2, 0xB0), (0xFF, 0xE0, 0x70), (0xFF, 0xFF, 0xD8)], 12, [3, 3, 2])
    save("gas_lamp_glow", glow)
    save("gas_lamp_mantle", noise([(0x6A, 0x62, 0x58), (0x55, 0x4E, 0x46), (0x7C, 0x74, 0x68)], 13))
    # gasometer: steel girders with a lattice
    frame = noise(STEEL, 21, [3, 4, 3, 1, 0.5])
    px = frame.load()
    for i in range(16):
        px[i, 0] = px[i, 15] = STEEL[3] + (255,)
        px[0, i] = px[15, i] = STEEL[1] + (255,)
    save("gasometer_frame", frame)
    plate = border(noise(STEEL, 22, [2, 4, 4, 1, 0.5]), STEEL[0], STEEL[3])
    save("gasometer_plate", rivets(plate, STEEL))
    bell = noise(STEEL, 23, [1, 3, 4, 2, 1])
    px = bell.load()
    for y in range(16):
        px[0, y] = px[8, y] = STEEL[1] + (255,)
        px[1, y] = px[9, y] = STEEL[4] + (255,)
    for x in range(16):
        px[x, 0] = px[x, 15] = STEEL[1] + (255,)
    save("gasometer_bell", bell)
    # brazier
    save("brazier_bowl", rivets(border(noise(CAST, 31, [2, 4, 3, 1]), CAST[0], CAST[2]), CAST))
    save("brazier_coals", noise(COAL, 32, [3, 3, 2, 1]))
    fire = noise(HOT, 33, [2, 3, 3, 2])
    save("brazier_embers", fire)
    # coal bunker
    side = border(noise(CAST, 41, [2, 4, 3, 1]), CAST[0], CAST[2])
    px = side.load()
    for y in range(6, 11):
        for x in range(2, 14):
            px[x, y] = COAL[(x * 3 + y * 5) % 4] + (255,)
    save("coal_bunker_side", side)
    top = border(noise(CAST, 42, [2, 4, 3, 1]), CAST[0], CAST[3])
    px = top.load()
    for y in range(4, 12):
        for x in range(4, 12):
            px[x, y] = COAL[(x + y) % 3] + (255,)
    save("coal_bunker_top", top)
    save("coal_bunker_bottom", noise(CAST, 43, [3, 4, 2, 0.3]))


# ---- models -----------------------------------------------------------------------------------------------------

def faces(frm, to, tex, skip=()):
    x1, y1, z1 = frm
    x2, y2, z2 = to
    uv = {
        "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
        "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
        "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1],
    }
    return {f: {"uv": uv[f], "texture": tex} for f in uv if f not in skip}


def box(frm, to, tex, skip=()):
    return {"from": list(frm), "to": list(to), "faces": faces(frm, to, tex, skip)}


def scaled(el, yoff, s):
    f, t = el["from"], el["to"]
    n = dict(el)
    n["from"] = [round(8 + (f[0] - 8) * s, 4), round((f[1] + yoff) * s, 4), round(8 + (f[2] - 8) * s, 4)]
    n["to"] = [round(8 + (t[0] - 8) * s, 4), round((t[1] + yoff) * s, 4), round(8 + (t[2] - 8) * s, 4)]
    return n


def write(path, obj):
    out = ASSETS / path
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(obj, indent=2) + "\n")


def block_model(name, textures, elements, cutout=True):
    m = {"parent": "minecraft:block/block", "textures": {"particle": textures["particle"], **textures}, "elements": elements}
    if cutout:
        m["render_type"] = "minecraft:cutout"
    write("models/block/millworks/%s.json" % name, m)


def item_model(item, parent):
    write("models/item/%s.json" % item, {"parent": parent})


def loot(block, conditions=None):
    pool_conds = [{"condition": "minecraft:survives_explosion"}] + (conditions or [])
    write_data("loot_table/blocks/%s.json" % block, {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": MOD + ":" + block}],
                   "conditions": pool_conds}],
        "random_sequence": MOD + ":blocks/" + block})


def write_data(path, obj):
    out = DATA / path
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(obj, indent=2) + "\n")


def mref(name):
    return MOD + ":block/millworks/" + name


# Gas Lamp / Street Light head: a glass lantern around a mantle
def lantern(ox, oy, oz, lit):
    mid = "#glow" if lit else "#mantle"
    return [
        box((4, oy, 4), (12, oy + 1, 12), "#iron"),
        box((5, oy + 1, 5), (11, oy + 9, 11), "#glass"),
        box((7, oy + 1, 7), (9, oy + 6, 9), mid),
        box((4, oy + 9, 4), (12, oy + 10, 12), "#iron"),
        box((6, oy + 10, 6), (10, oy + 11, 10), "#iron"),
    ]


def gas_lamp():
    for lit in (False, True):
        els = lantern(0, 0, 0, lit)
        textures = {"particle": TP + "gas_iron", "iron": TP + "gas_iron", "glass": TP + "gas_lamp_glass",
                    "glow": TP + "gas_lamp_glow", "mantle": TP + "gas_lamp_mantle"}
        block_model("gas_lamp_lit" if lit else "gas_lamp", textures, els)
    variants = {}
    for face, x in (("floor", 0), ("wall", 90), ("ceiling", 180)):
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for lit in ("false", "true"):
                key = "face=%s,facing=%s,lit=%s" % (face, facing, lit)
                v = {"model": mref("gas_lamp_lit" if lit == "true" else "gas_lamp")}
                yy = y
                if face == "ceiling":
                    yy = (y + 180) % 360
                if x:
                    v["x"] = x
                if yy:
                    v["y"] = yy
                variants[key] = v
    write("blockstates/gas_lamp.json", {"variants": variants})
    item_model("gas_lamp", mref("gas_lamp"))
    loot("gas_lamp")


def street_light():
    textures = {"particle": TP + "gas_iron", "iron": TP + "gas_iron", "glass": TP + "gas_lamp_glass",
                "glow": TP + "gas_lamp_glow", "mantle": TP + "gas_lamp_mantle"}
    bottom = [box((4, 0, 4), (12, 3, 12), "#iron"), box((6, 3, 6), (10, 16, 10), "#iron")]
    middle = [box((6, 0, 6), (10, 16, 10), "#iron")]

    def top(lit):
        return [box((6, 0, 6), (10, 4, 10), "#iron")] + lantern(0, 4, 0, lit)

    block_model("gas_street_light_bottom", textures, bottom)
    block_model("gas_street_light_middle", textures, middle)
    block_model("gas_street_light_top", textures, top(False))
    block_model("gas_street_light_top_lit", textures, top(True))
    # the item shows the whole post squeezed into one block
    els = [scaled(e, 0, 1 / 3) for e in bottom] + [scaled(e, 16, 1 / 3) for e in middle] + [scaled(e, 32, 1 / 3) for e in top(False)]
    block_model("gas_street_light_item", textures, els)
    write("blockstates/gas_street_light.json", {"variants": {
        "part=bottom,lit=false": {"model": mref("gas_street_light_bottom")},
        "part=bottom,lit=true": {"model": mref("gas_street_light_bottom")},
        "part=middle,lit=false": {"model": mref("gas_street_light_middle")},
        "part=middle,lit=true": {"model": mref("gas_street_light_middle")},
        "part=top,lit=false": {"model": mref("gas_street_light_top")},
        "part=top,lit=true": {"model": mref("gas_street_light_top_lit")}}})
    item_model("gas_street_light", mref("gas_street_light_item"))
    loot("gas_street_light", [{"condition": "minecraft:block_state_property", "block": MOD + ":gas_street_light",
                               "properties": {"part": "bottom"}}])


def gasometer():
    textures = {"particle": TP + "gasometer_plate", "frame": TP + "gasometer_frame", "plate": TP + "gasometer_plate"}
    posts = [box((0, 0, 0), (2, 16, 2), "#frame"), box((14, 0, 0), (16, 16, 2), "#frame"),
             box((0, 0, 14), (2, 16, 16), "#frame"), box((14, 0, 14), (16, 16, 16), "#frame")]
    rails = [box((2, 7, 0), (14, 9, 2), "#frame"), box((2, 7, 14), (14, 9, 16), "#frame"),
             box((0, 7, 2), (2, 9, 14), "#frame"), box((14, 7, 2), (16, 9, 14), "#frame")]
    floor = [box((0, 0, 0), (16, 1, 16), "#plate")]
    roof = [box((0, 15, 0), (16, 16, 16), "#plate")]
    models = {"single": posts + rails + floor + roof, "bottom": posts + rails + floor, "middle": posts + rails,
              "top": posts + rails + roof}
    for part, els in models.items():
        block_model("gasometer_" + part, textures, els)
    write("blockstates/gasometer.json", {"variants": {"part=%s" % p: {"model": mref("gasometer_" + p)} for p in models}})
    item_model("gasometer", mref("gasometer_single"))
    loot("gasometer")
    # the bell (partial model): a drum that rises inside the frame
    bell_tex = {"particle": TP + "gasometer_bell", "bell": TP + "gasometer_bell"}
    write("models/block/gasometer/bell.json", {
        "textures": bell_tex,
        "elements": [box((3, 0, 3), (13, 14, 13), "#bell"), box((7, 14, 7), (9, 15, 9), "#bell")]})


def brazier():
    textures = {"particle": TP + "brazier_bowl", "bowl": TP + "brazier_bowl", "coals": TP + "brazier_coals",
                "embers": TP + "brazier_embers"}

    def els(lit):
        top = "#embers" if lit else "#coals"
        return [
            box((2, 0, 2), (4, 6, 4), "#bowl"), box((12, 0, 2), (14, 6, 4), "#bowl"),
            box((2, 0, 12), (4, 6, 14), "#bowl"), box((12, 0, 12), (14, 6, 14), "#bowl"),
            box((4, 6, 4), (12, 9, 12), "#bowl"),
            box((2, 9, 2), (14, 10, 14), "#bowl"),
            box((2, 10, 2), (14, 14, 3), "#bowl"), box((2, 10, 13), (14, 14, 14), "#bowl"),
            box((2, 10, 3), (3, 14, 13), "#bowl"), box((13, 10, 3), (14, 14, 13), "#bowl"),
            {"from": [3, 10, 3], "to": [13, 12, 13], "faces": {"up": {"uv": [3, 3, 13, 13], "texture": top},
                                                                "north": {"uv": [3, 4, 13, 6], "texture": top},
                                                                "south": {"uv": [3, 4, 13, 6], "texture": top},
                                                                "east": {"uv": [3, 4, 13, 6], "texture": top},
                                                                "west": {"uv": [3, 4, 13, 6], "texture": top}}},
        ]

    block_model("brazier", textures, els(False))
    block_model("brazier_lit", textures, els(True))
    # every value of Create's BlazeBurnerBlock.HEAT_LEVEL, or the blockstate fails to load (the Brazier only uses none / kindled)
    variants = {"blaze=%s" % n: {"model": mref("brazier_lit" if n in ("kindled", "seething") else "brazier")}
                for n in ("none", "smouldering", "fading", "kindled", "seething")}
    write("blockstates/brazier.json", {"variants": variants})
    item_model("brazier", mref("brazier"))
    loot("brazier")


def coal_bunker():
    write("models/block/millworks/coal_bunker.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": TP + "coal_bunker_top", "bottom": TP + "coal_bunker_bottom", "side": TP + "coal_bunker_side"}})
    write("blockstates/coal_bunker.json", {"variants": {"": {"model": mref("coal_bunker")}}})
    item_model("coal_bunker", mref("coal_bunker"))
    loot("coal_bunker")


def tags():
    write_data("tags/fluid/lamp_gases.json", {"values": [
        MOD + ":coke_oven_gas", MOD + ":fuel_gas", MOD + ":biogas",
        # Fluid Expansion F8b: the gases it adds also feed Gas Lamps
        MOD + ":coal_gas", MOD + ":wood_gas", MOD + ":lpg", MOD + ":petroleum_gas",
        # Oil Works: Natural Gas
        MOD + ":natural_gas",
        # Gas Expansion: the light gases
        MOD + ":methane", MOD + ":ethane", MOD + ":propane", MOD + ":butane", MOD + ":dry_natural_gas"]})
    write_data("tags/block/detector_smoke_sources.json", {"values": [MOD + ":gas_lamp", MOD + ":brazier"]})


def main():
    textures()
    gas_lamp()
    street_light()
    gasometer()
    brazier()
    coal_bunker()
    tags()


if __name__ == "__main__":
    sys.exit(main())
