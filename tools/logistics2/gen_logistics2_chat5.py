#!/usr/bin/env python3
"""Generates Logistics II chat 5's assets and data (never hand-edit them): the Network Gateway, the Package Cannon and
Heavy Package Cannon, the Landing Net, their recipes and the `network_bridge` / `air_mail` advancements.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/logistics2/gen_logistics2_chat5.py

Writes textures (`textures/block/logistics2/chat5/`, recolours of Create's casings with drawn ports, lamps, bands and a
string mesh), block + item models, blockstates (gateway: facing + active; net: six facings of one model that faces
down), loot tables, `recipe/crafting/logistics2/<id>.json` and two advancements. Deterministic, so a rerun leaves
`git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_logistics2_chat1 import ASSETS, DATA, MOD, item, jar_image, lerp, loot, recolour, save, tag, write_json  # noqa: E402

TEX = ASSETS / "textures/block/logistics2/chat5"


def tex(name):
    return "%s:block/logistics2/chat5/%s" % (MOD, name)


def put(img, x0, y0, x1, y1, colour):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = tuple(colour) + (255,)


def ring(img, x0, y0, x1, y1, rim, inside):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            edge = x in (x0, x1) or y in (y0, y1)
            px[x, y] = tuple(rim if edge else inside) + (255,)


def face(faces, texture, cull=None, uv=(0, 0, 16, 16)):
    out = {}
    for side in faces:
        entry = {"uv": list(uv), "texture": texture}
        if cull and side in cull:
            entry["cullface"] = side
        out[side] = entry
    return out


# ---- Network Gateway ------------------------------------------------------------------------------------------------

TEAL = ((12, 40, 44), (110, 200, 196))
HOME = ((14, 34, 70), (110, 170, 255))      # blue: the home network's face
REMOTE = ((70, 32, 8), (255, 170, 80))      # orange: the remote network's face


def gen_gateway():
    casing = jar_image("assets/create/textures/block/brass_casing.png")
    side = recolour(casing, *TEAL)
    save(side, TEX / "gateway_side.png")
    top = side.copy()
    # Two arrows, one each way: the gateway shares both ways.
    for x in range(4, 12):
        put(top, x, 5, x, 5, HOME[1])
        put(top, x, 10, x, 10, REMOTE[1])
    for d in range(1, 3):
        put(top, 11 - d, 5 - d, 11 - d, 5 + d, HOME[1])
        put(top, 4 + d, 10 - d, 4 + d, 10 + d, REMOTE[1])
    save(top, TEX / "gateway_top.png")
    front = side.copy()
    ring(front, 3, 2, 12, 13, lerp(*TEAL, 0.8), (14, 18, 20))
    put(front, 7, 4, 8, 11, (60, 200, 190))
    save(front, TEX / "gateway_front.png")
    for name, ramp in (("home", HOME), ("remote", REMOTE)):
        for suffix, lit in (("", False), ("_active", True)):
            img = recolour(casing, ramp[0], lerp(ramp[0], ramp[1], 0.75))
            ring(img, 4, 4, 11, 11, ramp[1] if lit else lerp(*ramp, 0.5), ramp[1] if lit else (16, 16, 18))
            if lit:
                put(img, 6, 6, 9, 9, (255, 255, 255))
            save(img, TEX / ("gateway_%s%s.png" % (name, suffix)))
    for suffix in ("", "_active"):
        write_json(ASSETS / ("models/block/network_gateway%s.json" % suffix), {
            "parent": "minecraft:block/block",
            "textures": {
                "side": tex("gateway_side"), "top": tex("gateway_top"), "front": tex("gateway_front"),
                "home": tex("gateway_home" + suffix), "remote": tex("gateway_remote" + suffix),
                "particle": tex("gateway_side"),
            },
            # Faces for facing=north: home on the east (clockwise of north), remote on the west.
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
                "north": {"uv": [0, 0, 16, 16], "texture": "#front", "cullface": "north"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#front", "cullface": "south"},
                "east": {"uv": [0, 0, 16, 16], "texture": "#home", "cullface": "east"},
                "west": {"uv": [0, 0, 16, 16], "texture": "#remote", "cullface": "west"},
                "up": {"uv": [0, 0, 16, 16], "texture": "#top", "cullface": "up"},
                "down": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "down"},
            }}],
        })
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for active in ("false", "true"):
            entry = {"model": "%s:block/network_gateway%s" % (MOD, "_active" if active == "true" else "")}
            if y:
                entry["y"] = y
            variants["active=%s,facing=%s" % (active, facing)] = entry
    write_json(ASSETS / "blockstates/network_gateway.json", {"variants": variants})
    write_json(ASSETS / "models/item/network_gateway.json", {"parent": "%s:block/network_gateway" % MOD})
    loot("network_gateway")


# ---- Package Cannons ------------------------------------------------------------------------------------------------

CANNONS = {
    "package_cannon": {"base": ((44, 34, 16), (226, 184, 98)), "barrel": ((22, 22, 26), (120, 118, 124)), "band": (236, 196, 100)},
    "heavy_package_cannon": {"base": ((14, 34, 38), (120, 200, 196)), "barrel": ((20, 24, 28), (140, 150, 160)), "band": (90, 220, 210)},
}


def gen_cannon(cid, spec):
    brass = jar_image("assets/create/textures/block/brass_casing.png")
    andesite = jar_image("assets/create/textures/block/andesite_casing.png")
    base = recolour(brass, *spec["base"])
    save(base, TEX / ("%s_base.png" % cid))
    base_top = base.copy()
    ring(base_top, 2, 2, 13, 13, lerp(*spec["base"], 0.9), lerp(*spec["base"], 0.35))
    save(base_top, TEX / ("%s_base_top.png" % cid))
    barrel = recolour(andesite, *spec["barrel"])
    for y in (1, 2, 13, 14):
        put(barrel, 0, y, 15, y, spec["band"])
    save(barrel, TEX / ("%s_barrel.png" % cid))
    muzzle = recolour(andesite, *spec["barrel"])
    ring(muzzle, 3, 3, 12, 12, spec["band"], (10, 10, 12))
    put(muzzle, 5, 5, 10, 10, (4, 4, 6))
    save(muzzle, TEX / ("%s_muzzle.png" % cid))
    write_json(ASSETS / "models/block" / ("%s.json" % cid), {
        "parent": "minecraft:block/block",
        "textures": {"base": tex(cid + "_base"), "base_top": tex(cid + "_base_top"), "barrel": tex(cid + "_barrel"),
                     "muzzle": tex(cid + "_muzzle"), "particle": tex(cid + "_base")},
        "elements": [
            {"from": [0, 0, 0], "to": [16, 8, 16], "faces": {
                **face(("north", "east", "south", "west"), "#base", ("north", "east", "south", "west"), (0, 8, 16, 16)),
                "up": {"uv": [0, 0, 16, 16], "texture": "#base_top"},
                "down": {"uv": [0, 0, 16, 16], "texture": "#base", "cullface": "down"}}},
            {"from": [3, 8, 3], "to": [13, 16, 13], "faces": {
                **face(("north", "east", "south", "west"), "#barrel", None, (3, 0, 13, 16)),
                "up": {"uv": [3, 3, 13, 13], "texture": "#muzzle", "cullface": "up"}}},
        ],
    })
    write_json(ASSETS / "blockstates" / ("%s.json" % cid), {"variants": {"": {"model": "%s:block/%s" % (MOD, cid)}}})
    write_json(ASSETS / "models/item" / ("%s.json" % cid), {"parent": "%s:block/%s" % (MOD, cid)})
    loot(cid)


# ---- Landing Net ----------------------------------------------------------------------------------------------------

def gen_net():
    andesite = jar_image("assets/create/textures/block/andesite_casing.png")
    frame = recolour(andesite, (40, 34, 26), (196, 178, 140))
    save(frame, TEX / "landing_net_frame.png")
    mesh = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = mesh.load()
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                px[x, y] = (236, 230, 214, 255)
    save(mesh, TEX / "landing_net_mesh.png")
    sides = ("north", "east", "south", "west")
    rim = [
        ([0, 0, 0], [16, 2, 16], None),
        ([0, 2, 0], [16, 8, 2], None), ([0, 2, 14], [16, 8, 16], None),
        ([0, 2, 2], [2, 8, 14], None), ([14, 2, 2], [16, 8, 14], None),
    ]
    elements = []
    for lo, hi, _ in rim:
        elements.append({"from": lo, "to": hi, "faces": {
            **face(sides, "#frame", None, (lo[0], 16 - hi[1], hi[0], 16 - lo[1])),
            "up": {"uv": [lo[0], lo[2], hi[0], hi[2]], "texture": "#frame"},
            "down": {"uv": [lo[0], lo[2], hi[0], hi[2]], "texture": "#frame", "cullface": "down"}}})
    # The net, sagging two pixels below the rim: seen from both sides.
    elements.append({"from": [2, 6, 2], "to": [14, 6, 14], "faces": {
        "up": {"uv": [2, 2, 14, 14], "texture": "#mesh"},
        "down": {"uv": [2, 2, 14, 14], "texture": "#mesh"}}})
    write_json(ASSETS / "models/block/landing_net.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {"frame": tex("landing_net_frame"), "mesh": tex("landing_net_mesh"), "particle": tex("landing_net_frame")},
        "elements": elements,
    })
    # The model faces down (against the block below); the other facings are turned like an End Rod's opposite side.
    rotations = {"down": {}, "up": {"x": 180}, "north": {"x": 90, "y": 180}, "south": {"x": 90},
                 "east": {"x": 90, "y": 270}, "west": {"x": 90, "y": 90}}
    write_json(ASSETS / "blockstates/landing_net.json", {"variants": {
        "facing=%s" % f: {"model": "%s:block/landing_net" % MOD, **r} for f, r in rotations.items()}})
    write_json(ASSETS / "models/item/landing_net.json", {"parent": "%s:block/landing_net" % MOD})
    loot("landing_net")


# ---- Recipes and advancements ---------------------------------------------------------------------------------------

def lg(name):
    return "%s:%s" % (MOD, name)


RECIPES = {
    # Network tier: two Stock Links bridged by a Network Mechanism.
    "network_gateway": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item("create:stock_link"), item("create:stock_link"), item(lg("network_mechanism")),
                                        item("create:brass_casing"), item("create:transmitter")],
                        "result": {"count": 1, "id": lg("network_gateway")}},
    "package_cannon": {"type": "minecraft:crafting_shaped", "category": "misc",
                       "pattern": ["SDS", "SMS", "SCS"],
                       "key": {"S": item("create:brass_sheet"), "D": item("minecraft:dispenser"),
                               "M": item(lg("logistics_mechanism")), "C": item("create:brass_casing")},
                       "result": {"count": 1, "id": lg("package_cannon")}},
    # Network tier: fires Cargo Crates; gated steel.
    "heavy_package_cannon": {"type": "minecraft:crafting_shaped", "category": "misc",
                             "pattern": ["P P", "PKP", "PNP"],
                             "key": {"P": tag("%s:gated/plates/steel" % MOD), "K": item(lg("package_cannon")),
                                     "N": item(lg("network_mechanism"))},
                             "result": {"count": 1, "id": lg("heavy_package_cannon")}},
    "landing_net": {"type": "minecraft:crafting_shaped", "category": "misc",
                    "pattern": ["A A", "WWW", "ACA"],
                    "key": {"A": item("create:andesite_alloy"), "W": item("minecraft:string"), "C": item("create:andesite_casing")},
                    "result": {"count": 1, "id": lg("landing_net")}},
}


def advancement(name, icon, items):
    write_json(DATA / ("advancement/kinetic/%s.json" % name), {
        "display": {
            "icon": {"id": lg(icon)},
            "title": {"translate": "advancements.%s.kinetic.%s.title" % (MOD, name)},
            "description": {"translate": "advancements.%s.kinetic.%s.description" % (MOD, name)},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/parcel_service"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    gen_gateway()
    for cid, spec in CANNONS.items():
        gen_cannon(cid, spec)
    gen_net()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/logistics2" / ("%s.json" % name), recipe)
    advancement("network_bridge", "network_gateway", ["network_gateway"])
    advancement("air_mail", "package_cannon", ["package_cannon", "heavy_package_cannon", "landing_net"])
    print("Wrote the Logistics II chat 5 assets and data.")


if __name__ == "__main__":
    main()
