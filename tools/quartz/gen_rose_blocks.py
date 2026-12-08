#!/usr/bin/env python3
"""Generates the Quartz update's Q4 (Rose) assets: Quartz Oscillator and Quartz Sequencer. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_rose_blocks.py [path/to/minecraft_client.jar]

Both blocks are flat repeater-like plates (16 x 2 x 16). Textures are composed from vanilla `smooth_stone` (Oscillator
body) and Create `brass_casing` (Sequencer body) with a drawn top: a rose clock face and a lit output lamp (Oscillator),
a 4 x 4 grid of step LEDs between an input and an output lamp (Sequencer). The `powered` states are the lit versions.
Blockstates rotate the model by `facing` (FACING points to the input, as on a vanilla repeater: the top texture has the
input end at the top and the output end at the bottom).

Writes under src/main/resources: assets/createevenmorerecipes/{textures/block/quartz_machines, models/block,
models/item, blockstates} and data/createevenmorerecipes/loot_table/blocks.
"""

import glob
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
CREATE_JARS = glob.glob(str(Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create/create-1.21.1/*/*/create-1.21.1-*[0-9].jar"))

ROSE_DARK = (138, 47, 71, 255)
ROSE = (224, 122, 149, 255)
ROSE_LIGHT = (255, 198, 212, 255)
LAMP_OFF = (74, 16, 16, 255)
LAMP_ON = (255, 48, 48, 255)
LED_OFF = (90, 37, 53, 255)
LED_ON = (240, 110, 140, 255)
EDGE = (40, 40, 40, 255)

written = []


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")
    written.append(path)


def write_png(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    written.append(path)


def rect(img, x, y, w, h, colour):
    for yy in range(y, y + h):
        for xx in range(x, x + w):
            img.putpixel((xx, yy), colour)


def border(img, colour):
    for i in range(16):
        for p in ((i, 0), (i, 15), (0, i), (15, i)):
            img.putpixel(p, colour)


def oscillator_top(base, powered):
    img = base.copy()
    border(img, EDGE)
    # clock face: a disc of radius 5.6 around (7.5, 7.5), rose ring, dark (or bright when powered) inside
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 5.6:
                img.putpixel((x, y), ROSE if d > 4.4 else (ROSE_LIGHT if powered else ROSE_DARK))
    hand = ROSE if powered else ROSE_LIGHT
    for y in range(4, 8):          # minute hand, up
        img.putpixel((7, y), hand)
    for x in range(8, 11):         # hour hand, right
        img.putpixel((x, 8), hand)
    for p in ((7, 8), (8, 7)):
        img.putpixel(p, hand)
    # output lamp at the bottom edge
    rect(img, 6, 13, 4, 2, LAMP_ON if powered else LAMP_OFF)
    return img


def sequencer_top(base, powered):
    img = base.copy()
    border(img, EDGE)
    rect(img, 2, 2, 12, 12, (60, 44, 20, 255))
    led = LED_ON if powered else LED_OFF
    for row in range(4):
        for col in range(4):
            rect(img, 3 + col * 3, 3 + row * 3, 2, 2, led)
    # input lamp (top) and output lamp (bottom)
    rect(img, 6, 0, 4, 2, LAMP_ON if powered else LAMP_OFF)
    rect(img, 6, 14, 4, 2, LED_ON)
    return img


def block_model(top, side):
    full = {"uv": [0, 14, 16, 16], "texture": "#side"}
    return {
        "textures": {"particle": side, "top": top, "side": side, "bottom": side},
        "elements": [{
            "from": [0, 0, 0], "to": [16, 2, 16],
            "faces": {
                "down": {"uv": [0, 0, 16, 16], "texture": "#bottom", "cullface": "down"},
                "up": {"uv": [0, 0, 16, 16], "texture": "#top"},
                "north": dict(full), "south": dict(full), "west": dict(full), "east": dict(full),
            },
        }],
    }


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    mc = zipfile.ZipFile(jar)
    create = zipfile.ZipFile(sorted(CREATE_JARS)[-1])
    stone = Image.open(io.BytesIO(mc.read("assets/minecraft/textures/block/smooth_stone.png"))).convert("RGBA")
    brass = Image.open(io.BytesIO(create.read("assets/create/textures/block/brass_casing.png"))).convert("RGBA")

    tex_dir = ASSETS / "textures/block/quartz_machines"

    def tex(n):
        return "%s:block/quartz_machines/%s" % (MOD, n)

    for bid, body, top_fn in (("quartz_oscillator", stone, oscillator_top), ("quartz_sequencer", brass, sequencer_top)):
        write_png(body, tex_dir / (bid + "_side.png"))
        for powered in (False, True):
            suffix = "_on" if powered else ""
            write_png(top_fn(body, powered), tex_dir / (bid + "_top" + suffix + ".png"))
            write_json(ASSETS / "models/block" / (bid + suffix + ".json"),
                       block_model(tex(bid + "_top" + suffix), tex(bid + "_side")))
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for powered in (False, True):
                v = {"model": "%s:block/%s%s" % (MOD, bid, "_on" if powered else "")}
                if y:
                    v["y"] = y
                variants["facing=%s,powered=%s" % (facing, "true" if powered else "false")] = v
        write_json(ASSETS / "blockstates" / (bid + ".json"), {"variants": variants})
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:block/%s" % (MOD, bid)})
        write_json(DATA / "loot_table/blocks" / (bid + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": MOD + ":" + bid}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": MOD + ":blocks/" + bid})

    print("wrote %d files" % len(written))


if __name__ == "__main__":
    main()
