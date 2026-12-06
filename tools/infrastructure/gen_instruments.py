#!/usr/bin/env python3
"""Generates the Fluid Instruments textures, models, blockstates and loot tables (Infrastructure stage I2). Never hand-edit the
output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_instruments.py

Blocks: pressure_gauge (Bronze dial plate, READING 0..8), flow_meter (Steel pipe segment with a dial on top, READING 0..8),
relief_valve (Steel pipe valve, bonnet red when closed / green and raised when open, arrow along FACING), fluid_manifold
(Steel box, input face + five port faces).
Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/infrastructure/{pressure_gauge,flow_meter,relief_valve,fluid_manifold}_*.png, textures/item/infrastructure/pressure_gauge.png
    models/block/{pressure_gauge_N,flow_meter_N,relief_valve_closed,relief_valve_open,fluid_manifold}.json, models/item/<id>.json,
    blockstates/<id>.json, loot_table/blocks/<id>.json
"""

import json
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
NS = "createevenmorerecipes:"

BRONZE = [(0x5D, 0x33, 0x0F), (0x75, 0x41, 0x12), (0xA4, 0x59, 0x16), (0xD6, 0x94, 0x5A), (0xD5, 0xB0, 0x8F)]
STEEL = [(0x20, 0x22, 0x26), (0x35, 0x39, 0x3F), (0x45, 0x4A, 0x52), (0x83, 0x8D, 0x9C), (0x9A, 0xA6, 0xB8)]
FACE = (0xD9, 0xCE, 0xAC)
FACE_SHADE = (0xC4, 0xB8, 0x94)
NEEDLE = (0xB3, 0x1B, 0x1B)
DARK = (0x12, 0x13, 0x15)
RED = [(0x5E, 0x1A, 0x16), (0x8E, 0x2A, 0x22), (0xC0, 0x3A, 0x2E)]
GREEN = [(0x1F, 0x4A, 0x27), (0x3C, 0x8F, 0x4A), (0x6C, 0xC0, 0x7A)]

# Arc colour stops (fraction of the scale, colour).
ARC_GAUGE = [(0.0, (0x2F, 0xA8, 0x4A)), (0.5, (0xF2, 0xD0, 0x2E)), (1.0, (0xD0, 0x2A, 0x20))]
ARC_FLOW = [(0.0, (0x1E, 0x3C, 0xB0)), (0.5, (0x35, 0xB5, 0xD6)), (1.0, (0xE8, 0xFA, 0xFF))]


def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def arc_colour(arc, frac):
    for (f0, c0), (f1, c1) in zip(arc, arc[1:]):
        if f0 <= frac <= f1:
            return lerp(c0, c1, (frac - f0) / (f1 - f0))
    return arc[-1][1]


def angle_of(frac):
    """Dial angle in degrees: 225 (lower left) at 0, sweeping clockwise over the top to -45 (lower right) at 1."""
    return 225.0 - 270.0 * frac


def plate(img, pal, lo, hi, rng):
    px = img.load()
    for y in range(lo, hi):
        for x in range(lo, hi):
            c = pal[2] if rng.random() < 0.8 else pal[1]
            if x == lo or y == lo:
                c = pal[4] if pal is STEEL else pal[3]
            elif x == hi - 1 or y == hi - 1:
                c = pal[0]
            px[x, y] = c + (255,)


