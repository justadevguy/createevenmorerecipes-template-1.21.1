#!/usr/bin/env python3
"""Generates the Composter Drum and Compressed Composter Drum models, the Compressed textures, Rich Compost and the
three soil blocks' textures.

Usage (from the repo root): python3 tools/workshop/gen_composter.py

Models (models/block/<id>/): block.json is the static frame drawn by the game (andesite plinth, four corner posts, a
vessel of vanilla composter walls with a compost bed inside, a lid ring and a hatch on the south side), stirrer.json the
partial that spins with the shaft (a Create shaft with two crossed paddle arms and blades), item.json both together.
The base drum uses Create's casing and vanilla's composter textures; the Compressed models are children that swap in
the textures written here (textures/block/compressed_composter_drum/: dark copper casing, bronze vessel).
Block textures (textures/block/): composted_soil (dirt, darkened, with pale flecks), peat (near-black fibre) and
dried_peat (tan fibre). Item texture (textures/item/): rich_compost (a dark crumbly heap with green flecks).
Block and item models for the three soils and the item are written here too (cube_all / item/generated).
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, DARK_COPPER, MOD, ASSETS, box, child_model, create_texture, minecraft_texture,
                             recolour, save_texture, write_model)

from PIL import Image  # noqa: E402

BASE = "composter_drum"
COMPRESSED = "compressed_composter_drum"
TEXTURES = {
    "casing": "create:block/andesite_casing",
    "vessel": "minecraft:block/composter_side",
    "compost": "minecraft:block/composter_compost",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "paddle": "minecraft:block/stripped_spruce_log",
    "particle": "minecraft:block/composter_side",
}
COMPRESSED_TEXTURES = {
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "vessel": "%s:block/%s/vessel" % (MOD, COMPRESSED),
    "compost": "minecraft:block/composter_ready",
    "paddle": "minecraft:block/stripped_dark_oak_log",
    "particle": "%s:block/%s/vessel" % (MOD, COMPRESSED),
}

SOIL = [(0.0, (30, 18, 12)), (0.5, (62, 40, 26)), (1.0, (96, 66, 44))]
PEAT = [(0.0, (14, 10, 8)), (0.5, (34, 24, 18)), (1.0, (62, 46, 34))]
DRIED = [(0.0, (92, 68, 40)), (0.5, (142, 108, 66)), (1.0, (186, 150, 100))]


# ---- Models -----------------------------------------------------------------------------------------------------------

def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # The vessel: four composter-planked walls on the plinth, a bed of compost inside.
    e += [
        box([1, 4, 1], [15, 13, 2], "#vessel", name="vessel_n"),
        box([1, 4, 14], [15, 13, 15], "#vessel", name="vessel_s"),
        box([1, 4, 2], [2, 13, 14], "#vessel", name="vessel_w"),
        box([14, 4, 2], [15, 13, 14], "#vessel", name="vessel_e"),
        box([2, 4, 2], [14, 10, 14], {"up": "#compost"}, faces=("up",), name="bed"),
    ]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    # Lid ring with a wide opening, and a hatch on the south wall.
    e += [
        box([0, 13, 0], [16, 16, 2], "#casing", name="lid_n"),
        box([0, 13, 14], [16, 16, 16], "#casing", name="lid_s"),
        box([0, 13, 2], [2, 16, 14], "#casing", name="lid_w"),
        box([14, 13, 2], [16, 16, 14], "#casing", name="lid_e"),
        box([5, 5, 15], [11, 10, 16.5], "#casing", name="hatch"),
        box([6, 6, 16.4], [10, 9, 16.6], "#vessel", name="hatch_window"),
    ]
    return e


def stirrer():
    side = [7, 0, 9, 16]
    end = [7, 7, 9, 9]
    axis_faces = {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"}
    return [
        box([7, 4, 7], [9, 15, 9], axis_faces,
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        # Two crossed arms at different heights, each ending in an upright blade: the tumbling stirrer.
        box([3, 6, 7.25], [13, 7.5, 8.75], "#paddle", name="arm_x"),
        box([7.25, 9, 3], [8.75, 10.5, 13], "#paddle", name="arm_z"),
        box([2.5, 5, 6], [3.5, 8.5, 10], "#paddle", name="blade_w"),
        box([12.5, 5, 6], [13.5, 8.5, 10], "#paddle", name="blade_e"),
        box([6, 8, 2.5], [10, 11.5, 3.5], "#paddle", name="blade_n"),
        box([6, 8, 12.5], [10, 11.5, 13.5], "#paddle", name="blade_s"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


def cube_all(texture):
    return {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/%s" % (MOD, texture)}}


def write_json(rel, data):
    out = ASSETS / rel
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(data, indent=2) + "\n")


# ---- Textures ---------------------------------------------------------------------------------------------------------

def flecked(img, seed, flecks, count):
    px = img.load()
    rnd = random.Random(seed)
    for _ in range(count):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = rnd.choice(flecks) + (255,)
    return img


def fibre(ramp, seed, streaks):
    """A fibrous block texture: horizontal streaks of mixed tones."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        row = rnd.random()
        for x in range(16):
            t = min(1.0, max(0.0, row * 0.5 + rnd.random() * 0.5))
            lo, hi = ramp[0][1], ramp[-1][1]
            mid = ramp[1][1]
            c = mid if 0.3 < t < 0.7 else (lo if t <= 0.3 else hi)
            px[x, y] = c + (255,)
    for _ in range(streaks):
        y, x0, ln = rnd.randrange(16), rnd.randrange(16), rnd.randrange(3, 8)
        tone = rnd.choice([ramp[0][1], ramp[-1][1]])
        for x in range(x0, min(16, x0 + ln)):
            px[x, y] = tone + (255,)
    return img


