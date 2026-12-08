#!/usr/bin/env python3
"""Millworks M7a Pneumatics: textures, models, blockstates, item models and loot tables of the Pneumatic Tube,
Pneumatic Tube Junction, Pneumatic Tube Endpoint and Air Compressor (see guide/systems/millworks.md).

Run from anywhere (needs Pillow); a rerun leaves `git status` clean. Block models are generated for every direction
(no blockstate rotations), so each model is written once per direction by rotating a north-facing description.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, TEXTURES, box, write_model  # noqa: E402

from PIL import Image  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data" / MOD
TEX = "%s:block/millworks/" % MOD
DIRS = ["north", "east", "south", "west", "up", "down"]

BRONZE_SHEET = Image.open(TEXTURES / "block/bronze_sheet_block.png").convert("RGBA")
STEEL = Image.open(TEXTURES / "block/steel_casing.png").convert("RGBA")


def save(name, img):
    out = TEXTURES / "block/millworks" / (name + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def border(img, colour, width=1):
    px = img.load()
    for i in range(16):
        for w in range(width):
            for x, y in ((i, w), (i, 15 - w), (w, i), (15 - w, i)):
                px[x, y] = colour
    return img


# ---- Textures -------------------------------------------------------------------------------------------------------

def tube_band():
    img = BRONZE_SHEET.copy()
    return border(img, (93, 51, 15, 255))


def tube_glass():
    """Cutout glass: a bronze-grey frame, a few pale highlights, transparent elsewhere."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    frame = (122, 92, 60, 255)
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i), (i, 1), (i, 14), (1, i), (14, i)):
            px[x, y] = frame
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = (93, 51, 15, 255)
    for x, y in ((3, 4), (4, 3), (3, 5), (5, 3), (4, 4), (11, 11), (12, 11), (11, 12), (12, 12), (10, 6), (6, 10)):
        px[x, y] = (206, 232, 244, 255)
    return img


def junction_hub():
    img = BRONZE_SHEET.copy()
    border(img, (93, 51, 15, 255), 1)
    px = img.load()
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[x, y] = (60, 32, 8, 255)
        px[x + (1 if x < 8 else -1), y] = (213, 176, 143, 255)
    return img


def marker(colour):
    img = Image.new("RGBA", (16, 16), colour + (255,))
    border(img, (60, 40, 12, 255), 2)
    px = img.load()
    for y in range(4, 12):  # an up-pointing arrow
        half = (y - 3) // 2 + 0
        for x in range(8 - half, 8 + half):
            px[x, y] = (60, 40, 12, 255)
    return img


def endpoint_flange(stripe):
    img = BRONZE_SHEET.copy()
    border(img, (93, 51, 15, 255), 1)
    px = img.load()
    for i in range(2, 14):
        for w in (2, 3):
            px[i, w] = stripe + (255,)
            px[i, 15 - w] = stripe + (255,)
            px[w, i] = stripe + (255,)
            px[15 - w, i] = stripe + (255,)
    return img


def compressor_body():
    img = STEEL.copy()
    border(img, (32, 34, 38, 255), 1)
    px = img.load()
    rng = random.Random(7)
    for _ in range(14):
        x, y = rng.randrange(2, 14), rng.randrange(2, 14)
        px[x, y] = (69, 74, 82, 255)
    for y in (5, 8, 11):  # cooling fins
        for x in range(3, 13):
            px[x, y] = (32, 34, 38, 255)
    return img


def compressor_front():
    img = STEEL.copy()
    border(img, (32, 34, 38, 255), 1)
    px = img.load()
    for y in range(16):
        for x in range(16):
            r = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if r < 20:
                px[x, y] = (20, 21, 24, 255)
            elif r < 30:
                px[x, y] = (131, 141, 156, 255)
    return img