def dial(pal, arc, reading, lo, hi, size=16):
    """A dial face on a plate over lo..hi-1, needle at reading / 8 of the arc."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    rng = random.Random(91)
    plate(img, pal, lo, hi, rng)
    px = img.load()
    s = (hi - lo) / 12.0
    cx = cy = (lo + hi) / 2.0
    for y in range(lo, hi):
        for x in range(lo, hi):
            dx, dy = (x + 0.5 - cx) / s, (y + 0.5 - cy) / s
            d = math.hypot(dx, dy)
            if d < 4.5:
                px[x, y] = (FACE if (dx + dy) < 1.5 else FACE_SHADE) + (255,)
            elif d < 5.4:
                px[x, y] = (pal[4] if (dx + dy) < 0 else pal[1]) + (255,)
            if 3.3 <= d < 4.4:
                theta = math.degrees(math.atan2(-dy, dx)) % 360.0
                frac = ((225.0 - theta) % 360.0) / 270.0
                if frac <= 1.0:
                    px[x, y] = arc_colour(arc, frac) + (255,)
    ang = math.radians(angle_of(reading / 8.0))
    for i in range(25):
        r = 3.6 * s * i / 24
        x = int(math.floor(cx + math.cos(ang) * r))
        y = int(math.floor(cy - math.sin(ang) * r))
        if lo <= x < hi and lo <= y < hi:
            px[x, y] = NEEDLE + (255,)
    for ox in (-1, 0):
        for oy in (-1, 0):
            px[int(cx) + ox, int(cy) + oy] = pal[1] + (255,)
    return img


def noise_tile(pal, seed, a=1, b=2, p=0.75):
    img = Image.new("RGBA", (16, 16))
    rng = random.Random(seed)
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = (pal[a] if rng.random() < p else pal[b]) + (255,)
    return img


def pipe_body():
    """Steel pipe wall: bands every 5 rows, seen along u."""
    img = noise_tile(STEEL, 92, 2, 1)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if y % 5 == 0:
                px[x, y] = STEEL[3] + (255,)
            elif y % 5 == 4:
                px[x, y] = STEEL[0] + (255,)
    return img


def collar():
    img = noise_tile(STEEL, 93, 2, 3)
    px = img.load()
    for i in range(16):
        for xy in ((i, 0), (i, 15), (0, i), (15, i)):
            px[xy] = STEEL[0] + (255,)
    for xy in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[xy] = STEEL[4] + (255,)
    return img


def pipe_end():
    """The open end of a pipe: steel ring around a dark bore."""
    img = noise_tile(STEEL, 94, 2, 3)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d < 3.4:
                px[x, y] = DARK + (255,)
            elif d < 4.4:
                px[x, y] = STEEL[0] + (255,)
    return img


def arrow():
    """An arrow pointing right (+u), on the rows 4..11 of a 16x16 face."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for x in range(1, 12):
        px[x, 7] = STEEL[4] + (255,)
        px[x, 8] = STEEL[4] + (255,)
    for k in range(4):
        for y in range(7 - k, 9 + k):
            px[11 + k, y] = STEEL[4] + (255,)
    return img


def bonnet(pal):
    img = noise_tile(pal, 95, 1, 2, 0.8)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d < 3.0:
                px[x, y] = pal[0] + (255,)
            elif d < 4.2:
                px[x, y] = pal[2] + (255,)
    return img


def bonnet_side(pal):
    img = noise_tile(pal, 96, 1, 2, 0.8)
    px = img.load()
    for x in range(16):
        px[x, 0] = pal[2] + (255,)
        px[x, 15] = pal[0] + (255,)
    return img


def manifold_side():
    img = noise_tile(STEEL, 97, 2, 1, 0.8)
    px = img.load()
    for i in range(16):
        for xy in ((i, 0), (0, i)):
            px[xy] = STEEL[3] + (255,)
        for xy in ((i, 15), (15, i)):
            px[xy] = STEEL[0] + (255,)
    for xy in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[xy] = STEEL[4] + (255,)
    return img


def manifold_port():
    img = manifold_side()
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d < 3.0:
                px[x, y] = DARK + (255,)
            elif d < 4.2:
                px[x, y] = STEEL[4] + (255,)
            elif d < 5.0:
                px[x, y] = STEEL[0] + (255,)
    return img


def manifold_input():
    img = manifold_side()
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d < 5.6:
                px[x, y] = BRONZE[2] + (255,) if d >= 4.4 else DARK + (255,)
            elif d < 6.4:
                px[x, y] = BRONZE[0] + (255,)
    # a small bronze arrow pointing at the middle on every side of the bore
    for k in range(3):
        px[8 + k - 1, 1 + k] = BRONZE[3] + (255,)
        px[8 - k, 1 + k] = BRONZE[3] + (255,)
        px[8 + k - 1, 14 - k] = BRONZE[3] + (255,)
        px[8 - k, 14 - k] = BRONZE[3] + (255,)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, optimize=False)


def tex(name):
    return NS + "block/infrastructure/" + name


FACING_ROT = (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
              ("up", {"x": 270}), ("down", {"x": 90}))


def box(frm, to, faces):
    return {"from": frm, "to": to, "faces": faces}


