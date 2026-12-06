#!/usr/bin/env python3
"""Generates the Bessemer Converter's assets (needs Pillow for the textures; reuses tools/workshop/workshop_common.py).

Usage (from the repo root): python3 tools/foundry/gen_bessemer.py

models/block/bessemer_converter/: block.json is the static trunnion stand (a base plate, two piers with brass bearing
caps), vessel.json the partial the renderer tips about the trunnion axis (a pear of stacked graphite cuboids with a
riveted band, brass trunnion pins and a firebrick-buff mouth lining), item.json both, with the vessel upright. All
models face SOUTH (the vessel pours towards +Z, the trunnions run along X) and pivot about the block centre, so the
vessel's extent stays inside the block at every tilt. The blockstate (FACING rotates the model like the Bellows's),
item model and loot table are written here too.
textures/block/bessemer_converter/: graphite (cast iron on the Foundry's graphite ramp), brass (trunnion pins and
caps), band (dark riveted straps), lining (firebrick on the buff ramp with mortar), mouth (a glowing dark opening).
A run is repeatable (hash noise, no randomness). The mineable tag, the item tag and the lang entries are plain edits.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model  # noqa: E402

BLOCK_ID = "bessemer_converter"

TEX = {
    "graphite": "%s:block/bessemer_converter/graphite" % MOD,
    "brass": "%s:block/bessemer_converter/brass" % MOD,
    "band": "%s:block/bessemer_converter/band" % MOD,
    "lining": "%s:block/bessemer_converter/lining" % MOD,
    "mouth": "%s:block/bessemer_converter/mouth" % MOD,
}

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
BRASS = [(92, 64, 20), (150, 110, 40), (200, 160, 62), (236, 204, 110)]
BUFF = [(0x8C, 0x6A, 0x45), (0xB8, 0x93, 0x5F), (0xD9, 0xBE, 0x8A), (0xEB, 0xD9, 0xAE)]
MORTAR = (0x6E, 0x5A, 0x44)


def noise(x, y, seed):
    """A repeatable 0..1 hash of a pixel."""
    n = (x * 374761393 + y * 668265263 + seed * 1274126177) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def new_image():
    from PIL import Image
    return Image.new("RGBA", (16, 16), (0, 0, 0, 255))


def speckled(ramp, seed):
    """A noisy field on a 4-colour ramp, with a lit top-left edge and a shaded bottom-right one."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, seed)
            i = 0 if v < 0.18 else 1 if v < 0.62 else 2 if v < 0.92 else 3
            if x == 0 or y == 0:
                i = min(3, i + 1)
            if x == 15 or y == 15:
                i = max(0, i - 1)
            px[x, y] = ramp[i] + (255,)
    return img


def graphite_texture():
    img = speckled(GRAPHITE, 11)
    px = img.load()
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):  # rivets
        px[x, y] = GRAPHITE[3] + (255,)
        px[x + 1, y] = GRAPHITE[0] + (255,)
        px[x, y + 1] = GRAPHITE[0] + (255,)
    return img


def brass_texture():
    return speckled(BRASS, 23)


def band_texture():
    """Dark straps: two horizontal riveted bands on a near-black field."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 37)
            c = GRAPHITE[0] if v < 0.55 else GRAPHITE[1]
            if y in (0, 15):
                c = GRAPHITE[2]
            if y in (1, 14):
                c = GRAPHITE[0]
            px[x, y] = c + (255,)
    for x in range(1, 16, 4):
        for y in (3, 12):
            px[x, y] = GRAPHITE[3] + (255,)
    return img


def lining_texture():
    """Firebrick: rows of 4 px with offset joints, buff bricks and mortar lines."""
    img = new_image()
    px = img.load()
    for y in range(16):
        row = y // 4
        for x in range(16):
            offset = 4 if row % 2 else 0
            joint = (y % 4 == 3) or ((x + offset) % 8 == 7)
            if joint:
                px[x, y] = MORTAR + (255,)
                continue
            v = noise(x, y, 41 + row)
            px[x, y] = BUFF[0 if v < 0.15 else 1 if v < 0.6 else 2 if v < 0.92 else 3] + (255,)
    return img


def mouth_texture():
    """The dark opening of the vessel: near-black with a dull ember glow in the middle."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 8.0
            glow = max(0.0, 1.0 - d) * (0.6 + 0.4 * noise(x, y, 53))
            px[x, y] = (round(26 + 170 * glow), round(10 + 60 * glow), round(6 + 12 * glow), 255)
    return img