def compressor_shaft():
    img = Image.new("RGBA", (16, 16), (88, 84, 76, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x in (5, 6, 9, 10):
                px[x, y] = (122, 116, 104, 255)
            if x in (7, 8):
                px[x, y] = (62, 58, 52, 255)
    return img


def textures():
    save("pneumatic_tube_band", tube_band())
    save("pneumatic_tube_glass", tube_glass())
    save("pneumatic_tube_junction", junction_hub())
    save("pneumatic_tube_junction_output", marker((232, 163, 60)))
    save("pneumatic_tube_endpoint_extract", endpoint_flange((74, 163, 216)))
    save("pneumatic_tube_endpoint_insert", endpoint_flange((232, 131, 44)))
    save("air_compressor", compressor_body())
    save("air_compressor_front", compressor_front())
    save("air_compressor_shaft", compressor_shaft())


# ---- Geometry: a north-facing description rotated to every direction -----------------------------------------------

def _t(direction, p):
    x, y, z = p
    return {
        "north": (x, y, z),
        "south": (16 - x, y, 16 - z),
        "east": (16 - z, y, x),
        "west": (z, y, 16 - x),
        "up": (x, 16 - z, y),
        "down": (x, z, 16 - y),
    }[direction]


VEC = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def _face(direction, face):
    """The face of the rotated box that a north-frame face becomes."""
    v = VEC[face]
    a = _t(direction, (8 + v[0], 8 + v[1], 8 + v[2]))
    b = _t(direction, (8, 8, 8))
    d = tuple(round(a[i] - b[i]) for i in range(3))
    return next(n for n, vec in VEC.items() if vec == d)


def part(direction, frm, to, tex, skip=(), uv=None):
    """A cuboid given in the north frame (front at z = 0), rotated to `direction`. `tex` maps each north-frame face
    (or one texture for all) to a texture key; faces in `skip` are left out."""
    p1, p2 = _t(direction, frm), _t(direction, to)
    lo = tuple(min(a, b) for a, b in zip(p1, p2))
    hi = tuple(max(a, b) for a, b in zip(p1, p2))
    faces = {}
    for face in DIRS:
        if face in skip:
            continue
        key = tex[face] if isinstance(tex, dict) else tex
        faces[_face(direction, face)] = key
    return box(lo, hi, faces, faces=tuple(faces), uv=uv)


def model(elements, textures_, particle):
    tex = {"particle": particle}
    tex.update(textures_)
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": tex, "elements": elements}


TUBE_TEX = {"glass": TEX + "pneumatic_tube_glass", "band": TEX + "pneumatic_tube_band"}


def arm(direction):
    """A tube arm from the 6-wide core to the edge: glass tube with a bronze ring at the open end."""
    glass = part(direction, (5, 5, 0), (11, 11, 5), "#glass", skip=("north",), uv=[0, 0, 16, 16])
    ring = [
        part(direction, (4.5, 10.5, 0), (11.5, 11.5, 2), "#band"),
        part(direction, (4.5, 4.5, 0), (11.5, 5.5, 2), "#band"),
        part(direction, (4.5, 5.5, 0), (5.5, 10.5, 2), "#band"),
        part(direction, (10.5, 5.5, 0), (11.5, 10.5, 2), "#band"),
    ]
    return [glass] + ring


def core_cube(frm, to, key):
    return box(frm, to, key)


def tube_core():
    return [box((5, 5, 5), (11, 11, 11), "#glass", uv=[0, 0, 16, 16])]


def write(name, m):
    write_model("block/millworks/" + name, m)


def models():
    mid = {}
    for d in DIRS:
        write("pneumatic_tube_arm_" + d, model(arm(d), TUBE_TEX, "#band"))
    write("pneumatic_tube_core", model(tube_core(), TUBE_TEX, "#band"))
    # Junction.
    hub_tex = dict(TUBE_TEX, hub=TEX + "pneumatic_tube_junction", mark=TEX + "pneumatic_tube_junction_output")
    write("pneumatic_tube_junction_core", model([box((4, 4, 4), (12, 12, 12), "#hub")], hub_tex, "#hub"))
    for d in DIRS:
        plate = part(d, (5, 5, 3.5), (11, 11, 4), "#mark", skip=("south",))
        write("pneumatic_tube_junction_output_" + d, model([plate], hub_tex, "#mark"))
    # Endpoint: hub, a neck and a flange on the inventory side, per facing and mode.
    for mode in ("extract", "insert"):
        end_tex = dict(TUBE_TEX, hub=TEX + "pneumatic_tube_junction", flange=TEX + "pneumatic_tube_endpoint_" + mode)
        for d in DIRS:
            elements = [
                box((4, 4, 4), (12, 12, 12), "#hub"),
                part(d, (5, 5, 2), (11, 11, 4), "#band"),
                part(d, (3, 3, 0), (13, 13, 2), "#flange"),
            ]
            write("pneumatic_tube_endpoint_%s_%s" % (mode, d), model(elements, end_tex, "#flange"))
    # Air Compressor: body, tube coupling on the front, shaft on the back.
    comp_tex = {"body": TEX + "air_compressor", "front": TEX + "air_compressor_front", "shaft": TEX + "air_compressor_shaft",
                "band": TEX + "pneumatic_tube_band"}
    for d in DIRS:
        elements = [
            part(d, (2, 2, 2), (14, 14, 12), {"north": "#front", "south": "#body", "east": "#body", "west": "#body",
                                              "up": "#body", "down": "#body"}),
            part(d, (5, 5, 0), (11, 11, 2), "#band", skip=("north",)),
            part(d, (6, 6, 12), (10, 10, 16), "#shaft"),
        ]
        write("air_compressor_" + d, model(elements, comp_tex, "#body"))
    # Inventory models.
    write("pneumatic_tube_item", model(tube_core() + arm("east") + arm("west"), TUBE_TEX, "#band"))
    write("pneumatic_tube_junction_item", model(
        [box((4, 4, 4), (12, 12, 12), "#hub")] + arm("north") + arm("east") + arm("south") + arm("west")
        + [part("north", (5, 5, 3.5), (11, 11, 4), "#mark", skip=("south",))], hub_tex, "#hub"))
    end_tex = dict(TUBE_TEX, hub=TEX + "pneumatic_tube_junction", flange=TEX + "pneumatic_tube_endpoint_extract")
    write("pneumatic_tube_endpoint_item", model(
        [box((4, 4, 4), (12, 12, 12), "#hub"), part("down", (5, 5, 2), (11, 11, 4), "#band"),
         part("down", (3, 3, 0), (13, 13, 2), "#flange")] + arm("up"), end_tex, "#flange"))
    write("air_compressor_item", json.loads((ASSETS / "models/block/millworks/air_compressor_north.json").read_text()))


def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def ref(name):
    return "%s:block/millworks/%s" % (MOD, name)


def blockstates():
    states = ASSETS / "blockstates"
    arms = [({d: "true"}, {"model": ref("pneumatic_tube_arm_" + d)}) for d in DIRS]

    def multipart(first, extra=()):
        parts = [{"apply": first}]
        for when, apply in list(extra) + arms:
            parts.append({"when": when, "apply": apply})
        return {"multipart": parts}

    dump(states / "pneumatic_tube.json", multipart({"model": ref("pneumatic_tube_core")}))
    junction = multipart({"model": ref("pneumatic_tube_junction_core")},
                         [({"output": d}, {"model": ref("pneumatic_tube_junction_output_" + d)}) for d in DIRS])
    dump(states / "pneumatic_tube_junction.json", junction)
    endpoint = []
    for mode in ("extract", "insert"):
        for d in DIRS:
            endpoint.append(({"AND": [{"facing": d}, {"mode": mode}]},
                             {"model": ref("pneumatic_tube_endpoint_%s_%s" % (mode, d))}))
    # An arm is not drawn on the side the endpoint faces (it never connects there).
    dump(states / "pneumatic_tube_endpoint.json",
         {"multipart": [{"when": w, "apply": a} for w, a in endpoint]
          + [{"when": w, "apply": a} for w, a in arms]})
    dump(states / "air_compressor.json",
         {"variants": {"facing=" + d: {"model": ref("air_compressor_" + d)} for d in DIRS}})


def items_and_loot():
    ids = {"pneumatic_tube": "pneumatic_tube_item", "pneumatic_tube_junction": "pneumatic_tube_junction_item",
           "pneumatic_tube_endpoint": "pneumatic_tube_endpoint_item", "air_compressor": "air_compressor_item"}
    for bid, item_model in ids.items():
        dump(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        dump(DATA / "loot_table/blocks" / (bid + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


if __name__ == "__main__":
    textures()
    models()
    blockstates()
    items_and_loot()
