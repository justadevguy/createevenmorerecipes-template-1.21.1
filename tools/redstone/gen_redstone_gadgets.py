#!/usr/bin/env python3
"""Generates the Redstone Synthesis R9 gadget assets: textures, models, blockstates, item models and loot tables of the
Mercury Tilt Switch, Capacitor Bank and Signal Amplifier (see guide/systems/redstone.md, "Gadgets (R9)").

Usage (repo root, needs Pillow): python3 tools/redstone/gen_redstone_gadgets.py [path/to/minecraft_client.jar]
Output is deterministic; a rerun leaves `git status` clean.
"""
import colorsys
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block/redstone/gadget"
MOD = "createevenmorerecipes"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
ZIP = zipfile.ZipFile(JAR)


def vanilla(name):
    return Image.open(io.BytesIO(ZIP.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


def recolor(img, lo_c, hi_c):
    """Luminance mapped onto a two-colour ramp, so the source shading survives."""
    img = img.copy()
    px = img.load()
    lums = [0.299 * px[x, y][0] + 0.587 * px[x, y][1] + 0.114 * px[x, y][2] for x in range(16) for y in range(16) if px[x, y][3]]
    lo, hi = min(lums), max(lums)
    for x in range(16):
        for y in range(16):
            p = px[x, y]
            if not p[3]:
                continue
            t = (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] - lo) / (hi - lo) if hi > lo else 0.5
            px[x, y] = tuple(int(round(lo_c[i] + (hi_c[i] - lo_c[i]) * t)) for i in range(3)) + (p[3],)
    return img


def hue_shift(img, shift):
    img = img.copy()
    px = img.load()
    for x in range(16):
        for y in range(16):
            r, g, b, a = px[x, y]
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            r, g, b = colorsys.hsv_to_rgb((h + shift) % 1.0, s, v)
            px[x, y] = (int(round(r * 255)), int(round(g * 255)), int(round(b * 255)), a)
    return img


def fill(img, box, color):
    px = img.load()
    for x in range(box[0], box[2] + 1):
        for y in range(box[1], box[3] + 1):
            px[x, y] = color + (255,)
    return img


def save(img, name):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / f"{name}.png")


def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def tex(name):
    return f"{MOD}:block/redstone/gadget/{name}"


# ---- Textures --------------------------------------------------------------------------------------------------------------

def make_textures():
    # Mercury Tilt Switch: brass base, a glass capsule (frame and glints only, so it is see-through) and a silver bead.
    save(recolor(vanilla("gold_block"), (122, 96, 38), (206, 170, 80)), "tilt_base")
    glass = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    gp = glass.load()
    for x in range(16):
        for y in range(16):
            if x in (0, 15) or y in (0, 15):
                gp[x, y] = (205, 228, 238, 255)
            elif (x, y) in ((3, 3), (3, 4), (4, 3), (3, 9), (3, 10), (12, 12)):
                gp[x, y] = (255, 255, 255, 255)
    save(glass, "tilt_glass")
    save(recolor(vanilla("iron_block"), (150, 154, 162), (240, 244, 250)), "tilt_bead")

    # Capacitor Bank: copper housing, a gauge window on the sides that fills with red per charge bucket.
    housing = recolor(vanilla("cut_copper"), (110, 64, 40), (196, 120, 76))
    save(recolor(vanilla("copper_block"), (120, 70, 44), (210, 130, 84)), "capacitor_top")
    save(recolor(vanilla("iron_block"), (70, 72, 78), (130, 134, 142)), "capacitor_bottom")
    rows = [0, 3, 5, 8, 10]
    for level, filled in enumerate(rows):
        side = housing.copy()
        fill(side, (5, 2, 10, 13), (28, 18, 18))
        if filled:
            fill(side, (5, 14 - filled, 10, 13), (214, 26, 26))
            fill(side, (5, 14 - filled, 5, 13), (255, 120, 100))
        save(side, f"capacitor_side_{level}")
    back = housing.copy()
    fill(back, (6, 6, 9, 9), (30, 20, 20))
    fill(back, (7, 7, 8, 8), (214, 26, 26))
    save(back, "capacitor_back")
    front = housing.copy()
    fill(front, (5, 5, 10, 10), (30, 20, 20))
    fill(front, (6, 6, 9, 9), (255, 190, 60))
    fill(front, (7, 7, 8, 8), (255, 244, 170))
    save(front, "capacitor_front")

    # Signal Amplifier: the vanilla repeater tops, turned from red to amber / cyan so it reads as another diode.
    save(hue_shift(vanilla("repeater"), 0.50), "amplifier_top")
    save(hue_shift(vanilla("repeater_on"), 0.50), "amplifier_top_on")