# ---- Models ---------------------------------------------------------------------------------------------------------

def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEX[k] for k in keys} | {"particle": TEX["graphite"]},
        "elements": elements,
    }


def stand():
    return [
        box([0, 0, 0], [16, 3, 16], "#graphite", name="base"),
        box([0, 3, 4], [3, 12, 12], "#graphite", name="pier_w"),
        box([13, 3, 4], [16, 12, 12], "#graphite", name="pier_e"),
        box([0, 3, 2], [3, 5, 14], "#graphite", name="foot_w"),
        box([13, 3, 2], [16, 5, 14], "#graphite", name="foot_e"),
        box([-0.5, 6, 6], [0, 10, 10], "#brass", name="cap_w"),
        box([16, 6, 6], [16.5, 10, 10], "#brass", name="cap_e"),
        box([3, 3, 7], [13, 4, 9], "#band", name="tie"),
    ]


def vessel():
    return [
        box([3, 6.5, 6.5], [4, 9.5, 9.5], "#brass", name="pin_w"),
        box([12, 6.5, 6.5], [13, 9.5, 9.5], "#brass", name="pin_e"),
        box([5, 2, 5], [11, 3, 11], "#graphite", name="bottom"),
        box([4.5, 3, 4.5], [11.5, 5, 11.5], "#graphite", name="lower"),
        box([4, 5, 4], [12, 10, 12], "#graphite", name="belly"),
        box([3.8, 7, 3.8], [12.2, 8.5, 12.2], "#band", name="belt"),
        box([4.5, 10, 4.5], [11.5, 12, 11.5], "#graphite", name="upper"),
        box([5.5, 12, 5.5], [10.5, 13, 10.5], "#graphite", name="shoulder"),
        box([6, 13, 6], [10, 14.5, 10], "#graphite", name="neck"),
        box([5.5, 14.5, 5.5], [10.5, 15.5, 10.5],
            {"north": "#graphite", "east": "#graphite", "south": "#graphite", "west": "#graphite", "up": "#lining",
             "down": "#graphite"}, name="rim"),
        box([6.5, 15.5, 6.5], [9.5, 15.52, 9.5], "#mouth", faces=("up",), uv=[0, 0, 16, 16], name="opening"),
    ]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    save_texture("block/bessemer_converter/graphite", graphite_texture())
    save_texture("block/bessemer_converter/brass", brass_texture())
    save_texture("block/bessemer_converter/band", band_texture())
    save_texture("block/bessemer_converter/lining", lining_texture())
    save_texture("block/bessemer_converter/mouth", mouth_texture())
    write_model("block/bessemer_converter/block", model(stand(), ("graphite", "brass", "band")))
    write_model("block/bessemer_converter/vessel", model(vessel(), ("graphite", "brass", "band", "lining", "mouth")))
    write_model("block/bessemer_converter/item",
                model(stand() + vessel(), ("graphite", "brass", "band", "lining", "mouth")))
    # The model faces SOUTH, like the Bellows's.
    write_json(ASSETS / "blockstates" / (BLOCK_ID + ".json"), {"variants": {
        "facing=south": {"model": "%s:block/bessemer_converter/block" % MOD},
        "facing=west": {"model": "%s:block/bessemer_converter/block" % MOD, "y": 90},
        "facing=north": {"model": "%s:block/bessemer_converter/block" % MOD, "y": 180},
        "facing=east": {"model": "%s:block/bessemer_converter/block" % MOD, "y": 270},
    }})
    write_json(ASSETS / "models" / "item" / (BLOCK_ID + ".json"), {"parent": "%s:block/bessemer_converter/item" % MOD})
    write_json(ROOT / "src/main/resources/data" / MOD / "loot_table" / "blocks" / (BLOCK_ID + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, BLOCK_ID)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, BLOCK_ID),
    })
    print("Wrote the Bessemer Converter models, textures, blockstate, item model and loot table.")


if __name__ == "__main__":
    main()