def loot(block):
    write_json(DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": NS + block}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    })


def gauge():
    t = ASSETS / "textures/block/infrastructure"
    save(noise_tile(BRONZE, 98, 2, 1, 0.75), t / "pressure_gauge_side.png")
    for n in range(9):
        save(dial(BRONZE, ARC_GAUGE, n, 2, 14), t / ("pressure_gauge_dial_%d.png" % n))
        front = {"uv": [2, 2, 14, 14], "texture": "#front"}
        write_json(ASSETS / ("models/block/pressure_gauge_%d.json" % n), {
            "parent": "minecraft:block/block",
            "textures": {"particle": tex("pressure_gauge_side"), "side": tex("pressure_gauge_side"),
                         "front": tex("pressure_gauge_dial_%d" % n)},
            "elements": [box([2, 2, 14], [14, 14, 16], {
                "north": front,
                "south": {"uv": [2, 2, 14, 14], "texture": "#side", "cullface": "south"},
                "up": {"uv": [2, 14, 14, 16], "texture": "#side"},
                "down": {"uv": [2, 14, 14, 16], "texture": "#side"},
                "west": {"uv": [14, 2, 16, 14], "texture": "#side"},
                "east": {"uv": [0, 2, 2, 14], "texture": "#side"},
            })],
        })
    save(dial(BRONZE, ARC_GAUGE, 5, 0, 16), ASSETS / "textures/item/infrastructure/pressure_gauge.png")
    write_json(ASSETS / "models/item/pressure_gauge.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": NS + "item/infrastructure/pressure_gauge"}})
    variants = {}
    for facing, rot in FACING_ROT:
        for n in range(9):
            variants["facing=%s,reading=%d" % (facing, n)] = dict({"model": NS + "block/pressure_gauge_%d" % n}, **rot)
    write_json(ASSETS / "blockstates/pressure_gauge.json", {"variants": variants})
    loot("pressure_gauge")


def pipe_elements(top_boxes):
    """A pipe along z: bore ends, body, two collars and whatever sits on top."""
    ends = {"north": {"uv": [4, 4, 12, 12], "texture": "#end", "cullface": "north"},
            "south": {"uv": [4, 4, 12, 12], "texture": "#end", "cullface": "south"}}
    body = box([4, 4, 0], [12, 12, 16], dict(ends, **{
        "up": {"uv": [4, 0, 12, 16], "texture": "#body"},
        "down": {"uv": [4, 0, 12, 16], "texture": "#body"},
        "east": {"uv": [0, 4, 16, 12], "texture": "#body"},
        "west": {"uv": [0, 4, 16, 12], "texture": "#body"},
    }))
    # (the up / down uv of the body runs along z, the sides run along z: they share the one banded texture)
    elements = [body]
    for z0 in (1, 13):
        elements.append(box([3, 3, z0], [13, 13, z0 + 2], {
            d: {"uv": [3, 3, 13, 13] if d in ("north", "south") else [3, 0, 13, 2] if d in ("up", "down") else [0, 3, 2, 13],
                "texture": "#collar"} for d in ("north", "south", "up", "down", "east", "west")}))
    return elements + top_boxes


def flow_meter():
    t = ASSETS / "textures/block/infrastructure"
    save(pipe_body(), t / "instrument_pipe_body.png")
    save(collar(), t / "instrument_pipe_collar.png")
    save(pipe_end(), t / "instrument_pipe_end.png")
    for n in range(9):
        save(dial(STEEL, ARC_FLOW, n, 3, 13), t / ("flow_meter_dial_%d.png" % n))
        housing = box([3, 12, 3], [13, 14, 13], {
            "up": {"uv": [3, 3, 13, 13], "texture": "#dial"},
            "down": {"uv": [3, 3, 13, 13], "texture": "#collar"},
            "north": {"uv": [3, 0, 13, 2], "texture": "#collar"},
            "south": {"uv": [3, 0, 13, 2], "texture": "#collar"},
            "east": {"uv": [3, 0, 13, 2], "texture": "#collar"},
            "west": {"uv": [3, 0, 13, 2], "texture": "#collar"},
        })
        write_json(ASSETS / ("models/block/flow_meter_%d.json" % n), {
            "parent": "minecraft:block/block",
            "textures": {"particle": tex("instrument_pipe_body"), "body": tex("instrument_pipe_body"),
                         "collar": tex("instrument_pipe_collar"), "end": tex("instrument_pipe_end"),
                         "dial": tex("flow_meter_dial_%d" % n)},
            "elements": pipe_elements([housing]),
        })
    write_json(ASSETS / "models/item/flow_meter.json", {"parent": NS + "block/flow_meter_4"})
    variants = {}
    for axis, rot in (("z", {}), ("x", {"y": 90}), ("y", {"x": 90})):
        for n in range(9):
            variants["axis=%s,reading=%d" % (axis, n)] = dict({"model": NS + "block/flow_meter_%d" % n}, **rot)
    write_json(ASSETS / "blockstates/flow_meter.json", {"variants": variants})
    loot("flow_meter")


