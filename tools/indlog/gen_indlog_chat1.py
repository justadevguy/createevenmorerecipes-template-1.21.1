#!/usr/bin/env python3
"""Generates Industrial Logistics chat 1's assets and data (never hand-edit them): Line Feeder, Fluid Production Port,
Production Planner, Line Efficiency Meter, Andon Tower, Shift Timer, their crafting recipes and the
`industrial_logistics` advancement.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/indlog/gen_indlog_chat1.py

Writes: for the two port packagers the Compressed Packager's nine textures recoloured, six block models, blockstate,
item model and loot table (the helper of Logistics II chat 3); for the Planner the Network Monitor's texture recoloured
(model: a child of Create's `block/stock_ticker`); for the Meter and the Shift Timer a casing cube with a drawn front
(textures, models, blockstate, item model, loot); for the Andon Tower its lamp textures and one model per lamp colour;
`recipe/crafting/indlog/<id>.json`; `advancement/kinetic/industrial_logistics.json`. Deterministic (no random), so a
rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, jar_image, loot, lerp, recolour, save,  # noqa: E402
                                  write_json)
from gen_logistics2_chat3 import gen_packager, px_rect  # noqa: E402

PACKAGERS = {
    "line_feeder": {"dark": (40, 14, 58), "light": (206, 150, 244)},
    "fluid_production_port": {"dark": (6, 40, 52), "light": (110, 232, 226)},
}


def lg(name):
    return "%s:%s" % (MOD, name)


def facing_variants(model, extra=None):
    """Blockstate variants for facing (and optionally powered) of a north-facing model."""
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        if extra is None:
            entry = {"model": model}
            if y:
                entry["y"] = y
            variants["facing=%s" % facing] = entry
        else:
            for powered, suffix in (("false", ""), ("true", extra)):
                entry = {"model": model + suffix}
                if y:
                    entry["y"] = y
                variants["facing=%s,powered=%s" % (facing, powered)] = entry
    return variants


def cube_model(name, front_texture):
    """A full cube with its own front (north), like the Tank Level Gauge."""
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "side": "%s:block/%s_side" % (MOD, name),
            "top": "%s:block/%s_top" % (MOD, name),
            "front": "%s:block/%s" % (MOD, front_texture),
            "particle": "%s:block/%s_side" % (MOD, name),
        },
        "elements": [{
            "from": [0, 0, 0], "to": [16, 16, 16],
            "faces": {
                "north": {"uv": [0, 0, 16, 16], "texture": "#front", "cullface": "north"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "south"},
                "east": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "east"},
                "west": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "west"},
                "up": {"uv": [0, 0, 16, 16], "texture": "#top", "cullface": "up"},
                "down": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "down"},
            },
        }],
    }


# --- Production Planner ---

def gen_planner():
    name = "production_planner"
    src = Image.open(ASSETS / "textures/block/network_monitor.png").convert("RGBA")
    save(recolour(src, (44, 10, 52), (236, 148, 244)), ASSETS / "textures/block" / ("%s.png" % name))
    write_json(ASSETS / "models/block" / ("%s.json" % name), {
        "parent": "create:block/stock_ticker",
        "render_type": "minecraft:cutout",
        "textures": {"0": "%s:block/%s" % (MOD, name), "particle": "create:block/andesite_casing"},
    })
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": facing_variants("%s:block/%s" % (MOD, name))})
    loot(name)


# --- Line Efficiency Meter ---

def gen_meter():
    name = "line_efficiency_meter"
    copper = jar_image("assets/create/textures/block/copper_casing.png")
    side = recolour(copper, (6, 34, 44), (112, 212, 224))
    tex = ASSETS / "textures/block"
    save(side, tex / ("%s_side.png" % name))
    top = side.copy()
    px_rect(top, 3, 3, 12, 12, (8, 44, 56))
    px_rect(top, 4, 4, 11, 11, (22, 96, 112))
    save(top, tex / ("%s_top.png" % name))
    front = side.copy()
    px_rect(front, 2, 2, 13, 13, (10, 30, 38))        # screen
    px_rect(front, 3, 3, 12, 12, (14, 46, 58))
    # three bars: supplied (green), starved (amber), idle (grey), with a scale at the bottom
    for x0, height, colour in ((4, 8, (84, 220, 120)), (7, 3, (240, 184, 64)), (10, 2, (160, 170, 176))):
        px_rect(front, x0, 12 - height, x0 + 1, 11, colour)
    px_rect(front, 3, 12, 12, 12, (112, 212, 224))
    save(front, tex / ("%s_front.png" % name))
    write_json(ASSETS / "models/block" / ("%s.json" % name), cube_model(name, "%s_front" % name))
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": facing_variants("%s:block/%s" % (MOD, name))})
    loot(name)


# --- Shift Timer ---

def gen_shift_timer():
    name = "shift_timer"
    copper = jar_image("assets/create/textures/block/copper_casing.png")
    side = recolour(copper, (50, 28, 8), (238, 180, 88))
    tex = ASSETS / "textures/block"
    save(side, tex / ("%s_side.png" % name))
    top = side.copy()
    px_rect(top, 5, 5, 10, 10, (60, 34, 12))
    px_rect(top, 6, 6, 9, 9, (250, 214, 140))
    save(top, tex / ("%s_top.png" % name))
    for suffix, lamp in (("", (86, 46, 28)), ("_on", (90, 240, 120))):
        front = side.copy()
        px_rect(front, 1, 1, 14, 14, (40, 24, 10))      # dial plate
        px_rect(front, 2, 2, 13, 13, (236, 224, 190))
        px_rect(front, 7, 3, 8, 8, (50, 30, 12))         # hour hand
        px_rect(front, 8, 7, 11, 8, (50, 30, 12))        # minute hand
        px_rect(front, 7, 7, 8, 8, (150, 60, 40))        # hub
        for x, y in ((7, 2), (7, 13), (2, 7), (13, 7)):  # 12 / 6 / 9 / 3 marks
            px_rect(front, x, y, x + 1, y, (50, 30, 12)) if y in (2, 13) else px_rect(front, x, y, x, y + 1, (50, 30, 12))
        px_rect(front, 12, 12, 13, 13, lamp)             # on-shift lamp
        save(front, tex / ("%s_front%s.png" % (name, suffix)))
        write_json(ASSETS / "models/block" / ("%s%s.json" % (name, "_powered" if suffix else "")),
                   cube_model(name, "%s_front%s" % (name, suffix)))
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
    write_json(ASSETS / "blockstates" / ("%s.json" % name),
               {"variants": facing_variants("%s:block/%s" % (MOD, name), "_powered")})
    loot(name)


# --- Andon Tower ---

LAMPS = {"green": ((26, 90, 40), (96, 236, 120)), "amber": ((100, 62, 8), (255, 190, 50)),
         "red": ((96, 20, 18), (255, 84, 70))}


def gen_andon():
    name = "andon_tower"
    tex = ASSETS / "textures/block"
    metal = Image.new("RGBA", (16, 16))
    px = metal.load()
    for y in range(16):
        for x in range(16):
            shade = 78 + ((x * 7 + y * 13) % 5) * 5 + (14 if (x in (0, 15) or y in (0, 15)) else 0)
            px[x, y] = (shade, shade + 4, shade + 10, 255)
    save(metal, tex / "andon_tower_metal.png")
    for colour, (dim, bright) in LAMPS.items():
        for state, base in (("off", dim), ("on", bright)):
            lamp = Image.new("RGBA", (16, 16))
            lp = lamp.load()
            for y in range(16):
                for x in range(16):
                    ring = 1 if (x in (0, 15) or y in (0, 15)) else 0
                    stripe = 1 if y % 4 == 0 else 0
                    shade = 0.55 if ring else (0.8 if stripe else 1.0)
                    if state == "on" and 4 <= x <= 11 and 4 <= y <= 11:
                        shade = 1.15
                    lp[x, y] = tuple(min(255, round(c * shade)) for c in base) + (255,)
            save(lamp, tex / ("andon_tower_%s_%s.png" % (colour, state)))

    def box(x0, y0, z0, x1, y1, z1, texture):
        face = {"uv": [0, 0, 16, 16], "texture": texture}
        return {"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": {d: dict(face) for d in
                                                                    ("north", "south", "east", "west", "up", "down")}}

    for lit in ("off", "green", "amber", "red"):
        textures = {"metal": "%s:block/andon_tower_metal" % MOD, "particle": "%s:block/andon_tower_metal" % MOD}
        for colour in LAMPS:
            textures[colour] = "%s:block/andon_tower_%s_%s" % (MOD, colour, "on" if colour == lit else "off")
        write_json(ASSETS / "models/block" / ("%s_%s.json" % (name, lit)), {
            "parent": "minecraft:block/block",
            "textures": textures,
            "elements": [
                box(4, 0, 4, 12, 2, 12, "#metal"),
                box(5, 2, 5, 11, 6, 11, "#green"),
                box(5, 6, 5, 11, 10, 11, "#amber"),
                box(5, 10, 5, 11, 14, 11, "#red"),
                box(4, 14, 4, 12, 16, 12, "#metal"),
            ],
        })
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": {
        "light=%s" % lit: {"model": "%s:block/%s_%s" % (MOD, name, lit)} for lit in ("off", "green", "amber", "red")}})
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": "%s:block/%s_green" % (MOD, name)})
    loot(name)


# --- recipes and advancement ---

RECIPES = {
    # A Production Port that also feeds framework machines.
    "line_feeder": {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [item(lg("production_port")), item(lg("network_mechanism")), item("create:precision_mechanism")],
                    "result": {"count": 1, "id": lg("line_feeder")}},
    "fluid_production_port": {"type": "minecraft:crafting_shapeless", "category": "misc",
                              "ingredients": [item(lg("production_port")), item(lg("fluid_packager")), item(lg("network_mechanism"))],
                              "result": {"count": 1, "id": lg("fluid_production_port")}},
    "production_planner": {"type": "minecraft:crafting_shapeless", "category": "misc",
                           "ingredients": [item(lg("dispatch_core")), item(lg("network_mechanism")),
                                           item(lg("prismatic_mechanism")), item("create:precision_mechanism")],
                           "result": {"count": 1, "id": lg("production_planner")}},
    "line_efficiency_meter": {"type": "minecraft:crafting_shapeless", "category": "misc",
                              "ingredients": [item("create:brass_casing"), item("create:display_link"),
                                              item("minecraft:comparator"), item(lg("network_mechanism"))],
                              "result": {"count": 1, "id": lg("line_efficiency_meter")}},
    "andon_tower": {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [item("create:brass_casing"), item("minecraft:redstone_lamp"),
                                    item("minecraft:redstone_lamp"), item("minecraft:redstone_lamp"),
                                    item("create:precision_mechanism")],
                    "result": {"count": 1, "id": lg("andon_tower")}},
    "shift_timer": {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [item("create:brass_casing"), item("minecraft:clock"), item("minecraft:repeater"),
                                    item("create:precision_mechanism")],
                    "result": {"count": 1, "id": lg("shift_timer")}},
}


def advancement():
    items = list(RECIPES)
    write_json(DATA / "advancement/kinetic/industrial_logistics.json", {
        "display": {
            "icon": {"id": lg("line_feeder")},
            "title": {"translate": "advancements.%s.kinetic.industrial_logistics.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.industrial_logistics.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/cargo_network"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    for name, spec in PACKAGERS.items():
        gen_packager(name, spec)
    gen_planner()
    gen_meter()
    gen_shift_timer()
    gen_andon()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/indlog" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Industrial Logistics chat 1 assets and data.")


if __name__ == "__main__":
    main()
