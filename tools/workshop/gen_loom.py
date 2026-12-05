#!/usr/bin/env python3
"""Generates the Mechanical Loom and Rope models and every Loom-stage texture.

Usage (from the repo root): python3 tools/workshop/gen_loom.py

Models (models/block/mechanical_loom/): block.json is the static frame drawn by the game (plinth, posts, top ring, the
cream cloth drum and a ring of warp threads), shuttle.json the partial that spins with the shaft (hub, two spokes and a
shuttle on each), item.json both together. models/block/rope.json is the thin rope strand.
Textures (all generated, Pillow): item/canvas, item/waterproof_canvas (the canvas through a golden ramp), item/netting,
item/rope (a coil), block/rope (the hanging strand: cutout, a 4 px wide twisted fibre in columns 6-9) and
block/mechanical_loom/{cloth,thread}.
"""

import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import box, minecraft_texture, recolour, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

MOD = "createevenmorerecipes"

# ---- Palettes ----------------------------------------------------------------------------------------------------------
CREAM = [(0.0, (156, 140, 104)), (0.5, (212, 197, 160)), (1.0, (244, 234, 206))]
GOLDEN = [(0.0, (120, 74, 18)), (0.45, (196, 140, 40)), (0.8, (232, 188, 76)), (1.0, (255, 236, 160))]
ROPE = [(110, 76, 44), (160, 118, 70), (196, 160, 104), (222, 190, 130)]  # dark, mid, light, highlight
THREAD = [(176, 176, 170), (214, 214, 206), (240, 240, 234)]
NET = [(96, 72, 44), (146, 112, 72), (186, 150, 100)]


# ---- Textures ----------------------------------------------------------------------------------------------------------

def canvas_item():
    """A folded piece of woven cloth: plain weave in cream, a darker hem and a shadow underneath."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(7)
    for y in range(2, 14):
        for x in range(2, 14):
            weave = 0.12 if (x + y) % 2 == 0 else 0.0
            shade = 0.82 + weave + rnd.uniform(-0.03, 0.03)
            base = (226, 212, 176)
            px[x, y] = tuple(min(255, int(c * shade)) for c in base) + (255,)
    # Hem on the edges, a fold line, and a corner turned up.
    for i in range(2, 14):
        for edge in (2, 13):
            px[i, edge] = (186, 168, 128, 255)
            px[edge, i] = (186, 168, 128, 255)
    for x in range(3, 13):
        px[x, 8] = (200, 184, 146, 255)
    for x in range(2, 14):
        px[x, 14] = (96, 84, 60, 160) if px[x, 14][3] == 0 else px[x, 14]
    return img


def waterproof_item(canvas):
    """The canvas in amber, with a glossy streak."""
    img = recolour(canvas, GOLDEN)
    px = img.load()
    for i in range(3, 9):
        r, g, b, a = px[3 + i, 11 - i]
        px[3 + i, 11 - i] = (min(255, r + 30), min(255, g + 30), min(255, b + 40), a)
    return img


def netting_item():
    """A diamond-mesh net: transparent holes between string lines, knots at the crossings."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(1, 15):
        for x in range(1, 15):
            if (x + y) % 5 == 0 or (x - y) % 5 == 0:
                px[x, y] = NET[1] + (255,)
    for y in range(1, 15):
        for x in range(1, 15):
            if (x + y) % 5 == 0 and (x - y) % 5 == 0:
                px[x, y] = NET[2] + (255,)
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 1 <= nx < 15 and 1 <= ny < 15 and px[nx, ny][3] == 0 and (nx + ny) % 5 and (nx - ny) % 5:
                        px[nx, ny] = NET[0] + (140,)
    return img