# ---- Models, blockstates, items, loot ------------------------------------------------------------------------------------------

def cube(frm, to, faces):
    return {"from": frm, "to": to, "faces": faces}


def all_faces(texture, uv=None):
    f = {}
    for d in ("north", "south", "east", "west", "up", "down"):
        f[d] = {"texture": texture, **({"uv": uv} if uv else {})}
    return f


def item_model(block_id, model):
    dump(ASSETS / f"models/item/{block_id}.json", {"parent": f"{MOD}:block/{model}"})


def loot(block_id):
    dump(DATA / f"loot_table/blocks/{block_id}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def make_tilt():
    bead_pos = [(6, 3), (7, 3), (8, 4), (9, 5)]  # (x, y) of the bead's corner per tilt bucket
    variants = {}
    rot = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
           "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    for t, (bx, by) in enumerate(bead_pos):
        dump(ASSETS / f"models/block/mercury_tilt_switch_{t}.json", {
            "render_type": "minecraft:cutout",
            "textures": {"particle": tex("tilt_base"), "base": tex("tilt_base"), "glass": tex("tilt_glass"), "bead": tex("tilt_bead")},
            "elements": [
                cube([4, 0, 4], [12, 3, 12], all_faces("#base")),
                cube([bx, by, 7], [bx + 2, by + 2, 9], all_faces("#bead")),
                cube([5, 3, 5], [11, 9, 11], all_faces("#glass")),
            ]})
        for facing, r in rot.items():
            variants[f"facing={facing},tilt={t}"] = {"model": f"{MOD}:block/mercury_tilt_switch_{t}", **r}
    dump(ASSETS / "blockstates/mercury_tilt_switch.json", {"variants": variants})
    item_model("mercury_tilt_switch", "mercury_tilt_switch_0")
    loot("mercury_tilt_switch")


def make_capacitor():
    variants = {}
    for c in range(5):
        dump(ASSETS / f"models/block/capacitor_bank_{c}.json", {
            "parent": "minecraft:block/cube",
            "textures": {"particle": tex("capacitor_top"), "up": tex("capacitor_top"), "down": tex("capacitor_bottom"),
                         "north": tex("capacitor_back"), "south": tex("capacitor_front"),
                         "east": tex(f"capacitor_side_{c}"), "west": tex(f"capacitor_side_{c}")}})
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            variants[f"charge={c},facing={facing}"] = {"model": f"{MOD}:block/capacitor_bank_{c}", **({"y": y} if y else {})}
    dump(ASSETS / "blockstates/capacitor_bank.json", {"variants": variants})
    item_model("capacitor_bank", "capacitor_bank_2")
    loot("capacitor_bank")


def make_amplifier():
    variants = {}
    for on in (False, True):
        name = "signal_amplifier_on" if on else "signal_amplifier"
        faces = all_faces("#side")
        faces["up"] = {"texture": "#top"}
        dump(ASSETS / f"models/block/{name}.json", {
            "textures": {"particle": "minecraft:block/smooth_stone", "side": "minecraft:block/smooth_stone",
                         "top": tex("amplifier_top_on" if on else "amplifier_top")},
            "elements": [cube([0, 0, 0], [16, 2, 16], faces)]})
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            variants[f"facing={facing},powered={'true' if on else 'false'}"] = {"model": f"{MOD}:block/{name}", **({"y": y} if y else {})}
    dump(ASSETS / "blockstates/signal_amplifier.json", {"variants": variants})
    item_model("signal_amplifier", "signal_amplifier")
    loot("signal_amplifier")


if __name__ == "__main__":
    make_textures()
    make_tilt()
    make_capacitor()
    make_amplifier()