def relief_valve():
    t = ASSETS / "textures/block/infrastructure"
    save(arrow(), t / "relief_valve_arrow.png")
    save(bonnet(RED), t / "relief_valve_bonnet_closed.png")
    save(bonnet(GREEN), t / "relief_valve_bonnet_open.png")
    save(bonnet_side(RED), t / "relief_valve_bonnet_closed_side.png")
    save(bonnet_side(GREEN), t / "relief_valve_bonnet_open_side.png")
    for state, height in (("closed", 15), ("open", 16)):
        cap = box([5, 12, 4], [11, height, 12], {
            "up": {"uv": [5, 4, 11, 12], "texture": "#cap"},
            "down": {"uv": [5, 4, 11, 12], "texture": "#capside"},
            "north": {"uv": [5, 0, 11, height - 12 + 1], "texture": "#capside"},
            "south": {"uv": [5, 0, 11, height - 12 + 1], "texture": "#capside"},
            "east": {"uv": [4, 0, 12, height - 12 + 1], "texture": "#capside"},
            "west": {"uv": [4, 0, 12, height - 12 + 1], "texture": "#capside"},
        })
        elements = pipe_elements([cap])
        # the flow arrow on both sides of the body (it points along -z = FACING north); west is seen mirrored
        elements.append(box([3.99, 4, 0], [12.01, 12, 16], {
            "east": {"uv": [0, 4, 16, 12], "texture": "#arrow"},
            "west": {"uv": [16, 4, 0, 12], "texture": "#arrow"}}))
        write_json(ASSETS / ("models/block/relief_valve_%s.json" % state), {
            "parent": "minecraft:block/block",
            "render_type": "minecraft:cutout",
            "textures": {"particle": tex("instrument_pipe_body"), "body": tex("instrument_pipe_body"),
                         "collar": tex("instrument_pipe_collar"), "end": tex("instrument_pipe_end"),
                         "cap": tex("relief_valve_bonnet_" + state), "capside": tex("relief_valve_bonnet_%s_side" % state),
                         "arrow": tex("relief_valve_arrow")},
            "elements": elements,
        })
    write_json(ASSETS / "models/item/relief_valve.json", {"parent": NS + "block/relief_valve_closed"})
    variants = {}
    for facing, rot in FACING_ROT:
        for state in ("closed", "open"):
            variants["facing=%s,open=%s" % (facing, "true" if state == "open" else "false")] = dict(
                {"model": NS + "block/relief_valve_" + state}, **rot)
    write_json(ASSETS / "blockstates/relief_valve.json", {"variants": variants})
    loot("relief_valve")


def manifold():
    t = ASSETS / "textures/block/infrastructure"
    save(manifold_side(), t / "fluid_manifold_side.png")
    save(manifold_port(), t / "fluid_manifold_port.png")
    save(manifold_input(), t / "fluid_manifold_input.png")
    face = lambda tx: {"uv": [1, 1, 15, 15], "texture": tx}
    write_json(ASSETS / "models/block/fluid_manifold.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": tex("fluid_manifold_side"), "input": tex("fluid_manifold_input"),
                     "port": tex("fluid_manifold_port")},
        "elements": [box([1, 1, 1], [15, 15, 15], {
            "north": face("#input"), "south": face("#port"), "east": face("#port"),
            "west": face("#port"), "up": face("#port"), "down": face("#port")})],
    })
    write_json(ASSETS / "models/item/fluid_manifold.json", {"parent": NS + "block/fluid_manifold"})
    write_json(ASSETS / "blockstates/fluid_manifold.json", {"variants": {
        "facing=%s" % facing: dict({"model": NS + "block/fluid_manifold"}, **rot) for facing, rot in FACING_ROT}})
    loot("fluid_manifold")


def main():
    gauge()
    flow_meter()
    relief_valve()
    manifold()


if __name__ == "__main__":
    main()