def rich_compost_item():
    """A dark crumbly heap with green and pale flecks."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(11)
    dark, mid, light = (44, 28, 18), (74, 48, 30), (112, 76, 48)
    for y in range(4, 14):
        # A mound: wider at the bottom, rounded at the top.
        half = int(2 + (y - 4) * 0.65)
        for x in range(8 - half, 8 + half):
            if 0 <= x < 16:
                t = rnd.random()
                shade = light if (y < 7 and t > 0.55) else mid if t > 0.25 else dark
                px[x, y] = shade + (255,)
    for x in range(16):                       # shadow edge along the bottom
        for y in range(11, 14):
            if px[x, y][3] and y == 13:
                px[x, y] = dark + (255,)
    for x, y in ((6, 6), (9, 8), (5, 10), (11, 11), (8, 12)):
        if px[x, y][3]:
            px[x, y] = (104, 150, 62, 255)    # a leafy green fleck
    for x, y in ((7, 5), (10, 9), (4, 11)):
        if px[x, y][3]:
            px[x, y] = (196, 180, 150, 255)   # a pale bone-meal fleck
    return img


def main():
    frame_keys = ("casing", "vessel", "compost")
    stirrer_keys = ("axis", "axis_top", "paddle")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/stirrer" % BASE, model(stirrer(), stirrer_keys))
    write_model("block/%s/item" % BASE, model(frame() + stirrer(), frame_keys + stirrer_keys))

    def swap(keys):
        return {k: COMPRESSED_TEXTURES[k] for k in keys if k in COMPRESSED_TEXTURES} | {"particle": COMPRESSED_TEXTURES["particle"]}

    for part, keys in (("block", frame_keys), ("stirrer", stirrer_keys), ("item", frame_keys + stirrer_keys)):
        write_model("block/%s/%s" % (COMPRESSED, part), child_model("%s:block/%s/%s" % (MOD, BASE, part), swap(keys)))

    save_texture("block/%s/casing" % COMPRESSED, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/%s/vessel" % COMPRESSED, recolour(minecraft_texture("block/composter_side"), BRONZE))

    # Soils.
    dirt = minecraft_texture("block/dirt")
    save_texture("block/composted_soil", flecked(recolour(dirt, SOIL), 3, [(150, 128, 96), (84, 110, 52), (180, 168, 140)], 16))
    save_texture("block/peat", flecked(fibre(PEAT, 5, 14), 8, [(78, 62, 44)], 8))
    save_texture("block/dried_peat", flecked(fibre(DRIED, 9, 16), 12, [(222, 196, 140), (110, 80, 46)], 12))
    save_texture("item/rich_compost", rich_compost_item())

    for block in ("composted_soil", "peat", "dried_peat"):
        write_json("models/block/%s.json" % block, cube_all(block))
        write_json("models/item/%s.json" % block, {"parent": "%s:block/%s" % (MOD, block)})
        write_json("blockstates/%s.json" % block, {"variants": {"": {"model": "%s:block/%s" % (MOD, block)}}})
    write_json("models/item/rich_compost.json", {"parent": "minecraft:item/generated",
                                                  "textures": {"layer0": "%s:item/rich_compost" % MOD}})
    write_json("blockstates/%s.json" % BASE, {"variants": {"": {"model": "%s:block/%s/block" % (MOD, BASE)}}})
    write_json("blockstates/%s.json" % COMPRESSED, {"variants": {"": {"model": "%s:block/%s/block" % (MOD, COMPRESSED)}}})
    write_json("models/item/%s.json" % BASE, {"parent": "%s:block/%s/item" % (MOD, BASE)})
    write_json("models/item/%s.json" % COMPRESSED, {"parent": "%s:block/%s/item" % (MOD, COMPRESSED)})
    print("Wrote the Composter Drum models, the Compressed textures, the soil textures and Rich Compost.")


if __name__ == "__main__":
    main()