def rope_item():
    """A coil of rope with a loose end hanging off the bottom right."""
    import math
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for ring, radius in ((0, 5.2), (1, 3.4)):
        for step in range(0, 360, 4):
            a = math.radians(step)
            x = int(round(7.5 + math.cos(a) * radius))
            y = int(round(7.0 + math.sin(a) * radius))
            colour = ROPE[2] if ((step // 24) + ring) % 2 == 0 else ROPE[1]
            px[x, y] = colour + (255,)
            if radius > 4 and 0 <= y + 1 < 16 and px[x, y + 1][3] == 0 and math.sin(a) > 0.3:
                px[x, y + 1] = ROPE[0] + (255,)
    # Loose end.
    for i, (x, y) in enumerate([(11, 11), (12, 12), (12, 13), (13, 14), (13, 15)]):
        px[x, y] = (ROPE[3] if i % 2 == 0 else ROPE[1]) + (255,)
    px[7, 7] = ROPE[0] + (255,)
    return img


def rope_block():
    """The hanging strand: columns 6-9 of a 16 px tall twist, everything else transparent."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    cycle = [ROPE[2], ROPE[1], ROPE[0], ROPE[1]]
    for y in range(16):
        for x in range(6, 10):
            colour = cycle[((x - 6) + y) % 4]
            if x == 6:
                colour = ROPE[1] if colour != ROPE[0] else ROPE[0]
            if x == 9:
                colour = ROPE[0] if colour != ROPE[2] else ROPE[1]
            px[x, y] = colour + (255,)
    # Knots every eight pixels.
    for y in (3, 11):
        for x in range(6, 10):
            px[x, y] = ROPE[3] + (255,)
    return img


def cloth_texture():
    return recolour(minecraft_texture("block/white_wool"), CREAM)


def thread_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    rnd = random.Random(3)
    for y in range(16):
        for x in range(16):
            px[x, y] = THREAD[rnd.choice((0, 1, 1, 2))] + (255,)
    return img


# ---- Models ------------------------------------------------------------------------------------------------------------

TEXTURES = {
    "casing": "create:block/andesite_casing",
    "wood": "minecraft:block/stripped_spruce_log",
    "cloth": "%s:block/mechanical_loom/cloth" % MOD,
    "thread": "%s:block/mechanical_loom/thread" % MOD,
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "arm": "minecraft:block/spruce_planks",
    "shuttle": "minecraft:block/dark_oak_planks",
}
SIDES = ("north", "east", "south", "west")


def frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 3, z], [x + 2, 14, z + 2], "#wood", name="post%d" % i))
    e += [
        box([0, 14, 0], [16, 16, 2], "#casing", name="ring_n"),
        box([0, 14, 14], [16, 16, 16], "#casing", name="ring_s"),
        box([0, 14, 2], [2, 16, 14], "#casing", name="ring_w"),
        box([14, 14, 2], [16, 16, 14], "#casing", name="ring_e"),
        # The woven cloth building up on its drum.
        box([5.5, 3, 5.5], [10.5, 12, 10.5], "#cloth", name="cloth"),
    ]
    # Warp threads: a ring of thin vertical strands from the plinth to the top ring.
    pts = [(4.5, 4.5), (8, 4.5), (11.5, 4.5), (4.5, 8), (11.5, 8), (4.5, 11.5), (8, 11.5), (11.5, 11.5)]
    for i, (x, z) in enumerate(pts):
        e.append(box([x - 0.25, 3, z - 0.25], [x + 0.25, 14, z + 0.25], "#thread", uv=[0, 0, 1, 1], name="warp%d" % i))
    return e


def shuttle():
    side = [6, 0, 10, 4]
    end = [6, 6, 10, 10]
    return [
        # Hub on the shaft, flush with the top of the ring.
        box([6, 12, 6], [10, 16, 10], {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="hub"),
        # Two spokes at the height of the top ring, and a shuttle on the end of each.
        box([10, 14, 7.2], [11.9, 15, 8.8], "#arm", name="spoke_e"),
        box([4.1, 14, 7.2], [6, 15, 8.8], "#arm", name="spoke_w"),
        box([11.9, 13, 7], [13.9, 15.2, 9], "#shuttle", name="shuttle_e"),
        box([2.1, 13, 7], [4.1, 15.2, 9], "#shuttle", name="shuttle_w"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["casing"]},
        "elements": elements,
    }


def rope_model():
    strand = {"north": [6, 0, 10, 16], "east": [6, 0, 10, 16], "south": [6, 0, 10, 16], "west": [6, 0, 10, 16],
              "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}
    return {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {"rope": "%s:block/rope" % MOD, "particle": "%s:block/rope" % MOD},
        "elements": [box([6, 0, 6], [10, 16, 10], "#rope", uv=strand, name="strand")],
    }


def main():
    frame_keys = ("casing", "wood", "cloth", "thread")
    shuttle_keys = ("axis", "axis_top", "arm", "shuttle")
    write_model("block/mechanical_loom/block", model(frame(), frame_keys))
    write_model("block/mechanical_loom/shuttle", model(shuttle(), shuttle_keys))
    write_model("block/mechanical_loom/item", model(frame() + shuttle(), frame_keys + shuttle_keys))
    write_model("block/rope", rope_model())

    canvas = canvas_item()
    save_texture("item/canvas", canvas)
    save_texture("item/waterproof_canvas", waterproof_item(canvas))
    save_texture("item/netting", netting_item())
    save_texture("item/rope", rope_item())
    save_texture("block/rope", rope_block())
    save_texture("block/mechanical_loom/cloth", cloth_texture())
    save_texture("block/mechanical_loom/thread", thread_texture())
    print("Wrote the Mechanical Loom and Rope models and the textiles' textures.")


if __name__ == "__main__":
    main()
